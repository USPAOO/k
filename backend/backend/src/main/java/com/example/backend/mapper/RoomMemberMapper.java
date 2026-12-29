/*
 * 所属模块：房间成员 F05
 * 文件职责：声明成员类型、加入时间及活跃状态的数据访问操作。
 * 对应计划：plan.md 第6.1及对应业务阶段步。
 * 编写说明：自行编写Mapper接口；SQL对应resources/mapper下的同名XML，不重复维护两套SQL。
 */
package com.example.backend.mapper;

import com.example.backend.model.RoomMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoomMemberMapper {

    /** 新增成员。 */
    int insert(RoomMember roomMember);

    /** 按主键查询成员（移除时校验成员身份）。 */
    RoomMember selectById(@Param("id") Long id);

    /** 查询房间内活跃成员（active=1）。 */
    List<RoomMember> selectByRoomId(@Param("roomId") Long roomId);

    /** 按房间 + 用户查询成员，用于联合唯一约束判重。 */
    RoomMember selectByRoomIdAndUserId(@Param("roomId") Long roomId,
                                       @Param("userId") Long userId);

    /** 查询某用户当前活跃的所属房间（命中 用户 + active 索引）。 */
    List<RoomMember> selectActiveByUserId(@Param("userId") Long userId);

    /** 更新成员活跃状态（移除=置 0，保留历史）。 */
    int updateActive(@Param("id") Long id, @Param("active") Integer active);

    /** 统计房间活跃成员数，用于邀请前校验 10 人上限。 */
    int countActiveByRoomId(@Param("roomId") Long roomId);
}