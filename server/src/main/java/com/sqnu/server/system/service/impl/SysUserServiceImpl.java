package com.sqnu.server.system.service.impl;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.exception.BusinessException;
import com.sqnu.server.system.dto.*;
import com.sqnu.server.system.entity.SysRole;
import com.sqnu.server.system.entity.SysUser;
import com.sqnu.server.system.entity.SysUserRole;
import com.sqnu.server.system.repository.SysRoleRepository;
import com.sqnu.server.system.repository.SysUserRepository;
import com.sqnu.server.system.repository.SysUserRoleRepository;
import com.sqnu.server.system.service.SysUserService;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理服务实现
 *
 * @author 商丘市智能农田管理系统
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);

    private final SysUserRepository sysUserRepository;
    private final SysUserRoleRepository sysUserRoleRepository;
    private final SysRoleRepository sysRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public SysUserServiceImpl(SysUserRepository sysUserRepository,
                              SysUserRoleRepository sysUserRoleRepository,
                              SysRoleRepository sysRoleRepository,
                              PasswordEncoder passwordEncoder) {
        this.sysUserRepository = sysUserRepository;
        this.sysUserRoleRepository = sysUserRoleRepository;
        this.sysRoleRepository = sysRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PageResult<UserDetailVO> page(UserPageRequest request) {
        Specification<SysUser> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(request.getUsername())) {
                predicates.add(cb.like(root.get("username"), "%" + request.getUsername() + "%"));
            }
            if (StringUtils.hasText(request.getRealName())) {
                predicates.add(cb.like(root.get("realName"), "%" + request.getRealName() + "%"));
            }
            if (StringUtils.hasText(request.getPhone())) {
                predicates.add(cb.like(root.get("phone"), "%" + request.getPhone() + "%"));
            }
            if (request.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), request.getStatus()));
            }
            if (StringUtils.hasText(request.getDistrictCode())) {
                predicates.add(cb.equal(root.get("districtCode"), request.getDistrictCode()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(request.getPage() - 1, request.getSize(), Sort.by("createTime").descending());
        Page<SysUser> page = sysUserRepository.findAll(spec, pageRequest);

        List<UserDetailVO> records = page.getContent().stream()
                .map(this::toDetailVO)
                .collect(Collectors.toList());

        return PageResult.of(records, page.getTotalElements(), request.getPage(), request.getSize());
    }

    @Override
    public UserDetailVO getById(Long id) {
        SysUser user = sysUserRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("用户不存在"));
        return toDetailVO(user);
    }

    @Override
    @Transactional
    public SysUser create(UserCreateRequest request) {
        if (sysUserRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException.BadRequestException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setDistrictCode(request.getDistrictCode());
        user.setDeptId(request.getDeptId());
        user.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        user.setIsAdmin(0);
        sysUserRepository.save(user);

        // 分配角色
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            for (Long roleId : request.getRoleIds()) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                sysUserRoleRepository.save(userRole);
            }
        }

        log.info("创建用户成功: {}", user.getUsername());
        return user;
    }

    @Override
    @Transactional
    public SysUser update(Long id, UserUpdateRequest request) {
        SysUser user = sysUserRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("用户不存在"));

        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setDistrictCode(request.getDistrictCode());
        user.setDeptId(request.getDeptId());
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        sysUserRepository.save(user);

        // 更新角色关联
        if (request.getRoleIds() != null) {
            sysUserRoleRepository.deleteByUserId(id);
            for (Long roleId : request.getRoleIds()) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(id);
                userRole.setRoleId(roleId);
                sysUserRoleRepository.save(userRole);
            }
        }

        log.info("更新用户成功: {}", user.getUsername());
        return user;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SysUser user = sysUserRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("用户不存在"));
        sysUserRoleRepository.deleteByUserId(id);
        sysUserRepository.delete(user);
        log.info("删除用户成功: {}", user.getUsername());
    }

    @Override
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        SysUser user = sysUserRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("用户不存在"));
        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserRepository.save(user);
        log.info("重置密码成功: {}", user.getUsername());
    }

    private UserDetailVO toDetailVO(SysUser user) {
        UserDetailVO vo = new UserDetailVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setDeptId(user.getDeptId());
        vo.setDistrictCode(user.getDistrictCode());
        vo.setStatus(user.getStatus());
        vo.setIsAdmin(user.getIsAdmin());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreateTime(user.getCreateTime());

        // 获取角色编码列表
        List<String> roleCodes = sysUserRoleRepository.findByUserId(user.getId()).stream()
                .map(ur -> ur.getRole() != null ? ur.getRole().getRoleCode() : null)
                .filter(code -> code != null)
                .collect(Collectors.toList());
        vo.setRoleCodes(roleCodes);

        return vo;
    }
}
