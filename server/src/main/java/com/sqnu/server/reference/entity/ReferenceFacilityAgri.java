package com.sqnu.server.reference.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设施农业参考数据实体 — 蔬菜大棚分布
 */
@Entity
@Table(name = "t_reference_facility_agri")
public class ReferenceFacilityAgri {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    /** 所属区县 */
    @Column(name = "district", nullable = false, length = 30)
    private String district;

    /** 乡镇 */
    @Column(name = "town", length = 50)
    private String town;

    /** 大棚数量 */
    @Column(name = "greenhouse_count", length = 20)
    private String greenhouseCount;

    /** 面积（亩） */
    @Column(name = "area_mu", length = 20)
    private String areaMu;

    /** 主要作物 */
    @Column(name = "main_crop", length = 100)
    private String mainCrop;

    /** 年产值 */
    @Column(name = "annual_output_value", length = 50)
    private String annualOutputValue;

    /** 年产量 */
    @Column(name = "annual_output", length = 50)
    private String annualOutput;

    /** 带动就业 */
    @Column(name = "employment", length = 50)
    private String employment;

    /** 特色说明 */
    @Column(name = "features", length = 500)
    private String features;

    /** 中心经度 */
    @Column(name = "lng", precision = 10, scale = 7)
    private BigDecimal lng;

    /** 中心纬度 */
    @Column(name = "lat", precision = 10, scale = 7)
    private BigDecimal lat;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    // ==================== Getter/Setter ====================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getTown() { return town; }
    public void setTown(String town) { this.town = town; }
    public String getGreenhouseCount() { return greenhouseCount; }
    public void setGreenhouseCount(String greenhouseCount) { this.greenhouseCount = greenhouseCount; }
    public String getAreaMu() { return areaMu; }
    public void setAreaMu(String areaMu) { this.areaMu = areaMu; }
    public String getMainCrop() { return mainCrop; }
    public void setMainCrop(String mainCrop) { this.mainCrop = mainCrop; }
    public String getAnnualOutputValue() { return annualOutputValue; }
    public void setAnnualOutputValue(String annualOutputValue) { this.annualOutputValue = annualOutputValue; }
    public String getAnnualOutput() { return annualOutput; }
    public void setAnnualOutput(String annualOutput) { this.annualOutput = annualOutput; }
    public String getEmployment() { return employment; }
    public void setEmployment(String employment) { this.employment = employment; }
    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }
    public BigDecimal getLng() { return lng; }
    public void setLng(BigDecimal lng) { this.lng = lng; }
    public BigDecimal getLat() { return lat; }
    public void setLat(BigDecimal lat) { this.lat = lat; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
