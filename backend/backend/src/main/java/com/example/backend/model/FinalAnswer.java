/*
 * 所属模块：最终答案 F07
 * 文件职责：问题最终答案、负责教师及更新时间。
 * 对应计划：plan.md 第6.1步。
 */
package com.example.backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FinalAnswer {
    private Long id;
    private Long questionId;
    private Long teacherId;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
