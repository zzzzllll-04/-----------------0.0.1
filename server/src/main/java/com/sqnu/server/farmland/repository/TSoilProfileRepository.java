package com.sqnu.server.farmland.repository;

import com.sqnu.server.farmland.entity.TSoilProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 土壤剖面 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface TSoilProfileRepository extends JpaRepository<TSoilProfile, Long> {

    List<TSoilProfile> findByFarmlandIdOrderBySampleYearDesc(Long farmlandId);
}
