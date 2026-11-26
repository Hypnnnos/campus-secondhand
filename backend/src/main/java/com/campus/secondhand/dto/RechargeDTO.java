package com.campus.secondhand.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RechargeDTO {
    @NotNull(message = "请输入充值金额")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;
}
