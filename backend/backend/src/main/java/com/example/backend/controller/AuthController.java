/*
 * 所属模块：认证 F01
 * 文件职责：注册、登录相关入口、CSRF令牌、当前用户与退出；和Security配置统一职责。
 * 对应计划：plan.md 第7步。
 * 编写说明：只处理HTTP输入输出，具体业务交给service，不在控制器重复实现权限规则。
 */
package com.example.backend.controller;

import com.example.backend.common.ApiResponse;
import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.CurrentUserResponse;
import com.example.backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 取得 CSRF 令牌：强制解析一次，使令牌写入 Cookie 并出现在响应中。 */
    @GetMapping("/csrf")
    public ApiResponse<Map<String, String>> csrf(HttpServletRequest request) {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (token != null) {
            token.getToken(); // 触发懒加载
        }
        return ApiResponse.success(Map.of(
                "headerName", token == null ? "X-XSRF-TOKEN" : token.getHeaderName(),
                "token", token == null ? "" : token.getToken()));
    }

    /** 学生注册。 */
    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.success();
    }

    /*
     * POST /api/auth/login 由 Security 过滤器链中的 JsonUsernamePasswordAuthenticationFilter 处理，
     * 不在此控制器中重复实现，避免出现两套登录入口。
     */

    /*
     * POST /api/auth/logout 由 Security 的 LogoutFilter 处理，成功后返回 JSON。
     */

    /** 当前登录用户信息。 */
    @GetMapping("/me")
    public ApiResponse<CurrentUserResponse> me() {
        return ApiResponse.success(authService.currentUserInfo());
    }
}
