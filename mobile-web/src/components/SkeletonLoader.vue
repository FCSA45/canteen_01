<template>
  <div class="skeleton-loader" :class="[type, { active: animated }]">
    <template v-if="type === 'card'">
      <div class="skeleton-header">
        <div class="skeleton-img"></div>
        <div class="skeleton-title"></div>
      </div>
      <div class="skeleton-content">
        <div class="skeleton-line" v-for="i in lines" :key="i"></div>
      </div>
    </template>
    
    <template v-else-if="type === 'list'">
      <div class="skeleton-item" v-for="i in count" :key="i">
        <div class="skeleton-avatar"></div>
        <div class="skeleton-content">
          <div class="skeleton-title"></div>
          <div class="skeleton-line" v-for="j in lines" :key="j"></div>
        </div>
      </div>
    </template>
    
    <template v-else-if="type === 'detail'">
      <div class="skeleton-header">
        <div class="skeleton-title-large"></div>
        <div class="skeleton-meta"></div>
      </div>
      <div class="skeleton-image-full"></div>
      <div class="skeleton-content">
        <div class="skeleton-line" v-for="i in lines" :key="i"></div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { defineProps } from 'vue'

const props = defineProps({
  // 骨架屏类型：card, list, detail
  type: {
    type: String,
    default: 'card'
  },
  // 段落行数
  lines: {
    type: Number,
    default: 3
  },
  // 是否显示动画
  animated: {
    type: Boolean,
    default: true
  },
  // 列表项数量（仅在type为list时有效）
  count: {
    type: Number,
    default: 3
  }
})
</script>

<style scoped>
.skeleton-loader {
  width: 100%;
  overflow: hidden;
  background: var(--background-color-light, #fff);
  padding: var(--spacing-medium, 16px);
  border-radius: var(--border-radius-base, 6px);
}

/* 骨架元素基础样式 */
.skeleton-img, 
.skeleton-avatar, 
.skeleton-title, 
.skeleton-title-large,
.skeleton-meta,
.skeleton-line,
.skeleton-image-full {
  background: #eee;
  background-image: linear-gradient(90deg, #f4f4f4 25%, #e9e9e9 50%, #f4f4f4 75%);
  background-size: 200% 100%;
  border-radius: var(--border-radius-small, 4px);
}

/* 卡片类型 */
.skeleton-loader.card .skeleton-header {
  display: flex;
  align-items: center;
  margin-bottom: var(--spacing-small, 8px);
}

.skeleton-loader.card .skeleton-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: var(--spacing-small, 8px);
}

.skeleton-loader.card .skeleton-title {
  height: 20px;
  width: 50%;
}

.skeleton-loader.card .skeleton-line {
  height: 14px;
  margin-top: var(--spacing-small, 8px);
  width: 100%;
}

.skeleton-loader.card .skeleton-line:nth-child(2) {
  width: 90%;
}

.skeleton-loader.card .skeleton-line:nth-child(3) {
  width: 80%;
}

/* 列表类型 */
.skeleton-loader.list .skeleton-item {
  display: flex;
  margin-bottom: var(--spacing-medium, 16px);
}

.skeleton-loader.list .skeleton-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  margin-right: var(--spacing-small, 8px);
}

.skeleton-loader.list .skeleton-content {
  flex: 1;
}

.skeleton-loader.list .skeleton-title {
  height: 16px;
  width: 40%;
  margin-bottom: var(--spacing-small, 8px);
}

.skeleton-loader.list .skeleton-line {
  height: 12px;
  margin-top: var(--spacing-extra-small, 4px);
  width: 100%;
}

.skeleton-loader.list .skeleton-line:nth-child(2) {
  width: 95%;
}

.skeleton-loader.list .skeleton-line:nth-child(3) {
  width: 90%;
}

/* 详情类型 */
.skeleton-loader.detail .skeleton-header {
  margin-bottom: var(--spacing-medium, 16px);
}

.skeleton-loader.detail .skeleton-title-large {
  height: 28px;
  width: 70%;
  margin-bottom: var(--spacing-small, 8px);
}

.skeleton-loader.detail .skeleton-meta {
  height: 14px;
  width: 30%;
}

.skeleton-loader.detail .skeleton-image-full {
  height: 200px;
  width: 100%;
  margin-bottom: var(--spacing-medium, 16px);
}

.skeleton-loader.detail .skeleton-line {
  height: 16px;
  margin-top: var(--spacing-small, 8px);
  width: 100%;
}

.skeleton-loader.detail .skeleton-line:nth-child(even) {
  width: 95%;
}

.skeleton-loader.detail .skeleton-line:nth-child(3n) {
  width: 90%;
}

/* 动画效果 */
.skeleton-loader.active .skeleton-img,
.skeleton-loader.active .skeleton-avatar,
.skeleton-loader.active .skeleton-title,
.skeleton-loader.active .skeleton-title-large,
.skeleton-loader.active .skeleton-meta,
.skeleton-loader.active .skeleton-line,
.skeleton-loader.active .skeleton-image-full {
  animation: skeleton-loading 1.5s ease-in-out infinite;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}
</style> 