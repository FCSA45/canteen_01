<template>
  <div class="review-management">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h2>评价管理</h2>
        <p class="page-description">管理用户评价、回复评价、敏感词过滤和建议处理</p>
      </div>
    </div>

    <!-- 标签页导航 -->
    <el-tabs v-model="activeTab" class="review-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="评价管理" name="reviews">
        <ReviewList ref="reviewListRef" />
      </el-tab-pane>
      
      <el-tab-pane label="敏感词管理" name="sensitive-words">
        <SensitiveWordManager ref="sensitiveWordRef" />
      </el-tab-pane>
      
      <el-tab-pane label="建议管理" name="suggestions">
        <SuggestionManager ref="suggestionRef" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, provide } from 'vue'
import { ElMessage } from 'element-plus'
import ReviewList from './Review/ReviewList.vue'
import SensitiveWordManager from './Review/SensitiveWordManager.vue' 
import SuggestionManager from './Review/SuggestionManager.vue'

// 响应式数据
const activeTab = ref('reviews')
const reviewListRef = ref(null)
const sensitiveWordRef = ref(null)
const suggestionRef = ref(null)

// 页面方法
const handleTabChange = (tabName) => {
  console.log('切换到标签页:', tabName)
  
  // 根据不同标签页执行相应的初始化操作
  switch (tabName) {
    case 'reviews':
      reviewListRef.value?.refreshData()
      break
    case 'sensitive-words':
      sensitiveWordRef.value?.refreshData()
      break
    case 'suggestions':
      suggestionRef.value?.refreshData()
      break
  }
}

// 提供全局刷新方法给子组件
provide('refreshAllData', () => {
  reviewListRef.value?.refreshData()
  sensitiveWordRef.value?.refreshData()
  suggestionRef.value?.refreshData()
})

// 生命周期
onMounted(() => {
  console.log('评价管理页面已加载')
})
</script>

<style scoped>
.review-management {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 30px;
  border-radius: 12px;
  margin-bottom: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.header-content h2 {
  margin: 0 0 8px 0;
  font-size: 28px;
  font-weight: 600;
}

.page-description {
  margin: 0;
  font-size: 16px;
  opacity: 0.9;
  line-height: 1.5;
}

.review-tabs {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

:deep(.el-tabs__header) {
  margin-bottom: 20px;
  border-bottom: 2px solid #f0f2f5;
}

:deep(.el-tabs__nav-wrap::after) {
  display: none;
}

:deep(.el-tabs__item) {
  padding: 0 24px;
  height: 44px;
  line-height: 44px;
  font-size: 16px;
  font-weight: 500;
  color: #606266;
  border-radius: 8px 8px 0 0;
  margin-right: 8px;
  transition: all 0.3s ease;
}

:deep(.el-tabs__item:hover) {
  color: #409EFF;
  background-color: #f0f9ff;
}

:deep(.el-tabs__item.is-active) {
  color: #409EFF;
  background-color: #e6f4ff;
  border-bottom: 2px solid #409EFF;
}

:deep(.el-tabs__content) {
  padding: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .review-management {
    padding: 12px;
  }
  
  .page-header {
    padding: 20px;
  }
  
  .header-content h2 {
    font-size: 24px;
  }
  
  .page-description {
    font-size: 14px;
  }
  
  .review-tabs {
    padding: 12px;
  }
  
  :deep(.el-tabs__item) {
    padding: 0 16px;
    font-size: 14px;
  }
}
</style> 