package com.sqnu.server.pest.controller;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.common.R;
import com.sqnu.server.pest.entity.*;
import com.sqnu.server.pest.repository.*;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/pest")
public class PestController {

    private final TPestDetectRepository detectRepo;
    private final TPestWarningRepository warningRepo;
    private final TPestKnowledgeRepository knowledgeRepo;

    public PestController(TPestDetectRepository detectRepo, TPestWarningRepository warningRepo,
                          TPestKnowledgeRepository knowledgeRepo) {
        this.detectRepo = detectRepo; this.warningRepo = warningRepo; this.knowledgeRepo = knowledgeRepo;
    }

    // ==================== 监测记录 ====================
    @GetMapping("/detect/list")
    public R<PageResult<TPestDetect>> detectList(
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long farmlandId, @RequestParam(required = false) String pestType,
            @RequestParam(required = false) String severityLevel, @RequestParam(required = false) Integer isConfirmed) {
        Specification<TPestDetect> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (farmlandId != null) predicates.add(cb.equal(root.get("farmlandId"), farmlandId));
            if (StringUtils.hasText(pestType)) predicates.add(cb.equal(root.get("pestType"), pestType));
            if (StringUtils.hasText(severityLevel)) predicates.add(cb.equal(root.get("severityLevel"), severityLevel));
            if (isConfirmed != null) predicates.add(cb.equal(root.get("isConfirmed"), isConfirmed));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<TPestDetect> result = detectRepo.findAll(spec, PageRequest.of(page - 1, size, Sort.by("detectDate").descending()));
        return R.ok(PageResult.of(result));
    }

    @GetMapping("/detect/{id}")
    public R<TPestDetect> detectGet(@PathVariable Long id) { return R.ok(detectRepo.findById(id).orElse(null)); }

    @PostMapping("/detect")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TOWN_ADMIN','TECHNICIAN','FARMER')")
    public R<Void> detectCreate(@RequestBody TPestDetect d) { detectRepo.save(d); return R.ok(); }

    @PutMapping("/detect/{id}/confirm")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TECHNICIAN')")
    public R<Void> detectConfirm(@PathVariable Long id) {
        TPestDetect d = detectRepo.findById(id).orElseThrow();
        d.setIsConfirmed(1); detectRepo.save(d); return R.ok();
    }

    // ==================== 预警 ====================
    @GetMapping("/warning/list")
    public R<PageResult<TPestWarning>> warningList(
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        Specification<TPestWarning> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(status)) predicates.add(cb.equal(root.get("status"), status));
            else predicates.add(cb.equal(root.get("status"), "ACTIVE"));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<TPestWarning> result = warningRepo.findAll(spec, PageRequest.of(page - 1, size, Sort.by("publishTime").descending()));
        return R.ok(PageResult.of(result));
    }

    @PostMapping("/warning")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TECHNICIAN')")
    public R<Void> warningCreate(@RequestBody TPestWarning w) { warningRepo.save(w); return R.ok(); }

    @PutMapping("/warning/{id}/cancel")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN')")
    public R<Void> warningCancel(@PathVariable Long id) {
        TPestWarning w = warningRepo.findById(id).orElseThrow();
        w.setStatus("CANCELLED"); warningRepo.save(w); return R.ok();
    }

    // ==================== 知识库 ====================
    @GetMapping("/knowledge/list")
    public R<List<TPestKnowledge>> knowledgeList(@RequestParam(required = false) String pestType,
                                                  @RequestParam(required = false) String keyword) {
        if (StringUtils.hasText(keyword)) return R.ok(knowledgeRepo.findByPestNameContaining(keyword));
        if (StringUtils.hasText(pestType)) return R.ok(knowledgeRepo.findByPestType(pestType));
        return R.ok(knowledgeRepo.findAll());
    }

    @PostMapping("/knowledge")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TECHNICIAN')")
    public R<Void> knowledgeCreate(@RequestBody TPestKnowledge k) { knowledgeRepo.save(k); return R.ok(); }

    @DeleteMapping("/knowledge/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN')")
    public R<Void> knowledgeDelete(@PathVariable Long id) { knowledgeRepo.deleteById(id); return R.ok(); }
}
