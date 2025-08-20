<template>
  <div class="restaurant-navigator">
    <div class="nav-header">
      <h3>餐厅结构</h3>
      <el-input
        :model-value="searchQuery"
        @update:model-value="$emit('update:searchQuery', $event)"
        placeholder="搜索餐厅、楼层、窗口"
        size="small"
        clearable>
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <div class="restaurant-tree">
      <el-tree
        :data="restaurantTreeData"
        :props="treeProps"
        :expand-on-click-node="false"
        :default-expand-all="true"
        node-key="id"
        class="restaurant-tree-component">
        
        <template #default="{ data }">
          <div class="tree-node" @click="$emit('selectNode', data)">
            <div class="node-content">
              <el-icon class="node-icon">
                <Shop v-if="data.type === 'restaurant'" />
                <OfficeBuilding v-else-if="data.type === 'floor'" />
                <Monitor v-else />
              </el-icon>
              <span class="node-label">{{ data.label }}</span>
            </div>
            
            <div class="node-stats" v-if="data.type === 'window'">
              <el-tag size="small" :type="getWindowStatus(data.id).type">
                {{ getWindowStatus(data.id).text }}
              </el-tag>
            </div>
          </div>
        </template>
      </el-tree>
    </div>
  </div>
</template>

<script>
import { Search, Shop, OfficeBuilding, Monitor } from '@element-plus/icons-vue'

export default {
  name: 'RestaurantNavigator',
  components: {
    Search, Shop, OfficeBuilding, Monitor
  },
  props: {
    searchQuery: {
      type: String,
      default: ''
    },
    restaurantTreeData: {
      type: Array,
      default: () => []
    },
    selectedNode: {
      type: Object,
      default: null
    }
  },
  emits: [
    'update:searchQuery',
    'selectNode',
    'selectWindow',
    'getWindowStatus'
  ],
  setup(props, { emit }) {
    const treeProps = {
      children: 'children',
      label: 'label'
    }

    const getWindowStatus = (windowId) => {
      // 这个函数将从父组件传递过来
      return emit('getWindowStatus', windowId) || { type: 'info', text: '未配置' }
    }

    return {
      treeProps,
      getWindowStatus
    }
  }
}
</script>

<style scoped>
.restaurant-navigator {
  width: 280px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  display: flex;
  flex-direction: column;
}

.nav-header {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
}

.nav-header h3 {
  margin: 0 0 16px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.restaurant-tree {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
}

.restaurant-tree-component {
  background: transparent;
}

.tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 8px 0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tree-node:hover {
  background: #f0f9ff;
  border-radius: 6px;
}

.node-content {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.node-icon {
  color: #606266;
}

.node-label {
  color: #303133;
  font-size: 14px;
}

.node-stats {
  margin-left: auto;
}

@media (max-width: 1200px) {
  .restaurant-navigator {
    width: 100%;
    max-height: 300px;
  }
}
</style> 