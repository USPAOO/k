/*
 * 所属模块：答疑室 F03、F04
 * 文件职责：声明问题对应的答疑室记录的数据访问操作。
 * 对应计划：plan.md 第6.1及对应业务阶段步。
 * 编写说明：自行编写Mapper接口；SQL对应resources/mapper下的同名XML，不重复维护两套SQL。
 */
package com.example.backend.mapper;

import com.example.backend.model.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RoomMapper {

    /** 新增答疑室。 */
    int insert(Room room);

    /** 按主键查询答疑室。 */
    Room selectById(@Param("id") Long id);

    /** 按问题 ID 查询答疑室（question_id 唯一，一个问题一个室）。 */
    Room selectByQuestionId(@Param("questionId") Long questionId);
}