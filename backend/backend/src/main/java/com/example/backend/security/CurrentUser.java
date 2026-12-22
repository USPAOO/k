/*
 * 所属模块：认证与安全 F01
 * 文件职责：从受信任的认证上下文取得当前用户。
 * 对应计划：plan.md 第7.7、11.1步。
 */
package com.example.backend.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 统一从 SecurityContext 读取当前登录身份。
 * 只信任服务端认证结果，不接受客户端传入的用户ID或角色。
 */
@Component
public class CurrentUser {

    /** 当前已登录用户；匿名或未登录时为空。 */
    public Optional<LoginUser> find() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof LoginUser loginUser) {
            return Optional.of(loginUser);
        }
        // 匿名认证的 principal 是字符串 "anonymousUser"，同样视为未登录
        return Optional.empty();
    }

    /** 当前已登录用户；未登录时抛出 AccessDeniedException。 */
    public LoginUser require() {
        return find().orElseThrow(() -> new AccessDeniedException("未登录或登录已失效"));
    }

    /** 当前用户ID；未登录时抛出 AccessDeniedException。 */
    public Long requireId() {
        return require().getId();
    }

    /** 当前用户是否拥有指定角色，例如 STUDENT、TEACHER、ADMIN。 */
    public boolean hasRole(String role) {
        return find()
                .map(loginUser -> loginUser.getRole().equalsIgnoreCase(role))
                .orElse(false);
    }
}
