package com.campus.secondhand.dto;

import lombok.Data;

import java.math.BigDecimal;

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
