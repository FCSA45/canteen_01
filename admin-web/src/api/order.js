import request from '@/utils/request'

// 订单管理相关接口
export const orderAPI = {
  // 获取订单列表
  getList(params) {
    return request({
      url: '/admin/orders',
      method: 'get',
      params
    })
  },

  // 获取订单统计数据
  getStatistics(params) {
    return request({
      url: '/admin/orders/statistics',
      method: 'get',
      params
    })
  },

  // 获取订单详情
  getDetail(id) {
    return request({
      url: `/admin/orders/${id}`,
      method: 'get'
    })
  },

  // 更新订单状态
  updateStatus(id, status, remark) {
    return request({
      url: `/admin/orders/${id}/status`,
      method: 'put',
      data: { status, remark }
    })
  },

  // 取消订单
  cancel(id, data) {
    return request({
      url: `/admin/orders/${id}/cancel`,
      method: 'put',
      data
    })
  },

  // 导出订单数据
  export(params) {
    return request({
      url: '/admin/orders/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 批量更新订单状态
  batchUpdateStatus(ids, status, remark) {
    return request({
      url: '/admin/orders/batch-status',
      method: 'put',
      data: { ids, status, remark }
    })
  },

  // 获取订单备注
  getNotes(id) {
    return request({
      url: `/admin/orders/${id}/notes`,
      method: 'get'
    })
  },

  // 添加订单备注
  addNote(id, note, type) {
    return request({
      url: `/admin/orders/${id}/notes`,
      method: 'post',
      data: { note, type }
    })
  },
  
  // 获取统计指标
  getDashboardStats() {
    return request({
      url: '/admin/orders/dashboard-stats',
      method: 'get'
    })
  },

  // 获取订单趋势数据
  getTrendData(params) {
    return request({
      url: '/admin/orders/trends',
      method: 'get',
      params
    })
  },

  // 获取热门菜品
  getHotDishes(params) {
    return request({
      url: '/admin/orders/hot-dishes',
      method: 'get',
      params
    })
  },

  // 发送催单提醒
  sendReminder(id) {
    return request({
      url: `/admin/orders/${id}/remind`,
      method: 'post'
    })
  },

  // 处理退款
  refundOrder(id, data) {
    return request({
      url: `/admin/orders/${id}/refund`,
      method: 'post',
      data
    })
  },

  // 打印订单
  printOrder(id) {
    return request({
      url: `/admin/orders/${id}/print`,
      method: 'get',
      responseType: 'blob'
    })
  },

  // 批量导出选中订单
  batchExport(ids) {
    return request({
      url: '/admin/orders/batch-export',
      method: 'post',
      data: ids,
      responseType: 'blob'
    })
  },

  // 获取分时段订单数据
  getHourlyStats(params) {
    return request({
      url: '/admin/orders/hourly-stats',
      method: 'get',
      params
    })
  }
} 