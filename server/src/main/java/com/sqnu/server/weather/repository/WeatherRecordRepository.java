package com.sqnu.server.weather.repository;

import com.sqnu.server.weather.entity.WeatherRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 天气记录仓库
 */
public interface WeatherRecordRepository extends JpaRepository<WeatherRecord, Long> {

    /** 获取最新一条记录 */
    Optional<WeatherRecord> findTopByOrderByReportTimeDesc();

    /** 按时间范围查询 */
    @Query("SELECT w FROM WeatherRecord w WHERE w.reportTime >= :since ORDER BY w.reportTime DESC")
    List<WeatherRecord> findSince(@Param("since") LocalDateTime since);

    /** 按城市和时间范围查询 */
    @Query("SELECT w FROM WeatherRecord w WHERE w.city = :city AND w.reportTime >= :since ORDER BY w.reportTime DESC")
    List<WeatherRecord> findByCitySince(@Param("city") String city, @Param("since") LocalDateTime since);

    /** 获取每日记录（每天取一条，用于历史趋势） */
    @Query(value = """
        SELECT * FROM t_weather_record
        WHERE id IN (
            SELECT MIN(id) FROM t_weather_record
            WHERE report_time >= :since
            GROUP BY CAST(report_time AS DATE)
        )
        ORDER BY report_time DESC
        """, nativeQuery = true)
    List<WeatherRecord> findDailySnapshotsSince(@Param("since") LocalDateTime since);
}
