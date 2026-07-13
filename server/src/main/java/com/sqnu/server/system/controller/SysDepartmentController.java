package com.sqnu.server.system.controller;

import com.sqnu.server.common.R;
import com.sqnu.server.system.entity.SysDepartment;
import com.sqnu.server.system.service.SysDepartmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理控制器
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/system/department")
public class SysDepartmentController {

    private final SysDepartmentService departmentService;

    public SysDepartmentController(SysDepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN')")
    public R<List<SysDepartment>> list() {
        return R.ok(departmentService.listAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN')")
    public R<SysDepartment> getById(@PathVariable Long id) {
        return R.ok(departmentService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> create(@RequestBody SysDepartment dept) {
        departmentService.create(dept);
        return R.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> update(@PathVariable Long id, @RequestBody SysDepartment dept) {
        departmentService.update(id, dept);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return R.ok();
    }
}
