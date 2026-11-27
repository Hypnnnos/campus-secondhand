package com.campus.secondhand.dto;

import lombok.Data;

/**
 * 【文件职责】接收前端参数：ProfileDTO
 * 【所在层】入参对象（DTO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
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
