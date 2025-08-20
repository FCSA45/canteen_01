<template>
  <div id="app" class="app-container">
    <router-view v-slot="{ Component }">
      <transition 
        :name="pageTransition" 
        mode="out-in"
        @before-leave="beforeLeave"
        @enter="enter"
        @after-enter="afterEnter">
        <component :is="Component" class="page-content" />
      </transition>
    </router-view>
    
    <!-- 全局错误处理组件 -->
    <global-error-page ref="globalErrorPage" />
  </div>
</template>

<script setup>
import { ref, provide, onMounted, nextTick, computed, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import GlobalErrorPage from '@/components/GlobalErrorPage.vue'

// 页面过渡动画类型
const pageTransition = ref('fade')

// 当前路由
const route = useRoute()

// 路由实例
const router = useRouter()

// 全局错误页面引用
const globalErrorPage = ref(null)

// 提供页面过渡动画类型给子组件
provide('pageTransition', pageTransition)

// 提供全局错误显示方法给子组件
provide('showGlobalError', (options) => {
  globalErrorPage.value?.showError(options)
})

// 优化页面过渡动画性能
const beforeLeave = (el) => {
  // 保存滚动位置
  el._scrollPosition = window.scrollY
  
  // 减少动画计算开销
  document.body.classList.add('page-transitioning')
}

const enter = (el) => {
  // 预先设置初始状态，减少重排
  el.style.opacity = '0'
  
  // 使用 requestAnimationFrame 确保浏览器有足够时间处理初始状态
  requestAnimationFrame(() => {
    requestAnimationFrame(() => {
      el.style.opacity = '1'
    })
  })
}

const afterEnter = (el) => {
  // 移除过渡中标记
  document.body.classList.remove('page-transitioning')
  
  // 恢复滚动位置或滚动到顶部
  if (el._scrollPosition && route.meta.keepScroll) {
    window.scrollTo(0, el._scrollPosition)
  } else {
    window.scrollTo(0, 0)
  }
  
  // 清理
  delete el._scrollPosition
}

// 设置页面过渡动画类型的函数
const setPageTransition = (type) => {
  if (type && typeof type === 'string') {
    pageTransition.value = type
  }
}

// 在全局对象上暴露设置函数，供其他组件调用
window.__VUE_APP_PAGE_TRANSITION = setPageTransition

// 初始化应用主题
const initializeAppTheme = () => {
  // 尝试从localStorage读取主题设置
  const savedThemeSettings = localStorage.getItem('themeSettings')
  if (savedThemeSettings) {
    try {
      const themeSettings = JSON.parse(savedThemeSettings)
      
      // 应用主题色
      if (themeSettings.primaryColor) {
        document.documentElement.style.setProperty('--primary-color', themeSettings.primaryColor)
        
        // 计算主题色的亮色和暗色变体
        const lightenColor = (color, percent) => {
          const num = parseInt(color.replace('#', ''), 16),
            amt = Math.round(2.55 * percent),
            R = (num >> 16) + amt,
            G = (num >> 8 & 0x00FF) + amt,
            B = (num & 0x0000FF) + amt;
          return '#' + (0x1000000 + (R < 255 ? R < 1 ? 0 : R : 255) * 0x10000 +
            (G < 255 ? G < 1 ? 0 : G : 255) * 0x100 +
            (B < 255 ? B < 1 ? 0 : B : 255))
            .toString(16)
            .slice(1);
        }
        
        const darkenColor = (color, percent) => {
          const num = parseInt(color.replace('#', ''), 16),
            amt = Math.round(2.55 * percent),
            R = (num >> 16) - amt,
            G = (num >> 8 & 0x00FF) - amt,
            B = (num & 0x0000FF) - amt;
          return '#' + (0x1000000 + (R > 0 ? R : 0) * 0x10000 +
            (G > 0 ? G : 0) * 0x100 +
            (B > 0 ? B : 0))
            .toString(16)
            .slice(1);
        }
        
        document.documentElement.style.setProperty('--primary-light', lightenColor(themeSettings.primaryColor, 20))
        document.documentElement.style.setProperty('--primary-dark', darkenColor(themeSettings.primaryColor, 20))
      }
      
      // 应用导航背景色
      if (themeSettings.navBackground) {
        document.documentElement.style.setProperty('--nav-background', themeSettings.navBackground)
      }
      
      // 应用内容区背景色
      if (themeSettings.contentBackground) {
        document.documentElement.style.setProperty('--content-background', themeSettings.contentBackground)
      }
      
      // 应用圆角大小
      if (themeSettings.borderRadius) {
        document.documentElement.style.setProperty('--border-radius', `${themeSettings.borderRadius}px`)
      }
      
      // 应用阴影效果
      if (themeSettings.shadowLevel) {
        let shadowValue = '0 2px 12px 0 rgba(0, 0, 0, 0.1)' // 默认值
        switch (themeSettings.shadowLevel) {
          case 'none':
            shadowValue = 'none'
            break
          case 'light':
            shadowValue = '0 2px 8px 0 rgba(0, 0, 0, 0.05)'
            break
          case 'medium':
            shadowValue = '0 4px 16px 0 rgba(0, 0, 0, 0.1)'
            break
          case 'strong':
            shadowValue = '0 8px 24px 0 rgba(0, 0, 0, 0.15)'
            break
        }
        document.documentElement.style.setProperty('--box-shadow', shadowValue)
      }
      
      // 应用明暗模式
      if (themeSettings.mode) {
        if (themeSettings.mode === 'dark') {
          document.documentElement.classList.add('dark-mode')
          document.documentElement.classList.remove('light-mode')
        } else if (themeSettings.mode === 'light') {
          document.documentElement.classList.add('light-mode')
          document.documentElement.classList.remove('dark-mode')
        } else if (themeSettings.mode === 'auto') {
          // 自动模式，根据系统偏好设置
          const prefersDarkMode = window.matchMedia('(prefers-color-scheme: dark)').matches
          if (prefersDarkMode) {
            document.documentElement.classList.add('dark-mode')
            document.documentElement.classList.remove('light-mode')
          } else {
            document.documentElement.classList.add('light-mode')
            document.documentElement.classList.remove('dark-mode')
          }
          
          // 监听系统主题变化
          window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', e => {
            if (e.matches) {
              document.documentElement.classList.add('dark-mode')
              document.documentElement.classList.remove('light-mode')
            } else {
              document.documentElement.classList.add('light-mode')
              document.documentElement.classList.remove('dark-mode')
            }
          })
        }
      }
    } catch (error) {
      console.error('应用主题设置失败:', error)
    }
  }
}

// 监听路由变化，应用页面过渡动画
watch(() => route.meta.transition, (newTransition) => {
  if (newTransition) {
    pageTransition.value = newTransition
  } else {
    // 如果路由没有指定过渡动画，使用默认值
    pageTransition.value = 'fade'
  }
})

onMounted(() => {
  // 初始化应用主题
  initializeAppTheme()
})
</script>

<style>
/* 全局样式 */
html, body {
  margin: 0;
  padding: 0;
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* 应用容器 */
.app-container {
  height: 100vh;
  overflow-x: hidden;
}

/* 页面内容 */
.page-content {
  min-height: 100%;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-enter-active,
.slide-leave-active {
  transition: transform 0.35s ease;
}

.slide-enter-from {
  transform: translateX(30px);
  opacity: 0;
}

.slide-leave-to {
  transform: translateX(-30px);
  opacity: 0;
}

.page-transitioning {
  overflow: hidden;
}

/* 滚动条美化 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
  }

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style> 