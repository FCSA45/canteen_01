/**
 * 全局加载状态服务
 */
import { ElLoading } from 'element-plus'

/**
 * 默认配置
 */
const defaultOptions = {
  lock: true,
  text: '加载中...',
  background: 'rgba(0, 0, 0, 0.7)'
}

/**
 * 显示全屏加载
 * @param {Object} options 配置选项
 * @returns {Object} 加载实例
 */
export function showLoading(options = {}) {
  return ElLoading.service({
    ...defaultOptions,
    ...options
  })
}

/**
 * 包装异步函数，自动显示和关闭加载状态
 * @param {Function} asyncFn 异步函数
 * @param {Object} options 加载配置选项
 * @returns {Promise} 返回异步函数的结果
 */
export async function withLoading(asyncFn, options = {}) {
  const loading = showLoading(options)
  try {
    return await asyncFn()
  } finally {
    loading.close()
  }
}

/**
 * 创建带有超时的加载状态
 * @param {Function} asyncFn 异步函数
 * @param {Object} options 配置选项
 * @param {number} timeout 超时时间（毫秒）
 * @returns {Promise} 返回异步函数的结果
 */
export async function withLoadingTimeout(asyncFn, options = {}, timeout = 30000) {
  const loading = showLoading(options)
  
  // 创建超时Promise
  const timeoutPromise = new Promise((_, reject) => {
    setTimeout(() => {
      reject(new Error('请求超时'))
    }, timeout)
  })
  
  try {
    // 使用Promise.race竞争，谁先完成就返回谁的结果
    return await Promise.race([asyncFn(), timeoutPromise])
  } finally {
    loading.close()
  }
}

export default {
  showLoading,
  withLoading,
  withLoadingTimeout
} 