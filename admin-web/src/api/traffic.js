import request from '@/utils/request'

// 客流量监控相关接口
export const trafficAPI = {
  // 获取实时客流数据
  getRealtime: (params) => {
    return request({
      url: '/admin/traffic/realtime',
      method: 'get',
      params
    })
  },

  // 获取历史客流量数据
  getHistory(params) {
    return request({
      url: '/admin/traffic/history',
      method: 'get',
      params
    })
  },

  // 获取客流预测
  getPrediction(params) {
    return request({
      url: '/admin/traffic/prediction',
      method: 'get',
      params
    })
  },

  // 获取高峰时段设置
  getPeakHours: (params) => {
    return request({
      url: '/admin/traffic/peak-hours',
      method: 'get',
      params
    })
  },

  // 更新高峰时段设置
  updatePeakHours(data) {
    return request({
      url: '/admin/traffic/peak-hours',
      method: 'put',
      data
    })
  },

  // 导出客流量数据
  export(params) {
    return request({
      url: '/admin/traffic/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 获取客流量统计概览
  getOverview(date) {
    return request({
      url: '/admin/traffic/overview',
      method: 'get',
      params: { date }
    })
  },

  // 获取餐厅客流量对比
  getCanteenComparison(params) {
    return request({
      url: '/admin/traffic/canteen-comparison',
      method: 'get',
      params
    })
  }
} 