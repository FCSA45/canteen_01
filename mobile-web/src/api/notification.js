import request from '@/utils/request'

/**
 * 通知推送相关API
 */

// 获取消息通知列表
export function getNotifications(params) {
  return request({
    url: '/api/mobile/notifications/list',
    method: 'get',
    params
  })
}

// 获取未读消息数量
export function getUnreadCount() {
  return request({
    url: '/api/mobile/notifications/unread',
    method: 'get',
    params: {
      windowId: getWindowId()
    }
  })
}

// 标记消息已读
export function markAsRead(notificationId) {
  return request({
    url: `/api/mobile/notifications/${notificationId}/read`,
    method: 'put',
    data: { windowId: getWindowId() }
  })
}

// 批量标记消息已读
export function markBatchAsRead(ids) {
  return request({
    url: '/api/mobile/notifications/batch-read',
    method: 'put',
    data: { 
      notificationIds: ids,
      windowId: getWindowId()
    }
  })
}

// 全部标记已读
export function markAllAsRead() {
  return request({
    url: '/api/mobile/notifications/batch-read',
    method: 'put',
    data: { 
      notificationIds: [], // 空数组表示全部标记已读
      windowId: getWindowId()
    }
  })
}

// 删除消息
export function deleteNotification(notificationId) {
  return request({
    url: `/api/mobile/notifications/${notificationId}`,
    method: 'delete',
    data: { windowId: getWindowId() }
  })
}

// 批量删除消息
export function deleteBatchNotifications(ids) {
  return request({
    url: '/api/mobile/notifications/batch',
    method: 'delete',
    data: { 
      notificationIds: ids,
      windowId: getWindowId()
    }
  })
}

// 清空消息
export function clearAllNotifications() {
  return request({
    url: '/api/mobile/notifications/clear-all',
    method: 'delete',
    data: { 
      windowId: getWindowId(),
      onlyRead: false
    }
  })
}

// 获取通知设置
export function getNotificationSettings() {
  return request({
    url: '/api/mobile/notifications/preferences',
    method: 'get',
    params: {
      windowId: getWindowId()
    }
  })
}

// 更新通知设置
export function updateNotificationSettings(data) {
  const payload = {
    ...data,
    windowId: getWindowId()
  };
  
  return request({
    url: '/api/mobile/notifications/preferences',
    method: 'post',
    data: payload
  })
}

// 获取通知统计
export function getNotificationStats() {
  return request({
    url: '/api/mobile/notifications/stats',
    method: 'get',
    params: {
      windowId: getWindowId()
    }
  })
}

// 获取系统公告
export function getSystemAnnouncements(params) {
  return request({
    url: '/api/mobile/notifications/recent',
    method: 'get',
    params: {
      ...params,
      windowId: getWindowId(),
      type: 'system'
    }
  })
}

// 获取活动通知
export function getActivityNotifications(params) {
  return request({
    url: '/api/mobile/notifications/recent',
    method: 'get',
    params: {
      ...params,
      windowId: getWindowId(),
      type: 'activity'
    }
  })
}

// 获取订单通知
export function getOrderNotifications(params) {
  return request({
    url: '/api/mobile/notifications/recent',
    method: 'get',
    params: {
      ...params,
      windowId: getWindowId(),
      type: 'order'
    }
  })
}

// 辅助函数：获取窗口ID
function getWindowId() {
  // 从localStorage或sessionStorage中获取
  return sessionStorage.getItem('windowId') 
    || localStorage.getItem('windowId') 
    || '1'; // 默认值1，实际项目中应该根据登录用户获取
}

export default {
  getNotifications,
  getUnreadCount,
  markAsRead,
  markBatchAsRead,
  markAllAsRead,
  deleteNotification,
  deleteBatchNotifications,
  clearAllNotifications,
  getNotificationSettings,
  updateNotificationSettings,
  getNotificationStats,
  getSystemAnnouncements,
  getActivityNotifications,
  getOrderNotifications
}