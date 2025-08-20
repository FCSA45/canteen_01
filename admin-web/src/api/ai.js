import request from '@/utils/request'

/**
 * AI检测相关API
 * 智慧校园食堂客流监控AI接口
 */
export const aiAPI = {
  /**
   * 上传图像进行检测
   * @param {File} file - 图像文件
   * @param {Object} params - 附加参数
   * @returns {Promise} API响应
   */
  detectImage: (file, params = {}) => {
    const formData = new FormData()
    formData.append('file', file)
    
    // 添加其他参数
    Object.keys(params).forEach(key => {
      formData.append(key, params[key])
    })
    
    return request({
      url: '/admin/ai/detect',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      timeout: 30000 // 30秒超时
    })
  },

  /**
   * 获取实时AI检测数据
   * @param {number} canteenId - 食堂ID
   * @param {number} floorId - 楼层ID
   * @returns {Promise} API响应
   */
  getRealTimeDetection: (canteenId, floorId) => {
    return request({
      url: '/admin/ai/realtime',
      method: 'get',
      params: { 
        canteen_id: canteenId, 
        floor_id: floorId 
      }
    })
  },

  /**
   * 获取AI检测历史数据
   * @param {Object} params - 查询参数
   * @returns {Promise} API响应
   */
  getDetectionHistory: (params = {}) => {
    return request({
      url: '/admin/ai/history',
      method: 'get',
      params: {
        date: params.date,
        startDate: params.startDate,
        endDate: params.endDate,
        canteen_id: params.canteenId,
        floor_id: params.floorId,
        page: params.page || 1,
        pageSize: params.pageSize || 20
      }
    })
  },

  /**
   * 启动实时检测流
   * @param {number} canteenId - 食堂ID
   * @param {number} floorId - 楼层ID
   * @returns {Promise} API响应
   */
  startDetectionStream: (canteenId, floorId) => {
    return request({
      url: '/admin/ai/stream/start',
      method: 'post',
      data: { 
        canteen_id: canteenId, 
        floor_id: floorId 
      }
    })
  },

  /**
   * 停止实时检测流
   * @param {number} canteenId - 食堂ID
   * @param {number} floorId - 楼层ID
   * @returns {Promise} API响应
   */
  stopDetectionStream: (canteenId, floorId) => {
    return request({
      url: '/admin/ai/stream/stop',
      method: 'post',
      data: { 
        canteen_id: canteenId, 
        floor_id: floorId 
      }
    })
  },

  /**
   * 获取模型信息
   * @returns {Promise} API响应
   */
  getModelInfo: () => {
    return request({
      url: '/admin/ai/model/info',
      method: 'get'
    })
  },

  /**
   * 获取模型配置
   * @returns {Promise} API响应
   */
  getModelConfig: () => {
    return request({
      url: '/admin/ai/model/config',
      method: 'get'
    })
  },

  /**
   * 更新模型配置
   * @param {Object} config - 配置对象
   * @returns {Promise} API响应
   */
  updateModelConfig: (config) => {
    return request({
      url: '/admin/ai/model/config',
      method: 'put',
      data: config
    })
  },

  /**
   * 获取摄像头配置
   * @param {number} canteenId - 食堂ID
   * @param {number} floorId - 楼层ID
   * @returns {Promise} API响应
   */
  getCameraConfig: (canteenId, floorId) => {
    return request({
      url: '/admin/ai/camera/config',
      method: 'get',
      params: { 
        canteen_id: canteenId, 
        floor_id: floorId 
      }
    })
  },

  /**
   * 更新摄像头配置
   * @param {Object} config - 摄像头配置
   * @returns {Promise} API响应
   */
  updateCameraConfig: (config) => {
    return request({
      url: '/admin/ai/camera/config',
      method: 'put',
      data: config
    })
  },

  /**
   * 获取检测统计
   * @param {Object} params - 查询参数
   * @returns {Promise} API响应
   */
  getDetectionStats: (params = {}) => {
    return request({
      url: '/admin/ai/stats',
      method: 'get',
      params: {
        date: params.date,
        timeRange: params.timeRange || 'today',
        canteen_id: params.canteenId,
        floor_id: params.floorId
      }
    })
  },

  /**
   * 导出检测数据
   * @param {Object} params - 导出参数
   * @returns {Promise} API响应
   */
  exportDetectionData: (params = {}) => {
    return request({
      url: '/admin/ai/export',
      method: 'get',
      params: {
        startDate: params.startDate,
        endDate: params.endDate,
        canteen_id: params.canteenId,
        floor_id: params.floorId,
        format: params.format || 'excel'
      },
      responseType: 'blob'
    })
  },

  /**
   * 健康检查
   * @returns {Promise} API响应
   */
  healthCheck: () => {
    return request({
      url: '/admin/ai/health',
      method: 'get'
    })
  },

  /**
   * 测试检测（上传测试图片）
   * @param {File} file - 测试图像
   * @returns {Promise} API响应
   */
  testDetection: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    
    return request({
      url: '/admin/ai/test',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}

/**
 * WebSocket连接管理类
 */
export class AIWebSocketManager {
  constructor() {
    this.ws = null
    this.reconnectTimer = null
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 5
    this.reconnectInterval = 3000
    this.onMessage = null
    this.onError = null
    this.onClose = null
    this.onOpen = null
  }

  /**
   * 连接WebSocket
   * @param {number} canteenId - 食堂ID
   * @param {number} floorId - 楼层ID
   */
  connect(canteenId, floorId) {
    try {
      // 构建WebSocket URL
      const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
      const host = window.location.host
      const wsUrl = `${protocol}//${host}/admin/ai/stream/${canteenId}/${floorId}`
      
      console.log(`尝试连接WebSocket: ${wsUrl}`)
      
      this.ws = new WebSocket(wsUrl)
      
      this.ws.onopen = (event) => {
        console.log('WebSocket连接成功')
        this.reconnectAttempts = 0
        if (this.reconnectTimer) {
          clearTimeout(this.reconnectTimer)
          this.reconnectTimer = null
        }
        if (this.onOpen) {
          this.onOpen(event)
        }
      }
      
      this.ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          if (this.onMessage) {
            this.onMessage(data)
          }
        } catch (error) {
          console.error('解析WebSocket消息失败:', error)
        }
      }
      
      this.ws.onerror = (error) => {
        console.error('WebSocket连接错误:', error)
        if (this.onError) {
          this.onError(error)
        }
      }
      
      this.ws.onclose = (event) => {
        console.log('WebSocket连接关闭:', event.code, event.reason)
        
        // 尝试重连
        if (this.reconnectAttempts < this.maxReconnectAttempts) {
          this.reconnectAttempts++
          console.log(`尝试重连 (${this.reconnectAttempts}/${this.maxReconnectAttempts})`)
          
          this.reconnectTimer = setTimeout(() => {
            this.connect(canteenId, floorId)
          }, this.reconnectInterval)
        } else {
          console.error('WebSocket重连失败，已达到最大重试次数')
        }
        
        if (this.onClose) {
          this.onClose(event)
        }
      }
      
    } catch (error) {
      console.error('创建WebSocket连接失败:', error)
      if (this.onError) {
        this.onError(error)
      }
    }
  }

  /**
   * 发送消息
   * @param {*} data - 要发送的数据
   */
  send(data) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      if (typeof data === 'object') {
        this.ws.send(JSON.stringify(data))
      } else {
        this.ws.send(data)
      }
    } else {
      console.warn('WebSocket未连接，无法发送消息')
    }
  }

  /**
   * 发送二进制数据（如图像）
   * @param {ArrayBuffer|Blob} data - 二进制数据
   */
  sendBinary(data) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(data)
    } else {
      console.warn('WebSocket未连接，无法发送二进制数据')
    }
  }

  /**
   * 关闭连接
   */
  close() {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    
    this.reconnectAttempts = 0
  }

  /**
   * 获取连接状态
   * @returns {string} 连接状态
   */
  getStatus() {
    if (!this.ws) return 'CLOSED'
    
    switch (this.ws.readyState) {
      case WebSocket.CONNECTING:
        return 'CONNECTING'
      case WebSocket.OPEN:
        return 'OPEN'
      case WebSocket.CLOSING:
        return 'CLOSING'
      case WebSocket.CLOSED:
        return 'CLOSED'
      default:
        return 'UNKNOWN'
    }
  }
}

export default aiAPI 