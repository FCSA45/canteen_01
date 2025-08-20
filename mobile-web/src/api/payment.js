import request from '@/utils/request'

// 支付相关接口
export const paymentAPI = {
  // 创建支付订单
  createPayment(data) {
    return request({
      url: '/api/payment/create',
      method: 'post',
      data
    })
  },

  // 支付宝支付
  alipayPay(data) {
    return request({
      url: '/api/payment/alipay',
      method: 'post',
      data
    })
  },

  // 微信支付
  wechatPay(data) {
    return request({
      url: '/api/payment/wechat',
      method: 'post',
      data
    })
  },

  // 银行卡支付
  bankCardPay(data) {
    return request({
      url: '/api/payment/bank-card',
      method: 'post',
      data
    })
  },

  // 余额支付
  balancePay(data) {
    return request({
      url: '/api/payment/balance',
      method: 'post',
      data
    })
  },

  // 混合支付(余额+第三方)
  hybridPay(data) {
    return request({
      url: '/api/payment/hybrid',
      method: 'post',
      data
    })
  },

  // 查询支付状态
  getPaymentStatus(paymentId) {
    return request({
      url: `/api/payment/${paymentId}/status`,
      method: 'get'
    })
  },

  // 取消支付
  cancelPayment(paymentId) {
    return request({
      url: `/api/payment/${paymentId}/cancel`,
      method: 'put'
    })
  },

  // 申请退款
  requestRefund(data) {
    return request({
      url: '/api/payment/refund',
      method: 'post',
      data
    })
  },

  // 查询退款状态
  getRefundStatus(refundId) {
    return request({
      url: `/api/payment/refund/${refundId}/status`,
      method: 'get'
    })
  },

  // 获取支付方式列表
  getPaymentMethods() {
    return request({
      url: '/api/payment/methods',
      method: 'get'
    })
  },

  // 绑定银行卡
  bindBankCard(data) {
    return request({
      url: '/api/payment/bank-cards',
      method: 'post',
      data
    })
  },

  // 获取银行卡列表
  getBankCards() {
    return request({
      url: '/api/payment/bank-cards',
      method: 'get'
    })
  },

  // 删除银行卡
  deleteBankCard(cardId) {
    return request({
      url: `/api/payment/bank-cards/${cardId}`,
      method: 'delete'
    })
  },

  // 设置默认支付方式
  setDefaultPaymentMethod(data) {
    return request({
      url: '/api/payment/default-method',
      method: 'put',
      data
    })
  },

  // 获取支付记录
  getPaymentHistory(params = {}) {
    return request({
      url: '/api/payment/history',
      method: 'get',
      params
    })
  },

  // 获取退款记录
  getRefundHistory(params = {}) {
    return request({
      url: '/api/payment/refund-history',
      method: 'get',
      params
    })
  },

  // 验证支付密码
  verifyPaymentPassword(data) {
    return request({
      url: '/api/payment/verify-password',
      method: 'post',
      data
    })
  },

  // 设置支付密码
  setPaymentPassword(data) {
    return request({
      url: '/api/payment/set-password',
      method: 'post',
      data
    })
  },

  // 修改支付密码
  changePaymentPassword(data) {
    return request({
      url: '/api/payment/change-password',
      method: 'put',
      data
    })
  },

  // 忘记支付密码
  forgotPaymentPassword(data) {
    return request({
      url: '/api/payment/forgot-password',
      method: 'post',
      data
    })
  },

  // 获取支付限额信息
  getPaymentLimits() {
    return request({
      url: '/api/payment/limits',
      method: 'get'
    })
  },

  // 申请提升限额
  requestLimitIncrease(data) {
    return request({
      url: '/api/payment/request-limit-increase',
      method: 'post',
      data
    })
  },

  // 获取支付凭证
  getPaymentCertificate(paymentId) {
    return request({
      url: `/api/payment/${paymentId}/certificate`,
      method: 'get'
    })
  },

  // 获取账单
  getBill(params = {}) {
    return request({
      url: '/api/payment/bill',
      method: 'get',
      params
    })
  },

  // 导出账单
  exportBill(params = {}) {
    return request({
      url: '/api/payment/bill/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  }
} 