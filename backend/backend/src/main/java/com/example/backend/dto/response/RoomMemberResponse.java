/*
 * 所属模块：成员 F05
 * 文件职责：可公开给房间成员的成员显示信息。
 * 对应计划：plan.md 第10步。
 */
package com.example.backend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RoomMemberResponse {
    private Long id;
    private Long userId;
    private String username;
    private String displayName;
    /** QUESTIONER / TEACHER / INVITED */
    private String memberType;
    private LocalDateTime joinedAt;
}
