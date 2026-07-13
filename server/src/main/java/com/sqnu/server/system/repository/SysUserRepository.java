package com.sqnu.server.system.repository;

import com.sqnu.server.system.entity.SysUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 系统用户 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface SysUserRepository extends JpaRepository<SysUser, Long>, JpaSpecificationExecutor<SysUser> {

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 用户对象（Optional）
     */
    Optional<SysUser> findByUsername(String username);

    /**
     * 根据手机号查找用户
     *
     * @param phone 手机号
     * @return 用户对象（Optional）
     */
    Optional<SysUser> findByPhone(String phone);

    /**
     * 判断用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 判断手机号是否存在
     */
    boolean existsByPhone(String phone);
}
