package com.sqnu.server.system.service.impl;

import com.sqnu.server.exception.BusinessException;
import com.sqnu.server.system.entity.SysRole;
import com.sqnu.server.system.repository.SysRoleMenuRepository;
import com.sqnu.server.system.repository.SysRoleRepository;
import com.sqnu.server.system.service.SysRoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色管理服务实现
 *
 * @author 商丘市智能农田管理系统
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    private static final Logger log = LoggerFactory.getLogger(SysRoleServiceImpl.class);

    private final SysRoleRepository sysRoleRepository;
    private final SysRoleMenuRepository sysRoleMenuRepository;

    public SysRoleServiceImpl(SysRoleRepository sysRoleRepository,
                              SysRoleMenuRepository sysRoleMenuRepository) {
        this.sysRoleRepository = sysRoleRepository;
        this.sysRoleMenuRepository = sysRoleMenuRepository;
    }

    @Override
    public List<SysRole> listAll() {
        return sysRoleRepository.findAll();
    }

    @Override
    public SysRole getById(Long id) {
        return sysRoleRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("角色不存在"));
    }

    @Override
    @Transactional
    public SysRole create(SysRole role) {
        sysRoleRepository.save(role);
        log.info("创建角色成功: {}", role.getRoleCode());
        return role;
    }

    @Override
    @Transactional
    public SysRole update(Long id, SysRole role) {
        SysRole exist = sysRoleRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("角色不存在"));
        exist.setRoleName(role.getRoleName());
        exist.setDescription(role.getDescription());
        exist.setStatus(role.getStatus());
        sysRoleRepository.save(exist);
        log.info("更新角色成功: {}", exist.getRoleCode());
        return exist;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SysRole role = sysRoleRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("角色不存在"));
        sysRoleMenuRepository.deleteByRoleId(id);
        sysRoleRepository.delete(role);
        log.info("删除角色成功: {}", role.getRoleCode());
    }
}
