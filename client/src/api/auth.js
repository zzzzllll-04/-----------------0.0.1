import request from './request'

/**
 * 认证相关 API
 */

/** 登录 */
export function loginApi(data) {
  return request.post('/auth/login', data)
}

/** 注册 */
export function registerApi(data) {
  return request.post('/auth/register', data)
}

/** 获取当前用户信息 */
export function getCurrentUserApi() {
  return request.get('/auth/current')
}
