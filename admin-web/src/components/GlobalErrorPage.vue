<template>
  <div class="global-error-container" v-if="visible">
    <div class="global-error-overlay"></div>
    <div class="global-error-content">
      <error-state
        :type="errorType"
        :custom-title="errorTitle"
        :custom-message="errorMessage"
        :show-retry="true"
        :show-home="showHomeButton"
        :error-details="errorDetails"
        :show-details="showDetails"
        @retry="handleRetry"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, defineExpose } from 'vue'
import ErrorState from './ErrorState.vue'

const visible = ref(false)
const errorType = ref('unknown')
const errorTitle = ref('')
const errorMessage = ref('')
const errorDetails = ref(null)
const showHomeButton = ref(true)
const showDetails = ref(false)
const retryCallback = ref(null)

// 显示全局错误
const showError = ({
  type = 'unknown',
  title = '',
  message = '',
  details = null,
  showHome = true,
  onRetry = null,
  showErrorDetails = false
}) => {
  errorType.value = type
  errorTitle.value = title
  errorMessage.value = message
  errorDetails.value = details
  showHomeButton.value = showHome
  showDetails.value = showErrorDetails
  retryCallback.value = onRetry
  visible.value = true
}

// 处理重试
const handleRetry = () => {
  if (typeof retryCallback.value === 'function') {
    retryCallback.value()
  }
  hide()
}

// 隐藏全局错误
const hide = () => {
  visible.value = false
}

// 特定错误类型的快捷方法
const showNetworkError = (message = '', onRetry = null) => {
  showError({
    type: 'network',
    message: message || '无法连接到服务器，请检查网络连接或稍后再试',
    onRetry
  })
}

const showServerError = (message = '', details = null, onRetry = null) => {
  showError({
    type: 'server',
    message: message || '服务器处理请求时出错，请稍后再试',
    details,
    onRetry,
    showErrorDetails: !!details
  })
}

const showBackendUnavailable = (onRetry = null) => {
  showError({
    type: 'network',
    title: '后端服务不可用',
    message: '后端服务暂时不可用，请检查后端服务是否正常运行',
    onRetry
  })
}

// 暴露方法给父组件
defineExpose({
  showError,
  showNetworkError,
  showServerError,
  showBackendUnavailable,
  hide
})
</script>

<style scoped>
.global-error-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 9999;
  display: flex;
  justify-content: center;
  align-items: center;
}

.global-error-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
}

.global-error-content {
  position: relative;
  z-index: 10000;
  background-color: var(--el-bg-color);
  border-radius: 8px;
  box-shadow: var(--el-box-shadow-dark);
  max-width: 90%;
  width: 550px;
  padding: 30px;
  animation: error-fade-in 0.3s ease-out;
}

@keyframes error-fade-in {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style> 