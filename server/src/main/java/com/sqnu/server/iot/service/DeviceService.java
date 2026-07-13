package com.sqnu.server.iot.service;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.iot.entity.TDevice;
import com.sqnu.server.iot.entity.TDeviceAlert;

import java.util.List;

/**
 * 设备管理服务接口
 *
 * @author 商丘市智能农田管理系统
 */
public interface DeviceService {

    PageResult<TDevice> page(Integer page, Integer size, String deviceType, String status, String districtCode);

    TDevice getById(Long id);

    TDevice create(TDevice device);

    TDevice update(Long id, TDevice device);

    void delete(Long id);

    List<TDeviceAlert> getAlerts(Long deviceId);

    List<TDeviceAlert> getUnresolvedAlerts();

    /** 解决告警 */
    TDeviceAlert resolveAlert(Long alertId, Long resolvedBy, String note);

    /** 获取告警详情 */
    TDeviceAlert getAlertById(Long alertId);
}
