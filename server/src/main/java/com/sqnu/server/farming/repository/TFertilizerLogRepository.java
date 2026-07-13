package com.sqnu.server.farming.repository;

import com.sqnu.server.farming.entity.TFertilizerLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TFertilizerLogRepository extends JpaRepository<TFertilizerLog, Long> {
    List<TFertilizerLog> findByFarmlandIdOrderByApplyDateDesc(Long farmlandId);
}
