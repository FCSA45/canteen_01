import request from '@/utils/request'

/**
 * 用户认证相关API
 */

// 学生登录
export function login(data) {
  return request({
    url: '/student/auth/login',
    method: 'post',
    data
  })
}

// 学生手机号注册
export function register(data) {
  return request({
    url: '/student/auth/register',
    method: 'post',
    data
  })
}

// 学生邮箱注册
export function emailRegister(data) {
  return request({
    url: '/student/auth/email-register',
    method: 'post',
    data
  })
}

// 发送验证码
export function sendSmsCode(data) {
  return request({
    url: '/student/auth/send-sms',
    method: 'post',
    data
  })
}

// 验证码登录?
export function smsLogin(data) {
  return request({
    url: '/student/auth/sms-login',
    method: 'post',
    data
  })
}



// 发送邮箱验证码
export function sendEmailCode(data) {
  return request({
    url: '/student/auth/send-email-code',
    method: 'post',
    data
  })
}

// 邮箱验证码登录?
export function emailCodeLogin(data) {
  return request({
    url: '/student/auth/email-code-login',
    method: 'post',
    data
  })
}


// 刷新token
export function refreshToken() {
  return request({
    url: '/student/auth/refresh-token',
    method: 'post'
  })
}

// 退出登�?
export function logout() {
  return request({
    url: '/student/auth/logout',
    method: 'post'
  })
}

// 忘记密码
export function forgotPassword(data) {
  return request({
    url: '/student/auth/forgot-password',
    method: 'post',
    data
  })
}

// 重置密码
export function resetPassword(data) {
  return request({
    url: '/student/auth/reset-password',
    method: 'post',
    data
  })
}

// 修改密码
export function changePassword(data) {
  return request({
    url: '/student/auth/change-password',
    method: 'post',
    data
  })
}

// 获取用户信息
export function getUserInfo() {
  return request({
    url: '/student/auth/user-info',
    method: 'get'
  })
}

// 实名认证
export function realNameAuth(data) {
  return request({
    url: '/student/auth/real-name-auth',
    method: 'post',
    data
  })
}

// 学生认证
export function studentAuth(data) {
  return request({
    url: '/student/auth/student-auth',
    method: 'post',
    data
  })
}

// 检查用户名可用�?
export function checkUsername(username) {
  return request({
    url: '/student/auth/check-username',
    method: 'get',
    params: { username }
  })
}

// 检查手机号可用�?
export function checkPhone(phone) {
  return request({
    url: '/student/auth/check-phone',
    method: 'get',
    params: { phone }
  })
}

// 绑定手机�?
export function bindPhone(data) {
  return request({
    url: '/student/auth/bind-phone',
    method: 'post',
    data
  })
}

// 绑定邮箱
export function bindEmail(data) {
  return request({
    url: '/student/auth/bind-email',
    method: 'post',
    data
  })
}

export default {
  login,
  register,
  emailRegister,
  sendSmsCode,
  smsLogin,
  sendEmailCode,
  emailCodeLogin,
  refreshToken,
  logout,
  forgotPassword,
  resetPassword,
  changePassword,
  getUserInfo,
  realNameAuth,
  studentAuth,
  checkUsername,
  checkPhone,
  bindPhone,
  bindEmail
} 
