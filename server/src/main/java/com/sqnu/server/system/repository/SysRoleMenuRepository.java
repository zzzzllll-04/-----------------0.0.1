package com.sqnu.server.system.repository;

import com.sqnu.server.system.entity.SysRoleMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色菜单关联 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface SysRoleMenuRepository extends JpaRepository<SysRoleMenu, Long> {

    /**
     * 根据角色 ID 查询菜单关联
     */
    List<SysRoleMenu> findByRoleId(Long roleId);

    /**
     * 删除角色的所有菜单关联
     */
    void deleteByRoleId(Long roleId);
}
