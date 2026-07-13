package com.sqnu.server.system.repository;

import com.sqnu.server.system.entity.SysDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 部门 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface SysDepartmentRepository extends JpaRepository<SysDepartment, Long> {

    /**
     * 查询所有正常状态部门
     */
    List<SysDepartment> findByStatusOrderBySortOrderAsc(Integer status);
}
