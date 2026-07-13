package com.sqnu.server.farming.repository;

import com.sqnu.server.farming.entity.TIrrigationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TIrrigationLogRepository extends JpaRepository<TIrrigationLog, Long> {
    List<TIrrigationLog> findByFarmlandIdOrderByStartTimeDesc(Long farmlandId);
}
