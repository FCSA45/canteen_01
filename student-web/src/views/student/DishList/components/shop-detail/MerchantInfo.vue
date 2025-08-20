<template>
  <div class="merchant-info">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="4" animated />
    </div>
    
    <!-- 商家信息内容 -->
    <div v-else class="merchant-content">
      <!-- 基本信息卡片 -->
      <div class="info-card">
        <div class="card-header">
          <h3>商家信息</h3>
        </div>
        <div class="card-body">
          <div class="info-item">
            <span class="label">窗口名称</span>
            <span class="value">{{ merchantInfo.name || '暂无信息' }}</span>
          </div>
          <div class="info-item">
            <span class="label">所属食堂</span>
            <span class="value">{{ merchantInfo.restaurantName || '暂无信息' }}</span>
          </div>
          <div class="info-item">
            <span class="label">营业时间</span>
            <span class="value">{{ formatBusinessHours() }}</span>
          </div>
          <div class="info-item">
            <span class="label">联系电话</span>
            <span class="value">{{ merchantInfo.phone || '暂无信息' }}</span>
          </div>
          <div class="info-item">
            <span class="label">窗口类型</span>
            <span class="value">{{ merchantInfo.windowType || '暂无信息' }}</span>
          </div>
          <div class="info-item">
            <span class="label">平均等待时间</span>
            <span class="value">{{ merchantInfo.avgWaitTime || 0 }}分钟</span>
          </div>
        </div>
      </div>
      
      <!-- 营业状态卡片 -->
      <div class="info-card">
        <div class="card-header">
          <h3>营业状态</h3>
        </div>
        <div class="card-body">
          <div class="status-item">
            <div class="status-indicator" :class="getStatusClass()">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="status-text">
              <div class="status-title">{{ getStatusText() }}</div>
              <div class="status-desc">{{ getStatusDesc() }}</div>
            </div>
          </div>
          
          <div class="capacity-info">
            <div class="capacity-item">
              <span class="capacity-label">窗口容量</span>
              <span class="capacity-value">{{ merchantInfo.capacity || 0 }}人</span>
            </div>
            <div class="capacity-item">
              <span class="capacity-label">当前排队</span>
              <span class="capacity-value">{{ merchantInfo.queueCount || 0 }}人</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 评价统计卡片 -->
      <div class="info-card">
        <div class="card-header">
          <h3>评价统计</h3>
        </div>
        <div class="card-body">
          <div class="rating-overview">
            <div class="rating-main">
              <div class="rating-score">{{ merchantInfo.rating || 0 }}</div>
              <div class="rating-stars">
                <el-rate 
                  :model-value="merchantInfo.rating || 0" 
                  disabled 
                  show-score 
                  score-template="{value}分"
                />
              </div>
            </div>
            <div class="rating-stats">
              <div class="stat-item">
                <span class="stat-label">总评价数</span>
                <span class="stat-value">{{ merchantInfo.ratingCount || 0 }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">好评率</span>
                <span class="stat-value">{{ getGoodRatingRate() }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 联系我们卡片 -->
      <div class="info-card">
        <div class="card-header">
          <h3>联系我们</h3>
        </div>
        <div class="card-body">
          <div class="contact-buttons">
            <el-button type="primary" plain @click="handleCall">
              <el-icon><Phone /></el-icon>
              电话联系
            </el-button>
            <el-button type="success" plain @click="handleComplaint">
              <el-icon><Warning /></el-icon>
              投诉建议
            </el-button>
          </div>
          
          <div class="contact-note">
            <p>如有任何问题或建议，欢迎随时联系我们。</p>
            <p>工作时间：{{ formatBusinessHours() }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { Warning, Phone } from '@element-plus/icons-vue';
import { getWindowDetail } from '@/api/window';

const props = defineProps({
  windowId: {
    type: [String, Number],
    required: true
  }
});

// 响应式数据
const loading = ref(true);
const merchantInfo = ref({
  name: '',
  restaurantName: '',
  phone: '',
  windowType: '',
  avgWaitTime: 0,
  capacity: 0,
  queueCount: 0,
  rating: 0,
  ratingCount: 0,
  status: 'open',
  openTime: '07:00',
  closeTime: '21:00'
});

// 计算属性
const getGoodRatingRate = () => {
  if (!merchantInfo.value.ratingCount) return 0;
  // 假设4分以上为好评，这里简化计算
  return Math.round((merchantInfo.value.rating / 5) * 100);
};

// 获取状态样式类
const getStatusClass = () => {
  switch (merchantInfo.value.status) {
    case 'open':
      return 'status-open';
    case 'closed':
      return 'status-closed';
    case 'busy':
      return 'status-busy';
    default:
      return 'status-unknown';
  }
};

// 获取状态文本
const getStatusText = () => {
  switch (merchantInfo.value.status) {
    case 'open':
      return '正常营业';
    case 'closed':
      return '休息中';
    case 'busy':
      return '繁忙中';
    default:
      return '状态未知';
  }
};

// 获取状态描述
const getStatusDesc = () => {
  const now = new Date();
  const hour = now.getHours();
  const openHour = parseInt(merchantInfo.value.openTime?.split(':')[0] || '7');
  const closeHour = parseInt(merchantInfo.value.closeTime?.split(':')[0] || '21');
  
  if (hour >= openHour && hour < closeHour) {
    return '欢迎下单，我们为您提供优质服务';
  } else {
    return `营业时间：${formatBusinessHours()}`;
  }
};

// 格式化营业时间
const formatBusinessHours = () => {
  const openTime = merchantInfo.value.openTime || '07:00';
  const closeTime = merchantInfo.value.closeTime || '21:00';
  return `${openTime} - ${closeTime}`;
};

// 处理电话联系
const handleCall = () => {
  if (merchantInfo.value.phone) {
    // 在移动端可以直接拨打电话
    window.location.href = `tel:${merchantInfo.value.phone}`;
  } else {
    ElMessage.info('暂无联系电话');
  }
};

// 处理投诉建议
const handleComplaint = () => {
  ElMessage.info('投诉建议功能开发中...');
};

// 加载商家信息
const loadMerchantInfo = async () => {
  try {
    loading.value = true;
    
    const response = await getWindowDetail(props.windowId);
    
    if (response && response.code === 200 && response.data) {
      const data = response.data;
      merchantInfo.value = {
        ...merchantInfo.value,
        name: data.name || '',
        restaurantName: data.restaurantName || '',
        phone: data.phone || '',
        windowType: data.windowType || '',
        avgWaitTime: data.avgWaitTime || 0,
        capacity: data.capacity || 0,
        queueCount: data.queueCount || 0,
        rating: data.rating || 0,
        ratingCount: data.ratingCount || 0,
        status: data.status || 'open',
        openTime: data.openTime || '07:00',
        closeTime: data.closeTime || '21:00'
      };
    }
  } catch (error) {
    console.error('加载商家信息失败:', error);
    ElMessage.error('加载商家信息失败');
  } finally {
    loading.value = false;
  }
};

// 暴露刷新方法
const refresh = () => {
  loadMerchantInfo();
};

defineExpose({
  refresh
});

// 生命周期
onMounted(() => {
  console.log('MerchantInfo mounted, windowId:', props.windowId);
  if (props.windowId) {
    loadMerchantInfo();
  } else {
    console.warn('MerchantInfo: windowId is missing');
    loading.value = false;
  }
});
</script>

<style scoped>
.merchant-info {
  padding: 0;
  background: #f8f9fa;
  min-height: 400px;
}

.loading-container {
  padding: 16px;
}

.merchant-content {
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.card-header {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
}

.card-header h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.card-body {
  padding: 12px 16px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
  border-bottom: 1px solid #f5f5f5;
}

.info-item:last-child {
  border-bottom: none;
}

.label {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.value {
  font-size: 13px;
  color: #333;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.status-indicator {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.status-open {
  background: #67c23a;
}

.status-closed {
  background: #f56c6c;
}

.status-busy {
  background: #e6a23c;
}

.status-unknown {
  background: #909399;
}

.status-text {
  flex: 1;
}

.status-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 2px;
}

.status-desc {
  font-size: 12px;
  color: #666;
}

.capacity-info {
  display: flex;
  gap: 20px;
}

.capacity-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.capacity-label {
  font-size: 11px;
  color: #999;
}

.capacity-value {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.rating-overview {
  display: flex;
  gap: 20px;
  align-items: center;
}

.rating-main {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.rating-score {
  font-size: 28px;
  font-weight: 600;
  color: #ff4757;
}

.rating-stats {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
}

.stat-label {
  font-size: 12px;
  color: #666;
}

.stat-value {
  font-size: 12px;
  font-weight: 600;
  color: #333;
}

.contact-buttons {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.contact-buttons .el-button {
  flex: 1;
  font-size: 13px;
  padding: 8px 16px;
}

.contact-note {
  padding: 10px;
  background: #f8f9fa;
  border-radius: 4px;
  border-left: 3px solid #409eff;
}

.contact-note p {
  margin: 0;
  font-size: 12px;
  color: #666;
  line-height: 1.4;
}

.contact-note p + p {
  margin-top: 2px;
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .merchant-content {
    padding: 6px;
    gap: 6px;
  }
  
  .card-header,
  .card-body {
    padding: 10px 12px;
  }
  
  .card-header h3 {
    font-size: 14px;
  }
  
  .rating-overview {
    flex-direction: column;
    gap: 12px;
    text-align: center;
  }
  
  .capacity-info {
    justify-content: center;
    gap: 16px;
  }
  
  .contact-buttons {
    flex-direction: column;
    gap: 6px;
  }
  
  .status-indicator {
    width: 32px;
    height: 32px;
  }
  
  .rating-score {
    font-size: 24px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .merchant-content {
    padding: 4px;
  }
  
  .card-header,
  .card-body {
    padding: 8px 10px;
  }
  
  .info-item {
    padding: 4px 0;
  }
  
  .label,
  .value {
    font-size: 12px;
  }
  
  .status-title {
    font-size: 14px;
  }
  
  .status-desc {
    font-size: 11px;
  }
  
  .contact-buttons .el-button {
    font-size: 12px;
    padding: 6px 12px;
  }
}
</style> 