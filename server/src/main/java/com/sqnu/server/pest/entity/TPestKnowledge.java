package com.sqnu.server.pest.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_pest_knowledge")
public class TPestKnowledge {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "pest_name", nullable = false, length = 100) private String pestName;
    @Column(name = "pest_type", length = 30) private String pestType;
    @Column(name = "scientific_name", length = 200) private String scientificName;
    @Column(name = "affected_crops", length = 500) private String affectedCrops;
    @Lob @Column(name = "symptom") private String symptom;
    @Lob @Column(name = "occurrence_rule") private String occurrenceRule;
    @Lob @Column(name = "control_method") private String controlMethod;
    @Lob @Column(name = "recommended_pesticide") private String recommendedPesticide;
    @Column(name = "safety_interval") private Integer safetyInterval;
    @Column(name = "image_url", length = 500) private String imageUrl;
    @Column(name = "severity_index") private Integer severityIndex = 1;
    @Column(name = "create_time") private LocalDateTime createTime;
    @Column(name = "update_time") private LocalDateTime updateTime;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getPestName() { return pestName; } public void setPestName(String pestName) { this.pestName = pestName; }
    public String getPestType() { return pestType; } public void setPestType(String pestType) { this.pestType = pestType; }
    public String getScientificName() { return scientificName; } public void setScientificName(String scientificName) { this.scientificName = scientificName; }
    public String getAffectedCrops() { return affectedCrops; } public void setAffectedCrops(String affectedCrops) { this.affectedCrops = affectedCrops; }
    public String getSymptom() { return symptom; } public void setSymptom(String symptom) { this.symptom = symptom; }
    public String getOccurrenceRule() { return occurrenceRule; } public void setOccurrenceRule(String occurrenceRule) { this.occurrenceRule = occurrenceRule; }
    public String getControlMethod() { return controlMethod; } public void setControlMethod(String controlMethod) { this.controlMethod = controlMethod; }
    public String getRecommendedPesticide() { return recommendedPesticide; } public void setRecommendedPesticide(String recommendedPesticide) { this.recommendedPesticide = recommendedPesticide; }
    public Integer getSafetyInterval() { return safetyInterval; } public void setSafetyInterval(Integer safetyInterval) { this.safetyInterval = safetyInterval; }
    public String getImageUrl() { return imageUrl; } public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Integer getSeverityIndex() { return severityIndex; } public void setSeverityIndex(Integer severityIndex) { this.severityIndex = severityIndex; }
    public LocalDateTime getCreateTime() { return createTime; } public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; } public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
