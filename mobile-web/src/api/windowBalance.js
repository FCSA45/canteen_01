import request from '@/utils/request'

/**
 * 窗口余额管理API
 */
export const windowBalanceAPI = {
  
  /**
   * 获取窗口余额统计信息
   * @param {number} windowId 窗口ID
   */
  getBalanceStats(windowId) {
    return request({
      url: `/api/mobile/windows/${windowId}/balance-stats`,
      method: 'get'
    })
  },

  /**
   * 获取窗口今日收入
   * @param {number} windowId 窗口ID
   */
  getTodayIncome(windowId) {
    return request({
      url: `/api/mobile/windows/${windowId}/today-income`,
      method: 'get'
    })
  },

  /**
   * 获取窗口本月收入
   * @param {number} windowId 窗口ID
   */
  getMonthIncome(windowId) {
    return request({
      url: `/api/mobile/windows/${windowId}/month-income`,
      method: 'get'
    })
  },

  /**
   * 获取窗口当前余额
   * @param {number} windowId 窗口ID
   */
  getBalance(windowId) {
    return request({
      url: `/api/mobile/windows/${windowId}/balance`,
      method: 'get'
    })
  },

  /**
   * 刷新窗口余额统计数据
   * @param {number} windowId 窗口ID
   */
  refreshBalanceStats(windowId) {
    return request({
      url: `/api/mobile/windows/${windowId}/balance-stats/refresh`,
      method: 'post'
    })
  },

  /**
   * 获取窗口收入趋势数据
   * @param {number} windowId 窗口ID
   * @param {number} days 统计天数，默认30天
   */
  getIncomeTrend(windowId, days = 30) {
    return request({
      url: `/api/mobile/windows/${windowId}/income-trend`,
      method: 'get',
      params: { days }
    })
  }
}

// 默认导出
export default windowBalanceAPI

// 具名导出常用方法
export const { 
  getBalanceStats, 
  getTodayIncome, 
  getMonthIncome, 
  getBalance, 
  refreshBalanceStats, 
  getIncomeTrend 
} = windowBalanceAPI 