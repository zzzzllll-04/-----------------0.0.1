import request from './request'

/** 农田管理 API */

export function getFarmlandList(params) {
  return request.get('/farmland/list', { params })
}

export function getFarmlandById(id) {
  return request.get(`/farmland/${id}`)
}

export function createFarmland(data) {
  return request.post('/farmland', data)
}

export function updateFarmland(id, data) {
  return request.put(`/farmland/${id}`, data)
}

export function deleteFarmland(id) {
  return request.delete(`/farmland/${id}`)
}

export function getFarmlandByDistrict(districtCode) {
  return request.get('/farmland/by-district', { params: { districtCode } })
}
