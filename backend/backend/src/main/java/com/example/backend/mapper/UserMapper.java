/*
 * 所属模块：账号 F01
 * 文件职责：声明用户账号、密码、角色与启用状态的数据访问操作。
 * 对应计划：plan.md 第6.1及对应业务阶段步。
 * 编写说明：自行编写Mapper接口；SQL对应resources/mapper下的同名XML，不重复维护两套SQL。
 */
package com.example.backend.mapper;

import com.example.backend.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    int insert(User user);
    User selectByUsername(@Param("username") String username);
    User selectById(@Param("id") Long id);
    List<User> selectByRole(@Param("role") String role);
    int updateEnabled(@Param("id") Long id, @Param("enabled") Integer enabled);
}