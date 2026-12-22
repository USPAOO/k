/*
 * 所属模块：成员邀请 F05
 * 文件职责：令牌哈希、有效期、使用人和使用时间。
 * 对应计划：plan.md 第6.1步。
 */
package com.example.backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RoomInvitation {
    private Long id;
    private Long roomId;
    private Long createdBy;
    private String tokenHash;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private Long usedBy;
    private LocalDateTime usedAt;
}
