package com.campus.secondhand.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 【文件职责】接收前端参数：RechargeDTO
 * 【所在层】入参对象（DTO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
public class RechargeDTO {
    @NotNull(message = "请输入充值金额")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;
}
