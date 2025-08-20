import request from '@/utils/request'

/**
 * 食堂信息相关API
 */

// 获取食堂列表
export function getCanteenList(params) {
  return request({
    url: '/student/api/restaurants',
    method: 'get',
    params
  })
}

// 获取食堂详情
export function getCanteenDetail(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}`,
    method: 'get'
  })
}

// 获取食堂状态
export function getCanteenStatus(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}/status`,
    method: 'get'
  })
}

// 获取食堂营业时间
export function getCanteenHours(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}/business-hours`,
    method: 'get'
  })
}

// 获取食堂楼层信息
export function getCanteenFloors(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}/floors`,
    method: 'get'
  })
}

// 获取活跃楼层列表
export function getActiveFloors(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}/floors/active`,
    method: 'get'
  })
}

// 获取楼层详情
export function getFloorDetail(floorId) {
  return request({
    url: `/student/api/floors/${floorId}`,
    method: 'get'
  })
}

// 检查楼层营业状态
export function isFloorOpen(floorId) {
  return request({
    url: `/student/api/floors/${floorId}/is-open`,
    method: 'get'
  })
}

// 获取食堂窗口列表
export function getCanteenWindows(canteenId, params) {
  return request({
    url: `/student/api/restaurants/${canteenId}/windows`,
    method: 'get',
    params
  })
}

// 获取窗口详情
export function getWindowDetail(windowId) {
  return request({
    url: `/student/api/windows/${windowId}`,
    method: 'get'
  })
}

// 获取窗口状态
export function getWindowStatus(windowId) {
  return request({
    url: `/student/api/windows/${windowId}/status`,
    method: 'get'
  })
}

// 获取窗口排队信息
export function getWindowQueue(windowId) {
  return request({
    url: `/student/api/windows/${windowId}/queue`,
    method: 'get'
  })
}

// 获取食堂拥挤度
export function getCanteenCrowdLevel(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}/crowd-level`,
    method: 'get'
  })
}

// 获取附近食堂
export function getNearbyCanteens(params) {
  return request({
    url: '/student/api/restaurants/nearby',
    method: 'get',
    params
  })
}

// 搜索食堂
export function searchCanteens(params) {
  return request({
    url: '/student/api/restaurants/search',
    method: 'get',
    params
  })
}

// 获取热门食堂
export function getPopularCanteens(params) {
  return request({
    url: '/student/api/restaurants/popular',
    method: 'get',
    params
  })
}

// 收藏食堂
export function favoriteCanteen(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}/favorite`,
    method: 'post'
  })
}

// 取消收藏食堂
export function unfavoriteCanteen(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}/favorite`,
    method: 'delete'
  })
}

// 获取收藏的食堂
export function getFavoriteCanteens(params) {
  return request({
    url: '/student/api/restaurants/favorites',
    method: 'get',
    params
  })
}

// 获取食堂公告
export function getCanteenAnnouncements(canteenId, params) {
  return request({
    url: `/student/api/restaurants/${canteenId}/announcements`,
    method: 'get',
    params
  })
}

// 获取食堂评价
export function getCanteenReviews(canteenId, params) {
  return request({
    url: `/student/api/restaurants/${canteenId}/reviews`,
    method: 'get',
    params
  })
}

// 获取食堂统计信息
export function getCanteenStats(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}/stats`,
    method: 'get'
  })
}

// 获取食堂地图信息
export function getCanteenMap(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}/map`,
    method: 'get'
  })
}

// 获取食堂实时客流
export function getCanteenTraffic(canteenId) {
  return request({
    url: `/student/api/restaurants/${canteenId}/traffic`,
    method: 'get'
  })
}

// 预约取餐时间
export function reservePickupTime(data) {
  return request({
    url: '/student/api/restaurants/reserve-pickup',
    method: 'post',
    data
  })
}

// 检查餐厅是否营业
export function isRestaurantOpen(restaurantId) {
  return request({
    url: `/student/api/restaurants/${restaurantId}/is-open`,
    method: 'get'
  })
}

export default {
  getCanteenList,
  getCanteenDetail,
  getCanteenStatus,
  getCanteenHours,
  getCanteenFloors,
  getCanteenWindows,
  getWindowDetail,
  getWindowStatus,
  getWindowQueue,
  getCanteenCrowdLevel,
  getNearbyCanteens,
  searchCanteens,
  getPopularCanteens,
  favoriteCanteen,
  unfavoriteCanteen,
  getFavoriteCanteens,
  getCanteenAnnouncements,
  getCanteenReviews,
  getCanteenStats,
  getCanteenMap,
  getCanteenTraffic,
  reservePickupTime,
  isRestaurantOpen
} 
