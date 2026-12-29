/*
 * 所属模块：成员邀请 F05
 * 文件职责：负责教师按用户名邀请学生加入，以及移除受邀成员。
 * 对应计划：plan.md 第10步。
 * 编写说明：只处理HTTP输入输出，具体业务交给service，不在控制器重复实现权限规则。
 */
package com.example.backend.controller;

import com.example.backend.common.ApiResponse;
import com.example.backend.dto.request.InviteStudentRequest;
import com.example.backend.service.InvitationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
public class InvitationController {

    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    /** 负责教师按用户名邀请学生加入房间。 */
    @PostMapping("/{roomId}/invitations")
    public ApiResponse<Void> invite(@PathVariable Long roomId,
                                    @Valid @RequestBody InviteStudentRequest request) {
        invitationService.inviteStudent(roomId, request);
        return ApiResponse.success();
    }

    /** 负责教师移除受邀学生（成员ID）。 */
    @DeleteMapping("/{roomId}/members/{memberId}")
    public ApiResponse<Void> removeMember(@PathVariable Long roomId,
                                          @PathVariable Long memberId) {
        invitationService.removeMember(roomId, memberId);
        return ApiResponse.success();
    }
}
