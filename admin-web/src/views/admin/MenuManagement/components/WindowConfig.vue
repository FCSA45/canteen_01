<template>
  <div class="window-config" v-if="selectedNode && selectedNode.type === 'window'">
          <!-- 调试面板 -->
      <el-card style="margin-bottom: 20px; background: #f5f5f5;">
        <template #header>
          <span style="color: #666;">调试信息 (临时)</span>
        </template>
        <div style="font-size: 12px; font-family: monospace;">
          <div><strong>菜单总数:</strong> {{ (props.currentWindowMenus || []).length }}</div>
          <div v-for="(menu, index) in (props.currentWindowMenus || [])" :key="menu.id" style="margin: 10px 0; padding: 10px; border: 1px solid #ddd;">
            <div><strong>菜单 {{ index + 1 }}:</strong></div>
            <div>ID: {{ menu.id }}</div>
            <div>名称: {{ menu.name }}</div>
            <div>是否活跃: {{ menu.is_active }}</div>
            <div>菜品数据类型: {{ typeof menu.dishes }}</div>
            <div>菜品数据: {{ menu.dishes }}</div>
            <div>菜品总数: {{ menu.total_dishes || menu.totalDishes }}</div>
          </div>
        </div>
      </el-card>

      <!-- 双菜单布局 -->
    <div v-if="hasActiveMenu || standbyMenu" class="dual-menu-layout">
      <!-- 左侧：当前菜单 -->
      <div class="menu-card active-menu">
        <div class="card-header">
          <div class="header-left">
            <h4>当前菜单</h4>
            <el-tag type="success" size="small">上架中</el-tag>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleActiveMenuAction" trigger="click">
              <el-button size="small" icon="MoreFilled"></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="edit">编辑菜单</el-dropdown-item>
                  <el-dropdown-item command="copy">复制菜单</el-dropdown-item>
                  <el-dropdown-item command="publish" v-if="activeMenu">发布菜单</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
        
        <div class="card-content">
          <!-- 有活跃菜单时显示 -->
          <div v-if="activeMenu" class="menu-info">
            <p class="menu-name">{{ activeMenu.template_name || activeMenu.name }}</p>
            <p class="menu-stats">
              <span>{{ getTotalDishCount(activeMenu) }} 道菜品</span>
              <span class="separator">|</span>
              <span>{{ getMealTypeName(activeMenu.meal_type) }}</span>
              <span class="separator">|</span>
              <span>{{ formatTime(activeMenu.updated_at) }}</span>
            </p>
          </div>
          
          <!-- 菜品显示 -->
          <div class="menu-dishes-container"
               @dragover.prevent="handleDragOver"
               @dragenter="handleDragEnterActive"
               @dragleave="handleDragLeaveActive"
               @drop="onDropToActive">
            <div v-if="activeMenu">
              <div 
                v-for="(categoryData, categoryName) in getActiveDishes()"
                :key="categoryName"
                class="category-section">
                
                <div class="category-header">
                  <h5>{{ categoryName }}</h5>
                  <span class="category-count">{{ categoryData.dishes.length }}道</span>
                </div>
                
                <div class="dishes-row">
                  <div
                    v-for="dish in categoryData.dishes"
                    :key="dish.id"
                    class="dish-item">
                    
                    <div class="dish-card">
                      <div class="dish-image">
                        <img :src="dish.image || '/default-dish.jpg'" :alt="dish.name">
                      </div>
                      <div class="dish-info">
                        <h6>{{ dish.name }}</h6>
                        <div class="dish-price">¥{{ dish.price }}</div>
                      </div>
                      <div class="dish-actions">
                        <el-button size="small" icon="Edit" circle @click="editDish(dish)" />
                        <el-button size="small" type="danger" icon="Delete" circle @click="removeDish(dish)" />
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 空状态 -->
            <div v-if="!activeMenu || getTotalDishCount(activeMenu) === 0" class="empty-state">
              <el-icon class="empty-icon"><DocumentAdd /></el-icon>
              <p>当前菜单暂无菜品</p>
            </div>
            
            <!-- 拖拽提示 -->
            <div v-if="activeMenu && isDraggingToActive" class="drop-zone-hint">
              <el-icon><Upload /></el-icon>
              <span>拖拽菜品到此处添加到当前菜单</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：备用菜单 -->
      <div class="menu-card standby-menu">
        <div class="card-header">
          <div class="header-left">
            <h4>备用菜单</h4>
            <el-tag type="info" size="small">准备中</el-tag>
          </div>
          <div class="header-right">
            <el-button 
              v-if="standbyMenu"
              size="small" 
              type="success" 
              @click="switchToActive">
              切换上架
            </el-button>
            <el-dropdown @command="handleStandbyMenuAction" trigger="click">
              <el-button size="small" icon="MoreFilled"></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="edit">编辑菜单</el-dropdown-item>
                  <el-dropdown-item command="copy">复制菜单</el-dropdown-item>
                  <el-dropdown-item command="delete" v-if="standbyMenu">删除菜单</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
        
        <div class="card-content">
          <!-- 有备用菜单时显示 -->
          <div v-if="standbyMenu" class="menu-info">
            <p class="menu-name">{{ standbyMenu.template_name || standbyMenu.name }}</p>
            <p class="menu-stats">
              <span>{{ getTotalDishCount(standbyMenu) }} 道菜品</span>
              <span class="separator">|</span>
              <span>{{ getMealTypeName(standbyMenu.meal_type) }}</span>
              <span class="separator">|</span>
              <span>{{ formatTime(standbyMenu.updated_at) }}</span>
            </p>
          </div>
          
          <!-- 菜品显示或拖拽区域 -->
          <div class="menu-dishes-container" 
               @dragover.prevent="handleDragOver"
               @dragenter="handleDragEnterStandby"
               @dragleave="handleDragLeaveStandby"
               @drop="onDropToStandby">
            
            <!-- 已有备用菜单的菜品显示 -->
            <div v-if="standbyMenu">
              <div 
                v-for="(categoryData, categoryName) in getStandbyDishes()"
                :key="categoryName"
                class="category-section">
                
                <div class="category-header">
                  <h5>{{ categoryName }}</h5>
                  <span class="category-count">{{ categoryData.dishes.length }}道</span>
                </div>
                
                <div class="dishes-row">
                  <div
                    v-for="dish in categoryData.dishes"
                    :key="dish.id"
                    class="dish-item">
                    
                    <div class="dish-card">
                      <div class="dish-image">
                        <img :src="dish.image || '/default-dish.jpg'" :alt="dish.name">
                      </div>
                      <div class="dish-info">
                        <h6>{{ dish.name }}</h6>
                        <div class="dish-price">¥{{ dish.price }}</div>
                      </div>
                      <div class="dish-actions">
                        <el-button size="small" icon="Edit" circle @click="editDish(dish)" />
                        <el-button size="small" type="danger" icon="Delete" circle @click="removeDish(dish)" />
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 空状态或创建提示 -->
            <div v-else class="empty-standby-state">
              <el-icon class="empty-icon"><Plus /></el-icon>
              <p>创建备用菜单</p>
              <el-button type="primary" @click="createStandbyMenu">新建备用菜单</el-button>
            </div>
            
            <!-- 拖拽提示 -->
            <div v-if="standbyMenu && isDraggingToStandby" class="drop-zone-hint">
              <el-icon><Upload /></el-icon>
              <span>拖拽菜品到此处添加到备用菜单</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 无菜单状态 -->
    <div v-else class="no-menu-state">
      <el-icon class="empty-icon"><DocumentAdd /></el-icon>
      <p>该窗口暂无菜单配置</p>
      <el-button type="primary" @click="showNewMenuDialog">创建第一个菜单</el-button>
    </div>

    <!-- 新建菜单对话框 -->
    <NewMenuDialog 
      v-if="selectedNode && selectedNode.windowId && selectedDate"
      v-model="showNewMenuDialogFlag"
      :window-id="selectedNode.windowId"
      :selected-date="selectedDate"
      :current-meal-type="currentMealType"
      :existing-menus="currentWindowMenus"
      @success="handleMenuCreated" />
  </div>
</template>

<script>
import { ref, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DocumentAdd, Plus, Upload, MoreFilled } from '@element-plus/icons-vue'
import { menuAPI } from '@/api/menu'
import NewMenuDialog from './NewMenuDialog.vue'

export default {
  name: 'WindowConfig',
  components: {
    DocumentAdd,
    Plus,
    Upload,
    MoreFilled,
    NewMenuDialog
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
    allDishes: {
      type: Array,
      default: () => []
    },
    currentMealType: {
      type: String,
      default: 'lunch'
    }
  },
  emits: [
    'mealTypeChange',
    'publishMenu',
    'revertMenu', 
    'editDish',
    'removeDish',
    'switchActiveMenu',
    'createMenu',
    'refresh',
    'dishAdded',
    'menuCreated'
  ],
  setup(props, { emit }) {
    const showNewMenuDialogFlag = ref(false)
    const isDraggingToActive = ref(false)
    const isDraggingToStandby = ref(false)

    // 监听菜单变化，用于调试
    watch(() => props.currentWindowMenus, (newMenus) => {
      console.log('菜单数据变化检测:', {
        menusCount: newMenus?.length || 0,
        menus: newMenus?.map(menu => ({
          id: menu.id,
          name: menu.name,
          isActive: menu.is_active,
          dishes: menu.dishes,
          dishesType: typeof menu.dishes,
          totalDishes: menu.total_dishes || menu.totalDishes
        }))
      })
    }, { deep: true, immediate: true })

    // 计算属性：活跃菜单
    const activeMenu = computed(() => {
      const menus = props.currentWindowMenus || []
      const menu = menus.find(menu => menu.is_active === true) || null
      // 添加调试信息
      console.log('计算活跃菜单:', {
        currentWindowMenus: menus,
        activeMenu: menu,
        hasMenus: menus.length > 0
      })
      return menu
    })

    // 计算属性：备用菜单
    const standbyMenu = computed(() => {
      const menus = props.currentWindowMenus || []
      const menu = menus.find(menu => menu.is_active === false) || null
      // 添加调试信息
      console.log('计算备用菜单:', {
        standbyMenu: menu,
        allMenus: menus
      })
      return menu
    })

    // 计算属性：是否有活跃菜单
    const hasActiveMenu = computed(() => {
      const hasActive = activeMenu.value !== null
      console.log('是否有活跃菜单:', hasActive, '菜单数据:', activeMenu.value)
      return hasActive
    })

    // 获取活跃菜单的菜品，按分类分组
    const getActiveDishes = () => {
      if (!activeMenu.value || !activeMenu.value.dishes) {
        console.log('活跃菜单菜品为空:', {
          hasActiveMenu: !!activeMenu.value,
          dishes: activeMenu.value?.dishes,
          menuData: activeMenu.value
        })
        return {}
      }
      
      try {
        const dishes = typeof activeMenu.value.dishes === 'string' 
          ? JSON.parse(activeMenu.value.dishes) 
          : activeMenu.value.dishes
        
        console.log('活跃菜单菜品数据:', {
          rawDishes: activeMenu.value.dishes,
          parsedDishes: dishes,
          isArray: Array.isArray(dishes),
          length: Array.isArray(dishes) ? dishes.length : 0,
          firstDish: Array.isArray(dishes) && dishes.length > 0 ? dishes[0] : null
        })
        
        return groupDishesByCategory(dishes)
      } catch (error) {
        console.error('解析活跃菜单菜品失败:', error, '原始数据:', activeMenu.value.dishes)
        return {}
      }
    }

    // 获取备用菜单的菜品，按分类分组  
    const getStandbyDishes = () => {
      if (!standbyMenu.value || !standbyMenu.value.dishes) {
        console.log('备用菜单菜品为空:', {
          hasStandbyMenu: !!standbyMenu.value,
          dishes: standbyMenu.value?.dishes,
          menuData: standbyMenu.value
        })
        return {}
      }
      
      try {
        const dishes = typeof standbyMenu.value.dishes === 'string' 
          ? JSON.parse(standbyMenu.value.dishes) 
          : standbyMenu.value.dishes
        
        console.log('备用菜单菜品数据:', {
          rawDishes: standbyMenu.value.dishes,
          parsedDishes: dishes,
          isArray: Array.isArray(dishes),
          length: Array.isArray(dishes) ? dishes.length : 0,
          firstDish: Array.isArray(dishes) && dishes.length > 0 ? dishes[0] : null
        })
        
        return groupDishesByCategory(dishes)
      } catch (error) {
        console.error('解析备用菜单菜品失败:', error)
        return {}
      }
    }

    // 按分类分组菜品
    const groupDishesByCategory = (dishes) => {
      const grouped = {}
      
      if (!Array.isArray(dishes)) return grouped
      
      dishes.forEach(dish => {
        const category = dish.category || '其他'
        if (!grouped[category]) {
          grouped[category] = { dishes: [] }
        }
        grouped[category].dishes.push(dish)
      })
      
      return grouped
    }

    // 获取菜单菜品总数
    const getTotalDishCount = (menu) => {
      if (!menu || !menu.dishes) return 0
      
      try {
        const dishes = typeof menu.dishes === 'string' 
          ? JSON.parse(menu.dishes) 
          : menu.dishes
        return Array.isArray(dishes) ? dishes.length : 0
      } catch (error) {
        return 0
      }
    }

    // 切换到活跃状态（将备用菜单变为活跃）
    const switchToActive = async () => {
      console.log('switchToActive 被调用:', {
        standbyMenu: standbyMenu.value,
        standbyMenuId: standbyMenu.value?.id
      })
      
      if (!standbyMenu.value) {
        console.warn('没有备用菜单，无法切换')
        return
      }
      
      try {
        await ElMessageBox.confirm('确定要将备用菜单切换为活跃状态吗？', '确认切换', {
          type: 'warning'
        })
        
        console.log('用户确认切换，发出事件:', standbyMenu.value.id)
        emit('switchActiveMenu', standbyMenu.value.id)
      } catch (error) {
        console.log('用户取消切换操作')
      }
    }

    // 切换到备用状态（创建新的备用菜单）
    const switchToStandby = () => {
      showNewMenuDialogFlag.value = true
    }

    // 餐次切换
    const changeMealType = (newMealType) => {
      emit('mealTypeChange', newMealType)
    }

    // 编辑菜品
    const editDish = (dish) => {
      emit('editDish', dish)
    }

    // 移除菜品
    const removeDish = async (dish) => {
      try {
        console.log('尝试移除菜品:', dish)
        console.log('当前活动菜单:', activeMenu.value)
        console.log('当前备用菜单:', standbyMenu.value)
        
        // 更可靠的菜品归属判断
        let targetMenuId = null
        let menuName = ''
        
        // 首先检查活动菜单
        if (activeMenu.value) {
          const activeDishes = getActiveDishes()
          const inActiveMenu = Object.values(activeDishes).some(categoryData => 
            categoryData.dishes && categoryData.dishes.some(d => d.id === dish.id)
          )
          
          if (inActiveMenu) {
            targetMenuId = activeMenu.value.id
            menuName = '当前菜单'
          }
        }
        
        // 如果不在活动菜单中，检查备用菜单
        if (!targetMenuId && standbyMenu.value) {
          const standbyDishes = getStandbyDishes()
          const inStandbyMenu = Object.values(standbyDishes).some(categoryData => 
            categoryData.dishes && categoryData.dishes.some(d => d.id === dish.id)
          )
          
          if (inStandbyMenu) {
            targetMenuId = standbyMenu.value.id
            menuName = '备用菜单'
          }
        }
        
        console.log('目标菜单ID:', targetMenuId, '菜单名称:', menuName)
        
        if (!targetMenuId) {
          ElMessage.error('无法确定菜品所属菜单，请刷新页面后重试')
          return
        }
        
        await ElMessageBox.confirm(`确定要从${menuName}中移除"${dish.name}"吗？`, '确认移除', {
          type: 'warning'
        })
        
        const response = await menuAPI.removeDishFromMenu(targetMenuId, dish.id)
        
        if (response.code === 200) {
          ElMessage.success('菜品移除成功')
          // 刷新菜单数据而不是发送事件
          emit('refresh-menu-data')
        } else {
          ElMessage.error(response.message || '移除菜品失败')
        }
        
      } catch (error) {
        if (error !== 'cancel') {
          console.error('移除菜品失败:', error)
          ElMessage.error('移除菜品失败: ' + (error.message || error))
        }
      }
    }

    // 删除备用菜单
    const deleteStandbyMenu = async () => {
      try {
        if (!standbyMenu.value) {
          ElMessage.error('没有备用菜单可以删除')
          return
        }

        await ElMessageBox.confirm(
          `确定要删除备用菜单"${standbyMenu.value.name || '未命名菜单'}"吗？删除后无法恢复。`,
          '确认删除',
          {
            type: 'warning',
            confirmButtonText: '确定删除',
            cancelButtonText: '取消'
          }
        )

        const response = await menuAPI.deleteMenu(standbyMenu.value.id)
        
        if (response.code === 200) {
          ElMessage.success('备用菜单删除成功')
          
          // 立即清空本地的备用菜单状态，避免状态不一致
          console.log('删除前的备用菜单:', standbyMenu.value)
          standbyMenu.value = null
          console.log('删除后的备用菜单:', standbyMenu.value)
          
          // 刷新菜单数据
          emit('refresh-menu-data')
        } else {
          ElMessage.error(response.message || '删除菜单失败')
        }

      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除备用菜单失败:', error)
          ElMessage.error('删除备用菜单失败')
        }
      }
    }

    // 创建备用菜单
    const createStandbyMenu = () => {
      showNewMenuDialogFlag.value = true
    }

    // 显示新建菜单对话框
    const showNewMenuDialog = () => {
      showNewMenuDialogFlag.value = true
    }

    // 处理菜单创建成功
    const handleMenuCreated = (result) => {
      showNewMenuDialogFlag.value = false
      
      // 如果创建的菜单餐次与当前不同，提示用户切换
      if (result.shouldSwitchMealType) {
        ElMessage.info(`菜单创建成功！已切换到${getMealTypeName(result.mealType)}模式`)
        emit('mealTypeChange', result.mealType)
      }
      
      // 发出特定的菜单创建事件，而不是通用刷新
      emit('menuCreated', result.menu)
    }

    // 处理活跃菜单操作
    const handleActiveMenuAction = (command) => {
      switch (command) {
        case 'edit':
          // 编辑菜单逻辑
          break
        case 'copy':
          // 复制菜单逻辑
          break
        case 'publish':
          emit('publishMenu')
          break
      }
    }

    // 处理备用菜单操作
    const handleStandbyMenuAction = (command) => {
      switch (command) {
        case 'edit':
          // 编辑菜单逻辑
          break
        case 'copy':
          // 复制菜单逻辑
          break
        case 'delete':
          // 删除菜单逻辑
          deleteStandbyMenu()
          break
      }
    }

    // 拖拽处理
    const handleDragOver = (event) => {
      event.preventDefault()
      event.dataTransfer.dropEffect = 'copy'
    }

    const handleDragEnterActive = (event) => {
      event.preventDefault()
      isDraggingToActive.value = true
    }

    const handleDragLeaveActive = (event) => {
      event.preventDefault()
      isDraggingToActive.value = false
    }

    const handleDragEnterStandby = (event) => {
      event.preventDefault()
      isDraggingToStandby.value = true
    }

    const handleDragLeaveStandby = (event) => {
      event.preventDefault()
      isDraggingToStandby.value = false
    }

    // 拖拽到活跃菜单
    const onDropToActive = async (event) => {
      event.preventDefault()
      isDraggingToActive.value = false
      
      try {
        // 获取拖拽的菜品数据
        const dishData = JSON.parse(event.dataTransfer.getData('text/plain'))
        
        if (!activeMenu.value) {
          ElMessage.warning('请先创建或激活一个菜单')
          return
        }
        
        console.log('拖拽添加菜品到活动菜单:', dishData)
        console.log('当前活动菜单状态:', activeMenu.value)
        
        if (!activeMenu.value || !activeMenu.value.id) {
          console.error('活动菜单ID无效:', activeMenu.value)
          ElMessage.error('活动菜单状态无效，请刷新页面后重试')
          return
        }
        
        // 直接调用API添加菜品，让后端来判断是否已存在
        const response = await menuAPI.addDishToMenu(activeMenu.value.id, {
          dishId: dishData.id,
          name: dishData.name,
          price: dishData.price,
          category: dishData.categoryName || dishData.category,
          image: dishData.image,
          description: dishData.description
        })
        
        if (response.code === 200) {
          // 检查是否是"菜品已存在"的情况
          if (response.data && response.data.exists) {
            ElMessage.warning(`菜品"${dishData.name}"已在当前菜单中，无需重复添加`)
            
            // 建议用户检查菜单数据是否同步
            setTimeout(() => {
              ElMessage.info('如果看不到菜品，请尝试刷新页面同步数据')
              // 自动触发数据刷新
              emit('refresh-menu-data')
            }, 2000)
          } else {
            ElMessage.success(`"${dishData.name}" 已添加到当前菜单`)
            // 刷新菜单数据
            emit('refresh-menu-data')
          }
        } else {
          // 如果是菜品已存在的错误，给出更友好的提示
          if (response.message && response.message.includes('已存在')) {
            ElMessage.warning(`菜品"${dishData.name}"已在当前菜单中，无需重复添加`)
            
            // 建议用户检查菜单数据是否同步
            setTimeout(() => {
              ElMessage.info('如果看不到菜品，请尝试刷新页面同步数据')
              // 自动触发数据刷新
              emit('refresh-menu-data')
            }, 2000)
          } else {
            ElMessage.error(response.message || '添加菜品失败')
          }
        }
        
      } catch (error) {
        console.error('拖拽添加菜品失败:', error)
        
        // 根据错误类型给出不同的提示
        if (error.response && error.response.data) {
          const errorData = error.response.data
          if (errorData.message && errorData.message.includes('已存在')) {
            ElMessage.warning('该菜品已在菜单中，如果看不到请刷新页面')
            // 自动触发数据刷新
            emit('refresh-menu-data')
          } else {
            ElMessage.error('添加菜品失败: ' + errorData.message)
          }
        } else {
          ElMessage.error('添加菜品失败，请检查网络连接')
        }
      }
    }

    // 拖拽到备用菜单
    const onDropToStandby = async (event) => {
      event.preventDefault()
      isDraggingToStandby.value = false
      
      try {
        // 获取拖拽的菜品数据
        const dishData = JSON.parse(event.dataTransfer.getData('text/plain'))
        
        if (!standbyMenu.value) {
          ElMessage.warning('请先创建备用菜单')
          return
        }
        
        console.log('拖拽添加菜品到备用菜单:', dishData)
        console.log('当前备用菜单状态:', standbyMenu.value)
        
        if (!standbyMenu.value || !standbyMenu.value.id) {
          console.error('备用菜单ID无效:', standbyMenu.value)
          ElMessage.error('备用菜单状态无效，请刷新页面后重试')
          return
        }
        
        // 直接调用API添加菜品，让后端来判断是否已存在
        const response = await menuAPI.addDishToMenu(standbyMenu.value.id, {
          dishId: dishData.id,
          name: dishData.name,
          price: dishData.price,
          category: dishData.categoryName || dishData.category,
          image: dishData.image,
          description: dishData.description
        })
        
        if (response.code === 200) {
          // 检查是否是"菜品已存在"的情况
          if (response.data && response.data.exists) {
            ElMessage.warning(`菜品"${dishData.name}"已在备用菜单中，无需重复添加`)
            
            // 建议用户检查菜单数据是否同步
            setTimeout(() => {
              ElMessage.info('如果看不到菜品，请尝试刷新页面同步数据')
              // 自动触发数据刷新
              emit('refresh-menu-data')
            }, 2000)
          } else {
            ElMessage.success(`"${dishData.name}" 已添加到备用菜单`)
            // 刷新菜单数据
            emit('refresh-menu-data')
          }
        } else {
          // 如果是菜品已存在的错误，给出更友好的提示
          if (response.message && response.message.includes('已存在')) {
            ElMessage.warning(`菜品"${dishData.name}"已在备用菜单中，无需重复添加`)
            
            // 建议用户检查菜单数据是否同步
            setTimeout(() => {
              ElMessage.info('如果看不到菜品，请尝试刷新页面同步数据')
              // 自动触发数据刷新
              emit('refresh-menu-data')
            }, 2000)
          } else {
            ElMessage.error(response.message || '添加菜品失败')
          }
        }
        
      } catch (error) {
        console.error('拖拽添加菜品失败:', error)
        
        // 根据错误类型给出不同的提示
        if (error.response && error.response.data) {
          const errorData = error.response.data
          if (errorData.message && errorData.message.includes('已存在')) {
            ElMessage.warning('该菜品已在备用菜单中，如果看不到请刷新页面')
            // 自动触发数据刷新
            emit('refresh-menu-data')
          } else {
            ElMessage.error('添加菜品失败: ' + errorData.message)
          }
        } else {
          ElMessage.error('添加菜品失败，请检查网络连接')
        }
      }
    }

    // 格式化时间
    const formatTime = (time) => {
      if (!time) return '--'
      return new Date(time).toLocaleString('zh-CN')
    }

    // 获取餐次中文名称
    const getMealTypeName = (mealType) => {
      const mealTypes = {
        breakfast: '早餐',
        lunch: '午餐', 
        dinner: '晚餐',
        snack: '小食'
      }
      return mealTypes[mealType] || mealType
    }

    // 添加菜品到指定菜单的通用方法
    const addDishToTargetMenu = async (dish, targetMenu, menuName) => {
      try {
        // 检查菜品是否已存在
        const menuDishes = targetMenu === activeMenu.value ? getActiveDishes() : getStandbyDishes()
        const dishExists = Object.values(menuDishes).some(categoryData => 
          categoryData.dishes.some(d => d.id === dish.id)
        )
        
        if (dishExists) {
          ElMessage.warning(`该菜品已存在于${menuName}中`)
          return false
        }
        
        const response = await menuAPI.addDishToMenu(targetMenu.id, {
          dishId: dish.id,
          name: dish.name,
          price: dish.price,
          category: dish.category,
          image: dish.image,
          description: dish.description
        })
        
        if (response.code === 200) {
          ElMessage.success(`"${dish.name}" 已添加到${menuName}`)
          emit('refresh')
          return true
        } else {
          ElMessage.error(response.message || '添加菜品失败')
          return false
        }
        
      } catch (error) {
        console.error('添加菜品失败:', error)
        ElMessage.error('添加菜品失败')
        return false
      }
    }

    return {
      showNewMenuDialogFlag,
      isDraggingToActive,
      isDraggingToStandby,
      activeMenu,
      standbyMenu,
      hasActiveMenu,
      getActiveDishes,
      getStandbyDishes,
      getTotalDishCount,
      switchToActive,
      switchToStandby,
      changeMealType,
      editDish,
      removeDish,
      deleteStandbyMenu,
      createStandbyMenu,
      showNewMenuDialog,
      handleMenuCreated,
      handleActiveMenuAction,
      handleStandbyMenuAction,
      handleDragOver,
      handleDragEnterActive,
      handleDragLeaveActive,
      handleDragEnterStandby,
      handleDragLeaveStandby,
      onDropToStandby,
      onDropToActive,
      addDishToTargetMenu,
      formatTime,
      getMealTypeName
    }
  }
}
</script>

<style scoped>
.window-config {
  height: 100%;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

.dual-menu-layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  height: calc(100vh - 200px); /* 明确计算可用高度 */
  min-height: 500px; /* 确保最小高度 */
}

.menu-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: 2px solid transparent;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden; /* 防止内容溢出 */
}

.menu-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.active-menu {
  border-color: #67c23a;
}

.standby-menu {
  border-color: #909399;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
  border-radius: 8px 8px 0 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-content {
  flex: 1;
  padding: 20px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.menu-info {
  margin-bottom: 16px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
  border-left: 4px solid #409eff;
}

.menu-name {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.menu-stats {
  margin: 0;
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 8px;
}

.separator {
  color: #e4e7ed;
}

.menu-dishes-container {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  position: relative;
  min-height: 0;
  max-height: calc(100% - 20px); /* 预留底部空间 */
  padding-bottom: 60px; /* 为拖拽提示预留空间 */
  transition: background-color 0.3s ease;
}

.menu-dishes-container:dragover {
  background-color: rgba(64, 158, 255, 0.05);
  border: 2px dashed #409eff;
  border-radius: 8px;
}

/* 滚动条样式优化 */
.menu-dishes-container::-webkit-scrollbar {
  width: 6px;
}

.menu-dishes-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.menu-dishes-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.menu-dishes-container::-webkit-scrollbar-thumb:hover {
  background: #a1a1a1;
}

.category-section {
  margin-bottom: 20px;
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  position: sticky;
  top: 0;
  background: white;
  z-index: 2;
  padding: 8px 0;
}

.category-header h5 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: #606266;
}

.category-count {
  font-size: 12px;
  color: #909399;
}

.dishes-row {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}

.dish-item {
  position: relative;
}

.dish-card {
  background: white;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  overflow: hidden;
  transition: all 0.3s ease;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.dish-card:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
}

.dish-image {
  position: relative;
  height: 80px;
  overflow: hidden;
}

.dish-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.dish-info {
  padding: 8px 12px;
  flex: 1;
}

.dish-info h6 {
  margin: 0 0 4px 0;
  font-size: 13px;
  font-weight: 500;
  color: #303133;
  line-height: 1.2;
}

.dish-price {
  font-size: 12px;
  color: #f56c6c;
  font-weight: 600;
}

.dish-actions {
  position: absolute;
  top: 4px;
  right: 4px;
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.dish-card:hover .dish-actions {
  opacity: 1;
}

.empty-state,
.empty-standby-state,
.no-menu-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  color: #909399;
  text-align: center;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
  color: #c0c4cc;
}

.drop-zone-hint {
  position: absolute;
  bottom: 8px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: rgba(64, 158, 255, 0.9);
  border: 2px solid #409eff;
  border-radius: 8px;
  font-size: 13px;
  color: white;
  font-weight: 500;
  pointer-events: none; /* 防止阻挡滚动事件 */
  z-index: 10;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  animation: dropHintPulse 1.5s infinite;
}

@keyframes dropHintPulse {
  0%, 100% {
    transform: translateX(-50%) scale(1);
    opacity: 0.9;
  }
  50% {
    transform: translateX(-50%) scale(1.05);
    opacity: 1;
  }
}
</style>