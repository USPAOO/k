/*
 * 所属模块：认证 F01
 * 文件职责：学生注册、登录相关业务、当前用户及退出处理。
 * 对应计划：plan.md 第7步。
 * 编写说明：先直接编写业务服务；本阶段不额外建立Service接口与Impl双层。
 */
package com.example.backend.service;

import com.example.backend.common.BusinessException;
import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.CurrentUserResponse;
import com.example.backend.mapper.UserMapper;
import com.example.backend.model.User;
import com.example.backend.security.CurrentUser;
import com.example.backend.security.LoginUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证业务：
 * 注册固定为学生角色；登录交由 AuthenticationManager 校验；
 * 当前用户信息从已认证的 SecurityContext 取得，不接受客户端传入的身份。
 */
@Service
public class AuthService {

    private static final String ROLE_STUDENT = "STUDENT";

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CurrentUser currentUser;

    public AuthService(UserMapper userMapper,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       CurrentUser currentUser) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.currentUser = currentUser;
    }

    /** 学生注册：用户名唯一，角色固定为 STUDENT，不能通过注册创建教师或管理员。 */
    @Transactional
    public void register(RegisterRequest request) {
        String username = request.getUsername().trim();
        if (userMapper.selectByUsername(username) != null) {
            throw new BusinessException(HttpStatus.CONFLICT, "用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setDisplayName(request.getDisplayName().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(ROLE_STUDENT);
        userMapper.insert(user);
    }

    /**
     * 登录：交给 AuthenticationManager（内部使用 DatabaseUserDetailsService + PasswordEncoder）。
     * 停用账号会被 UserDetails 的 isEnabled() 拒绝。失败统一提示，不区分账号不存在或密码错误。
     */
    public LoginUser login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername().trim(), request.getPassword()));
            return (LoginUser) authentication.getPrincipal();
        } catch (AuthenticationException e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "用户名或密码错误，或账号已停用");
        }
    }

    /** 当前登录用户信息。 */
    public CurrentUserResponse currentUserInfo() {
        LoginUser loginUser = currentUser.require();
        return new CurrentUserResponse(
                loginUser.getId(),
                loginUser.getUsername(),
                loginUser.getDisplayName(),
                loginUser.getRole(),
                loginUser.isEnabled());
    }
}
