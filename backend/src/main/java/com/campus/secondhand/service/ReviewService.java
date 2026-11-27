package com.campus.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.campus.secondhand.common.BusinessException;
import com.campus.secondhand.dto.ReviewDTO;
import com.campus.secondhand.entity.OrderItem;
import com.campus.secondhand.entity.Orders;
import com.campus.secondhand.entity.Review;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.mapper.OrderItemMapper;
import com.campus.secondhand.mapper.OrdersMapper;
import com.campus.secondhand.mapper.ProductMapper;
import com.campus.secondhand.mapper.ReviewMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 【文件职责】评价业务：三方评价、好评率更新、重复评价校验
 * 【所在层】业务层（Service）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrdersMapper ordersMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;

    @Transactional(rollbackFor = Exception.class)
    public void create(ReviewDTO dto) {
        Long userId = UserContext.userId();
        Orders order = ordersMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 20 && order.getStatus() != 40) {
            throw new BusinessException("订单完成后才能评价");
        }
        String type = dto.getType().toUpperCase();
        Long toUserId;
        Long productId = null;
        if ("BUYER".equals(type)) {
            if (!order.getMerchantId().equals(userId)) {
                throw new BusinessException(403, "只有商家可以评价买家");
            }
            toUserId = order.getBuyerId();
        } else if ("PRODUCT".equals(type) || "MERCHANT".equals(type)) {
            if (!order.getBuyerId().equals(userId)) {
                throw new BusinessException(403, "只有买家可以评价商品或商家");
            }
            toUserId = order.getMerchantId();
            if ("PRODUCT".equals(type)) {
                List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId()));
                if (items.isEmpty()) {
                    throw new BusinessException("订单商品不存在");
                }
                productId = items.get(0).getProductId();
            }
        } else {
            throw new BusinessException("评价类型不正确");
        }

        Long exists = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, order.getId())
                .eq(Review::getType, type));
        if (exists > 0) {
            throw new BusinessException("该订单已经评价过了");
        }

        Review review = new Review();
        review.setOrderId(order.getId());
        review.setProductId(productId);
        review.setFromUserId(userId);
        review.setToUserId(toUserId);
        review.setType(type);
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        reviewMapper.insert(review);

        if ("PRODUCT".equals(type)) {
            refreshProductRate(productId);
        } else if ("MERCHANT".equals(type)) {
            refreshUserRate(toUserId, "MERCHANT");
        } else {
            refreshUserRate(toUserId, "BUYER");
        }
    }

    private void refreshProductRate(Long productId) {
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getProductId, productId)
                .eq(Review::getType, "PRODUCT"));
        if (reviews.isEmpty()) {
            return;
        }
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(5);
        BigDecimal rate = BigDecimal.valueOf(avg * 20).setScale(2, RoundingMode.HALF_UP);
        productMapper.update(null, new LambdaUpdateWrapper<com.campus.secondhand.entity.Product>()
                .eq(com.campus.secondhand.entity.Product::getId, productId)
                .set(com.campus.secondhand.entity.Product::getGoodRate, rate));
    }

    private void refreshUserRate(Long userId, String type) {
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getToUserId, userId)
                .eq(Review::getType, type));
        if (reviews.isEmpty()) {
            return;
        }
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(5);
        BigDecimal rate = BigDecimal.valueOf(avg * 20).setScale(2, RoundingMode.HALF_UP);
        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<User>().eq(User::getId, userId);
        if ("BUYER".equals(type)) {
            wrapper.set(User::getBuyerRate, rate);
        } else {
            wrapper.set(User::getSatisfaction, rate);
        }
        userMapper.update(null, wrapper);
    }

    public List<Review> productReviews(Long productId) {
        return reviewMapper.selectByProduct(productId);
    }

    public List<Review> merchantReviews(Long merchantId) {
        return reviewMapper.selectByToUser(merchantId, "MERCHANT");
    }

    public List<Review> toUserReviews(Long userId) {
        return reviewMapper.selectByToUser(userId, null);
    }
}
