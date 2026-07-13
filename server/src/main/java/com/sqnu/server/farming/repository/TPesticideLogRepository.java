package com.sqnu.server.farming.repository;

import com.sqnu.server.farming.entity.TPesticideLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TPesticideLogRepository extends JpaRepository<TPesticideLog, Long> {
    List<TPesticideLog> findByFarmlandIdOrderByApplyDateDesc(Long farmlandId);
}
