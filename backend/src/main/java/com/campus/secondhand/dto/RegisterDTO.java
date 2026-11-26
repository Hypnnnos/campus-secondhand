package com.campus.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank(message = "请输入账号")
    private String username;
    @NotBlank(message = "请输入密码")
    private String password;
    @NotBlank(message = "请输入姓名")
    private String realName;
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;
    private String email;
    private String city;
    private Integer gender;
    @Pattern(regexp = "^$|^\\d{16}$", message = "银行账号必须为16位数字")
    private String bankAccount;
    @NotBlank(message = "请填写验证码")
    private String captchaCode;
    @NotBlank(message = "验证码已失效，请刷新")
    private String captchaKey;
}
