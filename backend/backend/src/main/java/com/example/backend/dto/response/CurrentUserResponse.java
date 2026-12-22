/*
 * 所属模块：认证 F01
 * 文件职责：当前账号ID、显示信息、角色及启用状态。
 * 对应计划：plan.md 第7.7步。
 */
package com.example.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CurrentUserResponse {
    private Long id;
    private String username;
    private String displayName;
    private String role;
    private boolean enabled;
}
