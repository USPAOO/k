/*
 * 所属模块：问题 F02
 * 文件职责：可公开列表摘要，不包含私有正文。
 * 对应计划：plan.md 第8.4步。
 */
package com.example.backend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 问题大厅摘要：只含公开信息，不含问题正文。
 */
@Data
public class QuestionSummaryResponse {
    private Long id;
    private String title;
    private Long courseId;
    private String courseName;
    private String status;
    /** 提问学生显示名（不是账号密码等敏感信息） */
    private String studentName;
    private LocalDateTime createdAt;
}
