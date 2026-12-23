/*
 * 所属模块：问题 F02
 * 文件职责：课程、状态、分页等筛选输入。
 * 对应计划：plan.md 第8步。
 */
package com.example.backend.dto.request;

import lombok.Data;

@Data
public class QuestionQueryRequest {

    /** 课程筛选，可空 */
    private Long courseId;
    /** 状态筛选：WAITING/ANSWERING/RESOLVED/CLOSED，可空 */
    private String status;
    /** 页码，从 1 开始 */
    private Integer page = 1;
    /** 每页条数，服务端会限制上限 */
    private Integer size = 10;
}
