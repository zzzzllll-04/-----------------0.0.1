package com.sqnu.server.reference.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 农产品价格参考数据实体
 */
@Entity
@Table(name = "t_reference_crop_price")
public class ReferenceCropPrice {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    /** 作物类型: WHEAT/CORN/SOYBEAN/PEANUT */
    @Column(name = "crop_type", nullable = false, length = 20)
    private String cropType;

    /** 作物名称 */
    @Column(name = "crop_name", nullable = false, length = 50)
    private String cropName;

    /** 价格类型: MIN_PURCHASE(最低收购价)/MARKET(市场价) */
    @Column(name = "price_type", nullable = false, length = 30)
    private String priceType;

    /** 价格等级（如: 一等/二等/三等） */
    @Column(name = "grade", length = 20)
    private String grade;

    /** 价格（元/斤） */
    @Column(name = "price", nullable = false, precision = 8, scale = 2)
    private BigDecimal price;

    /** 价格年份 */
    @Column(name = "price_year", nullable = false, length = 20)
    private String priceYear;

    /** 价格趋势: UP/STABLE/DOWN */
    @Column(name = "trend", length = 10)
    private String trend;

    /** 备注/政策说明 */
    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    // ==================== Getter/Setter ====================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCropType() { return cropType; }
    public void setCropType(String cropType) { this.cropType = cropType; }
    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }
    public String getPriceType() { return priceType; }
    public void setPriceType(String priceType) { this.priceType = priceType; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getPriceYear() { return priceYear; }
    public void setPriceYear(String priceYear) { this.priceYear = priceYear; }
    public String getTrend() { return trend; }
    public void setTrend(String trend) { this.trend = trend; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
