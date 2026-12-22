/*
 * 所属模块：公共异常
 * 文件职责：表达权限、输入和状态等可识别业务错误。
 * 对应计划：plan.md 第7.2步。
 */
package com.example.backend.common;

import org.springframework.http.HttpStatus;

/**
 * 可识别的业务异常，携带 HTTP 状态码，由 GlobalExceptionHandler 统一转换。
 */
public class BusinessException extends RuntimeException {

    private final int status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status.value();
    }

    public BusinessException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
