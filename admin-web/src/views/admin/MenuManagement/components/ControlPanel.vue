<template>
  <div class="control-panel">
    <div class="panel-left">
      <h2>菜单管理中心</h2>
      <div class="current-config">
        <!-- 视图切换按钮 -->
        <el-radio-group 
          :model-value="currentView" 
          @update:model-value="$emit('update:currentView', $event)"
          @change="$emit('viewChange', $event)"
          size="default"
        >
          <el-radio-button label="config">菜单配置</el-radio-button>
          <el-radio-button label="history">历史记录</el-radio-button>
        </el-radio-group>
        
        <!-- 日期选择器（仅在配置视图显示） -->
        <el-date-picker
          v-if="currentView === 'config'"
          :model-value="selectedDate"
          @update:model-value="$emit('update:selectedDate', $event)"
          type="date"
          placeholder="配置日期"
          format="YYYY年MM月DD日"
          value-format="YYYY-MM-DD"
          @change="$emit('dateChange', $event)"
          class="date-selector">
        </el-date-picker>
        
        <!-- 发布状态（仅在配置视图显示） -->
        <el-tag v-if="currentView === 'config' && isPublished" type="success">
          <el-icon><Check /></el-icon>已发布
        </el-tag>
        <el-tag v-else-if="currentView === 'config'" type="warning">
          <el-icon><Edit /></el-icon>草稿状态
        </el-tag>
      </div>
    </div>
    
    <div class="panel-actions" v-if="currentView === 'config'">
      <!-- 快速配置（仅在配置视图显示） -->
      <el-button type="primary" size="large" @click="$emit('quickConfig')">
        <el-icon><Check /></el-icon>快速配置
      </el-button>
    </div>
  </div>
</template>

<script>
import { Check, Edit, Upload, Download } from '@element-plus/icons-vue'

export default {
  name: 'ControlPanel',
  components: {
    Check, Edit, Upload, Download
  },
  props: {
    selectedDate: {
      type: String,
      required: true
    },
    currentView: {
      type: String,
      default: 'config'
    },
    isPublished: {
      type: Boolean,
      default: false
    }
  },
  emits: [
    'update:selectedDate',
    'update:currentView',
    'dateChange',
    'viewChange',
    'quickConfig'
  ]
}
</script>

<style scoped>
.control-panel {
  background: white;
  padding: 20px 24px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.panel-left {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.panel-left h2 {
  margin: 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.current-config {
  display: flex;
  gap: 12px;
  align-items: center;
}

.date-selector {
  width: 200px;
}

.panel-actions {
  display: flex;
  gap: 12px;
}

@media (max-width: 768px) {
  .control-panel {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }
  
  .panel-actions {
    justify-content: center;
  }
}
</style> 