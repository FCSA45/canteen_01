import request from '@/utils/request'

/**
 * 窗口阿姨端订单管理API
 */
export const windowOrderAPI = {
  
  /**
   * 获取待处理订单列表（已支付，待接单）
   */
  getPendingOrders(windowId) {
    return request({
      url: `/api/orders/pending`,
      method: 'get',
      params: { windowId }
    })
  },

  /**
   * 获取制作中订单列表
   */
  getProcessingOrders(windowId) {
    return request({
      url: `/api/orders/processing`,
      method: 'get',
      params: { windowId }
    })
  },

  /**
   * 获取已完成订单列表
   */
  getCompletedOrders(windowId) {
    return request({
      url: `/api/orders/completed`,
      method: 'get',
      params: { windowId }
    })
  },

  /**
   * 接单操作
   */
  acceptOrder(orderId, windowId) {
    return request({
      url: `/api/orders/${orderId}/accept`,
      method: 'post',
      params: { windowId }
    })
  },

  /**
   * 完成制作操作（状态改为ready）
   */
  completeOrder(orderId, windowId) {
    return request({
      url: `/api/orders/${orderId}/complete`,
      method: 'post',
      params: { windowId }
    })
  },

  /**
   * 验证取餐码并完成订单
   */
  verifyPickupCode(orderId, windowId, pickupCode) {
    return request({
      url: `/api/orders/${orderId}/verify-pickup`,
      method: 'post',
      params: { windowId, pickupCode }
    })
  },

  /**
   * 取消订单
   */
  cancelOrder(orderId, windowId, reason = '') {
    return request({
      url: `/api/orders/${orderId}/cancel`,
      method: 'post',
      params: { windowId, reason }
    })
  },

  /**
   * 获取订单详情
   */
  getOrderDetail(orderId, windowId) {
    return request({
      url: `/api/orders/${orderId}`,
      method: 'get',
      params: { windowId }
    })
  },

  /**
   * 获取今日统计数据
   */
  getTodayStats(windowId) {
    return request({
      url: `/api/orders/stats/today`,
      method: 'get',
      params: { windowId }
    })
  },

  /**
   * 获取订单状态统计
   */
  getOrderStatusStats(windowId) {
    return request({
      url: `/api/orders/stats/status`,
      method: 'get',
      params: { windowId }
    })
  },

  /**
   * 获取退款申请列表
   */
  getRefundOrders(windowId) {
    return request({
      url: `/api/orders/refund`,
      method: 'get',
      params: { windowId }
    })
  },

  /**
   * 同意退款申请
   */
  approveRefund(orderId, windowId) {
    return request({
      url: `/api/mobile/orders/${orderId}/handle-refund`,
      method: 'put',
      data: { 
        windowId,
        approve: true
      }
    })
  },

  /**
   * 拒绝退款申请
   */
  rejectRefund(orderId, windowId, reason) {
    return request({
      url: `/api/mobile/orders/${orderId}/handle-refund`,
      method: 'put',
      data: { 
        windowId,
        approve: false,
        reason
      }
    })
  }
}

export default windowOrderAPI 