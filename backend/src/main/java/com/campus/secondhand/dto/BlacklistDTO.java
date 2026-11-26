package com.campus.secondhand.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BlacklistDTO {
    @NotNull(message = "请选择用户")
    private Long userId;
    private String reason;
}
