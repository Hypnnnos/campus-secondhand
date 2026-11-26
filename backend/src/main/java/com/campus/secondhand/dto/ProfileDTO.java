package com.campus.secondhand.dto;

import lombok.Data;

@Data
public class ProfileDTO {
    private String realName;
    private String phone;
    private String email;
    private String city;
    private Integer gender;
    private String bankAccount;
    private String avatar;
}
