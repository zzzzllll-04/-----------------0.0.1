package com.sqnu.server.farmland.entity;

import com.sqnu.server.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * 农田地块实体
 * <p>映射 t_farmland 表</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "t_farmland")
public class TFarmland extends BaseEntity {

    /** 地块统一编码 */
    @Column(name = "farmland_code", nullable = false, unique = true, length = 32)
    private String farmlandCode;

    /** 地块名称 */
    @Column(name = "farmland_name", nullable = false, length = 100)
    private String farmlandName;

    /** 所属行政区划编码 */
    @Column(name = "district_code", nullable = false, length = 12)
    private String districtCode;

    /** 所属乡镇 ID */
    @Column(name = "town_id")
    private Long townId;

    /** 行政村名称 */
    @Column(name = "village_name", length = 100)
    private String villageName;

    /** 面积(亩) */
    @Column(name = "area_mu", nullable = false, precision = 10, scale = 2)
    private BigDecimal areaMu;

    /** 土地类型 */
    @Column(name = "land_type", length = 20)
    private String landType = "CULTIVATED";

    /** 土壤类型 */
    @Column(name = "soil_type", length = 50)
    private String soilType;

    /** 权属类型 */
    @Column(name = "owner_type", length = 20)
    private String ownerType;

    /** 经营主体名称 */
    @Column(name = "owner_name", length = 100)
    private String ownerName;

    /** 灌溉方式 */
    @Column(name = "irrigation_type", length = 50)
    private String irrigationType;

    /** 是否高标准农田 */
    @Column(name = "is_high_std")
    private Integer isHighStd = 0;

    /** 中心经度 */
    @Column(name = "lng", precision = 10, scale = 7)
    private BigDecimal lng;

    /** 中心纬度 */
    @Column(name = "lat", precision = 10, scale = 7)
    private BigDecimal lat;

    /** 详细地址 */
    @Column(name = "address", length = 200)
    private String address;

    /** 备注 */
    @Lob
    @Column(name = "remark")
    private String remark;

    /** 状态 */
    @Column(name = "status", length = 20)
    private String status = "ACTIVE";

    // ==================== Getter/Setter ====================

    public String getFarmlandCode() { return farmlandCode; }
    public void setFarmlandCode(String farmlandCode) { this.farmlandCode = farmlandCode; }

    public String getFarmlandName() { return farmlandName; }
    public void setFarmlandName(String farmlandName) { this.farmlandName = farmlandName; }

    public String getDistrictCode() { return districtCode; }
    public void setDistrictCode(String districtCode) { this.districtCode = districtCode; }

    public Long getTownId() { return townId; }
    public void setTownId(Long townId) { this.townId = townId; }

    public String getVillageName() { return villageName; }
    public void setVillageName(String villageName) { this.villageName = villageName; }

    public BigDecimal getAreaMu() { return areaMu; }
    public void setAreaMu(BigDecimal areaMu) { this.areaMu = areaMu; }

    public String getLandType() { return landType; }
    public void setLandType(String landType) { this.landType = landType; }

    public String getSoilType() { return soilType; }
    public void setSoilType(String soilType) { this.soilType = soilType; }

    public String getOwnerType() { return ownerType; }
    public void setOwnerType(String ownerType) { this.ownerType = ownerType; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getIrrigationType() { return irrigationType; }
    public void setIrrigationType(String irrigationType) { this.irrigationType = irrigationType; }

    public Integer getIsHighStd() { return isHighStd; }
    public void setIsHighStd(Integer isHighStd) { this.isHighStd = isHighStd; }

    public BigDecimal getLng() { return lng; }
    public void setLng(BigDecimal lng) { this.lng = lng; }

    public BigDecimal getLat() { return lat; }
    public void setLat(BigDecimal lat) { this.lat = lat; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
