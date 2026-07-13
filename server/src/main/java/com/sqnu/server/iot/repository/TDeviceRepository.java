package com.sqnu.server.iot.repository;

import com.sqnu.server.iot.entity.TDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * IoT 设备 Repository
 *
 * @author 商丘市智能农田管理系统
 */
@Repository
public interface TDeviceRepository extends JpaRepository<TDevice, Long>, JpaSpecificationExecutor<TDevice> {

    Optional<TDevice> findByDeviceCode(String deviceCode);

    List<TDevice> findByFarmlandId(Long farmlandId);

    List<TDevice> findByDistrictCode(String districtCode);

    List<TDevice> findByStatus(String status);

    List<TDevice> findByDeviceType(String deviceType);
}
