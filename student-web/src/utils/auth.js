/**
 * 用户认证相关工具函数
 */

// Token键名
const TOKEN_KEY = 'token'
const USER_KEY = 'user'

/**
 * 获取Token
 */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

/**
 * 设置Token
 */
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

/**
 * 移除Token
 */
export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

/**
 * 获取用户信息
 */
export function getUserInfo() {
  const userStr = localStorage.getItem(USER_KEY)
  if (userStr) {
    try {
      return JSON.parse(userStr)
    } catch (error) {
      console.error('解析用户信息失败:', error)
      return null
    }
  }
  return null
}

/**
 * 设置用户信息
 */
export function setUserInfo(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

/**
 * 移除用户信息
 */
export function removeUserInfo() {
  localStorage.removeItem(USER_KEY)
}

/**
 * 清除所有认证信息
 */
export function clearAuth() {
  removeToken()
  removeUserInfo()
}

/**
 * 检查是否已登录
 */
export function isLoggedIn() {
  return !!getToken() && !!getUserInfo()
}

/**
 * 获取当前用户ID
 */
export function getCurrentUserId() {
  const user = getUserInfo()
  return user?.id || null
}

/**
 * 获取当前用户角色
 */
export function getCurrentUserRole() {
  const user = getUserInfo()
  return user?.role || null
}

/**
 * 检查用户是否为学生
 */
export function isStudent() {
  return getCurrentUserRole() === 'student'
}

/**
 * 检查用户是否为管理员
 */
export function isAdmin() {
  return getCurrentUserRole() === 'admin'
}

export default {
  getToken,
  setToken,
  removeToken,
  getUserInfo,
  setUserInfo,
  removeUserInfo,
  clearAuth,
  isLoggedIn,
  getCurrentUserId,
  getCurrentUserRole,
  isStudent,
  isAdmin
} 