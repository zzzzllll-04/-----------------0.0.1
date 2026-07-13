package com.sqnu.server.config;

import com.sqnu.server.farming.entity.*;
import com.sqnu.server.farming.repository.*;
import com.sqnu.server.farmland.entity.*;
import com.sqnu.server.farmland.repository.*;
import com.sqnu.server.iot.entity.*;
import com.sqnu.server.iot.repository.*;
import com.sqnu.server.pest.entity.*;
import com.sqnu.server.pest.repository.*;
import com.sqnu.server.system.entity.*;
import com.sqnu.server.system.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 开发环境数据初始化
 * <p>首次启动时自动插入种子数据</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PasswordEncoder passwordEncoder;
    private final SysUserRepository userRepo;
    private final SysRoleRepository roleRepo;
    private final SysUserRoleRepository userRoleRepo;
    private final SysMenuRepository menuRepo;
    private final SysRoleMenuRepository roleMenuRepo;
    private final SysDistrictRepository districtRepo;
    private final SysDepartmentRepository deptRepo;
    private final TFarmlandRepository farmlandRepo;
    private final TDeviceRepository deviceRepo;
    private final TDeviceAlertRepository alertRepo;
    private final TFarmingTaskRepository taskRepo;
    private final TPestDetectRepository detectRepo;
    private final TPestWarningRepository warningRepo;
    private final TPestKnowledgeRepository knowledgeRepo;

    public DataInitializer(PasswordEncoder passwordEncoder, SysUserRepository userRepo,
                           SysRoleRepository roleRepo, SysUserRoleRepository userRoleRepo,
                           SysMenuRepository menuRepo, SysRoleMenuRepository roleMenuRepo,
                           SysDistrictRepository districtRepo, SysDepartmentRepository deptRepo,
                           TFarmlandRepository farmlandRepo, TDeviceRepository deviceRepo,
                           TDeviceAlertRepository alertRepo, TFarmingTaskRepository taskRepo,
                           TPestDetectRepository detectRepo, TPestWarningRepository warningRepo,
                           TPestKnowledgeRepository knowledgeRepo) {
        this.passwordEncoder = passwordEncoder;
        this.userRepo = userRepo; this.roleRepo = roleRepo; this.userRoleRepo = userRoleRepo;
        this.menuRepo = menuRepo; this.roleMenuRepo = roleMenuRepo;
        this.districtRepo = districtRepo; this.deptRepo = deptRepo;
        this.farmlandRepo = farmlandRepo; this.deviceRepo = deviceRepo; this.alertRepo = alertRepo;
        this.taskRepo = taskRepo; this.detectRepo = detectRepo;
        this.warningRepo = warningRepo; this.knowledgeRepo = knowledgeRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepo.count() > 0) {
            log.info("数据已初始化，跳过种子数据插入");
            return;
        }
        log.info("开始初始化开发环境种子数据...");

        String pwd = passwordEncoder.encode("123456");

        // 角色
        SysRole r1 = saveRole("系统管理员", "SYS_ADMIN", "系统管理员，拥有全部权限");
        SysRole r2 = saveRole("市级管理员", "CITY_ADMIN", "市级管理员，查看全市数据");
        SysRole r3 = saveRole("乡镇管理员", "TOWN_ADMIN", "乡镇管理员，管理本乡镇数据");
        SysRole r4 = saveRole("农技人员", "TECHNICIAN", "农业技术人员，跨区县技术指导");
        SysRole r5 = saveRole("农户", "FARMER", "普通农户，查看自家农田");

        // 菜单
        SysMenu m1  = saveMenu("数据大屏",   0L, "MENU", "/dashboard",    "views/dashboard/index.vue",  "Odometer", 1);
        SysMenu m2  = saveMenu("农事管理",   0L, "DIRECTORY", "/farming",   "", "Calendar", 2);
        SysMenu m3  = saveMenu("农事任务",   m2.getId(), "MENU", "/farming", "views/farming/index.vue", "Calendar", 1);
        SysMenu m4  = saveMenu("农田管理",   0L, "MENU", "/farmland",     "views/farmland/index.vue",  "Grid", 3);
        SysMenu m5  = saveMenu("病虫害监测", 0L, "MENU", "/pest",         "views/pest/index.vue",      "Warning", 4);
        SysMenu m6  = saveMenu("设备管理",   0L, "MENU", "/iot/device",   "views/iot/index.vue",       "Cpu", 5);
        SysMenu m7  = saveMenu("系统管理",   0L, "DIRECTORY", "/system",  "", "Setting", 9);
        SysMenu m8  = saveMenu("用户管理",   m7.getId(), "MENU", "/system/user",   "views/system/user.vue",     "User", 1);
        SysMenu m9  = saveMenu("角色管理",   m7.getId(), "MENU", "/system/role",   "views/system/role.vue",     "Avatar", 2);
        SysMenu m10 = saveMenu("菜单管理",   m7.getId(), "MENU", "/system/menu",   "views/system/menu.vue",     "Menu", 3);
        SysMenu m11 = saveMenu("行政区划",   m7.getId(), "MENU", "/system/district","views/system/district.vue", "Location", 4);
        SysMenu m12 = saveMenu("部门管理",   m7.getId(), "MENU", "/system/dept",    "views/system/dept.vue",     "OfficeBuilding", 5);
        SysMenu m13 = saveMenu("审计日志",   m7.getId(), "MENU", "/system/audit",   "views/system/audit.vue",    "DocumentChecked", 6);

        // 🆕 GIS地图
        SysMenu m14 = saveMenu("GIS地图",   0L, "MENU", "/map", "views/map/MapView.vue", "Monitor", 1);
        // 🆕 AI农技助手
        SysMenu m23 = saveMenu("AI农技助手", 0L, "MENU", "/ai/assistant", "views/ai/index.vue", "ChatDotRound", 7);
        // 🆕 数据参考（含子菜单）
        SysMenu m15 = saveMenu("数据参考",   0L, "DIRECTORY", "/reference", "", "Collection", 6);
        SysMenu m16 = saveMenu("农业统计",   m15.getId(), "MENU", "/reference/agri-stats", "views/reference/AgriStatsView.vue", "DataAnalysis", 1);
        SysMenu m17 = saveMenu("作物品种",   m15.getId(), "MENU", "/reference/crop-varieties", "views/reference/CropVarietiesView.vue", "Grape", 2);
        SysMenu m18 = saveMenu("地理标志产品", m15.getId(), "MENU", "/reference/geo-products", "views/reference/GeoProductsView.vue", "Medal", 3);
        SysMenu m19 = saveMenu("病虫害知识库", m15.getId(), "MENU", "/reference/pest-knowledge", "views/reference/PestKnowledgeView.vue", "Warning", 4);
        SysMenu m20 = saveMenu("气候数据",   m15.getId(), "MENU", "/reference/climate", "views/reference/ClimateView.vue", "Cloudy", 5);
        SysMenu m21 = saveMenu("农产品价格", m15.getId(), "MENU", "/reference/crop-prices", "views/reference/PriceView.vue", "Money", 6);
        SysMenu m22 = saveMenu("设施农业",   m15.getId(), "MENU", "/reference/facility-agri", "views/reference/FacilityAgriView.vue", "House", 7);

        // 角色-菜单
        assignMenus(r1, m1,m14,m23,m2,m3,m4,m5,m6,m15,m16,m17,m18,m19,m20,m21,m22,m7,m8,m9,m10,m11,m12,m13);
        assignMenus(r2, m1,m14,m23,m2,m3,m4,m5,m6,m15,m16,m17,m18,m19,m20,m21,m22,m7);
        assignMenus(r3, m1,m14,m23,m2,m3,m4,m5,m6,m15,m16,m17,m18,m19,m20,m21,m22);
        assignMenus(r4, m1,m14,m23,m2,m3,m4,m5,m6,m15,m16,m17,m18,m19,m20,m21,m22);
        assignMenus(r5, m1,m14,m23,m2,m4);

        // 用户
        SysUser u1 = saveUser("admin",  pwd, "系统管理员", "13800000001", 1L, "411400", 1);
        SysUser u2 = saveUser("city",   pwd, "市级管理员", "13800000002", 1L, "411400", 0);
        SysUser u3 = saveUser("town",   pwd, "乡镇管理员", "13800000003", 1L, "411481001", 0);
        SysUser u4 = saveUser("tech",   pwd, "农技人员",   "13800000004", 1L, "411400", 0);
        SysUser u5 = saveUser("farmer", pwd, "张大爷",     "13800000005", null, "411426001", 0);

        assignRole(u1, r1); assignRole(u2, r2); assignRole(u3, r3);
        assignRole(u4, r4); assignRole(u5, r5);

        // 区划
        saveDistrict("411400", "商丘市", "0", 1);
        saveDistrict("411402", "梁园区", "411400", 2);
        saveDistrict("411403", "睢阳区", "411400", 2);
        saveDistrict("411481", "永城市", "411400", 2);
        saveDistrict("411426", "夏邑县", "411400", 2);
        saveDistrict("411425", "虞城县", "411400", 2);
        saveDistrict("411424", "柘城县", "411400", 2);
        saveDistrict("411423", "宁陵县", "411400", 2);
        saveDistrict("411422", "睢县",   "411400", 2);
        saveDistrict("411421", "民权县", "411400", 2);
        saveDistrict("411402001", "平原街道", "411402", 3);
        saveDistrict("411402002", "双八镇",   "411402", 3);
        saveDistrict("411481001", "演集镇",   "411481", 3);
        saveDistrict("411481002", "芒山镇",   "411481", 3);
        saveDistrict("411426001", "城关镇",   "411426", 3);

        // 部门
        saveDept("商丘市农业农村局", 0L, "SQ-AGRI", "李局长");
        saveDept("技术推广科", 1L, "SQ-TECH", "王科长");
        saveDept("植物保护站", 1L, "SQ-PEST", "赵站长");
        saveDept("永城市农业局", 0L, "YC-AGRI", "刘局长");
        saveDept("夏邑县农业局", 0L, "XY-AGRI", "陈局长");

        // 地块
        TFarmland fl1 = saveFarmland("SQ-YC-SM-00001", "城关镇东片小麦田", "411481", "东关村", 125.50, "CULTIVATED", "潮土", "张大爷", "SPRINKLER", 1, 116.3897, 33.9291);
        TFarmland fl2 = saveFarmland("SQ-YC-MS-00001", "芒山镇高标准农田", "411481", "芒山村", 210.00, "CULTIVATED", "两合土", "芒山合作社", "DRIP", 1, 116.5123, 34.0156);
        TFarmland fl3 = saveFarmland("SQ-XY-CG-00001", "城关镇经济作物区", "411426", "西关村", 85.30, "CULTIVATED", "褐土", "李大叔", "FLOOD", 0, 116.1305, 34.2371);
        saveFarmland("SQ-LY-SB-00001", "双八镇蔬菜基地",  "411402", "双八村", 45.00, "GREENHOUSE", "潮土", "梁园农业公司", "DRIP", 0, 115.6543, 34.4291);
        saveFarmland("SQ-LY-PY-00001", "平原街道试验田",  "411402", "平原村", 30.00, "CULTIVATED", "潮土", "平原村集体", "SPRINKLER", 1, 115.6123, 34.4412);

        // 设备
        saveDevice("DEV-SOIL-001", "土壤墒情传感器A1", "SOIL_SENSOR", fl1.getId(), "411481", 116.3897, 33.9291, "ONLINE");
        saveDevice("DEV-SOIL-002", "土壤墒情传感器B1", "SOIL_SENSOR", fl2.getId(), "411481", 116.5123, 34.0156, "ONLINE");
        saveDevice("DEV-WS-001",   "田间气象站W1",     "WEATHER_STATION", fl2.getId(), "411481", 116.5130, 34.0160, "ONLINE");
        TDevice d4 = saveDevice("DEV-CAM-001",  "虫情摄像头C1",  "CAMERA", fl1.getId(), "411481", 116.3900, 33.9295, "OFFLINE");
        saveDevice("DEV-SOIL-003", "土壤传感器X1",    "SOIL_SENSOR", fl3.getId(), "411426", 116.1305, 34.2371, "FAULT");
        saveDevice("DEV-PUMP-001", "水泵控制器P1",    "PUMP", fl2.getId(), "411481", 116.5118, 34.0152, "ONLINE");

        // 告警
        TDeviceAlert a1 = new TDeviceAlert(); a1.setDeviceId(d4.getId()); a1.setAlertType("OFFLINE"); a1.setAlertLevel("WARNING"); a1.setMessage("虫情摄像头C1离线超过2小时"); a1.setIsResolved(0); a1.setCreateTime(LocalDateTime.now().minusHours(2)); alertRepo.save(a1);

        // 农事任务
        saveTask(fl1.getId(), "IRRIGATE", "拔节期灌溉", LocalDate.of(2026,4,1), LocalDate.of(2026,4,2), "COMPLETED", "张大爷", "阴", 16.0);
        saveTask(fl1.getId(), "HARVEST",  "小麦收获",   LocalDate.of(2026,6,10), null, "PENDING", "张大爷", null, null);
        saveTask(fl2.getId(), "SOW",      "夏玉米播种", LocalDate.of(2026,6,15), null, "PENDING", "李大叔", null, null);
        saveTask(fl3.getId(), "SPRAY",    "蚜虫防治",   LocalDate.of(2026,4,10), LocalDate.of(2026,4,10), "COMPLETED", "李大叔", "晴", 22.0);

        // 病虫害
        saveDetect(fl1.getId(), "小麦蚜虫", "INSECT", "WHEAT", "MANUAL", "MEDIUM", 15.5, LocalDate.of(2026,4,8), "叶片背面可见蚜虫密集", 1);
        saveDetect(fl1.getId(), "小麦白粉病", "DISEASE", "WHEAT", "IMAGE", "LOW", 5.0, LocalDate.of(2026,4,20), "叶片白色粉状物", 0);
        saveDetect(fl3.getId(), "玉米螟", "INSECT", "CORN", "TRAP", "LOW", 3.0, LocalDate.of(2026,5,15), "诱捕器捕获成虫3只", 1);

        TPestWarning w = new TPestWarning(); w.setPestName("小麦蚜虫"); w.setWarningLevel("WARNING"); w.setWarningScope("TOWN"); w.setScopeCode("411402002"); w.setTitle("双八镇小麦蚜虫预警"); w.setContent("近期气温回升，蚜虫繁殖加快"); w.setSuggestion("建议立即喷施吡虫啉"); w.setPublishTime(LocalDateTime.now()); w.setExpireTime(LocalDateTime.now().plusDays(10)); w.setStatus("ACTIVE"); warningRepo.save(w);

        saveKnowledge("小麦蚜虫", "INSECT", "Sitobion avenae", "小麦,大麦", "叶片和穗部聚集大量蚜虫", "气温16-25℃最适繁殖", "清除杂草+保护天敌+化学防治", "吡虫啉、啶虫脒", 14, 7);
        saveKnowledge("小麦白粉病", "DISEASE", "Blumeria graminis", "小麦", "叶片白色粉状霉层", "气温15-20℃高湿易发生", "抗病品种+合理密植+三唑酮", "三唑酮、戊唑醇", 21, 5);
        saveKnowledge("玉米螟", "INSECT", "Ostrinia furnacalis", "玉米,高粱,棉花", "幼虫钻蛀茎秆和果穗", "一年2-3代", "处理寄主+赤眼蜂+药剂", "辛硫磷、Bt制剂", 30, 6);

        log.info("种子数据初始化完成！测试账号: admin/123456, city/123456, farmer/123456");
    }

    private SysRole saveRole(String name, String code, String desc) { SysRole r = new SysRole(); r.setRoleName(name); r.setRoleCode(code); r.setDescription(desc); r.setStatus(1); r.setCreateTime(LocalDateTime.now()); r.setUpdateTime(LocalDateTime.now()); return roleRepo.save(r); }
    private SysMenu saveMenu(String name, Long pid, String type, String path, String comp, String icon, int sort) { SysMenu m = new SysMenu(); m.setMenuName(name); m.setParentId(pid); m.setMenuType(type); m.setPath(path); m.setComponent(comp); m.setIcon(icon); m.setSortOrder(sort); m.setStatus(1); m.setVisible(1); m.setCreateTime(LocalDateTime.now()); m.setUpdateTime(LocalDateTime.now()); return menuRepo.save(m); }
    private void assignMenus(SysRole role, SysMenu... menus) { for (SysMenu m : menus) { SysRoleMenu rm = new SysRoleMenu(); rm.setRoleId(role.getId()); rm.setMenuId(m.getId()); roleMenuRepo.save(rm); } }
    private SysUser saveUser(String uname, String pwd, String name, String phone, Long deptId, String district, int isAdmin) { SysUser u = new SysUser(); u.setUsername(uname); u.setPassword(pwd); u.setRealName(name); u.setPhone(phone); u.setDeptId(deptId); u.setDistrictCode(district); u.setStatus(1); u.setIsAdmin(isAdmin); u.setCreateTime(LocalDateTime.now()); u.setUpdateTime(LocalDateTime.now()); return userRepo.save(u); }
    private void assignRole(SysUser user, SysRole role) { SysUserRole ur = new SysUserRole(); ur.setUserId(user.getId()); ur.setRoleId(role.getId()); userRoleRepo.save(ur); }
    private void saveDistrict(String code, String name, String parent, int level) { SysDistrict d = new SysDistrict(); d.setCode(code); d.setName(name); d.setParentCode(parent); d.setLevel(level); d.setSortOrder(1); d.setCreateTime(LocalDateTime.now()); districtRepo.save(d); }
    private void saveDept(String name, Long pid, String code, String leader) { SysDepartment d = new SysDepartment(); d.setDeptName(name); d.setParentId(pid); d.setDeptCode(code); d.setLeader(leader); d.setStatus(1); d.setCreateTime(LocalDateTime.now()); d.setUpdateTime(LocalDateTime.now()); deptRepo.save(d); }
    private TFarmland saveFarmland(String code, String name, String district, String village, double area, String landType, String soil, String owner, String irrig, int highStd, double lng, double lat) { TFarmland f = new TFarmland(); f.setFarmlandCode(code); f.setFarmlandName(name); f.setDistrictCode(district); f.setVillageName(village); f.setAreaMu(BigDecimal.valueOf(area)); f.setLandType(landType); f.setSoilType(soil); f.setOwnerName(owner); f.setIrrigationType(irrig); f.setIsHighStd(highStd); f.setLng(BigDecimal.valueOf(lng)); f.setLat(BigDecimal.valueOf(lat)); f.setStatus("ACTIVE"); f.setCreateTime(LocalDateTime.now()); f.setUpdateTime(LocalDateTime.now()); return farmlandRepo.save(f); }
    private TDevice saveDevice(String code, String name, String type, Long flId, String district, double lng, double lat, String status) { TDevice d = new TDevice(); d.setDeviceCode(code); d.setDeviceName(name); d.setDeviceType(type); d.setFarmlandId(flId); d.setDistrictCode(district); d.setLng(BigDecimal.valueOf(lng)); d.setLat(BigDecimal.valueOf(lat)); d.setStatus(status); d.setCreateTime(LocalDateTime.now()); d.setUpdateTime(LocalDateTime.now()); if ("ONLINE".equals(status)) d.setLastHeartbeat(LocalDateTime.now()); return deviceRepo.save(d); }
    private void saveTask(Long flId, String type, String name, LocalDate planned, LocalDate actual, String status, String operator, String weather, Double temp) { TFarmingTask t = new TFarmingTask(); t.setFarmlandId(flId); t.setTaskType(type); t.setTaskName(name); t.setPlannedDate(planned); t.setActualDate(actual); t.setStatus(status); t.setOperatorName(operator); if (weather != null) t.setWeatherCond(weather); if (temp != null) t.setTemperature(BigDecimal.valueOf(temp)); t.setCreateTime(LocalDateTime.now()); taskRepo.save(t); }
    private void saveDetect(Long flId, String pest, String type, String crop, String method, String level, double area, LocalDate date, String symptom, int confirmed) { TPestDetect d = new TPestDetect(); d.setFarmlandId(flId); d.setPestName(pest); d.setPestType(type); d.setCropType(crop); d.setDetectMethod(method); d.setSeverityLevel(level); d.setAffectedAreaMu(BigDecimal.valueOf(area)); d.setDetectDate(date); d.setSymptom(symptom); d.setIsConfirmed(confirmed); d.setCreateTime(LocalDateTime.now()); detectRepo.save(d); }
    private void saveKnowledge(String name, String type, String sci, String crops, String symptom, String rule, String control, String pesticide, int interval, int severity) { TPestKnowledge k = new TPestKnowledge(); k.setPestName(name); k.setPestType(type); k.setScientificName(sci); k.setAffectedCrops(crops); k.setSymptom(symptom); k.setOccurrenceRule(rule); k.setControlMethod(control); k.setRecommendedPesticide(pesticide); k.setSafetyInterval(interval); k.setSeverityIndex(severity); k.setCreateTime(LocalDateTime.now()); knowledgeRepo.save(k); }
}
