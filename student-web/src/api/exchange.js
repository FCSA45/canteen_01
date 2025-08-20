import request from '@/utils/request'

/**
 * 积分兑换相关API
 */

// 获取兑换物品列表
export function getExchangeItems(params = {}) {
  return request({
    url: '/student/api/points/exchange/items',
    method: 'get',
    params: {
      category: 'all',
      orderBy: 'sort',
      page: 1,
      size: 20,
      ...params
    }
  })
}

// 获取兑换物品分类
export function getExchangeCategories() {
  return request({
    url: '/student/api/points/exchange/categories',
    method: 'get'
  })
}

// 获取物品详情
export function getExchangeItemDetail(itemId) {
  return request({
    url: `/student/api/points/exchange/item/${itemId}`,
    method: 'get'
  })
}

// 获取可用兑换地点列表
export function getAvailableExchangeLocations() {
  return request({
    url: '/student/api/points/exchange/locations',
    method: 'get'
  })
}

// 根据物品ID获取可用兑换地点
export function getLocationsByItemId(itemId) {
  return request({
    url: `/student/api/points/exchange/item/${itemId}/locations`,
    method: 'get'
  })
}

// 兑换物品（不选择地点，使用默认地点）
export function redeemItem(data) {
  return request({
    url: '/student/api/points/exchange/redeem',
    method: 'post',
    data
  })
}

// 兑换物品（选择地点）
export function redeemItemWithLocation(data) {
  return request({
    url: '/student/api/points/exchange/redeem-with-location',
    method: 'post',
    data
  })
}

// 获取兑换记录
export function getExchangeRecords(params = {}) {
  return request({
    url: '/student/api/points/exchange/records',
    method: 'get',
    params: {
      page: 1,
      size: 20,
      ...params
    }
  })
}

// 获取兑换码详情
export function getExchangeCodeDetail(exchangeCode) {
  return request({
    url: `/student/api/points/exchange/code/${exchangeCode}`,
    method: 'get'
  })
}

// 取消兑换
export function cancelExchange(recordId) {
  return request({
    url: `/student/api/points/exchange/cancel/${recordId}`,
    method: 'post'
  })
}

// 获取兑换统计
export function getExchangeStats() {
  return request({
    url: '/student/api/points/exchange/stats',
    method: 'get'
  })
}

export default {
  getExchangeItems,
  getExchangeCategories,
  getExchangeItemDetail,
  getAvailableExchangeLocations,
  getLocationsByItemId,
  redeemItem,
  redeemItemWithLocation,
  getExchangeRecords,
  getExchangeCodeDetail,
  cancelExchange,
  getExchangeStats
} 