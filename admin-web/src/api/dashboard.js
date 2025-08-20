import request from '@/utils/request'

// 仪表盘相关接口
export const dashboardAPI = {
  // 获取总览数据
  getOverview(params) {
    return request({
      url: '/admin/dashboard/overview',
      method: 'get',
      params
    })
  },



  // 获取窗口排行
  getTopWindows(params) {
    return request({
      url: '/admin/dashboard/top-windows',
      method: 'get',
      params
    })
  },

  // 获取实时数据
  getRealtime() {
    return request({
      url: '/admin/dashboard/realtime',
      method: 'get'
    })
  },

  // 获取营业额趋势数据
  getRevenueTrend(params) {
    return request({
      url: '/admin/dashboard/revenue-trend',
      method: 'get',
      params
    })
  },

  // 获取餐厅统计数据
  getCanteenStats(params) {
    return request({
      url: '/admin/dashboard/canteen-stats',
      method: 'get',
      params
    })
  },

  // 获取库存总览数据
  getInventoryOverview(params) {
    return request({
      url: '/admin/dashboard/inventory-overview',
      method: 'get',
      params
    })
  },

  // 获取库存预警信息
  getInventoryAlerts(params) {
    return request({
      url: '/admin/dashboard/inventory-alerts',
      method: 'get',
      params
    })
  },

  // 获取层级数据
  getHierarchy: (params = {}) => {
    return request({
      url: '/admin/dashboard/hierarchy',
      method: 'get',
      params
    })
  },

  // 获取监控图表数据
  getMonitorCharts: (params = {}) => {
    return request({
      url: '/admin/dashboard/monitor-charts',
      method: 'get',
      params
    })
  }
} 