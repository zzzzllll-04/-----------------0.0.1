package com.sqnu.server.system.controller;

import com.sqnu.server.common.R;
import com.sqnu.server.farming.repository.TFarmingTaskRepository;
import com.sqnu.server.farmland.repository.TFarmlandRepository;
import com.sqnu.server.iot.repository.TDeviceAlertRepository;
import com.sqnu.server.iot.repository.TDeviceRepository;
import com.sqnu.server.pest.repository.TPestDetectRepository;
import com.sqnu.server.pest.repository.TPestWarningRepository;
import com.sqnu.server.system.repository.SysDistrictRepository;
import com.sqnu.server.system.repository.SysUserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 仪表盘数据控制器
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final TFarmlandRepository farmlandRepo;
    private final TDeviceRepository deviceRepo;
    private final TDeviceAlertRepository alertRepo;
    private final SysUserRepository userRepo;
    private final TFarmingTaskRepository taskRepo;
    private final TPestDetectRepository detectRepo;
    private final TPestWarningRepository warningRepo;
    private final SysDistrictRepository districtRepo;

    public DashboardController(TFarmlandRepository farmlandRepo, TDeviceRepository deviceRepo,
                               TDeviceAlertRepository alertRepo, SysUserRepository userRepo,
                               TFarmingTaskRepository taskRepo, TPestDetectRepository detectRepo,
                               TPestWarningRepository warningRepo, SysDistrictRepository districtRepo) {
        this.farmlandRepo = farmlandRepo; this.deviceRepo = deviceRepo; this.alertRepo = alertRepo;
        this.userRepo = userRepo; this.taskRepo = taskRepo; this.detectRepo = detectRepo;
        this.warningRepo = warningRepo; this.districtRepo = districtRepo;
    }

    @GetMapping("/stats")
    public R<Map<String, Object>> stats() {
        Map<String, Object> data = new LinkedHashMap<>();

        // 基本统计
        long farmlandCount = farmlandRepo.count();
        double totalArea = farmlandRepo.findAll().stream()
                .mapToDouble(f -> f.getAreaMu() != null ? f.getAreaMu().doubleValue() : 0).sum();
        long deviceCount = deviceRepo.count();
        long onlineDevices = deviceRepo.findByStatus("ONLINE").size();
        long userCount = userRepo.count();
        long unresolvedAlerts = alertRepo.findByIsResolvedOrderByCreateTimeDesc(0).size();
        long pendingTasks = taskRepo.findByStatusOrderByPlannedDateAsc("PENDING").size();
        long activeWarnings = warningRepo.findByStatusOrderByPublishTimeDesc("ACTIVE").size();

        data.put("farmlandCount", farmlandCount);
        data.put("totalArea", String.format("%.1f", totalArea));
        data.put("totalAreaMu", Math.round(totalArea));
        data.put("deviceCount", deviceCount);
        data.put("onlineDevices", onlineDevices);
        data.put("offlineDevices", deviceCount - onlineDevices);
        data.put("userCount", userCount);
        data.put("unresolvedAlerts", unresolvedAlerts);
        data.put("pendingTasks", pendingTasks);
        data.put("activeWarnings", activeWarnings);

        // 土地类型分布
        Map<String, Long> landTypeDist = farmlandRepo.findAll().stream()
                .collect(Collectors.groupingBy(f -> f.getLandType() != null ? f.getLandType() : "OTHER", Collectors.counting()));
        data.put("landTypeDistribution", landTypeDist);

        // 设备类型分布
        Map<String, Long> deviceTypeDist = deviceRepo.findAll().stream()
                .collect(Collectors.groupingBy(d -> d.getDeviceType() != null ? d.getDeviceType() : "OTHER", Collectors.counting()));
        data.put("deviceTypeDistribution", deviceTypeDist);

        // 区县农田统计
        List<Map<String, Object>> districtStats = new ArrayList<>();
        Map<String, List<Double>> districtAreas = farmlandRepo.findAll().stream()
                .filter(f -> f.getDistrictCode() != null)
                .collect(Collectors.groupingBy(
                        f -> f.getDistrictCode().substring(0, 6),
                        Collectors.mapping(f -> f.getAreaMu() != null ? f.getAreaMu().doubleValue() : 0, Collectors.toList())
                ));
        districtRepo.findByLevelOrderBySortOrderAsc(2).forEach(d -> {
            Map<String, Object> stat = new LinkedHashMap<>();
            stat.put("name", d.getName());
            stat.put("code", d.getCode());
            List<Double> areas = districtAreas.getOrDefault(d.getCode(), Collections.emptyList());
            stat.put("count", areas.size());
            stat.put("area", areas.stream().mapToDouble(Double::doubleValue).sum());
            districtStats.add(stat);
        });
        data.put("districtStats", districtStats);

        // 月度农事统计（模拟6个月数据）
        List<Map<String, Object>> monthlyTasks = new ArrayList<>();
        String[] months = {"1月","2月","3月","4月","5月","6月"};
        Random r = new Random(42);
        for (String m : months) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", m);
            item.put("completed", 10 + r.nextInt(30));
            item.put("pending", 3 + r.nextInt(15));
            monthlyTasks.add(item);
        }
        data.put("monthlyTasks", monthlyTasks);

        // 病虫害严重程度分布
        Map<String, Long> severityDist = detectRepo.findAll().stream()
                .collect(Collectors.groupingBy(d -> d.getSeverityLevel() != null ? d.getSeverityLevel() : "LOW", Collectors.counting()));
        data.put("severityDistribution", severityDist);

        // 作物类型分布
        Map<String, Long> cropDist = farmlandRepo.findAll().stream()
                .filter(f -> f.getLandType() != null)
                .collect(Collectors.groupingBy(f -> {
                    String t = f.getLandType();
                    if ("CULTIVATED".equals(t)) return "大田作物";
                    if ("GREENHOUSE".equals(t)) return "设施农业";
                    if ("GARDEN".equals(t)) return "园地";
                    return "其他";
                }, Collectors.counting()));
        data.put("cropTypeDistribution", cropDist);

        return R.ok(data);
    }

    @GetMapping("/alerts/recent")
    public R<List<Map<String, Object>>> recentAlerts() {
        return R.ok(alertRepo.findByIsResolvedOrderByCreateTimeDesc(0).stream()
                .limit(10).map(a -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", a.getId()); m.put("type", a.getAlertType());
                    m.put("level", a.getAlertLevel()); m.put("message", a.getMessage());
                    m.put("time", a.getCreateTime() != null ? a.getCreateTime().toString() : "");
                    return m;
                }).collect(Collectors.toList()));
    }
}
