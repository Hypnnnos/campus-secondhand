package com.campus.secondhand.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 【文件职责】登录用户对象：id、username、role
 * 【所在层】安全组件（Security）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
@AllArgsConstructor
public class LoginUser {
    private Long id;
    private String username;
    private String role;
}
