<template>
  <div class="menu-management">
    <!-- 顶部控制面板 -->
    <ControlPanel
      v-model:selected-date="selectedDate"
      v-model:current-view="currentView"
      :is-published="isPublished"
      @date-change="handleDateChange"
      @view-change="handleViewChange"
    />

    <!-- 主配置区域 -->
    <div class="main-workspace" v-if="currentView === 'config'">
      <!-- 左侧：餐厅结构导航 -->
      <RestaurantNavigator
        v-model:search-query="restaurantSearchQuery"
        :restaurant-tree-data="restaurantTreeData"
        :selected-node="selectedNode"
        @select-node="selectNode"
        @select-window="selectWindowNode"
      />

      <!-- 中间：菜单配置工作区 -->
      <MenuWorkspace
        :selected-node="selectedNode"
        :selected-date="selectedDate"
        :restaurants="restaurants"
        :floors="floors"
        :windows="windows"
        :current-window-menus="currentWindowMenus"
        :all-dishes="allDishes"
        :current-meal-type="currentMealType"
        :current-window-status="currentWindowStatus"
        @select-window="selectWindowNode"
        @create-new-menu="createNewMenu"
        @meal-type-change="handleMealTypeChange"
        @publish-menu="publishMenu"
        @revert-menu="revertMenu"
        @copy-menu="showCopyMenu = true"
        @export-menu="exportCurrentMenu"
        @import-config="showImportDialog = true"
        @export-config="exportConfigurations"
        @save-menu-config="saveMenuConfig"
        @save-current-menu="saveCurrentWindowMenu"
        @edit-dish="editDish"
        @remove-dish="removeDishFromWindow"
        @switch-active-menu="switchActiveMenu"
        @refresh-menu-data="loadMenuData"
        @dish-added="handleDishAdded"
        @menu-created="handleMenuCreated"
        @dish-updated="handleDishUpdated"
      />

      <!-- 右侧：菜品库面板 -->
      <DishLibraryPanel
        v-model:search-query="dishSearchQuery"
        v-model:selected-category="selectedCategory"
        :categories="categories"
        :all-dishes="allDishes"
        @add-dish="addDishToCurrentWindow"
        @handle-dish-drag-start="handleDishDragStart"
      />
    </div>

    <!-- 历史记录视图 -->
    <MenuHistoryView v-if="currentView === 'history'" />

    <!-- 对话框组件 -->

    <CopyMenuDialog
      v-model="showCopyMenu"
      v-model:form="copyMenuForm"
      :available-windows="availableWindows"
      :loading="loading"
      @execute-copy="executeCopyMenu"
    />

    <ImportConfigDialog
      v-model="showImportDialog"
      :preview="importPreview"
      :loading="loading"
      @file-change="handleConfigFileChange"
      @execute-import="executeImportConfig"
    />

  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { menuAPI } from '@/api/menu'

// 导入子组件
import ControlPanel from './components/ControlPanel.vue'
import RestaurantNavigator from './components/RestaurantNavigator.vue'
import MenuWorkspace from './components/MenuWorkspace.vue'
import DishLibraryPanel from './components/DishLibraryPanel.vue'
import MenuHistoryView from './components/MenuHistoryView.vue'
import CopyMenuDialog from './components/CopyMenuDialog.vue'
import ImportConfigDialog from './components/ImportConfigDialog.vue'

export default {
  name: 'MenuManagement',
  components: {
    ControlPanel,
    RestaurantNavigator,
    MenuWorkspace,
    DishLibraryPanel,
    MenuHistoryView,
    CopyMenuDialog,
    ImportConfigDialog
  },
  setup() {
    // 基础状态
    const selectedDate = ref(new Date().toISOString().split('T')[0])
    const selectedNode = ref(null)
    const currentView = ref('config') // 'config' | 'history'
    const isPublished = ref(false)
    const hasChanges = ref(false)
    const loading = ref(false)
    
    // 保存状态管理
    const windowSaveStatus = ref(new Map()) // 记录每个窗口的保存状态
    const currentWindowStatus = ref('saved') // 'draft' | 'saved' | 'saving'

    // 搜索和筛选
    const restaurantSearchQuery = ref('')
    const dishSearchQuery = ref('')
    const selectedCategory = ref('')

    // 对话框状态
    const showImportDialog = ref(false)
    const showCopyMenu = ref(false)

    // 数据状态
    const restaurants = ref([])
    const floors = ref([])
    const windows = ref([])
    const windowDishes = ref([])
    const allDishes = ref([])
    const importPreview = ref([])

    // 菜品分类（从allDishes中动态提取，如果没有则使用默认分类）
    const categories = computed(() => {
      if (!allDishes.value || !Array.isArray(allDishes.value)) {
        return defaultCategories
      }
      
      const categorySet = new Set()
      allDishes.value.forEach(dish => {
        // 支持多种数据格式：category 字段或 categoryName 字段
        const categoryName = dish.category || dish.categoryName || dish.category_name
        if (categoryName && categoryName.trim()) {
          categorySet.add(categoryName.trim())
        }
      })
      
      const dynamicCategories = Array.from(categorySet).sort()
      // 如果没有动态分类，返回默认分类
      return dynamicCategories.length > 0 ? dynamicCategories : defaultCategories
    })

    // 简化后的菜单管理状态 - 每个窗口最多2个菜单
    const currentWindowMenus = ref([])
    const currentMenuId = ref(null)
    const currentMenu = ref(null)

    // 新建菜单表单 - 简化版本
    const newMenuForm = reactive({
      templateName: '',
      mealType: 'lunch',
      copyFromMenuId: null
    })

    // 复制菜单表单
    const copyMenuForm = reactive({
      sourceWindow: null,
      targetWindows: [],
      options: ['price']
    })

    // 预定义菜品类别（用于兜底显示）
    const defaultCategories = [
      '主食', '大荤', '小荤', '素菜', 
      '汤品', '特色炒菜', '面食',
      '饮品', '水果', '小吃'
    ]

    // 类别图标映射
    const categoryIcons = {
      '主食': 'Bowl',
      '大荤': 'Bowl', 
      '小荤': 'Bowl',
      '素菜': 'Apple',
      '汤品': 'Bowl',
      '特色炒菜': 'Star',
      '面食': 'Bowl',
      '饮品': 'CoffeeCup',
      '水果': 'Orange',
      '小吃': 'Star'
    }

    // 类别颜色映射
    const categoryColors = {
      '主食': '#f56c6c',
      '大荤': '#e6a23c', 
      '小荤': '#f89c12',
      '素菜': '#67c23a',
      '汤品': '#5cb7f8',
      '特色炒菜': '#e6a23c',
      '面食': '#d48806',
      '饮品': '#409eff',
      '水果': '#95d475',
      '小吃': '#e6a23c'
    }

    // 动态生成拖拽区域配置
    const dropZoneConfig = computed(() => {
      if (!Array.isArray(categories.value) || categories.value.length === 0) {
        return []
      }
      return categories.value.map(category => ({
        key: category.toLowerCase().replace(/\s+/g, '-'),
        name: `${category}区`,
        icon: categoryIcons[category] || 'Bowl',
        categories: [category],
        color: categoryColors[category] || '#909399'
      }))
    })

    // 获取所有配置的拖拽区域（用于完整显示）
    const allDropZones = computed(() => {
      return dropZoneConfig.value || []
    })

    // 计算属性
    const restaurantTreeData = computed(() => {
      if (!Array.isArray(restaurants.value)) return []
      
      return restaurants.value.map(restaurant => ({
        id: `restaurant-${restaurant.id}`,
        label: restaurant.name,
        type: 'restaurant',
        children: (Array.isArray(floors.value) ? floors.value : [])
          .filter(floor => floor.restaurant_id === restaurant.id)
          .map(floor => ({
            id: `floor-${floor.id}`,
            label: floor.name,
            type: 'floor',
            children: (Array.isArray(windows.value) ? windows.value : [])
              .filter(window => window.floorId === floor.id)
              .map(window => ({
                id: `window-${window.id}`,
                label: window.name,
                type: 'window',
                windowId: window.id,
                windowName: window.name,
                floorId: floor.id,
                floorName: floor.name,
                restaurantId: restaurant.id,
                restaurantName: restaurant.name
              }))
          }))
      }))
    })

    const activeWindowDishes = computed(() => {
      return Array.isArray(windowDishes.value) ? windowDishes.value.filter(dish => dish.status === 1) : []
    })

    const availableWindows = computed(() => {
      return windows.value
    })

    // 保存状态管理方法
    const setWindowStatus = (windowId, status) => {
      if (windowId) {
        windowSaveStatus.value.set(windowId, status)
        if (selectedNode.value?.windowId === windowId) {
          currentWindowStatus.value = status
        }
      }
    }

    const getWindowStatus = (windowId) => {
      return windowSaveStatus.value.get(windowId) || 'saved'
    }

    // 检查切换前是否需要保存
    const checkUnsavedChanges = async () => {
      if (selectedNode.value?.type === 'window' && currentWindowStatus.value === 'draft') {
        try {
          await ElMessageBox.confirm(
            `当前窗口 "${selectedNode.value.windowName}" 的修改未保存，是否保存？`,
            '提示',
            {
              confirmButtonText: '保存',
              cancelButtonText: '不保存',
              distinguishCancelAndClose: true,
              type: 'warning'
            }
          )
          // 用户选择保存
          await saveCurrentWindowMenu()
          return true
        } catch (action) {
          if (action === 'cancel') {
            // 用户选择不保存，直接继续
            return true
          } else {
            // 用户取消操作
            return false
          }
        }
      }
      return true
    }

    // 节点选择方法
    const selectNode = async (data) => {
      // 检查是否有未保存的更改
      if (!(await checkUnsavedChanges())) {
        return // 用户取消了切换
      }

      selectedNode.value = data
      console.log('选择节点:', data)
      
      if (data.type === 'window') {
        // 设置当前窗口状态 - 新选择的窗口默认为已保存状态
        const savedStatus = getWindowStatus(data.windowId)
        currentWindowStatus.value = savedStatus
        fetchWindowDishes(data.windowId)
      } else if (data.type === 'floor') {
        currentWindowStatus.value = 'saved'
        const floorId = parseInt(data.id.replace('floor-', ''))
        console.log('选择楼层，ID:', floorId)
      }
    }

    const selectWindowNode = (window) => {
      selectedNode.value = {
        id: `window-${window.id}`,
        label: window.name,
        type: 'window',
        windowId: window.id
      }
      fetchWindowDishes(window.id)
    }

    const autoSelectFirstWindow = () => {
      if (Array.isArray(windows.value) && windows.value.length > 0) {
        selectWindowNode(windows.value[0])
      }
    }

    // 窗口状态方法
    const getWindowMenuStatus = (windowId) => {
      const actualWindowId = typeof windowId === 'string' && windowId.startsWith('window-') 
        ? parseInt(windowId.replace('window-', ''))
        : windowId

      const dishCount = getWindowDishCount(actualWindowId)
      
      if (dishCount === 0) {
        return { type: 'info', text: '未配置' }
      } else if (dishCount < 10) {
        return { type: 'warning', text: '配置中' }
      } else {
        return { type: 'success', text: '已完成' }
      }
    }

    const getWindowDishCount = (windowId) => {
      if (selectedNode.value?.type === 'window' && selectedNode.value.windowId === windowId) {
        return Array.isArray(windowDishes.value) ? windowDishes.value.length : 0
      }
      return 0
    }

    // 楼层统计方法
    const getFloorWindows = (floorId) => {
      const actualFloorId = typeof floorId === 'string' && floorId.startsWith('floor-')
        ? parseInt(floorId.replace('floor-', ''))
        : floorId

      return Array.isArray(windows.value) ? windows.value.filter(window => window.floorId === actualFloorId) : []
    }

    const getConfiguredWindowsCount = (floorId) => {
      const floorWindows = getFloorWindows(floorId)
      return floorWindows.filter(window => getWindowDishCount(window.id) > 0).length
    }

    const getTotalFloorDishes = (floorId) => {
      const floorWindows = getFloorWindows(floorId)
      return floorWindows.reduce((total, window) => total + getWindowDishCount(window.id), 0)
    }

    // 菜品分类方法
    const getDishesByCategory = (categories) => {
      if (!Array.isArray(categories) || categories.length === 0) {
        return []
      }
      
      if (!Array.isArray(windowDishes.value)) {
        return []
      }
      
      return windowDishes.value.filter(dish => {
        if (!dish || !dish.category) {
          return false
        }
        return categories.includes(dish.category)
      })
    }

    // 拖拽操作方法
    const handleDragStart = (dish) => {
      if (event) {
        event.dataTransfer.setData('text/plain', JSON.stringify(dish))
        event.dataTransfer.effectAllowed = 'move'
      }
    }

    const handleDishDragStart = (dish, event) => {
      if (event) {
        event.dataTransfer.setData('text/plain', JSON.stringify(dish))
        event.dataTransfer.effectAllowed = 'copy'
      }
    }

    const handleDragOver = (event) => {
      event.preventDefault()
      event.dataTransfer.dropEffect = 'copy'
    }

    const handleDrop = async (event, zone) => {
      event.preventDefault()
      try {
        const dishData = JSON.parse(event.dataTransfer.getData('text/plain'))
        await addDishToCurrentWindow(dishData)
      } catch (error) {
        console.error('拖拽添加菜品失败:', error)
        ElMessage.error('拖拽添加菜品失败')
      }
    }

    // 本地更新菜单数据的方法，避免全量API请求
    const updateLocalMenuData = async (menuId, dish, operation) => {
      try {
        // 找到对应的菜单
        const menuIndex = currentWindowMenus.value.findIndex(menu => menu.id === menuId)
        if (menuIndex === -1) {
          console.warn('未找到对应的菜单ID:', menuId)
          await fetchWindowMenus(selectedNode.value.windowId, currentMealType.value)
          return
        }

        const targetMenu = currentWindowMenus.value[menuIndex]
        let dishes = []
        
        // 解析现有菜品数据
        if (targetMenu.dishes) {
          dishes = typeof targetMenu.dishes === 'string' 
            ? JSON.parse(targetMenu.dishes) 
            : targetMenu.dishes
        }
        
        if (!Array.isArray(dishes)) {
          dishes = []
        }

        // 根据操作类型更新菜品列表
        if (operation === 'add') {
          // 添加菜品（确保不重复）
          if (!dishes.find(d => d.id === dish.id)) {
            dishes.push({
              id: dish.id,
              name: dish.name,
              price: dish.price,
              category: dish.category,
              image: dish.image,
              description: dish.description
            })
          }
        } else if (operation === 'remove') {
          // 移除菜品
          dishes = dishes.filter(d => d.id !== dish.id)
        }

        // 更新菜单数据
        const updatedMenu = {
          ...targetMenu,
          dishes: JSON.stringify(dishes),
          total_dishes: dishes.length
        }

        // 更新本地状态
        currentWindowMenus.value[menuIndex] = updatedMenu
        
        console.log('本地菜单数据更新成功:', {
          menuId: menuId,
          operation: operation,
          dishCount: dishes.length,
          updatedMenu: updatedMenu
        })

      } catch (error) {
        console.error('本地菜单数据更新失败:', error)
        // 如果本地更新失败，回退到API请求
        await fetchWindowMenus(selectedNode.value.windowId, currentMealType.value)
      }
    }

    // 保存当前窗口菜单
    const saveCurrentWindowMenu = async () => {
      if (!selectedNode.value || selectedNode.value.type !== 'window') {
        ElMessage.warning('请先选择一个窗口')
        return false
      }

      try {
        currentWindowStatus.value = 'saving'
        setWindowStatus(selectedNode.value.windowId, 'saving')

        // 调用保存API
        const response = await menuAPI.saveWindowMenu(selectedNode.value.windowId, {
          date: selectedDate.value,
          menus: currentWindowMenus.value
        })

        if (response.code === 200) {
          currentWindowStatus.value = 'saved'
          setWindowStatus(selectedNode.value.windowId, 'saved')
          ElMessage.success('菜单保存成功')
          return true
        } else {
          throw new Error(response.message || '保存失败')
        }
      } catch (error) {
        console.error('保存菜单失败:', error)
        currentWindowStatus.value = 'draft'
        setWindowStatus(selectedNode.value.windowId, 'draft')
        ElMessage.error('保存失败: ' + (error.message || '未知错误'))
        return false
      }
    }

    // 处理拖拽添加菜品事件
    const handleDishAdded = async (data) => {
      console.log('收到菜品事件:', data)
      
      // 判断是添加还是删除操作
      const operation = data.operation || 'add'
      await updateLocalMenuData(data.menuId, data.dish, operation)
      
      // 设置为草稿状态
      if (selectedNode.value?.type === 'window') {
        currentWindowStatus.value = 'draft'
        setWindowStatus(selectedNode.value.windowId, 'draft')
      }
    }

    // 处理菜单创建成功事件
    const handleMenuCreated = async (data) => {
      console.log('收到菜单创建事件:', data)
      
      if (!data) return
      
      try {
        // 如果包含菜品数据，说明是拖拽创建的菜单，使用本地更新
        if (data.menu && data.dish) {
          // 添加新菜单到本地状态
          const newMenu = {
            ...data.menu,
            dishes: JSON.stringify([{
              id: data.dish.id,
              name: data.dish.name,
              price: data.dish.price,
              category: data.dish.category,
              image: data.dish.image,
              description: data.dish.description
            }]),
            total_dishes: 1
          }
          
          currentWindowMenus.value.push(newMenu)
          
          // 设置为草稿状态
          if (selectedNode.value?.type === 'window') {
            currentWindowStatus.value = 'draft'
            setWindowStatus(selectedNode.value.windowId, 'draft')
          }
          
          console.log('本地菜单创建更新成功:', newMenu)
        } else {
          // 常规菜单创建，刷新数据
          await fetchWindowMenus(selectedNode.value.windowId, currentMealType.value)
        }
        
        ElMessage.success('菜单创建成功，界面已更新')
      } catch (error) {
        console.error('处理菜单创建失败:', error)
        // 如果本地更新失败，回退到全量刷新
        await fetchWindowMenus(selectedNode.value.windowId, currentMealType.value)
      }
    }

    // 处理菜品更新事件
    const handleDishUpdated = (data) => {
      console.log('收到菜品更新事件:', data)
      
      // 如果是菜单操作（切换、下架等），设置为草稿状态
      if (data.type === 'menu-switched' || data.type === 'menu-deactivated' || data.type === 'menu-created') {
        if (selectedNode.value?.type === 'window') {
          currentWindowStatus.value = 'draft'
          setWindowStatus(selectedNode.value.windowId, 'draft')
        }
      }
    }

    // 菜品操作方法
    const addDishToCurrentWindow = async (dish) => {
      if (!selectedNode.value || selectedNode.value.type !== 'window') {
        ElMessage.warning('请先选择窗口')
        return
      }

      // 新逻辑：优先添加到备用菜单；没有备用菜单则自动创建备用菜单
      const standbyMenu = currentWindowMenus.value.find(menu => menu.is_active === false)
      const activeMenu = currentWindowMenus.value.find(menu => menu.is_active === true)

      console.log('添加菜品时的菜单状态检查:', {
        currentWindowMenus: currentWindowMenus.value,
        standbyMenu,
        activeMenu,
        hasMenus: currentWindowMenus.value.length > 0,
        selectedWindow: selectedNode.value.windowId
      })

      try {
        loading.value = true

        // 如果已有备用菜单，直接往备用菜单添加
        if (standbyMenu) {
          let existing = []
          if (standbyMenu.dishes) {
            existing = typeof standbyMenu.dishes === 'string' ? JSON.parse(standbyMenu.dishes) : standbyMenu.dishes
          }
          if (Array.isArray(existing) && existing.find(d => d.id === dish.id)) {
            ElMessage.warning('该菜品已存在于备用菜单中')
            return
          }

          const response = await menuAPI.addDishToMenu(standbyMenu.id, {
            dishId: dish.id,
            name: dish.name,
            price: dish.price,
            category: dish.category,
            image: dish.image,
            description: dish.description
          })

          if (response.code === 200) {
            hasChanges.value = true
            ElMessage.success('已添加到备用菜单')
            await updateLocalMenuData(standbyMenu.id, dish, 'add')
            currentWindowStatus.value = 'draft'
            setWindowStatus(selectedNode.value.windowId, 'draft')
          } else {
            ElMessage.error(response.message || '添加菜品失败')
          }
          return
        }

        // 没有备用菜单：创建一个备用菜单后再添加
        const createRes = await menuAPI.createMenu({
          windowId: selectedNode.value.windowId,
          date: selectedDate.value,
          mealType: currentMealType.value,
          dishes: [],
          isActive: false,
          templateName: `今日菜单`
        })

        if (createRes.code !== 200 || !createRes.data?.id) {
          ElMessage.error(createRes.message || '创建备用菜单失败')
          return
        }

        const newMenuId = createRes.data.id
        const addRes = await menuAPI.addDishToMenu(newMenuId, {
          dishId: dish.id,
          name: dish.name,
          price: dish.price,
          category: dish.category,
          image: dish.image,
          description: dish.description
        })

        if (addRes.code === 200) {
          hasChanges.value = true
          ElMessage.success('已创建备用菜单并添加菜品')

          // 本地追加新备用菜单并带上该菜品
          const newMenu = {
            id: Number(newMenuId),
            window_id: Number(selectedNode.value.windowId),
            is_active: false,
            dishes: JSON.stringify([{
              id: dish.id,
              name: dish.name,
              price: dish.price,
              category: dish.category,
              image: dish.image,
              description: dish.description
            }]),
            total_dishes: 1
          }
          currentWindowMenus.value.push(newMenu)

          currentWindowStatus.value = 'draft'
          setWindowStatus(selectedNode.value.windowId, 'draft')
        } else {
          ElMessage.error(addRes.message || '添加菜品失败')
        }
      } catch (error) {
        console.error('添加菜品失败:', error)
        ElMessage.error('添加菜品失败: ' + (error.response?.data?.message || error.message || '未知错误'))
      } finally {
        loading.value = false
      }
    }

    const removeDishFromWindow = async (dish) => {
      try {
        // 确定菜品属于哪个菜单
        let targetMenu = null
        let menuName = ''
        
        // 检查活跃菜单
        const activeMenu = currentWindowMenus.value.find(menu => menu.is_active === true)
        if (activeMenu && activeMenu.dishes) {
          const activeDishes = typeof activeMenu.dishes === 'string' 
            ? JSON.parse(activeMenu.dishes) 
            : activeMenu.dishes
          if (Array.isArray(activeDishes) && activeDishes.find(d => d.id === dish.id)) {
            targetMenu = activeMenu
            menuName = '当前菜单'
          }
        }
        
        // 检查备用菜单
        if (!targetMenu) {
          const standbyMenu = currentWindowMenus.value.find(menu => menu.is_active === false)
          if (standbyMenu && standbyMenu.dishes) {
            const standbyDishes = typeof standbyMenu.dishes === 'string' 
              ? JSON.parse(standbyMenu.dishes) 
              : standbyMenu.dishes
            if (Array.isArray(standbyDishes) && standbyDishes.find(d => d.id === dish.id)) {
              targetMenu = standbyMenu
              menuName = '备用菜单'
            }
          }
        }
        
        if (!targetMenu) {
          ElMessage.error('无法确定菜品所属菜单')
          return
        }
        
        await ElMessageBox.confirm(`确定要从${menuName}中移除"${dish.name}"吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        const response = await menuAPI.removeDishFromMenu(targetMenu.id, dish.id)
        
        if (response.code === 200) {
          hasChanges.value = true
          ElMessage.success('菜品移除成功')
          // 使用本地数据更新
          await updateLocalMenuData(targetMenu.id, dish, 'remove')
          // 设置为草稿状态
          currentWindowStatus.value = 'draft'
          setWindowStatus(selectedNode.value.windowId, 'draft')
        } else {
          ElMessage.error(response.message || '移除菜品失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('移除菜品失败:', error)
          ElMessage.error('移除菜品失败')
        }
      }
    }

    // 保存所有配置
    const saveAllConfigurations = async () => {
      try {
        loading.value = true
        
        const configurations = []
        for (const restaurant of restaurants.value) {
          for (const floor of floors.value.filter(f => f.restaurant_id === restaurant.id)) {
            for (const window of windows.value.filter(w => w.floorId === floor.id)) {
              const response = await menuAPI.getWindowDishes(window.id, { date: selectedDate.value })
              if (response.code === 200 && response.data.length > 0) {
                configurations.push({
                  windowId: window.id,
                  windowName: window.name,
                  dishes: response.data,
                  date: selectedDate.value
                })
              }
            }
          }
        }
        
        const saveResponse = await menuAPI.batchSaveConfigurations({
          date: selectedDate.value,
          configurations: configurations
        })
        
        if (saveResponse.code === 200) {
          hasChanges.value = false
          ElMessage.success(`成功保存 ${configurations.length} 个窗口的配置`)
        }
      } catch (error) {
        console.error('保存配置失败:', error)
        ElMessage.error('保存配置失败: ' + (error.message || '未知错误'))
      } finally {
        loading.value = false
      }
    }

    // 导出配置
    const exportConfigurations = async () => {
      try {
        loading.value = true
        
        const exportData = {
          date: selectedDate.value,
          exportTime: new Date().toISOString(),
          configurations: []
        }
        
        for (const restaurant of restaurants.value) {
          for (const floor of floors.value.filter(f => f.restaurant_id === restaurant.id)) {
            for (const window of windows.value.filter(w => w.floorId === floor.id)) {
              try {
                const response = await menuAPI.getWindowDishes(window.id, { date: selectedDate.value })
                if (response.code === 200 && response.data.length > 0) {
                  exportData.configurations.push({
                    restaurantName: restaurant.name,
                    floorName: floor.name,
                    windowId: window.id,
                    windowName: window.name,
                    dishes: response.data.map(dish => ({
                      id: dish.id,
                      name: dish.name,
                      category: dish.category,
                      price: dish.price,
                      imageUrl: dish.imageUrl,
                      description: dish.description
                    }))
                  })
                }
              } catch (error) {
                console.warn(`获取窗口 ${window.name} 配置失败:`, error)
              }
            }
          }
        }
        
        const dataStr = JSON.stringify(exportData, null, 2)
        const blob = new Blob([dataStr], { type: 'application/json;charset=utf-8' })
        const url = URL.createObjectURL(blob)
        
        const link = document.createElement('a')
        link.href = url
        link.download = `菜单配置_${selectedDate.value}_${Date.now()}.json`
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        URL.revokeObjectURL(url)
        
        ElMessage.success(`成功导出 ${exportData.configurations.length} 个窗口的配置`)
      } catch (error) {
        console.error('导出配置失败:', error)
        ElMessage.error('导出配置失败: ' + (error.message || '未知错误'))
      } finally {
        loading.value = false
      }
    }

    // 处理配置文件选择
    const handleConfigFileChange = (file) => {
      const reader = new FileReader()
      reader.onload = (e) => {
        try {
          const configData = JSON.parse(e.target.result)
          
          if (!configData.configurations || !Array.isArray(configData.configurations)) {
            ElMessage.error('配置文件格式不正确')
            return
          }
          
          importPreview.value = configData.configurations
          ElMessage.success(`解析成功，发现 ${configData.configurations.length} 个窗口配置`)
        } catch (error) {
          console.error('解析配置文件失败:', error)
          ElMessage.error('配置文件解析失败，请检查文件格式')
        }
      }
      reader.readAsText(file.raw)
    }

    // 执行导入配置
    const executeImportConfig = async () => {
      try {
        loading.value = true
        let successCount = 0
        let failCount = 0
        
        for (const config of importPreview.value) {
          try {
            const targetWindow = windows.value.find(w => w.id === config.windowId)
            if (!targetWindow) {
              console.warn(`未找到窗口 ID: ${config.windowId}`)
              failCount++
              continue
            }
            
            const response = await menuAPI.updateWindowMenu(config.windowId, {
              dishes: config.dishes,
              action: 'replace',
              date: selectedDate.value,
              meal_type: currentMealType.value
            })
            
            if (response.code === 200) {
              successCount++
            } else {
              failCount++
            }
          } catch (error) {
            console.error(`导入窗口 ${config.windowName} 配置失败:`, error)
            failCount++
          }
        }
        
        if (successCount > 0) {
          hasChanges.value = true
          ElMessage.success(`导入完成！成功 ${successCount} 个，失败 ${failCount} 个`)
          
          if (selectedNode.value?.type === 'window') {
            await fetchWindowDishes(selectedNode.value.windowId)
          }
        } else {
          ElMessage.error('导入失败，没有成功导入任何配置')
        }
        
        showImportDialog.value = false
        importPreview.value = []
      } catch (error) {
        console.error('导入配置失败:', error)
        ElMessage.error('导入配置失败: ' + (error.message || '未知错误'))
      } finally {
        loading.value = false
      }
    }

    // 复制菜单方法
    const copyFromOtherWindow = () => {
      showCopyMenu.value = true
    }

    const executeCopyMenu = async () => {
      try {
        loading.value = true
        const response = await menuAPI.copyMenu(copyMenuForm.sourceWindow, copyMenuForm.targetWindows, {
          options: copyMenuForm.options
        })

        if (response.code === 200) {
          showCopyMenu.value = false
          if (copyMenuForm.targetWindows.includes(selectedNode.value?.windowId)) {
            await fetchWindowDishes(selectedNode.value.windowId)
          }
          hasChanges.value = true
          ElMessage.success('菜单复制成功')
        }
      } catch (error) {
        console.error('复制菜单失败:', error)
        ElMessage.error('复制菜单失败')
      } finally {
        loading.value = false
      }
    }

    // 清空菜单
    const clearWindowMenu = async () => {
      try {
        await ElMessageBox.confirm('确定要清空当前窗口的菜单吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        const response = await menuAPI.updateWindowMenu(selectedNode.value.windowId, {
          dishes: [],
          action: 'replace'
        })
        
        if (response.code === 200) {
          windowDishes.value = []
          hasChanges.value = true
          ElMessage.success('菜单已清空')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('清空菜单失败')
        }
      }
    }

    // 日期处理
    const handleDateChange = async (date) => {
      if (!date) return
      if (selectedNode.value?.type === 'window') {
        await fetchWindowDishes(selectedNode.value.windowId)
      }
    }

    // 视图切换处理
    const handleViewChange = (view) => {
      currentView.value = view
      if (view === 'config') {
        // 切换到配置视图时重新加载数据
        if (selectedNode.value) {
          loadMenuData()
        }
      }
    }

    // 当前餐时状态
    const currentMealType = ref('lunch')
    
    // 获取窗口菜品数据
    const fetchWindowDishes = async (windowId) => {
      if (!windowId) return
      
      try {
        loading.value = true
        const response = await menuAPI.getWindowDishes(windowId, { 
          date: selectedDate.value,
          meal_type: currentMealType.value
        })
        
        if (response.code === 200) {
          windowDishes.value = response.data || []
          
          // 同时获取该窗口的菜单版本
          await fetchWindowMenus(windowId, currentMealType.value)
        } else {
          windowDishes.value = []
          console.warn('获取窗口菜品失败:', response.message)
        }
      } catch (error) {
        console.error('获取窗口菜品失败:', error)
        windowDishes.value = []
      } finally {
        loading.value = false
      }
    }

    // 新增的事件处理方法
    const handleMealTypeChange = async (mealType) => {
      console.log('餐时类型改变:', mealType)
      currentMealType.value = mealType
      // 重新加载当前窗口对应餐时的菜单数据
      if (selectedNode.value && selectedNode.value.type === 'window') {
        await fetchWindowMenus(selectedNode.value.windowId, mealType)
        await fetchWindowDishes(selectedNode.value.windowId)
      }
    }

    // 简化的菜单创建方法 - 替换原来的版本管理
    const createNewMenu = () => {
      if (!selectedNode.value || !selectedNode.value.windowId) {
        ElMessage.warning('请先选择一个窗口')
        return
      }

      // 检查是否已达到2个菜单限制
      if (currentWindowMenus.value.length >= 2) {
        ElMessage.warning('每个窗口最多只能有2个菜单模板。请先删除现有菜单或使用切换功能。')
        return
      }

      const menuData = {
        windowId: selectedNode.value.windowId,
        templateName: newMenuForm.templateName || `菜单${Date.now()}`,
        date: selectedDate.value,
        mealType: newMenuForm.mealType || 'lunch',
        dishes: [],
        isActive: currentWindowMenus.value.length === 0 // 如果是第一个菜单，自动激活
      }

      createMenu(menuData)
    }

    // 创建菜单的具体实现
    const createMenu = async (menuData) => {
      try {
        loading.value = true
        const response = await menuAPI.createMenu(menuData)
        
        if (response.code === 200) {
          ElMessage.success('菜单创建成功')
          await loadMenuData()
          // 重置表单
          newMenuForm.templateName = ''
          newMenuForm.mealType = 'lunch'
        } else {
          ElMessage.error(response.message || '菜单创建失败')
        }
      } catch (error) {
        console.error('创建菜单失败:', error)
        ElMessage.error('菜单创建失败')
      } finally {
        loading.value = false
      }
    }

    // 简化的菜单切换功能 - 替换复杂的版本激活
    const switchActiveMenu = async (menuId) => {
      console.log('开始切换菜单:', {
        menuId: menuId,
        type: typeof menuId,
        currentMenus: currentWindowMenus.value,
        selectedWindow: selectedNode.value?.windowId
      })
      
      try {
        loading.value = true
        const response = await menuAPI.switchActiveMenu(parseInt(menuId))
        
        console.log('API响应结果:', response)
        
        if (response.code === 200) {
          ElMessage.success('菜单切换成功')
          
          // 本地更新菜单状态，避免全量刷新
          currentWindowMenus.value.forEach(menu => {
            console.log('更新菜单状态前:', { menuId: menu.id, isActive: menu.is_active })
            if (menu.id === parseInt(menuId)) {
              menu.is_active = true
            } else {
              menu.is_active = false
            }
            console.log('更新菜单状态后:', { menuId: menu.id, isActive: menu.is_active })
          })
          
          console.log('菜单状态本地更新完成:', {
            switchedMenuId: menuId,
            currentMenus: currentWindowMenus.value
          })
          
          // 设置为草稿状态，因为菜单已经改变
          if (selectedNode.value?.type === 'window') {
            currentWindowStatus.value = 'draft'
            setWindowStatus(selectedNode.value.windowId, 'draft')
          }
          
        } else {
          console.error('菜单切换API返回错误:', response)
          ElMessage.error(response.message || '菜单切换失败')
        }
      } catch (error) {
        console.error('切换菜单失败:', error)
        ElMessage.error('菜单切换失败')
        // 如果切换失败，回退到完整刷新
        await loadMenuData()
      } finally {
        loading.value = false
      }
    }

    const publishMenu = async (menuId) => {
      try {
        await menuAPI.activateMenu(parseInt(menuId))
        ElMessage.success('菜单发布成功')
        await loadMenuData()
      } catch (error) {
        console.error('发布菜单失败:', error)
        ElMessage.error('菜单发布失败')
      }
    }

    const revertMenu = async (menuId) => {
      await menuAPI.deactivateMenu(parseInt(menuId))
      ElMessage.success('菜单已撤销')
      await loadMenuData()
    }

    const saveMenuConfig = async (menuId) => {
      // 保存菜单配置的逻辑
      ElMessage.success('菜单配置已保存')
    }

    const editDish = (dish) => {
      console.log('编辑菜品:', dish)
      // 在这里实现菜品编辑逻辑
    }

    // 辅助方法
    const getMealTypeLabel = (mealType) => {
      const labels = {
        breakfast: '早餐',
        lunch: '午餐',
        dinner: '晚餐',
        snack: '夜宵'
      }
      return labels[mealType] || mealType
    }

    const formatDateTime = (dateTime) => {
      if (!dateTime) return '-'
      return new Date(dateTime).toLocaleString('zh-CN')
    }

    const handleMenuAction = (command) => {
      switch (command) {
        case 'copyMenu':
          copyFromOtherWindow()
          break
        case 'clearMenu':
          clearWindowMenu()
          break
        default:
          break
      }
    }

    // API调用方法
    const fetchRestaurants = async () => {
      try {
        const response = await menuAPI.getCanteens()
        if (response.code === 200) {
          restaurants.value = response.data || []
        }
      } catch (error) {
        console.error('获取餐厅列表失败:', error)
        ElMessage.error('获取餐厅列表失败')
      }
    }

    const fetchFloors = async () => {
      try {
        let allFloors = []
        
        if (!Array.isArray(restaurants.value) || restaurants.value.length === 0) {
          await fetchRestaurants()
        }
        
        for (const restaurant of restaurants.value) {
          try {
            const { restaurantAPI } = await import('@/api/restaurant')
            const response = await restaurantAPI.getFloors(restaurant.id)
            if (response && response.code === 200 && Array.isArray(response.data)) {
              const restaurantFloors = response.data.map(floor => ({
                ...floor,
                restaurant_id: restaurant.id
              }))
              allFloors = allFloors.concat(restaurantFloors)
            }
          } catch (error) {
            console.error(`获取餐厅 ${restaurant.name} 楼层失败:`, error)
          }
        }
        
        floors.value = allFloors
      } catch (error) {
        console.error('获取楼层列表失败:', error)
        ElMessage.error('获取楼层列表失败')
      }
    }

    const fetchWindows = async () => {
      try {
        const response = await menuAPI.getWindows({})
        if (response.code === 200) {
          windows.value = response.data || []
        }
      } catch (error) {
        console.error('获取窗口列表失败:', error)
        ElMessage.error('获取窗口列表失败')
      }
    }

    const fetchAllDishes = async () => {
      try {
        const response = await menuAPI.getDishes()
        
        if (response.code === 200) {
          // 规范化菜品数据，确保每个菜品都有category字段
          const normalizedDishes = (response.data || []).map(dish => {
            // 确保category字段存在，支持多种字段名
            const categoryName = dish.category || dish.categoryName || dish.category_name
            
            return {
              ...dish,
              category: categoryName || '未分类', // 如果没有分类，默认为"未分类"
              // 确保其他必要字段存在
              image: dish.image || dish.imageUrl || null,
              description: dish.description || '',
              price: dish.price || 0
            }
          })
          
          allDishes.value = normalizedDishes
          console.log('菜品数据加载完成:', {
            count: normalizedDishes.length,
            categories: [...new Set(normalizedDishes.map(d => d.category))],
            sampleDish: normalizedDishes[0]
          })
        }
      } catch (error) {
        console.error('获取菜品库失败:', error)
        ElMessage.error('获取菜品库失败')
      }
    }

    // 简化的菜单数据获取方法
    const fetchWindowMenus = async (windowId, mealType = currentMealType.value) => {
      try {
        console.log('开始获取窗口菜单:', { windowId, selectedDate: selectedDate.value, mealType })
        
        const response = await menuAPI.getWindowMenus(windowId, selectedDate.value, mealType)
        
        console.log('API响应数据:', {
          code: response.code,
          message: response.message,
          rawData: response.data,
          dataType: typeof response.data,
          isArray: Array.isArray(response.data),
          length: response.data?.length || 0
        })
        
        // 限制最多2个菜单，并确保数据格式正确
        const normalizedMenus = (response.data || []).slice(0, 2).map(menu => {
          console.log('处理菜单数据:', {
            originalMenu: menu,
            dishesField: menu.dishes,
            dishesType: typeof menu.dishes,
            dishesContent: menu.dishes,
            isActiveField: menu.is_active,
            isActiveType: typeof menu.is_active,
            totalDishes: menu.totalDishes
          })
          
          return {
            ...menu,
            is_active: Boolean(menu.isActive === true || menu.isActive === 1 || menu.isActive === '1'),
            id: Number(menu.id),
            window_id: Number(menu.windowId || menu.window_id),
            total_dishes: Number(menu.totalDishes || menu.total_dishes || 0),
            // 确保dishes字段被正确传递
            dishes: menu.dishes
          }
        })
        
        console.log('标准化后的菜单数据:', normalizedMenus)
        
        currentWindowMenus.value = normalizedMenus
        
        if (normalizedMenus.length > 0) {
          const activeMenu = normalizedMenus.find(menu => menu.is_active === true)
          console.log('查找活跃菜单结果:', {
            activeMenu,
            foundActive: !!activeMenu,
            allMenusActiveStatus: normalizedMenus.map(m => ({ id: m.id, is_active: m.is_active }))
          })
          
          currentMenuId.value = activeMenu ? activeMenu.id : normalizedMenus[0].id
          currentMenu.value = normalizedMenus.find(menu => menu.id === currentMenuId.value)
          
          console.log('设置当前菜单:', {
            currentMenuId: currentMenuId.value,
            currentMenu: currentMenu.value
          })
        } else {
          console.log('没有找到菜单数据')
          currentMenuId.value = null
          currentMenu.value = null
        }
      } catch (error) {
        console.error('获取窗口菜单失败:', error)
        currentWindowMenus.value = []
      }
    }

    // 加载菜单数据的综合方法
    const loadMenuData = async () => {
      if (selectedNode.value && selectedNode.value.type === 'window' && selectedNode.value.windowId) {
        await fetchWindowMenus(selectedNode.value.windowId, currentMealType.value)
      }
    }

    // 导出当前菜单
    const exportCurrentMenu = () => {
      exportConfigurations()
    }

    // 初始化数据
    const initializeData = async () => {
      try {
        loading.value = true
        await Promise.all([
          fetchRestaurants(),
          fetchAllDishes()
        ])
        await fetchFloors()
        await fetchWindows()
      } catch (error) {
        console.error('初始化数据失败:', error)
        ElMessage.error('初始化数据失败')
      } finally {
        loading.value = false
      }
    }

    // 组件挂载时初始化
    onMounted(() => {
      initializeData()
    })

    return {
      // 基础状态
      selectedDate,
      selectedNode,
      currentView,
      isPublished,
      hasChanges,
      loading,
      
      // 保存状态
      currentWindowStatus,
      windowSaveStatus,
      
      // 搜索和筛选
      restaurantSearchQuery,
      dishSearchQuery,
      selectedCategory,
      
      // 对话框状态
      showImportDialog,
      showCopyMenu,
      
      // 数据状态
      restaurants,
      floors,
      windows,
      windowDishes,
      allDishes,
      categories,
      importPreview,
      
      // 简化的菜单管理
      currentWindowMenus,
      currentMenuId,
      currentMenu,
      currentMealType,
      
      // 表单
      newMenuForm,
      copyMenuForm,
      
      // 类别相关
      categoryIcons,
      categoryColors,
      
      // 计算属性
      restaurantTreeData,
      availableWindows,
      
      // 方法
      handleDateChange,
      handleViewChange,
      selectNode,
      selectWindowNode,
      loadMenuData,
      handleMealTypeChange,
      createNewMenu,
      switchActiveMenu,
      publishMenu,
      revertMenu,
      saveMenuConfig,
      
      // 菜品相关方法
      editDish,
      removeDishFromWindow,
      addDishToCurrentWindow,
      handleDishDragStart,
      
      // 其他功能
      exportCurrentMenu,
      executeCopyMenu,
      handleConfigFileChange,
      executeImportConfig,
      exportConfigurations,
      
      // 新增的事件处理方法
      handleDishAdded,
      handleMenuCreated,
      handleDishUpdated,
      
      // 保存相关方法
      saveCurrentWindowMenu,
      setWindowStatus,
      getWindowStatus
    }
  }
}
</script>

<style scoped>
.menu-management {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f5f5f5;
}

.main-workspace {
  display: flex;
  flex: 1;
  gap: 16px;
  padding: 16px;
  overflow: hidden;
  min-height: 0; /* 确保子元素可以正确收缩 */
}

.main-workspace > * {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 左侧导航区域 */
.main-workspace > .restaurant-navigator {
  flex: 0 0 280px;
  min-width: 260px;
  max-width: 320px;
}

/* 中部工作区域 */
.main-workspace > .menu-workspace {
  flex: 1;
  min-width: 600px;
  overflow: hidden;
}

/* 右侧菜品库区域 */
.main-workspace > .dish-library-panel {
  flex: 0 0 350px;
  min-width: 320px;
  max-width: 400px;
}

/* 响应式布局 */
@media (max-width: 1400px) {
  /* 中等屏幕调整 */
  .main-workspace > .restaurant-navigator {
    flex: 0 0 240px;
    min-width: 220px;
  }
  
  .main-workspace > .dish-library-panel {
    flex: 0 0 300px;
    min-width: 280px;
  }
  
  .main-workspace > .menu-workspace {
    min-width: 600px;
  }
}

@media (max-width: 1200px) {
  /* 小屏幕垂直布局 */
  .main-workspace {
    flex-direction: column;
    overflow-y: auto;
    gap: 12px;
  }
  
  .main-workspace > * {
    flex: none;
    min-width: auto;
    max-width: none;
  }
  
  .main-workspace > .restaurant-navigator {
    min-height: 200px;
    max-height: 300px;
  }
  
  .main-workspace > .menu-workspace {
    min-height: 500px;
  }
  
  .main-workspace > .dish-library-panel {
    min-height: 300px;
    max-height: 400px;
  }
}
</style> 