/*
 * 所属模块：账号角色 F01
 * 文件职责：学生、教师、管理员角色。
 * 对应计划：plan.md 第5.3—5.7步。
 */
package com.example.backend.model.enums;

public enum UserRole {
    STUDENT("STUDENT", "学生"),
    TEACHER("TEACHER", "教师"),
    ADMIN("ADMIN", "管理员");

    private final String value;
    private final String description;

    UserRole(String value, String description) {
        this.value = value;
        this.description = description;
    }

    public String getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }
}
