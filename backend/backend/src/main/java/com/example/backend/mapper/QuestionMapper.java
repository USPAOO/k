/*
 * 所属模块：问题与接单 F02、F03
 * 文件职责：声明问题正文、提问者、负责教师、状态与相关时间的数据访问操作。
 * 对应计划：plan.md 第6.1及对应业务阶段步。
 * 编写说明：自行编写Mapper接口；SQL对应resources/mapper下的同名XML，不重复维护两套SQL。
 */
package com.example.backend.mapper;

import com.example.backend.model.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QuestionMapper {

    /** 新增问题。 */
    int insert(Question question);

    /** 按主键查询问题。 */
    Question selectById(@Param("id") Long id);

    /**
     * 课程 + 状态 + 创建时间 列表查询，命中 (course_id, status, created_at) 联合索引。
     * 两个条件均可为空，为空时不参与过滤。
     */
    List<Question> selectList(@Param("courseId") Long courseId,
                              @Param("status") String status,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    /** 状态流转：只更新传入的非空字段（status/resolvedAt/closedAt/closeReason）。 */
    int updateStatus(Question question);

    /** 教师接单：写入负责教师并转为ANSWERING，仅待接单状态可成功。 */
    int accept(@Param("id") Long id, @Param("teacherId") Long teacherId);

    /** 查询某学生提出的问题。 */
    List<Question> selectByStudentId(@Param("studentId") Long studentId);

    /** 查询某教师负责的问题。 */
    List<Question> selectByTeacherId(@Param("teacherId") Long teacherId);

    /** 统计列表条件的问题总数（与 selectList 条件一致）。 */
    long countList(@Param("courseId") Long courseId, @Param("status") String status);

    /** 问题大厅摘要列表：关联课程名和提问学生显示名，不含正文。 */
    List<com.example.backend.dto.response.QuestionSummaryResponse> selectSummaryList(
            @Param("courseId") Long courseId,
            @Param("status") String status,
            @Param("offset") int offset,
            @Param("limit") int limit);
}