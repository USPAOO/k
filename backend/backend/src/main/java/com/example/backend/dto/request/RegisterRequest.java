/*
 * 所属模块：认证 F01
 * 文件职责：学生注册输入，不允许选择高权限角色。
 * 对应计划：plan.md 第7.3步。
 */
package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度需为3—50个字符")
    private String username;

    @NotBlank(message = "显示名称不能为空")
    @Size(max = 50, message = "显示名称不能超过50个字符")
    private String displayName;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度需为6—64个字符")
    private String password;
}
