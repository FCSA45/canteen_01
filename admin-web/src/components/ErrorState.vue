<template>
  <div class="error-state-container">
    <div class="error-state-content">
      <el-icon :size="64" class="error-icon">
        <component :is="iconType" />
      </el-icon>
      
      <h2 class="error-title">{{ title }}</h2>
      <p class="error-message">{{ message }}</p>
      
      <div class="error-actions">
        <el-button v-if="showRetry" type="primary" @click="handleRetry">
          <el-icon><Refresh /></el-icon> 重试
        </el-button>
        
        <el-button v-if="showHome" @click="goHome">
          <el-icon><House /></el-icon> 返回首页
        </el-button>
      </div>

      <div v-if="showDetails && errorDetails" class="error-details">
        <el-collapse>
          <el-collapse-item title="错误详情">
            <pre>{{ errorDetails }}</pre>
          </el-collapse-item>
        </el-collapse>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Warning, 
  CircleClose, 
  Connection, 
  InfoFilled, 
  QuestionFilled,
  Refresh,
  House
} from '@element-plus/icons-vue'

const props = defineProps({
  // 错误类型: 'network', 'server', 'notFound', 'permission', 'unknown'
  type: {
    type: String,
    default: 'unknown'
  },
  // 自定义标题
  customTitle: {
    type: String,
    default: ''
  },
  // 自定义消息
  customMessage: {
    type: String,
    default: ''
  },
  // 错误详情
  errorDetails: {
    type: [String, Object],
    default: null
  },
  // 是否显示重试按钮
  showRetry: {
    type: Boolean,
    default: true
  },
  // 是否显示返回首页按钮
  showHome: {
    type: Boolean,
    default: true
  },
  // 是否显示错误详情
  showDetails: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['retry'])
const router = useRouter()

// 根据错误类型计算图标
const iconType = computed(() => {
  switch (props.type) {
    case 'network':
      return Connection
    case 'server':
      return CircleClose
    case 'notFound':
      return QuestionFilled
    case 'permission':
      return Warning
    default:
      return InfoFilled
  }
})

// 根据错误类型计算标题
const title = computed(() => {
  if (props.customTitle) return props.customTitle
  
  switch (props.type) {
    case 'network':
      return '网络连接错误'
    case 'server':
      return '服务器错误'
    case 'notFound':
      return '资源不存在'
    case 'permission':
      return '无权访问'
    default:
      return '发生错误'
  }
})

// 根据错误类型计算消息
const message = computed(() => {
  if (props.customMessage) return props.customMessage
  
  switch (props.type) {
    case 'network':
      return '无法连接到服务器，请检查网络连接或稍后再试'
    case 'server':
      return '服务器处理请求时出错，请稍后再试'
    case 'notFound':
      return '您请求的资源不存在或已被移除'
    case 'permission':
      return '您没有权限访问此资源'
    default:
      return '应用程序遇到了一个错误，请重试或联系管理员'
  }
})

// 处理重试
const handleRetry = () => {
  emit('retry')
}

// 返回首页
const goHome = () => {
  router.push('/admin/home')
}
</script>

<style scoped>
.error-state-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
  padding: 20px;
}

.error-state-content {
  text-align: center;
  max-width: 500px;
}

.error-icon {
  color: var(--el-color-error);
  margin-bottom: 20px;
}

.error-title {
  font-size: 24px;
  margin-bottom: 16px;
  color: var(--el-text-color-primary);
}

.error-message {
  font-size: 16px;
  color: var(--el-text-color-secondary);
  margin-bottom: 24px;
}

.error-actions {
  margin-bottom: 24px;
}

.error-details {
  text-align: left;
  margin-top: 20px;
  max-width: 100%;
  overflow-x: auto;
}

.error-details pre {
  background-color: var(--el-fill-color-light);
  padding: 12px;
  border-radius: 4px;
  white-space: pre-wrap;
  font-family: monospace;
  font-size: 12px;
}
</style> 