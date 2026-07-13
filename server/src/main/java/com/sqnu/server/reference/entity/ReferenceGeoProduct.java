package com.sqnu.server.reference.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 地理标志农产品实体
 * <p>映射 t_reference_geo_product 表，存储商丘市地理标志及特色农产品信息</p>
 */
@Entity
@Table(name = "t_reference_geo_product")
public class ReferenceGeoProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 产品名称 */
    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    /** 所属区县 */
    @Column(name = "county", length = 30)
    private String county;

    /** 产品类别: 粮食/蔬菜/水果/畜牧/中药材/调味品 */
    @Column(name = "category", length = 30)
    private String category;

    /** 认证级别: NATIONAL_BRAND/GEOGRAPHICAL_INDICATION/WELL_KNOWN */
    @Column(name = "certification_level", length = 30)
    private String certificationLevel;

    /** 品牌级别描述 */
    @Column(name = "brand_level_desc", length = 200)
    private String brandLevelDesc;

    /** 产品特色描述 */
    @Lob
    @Column(name = "features")
    private String features;

    /** 是否入选中国特色农产品优势区 */
    @Column(name = "is_natl_advantage_zone")
    private Integer isNatlAdvantageZone = 0;

    /** 年产值（亿元） */
    @Column(name = "annual_output_value", length = 50)
    private String annualOutputValue;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getCounty() { return county; }
    public void setCounty(String county) { this.county = county; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getCertificationLevel() { return certificationLevel; }
    public void setCertificationLevel(String certificationLevel) { this.certificationLevel = certificationLevel; }
    public String getBrandLevelDesc() { return brandLevelDesc; }
    public void setBrandLevelDesc(String brandLevelDesc) { this.brandLevelDesc = brandLevelDesc; }
    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }
    public Integer getIsNatlAdvantageZone() { return isNatlAdvantageZone; }
    public void setIsNatlAdvantageZone(Integer isNatlAdvantageZone) { this.isNatlAdvantageZone = isNatlAdvantageZone; }
    public String getAnnualOutputValue() { return annualOutputValue; }
    public void setAnnualOutputValue(String annualOutputValue) { this.annualOutputValue = annualOutputValue; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
