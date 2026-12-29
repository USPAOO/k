/*
 * 所属模块：邀请与成员 F05
 * 文件职责：按用户名邀请学生加入房间、移除受邀学生，以及房间权限校验公用方法。
 * 对应计划：plan.md 第10步。
 * 编写说明：直接编写业务服务，不额外建立Service接口与Impl双层；
 *           按任务书与开题报告实现最简邀请，不使用邀请令牌、过期和人数上限。
 */
package com.example.backend.service;

import com.example.backend.common.BusinessException;
import com.example.backend.dto.request.InviteStudentRequest;
import com.example.backend.mapper.QuestionMapper;
import com.example.backend.mapper.RoomMapper;
import com.example.backend.mapper.RoomMemberMapper;
import com.example.backend.mapper.UserMapper;
import com.example.backend.model.Question;
import com.example.backend.model.Room;
import com.example.backend.model.RoomMember;
import com.example.backend.model.User;
import com.example.backend.model.enums.MemberType;
import com.example.backend.model.enums.QuestionStatus;
import com.example.backend.model.enums.UserRole;
import com.example.backend.security.CurrentUser;
import com.example.backend.security.LoginUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class InvitationService {

    private final RoomMapper roomMapper;
    private final RoomMemberMapper roomMemberMapper;
    private final QuestionMapper questionMapper;
    private final UserMapper userMapper;
    private final CurrentUser currentUser;

    public InvitationService(RoomMapper roomMapper,
                             RoomMemberMapper roomMemberMapper,
                             QuestionMapper questionMapper,
                             UserMapper userMapper,
                             CurrentUser currentUser) {
        this.roomMapper = roomMapper;
        this.roomMemberMapper = roomMemberMapper;
        this.questionMapper = questionMapper;
        this.userMapper = userMapper;
        this.currentUser = currentUser;
    }

    /**
     * 教师按用户名邀请学生加入房间。
     * 仅负责教师、答疑中可操作；被邀请者必须是启用的学生，且不在房间中。
     */
    public void inviteStudent(Long roomId, InviteStudentRequest request) {
        LoginUser teacher = currentUser.require();
        RoomMember teacherMember = requireResponsibleTeacher(roomId, teacher.getId());
        Room room = roomMapper.selectById(roomId);
        requireAnswering(room);

        User student = userMapper.selectByUsername(request.getUsername().trim());
        if (student == null || !UserRole.STUDENT.getValue().equals(student.getRole())
                || student.getEnabled() == null || student.getEnabled() != 1) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "学生不存在或已停用");
        }
        // 已加入过（含被移除的）不能重复插入，联合唯一约束也保证不会重复
        RoomMember existing = roomMemberMapper.selectByRoomIdAndUserId(roomId, student.getId());
        if (existing != null) {
            throw new BusinessException(HttpStatus.CONFLICT, "该学生已在房间中");
        }

        RoomMember member = new RoomMember();
        member.setRoomId(roomId);
        member.setUserId(student.getId());
        member.setMemberType(MemberType.INVITED.getValue());
        roomMemberMapper.insert(member);
    }

    /** 教师移除受邀学生：只改 active=0，保留成员历史；提问人和教师不能移除。 */
    public void removeMember(Long roomId, Long memberId) {
        LoginUser teacher = currentUser.require();
        requireResponsibleTeacher(roomId, teacher.getId());
        Room room = roomMapper.selectById(roomId);
        requireAnswering(room);

        RoomMember target = roomMemberMapper.selectById(memberId);
        if (target == null || !roomId.equals(target.getRoomId())
                || target.getActive() == null || target.getActive() != 1) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "成员不存在或已移除");
        }
        if (!MemberType.INVITED.getValue().equals(target.getMemberType())) {
            throw new BusinessException(HttpStatus.CONFLICT, "不能移除提问学生或负责教师");
        }
        roomMemberMapper.updateActive(target.getId(), 0);
    }

    /**
     * 校验当前用户是该房间的负责教师；非成员返回 404，成员但不是负责教师返回 403。
     * 供邀请、移除以及后续聊天/答案接口复用。
     */
    public RoomMember requireResponsibleTeacher(Long roomId, Long userId) {
        RoomMember member = requireActiveMember(roomId, userId);
        if (!MemberType.TEACHER.getValue().equals(member.getMemberType())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "只有负责教师可以操作");
        }
        return member;
    }

    /** 校验当前用户是房间活跃成员；非成员一律 404，不透露房间是否存在。 */
    public RoomMember requireActiveMember(Long roomId, Long userId) {
        RoomMember member = roomMemberMapper.selectByRoomIdAndUserId(roomId, userId);
        if (member == null || member.getActive() == null || member.getActive() != 1) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "房间不存在");
        }
        return member;
    }

    /** 校验房间对应的问题仍在答疑中，结单后不再允许成员变更。 */
    public void requireAnswering(Room room) {
        if (room == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "房间不存在");
        }
        Question question = questionMapper.selectById(room.getQuestionId());
        if (question == null || !QuestionStatus.ANSWERING.getValue().equals(question.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "问题已结单，房间为只读状态");
        }
    }
}
