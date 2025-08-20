import request from '@/utils/request'

/**
 * 移动端窗口管理员订单管理API
 */
export const mobileOrderAPI = {
  /**
   * 根据窗口ID和状态获取订单列表
   * @param {number} windowId 窗口ID
   * @param {string} status 订单状态
   * @param {number} page 页码
   * @param {number} limit 每页数量
   */
  getOrdersByWindowAndStatus(windowId, status, page = 1, limit = 20) {
    return request({
      url: `/api/mobile/orders/window/${windowId}/status/${status}`,
      method: 'get',
      params: { page, limit }
    })
  },

  /**
   * 获取窗口今日统计数据
   * @param {number} windowId 窗口ID
   */
  getWindowTodayStats(windowId) {
    return request({
      url: `/api/mobile/orders/window/${windowId}/today-stats`,
      method: 'get'
    })
  },

  /**
   * 获取窗口订单状态统计
   * @param {number} windowId 窗口ID
   */
  getWindowOrderStatusCount(windowId) {
    return request({
      url: `/api/mobile/orders/window/${windowId}/status-count`,
      method: 'get'
    })
  },

  /**
   * 接受订单
   * @param {number} orderId 订单ID
   * @param {object} data 接单数据
   */
  acceptOrder(orderId, data) {
    return request({
      url: `/api/mobile/orders/${orderId}/accept`,
      method: 'put',
      data
    })
  },

  /**
   * 拒绝订单
   * @param {number} orderId 订单ID
   * @param {object} data 拒单数据
   */
  rejectOrder(orderId, data) {
    return request({
      url: `/api/mobile/orders/${orderId}/reject`,
      method: 'put',
      data
    })
  },

  /**
   * 完成订单制作
   * @param {number} orderId 订单ID
   * @param {object} data 完成数据
   */
  completeOrder(orderId, data = {}) {
    return request({
      url: `/api/mobile/orders/${orderId}/complete`,
      method: 'put',
      data
    })
  },

  /**
   * 处理退款申请
   * @param {number} orderId 订单ID
   * @param {object} data 退款处理数据
   */
  handleRefundRequest(orderId, data) {
    return request({
      url: `/api/mobile/orders/${orderId}/handle-refund`,
      method: 'put',
      data
    })
  },

  /**
   * 获取退款申请列表
   * @param {number} windowId 窗口ID
   * @param {number} page 页码
   * @param {number} limit 每页数量
   */
  getRefundRequests(windowId, page = 1, limit = 20) {
    return request({
      url: `/api/mobile/orders/window/${windowId}/refund-requests`,
      method: 'get',
      params: { page, limit }
    })
  },

  /**
   * 搜索订单
   * @param {number} windowId 窗口ID
   * @param {object} params 搜索参数
   */
  searchOrders(windowId, params = {}) {
    return request({
      url: `/api/mobile/orders/window/${windowId}/search`,
      method: 'get',
      params
    })
  },

  /**
   * 获取订单详情
   * @param {number} orderId 订单ID
   */
  getOrderDetail(orderId) {
    return request({
      url: `/api/mobile/orders/${orderId}`,
      method: 'get'
    })
  },

  /**
   * 更新订单状态
   * @param {number} orderId 订单ID
   * @param {object} data 状态数据
   */
  updateOrderStatus(orderId, data) {
    return request({
      url: `/api/mobile/orders/${orderId}/status`,
      method: 'put',
      data
    })
  },

  /**
   * 批量更新订单状态
   * @param {object} data 批量更新数据
   */
  batchUpdateStatus(data) {
    return request({
      url: `/api/mobile/orders/batch-status`,
      method: 'put',
      data
    })
  },

  /**
   * 获取订单统计数据
   * @param {object} params 统计参数
   */
  getOrderStatistics(params = {}) {
    return request({
      url: '/api/mobile/orders/statistics',
      method: 'get',
      params
    })
  },

  /**
   * 获取订单趋势数据
   * @param {object} params 趋势参数
   */
  getOrderTrends(params = {}) {
    return request({
      url: '/api/mobile/orders/trends',
      method: 'get',
      params
    })
  },

  /**
   * 获取分时段统计数据
   * @param {object} params 分时段参数
   */
  getHourlyStats(params = {}) {
    return request({
      url: '/api/mobile/orders/hourly-stats',
      method: 'get',
      params
    })
  },

  /**
   * 添加订单备注
   * @param {number} orderId 订单ID
   * @param {object} data 备注数据
   */
  addOrderNote(orderId, data) {
    return request({
      url: `/api/mobile/orders/${orderId}/notes`,
      method: 'post',
      data
    })
  },

  /**
   * 发送催单提醒
   * @param {number} orderId 订单ID
   */
  sendOrderReminder(orderId) {
    return request({
      url: `/api/mobile/orders/${orderId}/remind`,
      method: 'post'
    })
  },

  /**
   * 更新订单优先级
   * @param {number} orderId 订单ID
   * @param {object} data 优先级数据
   */
  updateOrderPriority(orderId, data) {
    return request({
      url: `/api/mobile/orders/${orderId}/priority`,
      method: 'put',
      data
    })
  }
}

export default mobileOrderAPI 