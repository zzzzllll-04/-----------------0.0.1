package com.sqnu.server.farming.controller;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.common.R;
import com.sqnu.server.farming.entity.*;
import com.sqnu.server.farming.repository.*;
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
@RequestMapping("/api/v1/farming")
public class FarmingController {

    private final TFarmingTaskRepository taskRepo;
    private final TFertilizerLogRepository fertilizerRepo;
    private final TPesticideLogRepository pesticideRepo;
    private final TIrrigationLogRepository irrigationRepo;

    public FarmingController(TFarmingTaskRepository taskRepo, TFertilizerLogRepository fertilizerRepo,
                             TPesticideLogRepository pesticideRepo, TIrrigationLogRepository irrigationRepo) {
        this.taskRepo = taskRepo; this.fertilizerRepo = fertilizerRepo;
        this.pesticideRepo = pesticideRepo; this.irrigationRepo = irrigationRepo;
    }

    // ==================== 农事任务 ====================
    @GetMapping("/task/list")
    public R<PageResult<TFarmingTask>> taskList(
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long farmlandId, @RequestParam(required = false) String taskType,
            @RequestParam(required = false) String status) {
        Specification<TFarmingTask> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (farmlandId != null) predicates.add(cb.equal(root.get("farmlandId"), farmlandId));
            if (StringUtils.hasText(taskType)) predicates.add(cb.equal(root.get("taskType"), taskType));
            if (StringUtils.hasText(status)) predicates.add(cb.equal(root.get("status"), status));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<TFarmingTask> result = taskRepo.findAll(spec, PageRequest.of(page - 1, size, Sort.by("plannedDate").descending()));
        return R.ok(PageResult.of(result));
    }

    @GetMapping("/task/{id}")
    public R<TFarmingTask> taskGet(@PathVariable Long id) { return R.ok(taskRepo.findById(id).orElse(null)); }

    @PostMapping("/task")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TOWN_ADMIN','TECHNICIAN','FARMER')")
    public R<Void> taskCreate(@RequestBody TFarmingTask task) { taskRepo.save(task); return R.ok(); }

    @PutMapping("/task/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TOWN_ADMIN','TECHNICIAN','FARMER')")
    public R<Void> taskUpdate(@PathVariable Long id, @RequestBody TFarmingTask t) {
        TFarmingTask e = taskRepo.findById(id).orElseThrow();
        e.setTaskName(t.getTaskName()); e.setPlannedDate(t.getPlannedDate()); e.setActualDate(t.getActualDate());
        e.setStatus(t.getStatus()); e.setOperatorName(t.getOperatorName()); e.setDetail(t.getDetail());
        e.setWeatherCond(t.getWeatherCond()); e.setTemperature(t.getTemperature()); e.setHumidity(t.getHumidity());
        e.setCostYuan(t.getCostYuan()); e.setRemark(t.getRemark());
        taskRepo.save(e); return R.ok();
    }

    @DeleteMapping("/task/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TOWN_ADMIN')")
    public R<Void> taskDelete(@PathVariable Long id) { taskRepo.deleteById(id); return R.ok(); }

    // ==================== 施肥记录 ====================
    @GetMapping("/fertilizer/list")
    public R<List<TFertilizerLog>> fertilizerList(@RequestParam Long farmlandId) {
        return R.ok(fertilizerRepo.findByFarmlandIdOrderByApplyDateDesc(farmlandId));
    }
    @PostMapping("/fertilizer") @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TOWN_ADMIN','TECHNICIAN','FARMER')")
    public R<Void> fertilizerCreate(@RequestBody TFertilizerLog log) { fertilizerRepo.save(log); return R.ok(); }
    @DeleteMapping("/fertilizer/{id}") @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TOWN_ADMIN')")
    public R<Void> fertilizerDelete(@PathVariable Long id) { fertilizerRepo.deleteById(id); return R.ok(); }

    // ==================== 施药记录 ====================
    @GetMapping("/pesticide/list")
    public R<List<TPesticideLog>> pesticideList(@RequestParam Long farmlandId) {
        return R.ok(pesticideRepo.findByFarmlandIdOrderByApplyDateDesc(farmlandId));
    }
    @PostMapping("/pesticide") @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TOWN_ADMIN','TECHNICIAN','FARMER')")
    public R<Void> pesticideCreate(@RequestBody TPesticideLog log) { pesticideRepo.save(log); return R.ok(); }
    @DeleteMapping("/pesticide/{id}") @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TOWN_ADMIN')")
    public R<Void> pesticideDelete(@PathVariable Long id) { pesticideRepo.deleteById(id); return R.ok(); }

    // ==================== 灌溉记录 ====================
    @GetMapping("/irrigation/list")
    public R<List<TIrrigationLog>> irrigationList(@RequestParam Long farmlandId) {
        return R.ok(irrigationRepo.findByFarmlandIdOrderByStartTimeDesc(farmlandId));
    }
    @PostMapping("/irrigation") @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TOWN_ADMIN','TECHNICIAN','FARMER')")
    public R<Void> irrigationCreate(@RequestBody TIrrigationLog log) { irrigationRepo.save(log); return R.ok(); }
    @DeleteMapping("/irrigation/{id}") @PreAuthorize("hasAnyRole('SYS_ADMIN','CITY_ADMIN','TOWN_ADMIN')")
    public R<Void> irrigationDelete(@PathVariable Long id) { irrigationRepo.deleteById(id); return R.ok(); }
}
