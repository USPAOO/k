/*
 * 所属模块：房间邀请 F05
 * 文件职责：教师邀请学生加入房间的输入（用户名）。
 * 对应计划：plan.md 第10步。
 */
package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class InviteStudentRequest {

    @NotBlank(message = "请输入学生用户名")
    @Size(max = 50, message = "用户名不能超过50个字符")
    private String username;
}
