package com.sqnu.server.security;

import com.sqnu.server.system.entity.SysRole;
import com.sqnu.server.system.entity.SysUser;
import com.sqnu.server.system.repository.SysUserRepository;
import com.sqnu.server.system.repository.SysUserRoleRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 自定义 UserDetailsService
 * <p>从数据库加载用户信息，供 Spring Security 认证使用</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final SysUserRepository sysUserRepository;
    private final SysUserRoleRepository sysUserRoleRepository;

    public CustomUserDetailsService(SysUserRepository sysUserRepository,
                                     SysUserRoleRepository sysUserRoleRepository) {
        this.sysUserRepository = sysUserRepository;
        this.sysUserRoleRepository = sysUserRoleRepository;
    }

    /**
     * 根据用户名加载用户详情
     *
     * @param username 用户名
     * @return UserDetails
     * @throws UsernameNotFoundException 用户不存在或已停用
     */
    @Override
    @Transactional(readOnly = true)
    public CustomUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 查询用户
        SysUser user = sysUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        // 2. 检查用户状态
        if (user.getStatus() == 0) {
            throw new UsernameNotFoundException("用户已被停用: " + username);
        }

        // 3. 查询用户角色
        Set<String> roles = sysUserRoleRepository.findByUserId(user.getId()).stream()
                .map(ur -> {
                    SysRole role = ur.getRole();
                    return role != null ? role.getRoleCode() : "FARMER";
                })
                .collect(Collectors.toSet());

        if (roles.isEmpty()) {
            roles.add("FARMER"); // 默认角色
        }

        // 4. 构建 UserDetails
        return new CustomUserDetails(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getRealName(),
                roles,
                user.getDeptId(),
                user.getDistrictCode(),
                user.getIsAdmin() == 1,
                user.getStatus()
        );
    }
}
