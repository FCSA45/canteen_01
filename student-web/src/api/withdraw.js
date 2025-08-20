import request from '@/utils/request'

/**
 * 提现功能相关API
 */

// 申请提现
export function applyWithdraw(data) {
  return request({
    url: '/student/api/withdraw/apply',
    method: 'post',
    data
  })
}

// 获取提现记录
export function getWithdrawHistory(params) {
  return request({
    url: '/student/api/withdraw/history',
    method: 'get',
    params
  })
}

// 获取提现详情
export function getWithdrawDetail(withdrawId) {
  return request({
    url: `/student/api/withdraw/${withdrawId}`,
    method: 'get'
  })
}

// 取消提现申请
export function cancelWithdraw(withdrawId, data) {
  return request({
    url: `/api/withdraw/${withdrawId}/cancel`,
    method: 'put',
    data
  })
}

// 获取提现配置
export function getWithdrawConfig() {
  return request({
    url: '/student/api/withdraw/config',
    method: 'get'
  })
}

// 计算提现手续�?
export function calculateWithdrawFee(amount) {
  return request({
    url: '/student/api/withdraw/calculate-fee',
    method: 'post',
    data: { amount }
  })
}

// 获取可提现金�?
export function getWithdrawableAmount() {
  return request({
    url: '/student/api/withdraw/withdrawable-amount',
    method: 'get'
  })
}

// 验证提现密码
export function verifyWithdrawPassword(password) {
  return request({
    url: '/student/api/withdraw/verify-password',
    method: 'post',
    data: { password }
  })
}

// 绑定提现银行�?
export function bindWithdrawCard(data) {
  return request({
    url: '/student/api/withdraw/bind-card',
    method: 'post',
    data
  })
}

// 获取提现银行卡列�?
export function getWithdrawCards() {
  return request({
    url: '/student/api/withdraw/cards',
    method: 'get'
  })
}

// 删除提现银行�?
export function deleteWithdrawCard(cardId) {
  return request({
    url: `/student/api/withdraw/cards/${cardId}`,
    method: 'delete'
  })
}

// 设置默认提现银行�?
export function setDefaultWithdrawCard(cardId) {
  return request({
    url: `/student/api/withdraw/cards/${cardId}/set-default`,
    method: 'put'
  })
}

// 获取提现统计信息
export function getWithdrawStats(params) {
  return request({
    url: '/student/api/withdraw/stats',
    method: 'get',
    params
  })
}

export default {
  applyWithdraw,
  getWithdrawHistory,
  getWithdrawDetail,
  cancelWithdraw,
  getWithdrawConfig,
  calculateWithdrawFee,
  getWithdrawableAmount,
  verifyWithdrawPassword,
  bindWithdrawCard,
  getWithdrawCards,
  deleteWithdrawCard,
  setDefaultWithdrawCard,
  getWithdrawStats
} 
