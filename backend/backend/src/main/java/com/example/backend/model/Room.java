/*
 * 所属模块：答疑室 F03、F04
 * 文件职责：问题对应的答疑室记录。
 * 对应计划：plan.md 第6.1步。
 */
package com.example.backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Room {
    private Long id;
    private Long questionId;
    private LocalDateTime createdAt;
}
