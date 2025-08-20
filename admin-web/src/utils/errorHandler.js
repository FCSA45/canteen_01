import { ElMessage } from 'element-plus'
import router from '@/router'
import { inject } from 'vue'

// 新建错误处理工具
export const errorHandler = {
  // 已处理的错误，避免重复处理
  handledErrors: new Set(),
  
  // 错误计数器，防止短时间内大量错误
  errorCount: 0,
  lastErrorTime: 0,
  maxErrorsPerMinute: 10, // 每分钟最大错误数，降低阈值
  
  // 记录导航错误的次数，如果短时间内太多，说明有严重问题
  navigationErrorCount: 0,
  lastNavigationErrorTime: 0,
  
  // 连续相同错误检测
  consecutiveErrorCount: 0,
  lastErrorSignature: '',
  maxConsecutiveErrors: 3, // 连续相同错误最大数量，降低阈值
  
  // 核心错误处理方法 - 增强版
  handle(error, vm, info) {
    // ===================== 严格入口校验 =====================
    // 1. 检查错误对象有效性
    if (!this.isValidError(error)) {
      // 减少console输出，防止循环
      return
    }
    
    // 2. 检查是否为熔断状态
    if (this.isCircuitBreakerOpen()) {
      // 熔断状态下完全静默
      return
    }
    
    // 3. 错误频率限制检查
    if (!this.checkErrorRateLimit()) {
      // 频率过高时完全静默
      return  
    }
    
    // 4. 生成错误签名并检查重复
    const errorSignature = this.generateErrorSignature(error, vm, info)
    if (this.isDuplicateError(errorSignature)) {
      // 重复错误时完全静默
      return
    }
    
    // ===================== 安全错误处理流程 =====================
    // 只在开发环境且未处于循环状态时才输出详细信息
    if (import.meta.env.MODE === 'development' && this.consecutiveErrorCount < 3) {
      try {
        console.group('🐛 错误处理详情')
        console.error('Error:', error?.message || error)
        console.error('Component:', vm?.$?.type?.name || 'unknown')
        console.error('Info:', info)
        console.groupEnd()
      } catch (consoleError) {
        // console输出失败，直接忽略，防止引发新错误
      }
    }

    try {
      // 特殊错误类型处理
      if (this.shouldIgnoreError(error)) {
        return
      }
      
      // 尝试获取全局错误UI显示函数
      let showGlobalError = null
      
      // 如果在组件上下文中
      if (vm && vm.$) {
        try {
          showGlobalError = vm.$.appContext.provides.showGlobalError
        } catch (e) {
          // 静默处理，防止引发新错误
        }
      }
      
      // 处理导航相关错误
      if (this.isNavigationError(error, info)) {
        this.handleNavigationError(error, showGlobalError)
        return
      }
      
      // 根据错误类型显示不同提示
      if (this.isNetworkError(error)) {
        // 网络错误由API层处理，这里不做额外处理
      } else if (error.response?.status === 401) {
        this.handleAuthError(showGlobalError)
      } else if (error.response?.status === 500) {
        this.handleServerError(error, showGlobalError)
      } else {
        this.handleGenericError(error, showGlobalError)
      }
    } catch (e) {
      // 错误处理器自身出错时，直接启动紧急处理
      this.emergencyHandle()
    }
  },
  
  // ===================== 新增安全校验方法 =====================
  
  // 检查错误对象是否有效
  isValidError(error) {
    // null 或 undefined 错误对象
    if (error === null || error === undefined) {
      return false
    }
    
    // 空字符串错误
    if (error === '' || error === 'undefined' || error === 'null') {
      return false
    }
    
    // 空错误对象
    if (typeof error === 'object' && error !== null) {
      // 检查是否有任何有意义的属性
      const hasMessage = error.message && error.message.trim() !== ''
      const hasStack = error.stack && error.stack.trim() !== ''
      const hasName = error.name && error.name.trim() !== ''
      
      if (!hasMessage && !hasStack && !hasName) {
        return false
      }
    }
    
    return true
  },
  
  // 检查错误频率限制
  checkErrorRateLimit() {
    const now = Date.now()
    
    // 重置计数器（每分钟）
    if (now - this.lastMinuteTimestamp > 60000) {
      this.errorCount = 0
      this.lastMinuteTimestamp = now
    }
    
    this.errorCount++
    return this.errorCount <= this.maxErrorsPerMinute
  },
  
  // 检查是否为重复错误
  isDuplicateError(errorSignature) {
    try {
      // 检查连续相同错误
      if (errorSignature === this.lastErrorSignature) {
        this.consecutiveErrorCount++
        if (this.consecutiveErrorCount >= this.maxConsecutiveErrors) {
          // 启动熔断保护，不再输出任何console信息
          this.scheduleRecovery()
          return true
        }
      } else {
        this.consecutiveErrorCount = 1
        this.lastErrorSignature = errorSignature
      }
      
      // 检查已处理错误集合
      if (this.handledErrors.has(errorSignature)) {
        return true
      }
      
      this.handledErrors.add(errorSignature)
      
      // 限制集合大小，避免内存泄漏
      if (this.handledErrors.size > 50) { // 减小阈值
        const errorArray = Array.from(this.handledErrors)
        // 删除最旧的一半错误
        for (let i = 0; i < Math.floor(errorArray.length / 2); i++) {
          this.handledErrors.delete(errorArray[i])
        }
      }
      
      return false
    } catch (e) {
      // 如果这个方法本身出错，直接返回true以停止处理
      return true
    }
  },
  
  // 检查熔断器状态
  isCircuitBreakerOpen() {
    return this.consecutiveErrorCount >= this.maxConsecutiveErrors
  },
  
  // 紧急处理（兜底机制）
  emergencyHandle() {
    try {
      // 完全静默处理，避免console输出触发新错误
      
      // 强制重置错误计数器
      this.consecutiveErrorCount = this.maxConsecutiveErrors
      this.errorCount = this.maxErrorsPerMinute
      
      // 清理错误缓存
      this.handledErrors.clear()
      
      // 如果DOM可用，显示静态错误提示
      if (typeof document !== 'undefined') {
        const existingAlert = document.getElementById('emergency-error-alert')
        if (!existingAlert) {
          const alertDiv = document.createElement('div')
          alertDiv.id = 'emergency-error-alert'
          alertDiv.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background: #f56c6c;
            color: white;
            padding: 12px 20px;
            border-radius: 4px;
            z-index: 99999;
            font-size: 14px;
            box-shadow: 0 2px 12px rgba(0,0,0,0.3);
          `
          alertDiv.innerHTML = '系统遇到问题，请刷新页面'
          document.body.appendChild(alertDiv)
          
          // 3秒后自动移除
          setTimeout(() => {
            if (alertDiv.parentNode) {
              alertDiv.parentNode.removeChild(alertDiv)
            }
          }, 3000)
        }
      }
    } catch (emergencyError) {
      // 最后的兜底：什么都不做，避免无限循环
    }
  },
  
  // 判断是否应该忽略的错误
  shouldIgnoreError(error) {
    // 安全检查：确保error不为null/undefined
    if (!error) {
      return true // 空错误直接忽略
    }
    
    const ignoredPatterns = [
      'ResizeObserver',
      'Non-Error promise rejection captured',
      'Script error',
      'Network request failed', // 网络错误由API层面处理
      'Loading chunk',
      'timeout'
    ]
    
    // 安全获取错误消息
    const errorMessage = this.safeGetErrorMessage(error)
    return ignoredPatterns.some(pattern => errorMessage.includes(pattern))
  },
  
  // 生成错误唯一标识
  generateErrorSignature(error, vm, info) {
    // 安全获取各个组件
    const errorMsg = this.safeGetErrorMessage(error)
    const componentName = this.safeGetComponentName(vm)
    const infoStr = info || 'unknown'
    const route = this.safeGetCurrentRoute()
    
    return `${errorMsg}_${componentName}_${infoStr}_${route}`.substring(0, 200)
  },
  
  // ===================== 新增安全工具方法 =====================
  
  // 安全获取错误消息
  safeGetErrorMessage(error) {
    try {
      if (typeof error === 'string') {
        return error.trim() || 'unknown'
      }
      if (error && typeof error === 'object') {
        return (error.message || error.toString() || 'unknown').substring(0, 100)
      }
      return 'unknown'
    } catch (e) {
      return 'unknown'
    }
  },
  
  // 安全获取组件名称
  safeGetComponentName(vm) {
    try {
      if (!vm) return 'unknown'
      return vm?.$.type?.name || vm?.constructor?.name || 'unknown'
    } catch (e) {
      return 'unknown'
    }
  },
  
  // 安全获取当前路由
  safeGetCurrentRoute() {
    try {
      return router?.currentRoute?.value?.path || 'unknown'
    } catch (e) {
      return 'unknown'
    }
  },
  
  // 判断是否为导航错误
  isNavigationError(error, info) {
    return info?.includes('render') || 
           info?.includes('router') ||
           error?.message?.includes('navigation')
  },
  
  // 判断是否为网络错误
  isNetworkError(error) {
    return error.name === 'NetworkError' || 
           error.message?.includes('Network Error') ||
           error.code === 'ECONNREFUSED' ||
           error.message?.includes('ECONNREFUSED') ||
           error.message?.includes('fetch')
  },
  
  // 处理导航错误
  handleNavigationError(error, showGlobalError) {
    const now = Date.now()
    
    if (now - this.lastNavigationErrorTime < 3000) {
      this.navigationErrorCount++
    } else {
      this.navigationErrorCount = 1
    }
    
    this.lastNavigationErrorTime = now
    
    if (this.navigationErrorCount >= 3) {
      console.error('多次导航错误，重定向到首页')
      
      if (showGlobalError) {
        showGlobalError({
          type: 'warning',
          title: '页面加载异常',
          message: '遇到多次页面加载错误，即将返回首页',
          onRetry: () => router.push('/admin/home')
        })
      } else {
        ElMessage.error('页面加载异常，正在返回首页')
        router.push('/admin/home')
      }
      
      this.navigationErrorCount = 0
    }
  },
  
  // 处理认证错误
  handleAuthError(showGlobalError) {
    if (showGlobalError) {
      showGlobalError({
        type: 'permission',
        title: '登录已过期',
        message: '您的登录已过期，请重新登录',
        onRetry: () => router.push('/login')
      })
    } else {
      ElMessage.error('登录已过期，请重新登录')
      router.push('/login')
    }
  },
  
  // 处理服务器错误
  handleServerError(error, showGlobalError) {
    if (showGlobalError) {
      showGlobalError({
        type: 'server',
        message: '服务器内部错误，请稍后再试',
        details: error.response?.data,
        showErrorDetails: import.meta.env.MODE === 'development'
      })
    } else {
      ElMessage.error('服务器内部错误，请稍后再试')
    }
    
    // 确保页面不会卡死
    if (router.currentRoute.value.path.includes('/admin/home')) {
      setTimeout(() => {
        window.location.reload()
      }, 2000)
    }
  },
  
  // 处理通用错误
  handleGenericError(error, showGlobalError) {
    // 避免敏感错误信息泄露给用户
    const safeMessage = error.message && error.message.length < 100 ? 
      error.message : '操作失败，请重试'
    
    if (showGlobalError) {
      showGlobalError({
        type: 'unknown',
        message: safeMessage,
        details: import.meta.env.MODE === 'development' ? error.stack : null,
        showErrorDetails: import.meta.env.MODE === 'development'
      })
    } else {
      // 只在开发环境显示详细错误
      if (import.meta.env.MODE === 'development') {
        ElMessage.error(`[DEV] ${safeMessage}`)
      } else {
        ElMessage.error('操作失败，请重试')
      }
    }
  },
  
  // 手动清理错误缓存
  clearErrorCache() {
    this.handledErrors.clear()
    this.errorCount = 0
    this.navigationErrorCount = 0
    
    // 重置熔断器状态
    this.consecutiveErrorCount = 0
    this.lastErrorSignature = ''
    this.lastMinuteTimestamp = Date.now()
    
    console.info('✅ 错误缓存和熔断器状态已重置')
  },
  
  // 智能恢复机制 - 在一段时间后自动重置熔断器
  scheduleRecovery() {
    if (this.recoveryTimeout) {
      clearTimeout(this.recoveryTimeout)
    }
    
    this.recoveryTimeout = setTimeout(() => {
      if (this.isCircuitBreakerOpen()) {
        console.info('🔄 自动重置熔断器状态')
        this.consecutiveErrorCount = 0
        this.lastErrorSignature = ''
      }
    }, 30000) // 30秒后尝试恢复
  },
  
  // 获取错误处理器状态（用于调试）
  getStatus() {
    return {
      handledErrorsCount: this.handledErrors.size,
      errorCount: this.errorCount,
      navigationErrorCount: this.navigationErrorCount,
      consecutiveErrorCount: this.consecutiveErrorCount,
      isCircuitBreakerOpen: this.isCircuitBreakerOpen(),
      lastErrorSignature: this.lastErrorSignature
    }
  }
}

// 为组件外部提供使用的错误处理包装函数
export function useErrorHandler() {
  const showGlobalError = inject('showGlobalError', null)
  
  return {
    handleError: (error, info) => errorHandler.handle(error, null, info),
    showGlobalError,
    clearErrorCache: () => errorHandler.clearErrorCache()
  }
} 