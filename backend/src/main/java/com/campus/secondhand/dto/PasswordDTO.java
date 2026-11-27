package com.campus.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 【文件职责】接收前端参数：PasswordDTO
 * 【所在层】入参对象（DTO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
public class PasswordDTO {
    @NotBlank(message = "请输入原密码")
    private String oldPassword;
    @NotBlank(message = "请输入新密码")
    @Size(min = 6, max = 20, message = "密码长度需为6-20位")
    private String newPassword;
}
