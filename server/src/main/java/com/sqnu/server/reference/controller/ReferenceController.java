package com.sqnu.server.reference.controller;

import com.sqnu.server.common.R;
import com.sqnu.server.reference.entity.*;
import com.sqnu.server.reference.repository.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 参考数据控制器 — 提供农业统计数据、作物品种、地理标志产品的查询API
 */
@RestController
@RequestMapping("/api/v1/reference")
public class ReferenceController {

    private final ReferenceAgriStatRepository agriStatRepo;
    private final ReferenceCropVarietyRepository cropVarietyRepo;
    private final ReferenceGeoProductRepository geoProductRepo;
    private final ReferenceClimateRepository climateRepo;
    private final ReferenceCropPriceRepository cropPriceRepo;
    private final ReferenceFacilityAgriRepository facilityRepo;

    public ReferenceController(ReferenceAgriStatRepository agriStatRepo,
                               ReferenceCropVarietyRepository cropVarietyRepo,
                               ReferenceGeoProductRepository geoProductRepo,
                               ReferenceClimateRepository climateRepo,
                               ReferenceCropPriceRepository cropPriceRepo,
                               ReferenceFacilityAgriRepository facilityRepo) {
        this.agriStatRepo = agriStatRepo;
        this.cropVarietyRepo = cropVarietyRepo;
        this.geoProductRepo = geoProductRepo;
        this.climateRepo = climateRepo;
        this.cropPriceRepo = cropPriceRepo;
        this.facilityRepo = facilityRepo;
    }

    // ==================== 农业统计 ====================

    /** 获取农业统计概览（最新年份核心指标） */
    @GetMapping("/agri-stats/overview")
    public R<Map<String, Object>> agriStatsOverview() {
        Map<String, Object> data = new LinkedHashMap<>();
        List<ReferenceAgriStat> all = agriStatRepo.findAll();
        // 按类别分组
        Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
        String[] categories = {"FARMLAND", "PLANTING_AREA", "GRAIN_YIELD", "PER_MU_YIELD", "ECONOMY"};
        String[] catNames = {"耕地资源", "种植面积", "粮食产量", "亩产水平", "农业经济"};
        for (int i = 0; i < categories.length; i++) {
            String cat = categories[i];
            List<ReferenceAgriStat> stats = all.stream().filter(s -> cat.equals(s.getCategory())).toList();
            List<Map<String, Object>> items = new ArrayList<>();
            for (ReferenceAgriStat s : stats) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", s.getIndicatorName());
                item.put("value", s.getIndicatorValue());
                item.put("unit", s.getValueUnit());
                item.put("year", s.getStatYear());
                if (s.getYoyChange() != null) item.put("yoy", s.getYoyChange());
                if (s.getProvinceRank() != null) item.put("rank", s.getProvinceRank());
                if (s.getNotes() != null) item.put("notes", s.getNotes());
                items.add(item);
            }
            if (!items.isEmpty()) grouped.put(catNames[i], items);
        }
        data.put("categories", grouped);
        return R.ok(data);
    }

    /** 按年份查询农业统计 */
    @GetMapping("/agri-stats/by-year")
    public R<List<ReferenceAgriStat>> agriStatsByYear(@RequestParam(defaultValue = "2024") int year) {
        return R.ok(agriStatRepo.findByStatYearOrderByCategoryAsc(year));
    }

    // ==================== 作物品种 ====================

    /** 获取作物品种列表 */
    @GetMapping("/crop-varieties")
    public R<List<ReferenceCropVariety>> cropVarieties(
            @RequestParam(required = false) String cropType,
            @RequestParam(required = false) String recommendLevel) {
        if (cropType != null && recommendLevel != null) {
            return R.ok(cropVarietyRepo.findByCropTypeAndRecommendLevel(cropType, recommendLevel));
        }
        if (cropType != null) {
            return R.ok(cropVarietyRepo.findByCropType(cropType));
        }
        return R.ok(cropVarietyRepo.findAll());
    }

    /** 按区县查询推荐品种 */
    @GetMapping("/crop-varieties/by-district")
    public R<List<ReferenceCropVariety>> cropVarietiesByDistrict(@RequestParam String district) {
        return R.ok(cropVarietyRepo.findByRecommendedDistrictsContaining(district));
    }

    // ==================== 地理标志产品 ====================

    /** 获取地理标志产品列表 */
    @GetMapping("/geo-products")
    public R<List<ReferenceGeoProduct>> geoProducts(
            @RequestParam(required = false) String county,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String certificationLevel) {
        if (county != null) return R.ok(geoProductRepo.findByCounty(county));
        if (category != null) return R.ok(geoProductRepo.findByCategory(category));
        if (certificationLevel != null) return R.ok(geoProductRepo.findByCertificationLevel(certificationLevel));
        return R.ok(geoProductRepo.findAll());
    }

    /** 地理标志产品统计 */
    @GetMapping("/geo-products/stats")
    public R<Map<String, Object>> geoProductsStats() {
        List<ReferenceGeoProduct> all = geoProductRepo.findAll();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", all.size());
        // 按区县统计
        Map<String, Long> byCounty = new LinkedHashMap<>();
        for (ReferenceGeoProduct p : all) {
            byCounty.merge(p.getCounty(), 1L, Long::sum);
        }
        data.put("byCounty", byCounty);
        // 按级别统计
        Map<String, Long> byLevel = new LinkedHashMap<>();
        for (ReferenceGeoProduct p : all) {
            byLevel.merge(p.getCertificationLevel(), 1L, Long::sum);
        }
        data.put("byLevel", byLevel);
        data.put("annualOutputValue", "超170亿元（全市地理标志产品合计）");
        data.put("provinceRank", 2);
        return R.ok(data);
    }

    // ==================== 气候数据 ====================

    /** 获取气候数据（按类别分组） */
    @GetMapping("/climate")
    public R<Map<String, Object>> climate() {
        List<ReferenceClimate> all = climateRepo.findAll();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("climateType", "暖温带半湿润大陆性季风气候");
        String[] cats = {"TEMPERATURE","PRECIPITATION","SUNSHINE","FROST","WIND","GROWING_SEASON"};
        String[] catNames = {"温度", "降水", "日照", "无霜期", "风", "生长季"};
        for (int i = 0; i < cats.length; i++) {
            List<ReferenceClimate> items = climateRepo.findByCategoryOrderBySortOrderAsc(cats[i]);
            if (!items.isEmpty()) data.put(catNames[i], items);
        }
        return R.ok(data);
    }

    // ==================== 农产品价格 ====================

    /** 获取价格数据 */
    @GetMapping("/crop-prices")
    public R<List<ReferenceCropPrice>> cropPrices(
            @RequestParam(required = false) String cropType,
            @RequestParam(required = false) String priceType) {
        if (cropType != null) return R.ok(cropPriceRepo.findByCropType(cropType));
        if (priceType != null) return R.ok(cropPriceRepo.findByPriceTypeAndPriceYear(priceType, "2025-2026"));
        return R.ok(cropPriceRepo.findAll());
    }

    // ==================== 设施农业 ====================

    /** 获取设施农业数据（支持按区县筛选） */
    @GetMapping("/facility-agri")
    public R<List<ReferenceFacilityAgri>> facilityAgri(
            @RequestParam(required = false) String district) {
        if (district != null) return R.ok(facilityRepo.findByDistrict(district));
        return R.ok(facilityRepo.findAll());
    }

    /** 设施农业概览统计 */
    @GetMapping("/facility-agri/stats")
    public R<Map<String, Object>> facilityAgriStats() {
        List<ReferenceFacilityAgri> all = facilityRepo.findAll();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalSites", all.size());
        data.put("cityOverview", "全市蔬菜复合种植面积280万亩以上，总产量650万吨左右，总产值80多亿元");
        // 按区县分组
        Map<String, List<ReferenceFacilityAgri>> byDistrict = new LinkedHashMap<>();
        for (ReferenceFacilityAgri f : all) {
            byDistrict.computeIfAbsent(f.getDistrict(), k -> new ArrayList<>()).add(f);
        }
        data.put("byDistrict", byDistrict);
        return R.ok(data);
    }
}
