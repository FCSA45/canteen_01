import request from '@/utils/request'

// ==================== Mobile端API (窗口商家) ====================

/**
 * 分页查询窗口评价列表
 * @param {Object} params 查询参数
 */
export function getWindowReviews(windowId, params = {}) {
  return request({
    url: `/api/mobile/reviews/window/${windowId}`,
    method: 'get',
    params: {
      page: params.current || params.page || 1,
      size: params.size || 10,
      status: params.status,
      rating: params.rating,
      type: params.type,
      hasReply: params.hasReply,
      dateStart: params.dateStart,
      dateEnd: params.dateEnd,
      keyword: params.keyword
    }
  })
}

/**
 * 分页查询餐厅评价列表
 * @param {number} restaurantId 餐厅ID
 * @param {Object} params 查询参数
 */
export function getRestaurantReviews(restaurantId, params = {}) {
  return request({
    url: `/api/mobile/reviews/restaurant/${restaurantId}`,
    method: 'get',
    params: {
      page: params.current || params.page || 1,
      size: params.size || 10,
      windowId: params.windowId,
      status: params.status,
      rating: params.rating,
      type: params.type,
      hasReply: params.hasReply,
      dateStart: params.dateStart,
      dateEnd: params.dateEnd
    }
  })
}

/**
 * 获取评价详情
 * @param {number} reviewId 评价ID
 */
export function getReviewDetail(reviewId) {
  return request({
    url: `/api/mobile/reviews/${reviewId}`,
    method: 'get'
  })
}

/**
 * 搜索评价
 * @param {string} keyword 搜索关键词
 * @param {Object} params 查询参数
 */
export function searchReviews(keyword, params = {}) {
  return request({
    url: '/api/mobile/reviews/search',
    method: 'get',
    params: {
      keyword,
      page: params.current || params.page || 1,
      size: params.size || 10,
      windowId: params.windowId,
      restaurantId: params.restaurantId,
      rating: params.rating,
      type: params.type
    }
  })
}

/**
 * 获取未回复的评价列表
 * @param {number} windowId 窗口ID
 * @param {Object} params 查询参数
 */
export function getUnrepliedReviews(windowId, params = {}) {
  return request({
    url: '/api/mobile/reviews/unreplied',
    method: 'get',
    params: {
      windowId,
      page: params.current || params.page || 1,
      size: params.size || 10,
      restaurantId: params.restaurantId
    }
  })
}

/**
 * 获取差评列表
 * @param {number} windowId 窗口ID
 * @param {Object} params 查询参数
 */
export function getNegativeReviews(windowId, params = {}) {
  return request({
    url: '/api/mobile/reviews/negative',
    method: 'get',
    params: {
      windowId,
      page: params.current || params.page || 1,
      size: params.size || 10,
      restaurantId: params.restaurantId,
      ratingThreshold: params.ratingThreshold || 3.0
    }
  })
}

// ==================== 统计功能API ====================

/**
 * 获取窗口评价统计
 * @param {number} windowId 窗口ID
 * @param {Object} params 查询参数
 */
export function getWindowReviewStats(windowId, params = {}) {
  return request({
    url: `/api/mobile/reviews/stats/window/${windowId}`,
    method: 'get',
    params: {
      dateStart: params.dateStart,
      dateEnd: params.dateEnd
    }
  })
}

/**
 * 获取餐厅评价统计
 * @param {number} restaurantId 餐厅ID
 * @param {Object} params 查询参数
 */
export function getRestaurantReviewStats(restaurantId, params = {}) {
  return request({
    url: `/api/mobile/reviews/stats/restaurant/${restaurantId}`,
    method: 'get',
    params: {
      dateStart: params.dateStart,
      dateEnd: params.dateEnd
    }
  })
}

/**
 * 获取评分分布
 * @param {Object} params 查询参数
 */
export function getRatingDistribution(params = {}) {
  return request({
    url: '/api/mobile/reviews/stats/rating-distribution',
    method: 'get',
    params: {
      windowId: params.windowId,
      restaurantId: params.restaurantId,
      dateStart: params.dateStart,
      dateEnd: params.dateEnd
    }
  })
}

/**
 * 获取热门标签
 * @param {Object} params 查询参数
 */
export function getPopularTags(params = {}) {
  return request({
    url: '/api/mobile/reviews/stats/popular-tags',
    method: 'get',
    params: {
      windowId: params.windowId,
      restaurantId: params.restaurantId,
      limit: params.limit || 10
    }
  })
}

/**
 * 获取评价趋势
 * @param {number} windowId 窗口ID
 * @param {Object} params 查询参数
 */
export function getReviewTrends(windowId, params = {}) {
  return request({
    url: '/api/mobile/reviews/stats/trends',
    method: 'get',
    params: {
      windowId,
      restaurantId: params.restaurantId,
      dateStart: params.dateStart,
      dateEnd: params.dateEnd
    }
  })
}

// ==================== 回复功能API ====================

/**
 * 商家回复评价
 * @param {number} reviewId 评价ID
 * @param {Object} data 回复数据
 */
export function replyToReview(reviewId, data) {
  return request({
    url: `/api/mobile/reviews/${reviewId}/reply`,
    method: 'post',
    data: {
      userId: data.userId,
      userType: data.userType,
      content: data.content,
      windowId: data.windowId
    }
  })
}

/**
 * 获取评价回复列表
 * @param {number} reviewId 评价ID
 */
export function getReviewReplies(reviewId) {
  return request({
    url: `/api/mobile/reviews/${reviewId}/replies`,
    method: 'get'
  })
}

// ==================== 评价管理功能API ====================

/**
 * 隐藏评价
 * @param {number} reviewId 评价ID
 * @param {number} windowId 窗口ID
 */
export function hideReview(reviewId, windowId) {
  return request({
    url: `/api/mobile/reviews/${reviewId}/hide`,
    method: 'put',
    params: { windowId }
  })
}

/**
 * 恢复评价
 * @param {number} reviewId 评价ID
 * @param {number} windowId 窗口ID
 */
export function restoreReview(reviewId, windowId) {
  return request({
    url: `/api/mobile/reviews/${reviewId}/restore`,
    method: 'put',
    params: { windowId }
  })
}

/**
 * 导出评价数据
 * @param {Object} params 导出参数
 */
export function exportReviewData(params = {}) {
  return request({
    url: '/api/mobile/reviews/export',
    method: 'get',
    params: {
      windowId: params.windowId,
      restaurantId: params.restaurantId,
      dateStart: params.dateStart,
      dateEnd: params.dateEnd
    }
  })
}

// ==================== Admin端API (管理员) ====================

/**
 * 管理员查询所有评价
 * @param {Object} params 查询参数
 */
export function getAllReviewsAdmin(params = {}) {
  return request({
    url: '/api/admin/reviews/all',
    method: 'get',
    params: {
      page: params.current || params.page || 1,
      size: params.size || 10,
      restaurantId: params.restaurantId,
      windowId: params.windowId,
      status: params.status,
      rating: params.rating,
      type: params.type,
      hasReply: params.hasReply,
      dateStart: params.dateStart,
      dateEnd: params.dateEnd,
      keyword: params.keyword
    }
  })
}

/**
 * 获取待审核评价列表
 * @param {Object} params 查询参数
 */
export function getPendingReviews(params = {}) {
  return request({
    url: '/api/admin/reviews/pending',
    method: 'get',
    params: {
      page: params.current || params.page || 1,
      size: params.size || 10,
      restaurantId: params.restaurantId,
      type: params.type
    }
  })
}

/**
 * 获取举报评价列表
 * @param {Object} params 查询参数
 */
export function getReportedReviews(params = {}) {
  return request({
    url: '/api/admin/reviews/reported',
    method: 'get',
    params: {
      page: params.current || params.page || 1,
      size: params.size || 10,
      reportReason: params.reportReason
    }
  })
}

/**
 * 审核通过评价
 * @param {number} reviewId 评价ID
 * @param {Object} data 审核数据
 */
export function approveReview(reviewId, data) {
  return request({
    url: `/api/admin/reviews/${reviewId}/approve`,
    method: 'put',
    data: {
      adminId: data.adminId,
      comment: data.comment
    }
  })
}

/**
 * 审核拒绝评价
 * @param {number} reviewId 评价ID
 * @param {Object} data 拒绝数据
 */
export function rejectReview(reviewId, data) {
  return request({
    url: `/api/admin/reviews/${reviewId}/reject`,
    method: 'put',
    data: {
      adminId: data.adminId,
      reason: data.reason
    }
  })
}

/**
 * 批量审核评价
 * @param {Object} data 批量审核数据
 */
export function batchApproveReviews(data) {
  return request({
    url: '/api/admin/reviews/batch-approve',
    method: 'put',
    data: {
      reviewIds: data.reviewIds,
      action: data.action, // approve, reject
      adminId: data.adminId,
      reason: data.reason
    }
  })
}

/**
 * 管理员删除评价
 * @param {number} reviewId 评价ID
 * @param {number} adminId 管理员ID
 * @param {string} reason 删除原因
 */
export function deleteReviewAdmin(reviewId, adminId, reason) {
  return request({
    url: `/api/admin/reviews/${reviewId}`,
    method: 'delete',
    params: {
      adminId,
      reason
    }
  })
}

/**
 * 置顶评价
 * @param {number} reviewId 评价ID
 * @param {number} adminId 管理员ID
 */
export function pinReview(reviewId, adminId) {
  return request({
    url: `/api/admin/reviews/${reviewId}/pin`,
    method: 'put',
    params: { adminId }
  })
}

// ==================== Admin统计功能API ====================

/**
 * 获取全平台评价统计
 * @param {Object} params 查询参数
 */
export function getPlatformReviewStats(params = {}) {
  return request({
    url: '/api/admin/reviews/stats/platform',
    method: 'get',
    params: {
      dateStart: params.dateStart,
      dateEnd: params.dateEnd
    }
  })
}

/**
 * 获取餐厅排行榜
 * @param {Object} params 查询参数
 */
export function getRestaurantRanking(params = {}) {
  return request({
    url: '/api/admin/reviews/stats/restaurant-ranking',
    method: 'get',
    params: {
      limit: params.limit || 10,
      orderBy: params.orderBy || 'rating',
      dateStart: params.dateStart,
      dateEnd: params.dateEnd
    }
  })
}

/**
 * 获取评价质量分析
 * @param {Object} params 查询参数
 */
export function getQualityAnalysis(params = {}) {
  return request({
    url: '/api/admin/reviews/stats/quality-analysis',
    method: 'get',
    params: {
      dateStart: params.dateStart,
      dateEnd: params.dateEnd
    }
  })
}

// ==================== Students端API (学生端，已存在) ====================

/**
 * 学生提交评价
 * @param {Object} data 评价数据
 */
export function submitReview(data) {
  return request({
    url: '/api/student/reviews',
    method: 'post',
    data
  })
}

/**
 * 获取学生的评价列表
 * @param {Object} params 查询参数
 */
export function getMyReviews(params = {}) {
  return request({
    url: '/api/student/reviews/my',
    method: 'get',
    params: {
      page: params.current || params.page || 1,
      size: params.size || 10,
      status: params.status,
      rating: params.rating,
      restaurantId: params.restaurantId,
      dateStart: params.dateStart,
      dateEnd: params.dateEnd
    }
  })
}

/**
 * 学生点赞评价
 * @param {number} reviewId 评价ID
 */
export function likeReview(reviewId) {
  return request({
    url: `/api/student/reviews/${reviewId}/like`,
    method: 'post'
  })
}

/**
 * 学生取消点赞
 * @param {number} reviewId 评价ID
 */
export function unlikeReview(reviewId) {
  return request({
    url: `/api/student/reviews/${reviewId}/unlike`,
    method: 'post'
  })
}

// ==================== 工具函数 ====================

/**
 * 格式化评分显示
 * @param {number} rating 评分
 * @returns {string} 评分描述
 */
export function formatRating(rating) {
  if (!rating) return '未评分'
  if (rating >= 4.5) return '非常满意'
  if (rating >= 3.5) return '满意'
  if (rating >= 2.5) return '一般'
  if (rating >= 1.5) return '不满意'
  return '非常不满意'
}

/**
 * 格式化评价类型
 * @param {string} type 评价类型
 * @returns {string} 类型显示名
 */
export function formatReviewType(type) {
  const typeMap = {
    'dish': '菜品评价',
    'canteen': '食堂评价',
    'window': '窗口评价',
    'order': '订单评价'
  }
  return typeMap[type] || type
}

/**
 * 格式化评价状态
 * @param {string} status 评价状态
 * @returns {string} 状态显示名
 */
export function formatReviewStatus(status) {
  const statusMap = {
    'normal': '正常',
    'hidden': '已隐藏',
    'deleted': '已删除',
    'pending': '待审核',
    'reported': '已举报'
  }
  return statusMap[status] || status
}

/**
 * 计算评分分布百分比
 * @param {Array} distribution 评分分布数据
 * @returns {Array} 处理后的分布数据
 */
export function calculateRatingPercentage(distribution) {
  const total = distribution.reduce((sum, item) => sum + item.count, 0)
  return distribution.map(item => ({
    ...item,
    percentage: total > 0 ? ((item.count / total) * 100).toFixed(1) : 0
  }))
}

/**
 * 导出配置
 */
export default {
  // Mobile端方法
  getWindowReviews,
  getRestaurantReviews,
  getReviewDetail,
  searchReviews,
  getUnrepliedReviews,
  getNegativeReviews,
  getWindowReviewStats,
  getRestaurantReviewStats,
  getRatingDistribution,
  getPopularTags,
  getReviewTrends,
  replyToReview,
  getReviewReplies,
  hideReview,
  restoreReview,
  exportReviewData,
  
  // Admin端方法
  getAllReviewsAdmin,
  getPendingReviews,
  getReportedReviews,
  approveReview,
  rejectReview,
  batchApproveReviews,
  deleteReviewAdmin,
  pinReview,
  getPlatformReviewStats,
  getRestaurantRanking,
  getQualityAnalysis,
  
  // Students端方法
  submitReview,
  getMyReviews,
  likeReview,
  unlikeReview,
  
  // 工具函数
  formatRating,
  formatReviewType,
  formatReviewStatus,
  calculateRatingPercentage
} 