import request from './request'

/** 用户管理 API */

export function getUserList(params) {
  return request.get('/system/user/list', { params })
}

export function getUserById(id) {
  return request.get(`/system/user/${id}`)
}

export function createUser(data) {
  return request.post('/system/user', data)
}

export function updateUser(id, data) {
  return request.put(`/system/user/${id}`, data)
}

export function deleteUser(id) {
  return request.delete(`/system/user/${id}`)
}

export function resetPassword(id, password) {
  return request.put(`/system/user/${id}/reset-password`, password)
}

/** 角色管理 API */

export function getRoleList() {
  return request.get('/system/role/list')
}

export function getRoleById(id) {
  return request.get(`/system/role/${id}`)
}

export function createRole(data) {
  return request.post('/system/role', data)
}

export function updateRole(id, data) {
  return request.put(`/system/role/${id}`, data)
}

export function deleteRole(id) {
  return request.delete(`/system/role/${id}`)
}

/** 菜单管理 API */

export function getUserMenuTree() {
  return request.get('/system/menu/user-tree')
}

export function getMenuTree() {
  return request.get('/system/menu/tree')
}

export function getMenuList() {
  return request.get('/system/menu/list')
}

export function createMenu(data) {
  return request.post('/system/menu', data)
}

export function updateMenu(id, data) {
  return request.put(`/system/menu/${id}`, data)
}

export function deleteMenu(id) {
  return request.delete(`/system/menu/${id}`)
}
