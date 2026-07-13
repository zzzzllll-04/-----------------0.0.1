package com.sqnu.server.farmland.repository;

import com.sqnu.server.farmland.entity.TGreenhouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 设施大棚 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface TGreenhouseRepository extends JpaRepository<TGreenhouse, Long> {

    Optional<TGreenhouse> findByGreenhouseCode(String greenhouseCode);

    List<TGreenhouse> findByFarmlandId(Long farmlandId);

    List<TGreenhouse> findByStatus(String status);
}
