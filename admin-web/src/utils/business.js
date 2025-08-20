import { formatUtils } from './format'
import { dateUtils } from './date'

/**
 * 业务工具类
 */
export const businessUtils = {
  /**
   * 计算窗口营业状态
   */
  calculateWindowStatus(window) {
    if (!window.status || window.status === 'closed') return 'closed'
    
    const now = new Date()
    const currentTime = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
    
    // 检查午餐时间
    const [lunchStart, lunchEnd] = (window.lunch_time || '').split('-')
    if (currentTime >= lunchStart && currentTime <= lunchEnd) return 'open'
    
    // 检查晚餐时间
    const [dinnerStart, dinnerEnd] = (window.dinner_time || '').split('-')
    if (currentTime >= dinnerStart && currentTime <= dinnerEnd) return 'open'
    
    return 'closed'
  },

  /**
   * 计算拥挤程度
   */
  calculateCrowdLevel(current, capacity) {
    const percentage = (current / capacity) * 100
    if (percentage >= 90) return { type: 'danger', label: '非常拥挤' }
    if (percentage >= 70) return { type: 'warning', label: '较为拥挤' }
    if (percentage >= 40) return { type: 'success', label: '适中' }
    return { type: 'info', label: '空闲' }
  },

  /**
   * 获取菜品分类标签类型
   */
  getCategoryTagType(category) {
    const typeMap = {
      '主食': 'danger',
      '小炒': 'warning',
      '汤类': 'info',
      '饮品': 'success'
    }
    return typeMap[category] || 'default'
  },

  /**
   * 处理订单统计数据
   */
  processOrderStats(orders) {
    return {
      totalAmount: orders.reduce((sum, order) => sum + order.total_amount, 0),
      totalOrders: orders.length,
      avgAmount: orders.length ? orders.reduce((sum, order) => sum + order.total_amount, 0) / orders.length : 0,
      completionRate: formatUtils.formatPercentage(
        orders.filter(o => o.status === 'completed').length,
        orders.length
      )
    }
  }
} 