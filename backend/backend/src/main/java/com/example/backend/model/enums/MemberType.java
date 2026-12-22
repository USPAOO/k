/*
 * 所属模块：成员 F05
 * 文件职责：提问学生、负责教师和受邀学生的成员类型。
 * 对应计划：plan.md 第5.3—5.7步。
 */
package com.example.backend.model.enums;

public enum MemberType {
    QUESTIONER("QUESTIONER", "提问学生"),
    TEACHER("TEACHER", "负责教师"),
    INVITED("INVITED", "受邀学生");

    private final String value;
    private final String description;

    MemberType(String value, String description) {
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
