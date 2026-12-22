/*
 * 所属模块：课程 F02
 * 文件职责：声明课程名称、启用状态及数据库字段的数据访问操作。
 * 对应计划：plan.md 第6.1及对应业务阶段步。
 * 编写说明：自行编写Mapper接口；SQL对应resources/mapper下的同名XML，不重复维护两套SQL。
 */
package com.example.backend.mapper;

import com.example.backend.model.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseMapper {

    /** 新增课程。 */
    int insert(Course course);

    /** 按主键查询课程。 */
    Course selectById(@Param("id") Long id);

    /** 查询启用中的课程（停用后不可用于新问题）。 */
    List<Course> selectEnabled();

    /** 更新课程启用状态。 */
    int updateEnabled(@Param("id") Long id, @Param("enabled") Integer enabled);
}