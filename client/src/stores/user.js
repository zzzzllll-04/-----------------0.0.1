import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { loginApi, getCurrentUserApi } from '@/api/auth'
import { ElMessage } from 'element-plus'

/**
 * 用户认证状态管理
 */
export const useUserStore = defineStore('user', () => {
  // ========== State ==========
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  // ========== Getters ==========
  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => userInfo.value?.username || '')
  const realName = computed(() => userInfo.value?.realName || '未登录')
  const roles = computed(() => userInfo.value?.roles || [])
  const isAdmin = computed(() => userInfo.value?.admin || false)

  // ========== Actions ==========

  /**
   * 登录
   */
  async function login(username, password) {
    try {
      const res = await loginApi({ username, password })
      const { token: newToken, userInfo: info } = res.data
      token.value = newToken
      localStorage.setItem('token', newToken)
      userInfo.value = info
      ElMessage.success('登录成功')
      return true
    } catch (error) {
      const msg = error.response?.data?.message || '登录失败'
      ElMessage.error(msg)
      return false
    }
  }

  /**
   * 获取当前用户信息
   */
  async function fetchCurrentUser() {
    try {
      const res = await getCurrentUserApi()
      userInfo.value = res.data
      return userInfo.value
    } catch (error) {
      // Token 失效，清除状态
      logout(false)
      return null
    }
  }

  /**
   * 退出登录
   */
  function logout(showMsg = true) {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    if (showMsg) {
      ElMessage.info('已退出登录')
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    username,
    realName,
    roles,
    isAdmin,
    login,
    fetchCurrentUser,
    logout
  }
})
