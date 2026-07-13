package com.sqnu.server.farming.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_pesticide_log")
public class TPesticideLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "farmland_id", nullable = false) private Long farmlandId;
    @Column(name = "task_id") private Long taskId;
    @Column(name = "pesticide_name", nullable = false, length = 100) private String pesticideName;
    @Column(name = "category", length = 30) private String category;
    @Column(name = "active_ingredient", length = 200) private String activeIngredient;
    @Column(name = "concentration", length = 100) private String concentration;
    @Column(name = "dosage_ml_mu", precision = 10, scale = 2) private BigDecimal dosageMlMu;
    @Column(name = "total_amount", precision = 10, scale = 2) private BigDecimal totalAmount;
    @Column(name = "method", length = 50) private String method;
    @Column(name = "apply_date") private LocalDate applyDate;
    @Column(name = "safety_interval") private Integer safetyInterval;
    @Column(name = "operator_name", length = 50) private String operatorName;
    @Column(name = "cost_yuan", precision = 10, scale = 2) private BigDecimal costYuan;
    @Lob @Column(name = "remark") private String remark;
    @Column(name = "create_time") private LocalDateTime createTime;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getFarmlandId() { return farmlandId; } public void setFarmlandId(Long farmlandId) { this.farmlandId = farmlandId; }
    public Long getTaskId() { return taskId; } public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getPesticideName() { return pesticideName; } public void setPesticideName(String pesticideName) { this.pesticideName = pesticideName; }
    public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
    public String getActiveIngredient() { return activeIngredient; } public void setActiveIngredient(String activeIngredient) { this.activeIngredient = activeIngredient; }
    public String getConcentration() { return concentration; } public void setConcentration(String concentration) { this.concentration = concentration; }
    public BigDecimal getDosageMlMu() { return dosageMlMu; } public void setDosageMlMu(BigDecimal dosageMlMu) { this.dosageMlMu = dosageMlMu; }
    public BigDecimal getTotalAmount() { return totalAmount; } public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getMethod() { return method; } public void setMethod(String method) { this.method = method; }
    public LocalDate getApplyDate() { return applyDate; } public void setApplyDate(LocalDate applyDate) { this.applyDate = applyDate; }
    public Integer getSafetyInterval() { return safetyInterval; } public void setSafetyInterval(Integer safetyInterval) { this.safetyInterval = safetyInterval; }
    public String getOperatorName() { return operatorName; } public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
    public BigDecimal getCostYuan() { return costYuan; } public void setCostYuan(BigDecimal costYuan) { this.costYuan = costYuan; }
    public String getRemark() { return remark; } public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; } public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
