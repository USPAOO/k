/*
 * 所属模块：问题与接单 F02、F03
 * 文件职责：发布、权限详情、分页筛选、撤回与正常顺序接单建房。
 * 对应计划：plan.md 第8—9步。
 * 编写说明：先直接编写业务服务；本阶段不额外建立Service接口与Impl双层。
 */
package com.example.backend.service;

import com.example.backend.common.BusinessException;
import com.example.backend.common.PageResult;
import com.example.backend.dto.request.CreateQuestionRequest;
import com.example.backend.dto.request.QuestionQueryRequest;
import com.example.backend.dto.response.QuestionDetailResponse;
import com.example.backend.dto.response.QuestionSummaryResponse;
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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class QuestionService {

    /** 每页最多条数，防止一次查询过多数据 */
    private static final int MAX_PAGE_SIZE = 50;

    private final QuestionMapper questionMapper;
    private final CourseMapper courseMapper;
    private final UserMapper userMapper;
    private final RoomMapper roomMapper;
    private final RoomMemberMapper roomMemberMapper;
    private final CurrentUser currentUser;

    public QuestionService(QuestionMapper questionMapper,
                           CourseMapper courseMapper,
                           UserMapper userMapper,
                           RoomMapper roomMapper,
                           RoomMemberMapper roomMemberMapper,
                           CurrentUser currentUser) {
        this.questionMapper = questionMapper;
        this.courseMapper = courseMapper;
        this.userMapper = userMapper;
        this.roomMapper = roomMapper;
        this.roomMemberMapper = roomMemberMapper;
        this.currentUser = currentUser;
    }

    // ===================== 发布 =====================

    /** 学生发布问题：student_id 取当前登录用户，初始状态 WAITING。 */
    @Transactional
    public Long create(CreateQuestionRequest request) {
        LoginUser loginUser = currentUser.require();
        if (!UserRole.STUDENT.getValue().equals(loginUser.getRole())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "只有学生可以发布问题");
        }

        // 课程必须存在且处于启用状态
        Course course = courseMapper.selectById(request.getCourseId());
        if (course == null || course.getEnabled() == null || course.getEnabled() != 1) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "课程不存在或已停用");
        }

        Question question = new Question();
        // 身份只取服务端 Session，不接受前端传入
        question.setStudentId(loginUser.getId());
        question.setTeacherId(null);
        question.setCourseId(course.getId());
        // 去掉首尾空白后保存
        question.setTitle(request.getTitle().trim());
        question.setContent(request.getContent().trim());
        question.setStatus(QuestionStatus.WAITING.getValue());

        questionMapper.insert(question);
        return question.getId();
    }

    // ===================== 列表 =====================

    /** 问题大厅：按课程、状态分页，只返回公开摘要，不含正文。 */
    public PageResult<QuestionSummaryResponse> list(QuestionQueryRequest query) {
        int page = normalizePage(query.getPage());
        int size = normalizeSize(query.getSize());
        int offset = (page - 1) * size;
        String status = normalizeStatus(query.getStatus());

        long total = questionMapper.countList(query.getCourseId(), status);
        List<QuestionSummaryResponse> list =
                questionMapper.selectSummaryList(query.getCourseId(), status, offset, size);
        return PageResult.of(list, total, page, size);
    }

    /** 我的问题：当前学生提出的问题，返回完整内容（本人可见）。 */
    public List<Question> myQuestions() {
        LoginUser loginUser = currentUser.require();
        return questionMapper.selectByStudentId(loginUser.getId());
    }

    /** 教师待答：状态为 WAITING 的问题，返回完整描述供教师判断。 */
    public List<Question> pendingQuestions() {
        LoginUser loginUser = currentUser.require();
        if (!UserRole.TEACHER.getValue().equals(loginUser.getRole())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "只有教师可以查看待答问题");
        }
        return questionMapper.selectList(null, QuestionStatus.WAITING.getValue(), 0, MAX_PAGE_SIZE);
    }

    /** 教师负责的问题。 */
    public List<Question> teacherQuestions() {
        LoginUser loginUser = currentUser.require();
        if (!UserRole.TEACHER.getValue().equals(loginUser.getRole())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "只有教师可以查看");
        }
        return questionMapper.selectByTeacherId(loginUser.getId());
    }

    // ===================== 详情 =====================

    /**
     * 问题详情，带权限判断：
     * - 提问学生本人：可见
     * - 教师：可见（待接单时需要完整描述才能判断是否接单）
     * - 管理员：可见
     * - 其他学生：拒绝，且不透露问题是否存在
     */
    public QuestionDetailResponse detail(Long id) {
        LoginUser loginUser = currentUser.require();
        Question question = questionMapper.selectById(id);
        if (question == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "问题不存在");
        }

        boolean isStudentOwner = question.getStudentId().equals(loginUser.getId());
        boolean isTeacher = UserRole.TEACHER.getValue().equals(loginUser.getRole());
        boolean isAdmin = UserRole.ADMIN.getValue().equals(loginUser.getRole());
        // 负责教师身份在 F03 接单后才有意义，这里一并放行
        boolean isAssignedTeacher = question.getTeacherId() != null
                && question.getTeacherId().equals(loginUser.getId());

        if (!isStudentOwner && !isTeacher && !isAdmin) {
            // 其他学生：不区分 404/403，避免探测问题是否存在
            throw new BusinessException(HttpStatus.NOT_FOUND, "问题不存在");
        }

        QuestionDetailResponse response = new QuestionDetailResponse();
        response.setId(question.getId());
        response.setStudentId(question.getStudentId());
        response.setTeacherId(question.getTeacherId());
        response.setCourseId(question.getCourseId());
        response.setTitle(question.getTitle());
        response.setContent(question.getContent());
        response.setStatus(question.getStatus());
        response.setCreatedAt(question.getCreatedAt());
        response.setResolvedAt(question.getResolvedAt());
        response.setClosedAt(question.getClosedAt());
        response.setCloseReason(question.getCloseReason());

        // 补充关联的显示名称
        User student = userMapper.selectById(question.getStudentId());
        response.setStudentName(student == null ? null : student.getDisplayName());
        if (question.getTeacherId() != null) {
            User teacher = userMapper.selectById(question.getTeacherId());
            response.setTeacherName(teacher == null ? null : teacher.getDisplayName());
        }
        Course course = courseMapper.selectById(question.getCourseId());
        response.setCourseName(course == null ? null : course.getName());

        // 允许的操作，前端据此显示按钮
        boolean waiting = QuestionStatus.WAITING.getValue().equals(question.getStatus());
        response.setCanWithdraw(waiting && isStudentOwner);
        response.setCanAccept(waiting && isTeacher && !isAssignedTeacher);

        return response;
    }

    // ===================== 撤回 =====================

    /** 学生撤回本人待接单问题：状态转 CLOSED 并记录原因。 */
    @Transactional
    public void withdraw(Long id) {
        LoginUser loginUser = currentUser.require();
        Question question = questionMapper.selectById(id);
        if (question == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "问题不存在");
        }
        if (!question.getStudentId().equals(loginUser.getId())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "只能撤回自己的问题");
        }
        if (!QuestionStatus.WAITING.getValue().equals(question.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "只有待接单的问题可以撤回");
        }

        Question update = new Question();
        update.setId(id);
        update.setStatus(QuestionStatus.CLOSED.getValue());
        update.setClosedAt(LocalDateTime.now());
        update.setCloseReason("学生撤回");
        questionMapper.updateStatus(update);
    }

    // ===================== 接单建房 =====================

    /**
     * 教师接单：写入负责教师、转 ANSWERING、建立唯一房间和两名初始成员。
     * 普通事务保证失败时不留半个房间；顺序重复请求按已有状态拒绝。
     */
    @Transactional
    public Long accept(Long id) {
        LoginUser loginUser = currentUser.require();
        if (!UserRole.TEACHER.getValue().equals(loginUser.getRole())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "只有教师可以接单");
        }

        Question question = questionMapper.selectById(id);
        if (question == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "问题不存在");
        }
        if (!QuestionStatus.WAITING.getValue().equals(question.getStatus())
                || question.getTeacherId() != null) {
            throw new BusinessException(HttpStatus.CONFLICT, "该问题已被接单或不可接单");
        }

        // 条件更新：仅 WAITING 且 teacher_id 为空时成功
        int updated = questionMapper.accept(id, loginUser.getId());
        if (updated != 1) {
            throw new BusinessException(HttpStatus.CONFLICT, "该问题已被接单或不可接单");
        }

        Room room = new Room();
        room.setQuestionId(id);
        roomMapper.insert(room);

        // 提问学生成员
        RoomMember questioner = new RoomMember();
        questioner.setRoomId(room.getId());
        questioner.setUserId(question.getStudentId());
        questioner.setMemberType(MemberType.QUESTIONER.getValue());
        roomMemberMapper.insert(questioner);

        // 负责教师成员
        RoomMember teacher = new RoomMember();
        teacher.setRoomId(room.getId());
        teacher.setUserId(loginUser.getId());
        teacher.setMemberType(MemberType.TEACHER.getValue());
        roomMemberMapper.insert(teacher);

        return room.getId();
    }

    // ===================== 工具方法 =====================

    /** 页码至少为 1。 */
    private int normalizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    /** 每页条数限制在 1—50。 */
    private int normalizeSize(Integer size) {
        if (size == null || size < 1) {
            return 10;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }

    /** 状态为空或空字符串时视为不过滤；非法状态由数据库查询自然返回空列表。 */
    private String normalizeStatus(String status) {
        return status == null || status.isBlank() ? null : status.trim();
    }
}
