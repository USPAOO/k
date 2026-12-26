/*
 * 所属模块：房间权限 F03、F05
 * 文件职责：房间详情、成员权限检查和可进入房间查询。
 * 对应计划：plan.md 第9—10步。
 * 编写说明：先直接编写业务服务；本阶段不额外建立Service接口与Impl双层。
 */
package com.example.backend.service;

import com.example.backend.common.BusinessException;
import com.example.backend.dto.response.RoomDetailResponse;
import com.example.backend.dto.response.RoomMemberResponse;
import com.example.backend.mapper.CourseMapper;
import com.example.backend.mapper.QuestionMapper;
import com.example.backend.mapper.RoomMapper;
import com.example.backend.mapper.RoomMemberMapper;
import com.example.backend.mapper.UserMapper;
import com.example.backend.model.Course;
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

import java.util.ArrayList;
import java.util.List;

@Service
public class RoomService {

    private final RoomMapper roomMapper;
    private final RoomMemberMapper roomMemberMapper;
    private final QuestionMapper questionMapper;
    private final UserMapper userMapper;
    private final CourseMapper courseMapper;
    private final CurrentUser currentUser;

    public RoomService(RoomMapper roomMapper,
                       RoomMemberMapper roomMemberMapper,
                       QuestionMapper questionMapper,
                       UserMapper userMapper,
                       CourseMapper courseMapper,
                       CurrentUser currentUser) {
        this.roomMapper = roomMapper;
        this.roomMemberMapper = roomMemberMapper;
        this.questionMapper = questionMapper;
        this.userMapper = userMapper;
        this.courseMapper = courseMapper;
        this.currentUser = currentUser;
    }

    /**
     * 房间详情：仅活跃成员或管理员可见。
     * 非成员一律返回 404，不透露房间是否存在。
     */
    public RoomDetailResponse detail(Long roomId) {
        LoginUser loginUser = currentUser.require();
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "房间不存在");
        }

        RoomMember myMember = roomMemberMapper.selectByRoomIdAndUserId(roomId, loginUser.getId());
        boolean isAdmin = UserRole.ADMIN.getValue().equals(loginUser.getRole());
        if ((myMember == null || myMember.getActive() == null || myMember.getActive() != 1) && !isAdmin) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "房间不存在");
        }

        Question question = questionMapper.selectById(room.getQuestionId());
        boolean answering = question != null
                && QuestionStatus.ANSWERING.getValue().equals(question.getStatus());

        RoomDetailResponse response = new RoomDetailResponse();
        response.setId(room.getId());
        response.setQuestionId(room.getQuestionId());
        response.setCreatedAt(room.getCreatedAt());
        response.setAnswering(answering);

        if (question != null) {
            response.setQuestionTitle(question.getTitle());
            response.setQuestionContent(question.getContent());
            response.setQuestionStatus(question.getStatus());
            User student = userMapper.selectById(question.getStudentId());
            response.setStudentName(student == null ? null : student.getDisplayName());
            if (question.getTeacherId() != null) {
                User teacher = userMapper.selectById(question.getTeacherId());
                response.setTeacherName(teacher == null ? null : teacher.getDisplayName());
            }
            Course course = courseMapper.selectById(question.getCourseId());
            response.setCourseName(course == null ? null : course.getName());
        }

        // 活跃成员列表
        List<RoomMember> members = roomMemberMapper.selectByRoomId(roomId);
        List<RoomMemberResponse> memberResponses = new ArrayList<>();
        for (RoomMember m : members) {
            User u = userMapper.selectById(m.getUserId());
            RoomMemberResponse item = new RoomMemberResponse();
            item.setId(m.getId());
            item.setUserId(m.getUserId());
            item.setUsername(u == null ? null : u.getUsername());
            item.setDisplayName(u == null ? null : u.getDisplayName());
            item.setMemberType(m.getMemberType());
            item.setJoinedAt(m.getJoinedAt());
            memberResponses.add(item);
        }
        response.setMembers(memberResponses);

        // 当前用户的权限标志：负责教师可邀请和移除受邀成员，且仅答疑中可操作
        boolean isTeacher = myMember != null
                && MemberType.TEACHER.getValue().equals(myMember.getMemberType());
        response.setMyMemberType(myMember == null ? null : myMember.getMemberType());
        response.setCanInvite(answering && isTeacher);
        response.setCanRemoveMember(answering && isTeacher);

        return response;
    }

    /** 本人可进入的房间列表（活跃成员身份）。 */
    public List<RoomDetailResponse> myRooms() {
        LoginUser loginUser = currentUser.require();
        List<RoomMember> memberships = roomMemberMapper.selectActiveByUserId(loginUser.getId());
        List<RoomDetailResponse> result = new ArrayList<>();
        for (RoomMember m : memberships) {
            result.add(detail(m.getRoomId()));
        }
        return result;
    }
}
