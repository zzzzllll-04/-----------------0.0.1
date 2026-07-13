package com.sqnu.server.weather.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 天气记录实体 — 存储实时天气快照，累积历史数据
 */
@Entity
@Table(name = "t_weather_record")
public class WeatherRecord {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 城市名称 */
    @Column(name = "city", nullable = false, length = 50)
    private String city;

    /** 高德 adcode */
    @Column(name = "adcode", length = 10)
    private String adcode;

    /** 天气现象（晴/多云/雨/雪等） */
    @Column(name = "weather", length = 50)
    private String weather;

    /** 温度（℃） */
    @Column(name = "temperature", precision = 5, scale = 1)
    private BigDecimal temperature;

    /** 相对湿度（%） */
    @Column(name = "humidity", precision = 5, scale = 1)
    private BigDecimal humidity;

    /** 风向 */
    @Column(name = "wind_direction", length = 20)
    private String windDirection;

    /** 风力等级 */
    @Column(name = "wind_power", length = 10)
    private String windPower;

    /** 降水量（mm），实时天气可能为空 */
    @Column(name = "rainfall", precision = 6, scale = 1)
    private BigDecimal rainfall;

    /** 数据源（AMAP / MANUAL） */
    @Column(name = "source", length = 20)
    private String source;

    /** 天气报告时间（高德返回的时间） */
    @Column(name = "report_time")
    private LocalDateTime reportTime;

    /** 记录入库时间 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // ==================== Getter/Setter ====================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAdcode() { return adcode; }
    public void setAdcode(String adcode) { this.adcode = adcode; }
    public String getWeather() { return weather; }
    public void setWeather(String weather) { this.weather = weather; }
    public BigDecimal getTemperature() { return temperature; }
    public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }
    public BigDecimal getHumidity() { return humidity; }
    public void setHumidity(BigDecimal humidity) { this.humidity = humidity; }
    public String getWindDirection() { return windDirection; }
    public void setWindDirection(String windDirection) { this.windDirection = windDirection; }
    public String getWindPower() { return windPower; }
    public void setWindPower(String windPower) { this.windPower = windPower; }
    public BigDecimal getRainfall() { return rainfall; }
    public void setRainfall(BigDecimal rainfall) { this.rainfall = rainfall; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public LocalDateTime getReportTime() { return reportTime; }
    public void setReportTime(LocalDateTime reportTime) { this.reportTime = reportTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
