/*
 * 所属模块：认证与安全 F01
 * 文件职责：处理登录成功失败、未登录、权限不足及退出的响应与连接清理。
 * 对应计划：plan.md 第7.4—7.8步。
 */
package com.example.backend.security;

import com.example.backend.common.ApiResponse;
import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一认证相关事件的 JSON 响应，避免默认跳转登录页。
 * 登录成功后返回身份信息与最新 CSRF 令牌，前端据此更新请求头。
 */
@Component
public class AuthenticationResponseHandler implements
        AuthenticationSuccessHandler,
        AuthenticationFailureHandler,
        AuthenticationEntryPoint,
        AccessDeniedHandler,
        LogoutSuccessHandler {

    private final ObjectMapper objectMapper;

    public AuthenticationResponseHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        Map<String, Object> data = new LinkedHashMap<>();
        if (authentication.getPrincipal() instanceof LoginUser loginUser) {
            data.put("id", loginUser.getId());
            data.put("username", loginUser.getUsername());
            data.put("displayName", loginUser.getDisplayName());
            data.put("role", loginUser.getRole());
        }
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            data.put("csrfToken", csrfToken.getToken());
        }
        write(response, HttpServletResponse.SC_OK, ApiResponse.success(data));
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        // 不暴露账号是否存在、密码是否正确等内部细节
        write(response, HttpServletResponse.SC_UNAUTHORIZED, ApiResponse.error(401, "用户名或密码错误"));
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        write(response, HttpServletResponse.SC_UNAUTHORIZED, ApiResponse.error(401, "未登录或登录已失效"));
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        write(response, HttpServletResponse.SC_FORBIDDEN, ApiResponse.error(403, "权限不足"));
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request,
                                HttpServletResponse response,
                                Authentication authentication) throws IOException {
        write(response, HttpServletResponse.SC_OK, ApiResponse.success());
    }

    /** 认证相关响应同样使用统一的 {code, message, data} 结构。 */
    private void write(HttpServletResponse response, int status, ApiResponse<?> body) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), body);
    }
}
