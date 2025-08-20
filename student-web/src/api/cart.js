import request from '@/utils/request'

/**
 * 购物车相关API
 */

// 获取用户所有购物车
export function getCartList() {
  return request({
    url: '/student/api/cart/list',
    method: 'get'
  })
}

// 获取指定餐厅的购物车
export function getCartByRestaurant(restaurantId) {
  return request({
    url: `/student/api/cart/restaurant/${restaurantId}`,
    method: 'get'
  })
}

// 添加商品到购物车
export function addToCart(data) {
  return request({
    url: '/student/api/cart/add',
    method: 'post',
    data
  })
}

// 更新购物车商品数量
export function updateCartItemQuantity(cartItemId, quantity) {
  return request({
    url: `/student/api/cart/item/${cartItemId}/quantity`,
    method: 'put',
    params: { quantity }
  })
}

// 删除购物车商品
export function removeCartItem(cartItemId) {
  return request({
    url: `/student/api/cart/item/${cartItemId}`,
    method: 'delete'
  })
}

// 清空指定餐厅的购物车
export function clearCart(restaurantId) {
  return request({
    url: `/student/api/cart/restaurant/${restaurantId}`,
    method: 'delete'
  })
}

// 清空用户所有购物车
export function clearAllCarts() {
  return request({
    url: '/student/api/cart/clear-all',
    method: 'delete'
  })
}

// 以下是扩展API，暂时保留但可能需要后端支持
// 获取购物车统计
export function getCartSummary() {
  return request({
    url: '/student/api/cart/summary',
    method: 'get'
  })
}

// 检查库存
export function checkCartStock(data) {
  return request({
    url: '/student/api/cart/check-stock',
    method: 'post',
    data
  })
}

// 购物车同步
export function syncCart(data) {
  return request({
    url: '/student/api/cart/sync',
    method: 'post',
    data
  })
}

// 合并购物车
export function mergeCart(data) {
  return request({
    url: '/student/api/cart/merge',
    method: 'post',
    data
  })
}

// 获取推荐商品
export function getCartRecommendations(params) {
  return request({
    url: '/student/api/cart/recommendations',
    method: 'get',
    params
  })
}

// 计算配送费
export function calculateDeliveryFee(data) {
  return request({
    url: '/student/api/cart/delivery-fee',
    method: 'post',
    data
  })
}

// 应用优惠券
export function applyCoupon(data) {
  return request({
    url: '/student/api/cart/apply-coupon',
    method: 'post',
    data
  })
}

// 移除优惠券
export function removeCoupon() {
  return request({
    url: '/student/api/cart/remove-coupon',
    method: 'delete'
  })
}

// 获取可用优惠券
export function getAvailableCoupons() {
  return request({
    url: '/student/api/cart/available-coupons',
    method: 'get'
  })
}

// 预下单验证
export function preOrder(data) {
  return request({
    url: '/student/api/cart/pre-order',
    method: 'post',
    data
  })
}

// 选择配送地址
export function selectDeliveryAddress(data) {
  return request({
    url: '/student/api/cart/delivery-address',
    method: 'post',
    data
  })
}

// 设置备注信息
export function setCartRemark(data) {
  return request({
    url: '/student/api/cart/remark',
    method: 'post',
    data
  })
}

export default {
  getCartList,
  getCartByRestaurant,
  addToCart,
  updateCartItemQuantity,
  removeCartItem,
  clearCart,
  clearAllCarts,
  getCartSummary,
  checkCartStock,
  syncCart,
  mergeCart,
  getCartRecommendations,
  calculateDeliveryFee,
  applyCoupon,
  removeCoupon,
  getAvailableCoupons,
  preOrder,
  selectDeliveryAddress,
  setCartRemark
} 
