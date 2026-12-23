/*
 * 所属模块：问题 F02
 * 文件职责：课程、标题与问题正文输入。
 * 对应计划：plan.md 第8步。
 */
package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateQuestionRequest {

    @NotNull(message = "请选择课程")
    private Long courseId;

    @NotBlank(message = "标题不能为空")
    @Size(min = 5, max = 100, message = "标题长度需为5—100个字符")
    private String title;

    @NotBlank(message = "问题内容不能为空")
    @Size(min = 10, max = 5000, message = "问题内容长度需为10—5000个字符")
    private String content;
}
