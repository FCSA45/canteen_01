/**
 * 订单相关工具函数
 */

// 订单状态映射
export const ORDER_STATUS_MAP = {
  'pending_payment': '待支付',
  'paid': '已支付',
  'ordered': '已接单',
  'preparing': '制作中',
  'ready': '待取餐',
  'completed': '已完成',
  'cancelled': '已取消',
  'refunded': '已退款'
}

// 订单状态类型映射（用于Element UI标签类型）
export const ORDER_STATUS_TYPE_MAP = {
  'pending_payment': 'warning',
  'paid': 'info',
  'ordered': 'info',
  'preparing': 'primary',
  'ready': 'success',
  'completed': 'success',
  'cancelled': 'info',
  'refunded': 'warning'
}

// 支付状态映射
export const PAYMENT_STATUS_MAP = {
  'unpaid': '未支付',
  'paid': '已支付',
  'refunded': '已退款',
  'refunding': '退款中'
}

// 就餐方式映射
export const MEAL_TYPE_MAP = {
  'dine_in': '堂食',
  'take_out': '打包'
}

// 支付方式映射
export const PAYMENT_METHOD_MAP = {
  'balance': '余额支付',
  'wechat': '微信支付',
  'alipay': '支付宝'
}

/**
 * 获取订单状态标签
 * @param {string} status 订单状态
 * @returns {string} 状态标签
 */
export function getOrderStatusLabel(status) {
  return ORDER_STATUS_MAP[status] || status
}

/**
 * 格式化订单状态（别名函数，兼容OrderList组件）
 * @param {string} status 订单状态
 * @returns {string} 状态标签
 */
export function formatOrderStatus(status) {
  return getOrderStatusLabel(status)
}

/**
 * 获取订单状态标签类型
 * @param {string} status 订单状态
 * @returns {string} 标签类型
 */
export function getOrderStatusType(status) {
  return ORDER_STATUS_TYPE_MAP[status] || 'info'
}

/**
 * 获取支付状态标签
 * @param {string} status 支付状态
 * @returns {string} 支付状态标签
 */
export function getPaymentStatusLabel(status) {
  return PAYMENT_STATUS_MAP[status] || status
}

/**
 * 获取就餐方式标签
 * @param {string} type 就餐方式
 * @returns {string} 就餐方式标签
 */
export function getMealTypeLabel(type) {
  return MEAL_TYPE_MAP[type] || type
}

/**
 * 获取支付方式标签
 * @param {string} method 支付方式
 * @returns {string} 支付方式标签
 */
export function getPaymentMethodLabel(method) {
  return PAYMENT_METHOD_MAP[method] || method
}

/**
 * 判断订单是否可以取消
 * @param {string} status 订单状态
 * @returns {boolean} 是否可以取消
 */
export function canCancelOrder(status) {
  return ['pending_payment', 'paid', 'ordered', 'preparing'].includes(status)
}

/**
 * 判断订单是否可以确认收货
 * @param {string} status 订单状态
 * @returns {boolean} 是否可以确认收货
 */
export function canConfirmOrder(status) {
  return status === 'ready'
}

/**
 * 判断订单是否可以重新下单
 * @param {string} status 订单状态
 * @returns {boolean} 是否可以重新下单
 */
export function canReorderOrder(status) {
  return ['completed', 'cancelled'].includes(status)
}

/**
 * 判断订单是否可以评价
 * @param {string} status 订单状态
 * @returns {boolean} 是否可以评价
 */
export function canReviewOrder(status) {
  return status === 'completed'
}

/**
 * 获取订单进度步骤
 * @param {string} status 订单状态
 * @returns {number} 进度步骤
 */
export function getOrderProgressStep(status) {
  const steps = {
    'pending_payment': 0,
    'paid': 1,
    'ordered': 1,
    'preparing': 2,
    'ready': 3,
    'completed': 4,
    'cancelled': -1,
    'refunded': -1
  }
  return steps[status] || 0
}

/**
 * 格式化金额
 * @param {number} amount 金额
 * @returns {string} 格式化后的金额
 */
export function formatAmount(amount) {
  if (typeof amount !== 'number') {
    return '¥0.00'
  }
  return `¥${amount.toFixed(2)}`
}

/**
 * 格式化价格（别名函数，兼容OrderList组件）
 * @param {number} price 价格
 * @returns {string} 格式化后的价格
 */
export function formatPrice(price) {
  return formatAmount(price)
}

/**
 * 格式化日期时间
 * @param {string|Date} datetime 日期时间
 * @returns {string} 格式化后的日期时间
 */
export function formatDateTime(datetime) {
  if (!datetime) return ''
  
  const date = new Date(datetime)
  if (isNaN(date.getTime())) return ''
  
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

/**
 * 格式化日期
 * @param {string|Date} date 日期
 * @returns {string} 格式化后的日期
 */
export function formatDate(date) {
  if (!date) return ''
  
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  
  return `${year}-${month}-${day}`
}

/**
 * 计算订单项总价
 * @param {Array} items 订单项列表
 * @returns {number} 总价
 */
export function calculateOrderTotal(items) {
  if (!Array.isArray(items)) return 0
  
  return items.reduce((total, item) => {
    const price = parseFloat(item.price) || 0
    const quantity = parseInt(item.quantity) || 0
    return total + (price * quantity)
  }, 0)
}

/**
 * 生成订单分享文本
 * @param {Object} order 订单对象
 * @returns {string} 分享文本
 */
export function generateShareText(order) {
  return `我在${order.canteenName}的${order.windowName}点了美食，订单号：${order.orderNumber}，总计${formatAmount(order.totalAmount)}，快来一起品尝吧！`
}

export default {
  ORDER_STATUS_MAP,
  ORDER_STATUS_TYPE_MAP,
  PAYMENT_STATUS_MAP,
  MEAL_TYPE_MAP,
  PAYMENT_METHOD_MAP,
  getOrderStatusLabel,
  getOrderStatusType,
  getPaymentStatusLabel,
  getMealTypeLabel,
  getPaymentMethodLabel,
  canCancelOrder,
  canConfirmOrder,
  canReorderOrder,
  canReviewOrder,
  getOrderProgressStep,
  formatAmount,
  formatDateTime,
  formatDate,
  calculateOrderTotal,
  generateShareText
} 