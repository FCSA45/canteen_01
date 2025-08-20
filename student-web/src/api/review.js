import request from '@/utils/request'

/**
 * 评价系统相关API
 */

// 提交菜品评价
export function submitDishReview(data) {
  return request({
    url: '/student/reviews/submit-dish-review',
    method: 'post',
    data
  })
}

// 获取菜品评价列表
export function getDishReviews(dishId, params) {
  return request({
    url: `/student/reviews/dish/${dishId}`,
    method: 'get',
    params
  })
}

// 提交食堂评价（修正路径）
export function submitCanteenReview(canteenId, data) {
  return request({
    url: `/student/reviews/submit-order-review`,
    method: 'post',
    data: { ...data, restaurantId: canteenId }
  })
}

// 获取食堂评价列表（修正路径）
export function getCanteenReviews(canteenId, params) {
  return request({
    url: `/student/reviews/latest`,
    method: 'get',
    params: { ...params, restaurantId: canteenId }
  })
}

// 提交订单评价
export function submitOrderReview(data) {
  return request({
    url: '/student/reviews/submit-order-review',
    method: 'post',
    data
  })
}

// 获取我的评价列表
export function getMyReviews(params) {
  return request({
    url: '/student/reviews/my-reviews',
    method: 'get',
    params
  })
}

// 删除评价（修正路径）
export function deleteReview(reviewId) {
  return request({
    url: `/student/reviews/${reviewId}`,
    method: 'delete'
  })
}

// 点赞评价
export function likeReview(reviewId) {
  return request({
    url: `/student/reviews/${reviewId}/like`,
    method: 'post'
  })
}

// 取消点赞评价
export function unlikeReview(reviewId) {
  return request({
    url: `/student/reviews/${reviewId}/like`,
    method: 'delete'
  })
}

// 举报评价（暂不支持，保留原路径）
export function reportReview(reviewId, data) {
  return request({
    url: `/student/api/reviews/${reviewId}/report`,
    method: 'post',
    data
  })
}

// 回复评价（暂不支持，保留原路径）
export function replyReview(reviewId, data) {
  return request({
    url: `/student/api/reviews/${reviewId}/reply`,
    method: 'post',
    data
  })
}

// 获取评价详情（暂不支持，保留原路径）
export function getReviewDetail(reviewId) {
  return request({
    url: `/student/api/reviews/${reviewId}`,
    method: 'get'
  })
}

// 上传评价图片（修正路径）
export function uploadReviewImages(files) {
  const formData = new FormData()
  files.forEach(file => {
    formData.append('files', file)
  })
  return request({
    url: '/upload/review-images',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 上传单个评价图片
export function uploadReviewImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/upload/review-image',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 获取评价标签（暂不支持，保留原路径）
export function getReviewTags() {
  return request({
    url: '/student/api/reviews/tags',
    method: 'get'
  })
}

// 获取热门评价（暂不支持，保留原路径）
export function getPopularReviews(params) {
  return request({
    url: '/student/api/reviews/popular',
    method: 'get',
    params
  })
}

// 获取最新评价
export function getLatestReviews(params) {
  return request({
    url: '/student/reviews/latest',
    method: 'get',
    params
  })
}

// 获取用户评价列表（修正路径）
export function getUserReviews(params) {
  return request({
    url: '/student/reviews/my-reviews',
    method: 'get',
    params
  })
}

// 提交评价（修正路径）
export function submitReview(data) {
  return request({
    url: '/student/reviews/submit-order-review',
    method: 'post',
    data
  })
}

// 更新评价（修正路径）
export function updateReview(reviewId, data) {
  return request({
    url: `/student/reviews/${reviewId}`,
    method: 'put',
    data
  })
}

// 获取评价统计（暂不支持，保留原路径）
export function getReviewStats(params) {
  return request({
    url: '/student/api/reviews/stats',
    method: 'get',
    params
  })
}

// 检查订单是否可以评价
export function canReviewOrder(orderId) {
  return request({
    url: '/student/reviews/can-review-order',
    method: 'get',
    params: { orderId }
  })
}

// 获取订单评价详情
export function getOrderReviews(orderId) {
  return request({
    url: `/student/reviews/order/${orderId}`,
    method: 'get'
  })
}

// 获取窗口评价列表
export function getWindowReviews(windowId, params) {
  return request({
    url: `/student/reviews/window/${windowId}`,
    method: 'get',
    params
  })
}

// 获取窗口评价统计
export function getWindowStats(windowId) {
  return request({
    url: `/student/reviews/window/${windowId}/stats`,
    method: 'get'
  })
}

// 获取菜品评价统计
export function getDishStats(dishId) {
  return request({
    url: `/student/reviews/dish/${dishId}/stats`,
    method: 'get'
  })
}

// 获取热门评价标签
export function getPopularTags(params) {
  return request({
    url: '/student/reviews/popular-tags',
    method: 'get',
    params
  })
}

// 搜索评价
export function searchReviews(params) {
  return request({
    url: '/student/reviews/search',
    method: 'get',
    params
  })
}

// 修改我的评价
export function updateMyReview(reviewId, data) {
  return request({
    url: `/student/reviews/${reviewId}`,
    method: 'put',
    data
  })
}

// 删除我的评价
export function deleteMyReview(reviewId, userId) {
  return request({
    url: `/student/reviews/${reviewId}`,
    method: 'delete',
    params: { userId }
  })
}

// 获取评分分布
export function getRatingDistribution(params) {
  return request({
    url: '/student/reviews/rating-distribution',
    method: 'get',
    params
  })
}

// 获取平均评分
export function getAverageRating(params) {
  return request({
    url: '/student/reviews/average-rating',
    method: 'get',
    params
  })
}

export default {
  submitDishReview,
  getDishReviews,
  submitCanteenReview,
  getCanteenReviews,
  submitOrderReview,
  getMyReviews,
  deleteReview,
  likeReview,
  unlikeReview,
  reportReview,
  replyReview,
  getReviewDetail,
  uploadReviewImages,
  uploadReviewImage,
  getReviewTags,
  getPopularReviews,
  getLatestReviews,
  getUserReviews,
  submitReview,
  updateReview,
  getReviewStats,
  canReviewOrder,
  getOrderReviews,
  getWindowReviews,
  getWindowStats,
  getDishStats,
  getPopularTags,
  searchReviews,
  updateMyReview,
  deleteMyReview,
  getRatingDistribution,
  getAverageRating
} 

