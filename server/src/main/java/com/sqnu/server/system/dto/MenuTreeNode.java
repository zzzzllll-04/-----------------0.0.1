package com.sqnu.server.system.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单树节点 VO
 *
 * @author 商丘市智能农田管理系统
 */
public class MenuTreeNode {

    private Long id;
    private String menuName;
    private String menuType;
    private String path;
    private String component;
    private String perms;
    private String icon;
    private Long parentId;
    private Integer sortOrder;
    private List<MenuTreeNode> children;

    public MenuTreeNode() {
        this.children = new ArrayList<>();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMenuName() { return menuName; }
    public void setMenuName(String menuName) { this.menuName = menuName; }
    public String getMenuType() { return menuType; }
    public void setMenuType(String menuType) { this.menuType = menuType; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }
    public String getPerms() { return perms; }
    public void setPerms(String perms) { this.perms = perms; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public List<MenuTreeNode> getChildren() { return children; }
    public void setChildren(List<MenuTreeNode> children) { this.children = children; }
}
