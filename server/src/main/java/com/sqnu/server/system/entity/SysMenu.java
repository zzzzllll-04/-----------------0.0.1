package com.sqnu.server.system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 系统菜单权限实体
 * <p>映射 sys_menu 表，支持目录/菜单/按钮三种类型</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "sys_menu")
public class SysMenu {

    /** 主键 ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 菜单名称 */
    @Column(name = "menu_name", nullable = false, length = 100)
    private String menuName;

    /** 父菜单 ID (0=顶级) */
    @Column(name = "parent_id")
    private Long parentId = 0L;

    /** 菜单类型: DIRECTORY=目录, MENU=菜单, BUTTON=按钮 */
    @Column(name = "menu_type", nullable = false, length = 20)
    private String menuType;

    /** 路由路径 */
    @Column(name = "path", length = 200)
    private String path;

    /** 组件路径 */
    @Column(name = "component", length = 200)
    private String component;

    /** 权限标识 (如 sys:user:list) */
    @Column(name = "perms", length = 200)
    private String perms;

    /** 图标名称 */
    @Column(name = "icon", length = 100)
    private String icon;

    /** 排序号 */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /** 状态: 1=正常, 0=停用 */
    @Column(name = "status")
    private Integer status = 1;

    /** 是否可见: 1=是, 0=否 */
    @Column(name = "visible")
    private Integer visible = 1;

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

    public String getMenuName() {
        return menuName;
    }

    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getMenuType() {
        return menuType;
    }

    public void setMenuType(String menuType) {
        this.menuType = menuType;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getComponent() {
        return component;
    }

    public void setComponent(String component) {
        this.component = component;
    }

    public String getPerms() {
        return perms;
    }

    public void setPerms(String perms) {
        this.perms = perms;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getVisible() {
        return visible;
    }

    public void setVisible(Integer visible) {
        this.visible = visible;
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
