package com.sqnu.server.farmland.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 作物记录实体
 * <p>映射 t_crop_record 表</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "t_crop_record")
public class TCropRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "farmland_id", nullable = false)
    private Long farmlandId;

    @Column(name = "crop_type", nullable = false, length = 50)
    private String cropType;

    @Column(name = "variety", length = 100)
    private String variety;

    @Column(name = "season", length = 20)
    private String season;

    @Column(name = "sow_date")
    private LocalDate sowDate;

    @Column(name = "harvest_date")
    private LocalDate harvestDate;

    @Column(name = "density", precision = 10, scale = 2)
    private BigDecimal density;

    @Column(name = "expected_yield", precision = 10, scale = 2)
    private BigDecimal expectedYield;

    @Column(name = "actual_yield", precision = 10, scale = 2)
    private BigDecimal actualYield;

    @Column(name = "yield_unit", length = 10)
    private String yieldUnit = "kg/亩";

    @Lob
    @Column(name = "fertilizer_used")
    private String fertilizerUsed;

    @Lob
    @Column(name = "pesticide_used")
    private String pesticideUsed;

    @Column(name = "status", length = 20)
    private String status = "GROWING";

    @Lob
    @Column(name = "remark")
    private String remark;

    @Column(name = "create_by")
    private Long createBy;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getFarmlandId() { return farmlandId; }
    public void setFarmlandId(Long farmlandId) { this.farmlandId = farmlandId; }
    public String getCropType() { return cropType; }
    public void setCropType(String cropType) { this.cropType = cropType; }
    public String getVariety() { return variety; }
    public void setVariety(String variety) { this.variety = variety; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
    public LocalDate getSowDate() { return sowDate; }
    public void setSowDate(LocalDate sowDate) { this.sowDate = sowDate; }
    public LocalDate getHarvestDate() { return harvestDate; }
    public void setHarvestDate(LocalDate harvestDate) { this.harvestDate = harvestDate; }
    public BigDecimal getDensity() { return density; }
    public void setDensity(BigDecimal density) { this.density = density; }
    public BigDecimal getExpectedYield() { return expectedYield; }
    public void setExpectedYield(BigDecimal expectedYield) { this.expectedYield = expectedYield; }
    public BigDecimal getActualYield() { return actualYield; }
    public void setActualYield(BigDecimal actualYield) { this.actualYield = actualYield; }
    public String getYieldUnit() { return yieldUnit; }
    public void setYieldUnit(String yieldUnit) { this.yieldUnit = yieldUnit; }
    public String getFertilizerUsed() { return fertilizerUsed; }
    public void setFertilizerUsed(String fertilizerUsed) { this.fertilizerUsed = fertilizerUsed; }
    public String getPesticideUsed() { return pesticideUsed; }
    public void setPesticideUsed(String pesticideUsed) { this.pesticideUsed = pesticideUsed; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Long getCreateBy() { return createBy; }
    public void setCreateBy(Long createBy) { this.createBy = createBy; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
