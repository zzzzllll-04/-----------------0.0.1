package com.sqnu.server.system.controller;

import com.sqnu.server.common.R;
import com.sqnu.server.system.dto.DistrictTreeNode;
import com.sqnu.server.system.entity.SysDistrict;
import com.sqnu.server.system.service.SysDistrictService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 行政区划管理控制器
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/system/district")
public class SysDistrictController {

    private final SysDistrictService districtService;

    public SysDistrictController(SysDistrictService districtService) {
        this.districtService = districtService;
    }

    /** 获取行政区划树 */
    @GetMapping("/tree")
    public R<List<DistrictTreeNode>> tree() {
        return R.ok(districtService.getTree());
    }

    /** 按层级获取 */
    @GetMapping("/list")
    public R<List<SysDistrict>> list(@RequestParam(required = false) Integer level) {
        if (level != null) return R.ok(districtService.listByLevel(level));
        return R.ok(districtService.listByParent("411400"));
    }

    /** 根据父编码获取子级 */
    @GetMapping("/children")
    public R<List<SysDistrict>> children(@RequestParam String parentCode) {
        return R.ok(districtService.listByParent(parentCode));
    }

    /** 创建 */
    @PostMapping
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> create(@RequestBody SysDistrict district) {
        districtService.create(district);
        return R.ok();
    }

    /** 更新 */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> update(@PathVariable Long id, @RequestBody SysDistrict district) {
        districtService.update(id, district);
        return R.ok();
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        districtService.delete(id);
        return R.ok();
    }
}
