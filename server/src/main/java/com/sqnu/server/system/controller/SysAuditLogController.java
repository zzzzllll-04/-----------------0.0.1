package com.sqnu.server.system.controller;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.common.R;
import com.sqnu.server.system.entity.SysAuditLog;
import com.sqnu.server.system.repository.SysAuditLogRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 审计日志控制器
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/system/audit-log")
public class SysAuditLogController {

    private final SysAuditLogRepository auditLogRepository;

    public SysAuditLogController(SysAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN')")
    public R<PageResult<SysAuditLog>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) String module) {
        Specification<SysAuditLog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(username)) {
                predicates.add(cb.like(root.get("username"), "%" + username + "%"));
            }
            if (StringUtils.hasText(operation)) {
                predicates.add(cb.equal(root.get("operation"), operation));
            }
            if (StringUtils.hasText(module)) {
                predicates.add(cb.like(root.get("module"), "%" + module + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        PageRequest pr = PageRequest.of(page - 1, size, Sort.by("createTime").descending());
        Page<SysAuditLog> result = auditLogRepository.findAll(spec, pr);
        return R.ok(PageResult.of(result));
    }
}
