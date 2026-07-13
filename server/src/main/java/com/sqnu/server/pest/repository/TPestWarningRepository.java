package com.sqnu.server.pest.repository;

import com.sqnu.server.pest.entity.TPestWarning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TPestWarningRepository extends JpaRepository<TPestWarning, Long>, JpaSpecificationExecutor<TPestWarning> {
    List<TPestWarning> findByStatusOrderByPublishTimeDesc(String status);
}
