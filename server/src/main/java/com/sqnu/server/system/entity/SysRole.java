package com.sqnu.server.system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 系统角色实体
 * <p>映射 sys_role 表，定义五种角色类型</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "sys_role")
public class SysRole {

    /** 主键 ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 角色名称 */
    @Column(name = "role_name", nullable = false, length = 50)
    private String roleName;

    /** 角色编码 (FARMER/AGRO_TECH/TOWN_ADMIN/CITY_ADMIN/SYS_ADMIN) */
    @Column(name = "role_code", nullable = false, unique = true, length = 50)
    private String roleCode;

    /** 角色描述 */
    @Column(name = "description", length = 200)
    private String description;

    /** 状态: 1=正常, 0=停用 */
    @Column(name = "status")
    private Integer status = 1;

    /** 创建时间 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // ==================== Getter/Setter ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
