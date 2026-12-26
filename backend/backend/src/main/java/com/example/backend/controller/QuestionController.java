/*
 * 所属模块：问题与接单 F02、F03
 * 文件职责：问题发布、列表、详情、撤回与教师接单。
 * 对应计划：plan.md 第8—9步。
 * 编写说明：只处理HTTP输入输出，具体业务交给service，不在控制器重复实现权限规则。
 */
package com.example.backend.controller;

import com.example.backend.common.ApiResponse;
import com.example.backend.common.PageResult;
import com.example.backend.dto.request.CreateQuestionRequest;
import com.example.backend.dto.request.QuestionQueryRequest;
import com.example.backend.dto.response.QuestionDetailResponse;
import com.example.backend.dto.response.QuestionSummaryResponse;
import com.example.backend.model.Question;
import com.example.backend.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    /** 发布问题（仅学生）。 */
    @PostMapping
    public ApiResponse<Map<String, Long>> create(@Valid @RequestBody CreateQuestionRequest request) {
        Long id = questionService.create(request);
        return ApiResponse.success(Map.of("id", id));
    }

    /** 问题大厅：分页 + 课程/状态筛选，只返回公开摘要。 */
    @GetMapping
    public ApiResponse<PageResult<QuestionSummaryResponse>> list(QuestionQueryRequest query) {
        return ApiResponse.success(questionService.list(query));
    }

    /** 我的问题（当前学生）。 */
    @GetMapping("/mine")
    public ApiResponse<List<Question>> mine() {
        return ApiResponse.success(questionService.myQuestions());
    }

    /** 教师待答问题。 */
    @GetMapping("/pending")
    public ApiResponse<List<Question>> pending() {
        return ApiResponse.success(questionService.pendingQuestions());
    }

    /** 教师负责的问题。 */
    @GetMapping("/teacher")
    public ApiResponse<List<Question>> teacherQuestions() {
        return ApiResponse.success(questionService.teacherQuestions());
    }

    /** 问题详情（带权限判断）。 */
    @GetMapping("/{id}")
    public ApiResponse<QuestionDetailResponse> detail(@PathVariable Long id) {
        return ApiResponse.success(questionService.detail(id));
    }

    /** 学生撤回本人待接单问题。 */
    @PutMapping("/{id}/withdraw")
    public ApiResponse<Void> withdraw(@PathVariable Long id) {
        questionService.withdraw(id);
        return ApiResponse.success();
    }

    /** 教师接单并建立答疑室。 */
    @PostMapping("/{id}/accept")
    public ApiResponse<Map<String, Long>> accept(@PathVariable Long id) {
        Long roomId = questionService.accept(id);
        return ApiResponse.success(Map.of("roomId", roomId));
    }
}
