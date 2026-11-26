package com.campus.secondhand.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartVO {
    private Long id;
    private Long productId;
    private String productName;
    private String coverImage;
    private BigDecimal price;
    private Integer quantity;
    private Integer stock;
    private Long merchantId;
    private String shopName;
    private Integer status;
    private BigDecimal subtotal;
}
