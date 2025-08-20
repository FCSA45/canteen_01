import request from '@/utils/request'

/**
 * 自动接单相关API
 */
export const autoAcceptAPI = {
  /**
   * 启用自动接单
   * @param {number} windowId 窗口ID
   * @param {number} defaultEstimatedTime 默认预计时间（分钟）
   */
  enableAutoAccept(windowId, defaultEstimatedTime = 15) {
    return request({
      url: '/api/mobile/auto-accept/enable',
      method: 'post',
      params: {
        windowId,
        defaultEstimatedTime
      }
    })
  },

  /**
   * 禁用自动接单
   * @param {number} windowId 窗口ID
   */
  disableAutoAccept(windowId) {
    return request({
      url: '/api/mobile/auto-accept/disable',
      method: 'post',
      params: {
        windowId
      }
    })
  },

  /**
   * 获取自动接单状态
   * @param {number} windowId 窗口ID
   */
  getAutoAcceptStatus(windowId) {
    return request({
      url: '/api/mobile/auto-accept/status',
      method: 'get',
      params: {
        windowId
      }
    })
  },

  /**
   * 设置默认预计时间
   * @param {number} windowId 窗口ID
   * @param {number} estimatedTime 预计时间（分钟）
   */
  setDefaultEstimatedTime(windowId, estimatedTime) {
    return request({
      url: '/api/mobile/auto-accept/set-default-time',
      method: 'post',
      params: {
        windowId,
        estimatedTime
      }
    })
  },

  /**
   * 设置自动接单延迟时间
   * @param {number} windowId 窗口ID
   * @param {number} delaySeconds 延迟时间（秒）
   */
  setAutoAcceptDelay(windowId, delaySeconds) {
    console.log('请求发送前 - 设置的URL为:', '/api/mobile/auto-accept/set-delay');
    console.log('请求发送前 - 参数:', { windowId, delaySeconds });
    
    return request({
      url: '/api/mobile/auto-accept/set-delay', // 与后端Controller路径保持一致
      method: 'post',
      params: {
        windowId,
        delaySeconds
      }
    })
  },

  /**
   * 手动触发自动接单检查
   * @param {number} orderId 订单ID
   */
  triggerAutoAcceptCheck(orderId) {
    return request({
      url: '/api/mobile/auto-accept/trigger-check',
      method: 'post',
      params: {
        orderId
      }
    })
  }
} 