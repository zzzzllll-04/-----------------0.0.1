package com.sqnu.server.system.repository;

import com.sqnu.server.system.entity.SysMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 系统菜单 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface SysMenuRepository extends JpaRepository<SysMenu, Long> {

    /**
     * 查询所有启用的菜单，按排序号升序
     */
    List<SysMenu> findByStatusOrderBySortOrderAsc(Integer status);

    /**
     * 根据菜单类型查询
     */
    List<SysMenu> findByMenuTypeAndStatusOrderBySortOrderAsc(String menuType, Integer status);
}
