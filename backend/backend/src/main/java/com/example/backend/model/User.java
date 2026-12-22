/*
 * 所属模块：账号 F01
 * 文件职责：用户账号、角色与启用状态。
 * 对应计划：plan.md 第6.1步。
 * 编写说明：按职责自行编写；当前仅为占位说明。
 */
package com.example.backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String username;
    private String displayName;
    private String password;
    private String role;
    private Integer enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}