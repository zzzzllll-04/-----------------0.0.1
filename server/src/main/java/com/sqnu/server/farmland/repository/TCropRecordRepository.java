package com.sqnu.server.farmland.repository;

import com.sqnu.server.farmland.entity.TCropRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 作物记录 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface TCropRecordRepository extends JpaRepository<TCropRecord, Long> {

    List<TCropRecord> findByFarmlandIdOrderBySowDateDesc(Long farmlandId);

    List<TCropRecord> findByFarmlandIdAndCropType(Long farmlandId, String cropType);
}
