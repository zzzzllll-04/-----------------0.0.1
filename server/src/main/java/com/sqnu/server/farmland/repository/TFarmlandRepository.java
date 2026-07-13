package com.sqnu.server.farmland.repository;

import com.sqnu.server.farmland.entity.TFarmland;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 农田地块 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface TFarmlandRepository extends JpaRepository<TFarmland, Long>, JpaSpecificationExecutor<TFarmland> {

    Optional<TFarmland> findByFarmlandCode(String farmlandCode);

    List<TFarmland> findByDistrictCode(String districtCode);

    List<TFarmland> findByTownId(Long townId);

    List<TFarmland> findByDistrictCodeAndStatus(String districtCode, String status);

    List<TFarmland> findByStatus(String status);
}
