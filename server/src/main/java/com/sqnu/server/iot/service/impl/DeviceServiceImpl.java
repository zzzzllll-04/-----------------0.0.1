package com.sqnu.server.iot.service.impl;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.exception.BusinessException;
import com.sqnu.server.iot.entity.TDevice;
import com.sqnu.server.iot.entity.TDeviceAlert;
import com.sqnu.server.iot.repository.TDeviceAlertRepository;
import com.sqnu.server.iot.repository.TDeviceRepository;
import com.sqnu.server.iot.service.DeviceService;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 设备管理服务实现
 *
 * @author 商丘市智能农田管理系统
 */
@Service
public class DeviceServiceImpl implements DeviceService {

    private static final Logger log = LoggerFactory.getLogger(DeviceServiceImpl.class);

    private final TDeviceRepository deviceRepository;
    private final TDeviceAlertRepository deviceAlertRepository;

    public DeviceServiceImpl(TDeviceRepository deviceRepository,
                             TDeviceAlertRepository deviceAlertRepository) {
        this.deviceRepository = deviceRepository;
        this.deviceAlertRepository = deviceAlertRepository;
    }

    @Override
    public PageResult<TDevice> page(Integer page, Integer size, String deviceType, String status, String districtCode) {
        Specification<TDevice> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(deviceType)) {
                predicates.add(cb.equal(root.get("deviceType"), deviceType));
            }
            if (StringUtils.hasText(status)) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(districtCode)) {
                predicates.add(cb.equal(root.get("districtCode"), districtCode));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by("createTime").descending());
        Page<TDevice> result = deviceRepository.findAll(spec, pageRequest);
        return PageResult.of(result);
    }

    @Override
    public TDevice getById(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("设备不存在"));
    }

    @Override
    @Transactional
    public TDevice create(TDevice device) {
        deviceRepository.save(device);
        log.info("注册设备成功: {} ({})", device.getDeviceName(), device.getDeviceCode());
        return device;
    }

    @Override
    @Transactional
    public TDevice update(Long id, TDevice device) {
        TDevice exist = getById(id);
        exist.setDeviceName(device.getDeviceName());
        exist.setFarmlandId(device.getFarmlandId());
        exist.setDistrictCode(device.getDistrictCode());
        exist.setLng(device.getLng());
        exist.setLat(device.getLat());
        exist.setStatus(device.getStatus());
        exist.setIpAddress(device.getIpAddress());
        exist.setPort(device.getPort());
        exist.setRemark(device.getRemark());
        deviceRepository.save(exist);
        log.info("更新设备成功: {}", exist.getDeviceName());
        return exist;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TDevice exist = getById(id);
        deviceRepository.delete(exist);
        log.info("删除设备成功: {}", exist.getDeviceName());
    }

    @Override
    public List<TDeviceAlert> getAlerts(Long deviceId) {
        return deviceAlertRepository.findByDeviceIdOrderByCreateTimeDesc(deviceId);
    }

    @Override
    public List<TDeviceAlert> getUnresolvedAlerts() {
        return deviceAlertRepository.findByIsResolvedOrderByCreateTimeDesc(0);
    }

    @Override
    @Transactional
    public TDeviceAlert resolveAlert(Long alertId, Long resolvedBy, String note) {
        TDeviceAlert alert = deviceAlertRepository.findById(alertId)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("告警不存在"));
        alert.setIsResolved(1);
        alert.setResolvedBy(resolvedBy);
        alert.setResolvedTime(java.time.LocalDateTime.now());
        alert.setResolutionNote(note);
        deviceAlertRepository.save(alert);
        log.info("告警已解决: id={}", alertId);
        return alert;
    }

    @Override
    public TDeviceAlert getAlertById(Long alertId) {
        return deviceAlertRepository.findById(alertId)
                .orElseThrow(() -> new BusinessException.ResourceNotFoundException("告警不存在"));
    }
}
