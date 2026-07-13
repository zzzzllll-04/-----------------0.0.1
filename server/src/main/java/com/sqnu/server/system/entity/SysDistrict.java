package com.sqnu.server.system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 行政区划实体
 * <p>映射 sys_district 表，商丘市->区县->乡镇三级行政结构</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "sys_district")
public class SysDistrict {

    /** 主键 ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 行政区划编码 (如 411400=商丘市, 411402=梁园区) */
    @Column(name = "code", nullable = false, unique = true, length = 12)
    private String code;

    /** 行政区划名称 */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /** 父级编码 */
    @Column(name = "parent_code", length = 12)
    private String parentCode = "0";

    /** 层级: 1=市级, 2=区县级, 3=乡镇级 */
    @Column(name = "level")
    private Integer level = 1;

    /** 排序号 */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /** 创建时间 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // ==================== Getter/Setter ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParentCode() {
        return parentCode;
    }

    public void setParentCode(String parentCode) {
        this.parentCode = parentCode;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
