import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

/**
 * 窗口收入相关API
 */

// 获取当前用户的窗口ID
const getCurrentWindowId = () => {
  const userStore = useUserStore()
  const windowId = userStore.userInfo?.windowId
  
  if (!windowId) {
    console.warn('当前用户未分配窗口ID')
    throw new Error('当前用户未分配窗口，无法获取收入数据')
  }
  
  return windowId
}

/**
 * 获取窗口今日收入
 */
export function getTodayIncome() {
  return request({
    url: '/api/mobile/window-balance-stat/today-income',
    method: 'get',
    params: { windowId: getCurrentWindowId() }
  })
}

/**
 * 获取窗口本月收入
 */
export function getMonthIncome() {
  return request({
    url: '/api/mobile/window-balance-stat/month-income',
    method: 'get',
    params: { windowId: getCurrentWindowId() }
  })
}

/**
 * 获取窗口收入趋势
 * @param {number} days 天数
 */
export function getIncomeTrend(days = 30) {
  return request({
    url: '/api/mobile/window-balance-stat/income-trend',
    method: 'get',
    params: { 
      windowId: getCurrentWindowId(),
      days
    }
  })
}

/**
 * 获取窗口余额统计信息
 */
export function getBalanceStats() {
  return request({
    url: '/api/mobile/window-balance-stat/stats',
    method: 'get',
    params: { windowId: getCurrentWindowId() }
  })
}

/**
 * 获取窗口每日收入详情
 * @param {string} date 日期，格式：YYYY-MM-DD，不传则获取今日数据
 */
export function getDailyIncome(date) {
  return request({
    url: '/api/mobile/window-daily-income/daily',
    method: 'get',
    params: { 
      windowId: getCurrentWindowId(),
      date
    }
  })
}

/**
 * 获取窗口某日期范围的每日收入列表
 * @param {string} startDate 开始日期，格式：YYYY-MM-DD
 * @param {string} endDate 结束日期，格式：YYYY-MM-DD
 */
export function getIncomeRange(startDate, endDate) {
  return request({
    url: '/api/mobile/window-daily-income/range',
    method: 'get',
    params: { 
      windowId: getCurrentWindowId(),
      startDate,
      endDate
    }
  })
}

/**
 * 获取窗口当月收入总和
 */
export function getCurrentMonthIncome() {
  return request({
    url: '/api/mobile/window-daily-income/current-month',
    method: 'get',
    params: { windowId: getCurrentWindowId() }
  })
}

/**
 * 获取窗口指定月份的收入总和
 * @param {number} year 年份
 * @param {number} month 月份
 */
export function getMonthlyIncome(year, month) {
  return request({
    url: '/api/mobile/window-daily-income/monthly',
    method: 'get',
    params: { 
      windowId: getCurrentWindowId(),
      year,
      month
    }
  })
}

/**
 * 获取窗口某日期范围的收入汇总统计
 * @param {string} startDate 开始日期，格式：YYYY-MM-DD
 * @param {string} endDate 结束日期，格式：YYYY-MM-DD
 */
export function getIncomeSummary(startDate, endDate) {
  return request({
    url: '/api/mobile/window-daily-income/summary',
    method: 'get',
    params: { 
      windowId: getCurrentWindowId(),
      startDate,
      endDate
    }
  })
}

/**
 * 手动同步收入数据
 * @param {string} date 日期，格式：YYYY-MM-DD，不传则同步昨日数据
 */
export function syncDailyIncome(date) {
  return request({
    url: '/api/mobile/window-daily-income/sync',
    method: 'post',
    params: { date }
  })
}

export default {
  getTodayIncome,
  getMonthIncome,
  getIncomeTrend,
  getBalanceStats,
  getDailyIncome,
  getIncomeRange,
  getCurrentMonthIncome,
  getMonthlyIncome,
  getIncomeSummary,
  syncDailyIncome
} 