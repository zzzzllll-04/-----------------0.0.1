package com.sqnu.server.system.entity;

import com.sqnu.server.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * 系统用户实体
 * <p>映射 sys_user 表，存储所有角色的用户信息</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Entity
@Table(name = "sys_user")
public class SysUser extends BaseEntity {

    /** 用户名（登录账号） */
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    /** 密码（BCrypt 加密） */
    @Column(name = "password", nullable = false, length = 200)
    private String password;

    /** 真实姓名 */
    @Column(name = "real_name", length = 50)
    private String realName;

    /** 手机号 */
    @Column(name = "phone", length = 20)
    private String phone;

    /** 邮箱 */
    @Column(name = "email", length = 100)
    private String email;

    /** 头像 URL */
    @Column(name = "avatar", length = 500)
    private String avatar;

    /** 所属部门 ID */
    @Column(name = "dept_id")
    private Long deptId;

    /** 所属行政区划编码 */
    @Column(name = "district_code", length = 12)
    private String districtCode;

    /** 状态: 1=正常, 0=停用 */
    @Column(name = "status")
    private Integer status = 1;

    /** 是否超级管理员: 1=是, 0=否 */
    @Column(name = "is_admin")
    private Integer isAdmin = 0;

    /** 最后登录时间 */
    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    // ==================== Getter/Setter ====================

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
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

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public String getDistrictCode() {
        return districtCode;
    }

    public void setDistrictCode(String districtCode) {
        this.districtCode = districtCode;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getIsAdmin() {
        return isAdmin;
    }

    public void setIsAdmin(Integer isAdmin) {
        this.isAdmin = isAdmin;
    }

    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(LocalDateTime lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }
}
