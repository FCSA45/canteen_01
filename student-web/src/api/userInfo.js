import request from '@/utils/request'

/**
 * 获取用户信息
 */
export function getUserInfo() {
  return request({
    url: '/student/api/user-info/profile',
    method: 'get'
  })
}

/**
 * 更新用户信息
 * @param {Object} data 用户信息数据
 */
export function updateUserInfo(data) {
  return request({
    url: '/student/api/user-info/profile',
    method: 'put',
    data
  })
}

/**
 * 上传头像
 * @param {File} file 头像文件
 */
export function uploadAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/student/api/user-info/upload-avatar',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
} 
