/*
 * 所属模块：课程管理 F02、F08
 * 文件职责：启用课程查询、创建修改及停用。
 * 对应计划：plan.md 第8、13步。
 * 编写说明：先直接编写业务服务；本阶段不额外建立Service接口与Impl双层。
 */
package com.example.backend.service;

import com.example.backend.mapper.CourseMapper;
import com.example.backend.model.Course;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseMapper courseMapper;

    public CourseService(CourseMapper courseMapper) {
        this.courseMapper = courseMapper;
    }

    /** 查询启用中的课程（发布问题、筛选下拉框使用）。 */
    public List<Course> listEnabled() {
        return courseMapper.selectEnabled();
    }
}
