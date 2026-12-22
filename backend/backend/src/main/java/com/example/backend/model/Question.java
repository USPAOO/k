/*
 * 所属模块：问题与接单 F02、F03
 * 文件职责：问题正文、提问者、负责教师、状态与相关时间。
 * 对应计划：plan.md 第6.1步。
 */
package com.example.backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Question {
    private Long id;
    private Long studentId;
    private Long teacherId;
    private Long courseId;
    private String title;
    private String content;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;
    private String closeReason;
}
