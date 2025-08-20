import request from '@/utils/request'

/**
 * 用户中心相关API
 */

// 获取用户信息
export function getUserProfile() {
  return request({
    url: '/student/api/user-info/profile',
    method: 'get'
  })
}

// 更新用户信息
export function updateUserProfile(data) {
  return request({
    url: '/student/api/user/profile',
    method: 'put',
    data
  })
}

// 上传头像
export function uploadAvatar(file) {
  const formData = new FormData()
  formData.append('avatar', file)
  return request({
    url: '/student/api/user/avatar',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 获取账户余额
export function getBalance() {
  return request({
    url: '/student/api/user/balance',
    method: 'get'
  })
}

// 获取余额变动记录
export function getBalanceHistory(params) {
  return request({
    url: '/student/api/user/balance/history',
    method: 'get',
    params
  })
}

// 账户充值
export function recharge(data) {
  return request({
    url: '/student/api/user/balance/recharge',
    method: 'post',
    data
  })
}

// 获取积分信息
export function getPoints() {
  return request({
    url: '/student/api/user/points',
    method: 'get'
  })
}

// 获取积分历史
export function getPointsHistory(params) {
  return request({
    url: '/student/api/user/points/history',
    method: 'get',
    params
  })
}

// 每日签到
export function checkIn() {
  return request({
    url: '/student/api/user/checkin',
    method: 'post'
  })
}

// 获取签到状态
export function getCheckInStatus() {
  return request({
    url: '/student/api/user/checkin/status',
    method: 'get'
  })
}

// 获取收货地址列表
export function getAddresses() {
  return request({
    url: '/student/api/user/addresses',
    method: 'get'
  })
}

// 添加收货地址
export function addAddress(data) {
  return request({
    url: '/student/api/user/addresses',
    method: 'post',
    data
  })
}

// 更新收货地址
export function updateAddress(addressId, data) {
  return request({
    url: `/student/api/user/addresses/${addressId}`,
    method: 'put',
    data
  })
}

// 删除收货地址
export function deleteAddress(addressId) {
  return request({
    url: `/student/api/user/addresses/${addressId}`,
    method: 'delete'
  })
}

// 设置默认地址
export function setDefaultAddress(addressId) {
  return request({
    url: `/student/api/user/addresses/${addressId}/default`,
    method: 'put'
  })
}

// 获取优惠券列表
export function getCoupons(params) {
  return request({
    url: '/student/api/user/coupons',
    method: 'get',
    params
  })
}

// 领取优惠券
export function receiveCoupon(couponId) {
  return request({
    url: `/student/api/user/coupons/${couponId}/receive`,
    method: 'post'
  })
}

// 获取消息通知
export function getNotifications(params) {
  return request({
    url: '/student/api/user/notifications',
    method: 'get',
    params
  })
}

// 标记消息已读
export function markNotificationRead(notificationId) {
  return request({
    url: `/student/api/user/notifications/${notificationId}/read`,
    method: 'put'
  })
}

// 全部标记已读
export function markAllNotificationsRead() {
  return request({
    url: '/student/api/user/notifications/read-all',
    method: 'put'
  })
}

// 获取设置信息
export function getUserSettings() {
  return request({
    url: '/student/api/user/settings',
    method: 'get'
  })
}

// 更新设置信息
export function updateUserSettings(data) {
  return request({
    url: '/student/api/user/settings',
    method: 'put',
    data
  })
}

// 获取等级信息
export function getUserLevel() {
  return request({
    url: '/student/api/user/level',
    method: 'get'
  })
}

// 获取成就列表
export function getAchievements() {
  return request({
    url: '/student/api/user/achievements',
    method: 'get'
  })
}

// 提交反馈
export function submitFeedback(data) {
  return request({
    url: '/student/api/user/feedback',
    method: 'post',
    data
  })
}

// 获取反馈历史
export function getFeedbackHistory(params) {
  return request({
    url: '/student/api/user/feedback/history',
    method: 'get',
    params
  })
}

// 删除反馈
export function deleteFeedback(feedbackId) {
  return request({
    url: `/student/api/user/feedback/${feedbackId}`,
    method: 'delete'
  })
}

// 获取帮助中心
export function getHelpCenter(params) {
  return request({
    url: '/student/api/user/help',
    method: 'get',
    params
  })
}

// 获取常见问题
export function getFAQ(params) {
  return request({
    url: '/student/api/user/faq',
    method: 'get',
    params
  })
}

// 邀请好友
export function inviteFriend(data) {
  return request({
    url: '/student/api/user/invite',
    method: 'post',
    data
  })
}

// 获取邀请记录
export function getInviteHistory() {
  return request({
    url: '/student/api/user/invite/history',
    method: 'get'
  })
}

// 获取用户统计
export function getUserStats() {
  return request({
    url: '/student/api/user/stats',
    method: 'get'
  })
}

// 获取用户余额信息
export function getUserBalance(userId) {
  return request({
    url: `/student/api/user-info/${userId}/balance`,
    method: 'get'
  })
}

// 获取用户余额日志（消费记录）
export function getUserBalanceLogs(userId, params = {}) {
  return request({
    url: `/student/api/user-info/${userId}/balance-logs`,
    method: 'get',
    params
  })
}

// 获取用户消费统计
export function getUserConsumptionStats(userId, period = 'month') {
  return request({
    url: `/student/api/user-info/${userId}/consumption-stats`,
    method: 'get',
    params: { period }
  })
}

// 用户充值
export function rechargeBalance(userId, amount, paymentMethod) {
  return request({
    url: `/student/api/user-info/${userId}/recharge`,
    method: 'post',
    params: { amount, paymentMethod }
  })
}

// 检查余额是否充足
export function checkBalanceSufficient(userId, amount) {
  return request({
    url: `/student/api/user-info/${userId}/balance-check`,
    method: 'get',
    params: { amount }
  })
}

// 获取用户收藏列表
export function getUserFavorites(userId, params = {}) {
  return request({
    url: `/student/api/user-info/${userId}/favorites`,
    method: 'get',
    params
  })
}

// 添加收藏
export function addFavorite(userId, targetType, targetId) {
  return request({
    url: `/student/api/user-info/${userId}/favorites`,
    method: 'post',
    params: { targetType, targetId }
  })
}

// 取消收藏
export function removeFavorite(userId, targetType, targetId) {
  return request({
    url: `/student/api/user-info/${userId}/favorites`,
    method: 'delete',
    params: { targetType, targetId }
  })
}

// 检查是否已收藏
export function isFavorited(userId, targetType, targetId) {
  return request({
    url: `/student/api/user-info/${userId}/favorites/check`,
    method: 'get',
    params: { targetType, targetId }
  })
}

// 获取用户收藏统计
export function getUserFavoriteStats(userId) {
  return request({
    url: `/student/api/user-info/${userId}/favorite-stats`,
    method: 'get'
  })
}

// 获取用户历史评价
export function getUserReviews(userId, params = {}) {
  return request({
    url: `/student/api/user-info/${userId}/reviews`,
    method: 'get',
    params
  })
}

/**
 * 检查是否已设置支付密码
 */
export const checkPaymentPassword = () => {
  return request({
    url: '/student/api/user/check-payment-password',
    method: 'GET'
  })
}

/**
 * 发送支付密码验证码
 */
export const sendPaymentCode = (data) => {
  return request({
    url: '/student/api/user/send-payment-code',
    method: 'POST',
    data
  })
}

/**
 * 设置支付密码
 */
export const setPaymentPassword = (data) => {
  return request({
    url: '/student/api/user/set-payment-password',
    method: 'POST',
    data
  })
}

/**
 * 发送忘记支付密码验证码
 */
export const sendForgotPaymentCode = (data) => {
  return request({
    url: '/student/api/user/send-forgot-payment-code',
    method: 'POST',
    data
  })
}

/**
 * 忘记支付密码 - 重置密码
 */
export const forgotPaymentPassword = (data) => {
  return request({
    url: '/student/api/user/forgot-payment-password',
    method: 'post',
    data
  })
}

/**
 * 修改支付密码
 */
export const changePaymentPassword = (data) => {
  return request({
    url: '/student/api/user/change-payment-password',
    method: 'POST',
    data
  })
}

/**
 * 获取未支付订单列表
 */
export function getUnpaidOrders(params) {
  return request({
    url: '/student/api/orders/unpaid',
    method: 'get',
    params
  })
}

/**
 * 取消订单
 */
export function cancelOrder(orderId, reason) {
  return request({
    url: `/student/api/orders/${orderId}/cancel`,
    method: 'post',
    params: { reason }
  })
}

export default {
  getUserProfile,
  updateUserProfile,
  uploadAvatar,
  getBalance,
  getBalanceHistory,
  recharge,
  getPoints,
  getPointsHistory,
  checkIn,
  getCheckInStatus,
  getAddresses,
  addAddress,
  updateAddress,
  deleteAddress,
  setDefaultAddress,
  getCoupons,
  receiveCoupon,
  getNotifications,
  markNotificationRead,
  markAllNotificationsRead,
  getUserSettings,
  updateUserSettings,
  getUserLevel,
  getAchievements,
  submitFeedback,
  getFeedbackHistory,
  deleteFeedback,
  getHelpCenter,
  getFAQ,
  inviteFriend,
  getInviteHistory,
  getUserStats,
  getUserBalance,
  getUserBalanceLogs,
  getUserConsumptionStats,
  rechargeBalance,
  checkBalanceSufficient,
  getUserFavorites,
  addFavorite,
  removeFavorite,
  isFavorited,
  getUserFavoriteStats,
  getUserReviews,
  checkPaymentPassword,
  sendPaymentCode,
  setPaymentPassword,
  changePaymentPassword,
  getUnpaidOrders,
  cancelOrder
} 
