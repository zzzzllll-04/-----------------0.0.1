package com.sqnu.server.farmland.controller;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.common.R;
import com.sqnu.server.farmland.entity.*;
import com.sqnu.server.farmland.repository.*;
import com.sqnu.server.farmland.service.FarmlandService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 农田管理控制器
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/farmland")
public class FarmlandController {

    private final FarmlandService farmlandService;
    private final TSoilProfileRepository soilProfileRepository;
    private final TCropRecordRepository cropRecordRepository;
    private final TGreenhouseRepository greenhouseRepository;

    public FarmlandController(FarmlandService farmlandService,
                              TSoilProfileRepository soilProfileRepository,
                              TCropRecordRepository cropRecordRepository,
                              TGreenhouseRepository greenhouseRepository) {
        this.farmlandService = farmlandService;
        this.soilProfileRepository = soilProfileRepository;
        this.cropRecordRepository = cropRecordRepository;
        this.greenhouseRepository = greenhouseRepository;
    }

    /** 分页查询地块列表 */
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN', 'TECHNICIAN')")
    public R<PageResult<TFarmland>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String districtCode,
            @RequestParam(required = false) String landType,
            @RequestParam(required = false) String status) {
        return R.ok(farmlandService.page(page, size, districtCode, landType, status));
    }

    /** 获取地块详情 */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN', 'TECHNICIAN')")
    public R<TFarmland> getById(@PathVariable Long id) {
        return R.ok(farmlandService.getById(id));
    }

    /** 新增地块 */
    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN')")
    public R<Void> create(@RequestBody TFarmland farmland) {
        farmlandService.create(farmland);
        return R.ok();
    }

    /** 更新地块 */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN')")
    public R<Void> update(@PathVariable Long id, @RequestBody TFarmland farmland) {
        farmlandService.update(id, farmland);
        return R.ok();
    }

    /** 删除地块 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        farmlandService.delete(id);
        return R.ok();
    }

    /** 按行政区划查询地块列表 */
    @GetMapping("/by-district")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN', 'TECHNICIAN')")
    public R<List<TFarmland>> byDistrict(@RequestParam String districtCode) {
        return R.ok(farmlandService.listByDistrict(districtCode));
    }

    /** 获取地块土壤剖面历史 */
    @GetMapping("/{id}/soil-profiles")
    public R<List<TSoilProfile>> soilProfiles(@PathVariable Long id) {
        return R.ok(soilProfileRepository.findByFarmlandIdOrderBySampleYearDesc(id));
    }

    /** 获取地块作物记录 */
    @GetMapping("/{id}/crop-records")
    public R<List<TCropRecord>> cropRecords(@PathVariable Long id) {
        return R.ok(cropRecordRepository.findByFarmlandIdOrderBySowDateDesc(id));
    }

    /** 获取地块大棚列表 */
    @GetMapping("/{id}/greenhouses")
    public R<List<TGreenhouse>> greenhouses(@PathVariable Long id) {
        return R.ok(greenhouseRepository.findByFarmlandId(id));
    }

    /** 🆕 获取全部地块精简数据（用于地图标注，无需认证） */
    @GetMapping("/map-markers")
    public R<List<TFarmland>> mapMarkers() {
        return R.ok(farmlandService.listAll());
    }
}
