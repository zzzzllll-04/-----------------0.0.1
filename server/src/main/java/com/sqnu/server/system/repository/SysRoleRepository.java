package com.sqnu.server.system.repository;

import com.sqnu.server.system.entity.SysRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 系统角色 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface SysRoleRepository extends JpaRepository<SysRole, Long> {

    /**
     * 根据角色编码查找
     */
    Optional<SysRole> findByRoleCode(String roleCode);
}
