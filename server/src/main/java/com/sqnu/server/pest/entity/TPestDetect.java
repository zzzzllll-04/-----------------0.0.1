package com.sqnu.server.pest.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_pest_detect")
public class TPestDetect {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "farmland_id", nullable = false) private Long farmlandId;
    @Column(name = "pest_name", nullable = false, length = 100) private String pestName;
    @Column(name = "pest_type", length = 30) private String pestType;
    @Column(name = "crop_type", length = 50) private String cropType;
    @Column(name = "detect_method", length = 50) private String detectMethod;
    @Column(name = "severity_level", length = 20) private String severityLevel = "LOW";
    @Column(name = "affected_area_mu", precision = 8, scale = 2) private BigDecimal affectedAreaMu;
    @Column(name = "detect_date") private LocalDate detectDate;
    @Column(name = "location_desc", length = 200) private String locationDesc;
    @Lob @Column(name = "symptom") private String symptom;
    @Column(name = "image_url", length = 500) private String imageUrl;
    @Column(name = "is_confirmed") private Integer isConfirmed = 0;
    @Column(name = "confirmed_by") private Long confirmedBy;
    @Column(name = "confirmed_time") private LocalDateTime confirmedTime;
    @Column(name = "lng", precision = 10, scale = 7) private BigDecimal lng;
    @Column(name = "lat", precision = 10, scale = 7) private BigDecimal lat;
    @Column(name = "create_by") private Long createBy;
    @Column(name = "create_time") private LocalDateTime createTime;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getFarmlandId() { return farmlandId; } public void setFarmlandId(Long farmlandId) { this.farmlandId = farmlandId; }
    public String getPestName() { return pestName; } public void setPestName(String pestName) { this.pestName = pestName; }
    public String getPestType() { return pestType; } public void setPestType(String pestType) { this.pestType = pestType; }
    public String getCropType() { return cropType; } public void setCropType(String cropType) { this.cropType = cropType; }
    public String getDetectMethod() { return detectMethod; } public void setDetectMethod(String detectMethod) { this.detectMethod = detectMethod; }
    public String getSeverityLevel() { return severityLevel; } public void setSeverityLevel(String severityLevel) { this.severityLevel = severityLevel; }
    public BigDecimal getAffectedAreaMu() { return affectedAreaMu; } public void setAffectedAreaMu(BigDecimal affectedAreaMu) { this.affectedAreaMu = affectedAreaMu; }
    public LocalDate getDetectDate() { return detectDate; } public void setDetectDate(LocalDate detectDate) { this.detectDate = detectDate; }
    public String getLocationDesc() { return locationDesc; } public void setLocationDesc(String locationDesc) { this.locationDesc = locationDesc; }
    public String getSymptom() { return symptom; } public void setSymptom(String symptom) { this.symptom = symptom; }
    public String getImageUrl() { return imageUrl; } public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Integer getIsConfirmed() { return isConfirmed; } public void setIsConfirmed(Integer isConfirmed) { this.isConfirmed = isConfirmed; }
    public Long getConfirmedBy() { return confirmedBy; } public void setConfirmedBy(Long confirmedBy) { this.confirmedBy = confirmedBy; }
    public LocalDateTime getConfirmedTime() { return confirmedTime; } public void setConfirmedTime(LocalDateTime confirmedTime) { this.confirmedTime = confirmedTime; }
    public BigDecimal getLng() { return lng; } public void setLng(BigDecimal lng) { this.lng = lng; }
    public BigDecimal getLat() { return lat; } public void setLat(BigDecimal lat) { this.lat = lat; }
    public Long getCreateBy() { return createBy; } public void setCreateBy(Long createBy) { this.createBy = createBy; }
    public LocalDateTime getCreateTime() { return createTime; } public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
