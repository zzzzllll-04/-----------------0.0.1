package com.sqnu.server.config;

import com.sqnu.server.farmland.entity.TFarmland;
import com.sqnu.server.farmland.repository.TFarmlandRepository;
import com.sqnu.server.iot.entity.TDevice;
import com.sqnu.server.iot.entity.TDeviceAlert;
import com.sqnu.server.iot.repository.TDeviceAlertRepository;
import com.sqnu.server.iot.repository.TDeviceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 物联网设备数据初始化器 — 基于高标准农田建设标准配置
 * <p>覆盖全部9区县，涵盖8种设备类型，关联地块，含告警数据</p>
 *
 * 设备类型：
 *   SOIL_SENSOR     — 土壤墒情传感器（温度/湿度/电导率）
 *   WEATHER_STATION — 田间小气候自动气象站（温/湿/风/雨/辐射）
 *   CAMERA          — 虫情测报灯/视频监控
 *   PUMP            — 智能水泵/灌溉阀门控制器
 *   FERTIGATION     — 水肥一体机
 *   GREENHOUSE_CTRL — 大棚环境控制器（温/湿/CO₂/光照）
 *   SPORAD_CAPTURE  — 孢子捕捉仪
 *   WATER_LEVEL     — 地下水位/水质监测
 */
@Component
@Order(5)
public class DeviceDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DeviceDataInitializer.class);

    private final TDeviceRepository deviceRepo;
    private final TDeviceAlertRepository alertRepo;
    private final TFarmlandRepository farmlandRepo;

    public DeviceDataInitializer(TDeviceRepository deviceRepo,
                                  TDeviceAlertRepository alertRepo,
                                  TFarmlandRepository farmlandRepo) {
        this.deviceRepo = deviceRepo;
        this.alertRepo = alertRepo;
        this.farmlandRepo = farmlandRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (deviceRepo.count() > 6) {
            log.info("物联网设备数据已扩展，跳过初始化");
            return;
        }
        log.info("开始初始化商丘市各区县物联网设备数据...");

        LocalDateTime now = LocalDateTime.now();
        List<TFarmland> allFarmlands = farmlandRepo.findByStatus("ACTIVE");

        int deviceSeq = 7; // 前6个设备在 DataInitializer 中已创建
        int alertCount = 0;

        // ========================================
        // 永城市 (411481) — 10块地，高标准农田大县
        // ========================================
        deviceSeq = deployForDistrict(allFarmlands, "411481", "YC", now, deviceSeq);
        // 夏邑县 (411426) — 7块地，设施蔬菜+智能温室
        deviceSeq = deployForDistrict(allFarmlands, "411426", "XY", now, deviceSeq);
        // 虞城县 (411425) — 6块地，30万亩省级试点
        deviceSeq = deployForDistrict(allFarmlands, "411425", "YCX", now, deviceSeq);
        // 柘城县 (411424) — 5块地
        deviceSeq = deployForDistrict(allFarmlands, "411424", "ZC", now, deviceSeq);
        // 宁陵县 (411423) — 4块地
        deviceSeq = deployForDistrict(allFarmlands, "411423", "NL", now, deviceSeq);
        // 睢县 (411422) — 4块地
        deviceSeq = deployForDistrict(allFarmlands, "411422", "SX", now, deviceSeq);
        // 民权县 (411421) — 4块地
        deviceSeq = deployForDistrict(allFarmlands, "411421", "MQ", now, deviceSeq);
        // 梁园区 (411402) — 7块地，设施蔬菜发达
        deviceSeq = deployForDistrict(allFarmlands, "411402", "LY", now, deviceSeq);
        // 睢阳区 (411403) — 5块地
        deviceSeq = deployForDistrict(allFarmlands, "411403", "SY", now, deviceSeq);

        // 生成告警
        alertCount = generateAlerts(now);

        log.info("物联网设备数据初始化完成！共 {} 台设备，{} 条告警，覆盖全部9区县",
                deviceRepo.count(), alertCount);
    }

    private int deployForDistrict(List<TFarmland> farmlands, String districtCode,
                                   String prefix, LocalDateTime now, int seq) {
        List<TFarmland> districtFarmlands = farmlands.stream()
                .filter(f -> districtCode.equals(f.getDistrictCode()))
                .toList();

        for (TFarmland f : districtFarmlands) {
            BigDecimal lng = f.getLng();
            BigDecimal lat = f.getLat();
            Long fid = f.getId();
            boolean isGreenhouse = "GREENHOUSE".equals(f.getLandType());
            boolean isOrchard = "ORCHARD".equals(f.getLandType());
            boolean isHighStd = f.getIsHighStd() != null && f.getIsHighStd() == 1;
            double area = f.getAreaMu() != null ? f.getAreaMu().doubleValue() : 100;

            // 1. 每块地至少1个土壤墒情传感器（大面积地块多配）
            int soilCount = area >= 500 ? 3 : area >= 200 ? 2 : 1;
            for (int i = 0; i < soilCount; i++) {
                saveDevice("DEV-SOIL-" + String.format("%03d", seq++),
                        f.getFarmlandName() + (soilCount > 1 ? "墒情" + (i + 1) : "墒情传感器"),
                        "SOIL_SENSOR", fid, districtCode,
                        shiftLng(lng, i * 0.001), shiftLat(lat, i * 0.001),
                        "MQTT", isHighStd ? "ONLINE" : (Math.random() > 0.2 ? "ONLINE" : "OFFLINE"),
                        "192.168." + (seq % 255) + "." + (seq % 200 + 10), 1883 + (seq % 10),
                        isHighStd ? "v3.2.1" : "v2.8.5", "河南智慧农业设备有限公司",
                        LocalDate.of(2024, 3 + (seq % 10), 1 + (seq % 28)),
                        "4层土壤监测(10/20/40/60cm)，温度精度±0.3°C，湿度精度±2%", now);
            }

            // 2. 每块地配虫情测报灯或摄像头（大面积+高标准优先）
            if (isHighStd || area >= 200) {
                saveDevice("DEV-CAM-" + String.format("%03d", seq++),
                        f.getFarmlandName() + "虫情监测",
                        "CAMERA", fid, districtCode,
                        shiftLng(lng, 0.0005), shiftLat(lat, 0.0005),
                        "HTTP", (Math.random() > 0.15 ? "ONLINE" : "OFFLINE"),
                        "192.168." + (seq % 255) + "." + (seq % 200 + 10), 80,
                        "v4.1.0", "浙江托普云农科技",
                        LocalDate.of(2024, 4 + (seq % 8), 1 + (seq % 28)),
                        "AI虫情识别，自动拍照上传，支持200+种害虫识别", now);
            }

            // 3. 大棚地块配环境控制器 + 水肥一体机
            if (isGreenhouse) {
                saveDevice("DEV-GH-" + String.format("%03d", seq++),
                        f.getFarmlandName() + "大棚控制器",
                        "GREENHOUSE_CTRL", fid, districtCode,
                        shiftLng(lng, 0.0008), shiftLat(lat, -0.0003),
                        "MQTT", "ONLINE",
                        "192.168." + (seq % 255) + "." + (seq % 200 + 10), 1883,
                        "v5.0.0", "北京京鹏环球科技",
                        LocalDate.of(2024, 5 + (seq % 7), 1 + (seq % 28)),
                        "温湿度/CO₂/光照四合一传感器，自动卷帘/通风/补光控制", now);

                saveDevice("DEV-FERT-" + String.format("%03d", seq++),
                        f.getFarmlandName() + "水肥一体机",
                        "FERTIGATION", fid, districtCode,
                        shiftLng(lng, 0.0010), shiftLat(lat, -0.0006),
                        "MQTT", (Math.random() > 0.1 ? "ONLINE" : "FAULT"),
                        "192.168." + (seq % 255) + "." + (seq % 200 + 10), 1883,
                        "v3.8.0", "山东华泰保尔",
                        LocalDate.of(2024, 4 + (seq % 8), 1 + (seq % 28)),
                        "精准配肥，4通道独立控制，EC/pH自动调节", now);
            }

            // 4. 大面积地块配气象站（300亩以上+高标准）
            if (area >= 300 && isHighStd) {
                saveDevice("DEV-WS-" + String.format("%03d", seq++),
                        f.getFarmlandName() + "田间气象站",
                        "WEATHER_STATION", fid, districtCode,
                        shiftLng(lng, 0.0015), shiftLat(lat, 0.0010),
                        "MQTT", "ONLINE",
                        "192.168." + (seq % 255) + "." + (seq % 200 + 10), 1883,
                        "v4.5.2", "北京华云尚通",
                        LocalDate.of(2024, 3 + (seq % 10), 1 + (seq % 28)),
                        "7要素(温/湿/气压/风速/风向/雨量/总辐射)，每10分钟上报", now);
            }

            // 5. 高标准农田配智能水泵
            if (isHighStd && !"RAIN_FED".equals(f.getIrrigationType())) {
                saveDevice("DEV-PUMP-" + String.format("%03d", seq++),
                        f.getFarmlandName() + "智能灌溉泵站",
                        "PUMP", fid, districtCode,
                        shiftLng(lng, -0.0010), shiftLat(lat, -0.0005),
                        "MQTT", (Math.random() > 0.1 ? "ONLINE" : "FAULT"),
                        "192.168." + (seq % 255) + "." + (seq % 200 + 10), 1883,
                        "v2.6.3", "上海华维节水科技",
                        LocalDate.of(2024, 5 + (seq % 7), 1 + (seq % 28)),
                        "变频控制，恒压供水，支持远程启停和流量监测", now);
            }

            // 6. 果园配孢子捕捉仪
            if (isOrchard) {
                saveDevice("DEV-SPR-" + String.format("%03d", seq++),
                        f.getFarmlandName() + "孢子捕捉仪",
                        "SPORAD_CAPTURE", fid, districtCode,
                        shiftLng(lng, 0.0012), shiftLat(lat, -0.0008),
                        "HTTP", "ONLINE",
                        "192.168." + (seq % 255) + "." + (seq % 200 + 10), 80,
                        "v3.0.1", "浙江托普云农科技",
                        LocalDate.of(2024, 5 + (seq % 7), 1 + (seq % 28)),
                        "自动采集空气中病原孢子，显微镜成像AI识别", now);
            }

            // 7. 地下水位监测（每区配2-3个代表性点位）
            if (f.getId() % 7 == 0) {
                saveDevice("DEV-WL-" + String.format("%03d", seq++),
                        f.getFarmlandName() + "地下水位监测",
                        "WATER_LEVEL", fid, districtCode,
                        shiftLng(lng, 0.0003), shiftLat(lat, -0.0010),
                        "MQTT", "ONLINE",
                        "192.168." + (seq % 255) + "." + (seq % 200 + 10), 1883,
                        "v2.1.0", "北京地星伟业",
                        LocalDate.of(2023, 10, 15),
                        "地下水位埋深监测，量程0-50m，精度±1cm，每小时上报", now);
            }
        }
        return seq;
    }

    private int generateAlerts(LocalDateTime now) {
        List<TDevice> allDevices = deviceRepo.findAll();
        int count = 0;

        for (TDevice d : allDevices) {
            // 离线设备生成离线告警
            if ("OFFLINE".equals(d.getStatus())) {
                saveAlert(d.getId(), "OFFLINE", "WARNING", null, null, null,
                        d.getDeviceName() + " 离线超过2小时", 0, now.minusHours(2));
                count++;
            }
            // FAULT设备生成故障告警
            if ("FAULT".equals(d.getStatus())) {
                saveAlert(d.getId(), "FAULT", "ERROR", "voltage", new BigDecimal("11.2"),
                        new BigDecimal("12.0"),
                        d.getDeviceName() + " 电压异常(11.2V)，低于阈值12.0V", 0, now.minusHours(1));
                count++;
            }
            // 随机给部分在线设备生成传感器阈值告警
            if ("ONLINE".equals(d.getStatus()) && d.getDeviceType().equals("SOIL_SENSOR") && Math.random() > 0.7) {
                String[] metrics = {"soil_moisture", "soil_temperature", "soil_ec"};
                String[] names = {"土壤湿度", "土壤温度", "土壤电导率"};
                int idx = (int) (Math.random() * 3);
                saveAlert(d.getId(), "THRESHOLD", "INFO", metrics[idx],
                        metrics[idx].equals("soil_moisture") ? new BigDecimal("18.5") :
                        metrics[idx].equals("soil_temperature") ? new BigDecimal("32.0") : new BigDecimal("1.8"),
                        metrics[idx].equals("soil_moisture") ? new BigDecimal("20.0") :
                        metrics[idx].equals("soil_temperature") ? new BigDecimal("30.0") : new BigDecimal("1.5"),
                        d.getDeviceName() + " " + names[idx] + "超出阈值", 0, now.minusMinutes(30));
                count++;
            }
            // 水泵类生成流量异常告警
            if ("ONLINE".equals(d.getStatus()) && d.getDeviceType().equals("PUMP") && Math.random() > 0.75) {
                saveAlert(d.getId(), "FLOW_ANOMALY", "WARNING", "flow_rate",
                        new BigDecimal("0.8"), new BigDecimal("2.0"),
                        d.getDeviceName() + " 流量偏低(0.8m³/h)，正常范围2.0-5.0m³/h，请检查管路", 0, now.minusMinutes(15));
                count++;
            }
        }
        return count;
    }

    // ==================== 辅助方法 ====================
    private TDevice saveDevice(String code, String name, String type, Long farmlandId,
                                String districtCode, BigDecimal lng, BigDecimal lat,
                                String protocol, String status, String ip, int port,
                                String firmware, String manufacturer, LocalDate installDate,
                                String remark, LocalDateTime now) {
        TDevice d = new TDevice();
        d.setDeviceCode(code);
        d.setDeviceName(name);
        d.setDeviceType(type);
        d.setFarmlandId(farmlandId);
        d.setDistrictCode(districtCode);
        d.setLng(lng);
        d.setLat(lat);
        d.setProtocol(protocol);
        d.setStatus(status);
        d.setIpAddress(ip);
        d.setPort(port);
        d.setFirmwareVersion(firmware);
        d.setManufacturer(manufacturer);
        d.setInstallDate(installDate);
        d.setRemark(remark);
        d.setCreateTime(now);
        d.setUpdateTime(now);
        if ("ONLINE".equals(status)) {
            d.setLastHeartbeat(now.minusMinutes((long) (Math.random() * 10)));
            d.setBatteryLevel(70 + (int) (Math.random() * 30));
            d.setSignalStrength(-50 - (int) (Math.random() * 40));
        } else if ("FAULT".equals(status)) {
            d.setLastHeartbeat(now.minusHours(1 + (long) (Math.random() * 5)));
            d.setBatteryLevel(20 + (int) (Math.random() * 30));
            d.setSignalStrength(-80 - (int) (Math.random() * 20));
        } else {
            d.setLastHeartbeat(now.minusHours(2 + (long) (Math.random() * 24)));
            d.setBatteryLevel((int) (Math.random() * 40));
            d.setSignalStrength(-90 - (int) (Math.random() * 10));
        }
        deviceRepo.save(d);
        return d;
    }

    private void saveAlert(Long deviceId, String type, String level, String metric,
                            BigDecimal value, BigDecimal threshold, String msg,
                            int resolved, LocalDateTime time) {
        TDeviceAlert a = new TDeviceAlert();
        a.setDeviceId(deviceId);
        a.setAlertType(type);
        a.setAlertLevel(level);
        a.setMetricName(metric);
        a.setMetricValue(value);
        a.setThresholdValue(threshold);
        a.setMessage(msg);
        a.setIsResolved(resolved);
        a.setCreateTime(time);
        if (resolved == 1) {
            a.setResolvedTime(time.plusHours(1));
            a.setResolutionNote("维修人员已处理，设备恢复正常");
        }
        alertRepo.save(a);
    }

    private BigDecimal shiftLng(BigDecimal base, double offset) {
        return base != null ? BigDecimal.valueOf(base.doubleValue() + offset) : BigDecimal.valueOf(115.65 + offset);
    }

    private BigDecimal shiftLat(BigDecimal base, double offset) {
        return base != null ? BigDecimal.valueOf(base.doubleValue() + offset) : BigDecimal.valueOf(34.41 + offset);
    }
}
