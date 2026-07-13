package com.sqnu.server.system.entity;

import jakarta.persistence.*;

/**
 * 角色菜单关联实体
 * <p>映射 sys_role_menu 表</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "sys_role_menu")
public class SysRoleMenu {

    /** 主键 ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 角色 ID */
    @Column(name = "role_id", nullable = false)
    private Long roleId;

    /** 菜单 ID */
    @Column(name = "menu_id", nullable = false)
    private Long menuId;

    // ==================== Getter/Setter ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Long getMenuId() {
        return menuId;
    }

    public void setMenuId(Long menuId) {
        this.menuId = menuId;
    }
}
