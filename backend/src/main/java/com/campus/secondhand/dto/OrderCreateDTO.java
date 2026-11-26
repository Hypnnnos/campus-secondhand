package com.campus.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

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
