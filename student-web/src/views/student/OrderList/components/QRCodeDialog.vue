<template>
  <el-dialog
    v-model="visible"
    title="取餐码"
    width="300px"
    center
    class="qr-dialog"
    :show-close="true"
    :close-on-click-modal="false"
    :modal="true"
    @closed="handleDialogClose"
    :append-to-body="true">
    <div class="qr-dialog-content">
      <div class="qr-header">
        <div class="window-info">
          <span class="canteen-name">{{ order?.canteenName }}</span>
          <span class="window-name">{{ order?.windowName }}</span>
          <span class="pickup-location">{{ order?.pickupLocation || '一楼取餐处' }}</span>
        </div>
        <div class="order-info">
          <span class="order-time">{{ formatTime(order?.createTime) }}</span>
          <span class="order-amount">¥{{ order?.totalPrice.toFixed(2) }}</span>
        </div>
      </div>
      
      <div class="qr-code-wrapper">
        <div class="qr-decoration"></div>
        <qrcode-vue
          v-if="order"
          :value="qrValue"
          :size="200"
          level="H"
          class="pickup-qr"
          render-as="svg"
        />
        <div class="qr-corner top-left"></div>
        <div class="qr-corner top-right"></div>
        <div class="qr-corner bottom-left"></div>
        <div class="qr-corner bottom-right"></div>
      </div>

      <div class="qr-footer">
        <div class="qr-tip">
          <el-icon><Ticket /></el-icon>
          <span>请向取餐人员出示此码</span>
        </div>
        <div class="validity-info">
          <el-icon><Timer /></el-icon>
          <span>有效期15分钟</span>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { computed, watch, onMounted, nextTick } from 'vue'
import { Timer, Ticket } from '@element-plus/icons-vue'
import QrcodeVue from 'qrcode.vue'
import { formatTime, generateQRValue } from '../utils/orderUtils'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  order: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'close'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const qrValue = computed(() => {
  return generateQRValue(props.order)
})

// 锁定/解锁背景滚动
const lockBodyScroll = () => {
  const scrollPosition = window.pageYOffset || document.documentElement.scrollTop;
  document.body.style.position = 'fixed';
  document.body.style.width = '100%';
  document.body.style.top = `-${scrollPosition}px`;
  document.body.style.overflow = 'hidden';
}

const unlockBodyScroll = () => {
  const scrollPosition = parseInt(document.body.style.top || '0', 10);
  document.body.style.position = '';
  document.body.style.width = '';
  document.body.style.top = '';
  document.body.style.overflow = '';
  window.scrollTo(0, -scrollPosition);
}

// 监听弹窗状态变化
watch(() => visible.value, (newVal) => {
  if (newVal) {
    lockBodyScroll()
    nextTick(() => {
      updateDialogPosition()
      window.addEventListener('resize', updateDialogPosition);
    })
  } else {
    unlockBodyScroll()
    window.removeEventListener('resize', updateDialogPosition);
  }
})

// 更新弹窗位置
const updateDialogPosition = () => {
  if (!visible.value) return;
  
  const dialog = document.querySelector('.qr-dialog .el-dialog');
  if (dialog) {
    // 强制刷新弹窗位置
    dialog.style.transform = 'translate(-50%, -50%)';
    // 触发回流以确保样式更新
    void dialog.offsetHeight;
  }
}

// 关闭弹窗
const handleDialogClose = () => {
  emit('close')
  unlockBodyScroll()
}

// 组件卸载时清理
onMounted(() => {
  if (visible.value) {
    lockBodyScroll()
  }
})
</script>

<style scoped>
.qr-dialog {
  z-index: 2001 !important; /* 确保它始终位于最上层 */
}

.qr-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 42px rgba(0, 0, 0, 0.25);
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  position: fixed !important; /* 强制使用固定定位 */
  top: 50% !important; /* 相对于视口的50%位置 */
  left: 50% !important;
  transform: translate(-50%, -50%) !important; /* 确保无论如何都居中 */
  animation: dialogZoom 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  background: var(--el-bg-color);
  width: 340px !important;
  max-width: 90% !important;
  margin: 0 !important; /* 清除任何可能的外边距干扰 */
  
  /* 添加Border效果 */
  border: 1px solid rgba(255, 255, 255, 0.1);
  /* 避免因浏览器实现不同导致的问题 */
  -webkit-transform: translate(-50%, -50%) !important;
  -ms-transform: translate(-50%, -50%) !important;
}

.qr-dialog :deep(.el-dialog__wrapper) {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  overflow: auto;
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.qr-dialog :deep(.el-dialog__overlay) {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  background-color: rgba(0, 0, 0, 0.7) !important;
  backdrop-filter: blur(4px);
}

/* 改善背景暗化效果 */
.qr-dialog:deep(.v-modal) {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0.8;
  backdrop-filter: blur(4px);
}

@keyframes dialogZoom {
  from {
    transform: translate(-50%, -50%) scale(0.8);
    opacity: 0;
    box-shadow: 0 0 0 rgba(0, 0, 0, 0);
  }
  to {
    transform: translate(-50%, -50%) scale(1);
    opacity: 1;
    box-shadow: 0 12px 42px rgba(0, 0, 0, 0.25);
  }
}

.qr-dialog :deep(.el-dialog__header) {
  margin: 0;
  padding: 16px;
  border-bottom: 1px solid var(--el-border-color-lighter);
  background: var(--el-fill-color-lighter);
  text-align: center;
  position: relative;
}

.qr-dialog :deep(.el-dialog__title) {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  position: relative;
  display: inline-block;
}

/* 标题下划线效果 */
.qr-dialog :deep(.el-dialog__title)::after {
  content: '';
  position: absolute;
  bottom: -5px;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 3px;
  background: var(--el-color-primary);
  border-radius: 3px;
}

.qr-dialog :deep(.el-dialog__headerbtn) {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 30px;
  height: 30px;
  padding: 0;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 50%;
  transition: all 0.3s;
  z-index: 2002;
}

.qr-dialog :deep(.el-dialog__headerbtn:hover) {
  background: rgba(0, 0, 0, 0.1);
  transform: rotate(90deg);
}

.qr-dialog :deep(.el-dialog__body) {
  flex: 1;
  overflow-y: auto;
  padding: 0;
}

.qr-dialog-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: linear-gradient(to bottom, var(--el-bg-color), var(--el-fill-color-lighter));
  padding: 20px;
  height: 100%;
}

.qr-header {
  width: 100%;
  margin-bottom: 20px;
  background: var(--el-bg-color);
  padding: 16px;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
}

.window-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
  position: relative;
  padding-bottom: 12px;
}

.window-info::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 20%;
  right: 20%;
  height: 1px;
  background: linear-gradient(to right, transparent, var(--el-border-color-light), transparent);
}

.canteen-name {
  font-size: 18px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  background: linear-gradient(120deg, var(--el-color-primary), var(--el-color-success));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.order-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.order-time {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.order-amount {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-color-danger);
}

.qr-code-wrapper {
  position: relative;
  padding: 20px;
  margin: 20px 0;
  background: var(--el-bg-color);
  border-radius: 16px;
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.12), 0 0 0 1px rgba(255, 255, 255, 0.1);
  transition: all 0.5s ease;
  animation: qrCodeAppear 0.6s cubic-bezier(0.34, 1.56, 0.64, 1) backwards;
  transform: translateZ(0);
  overflow: hidden;
}

@keyframes qrCodeAppear {
  0% {
    transform: scale(0.8);
    opacity: 0;
  }
  60% {
    transform: scale(1.05);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

/* 删除原有的绿框动画 */
.qr-border {
  display: none;
}

/* 添加装饰性角标 */
.qr-corner {
  position: absolute;
  width: 24px;
  height: 24px;
  border-color: var(--el-color-primary);
  border-style: solid;
  border-width: 0;
  opacity: 0;
  animation: cornerAppear 0.4s ease forwards;
}

.qr-corner.top-left {
  top: 8px;
  left: 8px;
  border-top-width: 3px;
  border-left-width: 3px;
  border-top-left-radius: 6px;
  animation-delay: 0.3s;
}

.qr-corner.top-right {
  top: 8px;
  right: 8px;
  border-top-width: 3px;
  border-right-width: 3px;
  border-top-right-radius: 6px;
  animation-delay: 0.4s;
}

.qr-corner.bottom-left {
  bottom: 8px;
  left: 8px;
  border-bottom-width: 3px;
  border-left-width: 3px;
  border-bottom-left-radius: 6px;
  animation-delay: 0.5s;
}

.qr-corner.bottom-right {
  bottom: 8px;
  right: 8px;
  border-bottom-width: 3px;
  border-right-width: 3px;
  border-bottom-right-radius: 6px;
  animation-delay: 0.6s;
}

@keyframes cornerAppear {
  0% {
    opacity: 0;
    transform: scale(0);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}

/* 添加背景装饰 */
.qr-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 30%, rgba(64, 158, 255, 0.1) 0%, transparent 40%),
    radial-gradient(circle at 80% 70%, rgba(103, 194, 58, 0.1) 0%, transparent 40%);
  opacity: 0;
  animation: decorationFadeIn 1s ease-out 0.6s forwards;
}

@keyframes decorationFadeIn {
  0% {
    opacity: 0;
  }
  100% {
    opacity: 1;
  }
}

.pickup-qr {
  width: 100%;
  max-width: 220px;
  height: auto;
  margin: 0 auto;
  z-index: 1;
  position: relative;
  animation: qrFloat 3s ease-in-out infinite;
  filter: drop-shadow(0 6px 12px rgba(0, 0, 0, 0.1));
}

@keyframes qrFloat {
  0% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8px);
  }
  100% {
    transform: translateY(0);
  }
}

/* 在二维码周围添加扫描线动画 */
.qr-code-wrapper::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, 
    transparent 0%, 
    rgba(103, 194, 58, 0.3) 50%, 
    transparent 100%);
  animation: scanLine 2s ease-out infinite;
  z-index: 2;
  opacity: 0.8;
}

@keyframes scanLine {
  0% {
    transform: translateY(-100%);
    opacity: 0;
  }
  50% {
    opacity: 1;
  }
  100% {
    transform: translateY(300px);
    opacity: 0;
  }
}

/* 更新对话框出现动画 */
.qr-dialog :deep(.el-dialog) {
  animation: dialogZoom 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
  background: linear-gradient(135deg, var(--el-bg-color) 0%, var(--el-fill-color-lighter) 100%);
}

@keyframes dialogZoom {
  from {
    transform: translate(-50%, -50%) scale(0.85);
    opacity: 0;
  }
  to {
    transform: translate(-50%, -50%) scale(1);
    opacity: 1;
  }
}

.qr-footer {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: center;
  margin-top: 20px;
  background: var(--el-bg-color);
  padding: 16px;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
}

.qr-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--el-color-success);
  font-size: 14px;
  font-weight: 500;
  background: var(--el-color-success-light-9);
  padding: 8px 16px;
  border-radius: 20px;
  width: fit-content;
  box-shadow: 0 2px 8px rgba(103, 194, 58, 0.2);
  animation: tipPulse 2s infinite;
}

@keyframes tipPulse {
  0% { box-shadow: 0 2px 8px rgba(103, 194, 58, 0.2); }
  50% { box-shadow: 0 2px 15px rgba(103, 194, 58, 0.4); }
  100% { box-shadow: 0 2px 8px rgba(103, 194, 58, 0.2); }
}

.validity-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
  background: var(--el-fill-color-light);
  padding: 6px 12px;
  border-radius: 16px;
  width: fit-content;
}

.qr-tip .el-icon,
.validity-info .el-icon {
  font-size: 16px;
}
</style> 