/*
 * 所属模块：消息记录 F06
 * 文件职责：声明数据库消息ID、房间、发送者、文字内容及隐藏状态的数据访问操作。
 * 对应计划：plan.md 第6.1及对应业务阶段步。
 * 编写说明：自行编写Mapper接口；SQL对应resources/mapper下的同名XML，不重复维护两套SQL。
 */
package com.example.backend.mapper;

import com.example.backend.model.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MessageMapper {

    /** 新增消息。 */
    int insert(Message message);

    /** 按主键查询消息。 */
    Message selectById(@Param("id") Long id);

    /**
     * 按房间分页查询消息（hidden=0）。
     * 排序 created_at ASC, id ASC，保证时间相同时以 ID 作稳定次序。
     */
    List<Message> selectByRoomId(@Param("roomId") Long roomId,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    /** 更新消息隐藏状态（管理处置）。 */
    int updateHidden(@Param("id") Long id, @Param("hidden") Integer hidden);
}