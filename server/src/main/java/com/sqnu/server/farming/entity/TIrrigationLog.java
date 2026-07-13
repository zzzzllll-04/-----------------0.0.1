package com.sqnu.server.farming.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_irrigation_log")
public class TIrrigationLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "farmland_id", nullable = false) private Long farmlandId;
    @Column(name = "task_id") private Long taskId;
    @Column(name = "water_volume_m3", nullable = false, precision = 10, scale = 2) private BigDecimal waterVolumeM3;
    @Column(name = "method", length = 50) private String method;
    @Column(name = "duration_min") private Integer durationMin;
    @Column(name = "start_time") private LocalDateTime startTime;
    @Column(name = "end_time") private LocalDateTime endTime;
    @Column(name = "soil_moisture_before", precision = 4, scale = 1) private BigDecimal soilMoistureBefore;
    @Column(name = "soil_moisture_after", precision = 4, scale = 1) private BigDecimal soilMoistureAfter;
    @Column(name = "rainfall_mm", precision = 5, scale = 1) private BigDecimal rainfallMm;
    @Column(name = "operator_name", length = 50) private String operatorName;
    @Column(name = "cost_yuan", precision = 10, scale = 2) private BigDecimal costYuan;
    @Lob @Column(name = "remark") private String remark;
    @Column(name = "create_time") private LocalDateTime createTime;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getFarmlandId() { return farmlandId; } public void setFarmlandId(Long farmlandId) { this.farmlandId = farmlandId; }
    public Long getTaskId() { return taskId; } public void setTaskId(Long taskId) { this.taskId = taskId; }
    public BigDecimal getWaterVolumeM3() { return waterVolumeM3; } public void setWaterVolumeM3(BigDecimal waterVolumeM3) { this.waterVolumeM3 = waterVolumeM3; }
    public String getMethod() { return method; } public void setMethod(String method) { this.method = method; }
    public Integer getDurationMin() { return durationMin; } public void setDurationMin(Integer durationMin) { this.durationMin = durationMin; }
    public LocalDateTime getStartTime() { return startTime; } public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; } public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public BigDecimal getSoilMoistureBefore() { return soilMoistureBefore; } public void setSoilMoistureBefore(BigDecimal soilMoistureBefore) { this.soilMoistureBefore = soilMoistureBefore; }
    public BigDecimal getSoilMoistureAfter() { return soilMoistureAfter; } public void setSoilMoistureAfter(BigDecimal soilMoistureAfter) { this.soilMoistureAfter = soilMoistureAfter; }
    public BigDecimal getRainfallMm() { return rainfallMm; } public void setRainfallMm(BigDecimal rainfallMm) { this.rainfallMm = rainfallMm; }
    public String getOperatorName() { return operatorName; } public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
    public BigDecimal getCostYuan() { return costYuan; } public void setCostYuan(BigDecimal costYuan) { this.costYuan = costYuan; }
    public String getRemark() { return remark; } public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; } public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
