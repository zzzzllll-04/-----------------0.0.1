package com.sqnu.server.pest.repository;

import com.sqnu.server.pest.entity.TPestDetect;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TPestDetectRepository extends JpaRepository<TPestDetect, Long>, JpaSpecificationExecutor<TPestDetect> {
    List<TPestDetect> findByFarmlandIdOrderByDetectDateDesc(Long farmlandId);
    List<TPestDetect> findByIsConfirmed(Integer isConfirmed);
    List<TPestDetect> findBySeverityLevel(String severityLevel);
}
