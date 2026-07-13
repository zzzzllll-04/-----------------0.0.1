package com.sqnu.server.pest.repository;

import com.sqnu.server.pest.entity.TPestKnowledge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TPestKnowledgeRepository extends JpaRepository<TPestKnowledge, Long> {
    List<TPestKnowledge> findByPestNameContaining(String pestName);
    List<TPestKnowledge> findByPestType(String pestType);
}
