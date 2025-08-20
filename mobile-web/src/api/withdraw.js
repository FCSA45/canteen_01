import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

/**
 * 提现相关API
 */

// 获取当前用户的窗口ID
const getCurrentWindowId = () => {
  const userStore = useUserStore()
  const windowId = userStore.userInfo?.windowId
  
  if (!windowId) {
    console.warn('当前用户未分配窗口ID')
    throw new Error('当前用户未分配窗口，无法进行提现操作')
  }
  
  return windowId
}

// 获取提现信息概况
export function getWithdrawInfo() {
  return request({
    url: '/api/mobile/window-withdraw/info',
    method: 'get',
    params: { windowId: getCurrentWindowId() }
  })
}

// 申请提现
export function applyWithdraw(data) {
  return request({
    url: '/api/mobile/window-withdraw/apply',
    method: 'post',
    data: {
      ...data,
      windowId: getCurrentWindowId() // 确保窗口ID包含在申请数据中
    }
  })
}

// 获取提现记录
export function getWithdrawHistory(params) {
  return request({
    url: '/api/mobile/window-withdraw/records',
    method: 'get',
    params: {
      windowId: getCurrentWindowId(),
      ...params
    }
  })
}

// 获取最近提现记录
export function getRecentWithdrawRecords(limit = 5) {
  return request({
    url: '/api/mobile/window-withdraw/recent',
    method: 'get',
    params: { 
      windowId: getCurrentWindowId(),
      limit 
    }
  })
}

// 取消提现申请
export function cancelWithdraw(withdrawId) {
  return request({
    url: `/api/mobile/window-withdraw/cancel/${withdrawId}`,
    method: 'put'
  })
}

// 获取剩余提现次数
export function getRemainingWithdrawCount() {
  return request({
    url: '/api/mobile/window-withdraw/remaining-count',
    method: 'get',
    params: { windowId: getCurrentWindowId() }
  })
}

// 获取今日提现金额
export function getTodayWithdrawAmount() {
  return request({
    url: '/api/mobile/window-withdraw/today-amount',
    method: 'get',
    params: { windowId: getCurrentWindowId() }
  })
}

// 获取窗口银行卡列表
export function getWindowBankCards() {
  return request({
    url: '/api/mobile/window-bank-card/list',
    method: 'get',
    params: { windowId: getCurrentWindowId() }
  })
}

// 添加银行卡
export function addBankCard(data) {
  return request({
    url: '/api/mobile/window-bank-card/add-bank',
    method: 'post',
    data: {
      ...data,
      windowId: getCurrentWindowId() // 确保窗口ID包含在数据中
    }
  })
}

// 添加支付宝账户
export function addAlipayAccount(data) {
  return request({
    url: '/api/mobile/window-bank-card/add-alipay',
    method: 'post',
    params: {
      ...data,
      windowId: getCurrentWindowId()
    }
  })
}

// 添加微信账户
export function addWechatAccount(data) {
  return request({
    url: '/api/mobile/window-bank-card/add-wechat',
    method: 'post',
    params: {
      ...data,
      windowId: getCurrentWindowId()
    }
  })
}

// 设置默认银行卡
export function setDefaultBankCard(cardId) {
  return request({
    url: `/api/mobile/window-bank-card/set-default/${cardId}`,
    method: 'put'
  })
}

// 删除银行卡
export function deleteBankCard(cardId) {
  return request({
    url: `/api/mobile/window-bank-card/delete/${cardId}`,
    method: 'delete'
  })
}

export default {
  getWithdrawInfo,
  applyWithdraw,
  getWithdrawHistory,
  getRecentWithdrawRecords,
  cancelWithdraw,
  getRemainingWithdrawCount,
  getTodayWithdrawAmount,
  getWindowBankCards,
  addBankCard,
  addAlipayAccount,
  addWechatAccount,
  setDefaultBankCard,
  deleteBankCard
} 