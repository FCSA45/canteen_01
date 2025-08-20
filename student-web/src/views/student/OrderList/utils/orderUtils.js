// 订单工具函数

// 默认菜品图片映射
export const defaultImages = {
  "宫保鸡丁": "https://img.yzcdn.cn/vant/cat.jpeg",
  "青椒肉丝": "https://img.yzcdn.cn/vant/dog.jpeg",
  "牛肉面": "https://fastly.jsdelivr.net/npm/@vant/assets/cat.jpeg",
  "红烧排骨饭": "https://img01.yzcdn.cn/vant/cat.jpeg",
  "default": "https://img.yzcdn.cn/vant/apple-1.jpg"
}

// 获取默认图片
export const getDefaultImage = (dishName) => {
  return defaultImages[dishName] || defaultImages.default
}

// 格式化时间
export const formatTime = (timeString) => {
  if (!timeString) return '';
  
  // 当前日期的不同部分显示不同的格式
  const now = new Date();
  const orderTime = new Date(timeString);
  
  // 如果是今天
  if (
    orderTime.getDate() === now.getDate() &&
    orderTime.getMonth() === now.getMonth() &&
    orderTime.getFullYear() === now.getFullYear()
  ) {
    return `今天 ${orderTime.getHours().toString().padStart(2, '0')}:${orderTime.getMinutes().toString().padStart(2, '0')}`;
  }
  
  // 如果是昨天
  const yesterday = new Date(now);
  yesterday.setDate(now.getDate() - 1);
  if (
    orderTime.getDate() === yesterday.getDate() &&
    orderTime.getMonth() === yesterday.getMonth() &&
    orderTime.getFullYear() === yesterday.getFullYear()
  ) {
    return `昨天 ${orderTime.getHours().toString().padStart(2, '0')}:${orderTime.getMinutes().toString().padStart(2, '0')}`;
  }
  
  // 其他日期显示完整日期
  return timeString.replace(/(\d{4})-(\d{2})-(\d{2})/, '$1年$2月$3日');
}

// 获取订单步骤时间文本
export const getStepTimeText = (order, status) => {
  if (!order.statusTimes || !order.statusTimes[status]) {
    return '';
  }
  
  const time = new Date(order.statusTimes[status]);
  return `${time.getHours().toString().padStart(2, '0')}:${time.getMinutes().toString().padStart(2, '0')}`;
}

// 获取订单状态类型
export const getStatusType = (status) => {
  const types = {
    'pending_payment': 'warning',
    'paid': 'info',
    'ordered': 'info',
    'preparing': 'primary',
    'ready': 'success',
    'completed': 'success',
    'cancelled': 'info',
    'refunded': 'warning'
  }
  return types[status] || 'info'
}

// 获取订单状态文本
export const getStatusText = (status) => {
  const texts = {
    'pending_payment': '待支付',
    'paid': '已支付',
    'ordered': '已接单',
    'preparing': '制作中',
    'ready': '待取餐',
    'completed': '已完成',
    'cancelled': '已取消',
    'refunded': '已退款'
  }
  return texts[status] || '未知状态'
}

// 获取订单进度步骤
export const getProgressStep = (status) => {
  const steps = {
    'ordered': 1,
    'preparing': 2,
    'ready': 3,
    'completed': 3
  }
  return steps[status] || 0
}

// 获取预计等待时间文本
export const getEstimatedTimeText = (preparingOrders) => {
  const preparingOrdersCount = preparingOrders.length;
  if (preparingOrdersCount === 0) return '暂无制作中订单';
  
  // 获取最短等待时间
  const minTime = Math.min(...preparingOrders.map(o => parseInt(o.estimatedTime || '15')));
  return `预计${minTime}分钟内可取餐`;
}

// 生成二维码内容
export const generateQRValue = (order) => {
  if (!order) return ''
  
  // 创建包含必要信息的对象
  const qrData = {
    orderId: order.id,
    userId: localStorage.getItem('userId') || '123456', // 从登录信息中获取
    windowId: order.windowId || order.id,
    timestamp: new Date(order.createTime).getTime(),
    dishes: order.dishes.map(dish => ({
      id: dish.id,
      name: dish.name,
      quantity: dish.quantity
    }))
  }
  
  // 添加签名以增加安全性（实际项目中应该使用更安全的加密方法）
  const signature = `${qrData.orderId}-${qrData.timestamp}-${qrData.userId}`
  qrData.sign = signature
  
  // 将对象转换为字符串
  return JSON.stringify(qrData)
} 