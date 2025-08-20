<template>
  <el-dialog
    v-model="dialogVisible"
    title="确认兑换"
    width="500px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div v-if="item" class="exchange-dialog-content">
      <!-- 物品信息 -->
      <div class="item-info">
        <div class="item-image">
          <el-image 
            :src="item.image || getDefaultImage(item.category)" 
            fit="cover"
          >
            <template #error>
              <div class="image-placeholder">
                <el-icon><Present /></el-icon>
              </div>
            </template>
          </el-image>
        </div>
        <div class="item-details">
          <h3 class="item-name">{{ item.name }}</h3>
          <p class="item-description">{{ item.description }}</p>
          <div class="item-points">
            单价：<span class="points-value">{{ item.points_required }}</span> 积分
          </div>
        </div>
      </div>
      
      <!-- 兑换数量 -->
      <div class="exchange-quantity">
        <label class="form-label">兑换数量：</label>
        <el-input-number
          v-model="quantity"
          :min="1"
          :max="getMaxQuantity()"
          size="large"
          class="quantity-input"
        />
        <div class="quantity-tips">
          <span v-if="item.stock !== null">最大可兑换：{{ getMaxQuantity() }} 件</span>
        </div>
      </div>
      
      <!-- 兑换地点选择 -->
      <div class="exchange-location">
        <label class="form-label">兑换地点：</label>
        <el-select
          v-model="selectedLocationId"
          placeholder="请选择兑换地点"
          size="large"
          class="location-select"
          :loading="locationsLoading"
        >
          <el-option
            v-for="location in availableLocations"
            :key="location.id"
            :label="location.name"
            :value="location.id"
          >
            <div class="location-option">
              <div class="location-main">
                <span class="location-name">{{ location.name }}</span>
                <span class="location-type">{{ getLocationTypeText(location.location_type) }}</span>
              </div>
              <div class="location-details">
                <span class="location-address">{{ location.address }}</span>
                <span class="location-hours">{{ location.working_hours }}</span>
              </div>
            </div>
          </el-option>
        </el-select>
        
        <!-- 地点详情 -->
        <div v-if="selectedLocation" class="location-info">
          <div class="location-card">
            <div class="location-header">
              <h4>{{ selectedLocation.name }}</h4>
              <el-tag :type="getLocationStatusType(selectedLocation.status)">
                {{ getLocationStatusText(selectedLocation.status) }}
              </el-tag>
            </div>
            <div class="location-body">
              <p><el-icon><Location /></el-icon> {{ selectedLocation.address }}</p>
              <p><el-icon><Clock /></el-icon> {{ selectedLocation.working_hours }}</p>
              <p v-if="selectedLocation.contact_phone">
                <el-icon><Phone /></el-icon> {{ selectedLocation.contact_phone }}
              </p>
              <p v-if="selectedLocation.notice" class="location-notice">
                <el-icon><WarningFilled /></el-icon> {{ selectedLocation.notice }}
              </p>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 积分计算 -->
      <div class="points-calculation">
        <div class="calculation-row">
          <span>当前积分：</span>
          <span class="current-points">{{ currentPoints }}</span>
        </div>
        <div class="calculation-row">
          <span>消费积分：</span>
          <span class="cost-points">{{ totalCost }}</span>
        </div>
        <div class="calculation-row total">
          <span>剩余积分：</span>
          <span class="remaining-points" :class="{ 'insufficient': remainingPoints < 0 }">
            {{ remainingPoints }}
          </span>
        </div>
      </div>
      
      <!-- 警告信息 -->
      <div v-if="remainingPoints < 0" class="warning-message">
        <el-alert
          title="积分不足"
          type="warning"
          description="您的积分不足以完成此次兑换，请减少兑换数量或前往获取更多积分。"
          :closable="false"
        />
      </div>
      
      <div v-if="!selectedLocationId" class="warning-message">
        <el-alert
          title="请选择兑换地点"
          type="warning"
          description="请选择一个兑换地点以完成兑换。"
          :closable="false"
        />
      </div>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose" size="large">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleConfirm" 
          size="large"
          :disabled="!canConfirm"
          :loading="confirming"
        >
          确认兑换
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script>
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Present, 
  Location, 
  Clock, 
  Phone, 
  WarningFilled 
} from '@element-plus/icons-vue'
import { getLocationsByItemId } from '@/api/exchange'

export default {
  name: 'ExchangeDialog',
  components: {
    Present,
    Location,
    Clock,
    Phone,
    WarningFilled
  },
  
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    item: {
      type: Object,
      default: null
    },
    currentPoints: {
      type: Number,
      default: 0
    }
  },
  
  emits: ['update:visible', 'confirm'],
  
  setup(props, { emit }) {
    // 对话框状态
    const dialogVisible = computed({
      get: () => props.visible,
      set: (value) => emit('update:visible', value)
    })
    
    // 表单数据
    const quantity = ref(1)
    const selectedLocationId = ref(null)
    const availableLocations = ref([])
    const locationsLoading = ref(false)
    const confirming = ref(false)
    
    // 计算属性
    const totalCost = computed(() => {
      if (!props.item) return 0
      return props.item.points_required * quantity.value
    })
    
    const remainingPoints = computed(() => {
      return props.currentPoints - totalCost.value
    })
    
    const selectedLocation = computed(() => {
      if (!selectedLocationId.value) return null
      return availableLocations.value.find(loc => loc.id === selectedLocationId.value)
    })
    
    const canConfirm = computed(() => {
      return remainingPoints.value >= 0 && 
             selectedLocationId.value && 
             quantity.value > 0 && 
             quantity.value <= getMaxQuantity()
    })
    
    // 获取最大可兑换数量
    const getMaxQuantity = () => {
      if (!props.item) return 1
      
      const maxByPoints = Math.floor(props.currentPoints / props.item.points_required)
      const maxByStock = props.item.stock === null ? 999 : props.item.stock
      
      return Math.min(maxByPoints, maxByStock, 99) // 限制最大99件
    }
    
    // 获取默认图片
    const getDefaultImage = (category) => {
      const imageMap = {
        memorial: '/images/memorial-default.png',
        study: '/images/study-default.png',
        life: '/images/life-default.png',
        digital: '/images/digital-default.png'
      }
      return imageMap[category] || '/images/gift-default.png'
    }
    
    // 获取地点类型文本
    const getLocationTypeText = (type) => {
      const typeMap = {
        canteen: '食堂',
        office: '办公室',
        service: '服务中心',
        other: '其他'
      }
      return typeMap[type] || type
    }
    
    // 获取地点状态类型
    const getLocationStatusType = (status) => {
      const statusMap = {
        active: 'success',
        maintenance: 'warning',
        closed: 'danger'
      }
      return statusMap[status] || 'info'
    }
    
    // 获取地点状态文本
    const getLocationStatusText = (status) => {
      const statusMap = {
        active: '正常营业',
        maintenance: '维护中',
        closed: '暂停服务'
      }
      return statusMap[status] || status
    }
    
    // 加载可用地点
    const loadAvailableLocations = async () => {
      if (!props.item?.id) return
      
      try {
        locationsLoading.value = true
        const response = await getLocationsByItemId(props.item.id)
        
        if (response.code === 200) {
          availableLocations.value = response.data || []
          
          // 自动选择默认地点
          const defaultLocation = availableLocations.value.find(loc => loc.is_default)
          if (defaultLocation) {
            selectedLocationId.value = defaultLocation.id
          } else if (availableLocations.value.length > 0) {
            selectedLocationId.value = availableLocations.value[0].id
          }
        }
      } catch (error) {
        console.error('获取兑换地点失败:', error)
        ElMessage.error('获取兑换地点失败')
      } finally {
        locationsLoading.value = false
      }
    }
    
    // 重置表单
    const resetForm = () => {
      quantity.value = 1
      selectedLocationId.value = null
      availableLocations.value = []
    }
    
    // 处理关闭
    const handleClose = () => {
      dialogVisible.value = false
      resetForm()
    }
    
    // 处理确认
    const handleConfirm = async () => {
      if (!canConfirm.value) {
        ElMessage.warning('请检查兑换信息')
        return
      }
      
      try {
        confirming.value = true
        
        const exchangeData = {
          itemId: props.item.id,
          quantity: quantity.value,
          locationId: selectedLocationId.value
        }
        
        emit('confirm', exchangeData)
      } finally {
        confirming.value = false
      }
    }
    
    // 监听物品变化，重新加载地点
    watch(() => props.item, (newItem) => {
      if (newItem && props.visible) {
        loadAvailableLocations()
      }
    })
    
    // 监听对话框显示，加载地点
    watch(() => props.visible, (visible) => {
      if (visible && props.item) {
        loadAvailableLocations()
      }
    })
    
    return {
      dialogVisible,
      quantity,
      selectedLocationId,
      availableLocations,
      locationsLoading,
      confirming,
      totalCost,
      remainingPoints,
      selectedLocation,
      canConfirm,
      getMaxQuantity,
      getDefaultImage,
      getLocationTypeText,
      getLocationStatusType,
      getLocationStatusText,
      handleClose,
      handleConfirm
    }
  }
}
</script>

<style scoped>
.exchange-dialog-content {
  padding: 0;
}

.item-info {
  display: flex;
  align-items: flex-start;
  margin-bottom: 24px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  margin-right: 16px;
  flex-shrink: 0;
}

.item-image .el-image {
  width: 100%;
  height: 100%;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.image-placeholder .el-icon {
  font-size: 24px;
}

.item-details {
  flex: 1;
}

.item-name {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.item-description {
  margin: 0 0 8px;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}

.item-points {
  font-size: 14px;
  color: #409eff;
}

.points-value {
  font-size: 16px;
  font-weight: 600;
  color: #f56c6c;
}

.exchange-quantity {
  margin-bottom: 24px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.quantity-input {
  width: 200px;
}

.quantity-tips {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.exchange-location {
  margin-bottom: 24px;
}

.location-select {
  width: 100%;
  margin-bottom: 12px;
}

.location-option {
  padding: 4px 0;
}

.location-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.location-name {
  font-weight: 500;
  color: #303133;
}

.location-type {
  font-size: 12px;
  color: #909399;
  background: #f0f2f5;
  padding: 2px 6px;
  border-radius: 4px;
}

.location-details {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.location-address,
.location-hours {
  font-size: 12px;
  color: #606266;
}

.location-info {
  margin-top: 12px;
}

.location-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 12px;
  background: #fafbfc;
}

.location-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.location-header h4 {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.location-body p {
  margin: 4px 0;
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #606266;
}

.location-body .el-icon {
  margin-right: 6px;
  color: #909399;
}

.location-notice {
  color: #e6a23c !important;
  background: #fdf6ec;
  padding: 8px;
  border-radius: 4px;
  border-left: 3px solid #e6a23c;
}

.points-calculation {
  margin-bottom: 16px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.calculation-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
}

.calculation-row:last-child {
  margin-bottom: 0;
}

.calculation-row.total {
  border-top: 1px solid #ebeef5;
  padding-top: 8px;
  font-weight: 600;
}

.current-points {
  color: #67c23a;
  font-weight: 500;
}

.cost-points {
  color: #f56c6c;
  font-weight: 500;
}

.remaining-points {
  color: #67c23a;
  font-weight: 600;
}

.remaining-points.insufficient {
  color: #f56c6c;
}

.warning-message {
  margin-bottom: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

@media (max-width: 600px) {
  .item-info {
    flex-direction: column;
    text-align: center;
  }
  
  .item-image {
    margin: 0 auto 12px;
  }
  
  .location-main {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .calculation-row {
    font-size: 12px;
  }
}
</style> 