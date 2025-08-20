import request from '@/utils/request'

// 评价管理API
export const reviewAPI = {
  // 获取评价列表
  getReviews: (params) => {
    // 转换前端page参数为后端current参数
    const backendParams = { ...params }
    if (backendParams.page) {
      backendParams.current = backendParams.page
      delete backendParams.page
    }
    
    return request({
      url: '/api/admin/reviews/list',
      method: 'get',
      params: backendParams
    })
  },

  // 获取评价详情
  getReviewDetail: (reviewId) => {
    return request({
      url: `/api/admin/reviews/${reviewId}`,
      method: 'get'
    })
  },

  // 回复评价
  replyReview: (reviewId, data) => {
    return request({
      url: `/api/admin/reviews/${reviewId}/reply`,
      method: 'post',
      data
    })
  },

  // 隐藏/显示评价
  updateReviewStatus: (reviewId, status) => {
    return request({
      url: `/api/admin/reviews/${reviewId}/status`,
      method: 'put',
      data: { status }
    })
  },

  // 批量操作评价
  batchUpdateReviews: (reviewIds, action, data = {}) => {
    return request({
      url: '/api/admin/reviews/batch',
      method: 'post',
      data: {
        review_ids: reviewIds,
        action,
        ...data
      }
    })
  },

  // 导出评价数据
  exportReviews: (params) => {
    return request({
      url: '/api/admin/reviews/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  }
}

// 敏感词管理API
export const sensitiveWordAPI = {
  // 获取敏感词列表
  getSensitiveWords: (params) => {
    // 转换前端page参数为后端current参数
    const backendParams = { ...params }
    if (backendParams.page) {
      backendParams.current = backendParams.page
      delete backendParams.page
    }
    
    return request({
      url: '/api/admin/sensitive-words/list',
      method: 'get',
      params: backendParams
    })
  },

  // 添加敏感词
  createSensitiveWord: (data) => {
    return request({
      url: '/api/admin/sensitive-words',
      method: 'post',
      data
    })
  },

  // 更新敏感词
  updateSensitiveWord: (wordId, data) => {
    return request({
      url: `/api/admin/sensitive-words/${wordId}`,
      method: 'put',
      data
    })
  },

  // 删除敏感词
  deleteSensitiveWord: (wordId) => {
    return request({
      url: `/api/admin/sensitive-words/${wordId}`,
      method: 'delete'
    })
  },

  // 批量删除敏感词
  batchDeleteSensitiveWords: (wordIds) => {
    return request({
      url: '/api/admin/sensitive-words/batch',
      method: 'delete',
      data: { word_ids: wordIds }
    })
  },

  // 批量导入敏感词
  importSensitiveWords: (data) => {
    return request({
      url: '/api/admin/sensitive-words/import',
      method: 'post',
      data
    })
  },

  // 更新敏感词状态
  updateWordStatus: (wordId, status) => {
    return request({
      url: `/api/admin/sensitive-words/${wordId}/status`,
      method: 'put',
      data: { status }
    })
  }
}

// 建议管理API
export const suggestionAPI = {
  // 获取建议列表
  getSuggestions: (params) => {
    // 转换前端page参数为后端current参数
    const backendParams = { ...params }
    if (backendParams.page) {
      backendParams.current = backendParams.page
      delete backendParams.page
    }
    
    return request({
      url: '/api/admin/suggestions/list',
      method: 'get',
      params: backendParams
    })
  },

  // 获取建议详情
  getSuggestionDetail: (suggestionId) => {
    return request({
      url: `/api/admin/suggestions/${suggestionId}`,
      method: 'get'
    })
  },

  // 回复建议
  replySuggestion: (suggestionId, data) => {
    return request({
      url: `/api/admin/suggestions/${suggestionId}/reply`,
      method: 'post',
      data
    })
  },

  // 更新建议状态
  updateSuggestionStatus: (suggestionId, status, remark = '') => {
    return request({
      url: `/api/admin/suggestions/${suggestionId}/status`,
      method: 'put',
      data: { status, remark }
    })
  }
}

// 基础数据API
export const baseDataAPI = {
  // 获取餐厅列表
  getRestaurants: () => {
    return request({
      url: '/api/admin/base/restaurants',
      method: 'get'
    })
  },

  // 获取窗口列表
  getWindows: (restaurantId = null) => {
    return request({
      url: '/api/admin/base/windows',
      method: 'get',
      params: restaurantId ? { restaurant_id: restaurantId } : {}
    })
  },

  // 获取评价回复历史
  getReviewReplies: (reviewId) => {
    return request({
      url: `/api/admin/reviews/${reviewId}/replies`,
      method: 'get'
    })
  }
} 