package com.sqnu.server.weather.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqnu.server.reference.entity.ReferenceClimate;
import com.sqnu.server.reference.repository.ReferenceClimateRepository;
import com.sqnu.server.weather.entity.WeatherRecord;
import com.sqnu.server.weather.repository.WeatherRecordRepository;
import com.sqnu.server.weather.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 天气服务实现 — 对接高德天气 API + 本地数据库存储
 */
@Service
public class WeatherServiceImpl implements WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherServiceImpl.class);
    private static final String AMAP_WEATHER_URL = "https://restapi.amap.com/v3/weather/weatherInfo";

    private final WeatherRecordRepository weatherRepo;
    private final ReferenceClimateRepository climateRepo;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${amap.api.key:}")
    private String amapApiKey;

    /** 商丘市 adcode */
    private static final String SHANGQIU_ADCODE = "411400";
    private static final String SHANGQIU_CITY = "商丘市";

    public WeatherServiceImpl(WeatherRecordRepository weatherRepo,
                              ReferenceClimateRepository climateRepo,
                              RestTemplate restTemplate,
                              ObjectMapper objectMapper) {
        this.weatherRepo = weatherRepo;
        this.climateRepo = climateRepo;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public WeatherRecord getRealtime(String city) {
        if (city == null || city.isBlank()) city = SHANGQIU_CITY;
        // 先尝试从数据库获取1小时内的最新记录
        return weatherRepo.findTopByOrderByReportTimeDesc().orElse(null);
    }

    @Override
    public List<WeatherRecord> getHistory(String city, int days) {
        if (city == null || city.isBlank()) city = SHANGQIU_CITY;
        if (days <= 0) days = 7;
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return weatherRepo.findByCitySince(city, since);
    }

    @Override
    @Transactional
    public WeatherRecord fetchAndSave(String city) {
        if (city == null || city.isBlank()) city = SHANGQIU_CITY;
        if (amapApiKey == null || amapApiKey.isBlank() || amapApiKey.startsWith("sk-")) {
            log.warn("高德 API Key 未配置或无效，无法获取实时天气");
            return weatherRepo.findTopByOrderByReportTimeDesc().orElse(null);
        }

        try {
            String url = AMAP_WEATHER_URL + "?key=" + amapApiKey + "&city=" + SHANGQIU_ADCODE + "&extensions=base";
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (!"1".equals(root.path("status").asText())) {
                log.warn("高德天气API返回异常: {}", response);
                return weatherRepo.findTopByOrderByReportTimeDesc().orElse(null);
            }

            JsonNode live = root.path("lives").get(0);
            if (live == null) return null;

            WeatherRecord record = new WeatherRecord();
            record.setCity(live.path("city").asText(SHANGQIU_CITY));
            record.setAdcode(live.path("adcode").asText(SHANGQIU_ADCODE));
            record.setWeather(live.path("weather").asText());
            record.setTemperature(parseDecimal(live.path("temperature").asText()));
            record.setHumidity(parseDecimal(live.path("humidity").asText()));
            record.setWindDirection(live.path("winddirection").asText());
            record.setWindPower(live.path("windpower").asText());
            record.setRainfall(parseDecimal(live.path("rainfall").asText()));
            record.setSource("AMAP");
            record.setReportTime(parseDateTime(live.path("reporttime").asText()));
            record.setCreateTime(LocalDateTime.now());

            weatherRepo.save(record);
            log.info("天气数据已保存: {} {}°C 湿度{}%", record.getCity(), record.getTemperature(), record.getHumidity());
            return record;

        } catch (Exception e) {
            log.error("获取天气数据失败: {}", e.getMessage());
            return weatherRepo.findTopByOrderByReportTimeDesc().orElse(null);
        }
    }

    @Override
    public Map<String, Object> getClimateReference() {
        List<ReferenceClimate> all = climateRepo.findAll();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("climateType", "暖温带半湿润大陆性季风气候");
        String[] cats = {"TEMPERATURE","PRECIPITATION","SUNSHINE","FROST","WIND","GROWING_SEASON"};
        String[] catNames = {"温度", "降水", "日照", "无霜期", "风", "生长季"};
        for (int i = 0; i < cats.length; i++) {
            List<ReferenceClimate> items = climateRepo.findByCategoryOrderBySortOrderAsc(cats[i]);
            if (!items.isEmpty()) data.put(catNames[i], items);
        }
        return data;
    }

    /** 定时任务：每小时自动抓取一次天气数据 */
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void scheduledFetch() {
        log.info("定时抓取天气数据...");
        fetchAndSave(SHANGQIU_CITY);
    }

    private BigDecimal parseDecimal(String val) {
        if (val == null || val.isBlank()) return null;
        try { return new BigDecimal(val); }
        catch (NumberFormatException e) { return null; }
    }

    private LocalDateTime parseDateTime(String val) {
        if (val == null || val.isBlank()) return LocalDateTime.now();
        try { return LocalDateTime.parse(val.replace(" ", "T")); }
        catch (Exception e) { return LocalDateTime.now(); }
    }
}
