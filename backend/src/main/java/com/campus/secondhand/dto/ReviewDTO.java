package com.campus.secondhand.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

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
