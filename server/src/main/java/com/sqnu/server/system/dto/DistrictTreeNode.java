package com.sqnu.server.system.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 行政区划树节点
 *
 * @author 商丘市智能农田管理系统
 */
public class DistrictTreeNode {

    private Long id;
    private String code;
    private String name;
    private String parentCode;
    private Integer level;
    private Integer sortOrder;
    private List<DistrictTreeNode> children;

    public DistrictTreeNode() {
        this.children = new ArrayList<>();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getParentCode() { return parentCode; }
    public void setParentCode(String parentCode) { this.parentCode = parentCode; }
    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public List<DistrictTreeNode> getChildren() { return children; }
    public void setChildren(List<DistrictTreeNode> children) { this.children = children; }
}
