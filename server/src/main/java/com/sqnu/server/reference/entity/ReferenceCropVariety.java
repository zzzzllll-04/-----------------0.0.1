package com.sqnu.server.reference.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 作物品种推荐实体
 * <p>映射 t_reference_crop_variety 表，存储小麦/玉米主导品种及搭配品种信息</p>
 */
@Entity
@Table(name = "t_reference_crop_variety")
public class ReferenceCropVariety {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 作物类型: WHEAT/CORN */
    @Column(name = "crop_type", nullable = false, length = 20)
    private String cropType;

    /** 品种名称 */
    @Column(name = "variety_name", nullable = false, length = 100)
    private String varietyName;

    /** 品种类型: 半冬性中筋/半冬性强筋/紧凑型等 */
    @Column(name = "variety_type", length = 50)
    private String varietyType;

    /** 推荐级别: LEADING(主导)/SUPPORTING(搭配)/DEMO(示范)/LATE(晚茬) */
    @Column(name = "recommend_level", length = 20)
    private String recommendLevel;

    /** 适用区域 */
    @Column(name = "applicable_region", length = 200)
    private String applicableRegion;

    /** 推荐区县（逗号分隔） */
    @Column(name = "recommended_districts", length = 500)
    private String recommendedDistricts;

    /** 全省推广面积级别 */
    @Column(name = "province_area_level", length = 50)
    private String provinceAreaLevel;

    /** 品种特性描述 */
    @Lob
    @Column(name = "features")
    private String features;

    /** 数据年份 */
    @Column(name = "data_year", length = 20)
    private String dataYear;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCropType() { return cropType; }
    public void setCropType(String cropType) { this.cropType = cropType; }
    public String getVarietyName() { return varietyName; }
    public void setVarietyName(String varietyName) { this.varietyName = varietyName; }
    public String getVarietyType() { return varietyType; }
    public void setVarietyType(String varietyType) { this.varietyType = varietyType; }
    public String getRecommendLevel() { return recommendLevel; }
    public void setRecommendLevel(String recommendLevel) { this.recommendLevel = recommendLevel; }
    public String getApplicableRegion() { return applicableRegion; }
    public void setApplicableRegion(String applicableRegion) { this.applicableRegion = applicableRegion; }
    public String getRecommendedDistricts() { return recommendedDistricts; }
    public void setRecommendedDistricts(String recommendedDistricts) { this.recommendedDistricts = recommendedDistricts; }
    public String getProvinceAreaLevel() { return provinceAreaLevel; }
    public void setProvinceAreaLevel(String provinceAreaLevel) { this.provinceAreaLevel = provinceAreaLevel; }
    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }
    public String getDataYear() { return dataYear; }
    public void setDataYear(String dataYear) { this.dataYear = dataYear; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
