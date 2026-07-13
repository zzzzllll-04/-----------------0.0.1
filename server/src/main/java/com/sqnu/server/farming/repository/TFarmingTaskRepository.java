package com.sqnu.server.farming.repository;

import com.sqnu.server.farming.entity.TFarmingTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TFarmingTaskRepository extends JpaRepository<TFarmingTask, Long>, JpaSpecificationExecutor<TFarmingTask> {
    List<TFarmingTask> findByFarmlandIdOrderByPlannedDateDesc(Long farmlandId);
    List<TFarmingTask> findByStatusOrderByPlannedDateAsc(String status);
    List<TFarmingTask> findByTaskType(String taskType);
}
