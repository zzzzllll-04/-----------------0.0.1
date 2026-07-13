package com.sqnu.server.farming.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_fertilizer_log")
public class TFertilizerLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "farmland_id", nullable = false) private Long farmlandId;
    @Column(name = "task_id") private Long taskId;
    @Column(name = "fertilizer_name", nullable = false, length = 100) private String fertilizerName;
    @Column(name = "category", length = 30) private String category;
    @Column(name = "dosage_kg_mu", precision = 10, scale = 2) private BigDecimal dosageKgMu;
    @Column(name = "total_amount_kg", precision = 10, scale = 2) private BigDecimal totalAmountKg;
    @Column(name = "method", length = 50) private String method;
    @Column(name = "apply_date") private LocalDate applyDate;
    @Column(name = "operator_name", length = 50) private String operatorName;
    @Column(name = "cost_yuan", precision = 10, scale = 2) private BigDecimal costYuan;
    @Lob @Column(name = "remark") private String remark;
    @Column(name = "create_time") private LocalDateTime createTime;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getFarmlandId() { return farmlandId; } public void setFarmlandId(Long farmlandId) { this.farmlandId = farmlandId; }
    public Long getTaskId() { return taskId; } public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getFertilizerName() { return fertilizerName; } public void setFertilizerName(String fertilizerName) { this.fertilizerName = fertilizerName; }
    public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
    public BigDecimal getDosageKgMu() { return dosageKgMu; } public void setDosageKgMu(BigDecimal dosageKgMu) { this.dosageKgMu = dosageKgMu; }
    public BigDecimal getTotalAmountKg() { return totalAmountKg; } public void setTotalAmountKg(BigDecimal totalAmountKg) { this.totalAmountKg = totalAmountKg; }
    public String getMethod() { return method; } public void setMethod(String method) { this.method = method; }
    public LocalDate getApplyDate() { return applyDate; } public void setApplyDate(LocalDate applyDate) { this.applyDate = applyDate; }
    public String getOperatorName() { return operatorName; } public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
    public BigDecimal getCostYuan() { return costYuan; } public void setCostYuan(BigDecimal costYuan) { this.costYuan = costYuan; }
    public String getRemark() { return remark; } public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; } public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
