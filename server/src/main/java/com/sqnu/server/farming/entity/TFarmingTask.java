package com.sqnu.server.farming.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_farming_task")
public class TFarmingTask {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "farmland_id", nullable = false) private Long farmlandId;
    @Column(name = "task_type", nullable = false, length = 30) private String taskType;
    @Column(name = "task_name", nullable = false, length = 100) private String taskName;
    @Column(name = "planned_date") private LocalDate plannedDate;
    @Column(name = "actual_date") private LocalDate actualDate;
    @Column(name = "status", length = 20) private String status = "PENDING";
    @Column(name = "operator_name", length = 50) private String operatorName;
    @Lob @Column(name = "detail") private String detail;
    @Column(name = "weather_cond", length = 50) private String weatherCond;
    @Column(name = "temperature", precision = 5, scale = 1) private BigDecimal temperature;
    @Column(name = "humidity", precision = 5, scale = 1) private BigDecimal humidity;
    @Column(name = "cost_yuan", precision = 10, scale = 2) private BigDecimal costYuan;
    @Lob @Column(name = "remark") private String remark;
    @Column(name = "create_by") private Long createBy;
    @Column(name = "create_time") private LocalDateTime createTime;
    @Column(name = "update_time") private LocalDateTime updateTime;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getFarmlandId() { return farmlandId; } public void setFarmlandId(Long farmlandId) { this.farmlandId = farmlandId; }
    public String getTaskType() { return taskType; } public void setTaskType(String taskType) { this.taskType = taskType; }
    public String getTaskName() { return taskName; } public void setTaskName(String taskName) { this.taskName = taskName; }
    public LocalDate getPlannedDate() { return plannedDate; } public void setPlannedDate(LocalDate plannedDate) { this.plannedDate = plannedDate; }
    public LocalDate getActualDate() { return actualDate; } public void setActualDate(LocalDate actualDate) { this.actualDate = actualDate; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getOperatorName() { return operatorName; } public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
    public String getDetail() { return detail; } public void setDetail(String detail) { this.detail = detail; }
    public String getWeatherCond() { return weatherCond; } public void setWeatherCond(String weatherCond) { this.weatherCond = weatherCond; }
    public BigDecimal getTemperature() { return temperature; } public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }
    public BigDecimal getHumidity() { return humidity; } public void setHumidity(BigDecimal humidity) { this.humidity = humidity; }
    public BigDecimal getCostYuan() { return costYuan; } public void setCostYuan(BigDecimal costYuan) { this.costYuan = costYuan; }
    public String getRemark() { return remark; } public void setRemark(String remark) { this.remark = remark; }
    public Long getCreateBy() { return createBy; } public void setCreateBy(Long createBy) { this.createBy = createBy; }
    public LocalDateTime getCreateTime() { return createTime; } public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; } public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
