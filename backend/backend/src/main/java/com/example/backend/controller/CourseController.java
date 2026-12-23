/*
 * 所属模块：课程 F02
 * 文件职责：对登录用户提供启用课程查询。
 * 对应计划：plan.md 第8步。
 * 编写说明：只处理HTTP输入输出，具体业务交给service，不在控制器重复实现权限规则。
 */
package com.example.backend.controller;

import com.example.backend.common.ApiResponse;
import com.example.backend.model.Course;
import com.example.backend.service.CourseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /** 启用课程列表，登录后即可访问。 */
    @GetMapping
    public ApiResponse<List<Course>> listEnabled() {
        return ApiResponse.success(courseService.listEnabled());
    }
}
