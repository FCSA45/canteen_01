import request from '@/utils/request'

/**
 * 系统通知API - 重构版本
 * 匹配后端NotificationsController的接口规范
 */
export const notificationsAPI = {
  /**
   * 获取通知列表
   * @param {Object} params - 查询参数
   * @param {string} params.userType - 用户类型：all, campus, window_staff, admin
   * @param {string} params.status - 状态：draft, published, archived
   * @param {string} params.type - 通知类型
   * @param {number} params.priority - 优先级：1-低，2-中，3-高
   * @param {string} params.keyword - 搜索关键词
   * @param {number} params.page - 页码
   * @param {number} params.size - 页大小
   */
  getNotificationList(params = {}) {
    return request({
      url: '/admin/notifications/list',
      method: 'get',
      params: {
        page: 1,
        size: 10,
        ...params
      }
    })
  },

  /**
   * 获取通知列表 - 兼容旧接口
   * @param {Object} params - 查询参数
   */
  getList(params = {}) {
    return this.getNotificationList(params)
  },

  /**
   * 获取最近通知
   * @param {string} userType - 用户类型
   * @param {number} limit - 限制数量
   */
  getRecentNotifications(userType = 'admin', limit = 5) {
    return request({
      url: '/admin/notifications/recent',
      method: 'get',
      params: {
        userType,
        limit
      }
    })
  },

  /**
   * 获取未读通知
   * @param {string} userType - 用户类型
   * @param {string} type - 通知类型（可选）
   */
  getUnreadNotifications(userType = 'admin', type = null) {
    const params = { userType }
    if (type) params.type = type
    
    return request({
      url: '/admin/notifications/unread',
      method: 'get',
      params
    })
  },

  /**
   * 获取未读通知数量
   * @param {string} userType - 用户类型
   * @param {string} type - 通知类型（可选）
   */
  getUnreadCount(userType = 'admin', type = null) {
    const params = { userType }
    if (type) params.type = type
    
    return request({
      url: '/admin/notifications/unread/count',
      method: 'get',
      params
    })
  },

  /**
   * 获取通知详情
   * @param {number} id - 通知ID
   */
  getNotificationDetail(id) {
    return request({
      url: `/admin/notifications/${id}`,
      method: 'get'
    })
  },

  /**
   * 获取通知详情 - 兼容旧接口
   * @param {number} id - 通知ID
   */
  getDetail(id) {
    return this.getNotificationDetail(id)
  },

  /**
   * 创建通知
   * @param {Object} data - 通知数据
   * @param {string} data.title - 通知标题
   * @param {string} data.content - 通知内容
   * @param {string} data.type - 通知类型
   * @param {string} data.userType - 用户类型
   * @param {number} data.priority - 优先级
   * @param {string} data.status - 状态
   * @param {string} data.linkType - 链接类型（可选）
   * @param {string} data.linkId - 链接ID（可选）
   * @param {string} data.image - 图片URL（可选）
   * @param {string} data.data - 附加数据JSON（可选）
   * @param {string} data.sendTime - 发送时间（可选）
   */
  createNotification(data) {
    return request({
      url: '/admin/notifications',
      method: 'post',
      data
    })
  },

  /**
   * 创建通知 - 兼容旧接口
   * @param {Object} data - 通知数据
   */
  create(data) {
    return this.createNotification(data)
  },

  /**
   * 更新通知
   * @param {number} id - 通知ID
   * @param {Object} data - 通知数据
   */
  updateNotification(id, data) {
    return request({
      url: `/admin/notifications/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 更新通知 - 兼容旧接口
   * @param {number} id - 通知ID
   * @param {Object} data - 通知数据
   */
  update(id, data) {
    return this.updateNotification(id, data)
  },

  /**
   * 删除通知
   * @param {number} id - 通知ID
   */
  deleteNotification(id) {
    return request({
      url: `/admin/notifications/${id}`,
      method: 'delete'
    })
  },

  /**
   * 删除通知 - 兼容旧接口
   * @param {number} id - 通知ID
   */
  delete(id) {
    return this.deleteNotification(id)
  },

  /**
   * 发布通知
   * @param {number} id - 通知ID
   */
  publishNotification(id) {
    return request({
      url: `/admin/notifications/${id}/publish`,
      method: 'put'
    })
  },

  /**
   * 发送通知 - 兼容旧接口，实际调用发布接口
   * @param {number} id - 通知ID
   * @param {Object} data - 附加数据
   */
  send(id, data = {}) {
    return this.publishNotification(id)
  },

  /**
   * 归档通知
   * @param {number} id - 通知ID
   */
  archiveNotification(id) {
    return request({
      url: `/admin/notifications/${id}/archive`,
      method: 'put'
    })
  },

  /**
   * 标记通知已读
   * @param {number} id - 通知ID
   */
  markAsRead(id) {
    return request({
      url: `/admin/notifications/${id}/read`,
      method: 'put'
    })
  },

  /**
   * 批量标记已读
   * @param {Array} ids - 通知ID列表
   */
  batchMarkAsRead(ids) {
    return request({
      url: '/admin/notifications/batch/read',
      method: 'put',
      data: ids
    })
  },

  /**
   * 批量操作
   * @param {Object} data - 批量操作数据
   * @param {string} data.action - 操作类型：publish, archive, delete
   * @param {Array} data.ids - 通知ID列表
   */
  batchAction(data) {
    let url = ''
    switch (data.action) {
      case 'publish':
        url = '/admin/notifications/batch/publish'
        break
      case 'archive':
        url = '/admin/notifications/batch/archive'
        break
      case 'delete':
        url = '/admin/notifications/batch/delete'
        break
      default:
        throw new Error('不支持的批量操作类型')
    }

    return request({
      url,
      method: 'put',
      data: data.ids
    })
  },

  /**
   * 获取通知统计
   * @param {Object} params - 查询参数
   * @param {string} params.userType - 用户类型（可选）
   * @param {string} params.startDate - 开始日期（可选）
   * @param {string} params.endDate - 结束日期（可选）
   */
  getStatistics(params = {}) {
    return request({
      url: '/admin/notifications/statistics',
      method: 'get',
      params
    })
  },

  /**
   * 获取通知类型统计
   * @param {Object} params - 查询参数
   */
  getTypeStatistics(params = {}) {
    return request({
      url: '/admin/notifications/statistics/type',
      method: 'get',
      params
    })
  },

  /**
   * 获取用户类型统计
   * @param {Object} params - 查询参数
   */
  getUserTypeStatistics(params = {}) {
    return request({
      url: '/admin/notifications/statistics/userType',
      method: 'get',
      params
    })
  },

  /**
   * 清理过期通知
   * @param {Object} params - 清理参数
   * @param {number} params.days - 清理多少天前的通知
   * @param {string} params.status - 要清理的状态
   */
  cleanExpired(params = {}) {
    return request({
      url: '/admin/notifications/clean',
      method: 'delete',
      params
    })
  },

  /**
   * 获取通知模板
   * @param {Object} params - 查询参数
   */
  getTemplates(params = {}) {
    return request({
      url: '/admin/notifications/templates',
      method: 'get',
      params
    })
  },

  /**
   * 创建通知模板
   * @param {Object} data - 模板数据
   */
  createTemplate(data) {
    return request({
      url: '/admin/notifications/templates',
      method: 'post',
      data
    })
  },

  /**
   * 更新通知模板
   * @param {number} id - 模板ID
   * @param {Object} data - 模板数据
   */
  updateTemplate(id, data) {
    return request({
      url: `/admin/notifications/templates/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 删除通知模板
   * @param {number} id - 模板ID
   */
  deleteTemplate(id) {
    return request({
      url: `/admin/notifications/templates/${id}`,
      method: 'delete'
    })
  },

  /**
   * 预览通知
   * @param {Object} data - 预览数据
   */
  preview(data) {
    return request({
      url: '/admin/notifications/preview',
      method: 'post',
      data
    })
  },

  /**
   * 测试发送
   * @param {Object} data - 测试数据
   */
  testSend(data) {
    return request({
      url: '/admin/notifications/test',
      method: 'post',
      data
    })
  },

  /**
   * 取消通知
   * @param {number} id - 通知ID
   * @param {Object} data - 取消原因等数据
   */
  cancel(id, data = {}) {
    return request({
      url: `/admin/notifications/${id}/cancel`,
      method: 'put',
      data
    })
  },

  /**
   * 获取通知日志
   * @param {number} id - 通知ID
   * @param {Object} params - 查询参数
   */
  getLogs(id, params = {}) {
    return request({
      url: `/admin/notifications/${id}/logs`,
      method: 'get',
      params
    })
  },

  /**
   * 重新发送
   * @param {number} id - 通知ID
   * @param {Object} data - 附加数据
   */
  resend(id, data = {}) {
    return request({
      url: `/admin/notifications/${id}/resend`,
      method: 'put',
      data
    })
  },

  /**
   * 全部标记已读
   * @param {Object} params - 参数
   */
  markAllAsRead(params = {}) {
    return request({
      url: '/admin/notifications/read/all',
      method: 'put',
      params
    })
  },

  /**
   * 获取通知接收者
   * @param {number} id - 通知ID
   * @param {Object} params - 查询参数
   */
  getReceivers(id, params = {}) {
    return request({
      url: `/admin/notifications/${id}/receivers`,
      method: 'get',
      params
    })
  },

  /**
   * 导出通知数据
   * @param {Object} params - 导出参数
   */
  export(params = {}) {
    return request({
      url: '/admin/notifications/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  /**
   * 获取通知设置
   */
  getSettings() {
    return request({
      url: '/admin/notifications/settings',
      method: 'get'
    })
  },

  /**
   * 更新通知设置
   * @param {Object} data - 设置数据
   */
  updateSettings(data) {
    return request({
      url: '/admin/notifications/settings',
      method: 'put',
      data
    })
  },

  /**
   * 创建系统广播通知 - 兼容旧接口
   * @param {Object} params - 参数
   * @param {string} params.title - 通知标题
   * @param {string} params.content - 通知内容
   * @param {string} params.type - 通知类型
   * @param {Array<string>} params.targetUserTypes - 目标用户类型列表
   * @param {number} params.priority - 优先级
   * @param {Object} params.data - 附加数据
   */
  createSystemBroadcast(params) {
    const notificationData = {
      title: params.title,
      content: params.content,
      type: params.type || 'system',
      userType: params.targetUserTypes && params.targetUserTypes.length === 1 
        ? params.targetUserTypes[0] 
        : 'all',
      priority: params.priority || 2,
      status: 'published',
      data: params.data ? JSON.stringify(params.data) : null
    }

    return this.createNotification(notificationData)
  },

  /**
   * 获取餐厅列表（供通知发布使用）
   * @returns {Promise} 餐厅列表
   */
  getRestaurants() {
    return request({
      url: '/admin/notifications/restaurants',
      method: 'get'
    })
  }
}

// 兼容旧的导出方式
export const notificationAPI = notificationsAPI

// 默认导出
export default notificationsAPI 