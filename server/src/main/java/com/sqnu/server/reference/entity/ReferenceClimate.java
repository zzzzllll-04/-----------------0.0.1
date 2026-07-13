package com.sqnu.server.reference.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 气候参考数据实体 — 商丘市气候指标
 */
@Entity
@Table(name = "t_reference_climate")
public class ReferenceClimate {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    /** 指标名称 */
    @Column(name = "indicator_name", nullable = false, length = 100)
    private String indicatorName;

    /** 指标类别: TEMPERATURE/PRECIPITATION/SUNSHINE/FROST/WIND/GROWING_SEASON */
    @Column(name = "category", nullable = false, length = 30)
    private String category;

    /** 平均值 */
    @Column(name = "mean_value", precision = 10, scale = 2)
    private BigDecimal meanValue;

    /** 最小值 */
    @Column(name = "min_value", precision = 10, scale = 2)
    private BigDecimal minValue;

    /** 最大值 */
    @Column(name = "max_value", precision = 10, scale = 2)
    private BigDecimal maxValue;

    /** 单位 */
    @Column(name = "value_unit", length = 20)
    private String valueUnit;

    /** 季节分布说明 */
    @Column(name = "seasonal_distribution", length = 200)
    private String seasonalDistribution;

    /** 备注 */
    @Column(name = "notes", length = 500)
    private String notes;

    /** 排序 */
    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    // ==================== Getter/Setter ====================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIndicatorName() { return indicatorName; }
    public void setIndicatorName(String indicatorName) { this.indicatorName = indicatorName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getMeanValue() { return meanValue; }
    public void setMeanValue(BigDecimal meanValue) { this.meanValue = meanValue; }
    public BigDecimal getMinValue() { return minValue; }
    public void setMinValue(BigDecimal minValue) { this.minValue = minValue; }
    public BigDecimal getMaxValue() { return maxValue; }
    public void setMaxValue(BigDecimal maxValue) { this.maxValue = maxValue; }
    public String getValueUnit() { return valueUnit; }
    public void setValueUnit(String valueUnit) { this.valueUnit = valueUnit; }
    public String getSeasonalDistribution() { return seasonalDistribution; }
    public void setSeasonalDistribution(String seasonalDistribution) { this.seasonalDistribution = seasonalDistribution; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
