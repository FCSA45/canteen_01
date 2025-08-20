import { ref } from 'vue'

/**
 * 简单的事件总线，用于组件间通信
 */
class EventBus {
  constructor() {
    this.events = {}
    this.pendingOrdersCount = ref(0)
  }

  on(event, callback) {
    if (!this.events[event]) {
      this.events[event] = []
    }
    this.events[event].push(callback)
  }

  off(event, callback) {
    if (!this.events[event]) return
    if (!callback) {
      this.events[event] = []
      return
    }
    this.events[event] = this.events[event].filter(cb => cb !== callback)
  }

  emit(event, ...args) {
    if (!this.events[event]) return
    this.events[event].forEach(callback => {
      callback(...args)
    })
  }

  /**
   * 设置待处理订单数量
   * @param {number} count 数量
   */
  setPendingOrdersCount(count) {
    this.pendingOrdersCount.value = count
  }

  /**
   * 获取待处理订单数量
   * @returns {import('vue').Ref<number>} 订单数量的响应式引用
   */
  getPendingOrdersCount() {
    return this.pendingOrdersCount
  }
}

export default new EventBus() 