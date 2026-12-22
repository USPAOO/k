/*
 * 所属模块：成员邀请 F05
 * 文件职责：声明令牌哈希、有效期、使用人和使用时间的数据访问操作。
 * 对应计划：plan.md 第6.1及对应业务阶段步。
 * 编写说明：自行编写Mapper接口；SQL对应resources/mapper下的同名XML，不重复维护两套SQL。
 */
package com.example.backend.mapper;

import com.example.backend.model.RoomInvitation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

@Mapper
public interface RoomInvitationMapper {

    /** 新增邀请。 */
    int insert(RoomInvitation invitation);

    /** 按主键查询邀请。 */
    RoomInvitation selectById(@Param("id") Long id);

    /** 按令牌哈希查询邀请，用于加入时校验。 */
    RoomInvitation selectByTokenHash(@Param("tokenHash") String tokenHash);

    /**
     * 标记邀请已使用（一次使用）。
     * XML 中带 used_by IS NULL 条件，并发下仅首次更新成功。
     */
    int markUsed(@Param("id") Long id,
                 @Param("usedBy") Long usedBy,
                 @Param("usedAt") LocalDateTime usedAt);
}