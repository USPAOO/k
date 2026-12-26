/*
 * 所属模块：房间 F04、F05
 * 文件职责：房间详情与当前用户可操作权限。
 * 对应计划：plan.md 第9—10步。
 */
package com.example.backend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class RoomDetailResponse {
    private Long id;
    private Long questionId;
    private String questionTitle;
    private String questionContent;
    private String questionStatus;
    private String courseName;
    private String studentName;
    private String teacherName;
    private LocalDateTime createdAt;

    /** 当前房间的活跃成员 */
    private List<RoomMemberResponse> members;

    /** 当前用户在房间中的成员类型；管理员查看时为空 */
    private String myMemberType;
    /** 当前用户是否为负责教师（可邀请、可写最终答案） */
    private boolean canInvite;
    /** 当前用户是否可移除受邀成员 */
    private boolean canRemoveMember;
    /** 房间是否处于答疑中，只有该状态可发言、邀请 */
    private boolean answering;
}
