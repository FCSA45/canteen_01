import request from '@/utils/request'

/**
 * 建议反馈相关API
 */

/**
 * 提交建议
 * @param {Object} data 建议数据
 * @returns {Promise}
 */
export const submitSuggestion = (data) => {
  return request({
    url: '/student/api/suggestions/submit',
    method: 'POST',
    data
  })
}

/**
 * 上传建议图片 - 使用新的MinIO上传服务
 * @param {File} file 图片文件
 * @returns {Promise}
 */
export const uploadSuggestionImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/upload/suggestion-image',
    method: 'POST',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 批量上传建议图片
 * @param {FileList} files 图片文件列表
 * @returns {Promise}
 */
export const uploadSuggestionImages = (files) => {
  const formData = new FormData()
  Array.from(files).forEach(file => {
    formData.append('files', file)
  })
  
  return request({
    url: '/upload/suggestion-images',
    method: 'POST',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 删除建议图片
 * @param {string} imageUrl 图片URL
 * @returns {Promise}
 */
export const deleteSuggestionImage = (imageUrl) => {
  return request({
    url: '/upload/suggestion-image',
    method: 'DELETE',
    data: { imageUrl }
  })
}

/**
 * 获取建议分类
 * @returns {Promise}
 */
export const getSuggestionCategories = () => {
  return request({
    url: '/student/api/suggestions/categories',
    method: 'GET'
  })
}

/**
 * 获取餐厅列表
 * @returns {Promise}
 */
export const getRestaurants = () => {
  return request({
    url: '/student/api/restaurants',
    method: 'GET'
  })
}

/**
 * 获取我的建议列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export const getMySuggestions = (params) => {
  return request({
    url: '/student/api/suggestions/my-suggestions',
    method: 'GET',
    params
  })
}

/**
 * 获取建议详情
 * @param {number} id 建议ID
 * @returns {Promise}
 */
export const getSuggestionDetail = (id) => {
  return request({
    url: `/student/api/suggestions/${id}`,
    method: 'GET'
  })
}

/**
 * 删除建议（仅限待处理状态）
 * @param {number} id 建议ID
 * @returns {Promise}
 */
export const deleteSuggestion = (id) => {
  return request({
    url: `/student/api/suggestions/${id}`,
    method: 'DELETE'
  })
} 