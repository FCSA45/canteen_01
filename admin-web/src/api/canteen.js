import request from '@/utils/request'

// 餐厅管理相关接口（基于RestaurantController）
export const canteenAPI = {
  // 获取餐厅列表 - 使用RestaurantController
  getList(params = {}) {
    return request({
      url: '/admin/restaurants',
      method: 'get',
      params: {
        keyword: params.name || params.keyword,
        status: params.status
      }
    })
  },

  // 获取餐厅列表 - MenusController兼容性API（如果需要）
  getCanteens(params = {}) {
    return request({
      url: '/admin/menus/getCanteens',
      method: 'get',
      params
    })
  },
  
  // 获取餐厅详情 - 使用RestaurantController
  getDetail(id) {
    return request({
      url: `/admin/restaurants/${id}`,
      method: 'get'
    })
  },

  // 获取餐厅详情 - MenusController兼容性API（如果需要）
  getCanteenDetail(id) {
    return request({
      url: `/admin/menus/getCanteenDetail`,
      method: 'get',
      params: { id }
    })
  },

  // 创建餐厅
  create(data) {
    return request({
      url: '/admin/restaurants',
      method: 'post',
      data
    })
  },

  // 更新餐厅
  update(id, data) {
    return request({
      url: `/admin/restaurants/${id}`,
      method: 'put',
      data
    })
  },

  // 删除餐厅
  delete(id) {
    return request({
      url: `/admin/restaurants/${id}`,
      method: 'delete'
    })
  },

  // 更新餐厅状态
  updateStatus(id, status) {
    return request({
      url: `/admin/restaurants/${id}/status`,
      method: 'put',
      data: { status }
    })
  },

  // 获取餐厅统计信息
  getStatistics(params = {}) {
    return request({
      url: '/admin/restaurants/statistics',
      method: 'get',
      params
    })
  },

  // 导出餐厅数据（如果RestaurantController中有此功能）
  export(params = {}) {
    return request({
      url: '/admin/restaurants/export',
      method: 'get',
      params
    })
  }
} 