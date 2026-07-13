package com.sqnu.server.iot.repository;

import com.sqnu.server.iot.entity.TDeviceAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 设备告警 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface TDeviceAlertRepository extends JpaRepository<TDeviceAlert, Long> {

    List<TDeviceAlert> findByDeviceIdOrderByCreateTimeDesc(Long deviceId);

    List<TDeviceAlert> findByIsResolvedOrderByCreateTimeDesc(Integer isResolved);

    List<TDeviceAlert> findByAlertLevelAndIsResolved(String alertLevel, Integer isResolved);
}
