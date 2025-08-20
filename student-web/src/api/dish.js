import request from '@/utils/request'

/**
 * 菜品管理相关API
 */

// 获取菜品列表
export function getDishList(params) {
  return request({
    url: '/student/api/dishes',
    method: 'get',
    params
  })
}

// 获取菜品详情
export function getDishDetail(dishId) {
  return request({
    url: `/student/api/dishes/${dishId}`,
    method: 'get'
  })
}

// 搜索菜品
export function searchDishes(params) {
  return request({
    url: '/student/api/dishes/search',
    method: 'get',
    params
  })
}

// 获取菜品分类
export function getDishCategories(params) {
  return request({
    url: '/student/api/dishes/categories',
    method: 'get',
    params
  })
}

// 根据分类获取菜品
export function getDishsByCategory(categoryId, params) {
  return request({
    url: `/student/api/dishes/categories/${categoryId}`,
    method: 'get',
    params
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

// 获取热门菜品
export function getPopularDishes(params) {
  return request({
    url: '/student/api/dishes/popular',
    method: 'get',
    params
  })
}

// 获取推荐菜品
export function getRecommendedDishes(params) {
  return request({
    url: '/student/api/dishes/recommended',
    method: 'get',
    params
  })
}

// 获取新品菜品
export function getNewDishes(params) {
  return request({
    url: '/student/api/dishes/new',
    method: 'get',
    params
  })
}

// 获取特价菜品
export function getDiscountDishes(params) {
  return request({
    url: '/student/api/dishes/discount',
    method: 'get',
    params
  })
}

// 获取菜品营养信息
export function getDishNutrition(dishId) {
  return request({
    url: `/student/api/dishes/${dishId}/nutrition`,
    method: 'get'
  })
}

// 获取菜品评价
export function getDishReviews(dishId, params) {
  return request({
    url: `/student/api/dishes/${dishId}/reviews`,
    method: 'get',
    params
  })
}

// 收藏菜品
export function favoriteDish(dishId) {
  return request({
    url: `/student/api/dishes/${dishId}/favorite`,
    method: 'post'
  })
}

// 取消收藏菜品
export function unfavoriteDish(dishId) {
  return request({
    url: `/student/api/dishes/${dishId}/favorite`,
    method: 'delete'
  })
}

// 获取收藏的菜品
export function getFavoriteDishes(params) {
  return request({
    url: '/student/api/user-info/favorite-dishes',
    method: 'get',
    params
  })
}

// 获取浏览历史
export function getBrowseHistory(params) {
  return request({
    url: '/student/api/user-info/browse-history',
    method: 'get',
    params
  })
}

// 添加浏览记录
export function addBrowseHistory(dishId) {
  return request({
    url: '/student/api/user-info/browse-history',
    method: 'post',
    data: { dish_id: dishId }
  })
}

// 获取相似菜品
export function getSimilarDishes(dishId, params) {
  return request({
    url: `/student/api/dishes/${dishId}/similar`,
    method: 'get',
    params
  })
}

// 获取菜品库存
export function getDishStock(dishId) {
  return request({
    url: `/student/api/dishes/${dishId}/stock`,
    method: 'get'
  })
}

// 获取菜品销量
export function getDishSales(dishId) {
  return request({
    url: `/student/api/dishes/${dishId}/sales`,
    method: 'get'
  })
}

// 报告菜品问题
export function reportDishIssue(dishId, data) {
  return request({
    url: `/student/api/dishes/${dishId}/report`,
    method: 'post',
    data
  })
}

// 获取个性化推荐
export function getPersonalizedDishes(params) {
  return request({
    url: '/student/api/dishes/personalized',
    method: 'get',
    params
  })
}

// 添加评价菜品功能
export function rateDish(dishId, data) {
  return request({
    url: `/student/api/dishes/${dishId}/reviews`,
    method: 'post',
    data
  })
}

// 检查菜品是否已收藏
export function checkDishFavorite(dishId) {
  return request({
    url: `/student/api/dishes/${dishId}/favorite/check`,
    method: 'get'
  })
}

export default {
  getDishList,
  getDishDetail,
  searchDishes,
  getDishCategories,
  getDishsByCategory,
  getWindowDishes,
  getPopularDishes,
  getRecommendedDishes,
  getNewDishes,
  getDiscountDishes,
  getDishNutrition,
  getDishReviews,
  favoriteDish,
  unfavoriteDish,
  getFavoriteDishes,
  getBrowseHistory,
  addBrowseHistory,
  getSimilarDishes,
  getDishStock,
  getDishSales,
  reportDishIssue,
  getPersonalizedDishes,
  rateDish,
  checkDishFavorite
} 