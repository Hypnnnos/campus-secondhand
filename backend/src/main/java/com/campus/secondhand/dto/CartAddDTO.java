package com.campus.secondhand.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 【文件职责】接收前端参数：CartAddDTO
 * 【所在层】入参对象（DTO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
public class CartAddDTO {
    @NotNull(message = "请选择商品")
    private Long productId;
    @NotNull(message = "请输入数量")
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity;
}
