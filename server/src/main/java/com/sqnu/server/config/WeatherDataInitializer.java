package com.sqnu.server.config;

import com.sqnu.server.weather.entity.WeatherRecord;
import com.sqnu.server.weather.repository.WeatherRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 天气数据初始化器 — 首次启动时插入历史天气快照数据
 */
@Component
@Order(3)
public class WeatherDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(WeatherDataInitializer.class);
    private final WeatherRecordRepository weatherRepo;

    public WeatherDataInitializer(WeatherRecordRepository weatherRepo) {
        this.weatherRepo = weatherRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (weatherRepo.count() > 0) {
            log.info("天气历史数据已存在，跳过初始化");
            return;
        }
        log.info("开始初始化近期天气历史数据（模拟近30天）...");

        LocalDateTime now = LocalDateTime.now();
        String city = "商丘市";
        String adcode = "411400";

        // 模拟近30天天气数据（每天2条：上午+下午）
        String[][] weatherData = {
            // {daysAgo, weather, temp, humidity, windDir, windPower, rainfall}
            {"0",  "多云", "32.5", "55", "南", "3", null},
            {"0",  "晴",   "28.0", "48", "东南", "2", null},
            {"1",  "晴",   "33.0", "45", "南", "3", null},
            {"1",  "晴",   "29.5", "42", "南", "2", null},
            {"2",  "阴",   "30.0", "60", "北", "4", "5.2"},
            {"2",  "小雨", "26.5", "78", "北", "3", "12.8"},
            {"3",  "多云", "31.0", "52", "东", "3", null},
            {"3",  "多云", "27.5", "50", "东南", "2", null},
            {"4",  "晴",   "34.0", "40", "南", "3", null},
            {"4",  "晴",   "30.0", "38", "南", "2", null},
            {"5",  "小雨", "28.5", "72", "东北", "4", "8.5"},
            {"5",  "阴",   "25.0", "80", "北", "3", "3.0"},
            {"6",  "多云", "32.5", "54", "南", "3", null},
            {"6",  "晴",   "28.0", "48", "东南", "2", null},
            {"7",  "大雨", "26.0", "85", "东", "5", "32.0"},
            {"7",  "中雨", "24.0", "90", "东北", "4", "18.5"},
            {"8",  "多云", "30.5", "58", "北", "3", null},
            {"8",  "晴",   "27.0", "50", "西北", "2", null},
            {"9",  "晴",   "33.5", "42", "南", "3", null},
            {"9",  "晴",   "29.0", "40", "南", "2", null},
            {"10", "多云", "31.0", "55", "东", "3", null},
            {"10", "阴",   "27.5", "62", "东南", "2", null},
            {"11", "雷阵雨","25.5","88", "北", "5", "45.0"},
            {"11", "中雨", "23.0", "92", "北", "4", "22.0"},
            {"12", "多云", "29.0", "60", "东北", "3", null},
            {"12", "晴",   "26.0", "52", "东", "2", null},
            {"13", "晴",   "34.5", "38", "南", "3", null},
            {"13", "晴",   "30.5", "36", "南", "2", null},
            {"14", "多云", "32.0", "50", "东南", "3", null},
            {"14", "小雨", "28.0", "65", "东", "3", "2.5"},
            // 15-30天前的数据（代表性天气）
            {"16", "晴",   "32.0", "44", "南", "3", null},
            {"18", "阴",   "28.5", "62", "北", "4", null},
            {"20", "中雨", "24.0", "85", "东北", "4", "15.0"},
            {"22", "多云", "31.5", "52", "东", "3", null},
            {"24", "晴",   "35.0", "36", "南", "3", null},
            {"26", "小雨", "27.0", "70", "北", "3", "6.5"},
            {"28", "多云", "30.0", "55", "东南", "3", null},
            {"30", "晴",   "33.5", "41", "南", "3", null},
        };

        for (String[] row : weatherData) {
            int daysAgo = Integer.parseInt(row[0]);
            WeatherRecord r = new WeatherRecord();
            r.setCity(city);
            r.setAdcode(adcode);
            r.setWeather(row[1]);
            r.setTemperature(new BigDecimal(row[2]));
            r.setHumidity(new BigDecimal(row[3]));
            r.setWindDirection(row[4]);
            r.setWindPower(row[5]);
            if (row.length > 6 && row[6] != null) r.setRainfall(new BigDecimal(row[6]));
            r.setSource("MANUAL");
            // 上午10点和下午4点各一条
            int hour = r.getWeather().contains("雨") || r.getWeather().contains("阴") ? 14 : 10;
            r.setReportTime(now.minusDays(daysAgo).withHour(hour).withMinute(0).withSecond(0));
            r.setCreateTime(now.minusDays(daysAgo).withHour(hour).withMinute(5).withSecond(0));
            weatherRepo.save(r);
        }

        log.info("天气历史数据初始化完成！共 {} 条记录", weatherData.length);
    }
}
