package com.campus.secondhand.vo;

import com.campus.secondhand.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 【文件职责】返回给前端的视图对象：LoginVO
 * 【所在层】返回对象（VO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
@AllArgsConstructor
public class LoginVO {
    private String token;
    private User user;
}
