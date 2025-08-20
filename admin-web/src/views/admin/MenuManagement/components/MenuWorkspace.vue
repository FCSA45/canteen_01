<template>
  <div class="menu-workspace">
    <!-- 楼层总览模式 -->
    <FloorOverview 
      v-if="isFloorNode"
      :selected-node="selectedNode"
      :windows="windows"
      :current-window-menus="currentWindowMenus"
      :selected-date="selectedDate"
      @select-window="onSelectWindow"
    />
    
    <!-- 窗口配置模式 -->
                <NewWindowConfig
              v-else-if="isWindowNode"
              :selected-node="selectedNode"
              :current-window-menus="currentWindowMenus"
              :selected-date="selectedDate"
              :current-window-status="currentWindowStatus"
              @refresh-menu-data="onRefreshMenuData"
              @menu-created="onMenuCreated"
              @menu-switched="onMenuSwitched"
              @dish-updated="onDishUpdated"
              @dish-added="onDishAdded"
              @save-current-menu="onSaveCurrentMenu"
            />
    
    <!-- 默认状态 -->
    <div v-else class="empty-workspace">
      <div class="empty-content">
        <el-icon class="empty-icon"><FolderOpened /></el-icon>
        <h3>选择楼层或窗口开始配置</h3>
        <p>在左侧导航中选择楼层查看总览，或选择窗口进行菜单配置</p>
      </div>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'
import { FolderOpened } from '@element-plus/icons-vue'
import FloorOverview from './FloorOverview.vue'
import NewWindowConfig from './NewWindowConfig.vue'

export default {
  name: 'MenuWorkspace',
  components: {
    FloorOverview,
    NewWindowConfig,
    FolderOpened
  },
  props: {
    selectedNode: {
      type: Object,
      default: null
    },
    selectedDate: {
      type: String,
      required: true
    },
    restaurants: {
      type: Array,
      default: () => []
    },
    floors: {
      type: Array,
      default: () => []
    },
    windows: {
      type: Array,
      default: () => []
    },
    currentWindowMenus: {
      type: Array,
      default: () => []
    },
    allDishes: {
      type: Array,
      default: () => []
    },
    currentMealType: {
      type: String,
      default: 'lunch'
    },
    currentWindowStatus: {
      type: String,
      default: 'saved'
    }
  },
  emits: [
    'selectWindow',
    'createNewMenu',
    'showVersionDialog',
    'showTemplateDialog',
    'mealTypeChange',
    'publishMenu',
    'revertMenu',
    'copyMenu',
    'exportMenu',
    'importConfig',
    'exportConfig',
    'removeMenuVersion',
    'saveMenuConfig',
    'editDish',
    'removeDish',
    'switchActiveMenu',
    'showSmartConfig',
    'refreshMenuData',
    'dishAdded',
    'menuCreated',
    'menuSwitched',
    'dishUpdated',
    'saveCurrentMenu'
  ],
  setup(props, { emit }) {
    const isFloorNode = computed(() => {
      return props.selectedNode && props.selectedNode.type === 'floor'
    })

    const isWindowNode = computed(() => {
      return props.selectedNode && props.selectedNode.type === 'window'
    })



    // 窗口配置相关方法
    const getCurrentMenuDishes = (versionId) => {
      const menu = props.currentWindowMenus.find(menu => menu.id.toString() === versionId)
      return menu ? (menu.dishes || []) : []
    }

    // 事件处理方法
    const onSelectWindow = (window) => {
      emit('selectWindow', window)
    }

    const onCreateNewMenu = () => {
      emit('createNewMenu')
    }

    const onShowVersionDialog = () => {
      emit('showVersionDialog')
    }

    const onShowTemplateDialog = () => {
      emit('showTemplateDialog')
    }

    const onMealTypeChange = (mealType) => {
      emit('mealTypeChange', mealType)
    }

    const onPublishMenu = (versionId) => {
      emit('publishMenu', versionId)
    }

    const onRevertMenu = (versionId) => {
      emit('revertMenu', versionId)
    }

    const onCopyMenu = () => {
      emit('copyMenu')
    }

    const onExportMenu = () => {
      emit('exportMenu')
    }

    const onImportConfig = () => {
      emit('importConfig')
    }

    const onExportConfig = () => {
      emit('exportConfig')
    }

    const onRemoveMenuVersion = (versionId) => {
      emit('removeMenuVersion', versionId)
    }

    const onSaveMenuConfig = (versionId) => {
      emit('saveMenuConfig', versionId)
    }

    const onEditDish = (dish) => {
      emit('editDish', dish)
    }

    const onRemoveDish = (dish) => {
      emit('removeDish', dish)
    }

    const onSwitchActiveMenu = (menuId) => {
      emit('switchActiveMenu', menuId)
    }

    const onShowSmartConfig = () => {
      emit('showSmartConfig')
    }

    const onRefreshMenuData = () => {
      emit('refreshMenuData')
    }

    const onDishAdded = (data) => {
      emit('dishAdded', data)
    }

    const onMenuCreated = (data) => {
      emit('menuCreated', data)
    }

    const onMenuSwitched = (data) => {
      emit('menuSwitched', data)
    }

    const onDishUpdated = (data) => {
      emit('dishUpdated', data)
    }

    const onSaveCurrentMenu = () => {
      emit('saveCurrentMenu')
    }

    return {
      isFloorNode,
      isWindowNode,
      getCurrentMenuDishes,
      onSelectWindow,
      onCreateNewMenu,
      onShowVersionDialog,
      onShowTemplateDialog,
      onMealTypeChange,
      onPublishMenu,
      onRevertMenu,
      onCopyMenu,
      onExportMenu,
      onImportConfig,
      onExportConfig,
      onRemoveMenuVersion,
      onSaveMenuConfig,
      onEditDish,
      onRemoveDish,
      onSwitchActiveMenu,
      onShowSmartConfig,
      onRefreshMenuData,
      onDishAdded,
      onMenuCreated,
      onMenuSwitched,
      onDishUpdated,
      onSaveCurrentMenu
    }
  }
}
</script>

<style scoped>
.menu-workspace {
  flex: 1;
  overflow: hidden;
}

.empty-workspace {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  padding: 40px;
}

.empty-content {
  text-align: center;
  color: #909399;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
  color: #c0c4cc;
}

.empty-content h3 {
  margin: 0 0 12px 0;
  color: #606266;
  font-size: 18px;
  font-weight: 500;
}

.empty-content p {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
}
</style> 