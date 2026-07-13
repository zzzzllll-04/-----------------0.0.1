package com.sqnu.server.farmland.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设施大棚实体
 * <p>映射 t_greenhouse 表</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "t_greenhouse")
public class TGreenhouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "farmland_id")
    private Long farmlandId;

    @Column(name = "greenhouse_code", nullable = false, unique = true, length = 32)
    private String greenhouseCode;

    @Column(name = "greenhouse_type", length = 50)
    private String greenhouseType;

    @Column(name = "structure", length = 100)
    private String structure;

    @Column(name = "area_mu", precision = 10, scale = 2)
    private BigDecimal areaMu;

    @Column(name = "length_m", precision = 10, scale = 2)
    private BigDecimal lengthM;

    @Column(name = "width_m", precision = 10, scale = 2)
    private BigDecimal widthM;

    @Column(name = "height_m", precision = 10, scale = 2)
    private BigDecimal heightM;

    @Column(name = "cover_material", length = 50)
    private String coverMaterial;

    @Column(name = "is_heated")
    private Integer isHeated = 0;

    @Column(name = "current_crop", length = 100)
    private String currentCrop;

    @Column(name = "status", length = 20)
    private String status = "ACTIVE";

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getFarmlandId() { return farmlandId; }
    public void setFarmlandId(Long farmlandId) { this.farmlandId = farmlandId; }
    public String getGreenhouseCode() { return greenhouseCode; }
    public void setGreenhouseCode(String greenhouseCode) { this.greenhouseCode = greenhouseCode; }
    public String getGreenhouseType() { return greenhouseType; }
    public void setGreenhouseType(String greenhouseType) { this.greenhouseType = greenhouseType; }
    public String getStructure() { return structure; }
    public void setStructure(String structure) { this.structure = structure; }
    public BigDecimal getAreaMu() { return areaMu; }
    public void setAreaMu(BigDecimal areaMu) { this.areaMu = areaMu; }
    public BigDecimal getLengthM() { return lengthM; }
    public void setLengthM(BigDecimal lengthM) { this.lengthM = lengthM; }
    public BigDecimal getWidthM() { return widthM; }
    public void setWidthM(BigDecimal widthM) { this.widthM = widthM; }
    public BigDecimal getHeightM() { return heightM; }
    public void setHeightM(BigDecimal heightM) { this.heightM = heightM; }
    public String getCoverMaterial() { return coverMaterial; }
    public void setCoverMaterial(String coverMaterial) { this.coverMaterial = coverMaterial; }
    public Integer getIsHeated() { return isHeated; }
    public void setIsHeated(Integer isHeated) { this.isHeated = isHeated; }
    public String getCurrentCrop() { return currentCrop; }
    public void setCurrentCrop(String currentCrop) { this.currentCrop = currentCrop; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
