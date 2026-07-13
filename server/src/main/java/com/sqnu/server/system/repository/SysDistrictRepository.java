package com.sqnu.server.system.repository;

import com.sqnu.server.system.entity.SysDistrict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 行政区划 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface SysDistrictRepository extends JpaRepository<SysDistrict, Long> {

    /**
     * 根据编码查找
     */
    Optional<SysDistrict> findByCode(String code);

    /**
     * 根据父级编码查询子级区划，排序号升序
     */
    List<SysDistrict> findByParentCodeOrderBySortOrderAsc(String parentCode);

    /**
     * 根据层级查询
     */
    List<SysDistrict> findByLevelOrderBySortOrderAsc(Integer level);
}
