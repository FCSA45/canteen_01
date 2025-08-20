import request from '@/utils/request'

/**
 * 通知系统相关API
 */

// 获取通知列表
export function getNotifications(params) {
  return request({
    url: '/student/api/notifications',
    method: 'get',
    params
  })
}

// 获取未读通知数量
export function getUnreadCount() {
  return request({
    url: '/student/api/notifications/unread-count',
    method: 'get'
  })
}

// 标记通知已读
export function markAsRead(notificationId) {
  return request({
    url: `/student/api/notifications/${notificationId}/read`,
    method: 'put'
  })
}

// 批量标记已读
export function markAllAsRead() {
  return request({
    url: '/student/api/notifications/read-all',
    method: 'put'
  })
}

// 删除通知
export function deleteNotification(notificationId) {
  return request({
    url: `/student/api/notifications/${notificationId}`,
    method: 'delete'
  })
}

// 获取系统公告
export function getSystemAnnouncements(params) {
  return request({
    url: '/student/api/notifications/announcements',
    method: 'get',
    params
  })
}

// 订阅推�?
export function subscribePush(data) {
  return request({
    url: '/student/api/notifications/subscribe',
    method: 'post',
    data
  })
}

// 取消订阅推�?
export function unsubscribePush(data) {
  return request({
    url: '/student/api/notifications/unsubscribe',
    method: 'post',
    data
  })
}

// 获取推送设�?
export function getPushSettings() {
  return request({
    url: '/student/api/notifications/push-settings',
    method: 'get'
  })
}

// 更新推送设�?
export function updatePushSettings(data) {
  return request({
    url: '/student/api/notifications/push-settings',
    method: 'put',
    data
  })
}

export default {
  getNotifications,
  getUnreadCount,
  markAsRead,
  markAllAsRead,
  deleteNotification,
  getSystemAnnouncements,
  subscribePush,
  unsubscribePush,
  getPushSettings,
  updatePushSettings
} 
