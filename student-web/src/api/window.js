import request from '@/utils/request'

/**
 * 窗口信息相关API
 */

// 获取窗口列表
export function getWindowList(params) {
  return request({
    url: '/student/api/windows',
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

// 获取窗口菜品
export function getWindowDishes(windowId, params) {
  return request({
    url: `/student/api/windows/${windowId}/dishes`,
    method: 'get',
    params
  })
}

// 获取窗口状态
export function getWindowStatus(windowId) {
  return request({
    url: `/student/api/windows/${windowId}/is-open`,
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

// 获取窗口营业时间 - 使用窗口详情接口
export function getWindowHours(windowId) {
  return request({
    url: `/student/api/windows/${windowId}`,
    method: 'get'
  })
}

// 获取窗口评价
export function getWindowReviews(windowId, params) {
  return request({
    url: `/student/api/windows/${windowId}/reviews`,
    method: 'get',
    params
  })
}

// 获取推荐窗口
export function getRecommendedWindows(params) {
  return request({
    url: '/student/api/windows/recommended',
    method: 'get',
    params
  })
}

// 获取热门窗口
export function getPopularWindows(params) {
  return request({
    url: '/student/api/windows/popular',
    method: 'get',
    params
  })
}

// 根据楼层获取窗口
export function getWindowsByFloor(canteenId, floor) {
  return request({
    url: '/student/api/windows',
    method: 'get',
    params: {
      restaurantId: canteenId,
      floor
    }
  })
}

// 搜索窗口
export function searchWindows(params) {
  return request({
    url: '/student/api/windows/search',
    method: 'get',
    params
  })
}

export default {
  getWindowList,
  getWindowDetail,
  getWindowDishes,
  getWindowStatus,
  getWindowQueue,
  getWindowHours,
  getWindowReviews,
  getRecommendedWindows,
  getPopularWindows,
  getWindowsByFloor,
  searchWindows
} 