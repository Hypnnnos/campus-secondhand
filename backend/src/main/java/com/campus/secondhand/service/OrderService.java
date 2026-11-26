package com.campus.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.secondhand.common.BusinessException;
import com.campus.secondhand.dto.OrderCreateDTO;
import com.campus.secondhand.dto.OrderQuery;
import com.campus.secondhand.entity.Blacklist;
import com.campus.secondhand.entity.CartItem;
import com.campus.secondhand.entity.MerchantLevel;
import com.campus.secondhand.entity.OrderItem;
import com.campus.secondhand.entity.Orders;
import com.campus.secondhand.entity.Product;
import com.campus.secondhand.entity.Review;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.mapper.BlacklistMapper;
import com.campus.secondhand.mapper.CartItemMapper;
import com.campus.secondhand.mapper.MerchantLevelMapper;
import com.campus.secondhand.mapper.OrderItemMapper;
import com.campus.secondhand.mapper.OrdersMapper;
import com.campus.secondhand.mapper.ProductMapper;
import com.campus.secondhand.mapper.ReviewMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.security.LoginUser;
import com.campus.secondhand.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrdersMapper ordersMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final MerchantLevelMapper merchantLevelMapper;
    private final BlacklistMapper blacklistMapper;
    private final ReviewMapper reviewMapper;
    private final WalletService walletService;

    private record Line(Product product, int quantity) {
    }

    @Transactional(rollbackFor = Exception.class)
    public List<Orders> create(OrderCreateDTO dto) {
        Long buyerId = UserContext.userId();
        User buyer = userMapper.selectById(buyerId);
        if (buyer == null) {
            throw new BusinessException("用户不存在");
        }

        List<Line> lines = new ArrayList<>();
        List<Long> usedCartIds = new ArrayList<>();

        if (dto.getProductId() != null) {
            Product product = productMapper.selectById(dto.getProductId());
            int qty = dto.getQuantity() == null ? 1 : dto.getQuantity();
            lines.add(new Line(checkProduct(product, qty), qty));
        } else {
            if (dto.getCartItemIds() == null || dto.getCartItemIds().isEmpty()) {
                throw new BusinessException("请选择要购买的商品");
            }
            List<CartItem> cartItems = cartItemMapper.selectByIds(dto.getCartItemIds());
            if (cartItems.size() != dto.getCartItemIds().size()) {
                throw new BusinessException("购物车数据已失效，请刷新后重试");
            }
            for (CartItem item : cartItems) {
                if (!item.getUserId().equals(buyerId)) {
                    throw new BusinessException(403, "购物车数据异常");
                }
                Product product = productMapper.selectById(item.getProductId());
                lines.add(new Line(checkProduct(product, item.getQuantity()), item.getQuantity()));
                usedCartIds.add(item.getId());
            }
        }

        // 按商家拆单
        Map<Long, List<Line>> grouped = new LinkedHashMap<>();
        for (Line line : lines) {
            grouped.computeIfAbsent(line.product().getMerchantId(), k -> new ArrayList<>()).add(line);
        }

        // 校验店铺状态与黑名单
        for (Long merchantId : grouped.keySet()) {
            User merchant = userMapper.selectById(merchantId);
            if (merchant == null || merchant.getShopStatus() != null && merchant.getShopStatus() == 1) {
                throw new BusinessException("商家店铺已关闭，无法下单");
            }
            Long blocked = blacklistMapper.selectCount(new LambdaQueryWrapper<Blacklist>()
                    .eq(Blacklist::getUserId, buyerId)
                    .and(w -> w.eq(Blacklist::getMerchantId, 0L).or().eq(Blacklist::getMerchantId, merchantId)));
            if (blocked > 0) {
                throw new BusinessException("你已被该商家或平台拉黑，无法购买");
            }
        }

        BigDecimal totalAll = BigDecimal.ZERO;
        for (Line line : lines) {
            totalAll = totalAll.add(line.product().getPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }

        // 积分：100 积分抵 1 元，按 100 的整数倍使用
        int usablePoints = 0;
        if (dto.getUsePoints() != null && dto.getUsePoints() > 0) {
            int maxByAmount = totalAll.multiply(BigDecimal.valueOf(100)).intValue();
            int userPoints = buyer.getPoints() == null ? 0 : buyer.getPoints();
            usablePoints = Math.min(Math.min(dto.getUsePoints(), maxByAmount), userPoints);
            usablePoints = usablePoints / 100 * 100;
        }
        BigDecimal pointsYuan = BigDecimal.valueOf(usablePoints)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);

        // 计算每个商家订单的积分分摊
        List<Long> merchantIds = new ArrayList<>(grouped.keySet());
        List<BigDecimal> groupTotals = new ArrayList<>();
        for (Long mid : merchantIds) {
            BigDecimal g = BigDecimal.ZERO;
            for (Line line : grouped.get(mid)) {
                g = g.add(line.product().getPrice().multiply(BigDecimal.valueOf(line.quantity())));
            }
            groupTotals.add(g);
        }
        List<BigDecimal> allocation = allocate(pointsYuan, groupTotals, totalAll);

        LocalDateTime now = LocalDateTime.now();
        List<Orders> created = new ArrayList<>();

        for (int i = 0; i < merchantIds.size(); i++) {
            Long merchantId = merchantIds.get(i);
            List<Line> merchantLines = grouped.get(merchantId);
            BigDecimal groupTotal = groupTotals.get(i);
            BigDecimal deduct = allocation.get(i);
            BigDecimal payAmount = groupTotal.subtract(deduct);

            User merchant = userMapper.selectById(merchantId);
            BigDecimal rate = feeRate(merchant);
            BigDecimal fee = groupTotal.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal settle = groupTotal.subtract(fee);

            Orders order = new Orders();
            order.setOrderNo(generateOrderNo());
            order.setBuyerId(buyerId);
            order.setMerchantId(merchantId);
            order.setTotalAmount(groupTotal);
            order.setPointsDeduct(deduct);
            order.setPayAmount(payAmount);
            order.setFeeRate(rate);
            order.setFeeAmount(fee);
            order.setSettleAmount(settle);
            order.setStatus(10);
            order.setTradePlace(dto.getTradePlace());
            order.setTradeTime(dto.getTradeTime());
            order.setPayTime(now);
            order.setAutoConfirmTime(now.plusDays(7));
            ordersMapper.insert(order);

            for (Line line : merchantLines) {
                int rows = productMapper.deductStock(line.product().getId(), line.quantity());
                if (rows == 0) {
                    throw new BusinessException("商品【" + line.product().getName() + "】库存不足或已下架");
                }
                OrderItem item = new OrderItem();
                item.setOrderId(order.getId());
                item.setProductId(line.product().getId());
                item.setProductName(line.product().getName());
                item.setProductCover(line.product().getCoverImage());
                item.setPrice(line.product().getPrice());
                item.setQuantity(line.quantity());
                item.setSubtotal(line.product().getPrice().multiply(BigDecimal.valueOf(line.quantity())));
                orderItemMapper.insert(item);

                Product latest = productMapper.selectById(line.product().getId());
                if (latest != null && latest.getStock() != null && latest.getStock() == 0) {
                    latest.setStatus(2);
                    productMapper.updateById(latest);
                }
            }

            if (payAmount.compareTo(BigDecimal.ZERO) > 0) {
                walletService.deduct(buyerId, payAmount, "PAY", order.getId(), "购买商品支出（资金托管中）");
            }
            created.add(order);
        }

        if (usablePoints > 0) {
            walletService.addPoints(buyerId, -usablePoints, "DEDUCT", null, "下单积分抵扣 " + pointsYuan + " 元");
        }

        if (!usedCartIds.isEmpty()) {
            cartItemMapper.deleteByIds(usedCartIds);
        }
        return created;
    }

    private BigDecimal feeRate(User merchant) {
        if (merchant == null || merchant.getMerchantLevel() == null) {
            return new BigDecimal("0.0010");
        }
        MerchantLevel level = merchantLevelMapper.selectOne(new LambdaQueryWrapper<MerchantLevel>()
                .eq(MerchantLevel::getLevel, merchant.getMerchantLevel()));
        return level == null ? new BigDecimal("0.0010") : level.getFeeRate();
    }

    private List<BigDecimal> allocate(BigDecimal pointsYuan, List<BigDecimal> groupTotals, BigDecimal totalAll) {
        List<BigDecimal> result = new ArrayList<>();
        BigDecimal remaining = pointsYuan;
        for (int i = 0; i < groupTotals.size(); i++) {
            BigDecimal deduct;
            if (i == groupTotals.size() - 1) {
                deduct = remaining.min(groupTotals.get(i));
            } else {
                deduct = pointsYuan.multiply(groupTotals.get(i))
                        .divide(totalAll, 2, RoundingMode.HALF_UP)
                        .min(groupTotals.get(i))
                        .min(remaining);
                remaining = remaining.subtract(deduct);
            }
            result.add(deduct);
        }
        return result;
    }

    private Product checkProduct(Product product, int quantity) {
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品已下架或不存在");
        }
        if (quantity < 1) {
            throw new BusinessException("购买数量至少为1");
        }
        if (product.getStock() < quantity) {
            throw new BusinessException("商品【" + product.getName() + "】库存不足");
        }
        return product;
    }

    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    public IPage<Orders> page(OrderQuery query) {
        IPage<Orders> result = ordersMapper.selectOrderPage(
                new Page<>(query.getPage(), query.getSize()), query);
        result.getRecords().forEach(this::fillItems);
        return result;
    }

    public Orders detail(Long id) {
        Orders order = ordersMapper.selectOrderDetail(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        LoginUser user = UserContext.require();
        boolean allowed = "ADMIN".equals(user.getRole())
                || order.getBuyerId().equals(user.getId())
                || order.getMerchantId().equals(user.getId());
        if (!allowed) {
            throw new BusinessException(403, "无权查看该订单");
        }
        fillItems(order);
        order.setReviewed(reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, id)) > 0);
        return order;
    }

    private void fillItems(Orders order) {
        order.setItems(orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId())));
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBuyerId().equals(UserContext.userId())) {
            throw new BusinessException(403, "只能确认自己的订单");
        }
        if (order.getStatus() != 10) {
            throw new BusinessException("当前订单状态不能确认收货");
        }
        settle(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void autoSettle(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order != null && order.getStatus() == 10) {
            settle(order);
        }
    }

    private void settle(Orders order) {
        LocalDateTime now = LocalDateTime.now();
        order.setStatus(20);
        order.setConfirmTime(now);
        order.setSettleTime(now);
        order.setReturnDeadline(now.plusHours(24));
        ordersMapper.updateById(order);

        walletService.add(order.getMerchantId(), order.getSettleAmount(), "SETTLE", order.getId(),
                "订单结算，平台服务费 " + order.getFeeAmount() + " 元");

        User merchant = userMapper.selectById(order.getMerchantId());
        if (merchant != null) {
            merchant.setTotalSales(merchant.getTotalSales().add(order.getTotalAmount()));
            userMapper.updateById(merchant);
            autoUpgrade(merchant);
        }

        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));
        for (OrderItem item : items) {
            productMapper.addSales(item.getProductId(), item.getQuantity());
            Product product = productMapper.selectById(item.getProductId());
            if (product != null && product.getStock() != null && product.getStock() == 0
                    && product.getStatus() == 2) {
                product.setStatus(3);
                productMapper.updateById(product);
            }
        }

        int earn = order.getPayAmount().intValue();
        walletService.addPoints(order.getBuyerId(), earn, "EARN", order.getId(),
                "消费 " + order.getPayAmount() + " 元获得 " + earn + " 积分");
    }

    private void autoUpgrade(User merchant) {
        List<MerchantLevel> levels = merchantLevelMapper.selectList(new LambdaQueryWrapper<MerchantLevel>()
                .orderByDesc(MerchantLevel::getLevel));
        for (MerchantLevel level : levels) {
            if (merchant.getTotalSales().compareTo(level.getMinSales()) >= 0
                    && merchant.getSatisfaction().compareTo(level.getMinSatisfaction()) >= 0) {
                if (level.getLevel() > merchant.getMerchantLevel()) {
                    merchant.setMerchantLevel(level.getLevel());
                    userMapper.updateById(merchant);
                }
                return;
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void requestReturn(Long orderId, String reason) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBuyerId().equals(UserContext.userId())) {
            throw new BusinessException(403, "只能对自己的订单申请退货");
        }
        if (order.getStatus() != 20) {
            throw new BusinessException("当前订单状态不能申请退货");
        }
        if (order.getReturnDeadline() == null || LocalDateTime.now().isAfter(order.getReturnDeadline())) {
            throw new BusinessException("已超过收货后 24 小时，不能申请退货");
        }
        order.setStatus(30);
        order.setReturnReason(reason);
        ordersMapper.updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void auditReturn(Long orderId, boolean pass, String remark) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getMerchantId().equals(UserContext.userId())) {
            throw new BusinessException(403, "只能处理自己店铺的退货");
        }
        if (order.getStatus() != 30) {
            throw new BusinessException("该订单没有待处理的退货申请");
        }
        order.setReturnAuditRemark(remark);
        if (!pass) {
            order.setStatus(20);
            ordersMapper.updateById(order);
            return;
        }

        order.setStatus(40);
        ordersMapper.updateById(order);

        walletService.add(order.getBuyerId(), order.getPayAmount(), "REFUND", order.getId(),
                "商家同意退货，货款退回钱包");
        walletService.forceDeduct(order.getMerchantId(), order.getSettleAmount(), "REFUND", order.getId(),
                "退货退款，向买家退还货款");

        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));
        for (OrderItem item : items) {
            productMapper.restoreStock(item.getProductId(), item.getQuantity());
            Product product = productMapper.selectById(item.getProductId());
            if (product != null && product.getStatus() == 3 && product.getStock() > 0) {
                product.setStatus(1);
                productMapper.updateById(product);
            }
        }

        User merchant = userMapper.selectById(order.getMerchantId());
        if (merchant != null) {
            merchant.setTotalSales(merchant.getTotalSales().subtract(order.getTotalAmount()));
            userMapper.updateById(merchant);
        }

        int usedPoints = order.getPointsDeduct().multiply(BigDecimal.valueOf(100)).intValue();
        walletService.addPointsQuiet(order.getBuyerId(), usedPoints, "REFUND", order.getId(), "退货退回抵扣积分");
        int earned = order.getPayAmount().intValue();
        walletService.addPointsQuiet(order.getBuyerId(), -earned, "DEDUCT", order.getId(), "退货扣回赠送积分");
    }
}
