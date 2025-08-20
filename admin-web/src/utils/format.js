/**
 * 格式化工具类
 */
export const formatUtils = {
  /**
   * 格式化金额
   * @param {number} amount 金额
   * @param {number} decimals 小数位数
   */
  formatAmount(amount, decimals = 2) {
    return Number(amount).toFixed(decimals)
  },

  /**
   * 格式化百分比
   * @param {number} value 值
   * @param {number} total 总数
   */
  formatPercentage(value, total) {
    if (!total) return '0%'
    return Math.round((value / total) * 100) + '%'
  },

  /**
   * 格式化营业时间
   * @param {string} time 时间字符串 "HH:mm-HH:mm"
   */
  formatBusinessHours(time) {
    if (!time) return '-'
    const [start, end] = time.split('-')
    return `${start || '00:00'} - ${end || '00:00'}`
  },

  /**
   * 格式化订单状态
   */
  formatOrderStatus(status) {
    const statusMap = {
      pending: '待处理',
      processing: '处理中',
      completed: '已完成',
      cancelled: '已取消'
    }
    return statusMap[status] || status
  },

  /**
   * 获取状态标签类型
   */
  getStatusType(status) {
    const typeMap = {
      pending: 'warning',
      processing: 'primary',
      completed: 'success',
      cancelled: 'info'
    }
    return typeMap[status] || 'default'
  }
} 