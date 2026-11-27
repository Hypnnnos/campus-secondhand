package com.campus.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.secondhand.common.BusinessException;
import com.campus.secondhand.dto.CartAddDTO;
import com.campus.secondhand.entity.CartItem;
import com.campus.secondhand.entity.Product;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.mapper.CartItemMapper;
import com.campus.secondhand.mapper.ProductMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.security.UserContext;
import com.campus.secondhand.vo.CartVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 【文件职责】购物车业务：加购、改数量、删除、清空、列表
 * 【所在层】业务层（Service）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    public List<CartVO> list() {
        Long userId = UserContext.userId();
        List<CartItem> items = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .orderByDesc(CartItem::getCreateTime));
        if (items.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> productIds = items.stream().map(CartItem::getProductId).distinct().toList();
        Map<Long, Product> productMap = productMapper.selectByIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        List<Long> merchantIds = productMap.values().stream().map(Product::getMerchantId).distinct().toList();
        Map<Long, User> merchantMap = userMapper.selectByIds(merchantIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        List<CartVO> result = new ArrayList<>();
        for (CartItem item : items) {
            Product product = productMap.get(item.getProductId());
            if (product == null) {
                continue;
            }
            CartVO vo = new CartVO();
            vo.setId(item.getId());
            vo.setProductId(product.getId());
            vo.setProductName(product.getName());
            vo.setCoverImage(product.getCoverImage());
            vo.setPrice(product.getPrice());
            vo.setQuantity(item.getQuantity());
            vo.setStock(product.getStock());
            vo.setMerchantId(product.getMerchantId());
            User merchant = merchantMap.get(product.getMerchantId());
            vo.setShopName(merchant == null ? "" : merchant.getShopName());
            vo.setStatus(product.getStatus());
            vo.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            result.add(vo);
        }
        return result;
    }

    public void add(CartAddDTO dto) {
        Long userId = UserContext.userId();
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品已下架或不存在");
        }
        CartItem exist = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, dto.getProductId()));
        int quantity = dto.getQuantity();
        if (exist != null) {
            quantity += exist.getQuantity();
        }
        if (quantity > product.getStock()) {
            throw new BusinessException("库存不足，当前库存 " + product.getStock());
        }
        if (exist == null) {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(dto.getProductId());
            item.setQuantity(quantity);
            cartItemMapper.insert(item);
        } else {
            exist.setQuantity(quantity);
            cartItemMapper.updateById(exist);
        }
    }

    public void updateQuantity(Long id, Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new BusinessException("数量至少为1");
        }
        CartItem item = cartItemMapper.selectById(id);
        if (item == null || !item.getUserId().equals(UserContext.userId())) {
            throw new BusinessException(403, "购物车记录不存在");
        }
        Product product = productMapper.selectById(item.getProductId());
        if (product == null || quantity > product.getStock()) {
            throw new BusinessException("库存不足");
        }
        item.setQuantity(quantity);
        cartItemMapper.updateById(item);
    }

    public void remove(Long id) {
        CartItem item = cartItemMapper.selectById(id);
        if (item == null || !item.getUserId().equals(UserContext.userId())) {
            throw new BusinessException(403, "购物车记录不存在");
        }
        cartItemMapper.deleteById(id);
    }

    public void clear() {
        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, UserContext.userId()));
    }

    public long count() {
        return cartItemMapper.selectCount(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, UserContext.userId()));
    }
}
