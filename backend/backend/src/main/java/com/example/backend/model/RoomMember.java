/*
 * 所属模块：房间成员 F05
 * 文件职责：成员类型、加入时间及活跃状态。
 * 对应计划：plan.md 第6.1步。
 */
package com.example.backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RoomMember {
    private Long id;
    private Long roomId;
    private Long userId;
    private String memberType;
    private LocalDateTime joinedAt;
    private Integer active;
}
