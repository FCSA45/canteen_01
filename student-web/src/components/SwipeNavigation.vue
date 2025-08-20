<template>
  <div class="swipe-navigation" ref="container">
    <!-- 滑动容器 -->
    <div 
      class="nav-wrapper"
      ref="wrapper"
      @touchstart="handleTouchStart"
      @touchmove="handleTouchMove"
      @touchend="handleTouchEnd"
      @mousedown="handleMouseDown"
      @mousemove="handleMouseMove"
      @mouseup="handleMouseUp"
      @mouseleave="handleMouseUp"
      @wheel="handleWheel"
      :style="{ transform: `translateX(${translateX}px)` }"
    >
      <!-- 导航项 -->
      <div 
        v-for="(item, index) in items" 
        :key="item.id || index"
        :class="['nav-item', { 
          active: activeItem === (item.id || item.value),
          disabled: item.disabled 
        }]"
        @click="handleItemClick(item, index)"
      >
        <slot name="item" :item="item" :index="index" :active="activeItem === (item.id || item.value)">
          <span class="nav-text">
            <i v-if="item.icon" :class="item.icon"></i>
            {{ item.label || item.name }}
          </span>
        </slot>
      </div>
    </div>
    
    <!-- 滑动指示器（可选） -->
    <div v-if="showIndicator && items.length > visibleCount" class="scroll-indicator">
      <div class="indicator-track">
        <div 
          class="indicator-thumb" 
          :style="{ 
            width: `${indicatorWidth}%`, 
            transform: `translateX(${indicatorPosition}px)` 
          }"
        ></div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'

export default {
  name: 'SwipeNavigation',
  props: {
    // 导航项数据
    items: {
      type: Array,
      required: true,
      default: () => []
    },
    // 当前激活项
    activeItem: {
      type: [String, Number],
      default: null
    },
    // 是否显示滚动指示器
    showIndicator: {
      type: Boolean,
      default: false
    },
    // 是否启用惯性滑动
    enableInertia: {
      type: Boolean,
      default: true
    },
    // 滑动阻尼系数
    damping: {
      type: Number,
      default: 0.8
    },
    // 最小滑动距离触发切换
    threshold: {
      type: Number,
      default: 30
    }
  },
  emits: ['change', 'click'],
  
  setup(props, { emit }) {
    // DOM引用
    const container = ref(null)
    const wrapper = ref(null)
    
    // 滑动状态
    const translateX = ref(0)
    const isDragging = ref(false)
    const startX = ref(0)
    const startY = ref(0)
    const lastTranslateX = ref(0)
    const velocity = ref(0)
    const lastTime = ref(0)
    const maxTranslateX = ref(0)
    const minTranslateX = ref(0)
    
    // 容器尺寸
    const containerWidth = ref(0)
    const wrapperWidth = ref(0)
    const visibleCount = ref(0)
    
    // 计算指示器相关
    const indicatorWidth = computed(() => {
      if (wrapperWidth.value <= containerWidth.value) return 100
      return (containerWidth.value / wrapperWidth.value) * 100
    })
    
    const indicatorPosition = computed(() => {
      if (wrapperWidth.value <= containerWidth.value) return 0
      const maxScroll = wrapperWidth.value - containerWidth.value
      const scrollRatio = Math.abs(translateX.value) / maxScroll
      const maxIndicatorMove = containerWidth.value - (containerWidth.value * indicatorWidth.value / 100)
      return scrollRatio * maxIndicatorMove
    })
    
    // 更新容器尺寸
    const updateDimensions = async () => {
      await nextTick()
      if (container.value && wrapper.value) {
        containerWidth.value = container.value.offsetWidth
        wrapperWidth.value = wrapper.value.scrollWidth
        
        // 计算可见项数量
        const itemWidth = 120 // 估算每项宽度
        visibleCount.value = Math.floor(containerWidth.value / itemWidth)
        
        // 设置滑动范围
        maxTranslateX.value = 0
        minTranslateX.value = Math.min(0, containerWidth.value - wrapperWidth.value)
        
        // 限制当前位置
        limitTranslateX()
      }
    }
    
    // 限制滑动范围
    const limitTranslateX = () => {
      translateX.value = Math.max(minTranslateX.value, Math.min(maxTranslateX.value, translateX.value))
    }
    
    // 平滑动画到指定位置
    const animateToPosition = (targetX, duration = 300) => {
      const startX = translateX.value
      const distance = targetX - startX
      const startTime = Date.now()
      
      const animate = () => {
        const elapsed = Date.now() - startTime
        const progress = Math.min(elapsed / duration, 1)
        
        // 使用easeOutCubic缓动函数
        const easeOutCubic = 1 - Math.pow(1 - progress, 3)
        translateX.value = startX + distance * easeOutCubic
        
        if (progress < 1) {
          requestAnimationFrame(animate)
        } else {
          translateX.value = targetX
        }
      }
      
      requestAnimationFrame(animate)
    }
    
    // 惯性滑动
    const startInertiaScroll = () => {
      if (!props.enableInertia || Math.abs(velocity.value) < 0.1) return
      
      const deceleration = 0.95
      const threshold = 0.1
      
      const animate = () => {
        velocity.value *= deceleration
        translateX.value += velocity.value
        
        // 检查边界
        if (translateX.value > maxTranslateX.value) {
          translateX.value = maxTranslateX.value
          velocity.value = 0
        } else if (translateX.value < minTranslateX.value) {
          translateX.value = minTranslateX.value
          velocity.value = 0
        }
        
        if (Math.abs(velocity.value) > threshold) {
          requestAnimationFrame(animate)
        }
      }
      
      requestAnimationFrame(animate)
    }
    
    // 触摸事件处理
    const handleTouchStart = (e) => {
      isDragging.value = true
      const touch = e.touches[0]
      startX.value = touch.clientX
      startY.value = touch.clientY
      lastTranslateX.value = translateX.value
      velocity.value = 0
      lastTime.value = Date.now()
    }
    
    const handleTouchMove = (e) => {
      if (!isDragging.value) return
      
      const touch = e.touches[0]
      const deltaX = touch.clientX - startX.value
      const deltaY = touch.clientY - startY.value
      
      // 判断是否为水平滑动
      if (Math.abs(deltaX) > Math.abs(deltaY)) {
        e.preventDefault()
        
        const newTranslateX = lastTranslateX.value + deltaX
        translateX.value = newTranslateX
        
        // 计算速度
        const currentTime = Date.now()
        const timeDelta = currentTime - lastTime.value
        if (timeDelta > 0) {
          velocity.value = deltaX / timeDelta * 16 // 转换为60fps
        }
        lastTime.value = currentTime
      }
    }
    
    const handleTouchEnd = () => {
      if (!isDragging.value) return
      isDragging.value = false
      
      // 边界检查
      if (translateX.value > maxTranslateX.value) {
        animateToPosition(maxTranslateX.value)
      } else if (translateX.value < minTranslateX.value) {
        animateToPosition(minTranslateX.value)
      } else if (props.enableInertia) {
        startInertiaScroll()
      }
    }
    
    // 鼠标事件处理（桌面端拖拽）
    const handleMouseDown = (e) => {
      e.preventDefault()
      isDragging.value = true
      startX.value = e.clientX
      lastTranslateX.value = translateX.value
      velocity.value = 0
      lastTime.value = Date.now()
    }
    
    const handleMouseMove = (e) => {
      if (!isDragging.value) return
      
      const deltaX = e.clientX - startX.value
      const newTranslateX = lastTranslateX.value + deltaX
      translateX.value = newTranslateX
      
      // 计算速度
      const currentTime = Date.now()
      const timeDelta = currentTime - lastTime.value
      if (timeDelta > 0) {
        velocity.value = deltaX / timeDelta * 16
      }
      lastTime.value = currentTime
    }
    
    const handleMouseUp = () => {
      if (!isDragging.value) return
      isDragging.value = false
      
      // 边界检查和惯性滑动
      if (translateX.value > maxTranslateX.value) {
        animateToPosition(maxTranslateX.value)
      } else if (translateX.value < minTranslateX.value) {
        animateToPosition(minTranslateX.value)
      } else if (props.enableInertia) {
        startInertiaScroll()
      }
    }
    
    // 鼠标滚轮事件
    const handleWheel = (e) => {
      e.preventDefault()
      const delta = e.deltaX || e.deltaY
      translateX.value -= delta
      limitTranslateX()
    }
    
    // 导航项点击
    const handleItemClick = (item, index) => {
      if (item.disabled) return
      
      emit('change', item, index)
      emit('click', item, index)
      
      // 自动滚动到可见区域
      scrollToItem(index)
    }
    
    // 滚动到指定项
    const scrollToItem = (index) => {
      const itemWidth = 120 // 估算项宽度
      const itemPosition = index * itemWidth
      const itemEnd = itemPosition + itemWidth
      
      let targetX = translateX.value
      
      // 如果项在左侧不可见
      if (itemPosition + translateX.value < 0) {
        targetX = -itemPosition + 20
      }
      // 如果项在右侧不可见
      else if (itemEnd + translateX.value > containerWidth.value) {
        targetX = containerWidth.value - itemEnd - 20
      }
      
      targetX = Math.max(minTranslateX.value, Math.min(maxTranslateX.value, targetX))
      
      if (targetX !== translateX.value) {
        animateToPosition(targetX)
      }
    }
    
    // 窗口大小改变处理
    const handleResize = () => {
      updateDimensions()
    }
    
    // 生命周期
    onMounted(() => {
      updateDimensions()
      window.addEventListener('resize', handleResize)
    })
    
    onUnmounted(() => {
      window.removeEventListener('resize', handleResize)
    })
    
    return {
      container,
      wrapper,
      translateX,
      isDragging,
      visibleCount,
      indicatorWidth,
      indicatorPosition,
      
      handleTouchStart,
      handleTouchMove,
      handleTouchEnd,
      handleMouseDown,
      handleMouseMove,
      handleMouseUp,
      handleWheel,
      handleItemClick,
      updateDimensions
    }
  }
}
</script>

<style scoped>
.swipe-navigation {
  position: relative;
  width: 100%;
  overflow: hidden;
  background: white;
  border-radius: 8px;
  padding: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.nav-wrapper {
  display: flex;
  transition: transform 0.1s ease-out;
  cursor: grab;
  user-select: none;
  -webkit-user-select: none;
  touch-action: pan-y;
  will-change: transform;
}

.nav-wrapper:active {
  cursor: grabbing;
}

.nav-item {
  flex-shrink: 0;
  min-width: 80px;
  padding: 8px 16px;
  margin-right: 8px;
  text-align: center;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
  position: relative;
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  background: transparent;
  border: 1px solid transparent;
}

.nav-item:last-child {
  margin-right: 0;
}

.nav-item:hover:not(.disabled):not(.active) {
  background-color: #f0f2f5;
  transform: translateY(-1px);
}

.nav-item.active {
  color: white;
  background: linear-gradient(135deg, #409eff, #007aff);
  transform: scale(1.05);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
  font-weight: 600;
}

.nav-item.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.nav-text {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.nav-text i {
  font-size: 16px;
}

/* 滚动指示器 */
.scroll-indicator {
  margin-top: 8px;
  height: 3px;
  background-color: #f0f2f5;
  border-radius: 2px;
  overflow: hidden;
}

.indicator-track {
  position: relative;
  width: 100%;
  height: 100%;
}

.indicator-thumb {
  height: 100%;
  background: linear-gradient(90deg, #409eff, #007aff);
  border-radius: 2px;
  transition: transform 0.1s ease-out;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .nav-item {
    min-width: 70px;
    padding: 6px 12px;
    font-size: 13px;
    margin-right: 6px;
  }
  
  .nav-text i {
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .swipe-navigation {
    padding: 2px;
  }
  
  .nav-item {
    min-width: 60px;
    padding: 4px 8px;
    font-size: 12px;
    margin-right: 4px;
  }
  
  .nav-text i {
    font-size: 12px;
  }
}

/* 滑动动画增强 */
@media (prefers-reduced-motion: no-preference) {
  .nav-wrapper {
    transition: transform 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  }
  
  .nav-item {
    transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  }
}

/* 无障碍支持 */
.nav-item:focus {
  outline: 2px solid #409eff;
  outline-offset: 2px;
}

.nav-item:focus:not(.active) {
  background-color: #ecf5ff;
}
</style> 