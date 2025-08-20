import request from '@/utils/request'

const API_BASE = '/api/mobile/windows'

/**
 * 移动端窗口管理API
 */
export const mobileWindowApi = {
  
  /**
   * 根据ID获取窗口信息
   * @param {number} id 窗口ID
   * @returns {Promise} 请求响应
   */
  getWindowById(id) {
    return request({
      url: `${API_BASE}/${id}`,
      method: 'get'
    })
  },

  /**
   * 根据餐厅ID获取窗口列表
   * @param {number} restaurantId 餐厅ID
   * @returns {Promise} 请求响应
   */
  getWindowsByRestaurantId(restaurantId) {
    return request({
      url: `${API_BASE}/restaurant/${restaurantId}`,
      method: 'get'
    })
  },

  /**
   * 更新窗口信息
   * @param {number} id 窗口ID
   * @param {Object} data 窗口更新数据
   * @returns {Promise} 请求响应
   */
  updateWindow(id, data) {
    return request({
      url: `${API_BASE}/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 综合更新窗口信息（支持同时更新信息和上传图片）
   * @param {number} id 窗口ID
   * @param {Object} data 窗口数据
   * @param {File} file 图片文件（可选）
   * @returns {Promise} 请求响应
   */
  updateWindowComprehensive(id, data, file = null) {
    console.log('=== 构建FormData ===')
    console.log('窗口ID:', id)
    console.log('数据对象:', data)
    console.log('文件对象:', file)
    
    const formData = new FormData()
    
    // 添加窗口信息字段
    if (data.name) {
      formData.append('name', data.name)
      console.log('添加name:', data.name)
    }
    if (data.windowType) {
      formData.append('windowType', data.windowType)
      console.log('添加windowType:', data.windowType)
    }
    if (data.position) {
      formData.append('position', data.position)
      console.log('添加position:', data.position)
    }
    if (data.contactPhone) {
      formData.append('contactPhone', data.contactPhone)
      console.log('添加contactPhone:', data.contactPhone)
    }
    if (data.capacity !== undefined) {
      formData.append('capacity', data.capacity)
      console.log('添加capacity:', data.capacity)
    }
    if (data.isPopular !== undefined) {
      formData.append('isPopular', data.isPopular)
      console.log('添加isPopular:', data.isPopular)
    }
    if (data.operatingHours) {
      formData.append('operatingHours', data.operatingHours)
      console.log('添加operatingHours:', data.operatingHours)
    }
    if (data.description) {
      formData.append('description', data.description)
      console.log('添加description:', data.description)
    }
    
    // 添加图片文件（如果有）
    if (file) {
      formData.append('file', file)
      console.log('添加文件:', file.name, '大小:', file.size)
    } else {
      console.log('没有文件需要上传')
    }
    
    console.log('FormData构建完成，发送请求...')
    
    return request({
      url: `${API_BASE}/${id}/comprehensive`,
      method: 'post',
      data: formData
    })
  },

  /**
   * 上传窗口图片
   * @param {number} id 窗口ID
   * @param {File} file 图片文件
   * @param {Function} onUploadProgress 上传进度回调函数
   * @returns {Promise} 请求响应
   */
  uploadWindowImage(id, file, onUploadProgress) {
    console.log('=== 上传窗口图片 ===')
    console.log('窗口ID:', id)
    console.log('文件:', file.name, '大小:', file.size)
    
    // 验证文件大小，限制为5MB
    if (file.size > 5 * 1024 * 1024) {
      console.error('文件过大，超过5MB限制')
      return Promise.reject(new Error('文件大小不能超过5MB'))
    }
    
    // 验证文件类型
    if (!file.type.startsWith('image/')) {
      console.error('不支持的文件类型:', file.type)
      return Promise.reject(new Error('只支持图片文件格式'))
    }
    
    const formData = new FormData()
    formData.append('file', file)
    
    // 使用更长的超时时间，适用于大文件上传
    return request({
      url: `${API_BASE}/${id}/image`,
      method: 'post',
      data: formData,
      timeout: 60000, // 60秒超时，适用于图片上传
      onUploadProgress: onUploadProgress || ((progressEvent) => {
        // 默认的上传进度处理
        const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        console.log(`上传进度: ${percentCompleted}%`)
      })
    })
  },

  /**
   * 更新窗口状态
   * @param {number} id 窗口ID
   * @param {string} status 状态（open, closed, maintenance）
   * @returns {Promise} 请求响应
   */
  updateWindowStatus(id, status) {
    return request({
      url: `${API_BASE}/${id}/status`,
      method: 'put',
      data: { status }
    })
  },

  /**
   * 检查窗口编码是否可用
   * @param {string} code 窗口编码
   * @param {number} excludeId 排除的窗口ID（可选）
   * @returns {Promise} 请求响应
   */
  checkCodeAvailability(code, excludeId = null) {
    const params = { code }
    if (excludeId) {
      params.excludeId = excludeId
    }
    
    return request({
      url: `${API_BASE}/check-code`,
      method: 'get',
      params
    })
  },

  /**
   * 获取窗口类型列表
   * @returns {Promise} 请求响应
   */
  getWindowTypes() {
    return request({
      url: `${API_BASE}/types`,
      method: 'get'
    })
  }
}

// 默认导出
export default mobileWindowApi 