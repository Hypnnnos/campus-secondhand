package com.campus.secondhand.dto;

import lombok.Data;

@Data
public class BanDTO {
    private Integer days = 3;
    private String reason;
}
