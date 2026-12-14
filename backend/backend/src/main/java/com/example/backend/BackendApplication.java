/*
 * 所属模块：后端启动
 * 文件职责：Spring Boot应用启动入口。
 * 对应计划：plan.md 第4步。
 * 编写说明：保留已有初始化内容；后续由本人逐步修改。
 */

package com.example.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}
