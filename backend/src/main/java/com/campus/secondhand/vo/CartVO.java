package com.campus.secondhand.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 【文件职责】返回给前端的视图对象：CartVO
 * 【所在层】返回对象（VO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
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
