/*
 * 所属模块：问题 F02、F03
 * 文件职责：授权详情、负责教师、状态及允许操作信息。
 * 对应计划：plan.md 第8—9步。
 */
package com.example.backend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 问题详情：仅返回给有权限的用户（本人、教师、管理员）。
 */
@Data
public class QuestionDetailResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private Long teacherId;
    private String teacherName;
    private Long courseId;
    private String courseName;
    private String title;
    private String content;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;
    private String closeReason;

    /** 当前用户是否可撤回（本人且待接单） */
    private boolean canWithdraw;
    /** 当前用户是否可接单（教师且待接单） */
    private boolean canAccept;
}
