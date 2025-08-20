import request from '@/utils/request'

/**
 * 认证相关API
 */

// 账号密码登录
export function login(data) {
  return request({
    url: '/api/auth/login',
    method: 'post',
    data
  })
}

// 手机号验证码登录
export function phoneLogin(data) {
  return request({
    url: '/api/auth/phone-login',
    method: 'post',
    data
  })
}

// 发送登录验证码
export function sendSmsCode(data) {
  return request({
    url: '/api/auth/send-code',
    method: 'post',
    data
  })
}

// 发送重置密码验证码
export function sendResetCode(data) {
  return request({
    url: '/api/auth/send-reset-code',
    method: 'post',
    data
  })
}

// 重置密码
export function resetPassword(data) {
  return request({
    url: '/api/auth/reset-password',
    method: 'post',
    data
  })
}

// 登出
export function logout() {
  return request({
    url: '/api/auth/logout',
    method: 'post'
  })
}

// 获取当前用户信息
export function getCurrentUser() {
  return request({
    url: '/api/auth/current-user',
    method: 'get'
  })
}

// 手机号注册
export function register(data) {
  return request({
    url: '/api/auth/register',
    method: 'post',
    data
  })
}

// 发送邮箱验证码
export function sendEmailCode(data) {
  return request({
    url: '/api/auth/send-email-code',
    method: 'post',
    data
  })
}

// 邮箱验证码登录
export function emailCodeLogin(data) {
  return request({
    url: '/api/auth/email-code-login',
    method: 'post',
    data
  })
}

// 验证码验证
export function verifyCode(data) {
  return request({
    url: '/api/auth/verify-code',
    method: 'post',
    data
  })
}

// 刷新Token
export function refreshToken(data) {
  return request({
    url: '/api/auth/refresh-token',
    method: 'post',
    data
  })
}

// 忘记密码
export function forgotPassword(data) {
  return request({
    url: '/api/auth/forgot-password',
    method: 'post',
    data
  })
}

// 修改密码
export function changePassword(data) {
  return request({
    url: '/api/auth/change-password',
    method: 'post',
    data
  })
}

// 绑定手机号
export function bindPhone(data) {
  return request({
    url: '/api/auth/bind-phone',
    method: 'post',
    data
  })
}

// 解绑手机号
export function unbindPhone(data) {
  return request({
    url: '/api/auth/unbind-phone',
    method: 'post',
    data
  })
}

// 绑定邮箱
export function bindEmail(data) {
  return request({
    url: '/api/auth/bind-email',
    method: 'post',
    data
  })
}

// 解绑邮箱
export function unbindEmail(data) {
  return request({
    url: '/api/auth/unbind-email',
    method: 'post',
    data
  })
}

// 绑定第三方账号
export function bindThirdParty(data) {
  return request({
    url: '/api/auth/bind-third-party',
    method: 'post',
    data
  })
}

// 解绑第三方账号
export function unbindThirdParty(data) {
  return request({
    url: '/api/auth/unbind-third-party',
    method: 'post',
    data
  })
}

// 获取绑定的第三方账号列表
export function getThirdPartyBindings() {
  return request({
    url: '/api/auth/third-party-bindings',
    method: 'get'
  })
}

// 实名认证
export function realNameAuth(data) {
  return request({
    url: '/api/auth/real-name-auth',
    method: 'post',
    data
  })
}

// 学生认证
export function studentAuth(data) {
  return request({
    url: '/api/auth/student-auth',
    method: 'post',
    data
  })
}

// 检查用户名可用性
export function checkUsername(username) {
  return request({
    url: '/api/auth/check-username',
    method: 'get',
    params: { username }
  })
}

// 检查手机号可用性
export function checkPhone(phone) {
  return request({
    url: '/api/auth/check-phone',
    method: 'get',
    params: { phone }
  })
}

// 检查邮箱可用性
export function checkEmail(email) {
  return request({
    url: '/api/auth/check-email',
    method: 'get',
    params: { email }
  })
}

// 获取登录历史
export function getLoginHistory(params) {
  return request({
    url: '/api/auth/login-history',
    method: 'get',
    params
  })
}

// 获取安全设置
export function getSecuritySettings() {
  return request({
    url: '/api/auth/security-settings',
    method: 'get'
  })
}

// 更新安全设置
export function updateSecuritySettings(data) {
  return request({
    url: '/api/auth/security-settings',
    method: 'put',
    data
  })
}

// 设置登录保护
export function setLoginProtection(data) {
  return request({
    url: '/api/auth/login-protection',
    method: 'post',
    data
  })
}

// 设备管理 - 获取已登录设备
export function getLoginDevices() {
  return request({
    url: '/api/auth/devices',
    method: 'get'
  })
}

// 设备管理 - 踢出设备
export function logoutDevice(deviceId) {
  return request({
    url: `/api/auth/devices/${deviceId}/logout`,
    method: 'post'
  })
}

// 设备管理 - 踢出所有设备
export function logoutAllDevices() {
  return request({
    url: '/api/auth/devices/logout-all',
    method: 'post'
  })
}

// 获取邀请码信息
export function getInviteInfo() {
  return request({
    url: '/api/auth/invite-info',
    method: 'get'
  })
}

// 使用邀请码
export function useInviteCode(code) {
  return request({
    url: '/api/auth/use-invite-code',
    method: 'post',
    data: { code }
  })
}

// 生成邀请码
export function generateInviteCode() {
  return request({
    url: '/api/auth/generate-invite-code',
    method: 'post'
  })
}

// 注销账户
export function deleteAccount(data) {
  return request({
    url: '/api/auth/delete-account',
    method: 'post',
    data
  })
}

// 账户冻结申请
export function freezeAccount(data) {
  return request({
    url: '/api/auth/freeze-account',
    method: 'post',
    data
  })
}

// 账户解冻申请
export function unfreezeAccount(data) {
  return request({
    url: '/api/auth/unfreeze-account',
    method: 'post',
    data
  })
}

// 认证相关API对象
export const authAPI = {
  login,
  phoneLogin,
  sendSmsCode,
  sendEmailCode,
  emailCodeLogin,
  sendResetCode,
  resetPassword,
  logout,
  getCurrentUser
}

export default {
  login,
  phoneLogin,
  sendSmsCode,
  sendResetCode,
  resetPassword,
  logout,
  getCurrentUser,
  register,
  sendEmailCode,
  emailCodeLogin,
  verifyCode,
  refreshToken,
  forgotPassword,
  changePassword,
  bindPhone,
  unbindPhone,
  bindEmail,
  unbindEmail,
  bindThirdParty,
  unbindThirdParty,
  getThirdPartyBindings,
  realNameAuth,
  studentAuth,
  checkUsername,
  checkPhone,
  checkEmail,
  getLoginHistory,
  getSecuritySettings,
  updateSecuritySettings,
  setLoginProtection,
  getLoginDevices,
  logoutDevice,
  logoutAllDevices,
  getInviteInfo,
  useInviteCode,
  generateInviteCode,
  deleteAccount,
  freezeAccount,
  unfreezeAccount
} 