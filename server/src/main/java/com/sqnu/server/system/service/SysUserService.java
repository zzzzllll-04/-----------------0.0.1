package com.sqnu.server.system.service;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.system.dto.*;
import com.sqnu.server.system.entity.SysUser;

/**
 * 用户管理服务接口
 *
 * @author 商丘市智能农田管理系统
 */
public interface SysUserService {

    PageResult<UserDetailVO> page(UserPageRequest request);

    UserDetailVO getById(Long id);

    SysUser create(UserCreateRequest request);

    SysUser update(Long id, UserUpdateRequest request);

    void delete(Long id);

    void resetPassword(Long id, String newPassword);
}
