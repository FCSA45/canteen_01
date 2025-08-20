<template>
  <div class="order-list-container">
    <div class="order-list">
      <OrderHeader 
        :preparing-orders="preparingOrders"
        :ready-orders="readyOrders"
        :search-keyword="searchKeyword"
        :is-refreshing="isRefreshing"
        @search="searchKeyword = $event"
        @refresh="refreshOrders"
        @go-history="goToHistory"
        @filter-status="filterOrdersByStatus"
      />



      <el-tabs v-model="activeTab" class="custom-tabs" @tab-click="handleTabClick">
        <el-tab-pane label="未支付" name="unpaid">
          <div v-if="unpaidLoading" class="loading-container">
            <el-icon class="loading-icon" size="32"><Loading /></el-icon>
            <p>正在加载未支付订单...</p>
          </div>
          
          <div v-else-if="unpaidError" class="error-container">
            <el-icon class="error-icon" size="32"><WarningFilled /></el-icon>
            <p>{{ unpaidError }}</p>
            <el-button @click="loadUnpaidOrders" type="primary">重试</el-button>
          </div>
          
          <div v-else-if="unpaidOrders.length === 0" class="empty-state">
            <el-icon class="empty-icon" size="64"><Document /></el-icon>
            <p>暂无未支付订单</p>
            <el-button @click="goToHome" type="primary">去下单</el-button>
          </div>
          
          <div v-else class="unpaid-orders-list">
            <UnpaidOrderCard
              v-for="order in unpaidOrders"
              :key="order.id"
              :order="order"
              @pay="handleOrderPay"
              @cancel="handleOrderCancel"
              @refresh="loadUnpaidOrders"
            />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="进行中" name="ongoing">
          <OrderFilter 
            :order-filter="orderFilter"
            @filter-change="handleFilterChange"
          />

          <EmptyState 
            v-if="filteredOngoingOrders.length === 0 && !loading"
            @go-order="goToHome"
          />
          
          <!-- 加载状态 -->
          <div v-if="loading" class="loading-container">
            <el-icon class="loading-icon" size="32"><Loading /></el-icon>
            <p>正在加载订单...</p>
          </div>
          
          <!-- 错误状态 -->
          <div v-if="error && !loading" class="error-container">
            <el-icon class="error-icon" size="32"><WarningFilled /></el-icon>
            <p>{{ error }}</p>
            <el-button @click="loadOrders" type="primary">重试</el-button>
          </div>
          
          <transition-group v-else name="order-list" tag="div" class="order-grid">
            <OrderCard 
              v-for="order in filteredOngoingOrders" 
              :key="order.id" 
              :order="order"
              @cancel-order="cancelOrder"
              @view-detail="viewOrderDetail"
              @show-qr="showQRCode"
              @go-payment="showPaymentDialog"
              @confirm-pickup="confirmPickup"
            />
          </transition-group>
        </el-tab-pane>
      </el-tabs>

      <QRCodeDialog
        v-model="qrDialogVisible"
        :order="currentOrder"
        @close="handleDialogClose"
      />

      <PaymentDialog
        v-model="paymentDialogVisible"
        :order="currentPaymentOrder"
        @payment-success="handlePaymentSuccess"
        @close="handlePaymentDialogClose"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'

// 导入组件
import OrderHeader from './components/OrderHeader.vue'

import OrderFilter from './components/OrderFilter.vue'
import EmptyState from './components/EmptyState.vue'
import OrderCard from './components/OrderCard.vue'
import QRCodeDialog from './components/QRCodeDialog.vue'
import PaymentDialog from './components/PaymentDialog.vue'
import UnpaidOrderCard from './components/UnpaidOrderCard.vue'

// 导入API和工具函数
import { getOngoingOrders, cancelOrder as cancelOrderAPI, getOrderStatus, confirmOrder } from '@/api/order'
import { getUnpaidOrders } from '@/api/user'
import { formatOrderStatus, formatDateTime, formatPrice, canCancelOrder } from '@/utils/orderUtils'
import { generateQRValue } from './utils/orderUtils'
import { Loading, WarningFilled, Document } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const activeTab = ref('ongoing')
const ongoingOrders = ref([])
const isRefreshing = ref(false)
const searchKeyword = ref('')
const orderFilter = ref('all')
const qrDialogVisible = ref(false)
const currentOrder = ref(null)
const loading = ref(false)
const error = ref(null)
const paymentDialogVisible = ref(false)
const currentPaymentOrder = ref(null)

// 未支付订单相关状态
const unpaidOrders = ref([])
const unpaidLoading = ref(false)
const unpaidError = ref(null)

// 添加WebSocket相关变量
let orderWebSocket = null
let reconnectTimer = null
let heartbeatTimer = null
let reconnectAttempts = 0

// 获取用户信息
const userStore = useUserStore()

// 获取用户标识符（优先级：id > studentId > phone > email）
const getUserIdentifier = () => {
  const userInfo = userStore.userInfo
  console.log('getUserIdentifier - userInfo:', userInfo)
  
  if (!userInfo) {
    console.warn('getUserIdentifier - userInfo为空')
    return null
  }
  
  // 优先使用id
  if (userInfo.id) {
    console.log('getUserIdentifier - 使用id:', userInfo.id)
    return userInfo.id
  }
  
  // 其次使用studentId
  if (userInfo.studentId) {
    console.log('getUserIdentifier - 使用studentId:', userInfo.studentId)
    return userInfo.studentId
  }
  
  // 然后使用phone
  if (userInfo.phone) {
    console.log('getUserIdentifier - 使用phone:', userInfo.phone)
    return userInfo.phone
  }
  
  // 最后使用email
  if (userInfo.email) {
    console.log('getUserIdentifier - 使用email:', userInfo.email)
    return userInfo.email
  }
  
  console.warn('getUserIdentifier - 无法找到有效的用户标识符')
  return null
}

// 请求通知权限
const requestNotificationPermission = async () => {
  try {
    if ('Notification' in window) {
      const permission = await Notification.requestPermission()
      if (permission === 'denied') {
        ElMessage({
          message: '为了及时收到取餐通知，建议您允许通知权限',
          type: 'warning',
          duration: 5000,
          showClose: true
        })
      }
    }
  } catch (error) {
    console.warn('通知权限请求失败:', error)
  }
}

// 刷新按钮的点击状态
let refreshTimerId = null

// 加载订单数据
const loadOrders = async () => {
  try {
    loading.value = true
    error.value = null
    
    const response = await getOngoingOrders({
      page: 1,
      size: 100  // 获取足够多的进行中订单
    })
    
    if (response.code === 200) {
      // 处理返回的数据，映射字段名
      const orders = response.data.list || response.data.records || response.data || []
      ongoingOrders.value = orders.map(order => ({
        ...order,
        windowName: order.stallName || order.windowName,  // 映射窗口名称
        totalPrice: order.totalAmount || order.totalPrice,  // 映射总价格
        // 确保dishes字段存在并且格式正确
        dishes: order.dishes || [],
        // 添加状态时间（使用准确的时间字段）
        statusTimes: order.statusTimes || {
          ordered: order.paidAt || order.createTime,
          preparing: order.status === 'preparing' || order.status === 'ready' ? (order.paidAt || order.createTime) : null,
          ready: order.status === 'ready' ? (order.readyAt || order.createTime) : null
        }
      }))
    } else {
      throw new Error(response.message || '获取订单失败')
    }
  } catch (err) {
    console.error('加载订单失败:', err)
    error.value = err.message || '获取订单失败'
    ElMessage.error('获取订单失败，请重试')
  } finally {
    loading.value = false
  }
}

// 加载未支付订单数据
const loadUnpaidOrders = async () => {
  try {
    unpaidLoading.value = true
    unpaidError.value = null
    
    const response = await getUnpaidOrders({
      page: 1,
      size: 20  // 获取未支付订单
    })
    
    if (response.code === 200) {
      unpaidOrders.value = response.data.list || response.data.records || response.data || []
      console.log('未支付订单加载成功，数量:', unpaidOrders.value.length)
    } else {
      throw new Error(response.message || '获取未支付订单失败')
    }
  } catch (err) {
    console.error('加载未支付订单失败:', err)
    unpaidError.value = err.message || '获取未支付订单失败'
    ElMessage.error('获取未支付订单失败，请重试')
  } finally {
    unpaidLoading.value = false
  }
}

// 处理订单支付
const handleOrderPay = (order) => {
  console.log('处理订单支付:', order)
  // 跳转到支付页面
  router.push({
    path: '/student/payment',
    query: {
      orderId: order.id,
      amount: order.actualAmount
    }
  })
}

// 处理订单取消
const handleOrderCancel = (order) => {
  console.log('订单已取消:', order)
  // 从未支付订单列表中移除
  const index = unpaidOrders.value.findIndex(item => item.id === order.id)
  if (index !== -1) {
    unpaidOrders.value.splice(index, 1)
  }
}

onMounted(async () => {
  console.log('OrderList组件挂载开始')
  console.log('用户Store状态:', userStore)
  console.log('用户信息:', userStore.userInfo)
  console.log('Token:', userStore.token)
  
  // 加载进行中的订单数据
  await loadOrders()

  // 模拟定时检查订单状态（实际项目中应该使用WebSocket）
  refreshTimerId = setInterval(checkOrderStatusUpdate, 30000) // 每30秒检查一次

  // 只在首次加载时请求通知权限
  if (localStorage.getItem('notificationRequested') !== 'true') {
    requestNotificationPermission()
    localStorage.setItem('notificationRequested', 'true')
  }
  
  // 如果有待取餐订单，滚动到该订单
  if (hasReadyOrder.value) {
    nextTick(() => {
      setTimeout(() => {
        scrollToReadyOrder();
      }, 500);
    });
  }

  // 检查用户信息是否完整
  const userId = getUserIdentifier()
  if (userId) {
    console.log('用户身份验证成功，准备初始化WebSocket连接')
    // 初始化WebSocket连接
    initWebSocketConnection()
  } else {
    console.warn('用户身份验证失败，无法初始化WebSocket连接')
    console.log('请检查用户登录状态')
    ElMessage({
      message: '用户身份验证失败，订单状态可能无法实时更新',
      type: 'warning',
      duration: 5000
    })
  }
})

// 在组件卸载时清定时器
onUnmounted(() => {
  if (refreshTimerId) {
    clearInterval(refreshTimerId);
  }

  // 清理WebSocket连接
  cleanupWebSocket()
})

// 计算属性：按照状态过滤的订单
const preparingOrders = computed(() => {
  return ongoingOrders.value.filter(order => order.status === 'preparing');
});

const readyOrders = computed(() => {
  return ongoingOrders.value.filter(order => order.status === 'ready');
});

// 计算属性：过滤后的订单列表
const filteredOngoingOrders = computed(() => {
  let result = ongoingOrders.value
  
  // 应用状态筛选
  if (orderFilter.value !== 'all') {
    result = result.filter(order => order.status === orderFilter.value)
  }
  
  // 应用搜索关键词
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(order => 
      order.windowName.toLowerCase().includes(keyword) ||
      order.canteenName.toLowerCase().includes(keyword) ||
      order.dishes.some(dish => dish.name.toLowerCase().includes(keyword))
    )
  }
  
  return result
})

// 检查是否有待取餐订单
const hasReadyOrder = computed(() => {
  return ongoingOrders.value.some(order => order.status === 'ready')
})

// 防抖搜索
let searchTimeout = null
const debounceSearch = () => {
  if (searchTimeout) {
    clearTimeout(searchTimeout)
  }
  
  searchTimeout = setTimeout(() => {
    // 这里可以添加搜索动画或其他视觉反馈
  }, 300)
}

// 按状态过滤订单
const filterOrdersByStatus = (status) => {
  orderFilter.value = status;
  // 应用过滤后自动滚动到结果区域
  nextTick(() => {
    document.querySelector('.filter-bar')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  });
}

// 处理标签页点击
const handleTabClick = (tab) => {
  console.log('标签页切换至:', tab.props.label);
  
  // 当切换到未支付标签页时，加载未支付订单数据
  if (tab.props.name === 'unpaid') {
    loadUnpaidOrders()
  }
}

// 处理筛选条件变化
const handleFilterChange = (value) => {
  orderFilter.value = value;
}

// 刷新订单列表
const refreshOrders = async () => {
  if (isRefreshing.value) return;
  
  isRefreshing.value = true;
  
  try {
    await loadOrders();
    ElMessage.success('订单已更新');
  } catch (error) {
    ElMessage.error('更新订单失败，请重试');
  } finally {
    isRefreshing.value = false;
  }
}

// 滚动到待取餐订单
const scrollToReadyOrder = () => {
  // 找到具有 'ready-status' 类的元素并滚动到它
  const readyCard = document.querySelector('.order-card.ready-status')
  if (readyCard) {
    readyCard.scrollIntoView({ 
      behavior: 'smooth', 
      block: 'center' 
    })
  }
}

// 跳转到点餐页面
const goToHome = () => {
  router.push('/student/home')
}

// 跳转到历史订单页面
const goToHistory = () => {
  router.push('/student/order-history')
}

// 显示二维码弹窗
const showQRCode = (order) => {
  currentOrder.value = order
  qrDialogVisible.value = true
}

// 监听弹窗关闭
const handleDialogClose = () => {
  // 弹窗关闭处理
}

// 取消订单
const cancelOrder = async (order) => {
  try {
    // 确认是否可以取消
    if (!canCancelOrder(order.status)) {
      ElMessage.warning('当前订单状态不允许取消')
      return
    }

    await ElMessageBox.confirm(
      '确定要取消这个订单吗？',
      '确认取消',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    const response = await cancelOrderAPI(order.id, '用户主动取消')
    
    if (response.code === 200) {
      ElMessage.success('订单已取消')
      // 重新加载订单列表
      await loadOrders()
    } else {
      throw new Error(response.message || '取消订单失败')
    }
  } catch (error) {
    if (error !== 'cancel') {  // 不是用户取消确认框
      console.error('取消订单失败:', error)
      ElMessage.error(error.message || '取消订单失败，请重试')
    }
  }
}

// 监听订单状态变化
const watchOrderStatus = (order) => {
  if (order.status === 'ready') {
    // 显示通知
    showNotification(order)
    // 震动提醒
    vibrateDevice()
    // 显示提示弹窗
    ElMessage({
      message: '您的餐品已准备就绪，请及时取餐！',
      type: 'success',
      duration: 5000,
      showClose: true,
      customClass: 'ready-notification'
    })
  }
}

// 显示系统通知
const showNotification = (order) => {
  if ('Notification' in window) {
    Notification.requestPermission().then(permission => {
      if (permission === 'granted') {
        new Notification('餐品已准备就绪', {
          body: `您在${order.windowName}的餐品已准备完成，请及时取餐`,
          icon: '/favicon.ico', // 添加应用图标
          tag: 'food-ready',
          renotify: true
        })
      }
    })
  }
}

// 设备震动
const vibrateDevice = () => {
  if ('vibrate' in navigator) {
    // 震动模式：震动200ms，暂停100ms，再震动200ms
    navigator.vibrate([200, 100, 200])
  }
}

// 检查订单状态更新（实际项目中应该通过WebSocket或轮询获取）
const checkOrderStatusUpdate = async () => {
  try {
    for (const order of ongoingOrders.value) {
      const response = await getOrderStatus(order.id)
      if (response.code === 200 && response.data.status !== order.status) {
        const oldStatus = order.status
        order.status = response.data.status
        
        // 如果状态变为ready，触发通知
        if (oldStatus !== 'ready' && order.status === 'ready') {
          watchOrderStatus(order)
        }
        
        // 如果订单完成或取消，从列表中移除
        if (['completed', 'cancelled', 'refunded'].includes(order.status)) {
          await loadOrders()  // 重新加载列表
          break
        }
      }
    }
  } catch (error) {
    console.error('检查订单状态失败:', error)
  }
}

// 通过点击"查看详情"按钮跳转
const viewOrderDetail = (order) => {
  router.push({
    path: `/student/current-orders/${order.id}`,
    query: {
      status: order.status,
      createTime: order.createTime,
      canteenName: order.canteenName,
      windowName: order.windowName,
      pickupLocation: order.pickupLocation,
      totalPrice: order.totalPrice,
      dishes: JSON.stringify(order.dishes)
    }
  })
}

// 显示支付弹窗
const showPaymentDialog = (order) => {
  currentPaymentOrder.value = order
  paymentDialogVisible.value = true
}

// 处理支付成功后的订单状态更新
const handlePaymentSuccess = () => {
  // 处理支付成功后的逻辑
  ElMessage.success('支付成功，订单状态已更新')
  // 重新加载订单列表
  loadOrders()
}

// 处理支付弹窗关闭
const handlePaymentDialogClose = () => {
  // 处理支付弹窗关闭后的逻辑
}

// 初始化WebSocket连接
const initWebSocketConnection = () => {
  try {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const host = window.location.host
    const userId = getUserIdentifier()
    
    if (!userId) {
      console.warn('用户标识不存在，无法建立WebSocket连接')
      console.log('当前用户信息:', userStore.userInfo)
      return
    }
    
    // 学生端连接到自己的后端服务（8080端口）
    const wsHost = host.includes(':') ? host.replace(/:\d+/, ':8080') : `${host.split(':')[0]}:8080`
    const wsUrl = `${protocol}//${wsHost}/student/ws/orders?userId=${userId}`
    
    console.log('初始化学生端WebSocket连接')
    console.log('用户标识:', userId)
    console.log('连接URL:', wsUrl)
    console.log('目标服务: 学生端后端 (8080端口)')
    
    // 连接订单状态变更WebSocket
    orderWebSocket = new WebSocket(wsUrl)
    
    orderWebSocket.onopen = () => {
      console.log('学生端订单状态监听WebSocket连接成功')
      console.log('已连接到学生端后端服务')
      
      // 发送订阅消息
      orderWebSocket.send(JSON.stringify({
        type: 'SUBSCRIBE',
        userId: userId.toString()
      }))
      
      // 重置重连计数器
      reconnectAttempts = 0
      
      // 设置心跳
      heartbeatTimer = setInterval(() => {
        if (orderWebSocket && orderWebSocket.readyState === WebSocket.OPEN) {
          orderWebSocket.send(JSON.stringify({ type: 'PING' }))
        }
      }, 30000)
    }
    
    orderWebSocket.onmessage = (event) => {
      try {
        const message = JSON.parse(event.data)
        console.log('收到WebSocket订单状态消息:', message)
        handleOrderStatusMessage(message)
      } catch (error) {
        console.error('解析WebSocket消息失败:', error)
      }
    }
    
    orderWebSocket.onerror = (error) => {
      console.error('学生端订单状态WebSocket错误:', error)
      console.error('连接URL:', wsUrl)
      console.error('WebSocket状态:', orderWebSocket?.readyState)
      console.error('错误详情:', {
        type: error.type,
        target: error.target,
        currentTarget: error.currentTarget,
        timeStamp: error.timeStamp
      })
      
      // 显示用户友好的错误提示
      ElMessage({
        message: '订单状态实时更新暂时不可用，将使用定时刷新模式',
        type: 'info',
        duration: 3000
      })
    }
    
    orderWebSocket.onclose = (event) => {
      console.log('学生端订单状态WebSocket连接关闭')
      console.log('关闭码:', event.code)
      console.log('关闭原因:', event.reason)
      console.log('是否正常关闭:', event.wasClean)
      
      // 清理心跳定时器
      if (heartbeatTimer) {
        clearInterval(heartbeatTimer)
        heartbeatTimer = null
      }
      
      // 设置重连（最多尝试3次）
      if (!reconnectAttempts || reconnectAttempts < 3) {
        reconnectAttempts = (reconnectAttempts || 0) + 1
        console.log(`WebSocket重连尝试 ${reconnectAttempts}/3`)
        
        reconnectTimer = setTimeout(() => {
          initWebSocketConnection()
        }, 5000 * reconnectAttempts) // 递增延迟
      } else {
        console.warn('WebSocket重连次数已达上限，使用定时刷新模式')
        ElMessage({
          message: '实时订单更新不可用，已切换到定时刷新模式',
          type: 'info',
          duration: 3000
        })
      }
    }
    
  } catch (error) {
    console.error('初始化学生端WebSocket连接失败:', error)
    ElMessage({
      message: '订单状态监听初始化失败，使用定时刷新模式',
      type: 'info',
      duration: 3000
    })
  }
}

// 处理订单状态变更消息
const handleOrderStatusMessage = (message) => {
  console.log('处理订单状态变更消息:', message)
  
  if (message.type === 'ORDER_STATUS_CHANGE') {
    const orderData = message.data
    
    // 在订单列表中找到对应订单并更新
    const index = ongoingOrders.value.findIndex(order => order.id === orderData.id)
    if (index !== -1) {
      const oldStatus = ongoingOrders.value[index].status
      ongoingOrders.value[index] = { ...ongoingOrders.value[index], ...orderData }
      
      // 显示状态变更通知
      const statusText = getStatusText(orderData.status)
      ElNotification({
        title: '订单状态更新',
        message: `您的订单状态已更新为: ${statusText}`,
        type: getNotificationType(orderData.status),
        duration: 5000,
        onClick: () => {
          // 点击通知查看订单详情
          viewOrderDetail(ongoingOrders.value[index])
        }
      })
      
      // 如果状态变为ready，触发特殊通知
      if (oldStatus !== 'ready' && orderData.status === 'ready') {
        watchOrderStatus(ongoingOrders.value[index])
      }
      
      // 如果订单完成或取消，从列表中移除
      if (['completed', 'cancelled', 'refunded'].includes(orderData.status)) {
        setTimeout(() => {
          loadOrders() // 重新加载列表
        }, 1000)
      }
    }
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

// 获取通知类型
const getNotificationType = (status) => {
  const typeMap = {
    'paid': 'success',
    'preparing': 'info',
    'ready': 'warning',
    'completed': 'success',
    'cancelled': 'error',
    'refunded': 'warning'
  }
  return typeMap[status] || 'info'
}

// 清理WebSocket连接
const cleanupWebSocket = () => {
  if (orderWebSocket) {
    orderWebSocket.close()
    orderWebSocket = null
  }
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
  if (heartbeatTimer) {
    clearInterval(heartbeatTimer)
    heartbeatTimer = null
  }
  // 重置重连计数器
  reconnectAttempts = 0
}

// 手动重连WebSocket
const manualReconnectWebSocket = () => {
  console.log('手动重连WebSocket')
  cleanupWebSocket()
  initWebSocketConnection()
}

// 确认收货
const confirmPickup = async (order) => {
  try {
    await ElMessageBox.confirm(
      '确认已取到餐品吗？确认后订单将完成。',
      '确认收货',
      {
        confirmButtonText: '确认收货',
        cancelButtonText: '取消',
        type: 'success'
      }
    )

    const response = await confirmOrder(order.id)
    if (response.code === 200) {
      ElMessage.success('确认收货成功！')
      // 更新订单状态
      const index = ongoingOrders.value.findIndex(o => o.id === order.id)
      if (index !== -1) {
        ongoingOrders.value[index].status = 'completed'
        ongoingOrders.value[index].completedAt = new Date().toISOString()
      }
      // 重新加载订单列表
      setTimeout(() => {
        loadOrders()
      }, 1000)
    } else {
      ElMessage.error(response.message || '确认收货失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认收货失败:', error)
      ElMessage.error('确认收货失败，请重试')
    }
  }
}
</script>

<style scoped>
.order-list-container {
  width: 100%;
  min-height: 100%;
  background-color: #f5f7fa;
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.order-list {
  padding: 8px 10px;
  background: var(--el-bg-color-page, #f5f7fa);
  min-height: calc(100vh - 120px);
}

.custom-tabs {
  margin-top: 12px;
  background: var(--el-bg-color, white);
  border-radius: 10px;
  padding: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.custom-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: var(--el-border-color-light, #e4e7ed);
}

.custom-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  padding: 0 20px;
  height: 40px;
  line-height: 40px;
  transition: all 0.3s;
}

.custom-tabs :deep(.el-tabs__item.is-active) {
  font-weight: 600;
  color: var(--el-color-primary);
}

.custom-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px;
}

.custom-tabs :deep(.el-tabs__item) {
  position: relative;
  overflow: hidden;
}

.custom-tabs :deep(.el-tabs__item)::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  width: 0;
  height: 3px;
  background: var(--el-color-primary);
  border-radius: 3px;
  transition: all 0.3s ease;
  transform: translateX(-50%);
  opacity: 0;
}

.custom-tabs :deep(.el-tabs__item.is-active)::after {
  width: 30px;
  opacity: 1;
}

.custom-tabs :deep(.el-tabs__item:hover)::after {
  width: 15px;
  opacity: 0.5;
}

.order-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 8px;
  padding: 0;
  margin-top: 8px;
}

@media screen and (max-width: 768px) {
  .order-grid {
    grid-template-columns: 1fr;
    gap: 6px;
  }
  
  .order-list {
    padding: 6px 8px;
  }
  
  .custom-tabs {
    margin-top: 8px;
    padding: 8px;
  }
}

@media screen and (max-width: 480px) {
  .order-grid {
    gap: 4px;
  }
  
  .order-list {
    padding: 4px 6px;
  }
}

/* 加载和错误状态样式 */
.loading-container,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
  color: var(--el-text-color-secondary);
}

.loading-icon {
  animation: rotate 2s linear infinite;
  color: var(--el-color-primary);
  margin-bottom: 16px;
}

.error-icon {
  color: var(--el-color-danger);
  margin-bottom: 16px;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style> 

