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

/**
 * 【文件职责】订单核心业务：拆单、扣库存、扣款、托管、结算、退货
 * 【所在层】业务层（Service）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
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

    /**
     * 内部小对象：把“商品”和“购买数量”绑在一起。
     * 后面按商家分组、扣库存、写订单明细都用它，避免两个 List 下标对不上。
     */
    private record Line(Product product, int quantity) {
    }

    /**
     * 下单核心方法（全项目最重要的一段）。
     * <p>
     * 事务：@Transactional 保证“扣库存、扣钱包、建订单、写流水”要么全部成功，要么全部回滚。
     * 参数：productId + quantity 表示直接购买；cartItemIds 表示购物车结算。
     * 返回：按商家拆分后的订单列表，一个商家一笔订单。
     */
    @Transactional(rollbackFor = Exception.class)
    public List<Orders> create(OrderCreateDTO dto) {
        // ① 取当前登录用户：拦截器解析 JWT 后放进了 UserContext
        Long buyerId = UserContext.userId();
        User buyer = userMapper.selectById(buyerId);
        if (buyer == null) {
            throw new BusinessException("用户不存在");
        }

        // ② 把本次要买的商品整理成 Line 列表：直接购买走 productId，购物车结算走 cartItemIds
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

        // ③ 按商家分组：结算、费率、退货都以商家为单位，所以一个商家一笔订单
        // 例如购物车同时有数码小铺和旧书斋的商品，会拆成两笔订单
        Map<Long, List<Line>> grouped = new LinkedHashMap<>();
        for (Line line : lines) {
            grouped.computeIfAbsent(line.product().getMerchantId(), k -> new ArrayList<>()).add(line);
        }

        // ④ 下单前检查：店铺是否关闭、买家是否被平台或该商家拉黑
        // 黑名单 merchant_id=0 表示平台级拉黑，否则是某个商家拉黑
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

        // ⑤ 计算积分抵扣：100积分=1元，只能按100的整数倍使用
        // 同时不能超过订单金额（否则实付变负数）和用户当前积分
        int usablePoints = 0;
        if (dto.getUsePoints() != null && dto.getUsePoints() > 0) {
            int maxByAmount = totalAll.multiply(BigDecimal.valueOf(100)).intValue();
            int userPoints = buyer.getPoints() == null ? 0 : buyer.getPoints();
            usablePoints = Math.min(Math.min(dto.getUsePoints(), maxByAmount), userPoints);
            usablePoints = usablePoints / 100 * 100;
        }
        BigDecimal pointsYuan = BigDecimal.valueOf(usablePoints)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);

        // ⑥ 把总积分抵扣按各商家订单金额比例分摊
        // 否则多商家订单会出现“总抵扣对不上每笔订单抵扣”的问题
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

        // ⑦ 开始逐商家创建订单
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

            // 创建订单主表：status=10 表示“待收货/资金托管中”，auto_confirm_time=7天后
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

            // 扣库存 + 写订单明细。deductStock 返回0行 = 库存不足，直接抛异常让事务回滚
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

            // 从买家钱包扣实付款。注意：钱不直接给商家，先留在平台（这就是“托管”）
            if (payAmount.compareTo(BigDecimal.ZERO) > 0) {
                walletService.deduct(buyerId, payAmount, "PAY", order.getId(), "购买商品支出（资金托管中）");
            }
            created.add(order);
        }

        // 扣积分并写积分流水
        if (usablePoints > 0) {
            walletService.addPoints(buyerId, -usablePoints, "DEDUCT", null, "下单积分抵扣 " + pointsYuan + " 元");
        }

        // 删除已结算的购物车记录
        if (!usedCartIds.isEmpty()) {
            cartItemMapper.deleteByIds(usedCartIds);
        }
        return created;
    }

    /**
     * 按商家当前等级取平台费率。
     * 等级或费率缺失时默认 0.1%，保证不会因为配置缺失导致下单失败。
     */
    private BigDecimal feeRate(User merchant) {
        if (merchant == null || merchant.getMerchantLevel() == null) {
            return new BigDecimal("0.0010");
        }
        MerchantLevel level = merchantLevelMapper.selectOne(new LambdaQueryWrapper<MerchantLevel>()
                .eq(MerchantLevel::getLevel, merchant.getMerchantLevel()));
        return level == null ? new BigDecimal("0.0010") : level.getFeeRate();
    }

    /**
     * 积分分摊：按各商家订单金额比例分，最后一笔拿剩余。
     * 这样多商家订单的抵扣总额一定等于 pointsYuan，不会因为四舍五入丢分。
     */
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

    /**
     * 下单前校验：商品存在、状态为1在售、数量合法、库存足够。
     * 这里只是“预检”，真正防超卖靠 deductStock 的条件更新。
     */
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

    /** 订单号 = 年月日时分秒 + 4位随机数，保证基本唯一。 */
    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    /** 订单分页：先按条件查订单，再给每笔订单补上明细。 */
    public IPage<Orders> page(OrderQuery query) {
        IPage<Orders> result = ordersMapper.selectOrderPage(
                new Page<>(query.getPage(), query.getSize()), query);
        result.getRecords().forEach(this::fillItems);
        return result;
    }

    /**
     * 订单详情：先查订单，再校验当前用户是买家/商家/管理员，最后补明细和“是否已评价”。
     * 不是自己的订单不能看，防止越权。
     */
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

    /**
     * 买家确认收货：只有买家本人、且订单状态为10（待收货）才能确认。
     * 确认后调用 settle 完成结算。
     */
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

    /** 定时任务调用：状态10的订单自动结算，和买家点“确认收货”走同一套 settle。 */
    @Transactional(rollbackFor = Exception.class)
    public void autoSettle(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order != null && order.getStatus() == 10) {
            settle(order);
        }
    }

    /**
     * 结算核心（确认收货和7天自动确认都调用它）：
     * 1. 订单 10 → 20，写确认时间、结算时间、24小时退货截止时间；
     * 2. 商家钱包 + settleAmount（实付 - 平台服务费）；
     * 3. 商家累计成交额、商品销量 +N；
     * 4. 买家获得积分（1元=1积分）；
     * 5. 按成交额/好评率尝试自动升级商家等级。
     */
    private void settle(Orders order) {
        LocalDateTime now = LocalDateTime.now();
        order.setStatus(20);
        order.setConfirmTime(now);
        order.setSettleTime(now);
        order.setReturnDeadline(now.plusHours(24));
        ordersMapper.updateById(order);

        // 给商家结算：settleAmount = 商品总额 - 平台服务费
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

        // 买家积分：消费1元=1积分，向下取整
        int earn = order.getPayAmount().intValue();
        walletService.addPoints(order.getBuyerId(), earn, "EARN", order.getId(),
                "消费 " + order.getPayAmount() + " 元获得 " + earn + " 积分");
    }

    /** 按累计成交额和好评率自动升级商家等级；只升不降。 */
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

    /**
     * 买家申请退货：必须满足三个条件：
     * 1. 是买家本人；2. 订单状态20（已确认收货）；3. 未超过 return_deadline（收货后24小时）。
     */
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

    /**
     * 商家审核退货：
     * 拒绝：状态回到20；
     * 同意：状态40，退款给买家、向商家追回结算款、库存/销量回滚、积分退回/扣回。
     */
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

        // 同意退货：状态 30 → 40
        order.setStatus(40);
        ordersMapper.updateById(order);

        // 退买家实付款
        walletService.add(order.getBuyerId(), order.getPayAmount(), "REFUND", order.getId(),
                "商家同意退货，货款退回钱包");
        // 向商家追回已结算的货款（允许扣成负数，平台先垫）
        walletService.forceDeduct(order.getMerchantId(), order.getSettleAmount(), "REFUND", order.getId(),
                "退货退款，向买家退还货款");

        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));
        // 库存回滚 + 销量回滚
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
