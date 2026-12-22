/*
 * 所属模块：课程 F02
 * 文件职责：课程名称、启用状态及数据库字段。
 * 对应计划：plan.md 第6.1步。
 */
package com.example.backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Course {
    private Long id;
    private String name;
    private Integer enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
