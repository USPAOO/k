/*
 * 所属模块：认证与安全 F01
 * 文件职责：从 JSON 请求体读取用户名密码，交给 AuthenticationManager 认证。
 * 对应计划：plan.md 第7.4步。
 */
package com.example.backend.security;

import com.example.backend.dto.request.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.AuthenticationConverter;
import tools.jackson.databind.ObjectMapper;

/**
 * 登录入口 /api/auth/login 使用 JSON 请求体 {username, password}。
 * 认证成功/失败的响应由 AuthenticationResponseHandler 处理，不在本类中写响应。
 */
public class JsonUsernamePasswordAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationConverter authenticationConverter;

    public JsonUsernamePasswordAuthenticationFilter(AuthenticationManager authenticationManager,
                                                    ObjectMapper objectMapper) {
        super(authenticationManager);
        this.authenticationConverter = new JsonLoginAuthenticationConverter(objectMapper);
        setFilterProcessesUrl("/api/auth/login");
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            throw new AuthenticationServiceException("登录仅支持 POST 请求");
        }
        Authentication authentication = authenticationConverter.convert(request);
        if (authentication == null) {
            throw new AuthenticationServiceException("请求体需包含 username 与 password");
        }
        return getAuthenticationManager().authenticate(authentication);
    }

    /** 把 JSON 请求体转换为 UsernamePasswordAuthenticationToken。 */
    private static final class JsonLoginAuthenticationConverter implements AuthenticationConverter {

        private final ObjectMapper objectMapper;

        private JsonLoginAuthenticationConverter(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
        }

        @Override
        public Authentication convert(HttpServletRequest request) {
            try {
                LoginRequest loginRequest = objectMapper.readValue(request.getInputStream(), LoginRequest.class);
                if (loginRequest == null
                        || loginRequest.getUsername() == null
                        || loginRequest.getPassword() == null) {
                    return null;
                }
                return new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername().trim(), loginRequest.getPassword());
            } catch (Exception e) {
                throw new AuthenticationServiceException("登录请求体格式错误", e);
            }
        }
    }
}
