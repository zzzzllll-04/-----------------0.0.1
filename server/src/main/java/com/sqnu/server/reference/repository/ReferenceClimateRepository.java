package com.sqnu.server.reference.repository;

import com.sqnu.server.reference.entity.ReferenceClimate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReferenceClimateRepository extends JpaRepository<ReferenceClimate, Long> {
    List<ReferenceClimate> findByCategoryOrderBySortOrderAsc(String category);
}
