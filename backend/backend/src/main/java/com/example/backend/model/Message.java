/*
 * 所属模块：消息记录 F06
 * 文件职责：数据库消息ID、房间、发送者、文字内容及隐藏状态。
 * 对应计划：plan.md 第6.1步。
 */
package com.example.backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Message {
    private Long id;
    private Long roomId;
    private Long senderId;
    private String content;
    private LocalDateTime createdAt;
    private Integer hidden;
}
