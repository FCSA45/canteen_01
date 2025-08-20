import request from '@/utils/request'

// 社区管理相关接口
export const communityAPI = {
  // ==================== 帖子管理 ====================
  
  // 分页查询帖子列表
  getPostsPage(params) {
    return request.get('/admin/community/posts', { params })
  },
  
  // 查询帖子详情
  getPostDetail(postId) {
    return request.get(`/admin/community/posts/${postId}`)
  },
  
  // 审核帖子
  auditPost(postId, auditStatus, auditReason, adminId) {
    return request.post(`/admin/community/posts/${postId}/audit`, null, {
      params: { auditStatus, auditReason, adminId }
    })
  },
  
  // 批量审核帖子
  batchAuditPosts(postIds, auditStatus, auditReason, adminId) {
    return request.post('/admin/community/posts/batch-audit', null, {
      params: { postIds: postIds.join(','), auditStatus, auditReason, adminId }
    })
  },
  
  // 删除帖子
  deletePost(postId, adminId, reason) {
    return request.delete(`/admin/community/posts/${postId}`, {
      params: { adminId, reason }
    })
  },
  
  // 置顶帖子
  setPostTop(postId, isTop, adminId) {
    return request.post(`/admin/community/posts/${postId}/top`, null, {
      params: { isTop, adminId }
    })
  },
  
  // 设置精华帖子
  setPostEssence(postId, isEssence, adminId) {
    return request.post(`/admin/community/posts/${postId}/essence`, null, {
      params: { isEssence, adminId }
    })
  },
  
  // 查询待审核帖子
  getPendingPosts(params) {
    return request.get('/admin/community/posts/pending', { params })
  },
  
  // ==================== 评论管理 ====================
  
  // 分页查询评论列表
  getCommentsPage(params) {
    return request.get('/admin/community/comments', { params })
  },
  
  // 查询评论详情
  getCommentDetail(commentId) {
    return request.get(`/admin/community/comments/${commentId}`)
  },
  
  // 审核评论
  auditComment(commentId, auditStatus, auditReason, adminId) {
    return request.post(`/admin/community/comments/${commentId}/audit`, null, {
      params: { auditStatus, auditReason, adminId }
    })
  },
  
  // 批量审核评论
  batchAuditComments(commentIds, auditStatus, auditReason, adminId) {
    return request.post('/admin/community/comments/batch-audit', null, {
      params: { commentIds: commentIds.join(','), auditStatus, auditReason, adminId }
    })
  },
  
  // 删除评论
  deleteComment(commentId, adminId, reason) {
    return request.delete(`/admin/community/comments/${commentId}`, {
      params: { adminId, reason }
    })
  },
  
  // 查询待审核评论
  getPendingComments(params) {
    return request.get('/admin/community/comments/pending', { params })
  },
  
  // ==================== 举报管理 ====================
  
  // 分页查询举报列表
  getReportsPage(params) {
    return request.get('/admin/community/reports', { params })
  },
  
  // 查询举报详情
  getReportDetail(reportId) {
    return request.get(`/admin/community/reports/${reportId}`)
  },
  
  // 处理举报
  handleReport(reportId, status, handleResult, handlerId) {
    return request.post(`/admin/community/reports/${reportId}/handle`, null, {
      params: { status, handleResult, handlerId }
    })
  },
  
  // 批量处理举报
  batchHandleReports(reportIds, status, handleResult, handlerId) {
    return request.post('/admin/community/reports/batch-handle', null, {
      params: { reportIds: reportIds.join(','), status, handleResult, handlerId }
    })
  },
  
  // ==================== 统计功能 ====================
  
  // 获取社区统计数据
  getCommunityStats() {
    return request.get('/admin/community/stats')
  },
  
  // 获取帖子统计数据
  getPostStats() {
    return request.get('/admin/community/stats/posts')
  },
  
  // 获取评论统计数据
  getCommentStats() {
    return request.get('/admin/community/stats/comments')
  },
  
  // 获取举报统计数据
  getReportStats() {
    return request.get('/admin/community/stats/reports')
  },
  
  // 获取用户活跃度统计
  getUserActivityStats(startDate, endDate) {
    return request.get('/admin/community/stats/user-activity', {
      params: { startDate, endDate }
    })
  }
} 