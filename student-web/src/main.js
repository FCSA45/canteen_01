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
import { useUserStore } from './stores/user'

const app = createApp(App)
const pinia = createPinia()

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 全局注册 Element Plus
app.use(ElementPlus, {
  locale: zhCn
})

// 全局错误处理
app.config.errorHandler = (err, vm, info) => {
  // 忽略 ResizeObserver 错误
  if (err.message?.includes('ResizeObserver')) {
    return
  }
  errorHandler.handle(err, vm, info)
}

// 浏览器错误处理
window.onerror = (msg, src, line, col, error) => {
  // 忽略 ResizeObserver 错误
  if (msg.includes('ResizeObserver')) {
    return true
  }
  errorHandler.handle(error || new Error(msg))
  return true
}

// 注册全局路由钩子来优化页面切换速度
router.beforeEach((to, from, next) => {
  // 添加页面离开动画类
  if (from.name) {
    document.body.classList.add('page-transitioning')
  }
  next()
})

router.afterEach(() => {
  // 移除页面过渡动画类，使用requestAnimationFrame确保过渡平滑
  requestAnimationFrame(() => {
    document.body.classList.remove('page-transitioning')
  })
})

app.use(store)
app.use(pinia)
app.use(router)

// 初始化用户Store
const userStore = useUserStore()
userStore.initUserInfo()

// CSS for transitions
const style = document.createElement('style')
style.innerHTML = `
  .page-transitioning {
    pointer-events: none;
  }

  .fade-enter-active,
  .fade-leave-active,
  .slide-left-enter-active,
  .slide-left-leave-active,
  .slide-right-enter-active,
  .slide-right-leave-active {
    will-change: transform, opacity;
    backface-visibility: hidden;
  }
`
document.head.appendChild(style)

app.mount('#app') 