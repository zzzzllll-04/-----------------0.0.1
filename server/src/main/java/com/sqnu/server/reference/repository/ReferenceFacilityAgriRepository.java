package com.sqnu.server.reference.repository;

import com.sqnu.server.reference.entity.ReferenceFacilityAgri;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReferenceFacilityAgriRepository extends JpaRepository<ReferenceFacilityAgri, Long> {
    List<ReferenceFacilityAgri> findByDistrict(String district);
}
