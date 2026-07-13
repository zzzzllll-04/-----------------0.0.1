package com.sqnu.server.system.controller;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.common.R;
import com.sqnu.server.system.dto.*;
import com.sqnu.server.system.service.SysUserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/system/user")
public class SysUserController {

    private final SysUserService sysUserService;

    public SysUserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    /** 分页查询用户列表 */
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN')")
    public R<PageResult<UserDetailVO>> list(UserPageRequest request) {
        return R.ok(sysUserService.page(request));
    }

    /** 获取用户详情 */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN')")
    public R<UserDetailVO> getById(@PathVariable Long id) {
        return R.ok(sysUserService.getById(id));
    }

    /** 创建用户 */
    @PostMapping
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> create(@Valid @RequestBody UserCreateRequest request) {
        sysUserService.create(request);
        return R.ok();
    }

    /** 更新用户 */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        sysUserService.update(id, request);
        return R.ok();
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return R.ok();
    }

    /** 重置密码 */
    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> resetPassword(@PathVariable Long id, @RequestBody String newPassword) {
        sysUserService.resetPassword(id, newPassword);
        return R.ok();
    }
}
