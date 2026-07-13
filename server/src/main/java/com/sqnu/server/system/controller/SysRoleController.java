package com.sqnu.server.system.controller;

import com.sqnu.server.common.R;
import com.sqnu.server.system.entity.SysRole;
import com.sqnu.server.system.service.SysRoleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/system/role")
public class SysRoleController {

    private final SysRoleService sysRoleService;

    public SysRoleController(SysRoleService sysRoleService) {
        this.sysRoleService = sysRoleService;
    }

    /** 获取所有角色 */
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN')")
    public R<List<SysRole>> list() {
        return R.ok(sysRoleService.listAll());
    }

    /** 获取角色详情 */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN')")
    public R<SysRole> getById(@PathVariable Long id) {
        return R.ok(sysRoleService.getById(id));
    }

    /** 创建角色 */
    @PostMapping
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> create(@RequestBody SysRole role) {
        sysRoleService.create(role);
        return R.ok();
    }

    /** 更新角色 */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> update(@PathVariable Long id, @RequestBody SysRole role) {
        sysRoleService.update(id, role);
        return R.ok();
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        sysRoleService.delete(id);
        return R.ok();
    }
}
