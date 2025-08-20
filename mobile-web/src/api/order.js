import request from '@/utils/request'

// 订单相关接口
export const orderAPI = {
  // 创建订单
  createOrder(data) {
    return request({
      url: '/api/orders',
      method: 'post',
      data
    })
  },

  // 获取订单列表
  getOrderList(params = {}) {
    return request({
      url: '/api/orders',
      method: 'get',
      params
    })
  },

  // 获取订单详情
  getOrderDetail(orderId) {
    return request({
      url: `/api/orders/${orderId}`,
      method: 'get'
    })
  },

  // 取消订单
  cancelOrder(orderId, data = {}) {
    return request({
      url: `/api/orders/${orderId}/cancel`,
      method: 'put',
      data
    })
  },

  // 确认收货
  confirmOrder(orderId) {
    return request({
      url: `/api/orders/${orderId}/confirm`,
      method: 'put'
    })
  },

  // 申请退款
  refundOrder(orderId, data) {
    return request({
      url: `/api/orders/${orderId}/refund`,
      method: 'post',
      data
    })
  },

  // 获取订单状态
  getOrderStatus(orderId) {
    return request({
      url: `/api/orders/${orderId}/status`,
      method: 'get'
    })
  },

  // 获取订单物流信息
  getOrderLogistics(orderId) {
    return request({
      url: `/api/orders/${orderId}/logistics`,
      method: 'get'
    })
  },

  // 重新下单
  reorder(orderId) {
    return request({
      url: `/api/orders/${orderId}/reorder`,
      method: 'post'
    })
  },

  // 订单评价
  rateOrder(orderId, data) {
    return request({
      url: `/api/orders/${orderId}/rate`,
      method: 'post',
      data
    })
  },

  // 获取订单评价
  getOrderRating(orderId) {
    return request({
      url: `/api/orders/${orderId}/rating`,
      method: 'get'
    })
  },

  // 获取订单统计
  getOrderStats(params = {}) {
    return request({
      url: '/api/orders/stats',
      method: 'get',
      params
    })
  },

  // 获取待支付订单数量
  getPendingPaymentCount() {
    return request({
      url: '/api/orders/pending-payment-count',
      method: 'get'
    })
  },

  // 获取订单排队信息
  getOrderQueue(orderId) {
    return request({
      url: `/api/orders/${orderId}/queue`,
      method: 'get'
    })
  },

  // 预估送达时间
  estimateDeliveryTime(data) {
    return request({
      url: '/api/orders/estimate-delivery',
      method: 'post',
      data
    })
  },

  // 订单催单
  remindOrder(orderId) {
    return request({
      url: `/api/orders/${orderId}/remind`,
      method: 'post'
    })
  },

  // 获取发票信息
  getOrderInvoice(orderId) {
    return request({
      url: `/api/orders/${orderId}/invoice`,
      method: 'get'
    })
  },

  // 申请发票
  applyInvoice(orderId, data) {
    return request({
      url: `/api/orders/${orderId}/invoice`,
      method: 'post',
      data
    })
  },

  // 获取订单小票
  getOrderReceipt(orderId) {
    return request({
      url: `/api/orders/${orderId}/receipt`,
      method: 'get'
    })
  },

  // 分享订单
  shareOrder(orderId) {
    return request({
      url: `/api/orders/${orderId}/share`,
      method: 'post'
    })
  },

  // 投诉订单
  complainOrder(orderId, data) {
    return request({
      url: `/api/orders/${orderId}/complain`,
      method: 'post',
      data
    })
  },

  // 获取订单投诉状态
  getComplaintStatus(orderId) {
    return request({
      url: `/api/orders/${orderId}/complaint`,
      method: 'get'
    })
  },

  // 获取推荐订单(基于历史订单)
  getRecommendedOrders(params = {}) {
    return request({
      url: '/api/orders/recommended',
      method: 'get',
      params
    })
  }
} 