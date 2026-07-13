package com.sqnu.server.iot.controller;

import com.sqnu.server.common.PageResult;
import com.sqnu.server.common.R;
import com.sqnu.server.iot.entity.TDevice;
import com.sqnu.server.iot.entity.TDeviceAlert;
import com.sqnu.server.iot.service.DeviceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 设备管理控制器
 *
 * @author 商丘市智能农田管理系统
 */
@RestController
@RequestMapping("/api/v1/iot/device")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    /** 分页查询设备列表 */
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN', 'TECHNICIAN')")
    public R<PageResult<TDevice>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String deviceType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String districtCode) {
        return R.ok(deviceService.page(page, size, deviceType, status, districtCode));
    }

    /** 获取设备详情 */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN', 'TECHNICIAN')")
    public R<TDevice> getById(@PathVariable Long id) {
        return R.ok(deviceService.getById(id));
    }

    /** 注册设备 */
    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN')")
    public R<Void> create(@RequestBody TDevice device) {
        deviceService.create(device);
        return R.ok();
    }

    /** 更新设备 */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN')")
    public R<Void> update(@PathVariable Long id, @RequestBody TDevice device) {
        deviceService.update(id, device);
        return R.ok();
    }

    /** 删除设备 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        deviceService.delete(id);
        return R.ok();
    }

    /** 获取设备告警列表 */
    @GetMapping("/{id}/alerts")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN', 'TECHNICIAN')")
    public R<List<TDeviceAlert>> alerts(@PathVariable Long id) {
        return R.ok(deviceService.getAlerts(id));
    }

    /** 获取所有未解决告警 */
    @GetMapping("/alert/unresolved")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN')")
    public R<List<TDeviceAlert>> unresolvedAlerts() {
        return R.ok(deviceService.getUnresolvedAlerts());
    }

    /** 获取单个告警详情 */
    @GetMapping("/alert/{id}")
    public R<TDeviceAlert> getAlert(@PathVariable Long id) {
        return R.ok(deviceService.getAlertById(id));
    }

    /** 解决告警 */
    @PutMapping("/alert/{id}/resolve")
    @PreAuthorize("hasAnyRole('SYS_ADMIN', 'CITY_ADMIN', 'TOWN_ADMIN')")
    public R<Void> resolveAlert(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Long resolvedBy = body.containsKey("resolvedBy") ? Long.parseLong(body.get("resolvedBy")) : 1L;
        String note = body.getOrDefault("note", "");
        deviceService.resolveAlert(id, resolvedBy, note);
        return R.ok();
    }
}
