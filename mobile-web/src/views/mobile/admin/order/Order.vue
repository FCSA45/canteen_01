<template>
  <div class="mobile-orders">
    <!-- 未分配窗口提示 -->
    <div v-if="!hasValidWindowId" class="no-window-assignment">
      <div class="no-window-card">
        <div class="no-window-icon">
          <el-icon size="64" color="#909399">
            <Warning />
          </el-icon>
        </div>
        <h3 class="no-window-title">您尚未被分配工作窗口</h3>
        <p class="no-window-description">
          当前账号未绑定具体的工作窗口，无法进行订单管理操作。
          <br>请联系管理员为您分配工作窗口。
        </p>
        <div class="no-window-info">
          <div class="info-item">
            <span class="label">员工姓名：</span>
            <span class="value">{{ userStore.userInfo?.realName || userStore.userInfo?.username || '未知' }}</span>
          </div>
          <div class="info-item">
            <span class="label">工号：</span>
            <span class="value">{{ userStore.userInfo?.staffId || '未设置' }}</span>
          </div>
          <div class="info-item">
            <span class="label">联系电话：</span>
            <span class="value">{{ userStore.userInfo?.phone || '未设置' }}</span>
          </div>
        </div>
        <div class="no-window-actions">
          <el-button type="primary" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            切换账号
          </el-button>
          <el-button @click="refreshUserInfo">
            <el-icon><Refresh /></el-icon>
            刷新信息
          </el-button>
        </div>
      </div>
    </div>

    <!-- 正常工作界面 -->
    <template v-else>
      <!-- 商家控制功能区域 -->
      <window-info 
        :windowId="currentWindowId"
        :windowStatus="windowStatus"
        :windowInfo="windowInfo"
        @edit-location="handleEditLocation" 
        @edit-time="handleEditTime" 
        @edit-name="handleEditName" 
        @status-change="handleWindowStatusChange" 
        @edit-window="handleEditWindow" 
        @open-print-settings="navigateToPrintSettings"
        @logout="handleLogout"
      />

      <!-- 自动接单控制区域 -->
      <auto-accept-control
        v-if="hasValidWindowId"
        :windowId="currentWindowId"
        @status-change="handleAutoAcceptStatusChange"
      />

      <!-- 窗口编辑对话框 -->
      <window-edit-dialog
        v-model="editDialogVisible"
        :windowData="currentWindowData"
        @updated="handleWindowUpdated"
      />

      <!-- 订单状态切换 - 标签页 -->
      <order-tabs 
        v-model="activeStatus"
        :windowId="currentWindowId"
        :pendingCount="pendingCount"
        :refundCount="refundCount"
        @tab-change="handleStatusChange"
        @update:modelValue="(val) => activeStatus = val"
      />

      <!-- 改进搜索和筛选区域 -->
      <search-filter 
        v-if="activeStatus !== 'refund' && hasValidWindowId"
        v-model="searchQuery"
        :windowId="currentWindowId"
        :filterType="filterType"
        :filterValue="filterValue"
        :dateRange="dateRange"
        :priceRange="priceRange"
        :hasActiveFilters="hasActiveFilters"
        @update:searchQuery="(val) => searchQuery = val"
        @update:filterType="(val) => filterType = val"
        @update:filterValue="(val) => filterValue = val"
        @update:dateRange="(val) => dateRange = val"
        @update:priceRange="(val) => priceRange = val"
        @search="handleSearch"
        @filter="handleFilter"
        @reset-filter="handleResetFilter"
      />

      <!-- 订单列表区域 -->
      <div class="orders-list-container">
        <!-- 待处理订单 -->
        <order-list-pending 
          v-if="activeStatus === 'pending' && hasValidWindowId"
          :orders="pendingOrders"
          :loading="loading"
          :windowId="currentWindowId"
          @accept="acceptOrder"
          @reject="rejectOrder"
        />
        
        <!-- 进行中订单 -->
        <order-list-processing
          v-else-if="activeStatus === 'processing' && hasValidWindowId"
          :orders="processingOrders"
          :loading="loading"
          :windowId="currentWindowId"
          @complete="completeOrder"
        />
        
        <!-- 已完成订单 -->
        <order-list-completed
          v-else-if="activeStatus === 'completed' && hasValidWindowId"
          :orders="completedOrders"
          :loading="loading"
          :windowId="currentWindowId"
          @refresh="loadCompletedOrders"
        />
        
        <!-- 退款申请订单 -->
        <order-list-refund
          v-else-if="activeStatus === 'refund' && hasValidWindowId"
          :orders="refundOrders"
          :loading="loading"
          :windowId="currentWindowId"
          @handle-refund="handleRefundAction"
        />
        
        <!-- 无有效窗口ID时的提示 -->
        <div v-if="!hasValidWindowId" class="no-window-notice">
          <el-icon size="48"><Warning /></el-icon>
          <h3>暂未分配工作窗口</h3>
          <p>您还没有被分配到具体的工作窗口，请联系管理员进行分配。</p>
          <el-button type="primary" @click="refreshUserInfo" :loading="loading">
            刷新状态
          </el-button>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Warning, SwitchButton, Refresh, InfoFilled } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user' // 导入用户store
import dayjs from 'dayjs'
import WindowInfo from './components/WindowInfo.vue'
import WindowEditDialog from './components/WindowEditDialog.vue'
import OrderTabs from './components/OrderTabs.vue'
import SearchFilter from './components/SearchFilter.vue'
import OrderListPending from './components/OrderListPending.vue'
import OrderListProcessing from './components/OrderListProcessing.vue'
import OrderListCompleted from './components/OrderListCompleted.vue'
import OrderListRefund from './components/OrderListRefund.vue'
import AutoAcceptControl from './components/AutoAcceptControl.vue'
import PrintService from '@/services/PrintService'
import eventBus from '@/utils/eventBus'
import { windowOrderAPI } from '@/api/windowOrder'
import { mobileWindowApi } from '@/api/mobileWindow'
import { mobileOrderAPI } from '@/api/mobileOrder'

const router = useRouter()
const userStore = useUserStore()

// 从用户登录信息中获取窗口ID
const currentWindowId = ref(null)

// 检查是否有有效的窗口ID
const hasValidWindowId = computed(() => {
  return currentWindowId.value !== null && currentWindowId.value !== undefined
})

// 当前窗口数据（用于传递给编辑对话框）
const currentWindowData = computed(() => {
  return {
    id: currentWindowId.value,
    name: windowInfo.value.name,
    restaurantId: windowInfo.value.canteen.id,
    restaurantName: windowInfo.value.canteen.name,
    floor: windowInfo.value.floor,
    windowType: windowInfo.value.windowType || '',
    position: windowInfo.value.position || '',
    contactPhone: windowInfo.value.contactPhone || '',
    operatingHours: windowInfo.value.operatingHours,
    description: windowInfo.value.description || '',
    image: windowInfo.value.image || ''
  }
})

// 状态和数据
const activeStatus = ref('pending')
const orders = ref([])
const loading = ref(false)
const noMore = ref(false)
const page = ref(1)
const pageSize = ref(10)
const pendingCount = ref(0)
const refundCount = ref(0) // 待处理的退款数量
const searchQuery = ref('')
const filterType = ref('')
const filterValue = ref('')
const priceRange = ref({
  min: null,
  max: null
})
const dateRange = ref([])
const currentPage = ref(1)
const total = ref(0)

// 窗口信息相关状态
const windowStatus = ref(true)
const windowInfo = ref({
  canteen: {
    id: null,
    name: ''
  },
  floor: null,
  name: '',
  operatingHours: '',
  status: ''
})

// 编辑窗口相关状态
const editDialogVisible = ref(false)

// 订单数据
const pendingOrders = ref([])
const processingOrders = ref([])
const completedOrders = ref([])

// 退款数据
const refundOrders = ref([])

// 自动打印设置相关状态
const printSettings = ref({
  autoPrint: false,
  printerId: '',
  copies: 1,
  printTriggers: ['newOrder', 'acceptOrder', 'completeOrder'],
  printContent: ['orderInfo', 'customerInfo', 'items', 'remarks', 'qrcode'],
  header: '',
  footer: '',
  templateId: 'order-receipt' // 默认模板
})
const printers = ref([])
const printTemplates = ref([
  { id: 'order-receipt', name: '标准订单小票', description: '完整详细的订单信息' },
  { id: 'kitchen-order', name: '厨房制作单', description: '用于后厨制作的详细单据' },
  { id: 'compact-receipt', name: '简洁小票', description: '简化版订单小票，节省纸张' }
])

// 是否有激活的筛选条件
const hasActiveFilters = computed(() => {
  return filterType.value || (dateRange.value && dateRange.value.length === 2) || 
         (filterType.value === 'total' && (priceRange.value.min !== null || priceRange.value.max !== null))
})

// 各种方法
// 处理筛选类型变化
const handleFilterTypeChange = () => {
  filterValue.value = ''
  if (filterType.value !== 'date') {
    dateRange.value = []
  }
  if (filterType.value !== 'total') {
    priceRange.value = { min: null, max: null }
  }
}

// 处理筛选
const handleFilter = () => {
  // 应用筛选条件
}

// 重置筛选条件
const handleResetFilter = () => {
  filterType.value = ''
  filterValue.value = ''
  dateRange.value = []
  priceRange.value = { min: null, max: null }
}

// 处理搜索
const handleSearch = () => {
  if (!searchQuery.value) {
    // 如果搜索为空，重新加载订单列表
    loadOrders()
    return
  }
  
  // 调用高级搜索API
  searchOrders()
}

// 高级搜索订单
const searchOrders = async () => {
  try {
    loading.value = true
    
    const params = {
      keyword: searchQuery.value,
      filterType: selectedFilter.value,
      filterValue: filterValue.value,
      windowId: selectedWindow.value,
      dateStart: dateRange.value?.[0],
      dateEnd: dateRange.value?.[1],
      priceMin: priceRange.value?.[0],
      priceMax: priceRange.value?.[1],
      sortBy: sortBy.value
    }
    
    const response = await fetch('/api/mobile/orders/advanced-search?' + new URLSearchParams(params))
    const result = await response.json()
    
    if (result.success) {
      orders.value = result.data || []
      ElMessage.success(`搜索到 ${orders.value.length} 个订单`)
    } else {
      ElMessage.error('搜索失败：' + result.message)
    }
  } catch (error) {
    console.error('搜索订单失败:', error)
    ElMessage.error('搜索订单失败')
  } finally {
    loading.value = false
  }
}

// 获取搜索建议
const getSearchSuggestions = async (type, keyword) => {
  if (!keyword || keyword.length < 2) return []
  
  try {
    const response = await fetch(`/api/mobile/orders/search-suggestions?type=${type}&keyword=${keyword}`)
    const result = await response.json()
    
    if (result.success) {
      return result.data || []
    }
  } catch (error) {
    console.error('获取搜索建议失败:', error)
  }
  
  return []
}

// 确保数据始终是数组的工具函数
const ensureArray = (data) => {
  return Array.isArray(data) ? data : []
}

// 数据加载函数
const loadPendingOrders = async () => {
  if (!hasValidWindowId.value) {
    pendingOrders.value = []
    pendingCount.value = 0
    return
  }
  
  try {
    loading.value = true
    const response = await windowOrderAPI.getPendingOrders(currentWindowId.value)
    
    // 详细日志用于调试
    console.log('API响应 - getPendingOrders:', {
      windowId: currentWindowId.value,
      response: response,
      dataType: typeof response?.data,
      dataIsArray: Array.isArray(response?.data),
      dataHasList: response?.data?.list !== undefined,
      dataLength: response?.data?.list?.length || 0
    })
    
    if (response && response.code === 200) {
      // 处理分页数据结构：data.list 是订单数组
      const ordersData = response.data?.list || response.data || []
      pendingOrders.value = ensureArray(ordersData)
      pendingCount.value = pendingOrders.value.length
    } else {
      pendingOrders.value = []
      pendingCount.value = 0
      console.error('获取待处理订单失败:', response?.message || '未知错误')
    }
  } catch (error) {
    console.error('加载待处理订单失败:', error)
    pendingOrders.value = []
    pendingCount.value = 0
    ElMessage.error('加载待处理订单失败')
  } finally {
    loading.value = false
  }
}

// 获取当前窗口信息
const loadWindowInfo = async () => {
  if (!hasValidWindowId.value) {
    return
  }
  
  try {
    const response = await mobileWindowApi.getWindowById(currentWindowId.value)
    if (response.code === 200) {
      const windowData = response.data
      // 更新窗口信息
      windowInfo.value = {
        canteen: {
          id: windowData.restaurantId || windowData.restaurant_id || 1,
          name: windowData.restaurantName || windowData.restaurant_name || '第一食堂'
        },
        floor: windowData.floor || 1,
        name: windowData.name || '窗口1',
        windowType: windowData.windowType || windowData.window_type || '',
        position: windowData.position || '',
        contactPhone: windowData.contactPhone || windowData.contact_phone || '',
        operatingHours: windowData.operatingHours || windowData.business_hours || '10:00 - 13:30, 17:00 - 19:30',
        description: windowData.description || '',
        image: windowData.image || '',
        status: windowData.status || 'open'
      }
    } else {
      console.error('获取窗口信息失败:', response.message)
    }
  } catch (error) {
    console.error('获取窗口信息失败:', error)
    // 保持默认值
  }
}

const loadProcessingOrders = async () => {
  if (!hasValidWindowId.value) {
    processingOrders.value = []
    return
  }
  
  try {
    loading.value = true
    const response = await windowOrderAPI.getProcessingOrders(currentWindowId.value)
    if (response && response.code === 200) {
      // 处理分页数据结构：data.list 是订单数组
      const ordersData = response.data?.list || response.data || []
      processingOrders.value = ensureArray(ordersData)
    } else {
      processingOrders.value = []
      console.error('获取制作中订单失败:', response?.message || '未知错误')
    }
  } catch (error) {
    console.error('加载制作中订单失败:', error)
    processingOrders.value = []
    ElMessage.error('加载制作中订单失败')
  } finally {
    loading.value = false
  }
}

const loadCompletedOrders = async () => {
  if (!hasValidWindowId.value) {
    completedOrders.value = []
    return
  }
  
  try {
    loading.value = true
    const response = await windowOrderAPI.getCompletedOrders(currentWindowId.value)
    if (response && response.code === 200) {
      // 处理分页数据结构：data.list 是订单数组
      const ordersData = response.data?.list || response.data || []
      completedOrders.value = ensureArray(ordersData)
    } else {
      completedOrders.value = []
      console.error('获取已完成订单失败:', response?.message || '未知错误')
    }
  } catch (error) {
    console.error('加载已完成订单失败:', error)
    completedOrders.value = []
    ElMessage.error('加载已完成订单失败')
  } finally {
    loading.value = false
  }
}

// 处理标签页状态变化
const handleStatusChange = (status) => {
  // 切换标签页时重置当前页
  page.value = 1
  
  // 根据状态加载对应数据
  fetchOrdersByStatus(status)
}

// 根据状态加载对应订单数据
const fetchOrdersByStatus = async (status) => {
  switch (status) {
    case 'pending':
      await loadPendingOrders()
      break
    case 'processing':
      await loadProcessingOrders()
      break
    case 'completed':
      await loadCompletedOrders()
      break
    case 'refund':
      await fetchRefundOrders()
      break
  }
}

// 获取退款订单列表
const fetchRefundOrders = async () => {
  if (!hasValidWindowId.value) {
    refundOrders.value = []
    refundCount.value = 0
    return
  }
  
  try {
    loading.value = true
    const response = await windowOrderAPI.getRefundOrders(currentWindowId.value)
    
    if (response && response.code === 200) {
      // 确保data是数组
      const ordersData = Array.isArray(response.data) ? response.data : []
      refundOrders.value = ordersData
      refundCount.value = ordersData.length
    } else {
      console.error('获取退款列表失败:', response?.message || '未知错误')
      refundOrders.value = []
      refundCount.value = 0
      if (response?.code !== 200) {
        ElMessage.error(response?.message || '获取退款订单失败')
      }
    }
  } catch (error) {
    console.error('加载退款订单失败:', error)
    refundOrders.value = []
    refundCount.value = 0
    ElMessage.error('加载退款订单失败')
  } finally {
    loading.value = false
  }
}

// 编辑窗口相关方法
const handleEditLocation = () => {
  editDialogVisible.value = true
}

const handleEditTime = () => {
  editDialogVisible.value = true
}

const handleEditName = () => {
  editDialogVisible.value = true
}

// 处理窗口更新
const handleWindowUpdated = (updatedData) => {
  // 更新本地窗口信息
  windowInfo.value.name = updatedData.name || windowInfo.value.name
  windowInfo.value.windowType = updatedData.windowType || windowInfo.value.windowType
  windowInfo.value.position = updatedData.position || windowInfo.value.position
  windowInfo.value.contactPhone = updatedData.contactPhone || windowInfo.value.contactPhone
  windowInfo.value.operatingHours = updatedData.operatingHours || windowInfo.value.operatingHours
  windowInfo.value.description = updatedData.description || windowInfo.value.description
  windowInfo.value.image = updatedData.image || windowInfo.value.image
  
  ElMessage.success('窗口信息已更新')
  
  // 刷新窗口信息
  loadWindowInfo()
}

const handleWindowStatusChange = async (value) => {
  if (!hasValidWindowId.value) {
    ElMessage.error('窗口信息无效，无法执行操作')
    // 恢复原状态
    windowStatus.value = windowInfo.value.status === 'open'
    return
  }
  
  const newStatus = value ? 'open' : 'closed'
  try {
    const response = await mobileWindowApi.updateWindowStatus(currentWindowId.value, newStatus)
    if (response.code === 200) {
      windowInfo.value.status = newStatus
      ElMessage({
        type: value ? 'success' : 'warning',
        message: value ? '窗口已开启营业' : '窗口已关闭'
      })
    } else {
      throw new Error(response.message || '状态更新失败')
    }
  } catch (error) {
    console.error('更新窗口状态失败:', error)
    ElMessage.error('更新窗口状态失败：' + error.message)
    // 恢复原状态
    windowStatus.value = windowInfo.value.status === 'open'
  }
}

const handleLogout = async () => {
  try {
    // 确认用户是否要退出登录
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '退出确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 清除用户store中的数据（这个方法会同时清除token和userInfo）
    userStore.clearUserInfo()
    
    // 清除localStorage中的其他相关数据
    localStorage.removeItem('user')
    localStorage.removeItem('refreshToken')
    
    // 清除当前窗口相关的打印设置
    if (currentWindowId.value) {
      localStorage.removeItem(`printSettings_${currentWindowId.value}`)
    }
    
    ElMessage.success('已退出登录')
    
    // 跳转到登录页面
    router.push('/login')
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退出登录失败:', error)
      // 即使出错也要清理状态并跳转
      userStore.clearUserInfo()
      localStorage.clear()
      router.push('/login')
    }
  }
}

// 接受订单
const acceptOrder = async (order) => {
  if (!hasValidWindowId.value) {
    ElMessage.error('窗口信息无效，无法执行操作')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定接受订单 ${order.orderNo} 吗？`,
      '接单确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    loading.value = true
    const response = await windowOrderAPI.acceptOrder(order.id, currentWindowId.value)
    
    if (response.code === 200) {
      ElMessage.success(`订单 ${order.orderNo} 已接受`)
      // 重新加载待处理和制作中订单
      await loadPendingOrders()
      await loadProcessingOrders()
      
      // 如果启用了自动打印且设置了接单时打印
      if (printSettings.value.autoPrint && 
          printSettings.value.printTriggers.includes('acceptOrder')) {
        printOrderTicket(order)
      }
         } else {
       ElMessage.error(response.message || '接单失败')
     }
   } catch (error) {
     if (error !== 'cancel') {
       console.error('接单失败:', error)
       ElMessage.error('接单失败')
     }
   } finally {
     loading.value = false
   }
}

// 拒绝订单
const rejectOrder = async (order) => {
  if (!hasValidWindowId.value) {
    ElMessage.error('窗口信息无效，无法执行操作')
    return
  }
  
  try {
    const { value } = await ElMessageBox.confirm(
      `确定拒绝订单 ${order.orderNo} 吗？请确认拒单原因。`,
      '拒单确认',
      {
        confirmButtonText: '确定拒单',
        cancelButtonText: '取消',
        type: 'warning',
        showInput: true,
        inputPlaceholder: '请输入拒单原因'
      }
    )
    
    if (!value) {
      ElMessage.error('拒单原因不能为空')
      return
    }
    
    loading.value = true
    const response = await windowOrderAPI.cancelOrder(order.id, currentWindowId.value, value)
    
    if (response.code === 200) {
      ElMessage.success(`订单 ${order.orderNo} 已拒绝`)
      await loadPendingOrders()
    } else {
      ElMessage.error(response.message || '拒单失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('拒单失败:', error)
      ElMessage.error('拒单失败')
    }
  } finally {
    loading.value = false
  }
}

// 完成订单
const completeOrder = async (order) => {
  if (!hasValidWindowId.value) {
    ElMessage.error('窗口信息无效，无法执行操作')
    return
  }
  
  // 检查订单状态
  if (order.status !== 'preparing') {
    if (order.status === 'ready') {
      ElMessage.info('订单制作已完成，等待顾客取餐')
    } else if (order.status === 'completed') {
      ElMessage.info('订单已完成，无需重复操作')
    } else {
      ElMessage.warning(`订单当前状态为 ${order.status}，无法完成制作`)
    }
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定完成订单 ${order.orderNo} 的制作吗？完成后订单状态将变为"待取餐"。`,
      '完成确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    loading.value = true
    const response = await windowOrderAPI.completeOrder(order.id, currentWindowId.value)
    
    if (response.code === 200) {
      ElMessage.success(`订单 ${order.orderNo} 制作完成，等待顾客取餐`)
      // 重新加载制作中和已完成订单
      await loadProcessingOrders()
      await loadCompletedOrders()
      
      // 如果启用了自动打印且设置了完成订单时打印
      if (printSettings.value.autoPrint && 
          printSettings.value.printTriggers.includes('completeOrder')) {
        printOrderTicket(order)
      }
    } else {
      ElMessage.error(response.message || '完成订单失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成订单失败:', error)
      
      // 根据错误信息提供更友好的提示
      if (error.message && error.message.includes('订单状态不允许完成')) {
        ElMessage.warning('订单状态已发生变化，请刷新页面查看最新状态')
        // 重新加载订单列表
        await loadProcessingOrders()
        await loadCompletedOrders()
      } else {
        ElMessage.error(error.message || '完成订单失败，请重试')
      }
    }
  } finally {
    loading.value = false
  }
}

// 处理退款请求
const handleRefundAction = async (order, isApprove) => {
  if (!hasValidWindowId.value) {
    ElMessage.error('窗口信息无效，无法执行操作')
    return
  }
  
  const actionText = isApprove ? '通过' : '拒绝'
  
  try {
    loading.value = true
    const response = isApprove 
      ? await windowOrderAPI.approveRefund(order.id, currentWindowId.value)
      : await windowOrderAPI.rejectRefund(order.id, currentWindowId.value, reason)
    
    if (response.code === 200) {
      ElMessage.success(`退款申请已${actionText}`)
      await fetchRefundOrders()
    } else {
      ElMessage.error(`退款${actionText}失败：` + response.message)
    }
  } catch (error) {
    console.error(`退款${actionText}失败:`, error)
    ElMessage.error(`退款${actionText}失败`)
  } finally {
    loading.value = false
  }
}

// 打印订单小票
const printOrderTicket = async (order) => {
  if (!order || !printSettings.value.autoPrint || !printSettings.value.printerId) {
    return
  }
  
  try {
    // 使用统一的打印服务打印订单
    await PrintService.printOrder(order, {
      printerId: printSettings.value.printerId,
      copies: printSettings.value.copies || 1,
      templateId: 'order-receipt', // 使用订单小票模板
      header: printSettings.value.header,
      footer: printSettings.value.footer,
      printContent: printSettings.value.printContent,
      windowInfo: windowInfo.value // 传递窗口信息以便模板使用
    });
  } catch (error) {
    console.error('打印订单失败:', error);
    ElMessage.error('打印订单失败');
  }
}

// 添加导航到打印设置页面的功能
const navigateToPrintSettings = () => {
  router.push({
    path: '/m/admin/order/print-settings',
    query: { from: router.currentRoute.value.fullPath }
  })
}

// 保存打印设置 - 保留此方法，但修改实现
const savePrintSettings = (settings) => {
  printSettings.value = { ...settings }
  
  // 在实际应用中应该调用API保存设置
  ElMessage.success('打印设置已保存')
  
  // 按窗口ID保存到localStorage
  if (currentWindowId.value) {
    localStorage.setItem(`printSettings_${currentWindowId.value}`, JSON.stringify(printSettings.value))
  }
}

// 初始化用户信息
onMounted(async () => {
  try {
    // 初始化用户信息
    const userInitialized = await userStore.initUserInfo()
    
    if (!userInitialized) {
      console.warn('用户信息初始化失败')
      return
    }
    
    // 设置窗口ID
    if (userStore.userInfo?.windowId) {
      currentWindowId.value = userStore.userInfo.windowId
      
      // 加载订单数据
      await initOrderData()
    } else {
      console.warn('用户未分配窗口')
    }
  } catch (error) {
    console.error('组件初始化失败:', error)
  }
})

// 监听待处理订单数量变化
watch(pendingCount, (newCount) => {
  // 更新事件总线中的订单数量
  eventBus.setPendingOrdersCount(newCount)
})

// 加载打印机列表
const loadPrinters = async () => {
  try {
    const result = await PrintService.getPrinters()
    if (result.success && result.printers) {
      printers.value = result.printers
    } else {
      // 如果API失败，使用空数组
      printers.value = []
    }
  } catch (error) {
    console.error('加载打印机列表失败:', error)
    printers.value = []
  }
}

// 加载打印模板列表
const loadPrintTemplates = async () => {
  try {
    // 在实际应用中，这里应该调用API获取模板列表
    const response = await fetch('/api/mobile/print-templates?type=order&isEnabled=true')
    const result = await response.json()
    
    if (result.success && result.data) {
      printTemplates.value = result.data
    } else {
      // 模拟默认模板
      printTemplates.value = [
        {
          id: 1,
          name: '标准订单小票',
          type: 'order',
          paperSize: '58mm',
          printerType: 'thermal',
          isDefault: true
        },
        {
          id: 2,
          name: '详细订单小票',
          type: 'order',
          paperSize: '80mm',
          printerType: 'thermal',
          isDefault: false
        }
      ]
    }
  } catch (error) {
    console.error('加载打印模板失败:', error)
    // 使用默认模板
    printTemplates.value = [
      {
        id: 1,
        name: '标准订单小票',
        type: 'order',
        paperSize: '58mm',
        printerType: 'thermal',
        isDefault: true
      }
    ]
  }
}

// 设置新订单监听器
const setupNewOrderListener = () => {
  if (!hasValidWindowId.value) return
  
  // 初始化WebSocket连接
  initWebSocketConnections()
}

// 初始化WebSocket连接
const initWebSocketConnections = () => {
  try {
    webSocketStatus.value = '连接中...'
    
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const host = window.location.host
    
    console.log('初始化WebSocket连接，窗口ID:', currentWindowId.value)
    
    // 连接订单状态变更WebSocket
    const orderWs = new WebSocket(`${protocol}//${host}/ws/orders?windowId=${currentWindowId.value}`)
    
    orderWs.onopen = () => {
      console.log('订单状态监听WebSocket连接成功')
      webSocketStatus.value = '已连接 (状态变更)'
      
      // 发送订阅消息
      orderWs.send(JSON.stringify({
        type: 'SUBSCRIBE',
        windowId: currentWindowId.value
      }))
      
      // 设置心跳
      setInterval(() => {
        if (orderWs.readyState === WebSocket.OPEN) {
          orderWs.send(JSON.stringify({ type: 'PING' }))
        }
      }, 30000)
    }
    
    orderWs.onmessage = (event) => {
      try {
        const message = JSON.parse(event.data)
        console.log('收到WebSocket订单状态消息:', message)
        handleOrderStatusMessage(message)
      } catch (error) {
        console.error('解析WebSocket消息失败:', error)
      }
    }
    
    orderWs.onerror = (error) => {
      console.error('订单状态WebSocket错误:', error)
      webSocketStatus.value = '连接错误'
    }
    
    orderWs.onclose = () => {
      console.log('订单状态WebSocket连接关闭，5秒后重连')
      webSocketStatus.value = '连接断开，准备重连...'
      setTimeout(initWebSocketConnections, 5000)
    }
    
    // 连接新订单WebSocket
    const newOrderWs = new WebSocket(`${protocol}//${host}/ws/new-orders?windowId=${currentWindowId.value}`)
    
    newOrderWs.onopen = () => {
      console.log('新订单监听WebSocket连接成功')
      webSocketStatus.value = '已连接 (新订单+状态)'
      
      // 发送订阅消息
      newOrderWs.send(JSON.stringify({
        type: 'SUBSCRIBE',
        windowId: currentWindowId.value
      }))
    }
    
    newOrderWs.onmessage = (event) => {
      try {
        const message = JSON.parse(event.data)
        console.log('收到WebSocket新订单消息:', message)
        handleNewOrderMessage(message)
      } catch (error) {
        console.error('解析新订单WebSocket消息失败:', error)
      }
    }
    
    newOrderWs.onerror = (error) => {
      console.error('新订单WebSocket错误:', error)
      webSocketStatus.value = '新订单连接错误'
    }
    
    newOrderWs.onclose = () => {
      console.log('新订单WebSocket连接关闭，5秒后重连')
      webSocketStatus.value = '新订单连接断开'
      setTimeout(() => {
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
        const host = window.location.host
        const reconnectWs = new WebSocket(`${protocol}//${host}/ws/new-orders?windowId=${currentWindowId.value}`)
        // 重新设置事件处理器...
      }, 5000)
    }
    
  } catch (error) {
    console.error('初始化WebSocket连接失败:', error)
    webSocketStatus.value = '初始化失败: ' + error.message
  }
}

// 处理订单状态变更消息
const handleOrderStatusMessage = (message) => {
  console.log('收到订单状态变更消息:', message)
  
  if (message.type === 'ORDER_STATUS_CHANGE') {
    const orderData = message.data
    
    // 在订单列表中找到对应订单并更新
    const index = orders.value.findIndex(order => order.id === orderData.id)
    if (index !== -1) {
      orders.value[index] = { ...orders.value[index], ...orderData }
      
      // 显示状态变更通知
      ElNotification({
        title: '订单状态更新',
        message: `订单 ${orderData.order_no} 状态已更新为: ${getStatusText(orderData.status)}`,
        type: 'info',
        duration: 3000
      })
    }
  }
}

// 处理新订单消息
const handleNewOrderMessage = (message) => {
  console.log('收到新订单消息:', message)
  
  if (message.type === 'NEW_ORDER') {
    const orderData = message.data
    
    // 添加新订单到列表顶部
    orders.value.unshift(orderData)
    
    // 播放新订单提示音
    playNewOrderSound()
    
    // 显示新订单通知
    ElNotification({
      title: '新订单通知',
      message: `收到新订单 ${orderData.order_no}，金额: ¥${orderData.total_amount}`,
      type: 'success',
      duration: 0, // 不自动关闭
      onClick: () => {
        // 点击通知查看订单详情
        showOrderDetail(orderData.id)
      }
    })
    
    // 更新统计数据
    updateOrderStats()
    
  } else if (message.type === 'BATCH_NEW_ORDERS') {
    const orderDataList = message.data
    
    // 批量添加新订单
    orderDataList.forEach(orderData => {
      orders.value.unshift(orderData)
    })
    
    // 显示批量新订单通知
    ElNotification({
      title: '批量新订单',
      message: `收到 ${orderDataList.length} 个新订单`,
      type: 'success',
      duration: 5000
    })
    
    // 播放新订单提示音
    playNewOrderSound()
  }
}

// 播放新订单提示音
const playNewOrderSound = () => {
  try {
    const audio = new Audio('/sounds/new-order.mp3')
    audio.volume = 0.7
    audio.play().catch(error => {
      console.log('播放提示音失败:', error)
    })
  } catch (error) {
    console.error('播放提示音失败:', error)
  }
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'pending_payment': '待支付',
    'paid': '已支付',
    'preparing': '制作中',
    'ready': '待取餐',
    'completed': '已完成',
    'cancelled': '已取消',
    'refunded': '已退款'
  }
  return statusMap[status] || status
}

// 更新订单统计
const updateOrderStats = async () => {
  try {
    const response = await fetch(`/api/mobile/orders/window/${currentWindowId.value}/today-stats`)
    const result = await response.json()
    
    if (result.success) {
      // 更新统计数据
      orderStats.value = result.data
    }
  } catch (error) {
    console.error('更新订单统计失败:', error)
  }
}

// 打印订单
const printOrder = async (order, templateId = null) => {
  try {
    // 获取订单打印数据
    const response = await fetch(`/api/mobile/orders/${order.id}/print-data`)
    const result = await response.json()
    
    if (!result.success) {
      ElMessage.error('获取打印数据失败：' + result.message)
      return
    }
    
    const printData = result.data
    
    // 如果没有指定模板，使用默认模板
    if (!templateId) {
      const defaultTemplate = printTemplates.value.find(t => t.isDefault)
      templateId = defaultTemplate?.id || printTemplates.value[0]?.id
    }
    
    // 获取模板信息
    const template = printTemplates.value.find(t => t.id === templateId)
    if (!template) {
      ElMessage.error('打印模板不存在')
      return
    }
    
    // 生成打印内容
    const printContent = generatePrintContent(printData, template)
    
    // 打开打印预览
    const printWindow = window.open('', '_blank')
    printWindow.document.write(`
      <!DOCTYPE html>
      <html>
      <head>
        <title>打印订单 - ${printData.order_no}</title>
        <meta charset="utf-8">
        <style>
          body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            margin: 0;
            padding: 10px;
            font-size: 12px;
            line-height: 1.4;
          }
          .print-content {
            max-width: ${template.paperSize === '58mm' ? '200px' : '300px'};
            margin: 0 auto;
          }
          .header {
            text-align: center;
            border-bottom: 1px dashed #000;
            padding-bottom: 10px;
            margin-bottom: 10px;
          }
          .title {
            font-size: 16px;
            font-weight: bold;
            margin-bottom: 5px;
          }
          .order-info {
            margin-bottom: 10px;
          }
          .order-info div {
            margin-bottom: 3px;
          }
          .items {
            border-top: 1px dashed #000;
            border-bottom: 1px dashed #000;
            padding: 10px 0;
            margin: 10px 0;
          }
          .item {
            display: flex;
            justify-content: space-between;
            margin-bottom: 5px;
          }
          .total {
            text-align: right;
            font-weight: bold;
            font-size: 14px;
            margin-top: 10px;
          }
          .footer {
            text-align: center;
            margin-top: 15px;
            font-size: 10px;
          }
          @media print {
            body { margin: 0; }
            .no-print { display: none; }
          }
        </style>
      </head>
      <body>
        ${printContent}
        <div class="no-print" style="text-align: center; margin-top: 20px;">
          <button onclick="window.print()" style="margin-right: 10px; padding: 8px 16px;">打印</button>
          <button onclick="window.close()" style="padding: 8px 16px;">关闭</button>
        </div>
      </body>
      </html>
    `)
    printWindow.document.close()
    
    // 自动触发打印对话框
    printWindow.onload = () => {
      setTimeout(() => {
        printWindow.print()
      }, 500)
    }
    
    ElMessage.success('打印任务已发送')
    
  } catch (error) {
    console.error('打印订单失败:', error)
    ElMessage.error('打印订单失败')
  }
}

// 生成打印内容
const generatePrintContent = (printData, template) => {
  return `
    <div class="print-content">
      <div class="header">
        <div class="title">${printData.restaurant_name || '校园食堂'}</div>
        <div>${printData.window_name || ''} - ${printData.window_location || ''}</div>
        <div>订单小票</div>
      </div>
      
      <div class="order-info">
        <div>订单号：${printData.order_no}</div>
        <div>下单时间：${printData.created_at}</div>
        <div>就餐方式：${printData.meal_type || '堂食'}</div>
        <div>支付方式：${printData.payment_method || '未支付'}</div>
        ${printData.queue_number ? `<div>取餐号：${printData.queue_number}</div>` : ''}
        ${printData.estimated_time ? `<div>预计时间：${printData.estimated_time}分钟</div>` : ''}
      </div>
      
      <div class="items">
        <div style="font-weight: bold; margin-bottom: 8px;">订单详情：</div>
        ${printData.items ? printData.items.map(item => `
          <div class="item">
            <span>${item.dish_name} x ${item.quantity}</span>
            <span>¥${(item.price * item.quantity).toFixed(2)}</span>
          </div>
        `).join('') : ''}
      </div>
      
      <div class="total">
        <div>总数量：${printData.totalQuantity || 0} 份</div>
        <div>订单金额：¥${printData.totalAmountStr || '0.00'}</div>
        ${printData.discount_amount > 0 ? `<div>优惠金额：-¥${printData.discount_amount}</div>` : ''}
        <div style="font-size: 16px; margin-top: 5px;">实付金额：¥${printData.actualAmountStr || printData.totalAmountStr || '0.00'}</div>
      </div>
      
      ${printData.remark ? `<div style="margin-top: 10px; padding: 5px; border: 1px dashed #ccc;">备注：${printData.remark}</div>` : ''}
      
      <div class="footer">
        <div>打印时间：${printData.printTime}</div>
        <div>谢谢惠顾，欢迎再次光临！</div>
      </div>
    </div>
  `
}

// 批量打印订单
const batchPrintOrders = async (orderIds) => {
  try {
    if (!orderIds || orderIds.length === 0) {
      ElMessage.warning('请选择要打印的订单')
      return
    }
    
    // 获取批量打印数据
    const response = await fetch('/api/mobile/orders/batch-print-data', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ orderIds })
    })
    
    const result = await response.json()
    
    if (!result.success) {
      ElMessage.error('获取批量打印数据失败：' + result.message)
      return
    }
    
    const printDataList = result.data
    
    // 生成批量打印内容
    const batchContent = printDataList.map(printData => {
      const template = printTemplates.value.find(t => t.isDefault) || printTemplates.value[0]
      return generatePrintContent(printData, template)
    }).join('<div style="page-break-after: always;"></div>')
    
    // 打开批量打印窗口
    const printWindow = window.open('', '_blank')
    printWindow.document.write(`
      <!DOCTYPE html>
      <html>
      <head>
        <title>批量打印订单</title>
        <meta charset="utf-8">
        <style>
          body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            margin: 0;
            padding: 10px;
            font-size: 12px;
            line-height: 1.4;
          }
          .print-content {
            max-width: 300px;
            margin: 0 auto 20px auto;
          }
          /* 之前的样式... */
        </style>
      </head>
      <body>
        ${batchContent}
        <div class="no-print" style="text-align: center; margin-top: 20px;">
          <button onclick="window.print()" style="margin-right: 10px; padding: 8px 16px;">批量打印</button>
          <button onclick="window.close()" style="padding: 8px 16px;">关闭</button>
        </div>
      </body>
      </html>
    `)
    printWindow.document.close()
    
    ElMessage.success(`已准备批量打印 ${printDataList.length} 个订单`)
    
  } catch (error) {
    console.error('批量打印失败:', error)
    ElMessage.error('批量打印失败')
  }
}

// 新增的handleEditWindow方法
const handleEditWindow = () => {
  editDialogVisible.value = true
}

// 刷新用户信息
const refreshUserInfo = async () => {
  try {
    loading.value = true
    
    // 重新获取用户信息
    const token = userStore.token
    if (!token) {
      ElMessage.error('请重新登录')
      router.push('/login')
      return
    }
    
    // 可以调用获取当前用户信息的API
    // const response = await authAPI.getCurrentUser()
    // if (response.code === 200) {
    //   userStore.setUserInfo(response.data)
    //   if (response.data.windowId) {
    //     ElMessage.success('窗口信息已更新，正在刷新页面...')
    //     setTimeout(() => {
    //       window.location.reload()
    //     }, 1000)
    //   } else {
    //     ElMessage.info('您仍未被分配工作窗口')
    //   }
    // }
    
    // 临时实现：提示用户手动刷新
    ElMessage.info('请稍后再试，或联系管理员确认窗口分配状态')
    
  } catch (error) {
    console.error('刷新用户信息失败:', error)
    ElMessage.error('刷新失败，请稍后再试')
  } finally {
    loading.value = false
  }
}

// 新增的handleManualRefresh方法
const handleManualRefresh = async () => {
  try {
    loading.value = true
    
    // 重新获取订单数据
    await fetchOrdersByStatus(activeStatus.value)
    
    // 加载退款数据
    await fetchRefundOrders()
    
    // 加载保存的打印设置
    const savedPrintSettings = localStorage.getItem(`printSettings_${currentWindowId.value}`)
    if (savedPrintSettings) {
      try {
        const parsedSettings = JSON.parse(savedPrintSettings)
        printSettings.value = {...printSettings.value, ...parsedSettings}
      } catch (error) {
        console.error('解析保存的打印设置时出错:', error)
      }
    }
    
    // 如果页眉为空，预设为当前窗口位置信息
    if (!printSettings.value.header && windowInfo.value.name) {
      printSettings.value.header = `${windowInfo.value.canteen.name}-${windowInfo.value.floor}层-${windowInfo.value.name}`
    }
    
    // 加载打印机列表
    await loadPrinters()
    
    // 加载打印模板列表
    await loadPrintTemplates()
    
    // 监听新订单（实际项目中通过WebSocket或轮询实现）
    setupNewOrderListener()

    // 更新事件总线中的待处理订单数量
    eventBus.setPendingOrdersCount(pendingCount.value)
    
    // 更新最后更新时间
    lastUpdateTime.value = new Date().toLocaleString()
    
    ElMessage.success('数据已刷新')
  } catch (error) {
    console.error('手动刷新失败:', error)
    ElMessage.error('刷新失败')
  } finally {
    loading.value = false
  }
}

// 新增的showDebugInfo方法
const showDebugInfo = ref(false)
const lastUpdateTime = ref(null)
const webSocketStatus = ref('未连接')
const pollingStatus = ref('未开始')
const lastPollingTime = ref(null)

// 初始化订单数据
const initOrderData = async () => {
  try {
    // 首先加载基础数据
    await loadWindowInfo()
    
    // 获取当前状态对应的订单数据
    await fetchOrdersByStatus(activeStatus.value)
    
    // 加载退款数据
    await fetchRefundOrders()
    
    // 监听新订单（WebSocket或轮询）
    setupNewOrderListener()
  } catch (error) {
    console.error('初始化订单数据失败:', error)
    ElMessage.error('初始化数据失败')
  }
}

// 处理自动接单状态变化
const handleAutoAcceptStatusChange = (statusInfo) => {
  console.log('自动接单状态变化:', statusInfo)
  
  if (statusInfo.enabled) {
    ElMessage.success(`自动接单已开启，默认预计时间：${statusInfo.defaultTime}分钟`)
  } else {
    ElMessage.info('自动接单已关闭')
  }
  
  // 可以在这里添加其他处理逻辑，比如更新UI状态等
}
</script>

<style scoped>
.mobile-orders {
  padding-bottom: 20px;
}

.orders-list-container {
  padding: 0 8px;
  margin-top: 16px;
}

/* 未分配窗口提示样式 */
.no-window-assignment {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.no-window-card {
  background: white;
  border-radius: 16px;
  padding: 40px 30px;
  text-align: center;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  max-width: 400px;
  width: 100%;
}

.no-window-icon {
  margin-bottom: 24px;
}

.no-window-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
}

.no-window-description {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 32px 0;
}

.no-window-info {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 32px;
  text-align: left;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-item .label {
  color: #909399;
  font-weight: 500;
}

.info-item .value {
  color: #303133;
  font-weight: 600;
}

.no-window-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.no-window-actions .el-button {
  flex: 1;
  height: 44px;
  border-radius: 8px;
  font-weight: 500;
}

/* Print preview dialog styles */
:deep(.print-preview-dialog) {
  width: 350px;
  max-width: 90vw;
}

:deep(.print-preview-dialog .el-message-box__content) {
  padding: 10px;
  max-height: 70vh;
  overflow-y: auto;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .no-window-card {
    padding: 30px 20px;
    margin: 0 10px;
  }
  
  .no-window-title {
    font-size: 18px;
  }
  
  .no-window-actions {
    flex-direction: column;
  }
  
  .no-window-actions .el-button {
    width: 100%;
  }
}

/* 无窗口ID提示样式 */
.no-window-notice {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
  color: #666;
  background: #fafafa;
  border-radius: 12px;
  margin: 20px 8px;
}

.no-window-notice .el-icon {
  color: #ff6b61;
  margin-bottom: 16px;
}

.no-window-notice h3 {
  margin: 0 0 12px 0;
  font-size: 18px;
  color: #333;
}

.no-window-notice p {
  margin: 0 0 24px 0;
  font-size: 14px;
  line-height: 1.5;
  color: #666;
}

/* 手动刷新和调试区域样式 */
.refresh-debug-area {
  padding: 10px;
}

.refresh-controls {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.refresh-controls .el-button {
  margin-left: 10px;
}

.debug-panel {
  margin-top: 10px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
}

.debug-item {
  margin-bottom: 10px;
}

.debug-item strong {
  font-weight: 600;
}

.last-update-time {
  font-size: 0.8em;
  color: #909399;
}
</style> 