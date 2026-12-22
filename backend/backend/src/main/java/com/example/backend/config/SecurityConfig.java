/*
 * 所属模块：认证与安全 F01
 * 文件职责：配置Session认证、角色访问与CSRF保护。
 * 对应计划：plan.md 第7.3—7.5步。
 */
package com.example.backend.config;

import com.example.backend.security.AuthenticationResponseHandler;
import com.example.backend.security.JsonUsernamePasswordAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import tools.jackson.databind.ObjectMapper;

/**
 * F01 认证与权限配置：
 * 1. Session 认证（不使用 Basic/表单默认登录页），登录入口为 JSON 的 /api/auth/login；
 * 2. 保留 CSRF 保护，令牌放在可被前端读取的 XSRF-TOKEN Cookie 中；
 * 3. 未登录、权限不足、登录成功失败、退出统一返回 JSON。
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final AuthenticationResponseHandler authenticationResponseHandler;
    private final ObjectMapper objectMapper;

    public SecurityConfig(UserDetailsService userDetailsService,
                          AuthenticationResponseHandler authenticationResponseHandler,
                          ObjectMapper objectMapper) {
        this.userDetailsService = userDetailsService;
        this.authenticationResponseHandler = authenticationResponseHandler;
        this.objectMapper = objectMapper;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return rawPassword == null ? null : rawPassword.toString();
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return rawPassword != null && encodedPassword != null
                        && encodedPassword.contentEquals(rawPassword);
            }
        };
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationManager authenticationManager) throws Exception {
        JsonUsernamePasswordAuthenticationFilter loginFilter =
                new JsonUsernamePasswordAuthenticationFilter(authenticationManager, objectMapper);
        loginFilter.setAuthenticationSuccessHandler(authenticationResponseHandler);
        loginFilter.setAuthenticationFailureHandler(authenticationResponseHandler);
        // Spring Security 7 默认只保存到请求属性，这里改为保存到 Session，并启用会话固定保护
        loginFilter.setSecurityContextRepository(new HttpSessionSecurityContextRepository());
        loginFilter.setSessionAuthenticationStrategy(new ChangeSessionIdAuthenticationStrategy());

        // 令牌写入 Cookie，前端读取后放入 X-CSRF-TOKEN 请求头
        CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        CsrfTokenRequestAttributeHandler csrfRequestHandler = new CsrfTokenRequestAttributeHandler();

        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfRepository)
                        .csrfTokenRequestHandler(csrfRequestHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        // 预检请求放行
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // 登录、注册、获取 CSRF 令牌无需登录
                        .requestMatchers("/api/auth/login", "/api/auth/register", "/api/auth/csrf").permitAll()
                        // 管理接口仅管理员
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // 教师接口仅教师
                        .requestMatchers("/api/teacher/**").hasRole("TEACHER")
                        // 其余接口（含 /api/auth/me、/api/auth/logout）需登录
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationResponseHandler)
                        .accessDeniedHandler(authenticationResponseHandler)
                )
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(authenticationResponseHandler)
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID", "XSRF-TOKEN")
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )
                // 关闭默认表单登录与 Basic 认证，统一走 JSON 登录
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .addFilterAt(loginFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
