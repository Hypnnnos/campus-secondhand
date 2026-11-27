package com.campus.secondhand.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 【文件职责】接收前端参数：ReviewDTO
 * 【所在层】入参对象（DTO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
public class ReviewDTO {
    @NotNull(message = "缺少订单")
    private Long orderId;
    @NotBlank(message = "评价类型不能为空")
    private String type;
    @NotNull(message = "请选择星级")
    @Min(value = 1, message = "最低1星")
    @Max(value = 5, message = "最高5星")
    private Integer rating;
    private String content;
}
