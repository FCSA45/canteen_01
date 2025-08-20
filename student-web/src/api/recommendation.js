import request from '@/utils/request'

/**
 * 推荐系统相关API
 */

// 获取个性化推荐
export function getPersonalizedRecommendations(params) {
  return request({
    url: '/student/api/recommendations/personalized',
    method: 'get',
    params
  })
}

// 获取热门推荐
export function getPopularRecommendations(params) {
  return request({
    url: '/student/api/recommendations/popular',
    method: 'get',
    params
  })
}

// 获取基于历史的推�?
export function getHistoryBasedRecommendations(params) {
  return request({
    url: '/student/api/recommendations/history-based',
    method: 'get',
    params
  })
}

// 获取协同过滤推荐
export function getCollaborativeRecommendations(params) {
  return request({
    url: '/student/api/recommendations/collaborative',
    method: 'get',
    params
  })
}

// 获取相似用户推荐
export function getSimilarUserRecommendations(params) {
  return request({
    url: '/student/api/recommendations/similar-users',
    method: 'get',
    params
  })
}

// 获取时段推荐
export function getTimeBasedRecommendations(params) {
  return request({
    url: '/student/api/recommendations/time-based',
    method: 'get',
    params
  })
}

// 获取营养均衡推荐
export function getNutritionRecommendations(params) {
  return request({
    url: '/student/api/recommendations/nutrition',
    method: 'get',
    params
  })
}

// 获取价格优惠推荐
export function getDiscountRecommendations(params) {
  return request({
    url: '/student/api/recommendations/discount',
    method: 'get',
    params
  })
}

// 上报用户行为
export function reportUserBehavior(data) {
  return request({
    url: '/student/api/recommendations/behavior',
    method: 'post',
    data
  })
}

// 反馈推荐结果
export function feedbackRecommendation(data) {
  return request({
    url: '/student/api/recommendations/feedback',
    method: 'post',
    data
  })
}

// 获取推荐解释
export function getRecommendationExplanation(recommendationId) {
  return request({
    url: `/student/api/recommendations/${recommendationId}/explanation`,
    method: 'get'
  })
}

// 刷新推荐
export function refreshRecommendations(data) {
  return request({
    url: '/student/api/recommendations/refresh',
    method: 'post',
    data
  })
}

export default {
  getPersonalizedRecommendations,
  getPopularRecommendations,
  getHistoryBasedRecommendations,
  getCollaborativeRecommendations,
  getSimilarUserRecommendations,
  getTimeBasedRecommendations,
  getNutritionRecommendations,
  getDiscountRecommendations,
  reportUserBehavior,
  feedbackRecommendation,
  getRecommendationExplanation,
  refreshRecommendations
} 
