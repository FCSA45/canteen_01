import request from '@/utils/request'

// 账户相关接口
export const accountAPI = {
  // 获取用户信息
  getInfo() {
    return request({
      url: '/admin/account/info',
      method: 'get'
    })
  },

  // 更新用户信息
  updateInfo(data) {
    return request({
      url: '/admin/account/info',
      method: 'put',
      data
    })
  },

  // 更新密码
  updatePassword(data) {
    return request({
      url: '/admin/account/password',
      method: 'put',
      data
    })
  },

  // 更新头像
  updateAvatar(data) {
    return request({
      url: '/admin/account/avatar',
      method: 'put',
      data
    })
  },

  // 获取用户设置
  getSettings() {
    return request({
      url: '/admin/account/settings',
      method: 'get'
    })
  },

  // 更新用户设置
  updateSettings(data) {
    return request({
      url: '/admin/account/settings',
      method: 'put',
      data
    })
  }
} 