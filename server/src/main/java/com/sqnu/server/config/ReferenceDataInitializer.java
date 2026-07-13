package com.sqnu.server.config;

import com.sqnu.server.reference.entity.*;
import com.sqnu.server.reference.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 参考数据初始化器
 * <p>首次启动时从全网采集的数据自动入库</p>
 */
@Component
@Order(2)
public class ReferenceDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ReferenceDataInitializer.class);

    private final ReferenceAgriStatRepository agriStatRepo;
    private final ReferenceCropVarietyRepository cropVarietyRepo;
    private final ReferenceGeoProductRepository geoProductRepo;
    private final ReferenceClimateRepository climateRepo;
    private final ReferenceCropPriceRepository cropPriceRepo;
    private final ReferenceFacilityAgriRepository facilityRepo;

    public ReferenceDataInitializer(ReferenceAgriStatRepository agriStatRepo,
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

    @Override
    @Transactional
    public void run(String... args) {
        if (agriStatRepo.count() > 0) {
            log.info("参考数据已初始化，跳过");
            return;
        }
        log.info("开始初始化参考数据...");
        initAgriStats();
        initCropVarieties();
        initGeoProducts();
        initClimate();
        initCropPrices();
        initFacilityAgri();
        log.info("参考数据初始化完成！共入库农业统计/作物品种/地理标志/气候/价格/设施农业 六大类数据");
    }

    private void initAgriStats() {
        LocalDateTime now = LocalDateTime.now();

        // 耕地数据 (2024)
        saveStat(2024, "FARMLAND", "耕地总面积", 1025, "万亩", null, null, "商丘市统计局", now);
        saveStat(2024, "FARMLAND", "基本农田面积", 939, "万亩", null, null, "保有率91%", now);
        saveStat(2024, "FARMLAND", "累计建成高标准农田", 325, "万亩", null, null, "至2024年底", now);
        saveStat(2024, "FARMLAND", "2024年新建高标准农田", 59.72, "万亩", null, null, null, now);

        // 种植面积 (2024)
        saveStat(2024, "PLANTING_AREA", "粮食总播种面积", 1647.5, "万亩", -3.29, null, null, now);
        saveStat(2024, "PLANTING_AREA", "小麦播种面积", 906.03, "万亩", -2.60, null, null, now);
        saveStat(2024, "PLANTING_AREA", "玉米播种面积", 658.62, "万亩", -0.79, null, null, now);
        saveStat(2024, "PLANTING_AREA", "蔬菜及食用菌面积", 370.09, "万亩", 7.24, null, null, now);

        // 粮食产量 (2024)
        saveStat(2024, "GRAIN_YIELD", "全年粮食总产量", 714.47, "万吨", -0.4, 3, "142.9亿斤，全省第3位", now);
        saveStat(2024, "GRAIN_YIELD", "夏粮产量", 452.18, "万吨", 8.3, null, null, now);
        saveStat(2024, "GRAIN_YIELD", "秋粮产量", 262.29, "万吨", -12.5, null, null, now);
        saveStat(2024, "GRAIN_YIELD", "小麦产量", 452.14, "万吨", 8.3, null, "90.42亿斤，占全省1/8", now);
        saveStat(2024, "GRAIN_YIELD", "玉米产量", 244.42, "万吨", -12.6, null, null, now);

        // 粮食产量 (2025)
        saveStat(2025, "GRAIN_YIELD", "全年粮食总产量", 735.25, "万吨", 2.9, null, "147.05亿斤，连续10年超140亿斤", now);
        saveStat(2025, "GRAIN_YIELD", "粮食总产目标", 725, "万吨", null, null, "145亿斤目标，实际147.05亿斤超额完成", now);

        // 单产 (2024)
        saveStat(2024, "PER_MU_YIELD", "小麦亩产", 488.5, "公斤/亩", null, null, "977斤/亩", now);
        saveStat(2024, "PER_MU_YIELD", "玉米亩产", 402, "公斤/亩", null, null, "804斤/亩", now);
        saveStat(2024, "PER_MU_YIELD", "大豆亩产", 191, "公斤/亩", null, null, "382斤/亩", now);

        // 农业经济 (2024前三季度)
        saveStat(2024, "ECONOMY", "农林牧渔业总产值", 922, "亿元", null, 5, "前三季度", now);
        saveStat(2024, "ECONOMY", "第一产业增加值", 502, "亿元", null, 2, "前三季度", now);
        saveStat(2024, "ECONOMY", "耕种收综合机械化率", 98.92, "%", null, null, null, now);
        saveStat(2024, "ECONOMY", "主要农作物良种覆盖率", 98, "%", null, null, null, now);
        saveStat(2024, "ECONOMY", "小麦制种面积", 40, "万亩", null, null, "产种1.8亿公斤", now);
    }

    private void saveStat(int year, String category, String name, double value, String unit,
                          Double yoy, Integer rank, String notes, LocalDateTime time) {
        ReferenceAgriStat s = new ReferenceAgriStat();
        s.setStatYear(year);
        s.setCategory(category);
        s.setIndicatorName(name);
        s.setIndicatorValue(BigDecimal.valueOf(value));
        s.setValueUnit(unit);
        if (yoy != null) s.setYoyChange(BigDecimal.valueOf(yoy));
        if (rank != null) s.setProvinceRank(rank);
        s.setNotes(notes);
        s.setCreateTime(time);
        agriStatRepo.save(s);
    }

    private void initCropVarieties() {
        LocalDateTime now = LocalDateTime.now();

        // === 小麦主导品种 ===
        String[][] wheatLeading = {
            {"郑麦136", "半冬性中筋", "LEADING", "东部麦区", "全市", "500-1000万亩级别", "丰产稳产性好，抗灾能力强"},
            {"郑麦1860", "半冬性中筋", "LEADING", "东部麦区", "全市", "1120万亩（全省第一）", "适应性广，综合抗性好"},
            {"周麦36号", "半冬性中筋", "LEADING", "东部麦区", "全市", "500-1000万亩级别", "春季发育平稳，耐倒春寒"},
            {"西农511", "半冬性中强筋", "LEADING", "东部麦区", "全市", null, "抗倒性好，品质优良"},
            {"中麦578", "半冬性强筋", "LEADING", "东部麦区", "全市", null, "强筋优质，抗穗发芽"},
            {"冠麦2号", "半冬性中筋", "LEADING", "东部麦区", "全市", null, "丰产性好"},
            {"百农4199", "半冬性中筋", "LEADING", "东部麦区", "全市", null, "稳产性好"},
        };
        for (String[] w : wheatLeading) addVariety("WHEAT", w[0], w[1], w[2], w[3], w[4], w[5], w[6], "2024-2025", now);

        // === 小麦搭配品种 ===
        String[][] wheatSupport = {
            {"百农207", "半冬性中筋", "SUPPORTING", "东部麦区", "全市（睢县列为主导）", "100-500万亩级别", "老品种，适应性广"},
            {"豫品麦128", "半冬性", "SUPPORTING", "东部麦区", "全市", null, null},
            {"百农607", "半冬性", "SUPPORTING", "东部麦区", "全市", null, null},
            {"新麦26", "半冬性强筋", "SUPPORTING", "东部麦区", "全市", null, "强筋优质麦"},
        };
        for (String[] w : wheatSupport) addVariety("WHEAT", w[0], w[1], w[2], w[3], w[4], w[5], w[6], "2024-2025", now);

        // === 小麦示范品种 ===
        String[] wheatDemo = {"洛麦47", "郑麦918", "新麦60", "稷麦336", "吉兴653"};
        for (String n : wheatDemo) addVariety("WHEAT", n, null, "DEMO", "东部麦区", "全市", null, null, "2024-2025", now);

        // === 玉米主导品种 ===
        String[][] cornLeading = {
            {"MY73", "紧凑型", "LEADING", "黄淮海夏玉米区", "全市", null, "耐密植，抗逆性强"},
            {"秋乐368", "紧凑型", "LEADING", "黄淮海夏玉米区", "全市", null, "高产稳产"},
            {"裕丰303", "紧凑型", "LEADING", "黄淮海夏玉米区", "全市", null, "适应性强"},
            {"郑单958", "紧凑型", "LEADING", "黄淮海夏玉米区", "永城市推荐", "8.68亿亩（全国第1）", "经典品种，产量稳定"},
            {"浚单20", "紧凑型", "LEADING", "黄淮海夏玉米区", "永城市推荐", "2.85亿亩（全国第5）", "经典品种"},
        };
        for (String[] c : cornLeading) addVariety("CORN", c[0], c[1], c[2], c[3], c[4], c[5], c[6], "2024-2025", now);
    }

    private void addVariety(String crop, String name, String type, String level,
                            String region, String districts, String areaLevel, String features,
                            String dataYear, LocalDateTime time) {
        ReferenceCropVariety v = new ReferenceCropVariety();
        v.setCropType(crop);
        v.setVarietyName(name);
        v.setVarietyType(type);
        v.setRecommendLevel(level);
        v.setApplicableRegion(region);
        v.setRecommendedDistricts(districts);
        v.setProvinceAreaLevel(areaLevel);
        v.setFeatures(features);
        v.setDataYear(dataYear);
        v.setCreateTime(time);
        cropVarietyRepo.save(v);
    }

    private void initGeoProducts() {
        LocalDateTime now = LocalDateTime.now();
        Object[][] products = {
            {"永城富硒小麦粉", "永城市", "粮食", "NATIONAL_BRAND", "中国农业品牌目录", "富硒特色，永城支柱产业", 0, "超170亿元（全市合计）"},
            {"柘城辣椒", "柘城县", "调味品", "NATIONAL_BRAND", "中国农业品牌目录", "三樱椒品质优良，品牌'亚东柘宝'", 1, null},
            {"宁陵金顶谢花酥梨", "宁陵县", "水果", "GEOGRAPHICAL_INDICATION", "中国特色农产品优势区", "皮薄酥脆、汁多味甜", 1, null},
            {"夏邑西瓜", "夏邑县", "水果", "GEOGRAPHICAL_INDICATION", "河南特色农产品优势区", "品质优良", 1, null},
            {"民权花生", "民权县", "经济作物", "GEOGRAPHICAL_INDICATION", "2025年获国家认定", "品质优良，油料作物", 0, null},
            {"夏邑白菜", "夏邑县", "蔬菜", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"娄店芦笋", "睢阳区", "蔬菜", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"虞城荠菜", "虞城县", "蔬菜", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"惠楼山药", "虞城县", "蔬菜", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"郭村马铃薯", "睢阳区", "蔬菜", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"虞城酥梨", "虞城县", "水果", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"冯桥红薯", "睢阳区", "蔬菜", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"虞城苹果", "虞城县", "水果", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"夏邑何首乌", "夏邑县", "中药材", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "中药材", 0, null},
            {"勒马花生", "睢阳区", "经济作物", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"李口西瓜", "睢阳区", "水果", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"梁园辣椒", "梁园区", "调味品", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"民权葡萄", "民权县", "水果", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"睢阳黄花菜", "睢阳区", "蔬菜", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "品质优良", 0, null},
            {"夏邑板山羊", "夏邑县", "畜牧", "GEOGRAPHICAL_INDICATION", "地理标志农产品", "畜牧产品", 0, null},
        };
        for (Object[] p : products) {
            ReferenceGeoProduct g = new ReferenceGeoProduct();
            g.setProductName((String) p[0]);
            g.setCounty((String) p[1]);
            g.setCategory((String) p[2]);
            g.setCertificationLevel((String) p[3]);
            g.setBrandLevelDesc((String) p[4]);
            g.setFeatures((String) p[5]);
            g.setIsNatlAdvantageZone((Integer) p[6]);
            g.setAnnualOutputValue((String) p[7]);
            g.setCreateTime(now);
            geoProductRepo.save(g);
        }
    }

    private void initClimate() {
        LocalDateTime now = LocalDateTime.now();
        // 温度
        addClimate("年平均气温", "TEMPERATURE", 14.3, 13.9, 14.7, "°C", null, 1, now);
        addClimate("极端最高气温", "TEMPERATURE", null, null, 43.6, "°C", "历史极值", 2, now);
        addClimate("极端最低气温", "TEMPERATURE", null, -23.4, null, "°C", "历史极值", 3, now);
        addClimate("最热月(7月)均温", "TEMPERATURE", 27.4, 27.1, 27.7, "°C", null, 4, now);
        addClimate("最冷月(1月)均温", "TEMPERATURE", 0.15, -0.9, 1.2, "°C", null, 5, now);
        addClimate("年均相对湿度", "TEMPERATURE", 70.9, null, null, "%", null, 6, now);
        // 降水
        addClimate("年均降水量", "PRECIPITATION", 708.0, 652.0, 874.0, "mm", "集中在夏季6-8月(占50-65%)", 1, now);
        addClimate("最大年降水量", "PRECIPITATION", null, null, 1246.0, "mm", null, 2, now);
        addClimate("最小年降水量", "PRECIPITATION", 322.7, null, null, "mm", null, 3, now);
        addClimate("最大日降水量", "PRECIPITATION", null, null, 193.3, "mm", null, 4, now);
        addClimate("7月降水量(最大月)", "PRECIPITATION", 208.0, null, null, "mm", null, 5, now);
        addClimate("1月降水量(最小月)", "PRECIPITATION", 14.0, null, null, "mm", null, 6, now);
        // 日照
        addClimate("年均日照时数", "SUNSHINE", 2355.0, 2200.0, 2509.0, "小时", "日照率约55%", 1, now);
        addClimate("太阳总辐射量", "SUNSHINE", 4823.0, null, null, "兆焦/㎡/年", null, 2, now);
        addClimate("全年可照时数", "SUNSHINE", 4430.8, null, null, "小时", null, 3, now);
        // 无霜期
        addClimate("无霜期天数", "FROST", 211.0, 201.0, 218.0, "天", "初霜10月下旬-11月上旬，终霜3月下旬-4月上旬", 1, now);
        // 风
        addClimate("年均风速", "WIND", 2.7, 2.1, 3.3, "m/s", "春夏南风偏东，秋冬北风偏东", 1, now);
        addClimate("最大风速", "WIND", null, null, 22.0, "m/s", null, 2, now);
        // 生长季
        addClimate("生长季天数", "GROWING_SEASON", 225.0, null, null, "天", "3月下旬-11月上旬", 1, now);
        addClimate("≥0℃积温", "GROWING_SEASON", null, null, null, "°C", "5100-5300°C", 2, now);
        addClimate("≥10℃积温", "GROWING_SEASON", null, null, null, "°C", "4600-4800°C", 3, now);
    }

    private void addClimate(String name, String cat, Double mean, Double min, Double max, String unit, String note, int order, LocalDateTime time) {
        ReferenceClimate c = new ReferenceClimate();
        c.setIndicatorName(name); c.setCategory(cat); c.setValueUnit(unit); c.setNotes(note);
        c.setSortOrder(order); c.setCreateTime(time);
        if (mean != null) c.setMeanValue(BigDecimal.valueOf(mean));
        if (min != null) c.setMinValue(BigDecimal.valueOf(min));
        if (max != null) c.setMaxValue(BigDecimal.valueOf(max));
        climateRepo.save(c);
    }

    private void initCropPrices() {
        LocalDateTime now = LocalDateTime.now();
        // 小麦最低收购价
        savePrice("WHEAT", "小麦", "MIN_PURCHASE", "一等", 1.23, "2025", null, "国家在河南启动托市收购，五连涨", now);
        savePrice("WHEAT", "小麦", "MIN_PURCHASE", "二等", 1.21, "2025", null, null, now);
        savePrice("WHEAT", "小麦", "MIN_PURCHASE", "三等", 1.19, "2025-2026", null, "发改价格〔2024〕1405号", now);
        // 小麦市场价
        savePrice("WHEAT", "小麦", "MARKET", null, 1.22, "2025-2026", "STABLE", "面粉加工企业小幅提价收购", now);
        // 玉米
        savePrice("CORN", "玉米", "MARKET", null, 1.06, "2025-2026", "UP", "无最低收购价，完全市场化；短期偏强运行", now);
        // 大豆
        savePrice("SOYBEAN", "大豆", "MARKET", null, 2.45, "2025-2026", "STABLE", "参考河南省价格监测", now);
        // 花生
        savePrice("PEANUT", "花生", "MARKET", null, 3.40, "2025-2026", "STABLE", "参考市场价格", now);
        // 稻谷最低收购价
        savePrice("RICE", "稻谷(早籼)", "MIN_PURCHASE", null, 1.27, "2025", null, "国家最低收购价", now);
        savePrice("RICE", "稻谷(中晚籼)", "MIN_PURCHASE", null, 1.32, "2025", null, "国家最低收购价", now);
        savePrice("RICE", "稻谷(粳稻)", "MIN_PURCHASE", null, 1.35, "2025", null, "国家最低收购价", now);
    }

    private void savePrice(String cropType, String name, String priceType, String grade, double price, String year, String trend, String notes, LocalDateTime time) {
        ReferenceCropPrice p = new ReferenceCropPrice();
        p.setCropType(cropType); p.setCropName(name); p.setPriceType(priceType);
        p.setGrade(grade); p.setPrice(BigDecimal.valueOf(price)); p.setPriceYear(year);
        p.setTrend(trend); p.setNotes(notes); p.setCreateTime(time);
        cropPriceRepo.save(p);
    }

    private void initFacilityAgri() {
        LocalDateTime now = LocalDateTime.now();
        Object[][] facilities = {
            {"梁园区", "孙福集乡", "3000多座", "10000多亩", "小青菜", "亩净收入约2000元", "冷库30多座，合作社79家", "带动数百户", 115.58, 34.45},
            {"梁园区", "谢集镇", null, "超1万亩", "小青菜", "亩净利润1000-2000元", "日出货量4-5万斤", null, 115.60, 34.43},
            {"梁园区", "水池铺镇", null, "4.3万亩", "辣椒", "冷库60余座", "年速冻辣椒240万吨，加工企业10个", "6000余户", 115.62, 34.41},
            {"梁园区", "双八镇", "1680座", "1.12万亩", "草莓", "9.02亿元(2024)", "全产业链", "8000人", 115.66, 34.44},
            {"梁园区", "李庄镇", "200多座", null, "蔬菜", "560多万元(2024)", "智慧农场", null, 115.64, 34.46},
            {"睢阳区", "李口镇", "1701座", null, "小青菜", "5100万元", "一年7-8茬，户均增收2.1万元", null, 115.73, 34.35},
            {"夏邑县", "北岭镇", null, "1000余亩", "黄瓜/蔬菜", "智能化大棚亩产翻倍至2万多斤", "30栋智能日光温室，物联网系统", null, 116.13, 34.22},
        };
        for (Object[] f : facilities) {
            ReferenceFacilityAgri fa = new ReferenceFacilityAgri();
            fa.setDistrict((String) f[0]); fa.setTown((String) f[1]);
            fa.setGreenhouseCount((String) f[2]); fa.setAreaMu((String) f[3]);
            fa.setMainCrop((String) f[4]); fa.setAnnualOutputValue((String) f[5]);
            fa.setFeatures((String) f[6]); fa.setEmployment((String) f[7]);
            fa.setLng(BigDecimal.valueOf((Double) f[8])); fa.setLat(BigDecimal.valueOf((Double) f[9]));
            fa.setCreateTime(now);
            facilityRepo.save(fa);
        }
    }
}
