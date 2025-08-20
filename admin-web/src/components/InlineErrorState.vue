<template>
  <div class="inline-error-container" :class="{ 'is-card': asCard }">
    <div class="inline-error-content">
      <el-icon :size="iconSize" class="inline-error-icon">
        <component :is="iconType" />
      </el-icon>
      
      <div class="inline-error-text">
        <h3 class="inline-error-title">{{ title }}</h3>
        <p class="inline-error-message">{{ message }}</p>
      </div>
      
      <div class="inline-error-actions">
        <el-button v-if="showRetry" :size="buttonSize" @click="$emit('retry')" type="primary">
          <el-icon><Refresh /></el-icon> 重试
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { 
  Warning, 
  CircleClose, 
  Connection, 
  InfoFilled,
  Refresh
} from '@element-plus/icons-vue'

const props = defineProps({
  // 错误类型: 'network', 'server', 'empty', 'warning'
  type: {
    type: String,
    default: 'network'
  },
  // 自定义标题
  title: {
    type: String,
    default: ''
  },
  // 自定义消息
  message: {
    type: String,
    default: ''
  },
  // 是否显示重试按钮
  showRetry: {
    type: Boolean,
    default: true
  },
  // 是否显示为卡片样式
  asCard: {
    type: Boolean,
    default: false
  },
  // 组件大小
  size: {
    type: String,
    default: 'default', // 'small', 'default', 'large'
    validator: (val) => ['small', 'default', 'large'].includes(val)
  }
})

const emit = defineEmits(['retry'])

// 根据错误类型计算图标
const iconType = computed(() => {
  switch (props.type) {
    case 'network':
      return Connection
    case 'server':
      return CircleClose
    case 'warning':
      return Warning
    default:
      return InfoFilled
  }
})

// 根据size计算图标大小
const iconSize = computed(() => {
  switch (props.size) {
    case 'small': return 24
    case 'large': return 40
    default: return 32
  }
})

// 根据size计算按钮大小
const buttonSize = computed(() => {
  switch (props.size) {
    case 'small': return 'small'
    case 'large': return 'default'
    default: return 'small'
  }
})
</script>

<style scoped>
.inline-error-container {
  width: 100%;
  padding: 20px;
  border-radius: 4px;
  background-color: var(--el-fill-color-light);
}

.inline-error-container.is-card {
  box-shadow: var(--el-box-shadow-light);
  background-color: var(--el-bg-color);
}

.inline-error-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.inline-error-icon {
  color: var(--el-color-error);
  margin-right: 16px;
  flex-shrink: 0;
}

.inline-error-text {
  flex-grow: 1;
}

.inline-error-title {
  font-size: 16px;
  margin: 0 0 4px 0;
  color: var(--el-text-color-primary);
}

.inline-error-message {
  font-size: 14px;
  margin: 0;
  color: var(--el-text-color-secondary);
}

.inline-error-actions {
  margin-left: 16px;
  flex-shrink: 0;
}

/* 响应式样式 */
@media (max-width: 576px) {
  .inline-error-content {
    flex-direction: column;
    text-align: center;
  }
  
  .inline-error-icon {
    margin-right: 0;
    margin-bottom: 12px;
  }
  
  .inline-error-actions {
    margin-left: 0;
    margin-top: 12px;
  }
}
</style> 