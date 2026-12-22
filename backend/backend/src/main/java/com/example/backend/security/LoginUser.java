/*
 * 所属模块：认证与安全 F01
 * 文件职责：表示认证后的账号身份与角色，不携带密码。
 * 对应计划：plan.md 第7.3、7.7步。
 */
package com.example.backend.security;

import com.example.backend.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class LoginUser implements UserDetails {

    private final Long id;
    private final String username;
    private final String displayName;
    private final String password;
    private final String role;       // STUDENT / TEACHER / ADMIN，与数据库字段一致
    private final boolean enabled;

    public LoginUser(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.displayName = user.getDisplayName();
        this.password = user.getPassword();
        this.role = user.getRole();
        this.enabled = Integer.valueOf(1).equals(user.getEnabled());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Spring Security 要求角色以 ROLE_ 前缀
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase(Locale.ROOT)));
    }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return username; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return enabled; }

    // getter for id, displayName, role（供后续接口使用）
    public Long getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getRole() { return role; }
}