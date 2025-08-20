import request from '@/utils/request'

/**
 * 社区身份管理API
 */

/**
 * 获取用户的所有社区身份
 */
export const getUserProfiles = () => {
  return request({
    url: '/student/api/community/profile/list',
    method: 'get'
  })
}

/**
 * 获取用户的默认社区身份
 */
export const getDefaultProfile = () => {
  return request({
    url: '/student/api/community/profile/default',
    method: 'get'
  })
}

/**
 * 创建新的社区身份
 * @param {Object} profileData 身份数据
 */
export const createProfile = (profileData) => {
  return request({
    url: '/student/api/community/profile/create',
    method: 'post',
    data: profileData
  })
}

/**
 * 更新社区身份信息
 * @param {number} profileId 身份ID
 * @param {Object} updateData 更新数据
 */
export const updateProfile = (profileId, updateData) => {
  return request({
    url: `/student/api/community/profile/update/${profileId}`,
    method: 'put',
    data: updateData
  })
}

/**
 * 删除社区身份
 * @param {number} profileId 身份ID
 */
export const deleteProfile = (profileId) => {
  return request({
    url: `/student/api/community/profile/delete/${profileId}`,
    method: 'delete'
  })
}

/**
 * 设置默认社区身份
 * @param {number} profileId 身份ID
 */
export const setDefaultProfile = (profileId) => {
  return request({
    url: `/student/api/community/profile/setDefault/${profileId}`,
    method: 'post'
  })
}

/**
 * 获取身份详细信息
 * @param {number} profileId 身份ID
 */
export const getProfileDetail = (profileId) => {
  return request({
    url: `/student/api/community/profile/detail/${profileId}`,
    method: 'get'
  })
}

/**
 * 验证昵称是否可用
 * @param {string} nickname 昵称
 * @param {number} excludeProfileId 排除的身份ID（编辑时使用）
 */
export const validateNickname = (nickname, excludeProfileId) => {
  return request({
    url: '/student/api/community/profile/checkNickname',
    method: 'get',
    params: {
      nickname,
      excludeProfileId
    }
  })
}

/**
 * 上传社区身份头像
 * @param {number} profileId 身份ID
 * @param {File} file 头像文件
 */
export const uploadProfileAvatar = (profileId, file) => {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: `/student/api/community/profile/uploadAvatar/${profileId}`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 获取身份使用统计
 */
export const getProfileStats = () => {
  return request({
    url: '/student/api/community/profile/stats',
    method: 'get'
  })
}

/**
 * 激活或停用社区身份
 * @param {number} profileId 身份ID
 * @param {boolean} active 是否激活
 */
export const setProfileActive = (profileId, active) => {
  return request({
    url: `/student/api/community/profile/setActive/${profileId}`,
    method: 'post',
    params: { active }
  })
}

/**
 * 获取公开的身份信息（用于显示作者信息）
 * @param {number} profileId 身份ID
 */
export const getPublicProfileInfo = (profileId) => {
  return request({
    url: `/student/api/community/profile/public/${profileId}`,
    method: 'get'
  })
}

/**
 * 批量获取公开的身份信息
 * @param {Array} profileIds 身份ID列表
 */
export const getBatchPublicProfileInfo = (profileIds) => {
  return request({
    url: '/student/api/community/profile/public/batch',
    method: 'post',
    data: profileIds
  })
}

/**
 * 根据身份ID获取身份详情（用于系统内部调用）
 * @param {number} profileId 身份ID
 */
export const getProfileById = (profileId) => {
  return request({
    url: `/student/api/community/profile/${profileId}`,
    method: 'get'
  })
}

/**
 * 批量获取身份信息
 * @param {Array} profileIds 身份ID列表
 */
export const getProfilesByIds = (profileIds) => {
  return request({
    url: '/student/api/community/profile/batch',
    method: 'post',
    data: profileIds
  })
}

/**
 * 为新用户创建默认身份（内部接口）
 * @param {number} userId 用户ID
 * @param {string} username 用户名
 */
export const createDefaultProfile = (userId, username) => {
  return request({
    url: '/student/api/community/profile/createDefault',
    method: 'post',
    params: { userId, username }
  })
}

/**
 * 搜索社区身份
 * @param {Object} params 搜索参数
 */
export const searchProfiles = (params) => {
  return request({
    url: '/student/api/community/profile/search',
    method: 'get',
    params
  })
}

/**
 * 获取热门社区身份
 * @param {number} limit 限制数量
 */
export const getHotProfiles = (limit = 10) => {
  return request({
    url: '/student/api/community/profile/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取推荐社区身份
 * @param {number} userId 用户ID
 * @param {number} limit 限制数量
 */
export const getRecommendedProfiles = (userId, limit = 5) => {
  return request({
    url: '/student/api/community/profile/recommended',
    method: 'get',
    params: { userId, limit }
  })
}

/**
 * 获取最新社区身份
 * @param {number} limit 限制数量
 */
export const getLatestProfiles = (limit = 10) => {
  return request({
    url: '/student/api/community/profile/latest',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取社区身份详细信息，包含统计数据
 * @param {number} profileId 身份ID
 */
export const getProfileDetailWithStats = (profileId) => {
  return request({
    url: `/student/api/community/profile/detail/${profileId}/stats`,
    method: 'get'
  })
}

/**
 * 社区身份相关的帖子接口
 */

/**
 * 获取指定社区身份的帖子列表
 * @param {number} profileId 社区身份ID
 * @param {Object} params 分页参数
 */
export const getCommunityProfilePosts = (profileId, params = {}) => {
  return request({
    url: `/student/api/community/posts/communityProfile/${profileId}`,
    method: 'get',
    params
  })
}

/**
 * 获取指定社区身份的评论列表
 * @param {number} profileId 社区身份ID
 * @param {Object} params 分页参数
 */
export const getCommunityProfileComments = (profileId, params = {}) => {
  return request({
    url: `/student/api/community/comments/communityProfile/${profileId}`,
    method: 'get',
    params
  })
}

// ==================== 社区相关扩展API ====================

/**
 * 使用指定身份创建帖子
 * @param {Object} postData 帖子数据（包含身份信息）
 * @param {Array} images 图片文件列表
 */
export const createPostWithIdentity = (postData, images = []) => {
  const formData = new FormData()
  
  // 添加帖子数据
  Object.keys(postData).forEach(key => {
    if (postData[key] !== null && postData[key] !== undefined) {
      formData.append(key, postData[key])
    }
  })
  
  // 添加图片文件
  images.forEach((image, index) => {
    formData.append(`images`, image)
  })
  
  return request({
    url: '/student/api/community/posts/withIdentity',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 使用指定身份创建评论
 * @param {Object} commentData 评论数据（包含身份信息）
 */
export const createCommentWithIdentity = (commentData) => {
  return request({
    url: '/student/api/community/comments/withIdentity',
    method: 'post',
    data: commentData
  })
}

/**
 * 获取包含作者身份信息的帖子详情
 * @param {number} postId 帖子ID
 */
export const getPostDetailWithAuthor = (postId) => {
  return request({
    url: `/student/api/community/posts/${postId}/withAuthor`,
    method: 'get'
  })
}

/**
 * 获取包含作者身份信息的评论详情
 * @param {number} commentId 评论ID
 */
export const getCommentDetailWithAuthor = (commentId) => {
  return request({
    url: `/student/api/community/comments/${commentId}/withAuthor`,
    method: 'get'
  })
} 