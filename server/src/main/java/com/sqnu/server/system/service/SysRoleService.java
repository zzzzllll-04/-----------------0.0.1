package com.sqnu.server.system.service;

import com.sqnu.server.system.entity.SysRole;
import java.util.List;

/**
 * 角色管理服务接口
 *
 * @author 商丘市智能农田管理系统
 */
public interface SysRoleService {

    List<SysRole> listAll();

    SysRole getById(Long id);

    SysRole create(SysRole role);

    SysRole update(Long id, SysRole role);

    void delete(Long id);
}
