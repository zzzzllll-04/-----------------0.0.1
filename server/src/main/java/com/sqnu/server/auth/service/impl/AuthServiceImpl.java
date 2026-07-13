package com.sqnu.server.auth.service.impl;

import com.sqnu.server.auth.dto.LoginRequest;
import com.sqnu.server.auth.dto.LoginResponse;
import com.sqnu.server.auth.dto.RegisterRequest;
import com.sqnu.server.auth.dto.UserInfoVO;
import com.sqnu.server.auth.service.AuthService;
import com.sqnu.server.exception.BusinessException;
import com.sqnu.server.security.CustomUserDetails;
import com.sqnu.server.security.JwtTokenProvider;
import com.sqnu.server.system.entity.SysRole;
import com.sqnu.server.system.entity.SysUser;
import com.sqnu.server.system.entity.SysUserRole;
import com.sqnu.server.system.repository.SysRoleRepository;
import com.sqnu.server.system.repository.SysUserRepository;
import com.sqnu.server.system.repository.SysUserRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 认证服务实现
 *
 * @author 商丘市智能农田管理系统
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final SysUserRepository sysUserRepository;
    private final SysUserRoleRepository sysUserRoleRepository;
    private final SysRoleRepository sysRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           JwtTokenProvider jwtTokenProvider,
                           SysUserRepository sysUserRepository,
                           SysUserRoleRepository sysUserRoleRepository,
                           SysRoleRepository sysRoleRepository,
                           PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.sysUserRepository = sysUserRepository;
        this.sysUserRoleRepository = sysUserRoleRepository;
        this.sysRoleRepository = sysRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // 1. Spring Security 认证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        // 2. 获取用户信息
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Set<String> roles = userDetails.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .collect(Collectors.toSet());

        // 3. 生成 JWT Token
        String token = jwtTokenProvider.generateToken(userDetails.getId(), userDetails.getUsername(), roles);

        // 4. 更新最后登录时间
        sysUserRepository.findById(userDetails.getId()).ifPresent(user -> {
            user.setLastLoginTime(LocalDateTime.now());
            sysUserRepository.save(user);
        });

        // 5. 构建用户信息 VO
        UserInfoVO userInfo = buildUserInfoVO(userDetails);

        log.info("用户登录成功: {}", userDetails.getUsername());
        return new LoginResponse(token, userInfo);
    }

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        // 1. 校验用户名唯一性
        if (sysUserRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException.BadRequestException("用户名已存在");
        }
        if (request.getPhone() != null && sysUserRepository.existsByPhone(request.getPhone())) {
            throw new BusinessException.BadRequestException("手机号已被注册");
        }

        // 2. 创建用户
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setDistrictCode(request.getDistrictCode());
        user.setDeptId(request.getDeptId());
        user.setStatus(1);
        user.setIsAdmin(0);
        sysUserRepository.save(user);

        // 3. 默认分配农户角色
        SysRole farmerRole = sysRoleRepository.findByRoleCode("FARMER")
                .orElseThrow(() -> new BusinessException("系统初始化错误：缺少农户角色"));
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(farmerRole.getId());
        sysUserRoleRepository.save(userRole);

        log.info("新用户注册成功: {}", request.getUsername());
    }

    @Override
    public UserInfoVO getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException.UnauthorizedException("未登录");
        }
        // 匿名用户
        if ("anonymousUser".equals(authentication.getPrincipal())) {
            throw new BusinessException.UnauthorizedException("未登录");
        }
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return buildUserInfoVO(userDetails);
    }

    /**
     * 构建用户信息 VO
     */
    private UserInfoVO buildUserInfoVO(CustomUserDetails userDetails) {
        UserInfoVO vo = new UserInfoVO();
        vo.setId(userDetails.getId());
        vo.setUsername(userDetails.getUsername());
        vo.setRealName(userDetails.getRealName());
        vo.setDeptId(userDetails.getDeptId());
        vo.setDistrictCode(userDetails.getDistrictCode());
        vo.setAdmin(userDetails.isAdmin());

        Set<String> roles = userDetails.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .collect(Collectors.toSet());
        vo.setRoles(roles);

        // 查询用户的手机号和邮箱
        sysUserRepository.findById(userDetails.getId()).ifPresent(user -> {
            vo.setPhone(user.getPhone());
            vo.setEmail(user.getEmail());
            vo.setAvatar(user.getAvatar());
            vo.setLastLoginTime(user.getLastLoginTime());
        });

        return vo;
    }
}
