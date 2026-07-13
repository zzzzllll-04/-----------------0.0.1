import request from './request'

/** 设备管理 API */

export function getDeviceList(params) {
  return request.get('/iot/device/list', { params })
}

export function getDeviceById(id) {
  return request.get(`/iot/device/${id}`)
}

export function createDevice(data) {
  return request.post('/iot/device', data)
}

export function updateDevice(id, data) {
  return request.put(`/iot/device/${id}`, data)
}

export function deleteDevice(id) {
  return request.delete(`/iot/device/${id}`)
}

export function getDeviceAlerts(id) {
  return request.get(`/iot/device/${id}/alerts`)
}

export function getUnresolvedAlerts() {
  return request.get('/iot/device/alert/unresolved')
}

export function getAlertDetail(id) {
  return request.get(`/iot/device/alert/${id}`)
}

export function resolveAlert(id, data) {
  return request.put(`/iot/device/alert/${id}/resolve`, data)
}
