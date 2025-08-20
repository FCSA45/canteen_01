/**
 * API请求工具，结合加载状态和错误处理
 */
import { withLoading, withLoadingTimeout } from '@/utils/loading'
import { withErrorHandling, withErrorHandlingAndDefault } from '@/utils/errorHandler'

/**
 * 使用加载状态和错误处理包装API请求
 * @param {Function} apiFn API函数
 * @param {Object} loadingOptions 加载配置选项
 * @param {Object} errorOptions 错误配置选项
 * @returns {Function} 包装后的API函数
 */
export function withLoadingAndError(apiFn, loadingOptions = {}, errorOptions = {}) {
  return async (...args) => {
    return await withErrorHandling(
      async () => await withLoading(
        async () => await apiFn(...args),
        loadingOptions
      ),
      errorOptions
    )
  }
}

/**
 * 使用加载状态和错误处理包装API请求，并返回默认值
 * @param {Function} apiFn API函数
 * @param {*} defaultValue 默认值
 * @param {Object} loadingOptions 加载配置选项
 * @param {Object} errorOptions 错误配置选项
 * @returns {Function} 包装后的API函数
 */
export function withLoadingAndErrorDefault(apiFn, defaultValue = null, loadingOptions = {}, errorOptions = {}) {
  return async (...args) => {
    return await withErrorHandlingAndDefault(
      async () => await withLoading(
        async () => await apiFn(...args),
        loadingOptions
      ),
      defaultValue,
      errorOptions
    )
  }
}

/**
 * 使用超时、加载状态和错误处理包装API请求
 * @param {Function} apiFn API函数
 * @param {number} timeout 超时时间（毫秒）
 * @param {Object} loadingOptions 加载配置选项
 * @param {Object} errorOptions 错误配置选项
 * @returns {Function} 包装后的API函数
 */
export function withTimeoutLoadingAndError(apiFn, timeout = 30000, loadingOptions = {}, errorOptions = {}) {
  return async (...args) => {
    return await withErrorHandling(
      async () => await withLoadingTimeout(
        async () => await apiFn(...args),
        loadingOptions,
        timeout
      ),
      errorOptions
    )
  }
}

/**
 * 使用重试机制包装API请求
 * @param {Function} apiFn API函数
 * @param {number} retries 重试次数
 * @param {number} delay 重试延迟（毫秒）
 * @returns {Function} 包装后的API函数
 */
export function withRetry(apiFn, retries = 3, delay = 1000) {
  return async (...args) => {
    let lastError
    
    for (let i = 0; i <= retries; i++) {
      try {
        return await apiFn(...args)
      } catch (error) {
        lastError = error
        
        // 如果是最后一次重试，则抛出错误
        if (i === retries) {
          throw error
        }
        
        // 延迟后重试
        await new Promise(resolve => setTimeout(resolve, delay))
      }
    }
    
    throw lastError
  }
}

export default {
  withLoadingAndError,
  withLoadingAndErrorDefault,
  withTimeoutLoadingAndError,
  withRetry
} 