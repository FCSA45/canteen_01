import request from '@/utils/request'

// 系统设置相关接口
export const settingsAPI = {
  // 获取系统设置
  getSettings() {
    return request({
      url: '/admin/settings',
      method: 'get'
    })
  },

  // 更新系统设置
  update(data) {
    return request({
      url: '/admin/settings',
      method: 'put',
      data
    })
  },

  // 重置系统设置
  reset() {
    return request({
      url: '/admin/settings/reset',
      method: 'post'
    })
  },

  // 导出系统设置
  export() {
    return request({
      url: '/admin/settings/export',
      method: 'get',
      responseType: 'blob'
    })
  },

  // 导入系统设置
  import(data) {
    return request({
      url: '/admin/settings/import',
      method: 'post',
      data,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 获取主题设置
  getTheme() {
    return request({
      url: '/admin/settings/theme',
      method: 'get'
    })
  },

  // 更新主题设置
  updateTheme(data) {
    return request({
      url: '/admin/settings/theme',
      method: 'put',
      data
    })
  },

  // 备份数据
  backup() {
    return request({
      url: '/admin/settings/backup',
      method: 'post'
    })
  },

  // 恢复数据
  restore(data) {
    return request({
      url: '/admin/settings/restore',
      method: 'post',
      data,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 获取备份历史
  getBackupHistory() {
    return request({
      url: '/admin/settings/backup/history',
      method: 'get'
    })
  },

  // 下载备份
  downloadBackup(date) {
    return request({
      url: `/admin/settings/backup/download/${date}`,
      method: 'get',
      responseType: 'blob'
    })
  },

  // 删除备份
  deleteBackup(date) {
    return request({
      url: `/admin/settings/backup/${date}`,
      method: 'delete'
    })
  },

  // 获取登录设备列表
  getLoginDevices() {
    return request({
      url: '/admin/settings/devices',
      method: 'get'
    })
  },

  // 移除登录设备
  removeDevice(deviceId) {
    return request({
      url: `/admin/settings/devices/${deviceId}`,
      method: 'delete'
    })
  },

  // 获取操作日志
  getOperationLogs(params) {
    return request({
      url: '/admin/settings/logs',
      method: 'get',
      params
    })
  },

  // 清除操作日志
  clearOperationLogs() {
    return request({
      url: '/admin/settings/logs',
      method: 'delete'
    })
  },

  // 导出操作日志
  exportOperationLogs(params) {
    return request({
      url: '/admin/settings/logs/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  }
}

/**
 * 个人设置相关API
 */
export const userSettingsAPI = {
  /**
   * 获取个人信息
   */
  getProfile() {
    return request({
      url: '/admin/user-settings/profile',
      method: 'get'
    })
  },

  /**
   * 更新个人信息
   * @param {Object} profileData 个人信息数据
   */
  updateProfile(profileData) {
    return request({
      url: '/admin/user-settings/profile',
      method: 'put',
      data: profileData
    })
  },

  /**
   * 修改密码
   * @param {Object} passwordData 密码数据
   */
  changePassword(passwordData) {
    return request({
      url: '/admin/user-settings/change-password',
      method: 'put',
      data: passwordData
    })
  },

  /**
   * 更新头像URL
   * @param {string} avatarUrl 头像URL
   */
  updateAvatar(avatarUrl) {
    return request({
      url: '/admin/user-settings/avatar',
      method: 'put',
      data: { avatarUrl }
    })
  },

  /**
   * 上传头像文件
   * @param {File} file 头像文件
   * @param {Function} onUploadProgress 上传进度回调
   */
  uploadAvatar(file, onUploadProgress) {
    const formData = new FormData()
    formData.append('file', file)
    
    return request({
      url: '/admin/upload/avatar',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      onUploadProgress: onUploadProgress
    })
  }
} 