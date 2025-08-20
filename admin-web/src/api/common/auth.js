import request from '@/utils/request'

// 账号密码登录接口
export const login = (data) => {
  return request.post('/admin/login', data)
}

// 手机验证码登录接口
export const loginWithCode = (data) => {
  return request.post('/admin/loginWithCode', data)
}

// 邮箱验证码登录接口
export const emailLogin = (data) => {
  return request.post('/admin/email-login', data)
}

// 发送邮箱验证码接口
export const sendEmailCode = (email) => {
  return request.post('/admin/send-email-code', { email })
}

// 邮箱注册接口
export const emailRegister = (data) => {
  return request.post('/admin/email-register', data)
}

// 原有注册接口（手机号注册）
export const register = (data) => {
  return request.post('/admin/register', data)
}

export const getUserInfo = () => {
  return request.get('/admin/user-info')
}

export const refreshToken = () => {
  return request.post('/admin/refresh-token')
}

export const logout = () => {
  return request.post('/admin/logout')
}

// 检查用户名是否已存在
export const checkUsernameExists = (username) => {
  return request.get('/admin/check-username', { params: { username } })
} 