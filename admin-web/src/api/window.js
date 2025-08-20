import request from '@/utils/request'

// 窗口管理相关接口
export const windowAPI = {
  // 获取窗口列表 - 需要提供restaurantId
  getList(params = {}) {
    const restaurantId = params.restaurant_id || params.restaurantId
    if (!restaurantId) {
      return Promise.reject('缺少餐厅ID参数')
    }
    return request({
      url: `/admin/restaurants/${restaurantId}/windows`,
      method: 'get',
      params
    })
  },

  // 获取所有窗口列表（无需餐厅ID，兼容前端调用）
  getWindowList(params = {}) {
    return request({
      url: '/admin/windows',
      method: 'get',
      params
    })
  },

  // 根据楼层获取窗口列表
  getByFloor(floorId) {
    return request({
      url: `/admin/floors/${floorId}/windows`,
      method: 'get'
    })
  },
  
  // 根据餐厅ID获取窗口列表
  getByRestaurant(restaurantId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows`,
      method: 'get'
    })
  },

  // 获取窗口详情
  getDetail(restaurantId, windowId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/${windowId}`,
      method: 'get'
    })
  },

  // 创建窗口
  create(restaurantId, data) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows`,
      method: 'post',
      data
    })
  },

  // 更新窗口
  update(restaurantId, windowId, data) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/${windowId}`,
      method: 'put',
      data
    })
  },

  // 删除窗口
  delete(restaurantId, windowId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/${windowId}`,
      method: 'delete'
    })
  },

  // 获取窗口统计数据
  getStatistics(restaurantId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/statistics`,
      method: 'get'
    })
  },

  // 更新窗口状态
  updateStatus(restaurantId, windowId, data) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/${windowId}/status`,
      method: 'patch',
      data
    })
  },

  // 获取窗口营业时间
  getBusinessHours(restaurantId, windowId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/${windowId}`,
      method: 'get'
    })
  },

  // 更新窗口营业时间
  updateBusinessHours(restaurantId, windowId, data) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/${windowId}`,
      method: 'put',
      data
    })
  },

  // 获取窗口容量统计
  getCapacity(restaurantId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/capacity`,
      method: 'get'
    })
  },

  // 更新排队信息
  updateQueue(restaurantId, windowId, data) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/${windowId}/queue`,
      method: 'patch',
      data
    })
  },

  // 获取活跃窗口
  getActiveWindows(restaurantId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/active`,
      method: 'get'
    })
  },

  // 获取窗口员工
  getWindowStaff(restaurantId, windowId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/${windowId}/staff`,
      method: 'get'
    })
  },

  // 分配员工到窗口
  assignStaff(restaurantId, windowId, staffId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/${windowId}/staff/${staffId}`,
      method: 'post'
    })
  },

  // 从窗口移除员工
  unassignStaff(restaurantId, windowId, staffId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/${windowId}/staff/${staffId}`,
      method: 'delete'
    })
  },

  // 导出窗口数据
  exportData(restaurantId, params = {}) {
    return request({
      url: `/admin/restaurants/${restaurantId}/windows/export`,
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 获取窗口的菜品 - 这个API需要在MenusController中实现
  getDishes(windowId) {
    return request({
      url: `/admin/menus/windows/${windowId}/dishes`,
      method: 'get'
    })
  }
} 