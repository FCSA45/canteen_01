import request from '@/utils/request'

// 用户中心相关接口
export const userAPI = {
  // 获取用户信息
  getUserInfo() {
    return request({
      url: '/api/user/profile',
      method: 'get'
    })
  },

  // 更新用户信息
  updateUserInfo(data) {
    return request({
      url: '/api/user/profile',
      method: 'put',
      data
    })
  },

  // 上传头像
  uploadAvatar(file) {
    const formData = new FormData()
    formData.append('avatar', file)
    return request({
      url: '/api/user/avatar',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 获取账户余额
  getBalance() {
    return request({
      url: '/api/user/balance',
      method: 'get'
    })
  },

  // 获取余额变动记录
  getBalanceHistory(params = {}) {
    return request({
      url: '/api/user/balance/history',
      method: 'get',
      params
    })
  },

  // 充值
  recharge(data) {
    return request({
      url: '/api/user/balance/recharge',
      method: 'post',
      data
    })
  },

  // 提现
  withdraw(data) {
    return request({
      url: '/api/user/balance/withdraw',
      method: 'post',
      data
    })
  },

  // 获取积分信息
  getPoints() {
    return request({
      url: '/api/user/points',
      method: 'get'
    })
  },

  // 获取积分历史
  getPointsHistory(params = {}) {
    return request({
      url: '/api/user/points/history',
      method: 'get',
      params
    })
  },

  // 签到
  checkIn() {
    return request({
      url: '/api/user/checkin',
      method: 'post'
    })
  },

  // 获取签到状态
  getCheckInStatus() {
    return request({
      url: '/api/user/checkin/status',
      method: 'get'
    })
  },

  // 获取收货地址列表
  getAddresses() {
    return request({
      url: '/api/user/addresses',
      method: 'get'
    })
  },

  // 添加收货地址
  addAddress(data) {
    return request({
      url: '/api/user/addresses',
      method: 'post',
      data
    })
  },

  // 更新收货地址
  updateAddress(addressId, data) {
    return request({
      url: `/api/user/addresses/${addressId}`,
      method: 'put',
      data
    })
  },

  // 删除收货地址
  deleteAddress(addressId) {
    return request({
      url: `/api/user/addresses/${addressId}`,
      method: 'delete'
    })
  },

  // 设置默认地址
  setDefaultAddress(addressId) {
    return request({
      url: `/api/user/addresses/${addressId}/default`,
      method: 'put'
    })
  },

  // 获取优惠券列表
  getCoupons(params = {}) {
    return request({
      url: '/api/user/coupons',
      method: 'get',
      params
    })
  },

  // 领取优惠券
  receiveCoupon(couponId) {
    return request({
      url: `/api/user/coupons/${couponId}/receive`,
      method: 'post'
    })
  },

  // 使用优惠券
  useCoupon(couponId, data) {
    return request({
      url: `/api/user/coupons/${couponId}/use`,
      method: 'post',
      data
    })
  },

  // 获取推荐好友列表
  getReferrals(params = {}) {
    return request({
      url: '/api/user/referrals',
      method: 'get',
      params
    })
  },

  // 邀请好友
  inviteFriend(data) {
    return request({
      url: '/api/user/invite',
      method: 'post',
      data
    })
  },

  // 获取邀请记录
  getInviteHistory(params = {}) {
    return request({
      url: '/api/user/invite/history',
      method: 'get',
      params
    })
  },

  // 获取等级信息
  getLevelInfo() {
    return request({
      url: '/api/user/level',
      method: 'get'
    })
  },

  // 获取成就列表
  getAchievements() {
    return request({
      url: '/api/user/achievements',
      method: 'get'
    })
  },

  // 获取消息通知
  getNotifications(params = {}) {
    return request({
      url: '/api/user/notifications',
      method: 'get',
      params
    })
  },

  // 标记消息已读
  markNotificationRead(notificationId) {
    return request({
      url: `/api/user/notifications/${notificationId}/read`,
      method: 'put'
    })
  },

  // 全部标记已读
  markAllNotificationsRead() {
    return request({
      url: '/api/user/notifications/read-all',
      method: 'put'
    })
  },

  // 获取消息设置
  getNotificationSettings() {
    return request({
      url: '/api/user/notification-settings',
      method: 'get'
    })
  },

  // 更新消息设置
  updateNotificationSettings(data) {
    return request({
      url: '/api/user/notification-settings',
      method: 'put',
      data
    })
  },

  // 获取隐私设置
  getPrivacySettings() {
    return request({
      url: '/api/user/privacy-settings',
      method: 'get'
    })
  },

  // 更新隐私设置
  updatePrivacySettings(data) {
    return request({
      url: '/api/user/privacy-settings',
      method: 'put',
      data
    })
  },

  // 反馈建议
  submitFeedback(data) {
    return request({
      url: '/api/user/feedback',
      method: 'post',
      data
    })
  },

  // 获取反馈历史
  getFeedbackHistory(params = {}) {
    return request({
      url: '/api/user/feedback/history',
      method: 'get',
      params
    })
  },

  // 获取帮助中心
  getHelpCenter(params = {}) {
    return request({
      url: '/api/user/help',
      method: 'get',
      params
    })
  },

  // 获取常见问题
  getFAQ(params = {}) {
    return request({
      url: '/api/user/faq',
      method: 'get',
      params
    })
  }
} 