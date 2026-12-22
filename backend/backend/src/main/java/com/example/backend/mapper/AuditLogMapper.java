/*
 * 所属模块：管理审计 F08
 * 文件职责：声明操作者、动作、对象、原因与时间的数据访问操作。
 * 对应计划：plan.md 第6.1及对应业务阶段步。
 * 编写说明：自行编写Mapper接口；SQL对应resources/mapper下的同名XML，不重复维护两套SQL。
 */
package com.example.backend.mapper;

import com.example.backend.model.AuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AuditLogMapper {

    /** 新增审计日志。 */
    int insert(AuditLog auditLog);

    /** 按主键查询审计日志。 */
    AuditLog selectById(@Param("id") Long id);

    /** 按操作对象查询处置记录（状态/成员/管理读取）。 */
    List<AuditLog> selectByTarget(@Param("targetType") String targetType,
                                  @Param("targetId") Long targetId);

    /** 按操作者查询其操作记录。 */
    List<AuditLog> selectByActorId(@Param("actorId") Long actorId);
}