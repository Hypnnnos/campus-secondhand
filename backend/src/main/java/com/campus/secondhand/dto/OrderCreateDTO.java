package com.campus.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 【文件职责】接收前端参数：OrderCreateDTO
 * 【所在层】入参对象（DTO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
public class OrderCreateDTO {
    private List<Long> cartItemIds;
    private Long productId;
    private Integer quantity;
    @NotBlank(message = "请选择线下交易地点")
    private String tradePlace;
    private LocalDateTime tradeTime;
    private Integer usePoints;
}
