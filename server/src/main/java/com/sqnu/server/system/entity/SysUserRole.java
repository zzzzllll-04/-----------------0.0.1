package com.sqnu.server.system.entity;

import jakarta.persistence.*;

/**
 * 用户角色关联实体
 * <p>映射 sys_user_role 表</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "sys_user_role")
public class SysUserRole {

    /** 主键 ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户 ID */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** 角色 ID */
    @Column(name = "role_id", nullable = false)
    private Long roleId;

    /** 关联的角色对象（非数据库字段，用于 join 查询） */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", insertable = false, updatable = false)
    private SysRole role;

    // ==================== Getter/Setter ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public SysRole getRole() {
        return role;
    }

    public void setRole(SysRole role) {
        this.role = role;
    }
}
