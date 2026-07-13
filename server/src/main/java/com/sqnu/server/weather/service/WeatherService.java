package com.sqnu.server.weather.service;

import com.sqnu.server.weather.entity.WeatherRecord;

import java.util.List;
import java.util.Map;

/**
 * 天气服务接口
 */
public interface WeatherService {

    /** 获取最新实时天气 */
    WeatherRecord getRealtime(String city);

    /** 获取历史天气记录 */
    List<WeatherRecord> getHistory(String city, int days);

    /** 手动触发天气数据抓取 */
    WeatherRecord fetchAndSave(String city);

    /** 获取气候参考数据（从 reference_climate 表） */
    Map<String, Object> getClimateReference();
}
