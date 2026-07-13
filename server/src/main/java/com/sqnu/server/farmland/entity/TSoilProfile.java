package com.sqnu.server.farmland.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 土壤剖面实体
 * <p>映射 t_soil_profile 表</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "t_soil_profile")
public class TSoilProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "farmland_id", nullable = false)
    private Long farmlandId;

    @Column(name = "sample_year", nullable = false)
    private Integer sampleYear;

    @Column(name = "ph", precision = 4, scale = 1)
    private BigDecimal ph;

    @Column(name = "organic_matter", precision = 8, scale = 2)
    private BigDecimal organicMatter;

    @Column(name = "total_n", precision = 8, scale = 2)
    private BigDecimal totalN;

    @Column(name = "avail_p", precision = 8, scale = 2)
    private BigDecimal availP;

    @Column(name = "avail_k", precision = 8, scale = 2)
    private BigDecimal availK;

    @Column(name = "soil_texture", length = 50)
    private String soilTexture;

    @Column(name = "sampling_depth", length = 20)
    private String samplingDepth = "0-20cm";

    @Column(name = "create_time")
    private LocalDateTime createTime;

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getFarmlandId() { return farmlandId; }
    public void setFarmlandId(Long farmlandId) { this.farmlandId = farmlandId; }
    public Integer getSampleYear() { return sampleYear; }
    public void setSampleYear(Integer sampleYear) { this.sampleYear = sampleYear; }
    public BigDecimal getPh() { return ph; }
    public void setPh(BigDecimal ph) { this.ph = ph; }
    public BigDecimal getOrganicMatter() { return organicMatter; }
    public void setOrganicMatter(BigDecimal organicMatter) { this.organicMatter = organicMatter; }
    public BigDecimal getTotalN() { return totalN; }
    public void setTotalN(BigDecimal totalN) { this.totalN = totalN; }
    public BigDecimal getAvailP() { return availP; }
    public void setAvailP(BigDecimal availP) { this.availP = availP; }
    public BigDecimal getAvailK() { return availK; }
    public void setAvailK(BigDecimal availK) { this.availK = availK; }
    public String getSoilTexture() { return soilTexture; }
    public void setSoilTexture(String soilTexture) { this.soilTexture = soilTexture; }
    public String getSamplingDepth() { return samplingDepth; }
    public void setSamplingDepth(String samplingDepth) { this.samplingDepth = samplingDepth; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
