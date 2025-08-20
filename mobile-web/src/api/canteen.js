import request from '@/utils/request'

// 食堂信息相关接口
export const canteenAPI = {
  // 获取食堂列表
  getList(params = {}) {
    return request({
      url: '/api/mobile/restaurants',
      method: 'get',
      params
    })
  },

  // 获取食堂详情
  getDetail(id) {
    return request({
      url: `/api/mobile/restaurants/${id}`,
      method: 'get'
    })
  },

  // 获取食堂餐厅列表
  getRestaurants(canteenId, params = {}) {
    return request({
      url: `/api/mobile/restaurants/${canteenId}/restaurants`,
      method: 'get',
      params
    })
  },

  // 获取餐厅详情
  getRestaurantDetail(restaurantId) {
    return request({
      url: `/api/mobile/restaurants/${restaurantId}`,
      method: 'get'
    })
  },

  // 获取餐厅楼层列表
  getRestaurantFloors(restaurantId) {
    return request({
      url: `/api/mobile/restaurants/${restaurantId}/floors`,
      method: 'get'
    })
  },

  // 获取餐厅窗口列表
  getWindows(restaurantId, params = {}) {
    return request({
      url: `/api/mobile/restaurants/${restaurantId}/windows`,
      method: 'get',
      params
    })
  },

  // 获取窗口详情
  getWindowDetail(windowId) {
    return request({
      url: `/api/mobile/windows/${windowId}`,
      method: 'get'
    })
  },

  // 获取窗口菜品列表
  getWindowDishes(windowId, params = {}) {
    return request({
      url: `/api/mobile/windows/${windowId}/dishes`,
      method: 'get',
      params
    })
  },

  // 获取窗口营业状态
  getWindowStatus(windowId) {
    return request({
      url: `/api/mobile/windows/${windowId}/status`,
      method: 'get'
    })
  },

  // 获取窗口排队信息
  getWindowQueue(windowId) {
    return request({
      url: `/api/mobile/windows/${windowId}/queue`,
      method: 'get'
    })
  },

  // 获取食堂公告
  getAnnouncements(canteenId, params = {}) {
    return request({
      url: `/api/mobile/restaurants/${canteenId}/announcements`,
      method: 'get',
      params
    })
  },

  // 获取食堂营业时间
  getBusinessHours(canteenId) {
    return request({
      url: `/api/mobile/restaurants/${canteenId}/business-hours`,
      method: 'get'
    })
  },

  // 获取热门食堂
  getPopularCanteens(params = {}) {
    return request({
      url: '/api/mobile/restaurants/popular',
      method: 'get',
      params
    })
  },

  // 获取附近食堂
  getNearbyCanteens(params = {}) {
    return request({
      url: '/api/mobile/restaurants/nearby',
      method: 'get',
      params
    })
  },

  // 搜索食堂
  searchCanteens(params) {
    return request({
      url: '/api/mobile/restaurants/search',
      method: 'get',
      params
    })
  },

  // 获取食堂评价
  getCanteenReviews(canteenId, params = {}) {
    return request({
      url: `/api/mobile/restaurants/${canteenId}/reviews`,
      method: 'get',
      params
    })
  },

  // 获取食堂统计信息
  getCanteenStats(canteenId, params = {}) {
    return request({
      url: `/api/mobile/restaurants/${canteenId}/stats`,
      method: 'get',
      params
    })
  },

  // 获取食堂客流量
  getCanteenTraffic(canteenId, params = {}) {
    return request({
      url: `/api/mobile/restaurants/${canteenId}/traffic`,
      method: 'get',
      params
    })
  },

  // 获取食堂地图信息
  getCanteenMap(canteenId) {
    return request({
      url: `/api/mobile/restaurants/${canteenId}/map`,
      method: 'get'
    })
  },

  // 收藏食堂
  favoriteCanteen(canteenId) {
    return request({
      url: `/api/mobile/restaurants/${canteenId}/favorite`,
      method: 'post'
    })
  },

  // 取消收藏食堂
  unfavoriteCanteen(canteenId) {
    return request({
      url: `/api/mobile/restaurants/${canteenId}/favorite`,
      method: 'delete'
    })
  },

  // 获取收藏的食堂列表
  getFavoriteCanteens(params = {}) {
    return request({
      url: '/api/mobile/user/favorite-canteens',
      method: 'get',
      params
    })
  }
} 