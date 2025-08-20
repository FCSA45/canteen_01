import request from '@/utils/request'

/**
 * 统计数据相关API
 */

// 获取首页统计数据
export function getHomeStats() {
  return request({
    url: '/api/statistics/home',
    method: 'get'
  })
}

// 获取用户个人统计
export function getUserStats(params) {
  return request({
    url: '/api/statistics/user',
    method: 'get',
    params
  })
}

// 获取订单统计
export function getOrderStats(params) {
  return request({
    url: '/api/statistics/orders',
    method: 'get',
    params
  })
}

// 获取消费统计
export function getConsumptionStats(params) {
  return request({
    url: '/api/statistics/consumption',
    method: 'get',
    params
  })
}

// 获取食堂统计
export function getCanteenStats(params) {
  return request({
    url: '/api/statistics/canteens',
    method: 'get',
    params
  })
}

// 获取菜品统计
export function getDishStats(params) {
  return request({
    url: '/api/statistics/dishes',
    method: 'get',
    params
  })
}

// 获取热门菜品排行
export function getPopularDishes(params) {
  return request({
    url: '/api/statistics/popular-dishes',
    method: 'get',
    params
  })
}

// 获取热门食堂排行
export function getPopularCanteens(params) {
  return request({
    url: '/api/statistics/popular-canteens',
    method: 'get',
    params
  })
}

// 获取用户排行榜
export function getUserRankings(params) {
  return request({
    url: '/api/statistics/user-rankings',
    method: 'get',
    params
  })
}

// 获取营养摄入统计
export function getNutritionStats(params) {
  return request({
    url: '/api/statistics/nutrition',
    method: 'get',
    params
  })
}

// 获取时间分布统计
export function getTimeDistribution(params) {
  return request({
    url: '/api/statistics/time-distribution',
    method: 'get',
    params
  })
}

// 获取支付统计
export function getPaymentStats(params) {
  return request({
    url: '/api/statistics/payment',
    method: 'get',
    params
  })
}

// 获取口味偏好分析
export function getTastePreference() {
  return request({
    url: '/api/statistics/taste-preference',
    method: 'get'
  })
}

// 获取评价统计
export function getReviewStats(params) {
  return request({
    url: '/api/statistics/reviews',
    method: 'get',
    params
  })
}

// 获取活跃度统计
export function getActivityStats(params) {
  return request({
    url: '/api/statistics/activity',
    method: 'get',
    params
  })
}

// 获取碳足迹统计
export function getCarbonFootprint(params) {
  return request({
    url: '/api/statistics/carbon-footprint',
    method: 'get',
    params
  })
}

// 获取年度报告
export function getAnnualReport(year) {
  return request({
    url: '/api/statistics/annual-report',
    method: 'get',
    params: { year }
  })
}

// 获取月度报告
export function getMonthlyReport(year, month) {
  return request({
    url: '/api/statistics/monthly-report',
    method: 'get',
    params: { year, month }
  })
}

// 导出统计数据
export function exportStats(params) {
  return request({
    url: '/api/statistics/export',
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}

// ========== 窗口管理员专用统计API ==========

// 获取窗口营业统计
export function getWindowStats(windowId, params) {
  return request({
    url: `/api/admin/windows/${windowId}/statistics`,
    method: 'get',
    params
  })
}

// 获取窗口日统计数据
export function getWindowDailyStats(windowId, date) {
  return request({
    url: `/api/admin/windows/${windowId}/statistics/daily`,
    method: 'get',
    params: { date }
  })
}

// 获取窗口周期统计数据
export function getWindowPeriodStats(windowId, params) {
  return request({
    url: `/api/admin/windows/${windowId}/statistics/period`,
    method: 'get',
    params
  })
}

// 获取窗口菜品销量统计
export function getWindowDishSales(windowId, params) {
  return request({
    url: `/api/admin/windows/${windowId}/statistics/dish-sales`,
    method: 'get',
    params
  })
}

// 获取窗口订单分析
export function getWindowOrderAnalysis(windowId, params) {
  return request({
    url: `/api/admin/windows/${windowId}/statistics/order-analysis`,
    method: 'get',
    params
  })
}

// 获取窗口客流量分析
export function getWindowTrafficAnalysis(windowId, params) {
  return request({
    url: `/api/admin/windows/${windowId}/statistics/traffic`,
    method: 'get',
    params
  })
}

// 获取窗口业务洞察
export function getWindowBusinessInsights(windowId, params) {
  return request({
    url: `/api/admin/windows/${windowId}/statistics/insights`,
    method: 'get',
    params
  })
}

export default {
  getHomeStats,
  getUserStats,
  getOrderStats,
  getConsumptionStats,
  getCanteenStats,
  getDishStats,
  getPopularDishes,
  getPopularCanteens,
  getUserRankings,
  getNutritionStats,
  getTimeDistribution,
  getPaymentStats,
  getTastePreference,
  getReviewStats,
  getActivityStats,
  getCarbonFootprint,
  getAnnualReport,
  getMonthlyReport,
  exportStats,
  // 窗口管理员统计API
  getWindowStats,
  getWindowDailyStats,
  getWindowPeriodStats,
  getWindowDishSales,
  getWindowOrderAnalysis,
  getWindowTrafficAnalysis,
  getWindowBusinessInsights
} 