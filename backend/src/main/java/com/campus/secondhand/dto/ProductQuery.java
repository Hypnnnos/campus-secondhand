package com.campus.secondhand.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 【文件职责】接收前端参数：ProductQuery
 * 【所在层】入参对象（DTO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
public class ProductQuery {
    private String keyword;
    private Integer categoryId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String sortBy;
    private Long merchantId;
    private Integer status;
    private Long page = 1L;
    private Long size = 9L;
}
