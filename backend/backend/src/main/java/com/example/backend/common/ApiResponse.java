/*
 * 所属模块：公共响应
 * 文件职责：统一HTTP接口的响应结构与业务错误信息。
 * 对应计划：plan.md 第6.2、7.2步。
 */
package com.example.backend.common;

/**
 * 统一响应体：{code, message, data}。
 * code 与 HTTP 状态码保持一致，便于前端统一处理。
 */
public record ApiResponse<T>(int code, String message, T data) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "成功", data);
    }

    public static ApiResponse<Void> success() {
        return new ApiResponse<>(200, "成功", null);
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
