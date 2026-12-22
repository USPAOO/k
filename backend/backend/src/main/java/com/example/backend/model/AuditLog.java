/*
 * 所属模块：管理审计 F08
 * 文件职责：操作者、动作、对象、原因与时间。
 * 对应计划：plan.md 第6.1步。
 */
package com.example.backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditLog {
    private Long id;
    private Long actorId;
    private String action;
    private String targetType;
    private Long targetId;
    private String reason;
    private LocalDateTime createdAt;
}
