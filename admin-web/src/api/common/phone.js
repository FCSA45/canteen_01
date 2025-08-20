import request from '@/utils/request'

// 发送注册验证码接口
export const sendRegisterVerifyCode = (phone) => {
  return request.post('/admin/send-sms-code', { phone })
}

// 发送登录验证码接口
export const sendLoginVerifyCode = (phone) => {
  return request.post('/admin/send-sms-code', { phone })
}

// 检查手机号是否已注册
export const checkPhoneRegistered = (phone) => {
  return request.get('/admin/check-phone', { params: { phone } })
}

// 手机号验证码登录
export const loginWithPhone = (phone, code) => {
  return request.post('/admin/loginWithCode', { phone, code })
} 