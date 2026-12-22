/*
 * 所属模块：最终答案 F07
 * 文件职责：声明问题最终答案、负责教师及更新时间的数据访问操作。
 * 对应计划：plan.md 第6.1及对应业务阶段步。
 * 编写说明：自行编写Mapper接口；SQL对应resources/mapper下的同名XML，不重复维护两套SQL。
 */
package com.example.backend.mapper;

import com.example.backend.model.FinalAnswer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

@Mapper
public interface FinalAnswerMapper {

    /** 新增答案。 */
    int insert(FinalAnswer finalAnswer);

    /** 按主键查询答案。 */
    FinalAnswer selectById(@Param("id") Long id);

    /** 按问题 ID 查询当前答案（一个问题一个当前答案）。 */
    FinalAnswer selectByQuestionId(@Param("questionId") Long questionId);

    /** 更新答案内容与更新时间。 */
    int updateContent(@Param("id") Long id,
                      @Param("content") String content,
                      @Param("updatedAt") LocalDateTime updatedAt);
}