package com.sqnu.server.system.repository;

import com.sqnu.server.system.entity.SysUserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户角色关联 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface SysUserRoleRepository extends JpaRepository<SysUserRole, Long> {

    /**
     * 根据用户 ID 查询角色关联列表
     *
     * @param userId 用户ID
     * @return 用户角色关联列表
     */
    List<SysUserRole> findByUserId(Long userId);

    /**
     * 删除用户的所有角色关联
     *
     * @param userId 用户ID
     */
    void deleteByUserId(Long userId);
}
