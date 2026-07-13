package com.sqnu.server.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 自定义 UserDetails 实现
 * <p>封装系统用户信息供 Spring Security 使用</p>
 *
 * @author 商丘市智能农田管理系统
 */
public class CustomUserDetails implements UserDetails {

    /** 用户ID */
    private final Long id;

    /** 用户名 */
    private final String username;

    /** 密码 (BCrypt加密) */
    private final String password;

    /** 真实姓名 */
    private final String realName;

    /** 权限列表 */
    private final Set<SimpleGrantedAuthority> authorities;

    /** 所属部门ID */
    private final Long deptId;

    /** 所属行政区划编码 */
    private final String districtCode;

    /** 是否系统管理员 */
    private final boolean isAdmin;

    /** 账号状态: 1=正常, 0=停用 */
    private final Integer status;

    public CustomUserDetails(Long id, String username, String password, String realName,
                             Set<String> roles, Long deptId, String districtCode,
                             boolean isAdmin, Integer status) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toSet());
        this.deptId = deptId;
        this.districtCode = districtCode;
        this.isAdmin = isAdmin;
        this.status = status;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    // ==================== 账号状态检查 ====================

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return status != null && status == 1;
    }

    // ==================== 自定义字段Getter ====================

    public Long getId() {
        return id;
    }

    public String getRealName() {
        return realName;
    }

    public Long getDeptId() {
        return deptId;
    }

    public String getDistrictCode() {
        return districtCode;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public Integer getStatus() {
        return status;
    }
}
