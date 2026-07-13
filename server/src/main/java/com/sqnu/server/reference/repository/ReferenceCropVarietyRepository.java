package com.sqnu.server.reference.repository;

import com.sqnu.server.reference.entity.ReferenceCropVariety;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReferenceCropVarietyRepository extends JpaRepository<ReferenceCropVariety, Long> {
    List<ReferenceCropVariety> findByCropType(String cropType);
    List<ReferenceCropVariety> findByCropTypeAndRecommendLevel(String cropType, String recommendLevel);
    List<ReferenceCropVariety> findByRecommendedDistrictsContaining(String districtName);
}
