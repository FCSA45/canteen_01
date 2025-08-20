import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { errorHandler } from './utils/errorHandler'
import { registerErrorHandlers } from './utils/request'
import { ElMessage } from 'element-plus'

// 初始化运行时配置
if (typeof window !== 'undefined' && !window.RUNTIME_CONFIG) {
  window.RUNTIME_CONFIG = {
    NODE_ENV: import.meta.env.MODE || 'development'
  }
  console.log('🚀 Runtime config initialized:', window.RUNTIME_CONFIG)
}

// 开发环境调试工具
if (import.meta.env.MODE === 'development') {
  window.debugHelpers = {
    clearErrorCache: () => errorHandler.clearErrorCache(),
    showErrorStats: () => {
      console.log('📊 错误处理器状态:', errorHandler.getStatus())
    },
    resetCircuitBreaker: () => {
      errorHandler.consecutiveErrorCount = 0
      errorHandler.lastErrorSignature = ''
      errorHandler.errorCount = 0
      console.log('🔄 熔断器已手动重置')
    },
    forceCircuitBreaker: () => {
      errorHandler.consecutiveErrorCount = errorHandler.maxConsecutiveErrors
      console.log('🔥 熔断器已强制开启')
    },
    toggleErrorDebug: () => {
      window.ERROR_DEBUG = !window.ERROR_DEBUG
      console.log('错误调试模式:', window.ERROR_DEBUG ? '开启' : '关闭')
    },
    // 新增：强制停止全局错误
    stopGlobalErrors: () => {
      errorHandler.consecutiveErrorCount = errorHandler.maxConsecutiveErrors + 10
      errorHandler.errorCount = errorHandler.maxErrorsPerMinute + 10
      errorHandler.handledErrors.clear()
      console.log('🛑 全局错误处理已强制停止')
    },
    // 新增：清除页面错误提示
    clearErrorAlerts: () => {
      const alerts = document.querySelectorAll('#emergency-error-alert')
      alerts.forEach(alert => alert.remove())
      console.log('🧹 页面错误提示已清除')
    }
  }
  console.log('🛠️ 调试工具已注册到 window.debugHelpers')
  console.log('📋 可用命令: clearErrorCache(), showErrorStats(), resetCircuitBreaker(), forceCircuitBreaker(), toggleErrorDebug(), stopGlobalErrors(), clearErrorAlerts()')
}

const app = createApp(App)
const pinia = createPinia()

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 全局注册 Element Plus（固定使用中文语言包）
app.use(ElementPlus, {
  locale: zhCn
})

// 全局错误处理 - 增强版
app.config.errorHandler = (err, vm, info) => {
  // 开发环境详细调试（但限制输出频率）
  if (import.meta.env.MODE === 'development' && window.ERROR_DEBUG) {
    try {
      console.group('🐛 Vue错误调试详情')
      console.error('Error:', err?.message || err)
      console.error('Component:', vm?.$?.type?.name || 'unknown')
      console.error('Info:', info)
      console.groupEnd()
    } catch (consoleError) {
      // console出错就忽略，防止循环
    }
  }
  
  // 忽略 ResizeObserver 和其他已知无害错误
  if (err?.message?.includes('ResizeObserver') ||
      err?.message?.includes('Script error') ||
      err?.message?.includes('Non-Error promise rejection')) {
    return
  }
  
  try {
    errorHandler.handle(err, vm, info)
  } catch (handlerError) {
    // 如果错误处理器本身出错，启用静默模式
  }
}

// 浏览器全局错误处理 - 增强版
window.onerror = (msg, src, line, col, error) => {
  // 开发环境调试（限制输出）
  if (import.meta.env.MODE === 'development' && window.ERROR_DEBUG && !msg?.includes('Script error')) {
    try {
      console.group('🐛 浏览器错误调试详情')
      console.error('Message:', msg)
      console.error('Source:', src)
      console.error('Line:', line, 'Column:', col)
      console.groupEnd()
    } catch (consoleError) {
      // console出错就忽略
    }
  }
  
  // 忽略已知无害错误
  if (msg?.includes('ResizeObserver') ||
      msg?.includes('Script error') ||
      msg?.includes('Loading chunk')) {
    return true
  }
  
  try {
    errorHandler.handle(error || new Error(String(msg)))
  } catch (handlerError) {
    // 错误处理器出错时静默
  }
  return true
}

// Promise 拒绝处理
window.addEventListener('unhandledrejection', (event) => {
  // 开发环境调试（限制输出）
  if (import.meta.env.MODE === 'development' && window.ERROR_DEBUG) {
    try {
      console.group('🐛 Promise拒绝调试详情')
      console.error('Reason:', event.reason)
      console.groupEnd()
    } catch (consoleError) {
      // console出错就忽略
    }
  }
  
  // 忽略已知无害的Promise拒绝
  if (event.reason?.message?.includes('Navigation') ||
      event.reason?.message?.includes('AbortError') ||
      event.reason === 'cancel') {
    return
  }
  
  try {
    errorHandler.handle(event.reason instanceof Error ? event.reason : new Error(String(event.reason)))
  } catch (handlerError) {
    // 错误处理器出错时静默
  }
})

app.use(store)
app.use(pinia)
app.use(router)

// 挂载应用
console.log('📱 正在挂载应用...')
const appInstance = app.mount('#app')

// 注册错误处理UI组件（延迟注册，确保组件已挂载）
setTimeout(() => {
  if (appInstance.$refs && appInstance.$refs.globalErrorPage) {
    // 注册全局错误处理UI
    registerErrorHandlers({
      showGlobalError: appInstance.$refs.globalErrorPage.showError
    })
    console.log('✅ 全局错误处理UI已注册')
  } else {
    console.warn('⚠️ 全局错误处理UI组件未找到')
  }
}, 100)
  
// 通知页面应用已加载完成，可以隐藏加载动画
window.dispatchEvent(new Event('app-loaded'))
console.log('🎉 应用挂载完成')

// 开发环境性能监控
if (import.meta.env.MODE === 'development') {
  // 监控路由变化性能
  router.beforeEach((to, from) => {
    console.time(`🚀 路由切换: ${from.path} → ${to.path}`)
    return true
  })
  
  router.afterEach((to, from) => {
    console.timeEnd(`🚀 路由切换: ${from.path} → ${to.path}`)
  })
}