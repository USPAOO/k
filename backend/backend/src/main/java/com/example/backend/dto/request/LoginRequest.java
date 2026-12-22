/*
 * 所属模块：认证 F01
 * 文件职责：登录输入；先与Security约定表单或JSON格式，避免两套登录入口。
 * 对应计划：plan.md 第7.4步。
 */
package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
