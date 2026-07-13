package com.sqnu.server.reference.repository;

import com.sqnu.server.reference.entity.ReferenceAgriStat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReferenceAgriStatRepository extends JpaRepository<ReferenceAgriStat, Long> {
    List<ReferenceAgriStat> findByCategoryOrderByStatYearDesc(String category);
    List<ReferenceAgriStat> findByStatYearOrderByCategoryAsc(Integer statYear);
}
