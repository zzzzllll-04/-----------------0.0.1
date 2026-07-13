package com.sqnu.server.weather.controller;

import com.sqnu.server.common.R;
import com.sqnu.server.weather.entity.WeatherRecord;
import com.sqnu.server.weather.service.WeatherService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 天气控制器 — 实时天气 + 历史数据 + 气候参考
 */
@RestController
@RequestMapping("/api/v1/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /** 获取实时天气 */
    @GetMapping("/realtime")
    public R<Map<String, Object>> realtime(@RequestParam(defaultValue = "商丘市") String city) {
        WeatherRecord record = weatherService.getRealtime(city);
        Map<String, Object> data = new LinkedHashMap<>();
        if (record != null) {
            data.put("city", record.getCity());
            data.put("weather", record.getWeather());
            data.put("temperature", record.getTemperature());
            data.put("humidity", record.getHumidity());
            data.put("windDirection", record.getWindDirection());
            data.put("windPower", record.getWindPower());
            data.put("rainfall", record.getRainfall());
            data.put("reportTime", record.getReportTime());
            data.put("source", record.getSource());
        }
        return R.ok(data);
    }

    /** 获取历史天气记录（默认最近7天） */
    @GetMapping("/history")
    public R<List<WeatherRecord>> history(
            @RequestParam(defaultValue = "商丘市") String city,
            @RequestParam(defaultValue = "7") int days) {
        return R.ok(weatherService.getHistory(city, days));
    }

    /** 手动触发天气抓取 */
    @PostMapping("/fetch")
    public R<Map<String, Object>> fetch(@RequestParam(defaultValue = "商丘市") String city) {
        WeatherRecord record = weatherService.fetchAndSave(city);
        Map<String, Object> data = new LinkedHashMap<>();
        if (record != null) {
            data.put("city", record.getCity());
            data.put("weather", record.getWeather());
            data.put("temperature", record.getTemperature());
            data.put("humidity", record.getHumidity());
            data.put("reportTime", record.getReportTime());
            data.put("source", record.getSource());
        }
        return R.ok(data);
    }

    /** 获取气候参考数据（历史平均气候指标） */
    @GetMapping("/climate")
    public R<Map<String, Object>> climate() {
        return R.ok(weatherService.getClimateReference());
    }
}
