package com.sqnu.server.system.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * 更新用户请求
 *
 * @author 商丘市智能农田管理系统
 */
public class UserUpdateRequest {

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    private String phone;
    private String email;
    private String districtCode;
    private Long deptId;
    private Integer status;
    private List<Long> roleIds;

    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDistrictCode() { return districtCode; }
    public void setDistrictCode(String districtCode) { this.districtCode = districtCode; }
    public Long getDeptId() { return deptId; }
    public void setDeptId(Long deptId) { this.deptId = deptId; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public List<Long> getRoleIds() { return roleIds; }
    public void setRoleIds(List<Long> roleIds) { this.roleIds = roleIds; }
}
