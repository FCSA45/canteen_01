import request from '@/utils/request'

export const floorAPI = {
  // 获取楼层列表 - 基于餐厅ID
  getList(params = {}) {
    const restaurantId = params.restaurant_id || params.restaurantId
    if (!restaurantId) {
      return Promise.reject('缺少餐厅ID参数')
    }
    return request({
      url: `/admin/restaurants/${restaurantId}/floors`,
      method: 'get',
      params
    })
  },

  // 根据餐厅ID获取楼层列表
  getByCanteen(restaurantId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors`,
      method: 'get'
    })
  },

  // 获取楼层详情
  getById(restaurantId, floorId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/${floorId}`,
      method: 'get'
    })
  },

  // 创建楼层
  create(restaurantId, data) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors`,
      method: 'post',
      data
    })
  },

  // 更新楼层
  update(restaurantId, floorId, data) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/${floorId}`,
      method: 'put',
      data
    })
  },

  // 删除楼层
  delete(restaurantId, floorId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/${floorId}`,
      method: 'delete'
    })
  },

  // 批量删除楼层
  batchDelete(restaurantId, ids) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/batch`,
      method: 'delete',
      data: { ids }
    })
  },

  // 获取楼层窗口列表 - 修正为实际可用的接口
  getFloorWindows(floorId) {
    return request({
      url: `/admin/floors/${floorId}/windows`,
      method: 'get'
    })
  },

  // 获取楼层窗口统计信息
  getFloorWindowStatistics(floorId) {
    return request({
      url: `/admin/floors/${floorId}/windows/statistics`,
      method: 'get'
    })
  },

  // 上传楼层布局图
  uploadLayout(restaurantId, floorId, file) {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/${floorId}/layout`,
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 更新楼层窗口位置
  updateWindowPositions(restaurantId, floorId, positions) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/${floorId}/window-positions`,
      method: 'put',
      data: { positions }
    })
  },

  // 获取楼层统计信息
  getStatistics(restaurantId, floorId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/${floorId}/statistics`,
      method: 'get'
    })
  },

  // 更新楼层状态
  updateStatus(restaurantId, floorId, data) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/${floorId}/status`,
      method: 'patch',
      data
    })
  },

  // 获取楼层容量统计
  getCapacity(restaurantId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/capacity`,
      method: 'get'
    })
  },

  // 获取楼层详情（包含窗口信息）
  getFloorDetails(restaurantId, floorId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/${floorId}/details`,
      method: 'get'
    })
  },

  // 获取餐厅已使用的楼层级别列表
  getUsedLevels(restaurantId) {
    return request({
      url: `/admin/restaurants/${restaurantId}/floors/used-levels`,
      method: 'get'
    })
  }
}

export default floorAPI 