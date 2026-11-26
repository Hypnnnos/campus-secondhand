package com.campus.secondhand.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartAddDTO {
    @NotNull(message = "请选择商品")
    private Long productId;
    @NotNull(message = "请输入数量")
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity;
}
