package com.campus.secondhand.common;

import lombok.Getter;

/**
 * 【文件职责】业务异常：携带业务 code 和提示信息
 * 【所在层】公共组件（Common）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
