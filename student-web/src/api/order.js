import request from '@/utils/request'

/**
 * 订单管理相关API
 */

// 提交订单
export function submitOrder(orderData) {
  return request({
    url: '/student/api/orders',
    method: 'post',
    data: orderData
  })
}

// 获取用户订单列表
export function getUserOrders(params = {}) {
  return request({
    url: '/student/api/orders',
    method: 'get',
    params
  })
}

// 获取订单详情
export function getOrderDetail(orderId) {
  return request({
    url: `/student/api/orders/${orderId}`,
    method: 'get'
  })
}

// 取消订单
export function cancelOrder(orderId, reason) {
  return request({
    url: `/student/api/orders/${orderId}/cancel`,
    method: 'post',
    params: { reason }
  })
}

// 确认收餐
export function confirmOrder(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/confirm`,
    method: 'post'
  })
}

// 获取订单状态
export function getOrderStatus(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/status`,
    method: 'get'
  })
}

// 获取物流信息
export function getOrderLogistics(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/logistics`,
    method: 'get'
  })
}

// 订单评价
export function rateOrder(orderId, data) {
  return request({
    url: `/student/api/orders/${orderId}/rate`,
    method: 'post',
    data
  })
}

// 获取订单评价
export function getOrderRating(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/rating`,
    method: 'get'
  })
}

// 催单
export function remindOrder(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/remind`,
    method: 'post'
  })
}

// 获取订单统计
export function getOrderStats(params) {
  return request({
    url: '/student/api/orders/stats',
    method: 'get',
    params
  })
}

// 获取排队信息
export function getOrderQueue(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/queue`,
    method: 'get'
  })
}

// 预估配送时间
export function estimateDeliveryTime(data) {
  return request({
    url: '/student/api/orders/estimate-delivery',
    method: 'post',
    data
  })
}

// 获取订单小票
export function getOrderReceipt(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/receipt`,
    method: 'get'
  })
}

// 申请发票
export function applyInvoice(orderId, data) {
  return request({
    url: `/student/api/orders/${orderId}/invoice`,
    method: 'post',
    data
  })
}

// 分享订单
export function shareOrder(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/share`,
    method: 'post'
  })
}

// 投诉订单
export function complainOrder(orderId, data) {
  return request({
    url: `/student/api/orders/${orderId}/complain`,
    method: 'post',
    data
  })
}

// 获取历史订单推荐
export function getRecommendedOrders(params) {
  return request({
    url: '/student/api/orders/recommended',
    method: 'get',
    params
  })
}

/**
 * 获取窗口营业时间
 * @param {number} windowId 窗口ID
 */
export function getWindowBusinessHours(windowId) {
  return request({
    url: `/student/api/orders/window/${windowId}/business-hours`,
    method: 'get'
  })
}

/**
 * 获取可选取餐时间
 * @param {number} windowId 窗口ID
 * @param {string} date 日期 YYYY-MM-DD
 * @param {string} mealType 餐时类型 breakfast/lunch/dinner
 */
export function getAvailablePickupTimes(windowId, date, mealType) {
  return request({
    url: `/student/api/orders/window/${windowId}/available-times`,
    method: 'get',
    params: {
      date,
      mealType
    }
  })
}

/**
 * 发起支付
 * @param {Object} paymentData 支付数据
 */
export function initiatePayment(paymentData) {
  return request({
    url: '/student/api/orders/payment',
    method: 'post',
    data: paymentData
  })
}

/**
 * 支付回调处理
 * @param {string} paymentNo 支付单号
 * @param {Object} callbackData 回调数据
 */
export function handlePaymentCallback(paymentNo, callbackData) {
  return request({
    url: `/student/api/orders/payment/callback/${paymentNo}`,
    method: 'post',
    data: callbackData
  })
}

/**
 * 获取完整的订单详情
 * @param {number} orderId 订单ID
 */
export function getOrderDetailWithFullInfo(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/full`,
    method: 'get'
  })
}

/**
 * 获取用户订单列表（支持筛选）
 * @param {Object} params 查询参数
 */
export function getUserOrdersWithFilter(params = {}) {
  return request({
    url: '/student/api/orders/filter',
    method: 'get',
    params
  })
}

/**
 * 再来一单
 * @param {number} orderId 原订单ID
 */
export function reorderFromOrder(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/reorder`,
    method: 'post'
  })
}

/**
 * 提交订单评价
 * @param {number} orderId 订单ID
 * @param {Object} reviewData 评价数据
 */
export function submitOrderReview(orderId, reviewData) {
  return request({
    url: `/student/api/orders/${orderId}/review`,
    method: 'post',
    data: reviewData
  })
}

/**
 * 获取订单评价
 * @param {number} orderId 订单ID
 */
export function getOrderReview(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/review`,
    method: 'get'
  })
}

/**
 * 检查订单是否可以评价
 * @param {number} orderId 订单ID
 */
export function canReviewOrder(orderId) {
  return request({
    url: `/student/api/orders/${orderId}/can-review`,
    method: 'get'
  })
}

/**
 * 获取进行中的订单
 * @param {Object} params 查询参数
 */
export function getOngoingOrders(params = {}) {
  return request({
    url: '/student/api/orders/ongoing',
    method: 'get',
    params
  })
}

/**
 * 获取历史订单
 * @param {Object} params 查询参数
 */
export function getHistoryOrders(params = {}) {
  return request({
    url: '/student/api/orders/filter',
    method: 'get',
    params: {
      ...params,
      status: 'completed,cancelled,refunded'  // 获取所有历史订单状态
    }
  })
}

export default {
  submitOrder,
  getUserOrders,
  getOrderDetail,
  cancelOrder,
  confirmOrder,
  getOrderStatus,
  getOrderLogistics,
  rateOrder,
  getOrderRating,
  remindOrder,
  getOrderStats,
  getOrderQueue,
  estimateDeliveryTime,
  getOrderReceipt,
  applyInvoice,
  shareOrder,
  complainOrder,
  getRecommendedOrders,
  getWindowBusinessHours,
  getAvailablePickupTimes,
  initiatePayment,
  handlePaymentCallback
} 
