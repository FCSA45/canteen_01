import request from '@/utils/request'

/**
 * 支付系统相关API
 */

// 创建支付订单
export function createPayment(data) {
  return request({
    url: '/student/api/payment/create',
    method: 'post',
    data
  })
}

// 支付宝支付?
export function alipayPay(data) {
  return request({
    url: '/student/api/payment/alipay',
    method: 'post',
    data
  })
}

// 微信支付
export function wechatPay(data) {
  return request({
    url: '/student/api/payment/wechat',
    method: 'post',
    data
  })
}

// 余额支付
export function balancePay(data) {
  return request({
    url: '/student/api/payment/balance',
    method: 'post',
    data
  })
}

// 银行卡支付?
export function bankCardPay(data) {
  return request({
    url: '/student/api/payment/bank-card',
    method: 'post',
    data
  })
}

// 混合支付
export function hybridPay(data) {
  return request({
    url: '/student/api/payment/hybrid',
    method: 'post',
    data
  })
}

// 查询支付状态?
export function getPaymentStatus(paymentId) {
  return request({
    url: `/student/api/payment/${paymentId}/status`,
    method: 'get'
  })
}

// 取消支付
export function cancelPayment(paymentId, data) {
  return request({
    url: `/student/api/payment/${paymentId}/cancel`,
    method: 'put',
    data
  })
}

// 申请退款?
export function requestRefund(data) {
  return request({
    url: '/student/api/payment/refund',
    method: 'post',
    data
  })
}

// 查询退款状?
export function getRefundStatus(refundId) {
  return request({
    url: `/student/api/payment/refund/${refundId}/status`,
    method: 'get'
  })
}

// 获取支付方式列表
export function getPaymentMethods() {
  return request({
    url: '/student/api/payment/methods',
    method: 'get'
  })
}

// 绑定银行?
export function bindBankCard(data) {
  return request({
    url: '/student/api/payment/bank-cards',
    method: 'post',
    data
  })
}

// 获取银行卡列?
export function getBankCards() {
  return request({
    url: '/student/api/payment/bank-cards',
    method: 'get'
  })
}

// 删除银行
export function deleteBankCard(cardId) {
  return request({
    url: `/student/api/payment/bank-cards/${cardId}`,
    method: 'delete'
  })
}

// 设置支付密码
export function setPaymentPassword(data) {
  return request({
    url: '/student/api/payment/set-password',
    method: 'post',
    data
  })
}

// 验证支付密码
export function verifyPaymentPassword(data) {
  return request({
    url: '/student/api/payment/verify-password',
    method: 'post',
    data
  })
}

// 获取支付记录
export function getPaymentHistory(params) {
  return request({
    url: '/student/api/payment/history',
    method: 'get',
    params
  })
}

// 获取账单
export function getBill(params) {
  return request({
    url: '/student/api/payment/bill',
    method: 'get',
    params
  })
}

// 导出账单
export function exportBill(params) {
  return request({
    url: '/student/api/payment/export-bill',
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}

// 获取支付限额
export function getPaymentLimits() {
  return request({
    url: '/student/api/payment/limits',
    method: 'get'
  })
}

// 获取支付统计
export function getPaymentStats(params) {
  return request({
    url: '/student/api/payment/stats',
    method: 'get',
    params
  })
}

export default {
  createPayment,
  alipayPay,
  wechatPay,
  balancePay,
  bankCardPay,
  hybridPay,
  getPaymentStatus,
  cancelPayment,
  requestRefund,
  getRefundStatus,
  getPaymentMethods,
  bindBankCard,
  getBankCards,
  deleteBankCard,
  setPaymentPassword,
  verifyPaymentPassword,
  getPaymentHistory,
  getBill,
  exportBill,
  getPaymentLimits,
  getPaymentStats
} 
