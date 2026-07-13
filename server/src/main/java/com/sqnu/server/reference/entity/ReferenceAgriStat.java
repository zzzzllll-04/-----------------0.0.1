package com.sqnu.server.reference.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 农业统计数据实体
 * <p>映射 t_reference_agri_stat 表，存储商丘市历年农业核心指标</p>
 */
@Entity
@Table(name = "t_reference_agri_stat")
public class ReferenceAgriStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 数据年份 */
    @Column(name = "stat_year", nullable = false)
    private Integer statYear;

    /** 数据类别: FARMLAND/GRAIN_YIELD/PLANTING_AREA/PER_MU_YIELD/ECONOMY */
    @Column(name = "category", nullable = false, length = 30)
    private String category;

    /** 指标名称 */
    @Column(name = "indicator_name", nullable = false, length = 100)
    private String indicatorName;

    /** 指标值 */
    @Column(name = "indicator_value", precision = 15, scale = 2)
    private BigDecimal indicatorValue;

    /** 指标单位 */
    @Column(name = "value_unit", length = 20)
    private String valueUnit;

    /** 同比变化(%) */
    @Column(name = "yoy_change", precision = 6, scale = 2)
    private BigDecimal yoyChange;

    /** 全省排名 */
    @Column(name = "province_rank")
    private Integer provinceRank;

    /** 备注 */
    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getStatYear() { return statYear; }
    public void setStatYear(Integer statYear) { this.statYear = statYear; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getIndicatorName() { return indicatorName; }
    public void setIndicatorName(String indicatorName) { this.indicatorName = indicatorName; }
    public BigDecimal getIndicatorValue() { return indicatorValue; }
    public void setIndicatorValue(BigDecimal indicatorValue) { this.indicatorValue = indicatorValue; }
    public String getValueUnit() { return valueUnit; }
    public void setValueUnit(String valueUnit) { this.valueUnit = valueUnit; }
    public BigDecimal getYoyChange() { return yoyChange; }
    public void setYoyChange(BigDecimal yoyChange) { this.yoyChange = yoyChange; }
    public Integer getProvinceRank() { return provinceRank; }
    public void setProvinceRank(Integer provinceRank) { this.provinceRank = provinceRank; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
