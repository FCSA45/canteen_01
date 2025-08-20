import request from '@/utils/request'

/**
 * 社区交流广场相关API
 */

// ==================== 帖子相关API ====================

/**
 * 获取帖子列表
 * @param {Object} params - 查询参数
 */
export function getPostList(params) {
  return request({
    url: '/student/api/community/posts',
    method: 'get',
    params
  })
}

/**
 * 获取帖子详情
 * @param {number} postId - 帖子ID
 */
export function getPostDetail(postId) {
  return request({
    url: `/student/api/community/posts/${postId}`,
    method: 'get'
  })
}

/**
 * 创建帖子
 * @param {Object} data - 帖子数据
 */
export function createPost(data) {
  return request({
    url: '/student/api/community/posts',
    method: 'post',
  data
  })
}

/**
 * 更新帖子
 * @param {number} postId - 帖子ID
 * @param {Object} data - 帖子数据
 */
export function updatePost(postId, data) {
  return request({
    url: `/student/api/community/posts/${postId}`,
    method: 'put',
    data
  })
}

/**
 * 删除帖子
 * @param {number} postId - 帖子ID
 */
export function deletePost(postId) {
  return request({
    url: `/student/api/community/posts/${postId}`,
    method: 'delete'
  })
}

/**
 * 获取热门帖子
 * @param {Object} params - 查询参数
 */
export function getHotPosts(params) {
  return request({
    url: '/student/api/community/posts/hot',
    method: 'get',
    params
  })
}

/**
 * 获取置顶帖子
 * @param {Object} params - 查询参数
 */
export function getTopPosts(params) {
  return request({
    url: '/student/api/community/posts/top',
    method: 'get',
    params
  })
}

/**
 * 获取精华帖子
 * @param {Object} params - 查询参数
 */
export function getEssencePosts(params) {
  return request({
    url: '/student/api/community/posts/essence',
    method: 'get',
    params
  })
}

/**
 * 搜索帖子
 * @param {Object} params - 搜索参数
 */
export function searchPosts(params) {
  return request({
    url: '/student/api/community/posts/search',
    method: 'get',
    params
  })
}

/**
 * 获取用户帖子
 * @param {Object} params - 查询参数
 */
export function getUserPosts(params) {
  return request({
    url: '/student/api/community/posts/user',
    method: 'get',
    params
  })
}

/**
 * 增加帖子浏览量
 * @param {number} postId - 帖子ID
 */
export function incrementPostView(postId) {
  return request({
    url: `/student/api/community/posts/${postId}/view`,
    method: 'post'
  })
}

/**
 * 上传图片
 * @param {Array} files - 图片文件数组
 */
export function uploadImages(files) {
  const formData = new FormData()
  files.forEach(file => {
  // 后端接口期望的字段名为 'files'
  formData.append('files', file)
  })
  
  return request({
  url: '/student/api/community/posts/upload/images',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// ==================== 评论相关API ====================

/**
 * 获取评论列表
 * @param {number} postId - 帖子ID
 * @param {Object} params - 查询参数
 */
export function getCommentList(postId, params) {
  return request({
    url: `/student/api/community/posts/${postId}/comments`,
    method: 'get',
    params
  })
}

/**
 * 获取评论树形结构
 * @param {number} postId - 帖子ID
 */
export function getCommentTree(postId) {
  return request({
    url: `/student/api/community/posts/${postId}/comments/tree`,
    method: 'get'
  })
}

/**
 * 创建评论
 * @param {number} postId - 帖子ID
 * @param {Object} data - 评论数据
 */
export function createComment(postId, data) {
  // 如果数据中包含身份信息，使用withIdentity接口
  if (data.identityType || data.communityProfileId) {
    return request({
      url: '/student/api/community/comments/withIdentity',
      method: 'post',
      data: { ...data, postId }
    })
  } else {
    // 否则使用基础接口
    return request({
      url: '/student/api/community/comments',
      method: 'post',
      data: { ...data, postId }
    })
  }
}

/**
 * 删除评论
 * @param {number} commentId - 评论ID
 */
export function deleteComment(commentId) {
  return request({
    url: `/student/api/community/comments/${commentId}`,
    method: 'delete'
  })
}

/**
 * 获取子评论
 * @param {number} parentId - 父评论ID
 * @param {Object} params - 查询参数
 */
export function getChildComments(parentId, params) {
  return request({
    url: `/student/api/community/comments/${parentId}/children`,
    method: 'get',
    params
  })
}

/**
 * 获取用户回复
 * @param {Object} params - 查询参数
 */
export function getUserReplies(params) {
  return request({
    url: '/student/api/community/comments/user/replies',
    method: 'get',
    params
  })
}

// ==================== 点赞相关API ====================

/**
 * 点赞/取消点赞帖子
 * @param {number} postId - 帖子ID
 */
export function togglePostLike(postId) {
  return request({
    url: `/student/api/community/posts/${postId}/like`,
    method: 'post'
  })
}

/**
 * 点赞/取消点赞评论
 * @param {number} commentId - 评论ID
 */
export function toggleCommentLike(commentId) {
  return request({
    url: `/student/api/community/comments/${commentId}/like`,
    method: 'post'
  })
}

/**
 * 获取用户点赞的帖子
 * @param {Object} params - 查询参数
 */
export function getUserLikedPosts(params) {
  return request({
    url: '/student/api/community/posts/user/liked',
    method: 'get',
    params
  })
}

/**
 * 批量获取点赞状态
 * @param {Object} data - 包含帖子ID列表
 */
export function getBatchLikeStatus(data) {
  return request({
    url: '/student/api/community/likes/batch',
    method: 'post',
    data
  })
}

// ==================== 收藏相关API ====================

/**
 * 收藏/取消收藏帖子
 * @param {number} postId - 帖子ID
 * @param {string} folderName - 收藏夹名称
 */
export function togglePostCollection(postId, folderName = '默认收藏夹') {
  return request({
    url: `/student/api/community/posts/${postId}/collect`,
    method: 'post',
    data: { folderName }
  })
}

/**
 * 获取用户收藏的帖子
 * @param {Object} params - 查询参数
 */
export function getUserCollectedPosts(params) {
  return request({
    url: '/student/api/community/collections/posts',
    method: 'get',
    params
  })
}

/**
 * 获取用户收藏夹列表
 */
export function getUserFolders() {
  return request({
    url: '/student/api/community/collections/folders',
    method: 'get'
  })
}

// ==================== 分类相关API ====================

/**
 * 获取分类列表
 */
export function getCategoryList() {
  return request({
    url: '/student/api/community/categories',
    method: 'get'
  })
}

/**
 * 获取热门分类
 * @param {Object} params - 查询参数
 */
export function getHotCategories(params) {
  return request({
    url: '/student/api/community/categories/hot',
    method: 'get',
    params
  })
}

/**
 * 获取分类统计信息
 * @param {number} categoryId - 分类ID
 */
export function getCategoryStats(categoryId) {
  return request({
    url: `/student/api/community/categories/${categoryId}/stats`,
    method: 'get'
  })
}

// ==================== 统计相关API ====================

/**
 * 获取社区统计信息
 * @param {Object} params - 查询参数
 */
export function getCommunityStats(params) {
  return request({
    url: '/student/api/community/stats',
    method: 'get',
    params
  })
}

/**
 * 获取用户社区统计
 * @param {number} userId - 用户ID
 */
export function getUserCommunityStats(userId) {
  return request({
    url: `/student/api/community/users/${userId}/stats`,
    method: 'get'
  })
}

// ==================== 举报相关API ====================

/**
 * 举报帖子
 * @param {number} postId - 帖子ID
 * @param {Object} data - 举报数据
 */
export function reportPost(postId, data) {
  return request({
    url: `/student/api/community/posts/${postId}/report`,
    method: 'post',
    data
  })
}

/**
 * 举报评论
 * @param {number} commentId - 评论ID
 * @param {Object} data - 举报数据
 */
export function reportComment(commentId, data) {
  return request({
    url: `/student/api/community/comments/${commentId}/report`,
    method: 'post',
    data
  })
}

export default {
  // 帖子相关
  getPostList,
  getPostDetail,
  createPost,
  updatePost,
  deletePost,
  getHotPosts,
  getTopPosts,
  getEssencePosts,
  searchPosts,
  getUserPosts,
  incrementPostView,
  uploadImages,
  
  // 评论相关
  getCommentList,
  getCommentTree,
  createComment,
  deleteComment,
  getChildComments,
  getUserReplies,
  
  // 点赞相关
  togglePostLike,
  toggleCommentLike,
  getUserLikedPosts,
  getBatchLikeStatus,
  
  // 收藏相关
  togglePostCollection,
  getUserCollectedPosts,
  getUserFolders,
  
  // 分类相关
  getCategoryList,
  getHotCategories,
  getCategoryStats,
  
  // 统计相关
  getCommunityStats,
  getUserCommunityStats,
  
  // 举报相关
  reportPost,
  reportComment
} 