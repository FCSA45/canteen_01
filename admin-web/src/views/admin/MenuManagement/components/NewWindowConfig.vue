<template>
  <div class="new-window-config" v-if="selectedNode && selectedNode.type === 'window'">
    <!-- 顶部操作栏 -->
    <div class="config-header">
      <div class="header-info">
        <h3>{{ getWindowDisplayName() }} - 菜单配置</h3>
        <div class="header-breadcrumb">
          <span class="breadcrumb-item">{{ selectedNode.restaurantName }}</span>
          <el-icon class="breadcrumb-separator"><ArrowRight /></el-icon>
          <span class="breadcrumb-item">{{ selectedNode.floorName }}</span>
          <el-icon class="breadcrumb-separator"><ArrowRight /></el-icon>
          <span class="breadcrumb-item current">{{ selectedNode.windowName }}</span>
        </div>
        <div class="status-info">
          <el-tag type="info" size="small">{{ selectedDate }}</el-tag>
          <el-tag type="success" size="small">日菜单</el-tag>
          <el-tag 
            :type="statusTagType" 
            size="small"
            :class="{ 'pulse': currentWindowStatus === 'draft' }"
          >
            {{ statusText }}
          </el-tag>
        </div>
      </div>
      <div class="header-actions">
        <el-button 
          v-if="hasActiveMenu || hasStandbyMenu"
          size="small" 
          type="primary" 
          @click="saveMenu" 
          :loading="currentWindowStatus === 'saving'"
          :disabled="currentWindowStatus === 'saved'"
        >
          <el-icon><DocumentAdd /></el-icon>
          {{ currentWindowStatus === 'saving' ? '保存中...' : '保存' }}
        </el-button>
        <el-button size="small" @click="refreshMenuData" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <el-button type="primary" size="small" @click="showCreateMenuDialog" v-if="!hasActiveMenu && !hasStandbyMenu">
          新建菜单
        </el-button>
      </div>
    </div>

    <!-- 双菜单布局区域 -->
    <div class="dual-menu-workspace" v-if="hasActiveMenu || hasStandbyMenu">
      <!-- 左侧：上架菜单区域 -->
      <div class="menu-area active-menu-area" :class="{ 'switching': isSwitching }">
        <div class="area-header">
          <div class="header-left">
            <h4>
              <el-icon><Check /></el-icon>
              上架菜单
            </h4>
            <el-tag type="success" size="small" v-if="hasActiveMenu">已上架</el-tag>
            <el-tag type="info" size="small" v-else>暂无菜单</el-tag>
          </div>
          <div class="header-actions">
            <!-- 移除下架按钮，统一在右侧控制 -->
          </div>
        </div>

        <div class="menu-content" ref="activeMenuContainer">
          <!-- 有上架菜单时显示 -->
          <div v-if="activeMenu" class="menu-display" :class="{ 
            'slide-out': isSwitching && switchDirection === 'to-right',
            'swap-to-right': isSwitching && switchDirection === 'swap'
          }">
            <MenuDisplay 
              :menu="activeMenu" 
              :dishes="getMenuDishes(activeMenu)"
              @edit-dish="editDish"
              @remove-dish="(dish) => removeDish(dish, 'active')"
            />
          </div>
          
          <!-- 空状态 -->
          <div v-else class="empty-state" :class="{ 'slide-in': isSwitching && switchDirection === 'to-left' }">
            <el-icon class="empty-icon"><DocumentAdd /></el-icon>
            <p>暂无上架菜单</p>
            <p class="empty-tip">将右侧待上架菜单切换到此处</p>
          </div>
        </div>
      </div>

      <!-- 右侧：待上架菜单区域 -->
      <div class="menu-area standby-menu-area" :class="{ 'switching': isSwitching }">
        <div class="area-header">
          <div class="header-left">
            <h4>
              <el-icon><Clock /></el-icon>
              待上架菜单
            </h4>
            <el-tag type="warning" size="small" v-if="hasStandbyMenu">待上架</el-tag>
            <el-tag type="info" size="small" v-else>暂无菜单</el-tag>
          </div>
          <div class="header-actions">
            <el-button 
              v-if="hasStandbyMenu" 
              size="small" 
              :type="hasActiveMenu ? 'warning' : 'success'" 
              @click="handleMenuSwitch"
              :disabled="isSwitching"
            >
              <transition name="switch-icon" mode="out-in">
                <el-icon v-if="!isSwitching">
                  <ArrowRight v-if="!hasActiveMenu" />
                  <ArrowLeft v-else />
                </el-icon>
                <el-icon v-else class="rotating"><Loading /></el-icon>
              </transition>
              {{ hasActiveMenu ? '互换菜单' : '切换上架' }}
            </el-button>
            <el-button 
              v-if="!hasStandbyMenu" 
              size="small" 
              type="primary" 
              @click="showCreateMenuDialog"
            >
              创建菜单
            </el-button>
            <el-dropdown v-if="hasStandbyMenu" @command="handleStandbyAction" trigger="click">
              <el-button size="small" type="text" icon="MoreFilled"></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="edit">编辑菜单</el-dropdown-item>
                  <el-dropdown-item command="copy">复制菜单</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>删除菜单</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>

        <div class="menu-content" 
             ref="standbyMenuContainer"
             @dragover.prevent="handleDragOver"
             @dragenter="handleDragEnter"
             @dragleave="handleDragLeave"
             @drop="handleDropToStandby">
          
          <!-- 有待上架菜单时显示 -->
          <div v-if="standbyMenu" class="menu-display" :class="{ 
            'slide-out': isSwitching && switchDirection === 'to-left',
            'swap-to-left': isSwitching && switchDirection === 'swap'
          }">
            <MenuDisplay 
              :menu="standbyMenu" 
              :dishes="getMenuDishes(standbyMenu)"
              @edit-dish="editDish"
              @remove-dish="(dish) => removeDish(dish, 'standby')"
            />
          </div>
          
          <!-- 空状态或拖拽区域 -->
          <div v-else class="empty-drop-zone" :class="{ 'drag-over': isDragOver, 'slide-in': isSwitching && switchDirection === 'to-right' }">
            <div class="drop-content">
              <el-icon class="drop-icon"><Plus /></el-icon>
              <p>创建待上架菜单</p>
              <p class="drop-tip">拖拽菜品到此处或点击创建</p>
            </div>
          </div>

          <!-- 拖拽提示覆盖层 -->
          <div v-if="isDragOver && standbyMenu" class="drag-overlay">
            <div class="drag-hint">
              <el-icon><Upload /></el-icon>
              <span>松手添加菜品到待上架菜单</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 无菜单状态 -->
    <div v-else class="no-menu-workspace">
      <div class="welcome-content">
        <el-icon class="welcome-icon"><DocumentAdd /></el-icon>
        <h3>开始配置菜单</h3>
        <p>为该窗口创建第一个菜单配置</p>
        <el-button type="primary" @click="showCreateMenuDialog">
          <el-icon><Plus /></el-icon>
          创建菜单
        </el-button>
      </div>
    </div>

    <!-- 新建菜单对话框 -->
    <NewMenuDialog 
      v-model="showCreateDialog"
      :window-id="selectedNode.windowId"
      :selected-date="selectedDate"
      :existing-menus="currentWindowMenus"
      @success="handleMenuCreated"
    />

    <!-- 菜品编辑对话框 -->
    <DishEditDialog
      v-model="showDishEditDialog"
      :dish="editingDish"
      @success="handleDishUpdated"
    />
  </div>
</template>

<script>
import { ref, computed, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Check, Clock, ArrowRight, ArrowLeft, Loading, Plus, Upload, 
  DocumentAdd, Refresh, MoreFilled 
} from '@element-plus/icons-vue'
import { menuAPI } from '@/api/menu'
import MenuDisplay from './MenuDisplay.vue'
import NewMenuDialog from './NewMenuDialog.vue'
import DishEditDialog from './DishEditDialog.vue'

export default {
  name: 'NewWindowConfig',
  components: {
    Check, Clock, ArrowRight, ArrowLeft, Loading, Plus, Upload,
    DocumentAdd, Refresh, MoreFilled,
    MenuDisplay, NewMenuDialog, DishEditDialog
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
    currentWindowMenus: {
      type: Array,
      default: () => []
    },
    currentWindowStatus: {
      type: String,
      default: 'saved'
    }
    // 移除 currentMealType - 简化为日菜单
  },
  emits: [
    'refresh-menu-data',
    'menu-created',
    'menu-switched',
    'dish-updated',
    'dish-added',
    'save-current-menu'
  ],
  setup(props, { emit }) {
    // 响应式数据
    const loading = ref(false)
    const showCreateDialog = ref(false)
    const showDishEditDialog = ref(false)
    const editingDish = ref(null)
    const isSwitching = ref(false)
    const switchDirection = ref('')
    const isDragOver = ref(false)
    
    // DOM引用
    const activeMenuContainer = ref(null)
    const standbyMenuContainer = ref(null)

    // 计算属性
    const activeMenu = computed(() => {
      return props.currentWindowMenus?.find(menu => menu.is_active === true) || null
    })

    const standbyMenu = computed(() => {
      return props.currentWindowMenus?.find(menu => menu.is_active === false) || null
    })

    const hasActiveMenu = computed(() => !!activeMenu.value)
    const hasStandbyMenu = computed(() => !!standbyMenu.value)

    // 状态显示相关计算属性
    const statusText = computed(() => {
      console.log('状态文本计算，当前状态:', props.currentWindowStatus)
      switch (props.currentWindowStatus) {
        case 'draft':
          return '草稿'
        case 'saving':
          return '保存中'
        case 'saved':
          return '已保存'
        default:
          return '已保存'
      }
    })

    const statusTagType = computed(() => {
      switch (props.currentWindowStatus) {
        case 'draft':
          return 'warning'
        case 'saving':
          return 'info'
        case 'saved':
          return 'success'
        default:
          return 'success'
      }
    })

    // 获取菜单菜品数据
    const getMenuDishes = (menu) => {
      if (!menu || !menu.dishes) return []
      
      try {
        const dishes = typeof menu.dishes === 'string' 
          ? JSON.parse(menu.dishes) 
          : menu.dishes
        return Array.isArray(dishes) ? dishes : []
      } catch (error) {
        console.error('解析菜单菜品失败:', error)
        return []
      }
    }

    // 简化菜单名称（移除餐次概念）
    const getSimpleMenuName = () => {
      return '今日菜单'
    }

    // 获取窗口显示名称
    const getWindowDisplayName = () => {
      if (!props.selectedNode) return '窗口配置'
      return props.selectedNode.windowName || props.selectedNode.label || `窗口 ${props.selectedNode.windowId}`
    }

    // 新的菜单切换处理方法（支持互换和上架）
    const handleMenuSwitch = async () => {
      if (!standbyMenu.value) {
        ElMessage.warning('没有待上架菜单可以切换')
        return
      }

      try {
        const confirmText = hasActiveMenu.value 
          ? '确定要将上架菜单和待上架菜单互换状态吗？' 
          : '确定要将待上架菜单切换为上架状态吗？'
        
        const confirmTitle = hasActiveMenu.value ? '确认互换' : '确认上架'
        
        await ElMessageBox.confirm(
          confirmText,
          confirmTitle,
          {
            type: 'warning',
            confirmButtonText: hasActiveMenu.value ? '确认互换' : '确认上架',
            cancelButtonText: '取消'
          }
        )

        // 开始切换动画
        isSwitching.value = true
        
        if (hasActiveMenu.value) {
          // 有活跃菜单时：双向互换动画
          switchDirection.value = 'swap'
          
          // 调用互换接口
          const response = await menuAPI.swapMenus({
            activeMenuId: activeMenu.value.id,
            standbyMenuId: standbyMenu.value.id
          })
          
          if (response.code === 200) {
            // 等待双向动画完成
            await new Promise(resolve => setTimeout(resolve, 1200))
            ElMessage.success('菜单互换成功')
          } else {
            throw new Error(response.message || '互换失败')
          }
        } else {
          // 没有活跃菜单时：单向上架动画
          switchDirection.value = 'to-left'
          
          // 调用上架接口
          const response = await menuAPI.switchActiveMenu(standbyMenu.value.id)
          
          if (response.code === 200) {
            // 等待单向动画完成
            await new Promise(resolve => setTimeout(resolve, 800))
            ElMessage.success('菜单上架成功')
          } else {
            throw new Error(response.message || '上架失败')
          }
        }
        
        // 触发状态更新事件
        emit('dish-updated', { type: 'menu-switched' })
        emit('menu-switched', {
          oldActiveMenu: activeMenu.value,
          newActiveMenu: standbyMenu.value,
          isSwap: hasActiveMenu.value
        })
        
        // 刷新数据
        emit('refresh-menu-data')
        
      } catch (error) {
        if (error !== 'cancel') {
          console.error('菜单切换失败:', error)
          ElMessage.error('菜单切换失败: ' + (error.message || error))
        }
      } finally {
        // 重置动画状态
        setTimeout(() => {
          isSwitching.value = false
          switchDirection.value = ''
        }, 100)
      }
    }

    // 拖拽处理
    const handleDragOver = (event) => {
      event.preventDefault()
      event.dataTransfer.dropEffect = 'copy'
    }

    const handleDragEnter = (event) => {
      event.preventDefault()
      isDragOver.value = true
    }

    const handleDragLeave = (event) => {
      event.preventDefault()
      // 检查是否真的离开了容器
      if (!event.relatedTarget || !standbyMenuContainer.value?.contains(event.relatedTarget)) {
        isDragOver.value = false
      }
    }

    // 拖拽到待上架菜单区域
    const handleDropToStandby = async (event) => {
      event.preventDefault()
      isDragOver.value = false
      
      try {
        const dishData = JSON.parse(event.dataTransfer.getData('text/plain'))
        
        // 如果没有待上架菜单，先创建一个
        if (!standbyMenu.value) {
          await createStandbyMenuForDish(dishData)
        } else {
          await addDishToStandbyMenu(dishData)
        }
      } catch (error) {
        console.error('拖拽添加菜品失败:', error)
        ElMessage.error('添加菜品失败')
      }
    }

    // 为拖拽的菜品创建待上架菜单
    const createStandbyMenuForDish = async (dishData) => {
      try {
        // 创建新的待上架菜单
        const createResponse = await menuAPI.createMenu({
          windowId: props.selectedNode.windowId,
          date: props.selectedDate,
          name: getSimpleMenuName(),
          isActive: false // 创建为待上架状态
        })

        if (createResponse.code === 200) {
          const newMenuId = createResponse.data.id
          
          // 立即添加菜品到新创建的菜单
          const addResponse = await menuAPI.addDishToMenu(newMenuId, {
            dishId: dishData.id,
            name: dishData.name,
            price: dishData.price,
            category: dishData.categoryName || dishData.category,
            image: dishData.image,
            description: dishData.description
          })

          if (addResponse.code === 200) {
            ElMessage.success(`已创建待上架菜单并添加"${dishData.name}"`)
            
            // 触发菜单创建和菜品添加事件
            emit('menu-created', {
              menu: createResponse.data,
              dish: dishData
            })
            
            // 立即显示菜品效果
            await nextTick()
            animateNewDish()
          } else {
            throw new Error(addResponse.message || '添加菜品失败')
          }
        } else {
          throw new Error(createResponse.message || '创建菜单失败')
        }
      } catch (error) {
        console.error('创建菜单并添加菜品失败:', error)
        ElMessage.error('操作失败: ' + (error.message || error))
      }
    }

    // 添加菜品到待上架菜单
    const addDishToStandbyMenu = async (dishData) => {
      try {
        const response = await menuAPI.addDishToMenu(standbyMenu.value.id, {
          dishId: dishData.id,
          name: dishData.name,
          price: dishData.price,
          category: dishData.categoryName || dishData.category,
          image: dishData.image,
          description: dishData.description
        })

        if (response.code === 200) {
          ElMessage.success(`"${dishData.name}" 已添加到待上架菜单`)
          
          // 触发状态更新事件，而不是全量刷新
          emit('dish-added', {
            menuId: standbyMenu.value.id,
            dish: dishData,
            operation: 'add'
          })
          
          // 立即显示菜品效果
          await nextTick()
          animateNewDish()
        } else if (response.message && response.message.includes('已存在')) {
          ElMessage.warning(`菜品"${dishData.name}"已在待上架菜单中`)
        } else {
          throw new Error(response.message || '添加菜品失败')
        }
      } catch (error) {
        console.error('添加菜品到待上架菜单失败:', error)
        ElMessage.error('添加菜品失败: ' + (error.message || error))
      }
    }

    // 新菜品动画效果
    const animateNewDish = () => {
      // 可以添加一些视觉反馈动画
      const container = standbyMenuContainer.value
      if (container) {
        container.classList.add('dish-added-animation')
        setTimeout(() => {
          container.classList.remove('dish-added-animation')
        }, 600)
      }
    }

    // 其他操作
    const showCreateMenuDialog = () => {
      showCreateDialog.value = true
    }

    const refreshMenuData = () => {
      loading.value = true
      emit('refresh-menu-data')
      setTimeout(() => {
        loading.value = false
      }, 1000)
    }

    // 保存菜单
    const saveMenu = () => {
      console.log('保存菜单被点击，当前状态:', props.currentWindowStatus)
      emit('save-current-menu')
    }

    const editDish = (dish) => {
      editingDish.value = dish
      showDishEditDialog.value = true
    }

    const removeDish = async (dish, source) => {
      try {
        // 确定菜品属于哪个菜单
        let targetMenuId = null
        let menuName = ''

        // 优先使用事件来源来精确定位，避免两边同时存在时误删
        if (source === 'active' && hasActiveMenu.value) {
          const inActive = getMenuDishes(activeMenu.value).some(d => d.id === dish.id)
          if (inActive) {
            targetMenuId = activeMenu.value.id
            menuName = '上架菜单'
          }
        } else if (source === 'standby' && hasStandbyMenu.value) {
          const inStandby = getMenuDishes(standbyMenu.value).some(d => d.id === dish.id)
          if (inStandby) {
            targetMenuId = standbyMenu.value.id
            menuName = '待上架菜单'
          }
        }

        // 兼容兜底：若未传来源或来源校验失败，则按包含关系推断
        if (!targetMenuId) {
          if (hasActiveMenu.value && getMenuDishes(activeMenu.value).some(d => d.id === dish.id)) {
            targetMenuId = activeMenu.value.id
            menuName = '上架菜单'
          } else if (hasStandbyMenu.value && getMenuDishes(standbyMenu.value).some(d => d.id === dish.id)) {
            targetMenuId = standbyMenu.value.id
            menuName = '待上架菜单'
          }
        }

        if (!targetMenuId) {
          ElMessage.error('无法确定菜品所属菜单')
          return
        }

        await ElMessageBox.confirm(
          `确定要从${menuName}中移除"${dish.name}"吗？`,
          '确认移除',
          { type: 'warning' }
        )

        const response = await menuAPI.removeDishFromMenu(targetMenuId, dish.id)
        
        if (response.code === 200) {
          ElMessage.success('菜品移除成功')
          emit('refresh-menu-data')
        } else {
          throw new Error(response.message || '移除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('移除菜品失败:', error)
          ElMessage.error('移除菜品失败')
        }
      }
    }

    const handleStandbyAction = (command) => {
      switch (command) {
        case 'edit':
          // 编辑菜单逻辑
          break
        case 'copy':
          // 复制菜单逻辑
          break
        case 'delete':
          deleteStandbyMenu()
          break
      }
    }

    const deleteStandbyMenu = async () => {
      if (!standbyMenu.value) return

      try {
        await ElMessageBox.confirm(
          `确定要删除待上架菜单"${standbyMenu.value.name || '未命名菜单'}"吗？`,
          '确认删除',
          { type: 'warning' }
        )

        const response = await menuAPI.deleteMenu(standbyMenu.value.id)
        
        if (response.code === 200) {
          ElMessage.success('待上架菜单删除成功')
          emit('refresh-menu-data')
        } else {
          throw new Error(response.message || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除菜单失败:', error)
          ElMessage.error('删除菜单失败')
        }
      }
    }

    const handleMenuCreated = (result) => {
      showCreateDialog.value = false
      emit('menu-created', result)
      // 触发草稿状态
      emit('dish-updated', { type: 'menu-created' })
      emit('refresh-menu-data')
    }

    const handleDishUpdated = (updatedDish) => {
      showDishEditDialog.value = false
      emit('dish-updated', updatedDish)
      emit('refresh-menu-data')
    }

    return {
      // 响应式数据
      loading,
      showCreateDialog,
      showDishEditDialog,
      editingDish,
      isSwitching,
      switchDirection,
      isDragOver,
      activeMenuContainer,
      standbyMenuContainer,
      
      // 计算属性
      activeMenu,
      standbyMenu,
      hasActiveMenu,
      hasStandbyMenu,
      
      // 方法
      getMenuDishes,
      getSimpleMenuName,
      getWindowDisplayName,
      handleMenuSwitch,
      handleDragOver,
      handleDragEnter,
      handleDragLeave,
      handleDropToStandby,
      showCreateMenuDialog,
      refreshMenuData,
      saveMenu,
      editDish,
      removeDish,
      handleStandbyAction,
      statusText,
      statusTagType,
      deleteStandbyMenu,
      handleMenuCreated,
      handleDishUpdated
    }
  }
}
</script>

<style scoped>
.new-window-config {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 20px;
  background: #f8f9fa;
}

.config-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding: 12px 16px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.header-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-breadcrumb {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  font-size: 13px;
  color: #606266;
}

.breadcrumb-item {
  padding: 0 4px;
}

.breadcrumb-item.current {
  color: #409eff;
  font-weight: 500;
}

.breadcrumb-separator {
  margin: 0 6px;
  font-size: 12px;
  color: #c0c4cc;
}

.status-info {
  display: flex;
  gap: 8px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.dual-menu-workspace {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  min-height: 500px;
  max-height: calc(100vh - 160px);
  overflow: hidden;
}

.menu-area {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: all 0.3s ease;
  position: relative;
}

.menu-area.switching {
  transform: scale(0.98);
}

.active-menu-area {
  border: 2px solid #67c23a;
}

.standby-menu-area {
  border: 2px solid #e6a23c;
}

.area-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 14px;
  border-bottom: 1px solid #f0f0f0;
  background: linear-gradient(90deg, #fafafa 0%, #ffffff 100%);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left h4 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 6px;
}

.menu-content {
  flex: 1;
  position: relative;
  overflow-y: auto;
  overflow-x: hidden;
  min-height: 400px;
  max-height: calc(100vh - 200px);
  padding-bottom: 20px;
}

.menu-display {
  height: 100%;
  transition: all 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

.menu-display.slide-out {
  transform: translateX(-100%);
  opacity: 0;
}

/* 互换动画效果 */
.menu-display.swap-to-right {
  transform: translateX(100%) scale(0.9);
  opacity: 0.7;
  z-index: 10;
}

.menu-display.swap-to-left {
  transform: translateX(-100%) scale(0.9);
  opacity: 0.7;
  z-index: 10;
}

.empty-state,
.empty-drop-zone {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  text-align: center;
  transition: all 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

.empty-state.slide-in,
.empty-drop-zone.slide-in {
  transform: translateX(0);
  opacity: 1;
}

.empty-drop-zone {
  border: 2px dashed #d3d4d6;
  margin: 20px;
  border-radius: 8px;
  position: relative;
  cursor: pointer;
  transition: all 0.3s ease;
}

.empty-drop-zone:hover {
  border-color: #409eff;
  background-color: rgba(64, 158, 255, 0.03);
}

.empty-drop-zone.drag-over {
  border-color: #67c23a;
  background-color: rgba(103, 194, 58, 0.1);
  border-style: solid;
  transform: scale(1.02);
}

.drop-content {
  padding: 40px;
}

.empty-icon,
.drop-icon {
  font-size: 48px;
  margin-bottom: 16px;
  color: #c0c4cc;
}

.empty-tip,
.drop-tip {
  font-size: 13px;
  color: #c0c4cc;
  margin: 8px 0 0 0;
}

.drag-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(103, 194, 58, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
}

.drag-hint {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 24px;
  background: white;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  color: #67c23a;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.no-menu-workspace {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.welcome-content {
  text-align: center;
  padding: 60px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.welcome-icon {
  font-size: 64px;
  color: #c0c4cc;
  margin-bottom: 20px;
}

.welcome-content h3 {
  margin: 0 0 12px 0;
  font-size: 20px;
  color: #303133;
}

.welcome-content p {
  margin: 0 0 24px 0;
  color: #909399;
}

/* 动画效果 */
.switch-icon-enter-active,
.switch-icon-leave-active {
  transition: all 0.3s ease;
}

.switch-icon-enter-from,
.switch-icon-leave-to {
  transform: scale(0) rotate(180deg);
  opacity: 0;
}

.rotating {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.dish-added-animation {
  animation: dishAdded 0.6s ease-out;
}

@keyframes dishAdded {
  0% {
    transform: scale(1);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  }
  50% {
    transform: scale(1.02);
    box-shadow: 0 8px 24px rgba(67, 194, 58, 0.2);
  }
  100% {
    transform: scale(1);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  }
}

/* 状态标签脉冲动画 */
.pulse {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
  100% {
    opacity: 1;
  }
}

/* 保存按钮样式 */
.header-actions .el-button:disabled {
  background-color: #f5f7fa;
  border-color: #e4e7ed;
  color: #c0c4cc;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .dual-menu-workspace {
    grid-template-columns: 1fr;
    grid-template-rows: 1fr 1fr;
    gap: 16px;
  }
  
  .config-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>
