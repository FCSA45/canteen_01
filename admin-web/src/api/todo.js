import request from '@/utils/request'

export const todoAPI = {
  // 获取待办事项列表
  getList(params = {}) {
    return request({
      url: '/admin/todos',
      method: 'get',
      params
    })
  },

  // 获取待办事项详情
  getDetail(id) {
    return request({
      url: `/admin/todos/${id}`,
      method: 'get'
    })
  },

  // 创建待办事项
  add(data) {
    return request({
      url: '/admin/todos',
      method: 'post',
      data
    })
  },

  // 更新待办事项
  update(id, data) {
    return request({
      url: `/admin/todos/${id}`,
      method: 'put',
      data
    })
  },

  // 删除待办事项
  delete(id) {
    return request({
      url: `/admin/todos/${id}`,
      method: 'delete'
    })
  },

  // 完成待办事项
  complete(id, data = {}) {
    return request({
      url: `/admin/todos/${id}/complete`,
      method: 'put',
      data
    })
  },

  // 批量操作待办事项
  batchAction(data) {
    return request({
      url: '/admin/todos/batch',
      method: 'post',
      data
    })
  },

  // 获取待办事项统计
  getStatistics(params = {}) {
    return request({
      url: '/admin/todos/statistics',
      method: 'get',
      params
    })
  },

  // 添加评论
  addComment(id, data) {
    return request({
      url: `/admin/todos/${id}/comments`,
      method: 'post',
      data
    })
  },

  // 获取评论列表
  getComments(id, params = {}) {
    return request({
      url: `/admin/todos/${id}/comments`,
      method: 'get',
      params
    })
  },

  // 删除评论
  deleteComment(todoId, commentId) {
    return request({
      url: `/admin/todos/${todoId}/comments/${commentId}`,
      method: 'delete'
    })
  },

  // 更新进度
  updateProgress(id, data) {
    return request({
      url: `/admin/todos/${id}/progress`,
      method: 'put',
      data
    })
  },

  // 分配待办事项
  assign(id, data) {
    return request({
      url: `/admin/todos/${id}/assign`,
      method: 'put',
      data
    })
  },

  // 更改优先级
  updatePriority(id, data) {
    return request({
      url: `/admin/todos/${id}/priority`,
      method: 'put',
      data
    })
  },

  // 设置截止时间
  setDeadline(id, data) {
    return request({
      url: `/admin/todos/${id}/deadline`,
      method: 'put',
      data
    })
  },

  // 获取操作日志
  getLogs(id, params = {}) {
    return request({
      url: `/admin/todos/${id}/logs`,
      method: 'get',
      params
    })
  },

  // 获取我的待办事项
  getMyTodos(params = {}) {
    return request({
      url: '/admin/todos/my',
      method: 'get',
      params
    })
  },

  // 获取我创建的待办事项
  getCreatedByMe(params = {}) {
    return request({
      url: '/admin/todos/created-by-me',
      method: 'get',
      params
    })
  },

  // 获取已过期的待办事项
  getOverdue(params = {}) {
    return request({
      url: '/admin/todos/overdue',
      method: 'get',
      params
    })
  },

  // 获取待办事项分类
  getCategories() {
    return request({
      url: '/admin/todos/categories',
      method: 'get'
    })
  },

  // 获取负责人列表
  getAssignees(params = {}) {
    return request({
      url: '/admin/todos/assignees',
      method: 'get',
      params
    })
  },

  // 搜索待办事项
  search(params) {
    return request({
      url: '/admin/todos/search',
      method: 'get',
      params
    })
  },

  // 克隆待办事项
  clone(id, data = {}) {
    return request({
      url: `/admin/todos/${id}/clone`,
      method: 'post',
      data
    })
  },

  // 上传附件
  uploadAttachment(id, file) {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: `/admin/todos/${id}/attachments`,
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 删除附件
  deleteAttachment(id, attachmentId) {
    return request({
      url: `/admin/todos/${id}/attachments/${attachmentId}`,
      method: 'delete'
    })
  },

  // 导出待办事项
  export(params = {}) {
    return request({
      url: '/admin/todos/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 获取待办事项模板
  getTemplates(params = {}) {
    return request({
      url: '/admin/todos/templates',
      method: 'get',
      params
    })
  },

  // 从模板创建待办事项
  createFromTemplate(templateId, data = {}) {
    return request({
      url: `/admin/todos/templates/${templateId}/create`,
      method: 'post',
      data
    })
  },

  // 获取相关待办事项
  getRelated(id, params = {}) {
    return request({
      url: `/admin/todos/${id}/related`,
      method: 'get',
      params
    })
  },

  // 设置提醒
  setReminder(id, data) {
    return request({
      url: `/admin/todos/${id}/reminder`,
      method: 'put',
      data
    })
  },

  // 取消提醒
  cancelReminder(id) {
    return request({
      url: `/admin/todos/${id}/reminder`,
      method: 'delete'
    })
  }
} 