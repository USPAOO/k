/*
 * 所属模块：问题状态 F03
 * 文件职责：待接单、答疑中、已解决、已关闭状态。
 * 对应计划：plan.md 第5.3—5.7步。
 */
package com.example.backend.model.enums;

public enum QuestionStatus {
    WAITING("WAITING", "待接单"),
    ANSWERING("ANSWERING", "答疑中"),
    RESOLVED("RESOLVED", "已解决"),
    CLOSED("CLOSED", "已关闭");

    private final String value;
    private final String description;

    QuestionStatus(String value, String description) {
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
