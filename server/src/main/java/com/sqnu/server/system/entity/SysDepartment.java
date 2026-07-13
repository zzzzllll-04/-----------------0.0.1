package com.sqnu.server.system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 部门实体
 * <p>映射 sys_department 表</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "sys_department")
public class SysDepartment {

    /** 主键 ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 部门名称 */
    @Column(name = "dept_name", nullable = false, length = 100)
    private String deptName;

    /** 父部门 ID */
    @Column(name = "parent_id")
    private Long parentId = 0L;

    /** 部门编码 */
    @Column(name = "dept_code", length = 32)
    private String deptCode;

    /** 负责人 */
    @Column(name = "leader", length = 50)
    private String leader;

    /** 联系电话 */
    @Column(name = "phone", length = 20)
    private String phone;

    /** 邮箱 */
    @Column(name = "email", length = 100)
    private String email;

    /** 排序号 */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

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

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getDeptCode() {
        return deptCode;
    }

    public void setDeptCode(String deptCode) {
        this.deptCode = deptCode;
    }

    public String getLeader() {
        return leader;
    }

    public void setLeader(String leader) {
        this.leader = leader;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
