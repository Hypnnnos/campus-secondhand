package com.campus.secondhand.dto;

import lombok.Data;

@Data
public class OrderQuery {
    private Integer status;
    private Long buyerId;
    private Long merchantId;
    private String orderNo;
    private Long page = 1L;
    private Long size = 10L;
}
