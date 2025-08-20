<template>
  <el-dialog
    v-model="dialogVisible"
    :title="selectedDish ? selectedDish.name : '菜品详情'"
    width="90%"
    max-width="520px"
    destroy-on-close
    @closed="handleClose"
    class="dish-detail-dialog"
  >
    <div v-if="selectedDish" class="dish-detail">
      <div class="dish-content-wrapper">
        <!-- 菜品图片和基本信息并排布局 -->
        <div class="dish-header">
          <div class="dish-image">
            <el-image
              :src="transformImageUrl(selectedDish.image_url || '')"
              fit="cover">
              <template #error>
                <div class="dish-image-placeholder">
                  <el-icon><Food /></el-icon>
                </div>
              </template>
            </el-image>
            <div class="dish-stock-tag" v-if="selectedDish.stock <= 0">
              <span>已售罄</span>
            </div>
          </div>

          <!-- 基本信息 -->
          <div class="dish-basic-info">
            <div class="dish-badges">
              <el-tag size="small" effect="plain" class="dish-category">
                {{ selectedDish.category }}
              </el-tag>
              <el-tag size="small" v-if="selectedDish.is_featured" type="danger" effect="dark">
                特色
              </el-tag>
              <el-tag size="small" v-if="selectedDish.is_new" type="success" effect="dark">
                新品
              </el-tag>
              <el-tag size="small" v-if="selectedDish.vegetarian" type="success">
                素食
              </el-tag>
            </div>
            <div class="dish-price">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ displayPrice }}</span>
              <span class="original-price" v-if="displayOriginalPrice">
                ¥{{ displayOriginalPrice }}
              </span>
            </div>

            <div class="window-info-compact">
              <span>{{ windowName }}</span>
              <span class="divider">|</span>
              <span>{{ windowFloor }}</span>
            </div>
          </div>
        </div>

        <!-- 菜品信息 -->
        <div class="dish-info">
          <div class="dish-section" v-if="selectedDish.description">
            <div class="section-title">菜品介绍</div>
            <div class="dish-description">{{ selectedDish.description }}</div>
          </div>

          <div class="dish-section">
            <div class="section-title">菜品信息</div>
            <div class="dish-attributes">
              <div class="attribute-row">
                <div class="attribute-item">
                  <span class="attribute-label">状态:</span>
                  <span class="attribute-value" :class="{ 'status-available': selectedDish.stock > 0, 'status-sold-out': selectedDish.stock <= 0 }">
                    {{ selectedDish.stock > 0 ? '有库存' : '已售罄' }}
                  </span>
                </div>
                <div class="attribute-item">
                  <span class="attribute-label">销量:</span>
                  <span class="attribute-value">{{ selectedDish.weekly_sales || 0 }}份/周</span>
                </div>
              </div>
              <div class="attribute-row">
                <div class="attribute-item" v-if="selectedDish.calories">
                  <span class="attribute-label">热量:</span>
                  <span class="attribute-value">{{ selectedDish.calories }}卡路里</span>
                </div>
                <div class="attribute-item" v-if="selectedDish.spicy_level !== undefined">
                  <span class="attribute-label">辣度:</span>
                  <span class="attribute-value spicy-level">
                    <span v-for="n in 3" :key="n" class="spicy-dot" :class="{'active': n <= selectedDish.spicy_level}"></span>
                  </span>
                </div>
              </div>
              <div class="attribute-row" v-if="selectedDish.ingredients">
                <div class="attribute-item full-width">
                  <span class="attribute-label">主要原料:</span>
                  <span class="attribute-value">{{ selectedDish.ingredients }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="dish-actions">
        <div class="quantity-control">
          <el-button
            :disabled="selectedDish.stock <= 0"
            circle
            type="primary"
            size="small"
            plain
            @click="decreaseQuantity">
            <el-icon><Minus /></el-icon>
          </el-button>
          <span class="quantity">{{ quantity }}</span>
          <el-button
            :disabled="selectedDish.stock <= 0"
            circle
            type="primary"
            size="small"
            @click="increaseQuantity">
            <el-icon><Plus /></el-icon>
          </el-button>
        </div>
        <el-button
          type="primary"
          :disabled="selectedDish.stock <= 0"
          size="large"
          @click="handleAddToCart">
          <el-icon><ShoppingCart /></el-icon>
          加入购物车
        </el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, defineProps, defineEmits, watchEffect, computed } from 'vue';
import { Food, Minus, Plus, ShoppingCart } from '@element-plus/icons-vue';
// 引入图片URL处理工具
import { transformImageUrl } from '@/utils/imageUtils';

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  selectedDish: {
    type: Object,
    default: null
  },
  getWindowName: {
    type: Function,
    required: true
  },
  getFloorByWindowId: {
    type: Function,
    required: true
  }
});

const emit = defineEmits(['update:visible', 'addToCart']);

// 控制对话框可见性
const dialogVisible = ref(props.visible);

// 数量控制
const quantity = ref(1);

// 同步外部visible属性
watchEffect(() => {
  dialogVisible.value = props.visible;
  
  // 重置数量
  if (props.visible) {
    quantity.value = 1;
  }
});

// 增加数量
const increaseQuantity = () => {
  if (props.selectedDish && props.selectedDish.stock > quantity.value) {
    quantity.value++;
  }
};

// 减少数量
const decreaseQuantity = () => {
  if (quantity.value > 1) {
    quantity.value--;
  }
};

// 关闭弹窗时通知父组件
const handleClose = () => {
  emit('update:visible', false);
};

// 添加到购物车
const handleAddToCart = () => {
  if (props.selectedDish) {
    emit('addToCart', {
      dish: props.selectedDish,
      quantity: quantity.value
    });
    handleClose();
  }
};

// 获取窗口楼层
const windowFloor = computed(() => {
  if (!props.selectedDish) return '';
  const windowId = props.selectedDish.windowId || props.selectedDish.window_id;
  return props.getFloorByWindowId(windowId) + '层';
});

// 获取窗口名称
const windowName = computed(() => {
  if (!props.selectedDish) return '';
  const windowId = props.selectedDish.windowId || props.selectedDish.window_id;
  return props.getWindowName(windowId);
});

// 价格相关的安全处理
const displayPrice = computed(() => {
  return props.selectedDish?.price ? props.selectedDish.price.toFixed(2) : '0.00';
});

const displayOriginalPrice = computed(() => {
  return props.selectedDish?.original_price ? props.selectedDish.original_price.toFixed(2) : null;
});
</script>

<style scoped>
/* 菜品详情弹窗自定义样式 */
:deep(.dish-detail-dialog .el-dialog__header) {
  padding: 12px 16px;
  margin-right: 0;
  border-bottom: 1px solid #ebeef5;
  text-align: left;
}

:deep(.dish-detail-dialog .el-dialog__title) {
  font-size: 16px;
  font-weight: 600;
}

:deep(.dish-detail-dialog .el-dialog__body) {
  padding: 0;
}

:deep(.dish-detail-dialog .el-dialog__headerbtn) {
  top: 12px;
}

/* 菜品详情容器 */
.dish-detail {
  display: flex;
  flex-direction: column;
}

.dish-content-wrapper {
  max-height: 65vh;
  overflow-y: auto;
}

/* 头部布局 */
.dish-header {
  display: flex;
  gap: 12px;
  padding: 12px;
}

/* 菜品图片 */
.dish-image {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}

.dish-image :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.dish-image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 24px;
  background-color: #f5f7fa;
}

.dish-stock-tag {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
}

/* 菜品基本信息 */
.dish-basic-info {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  flex: 1;
}

.dish-badges {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin-bottom: 8px;
}

.dish-price {
  margin-bottom: 8px;
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 14px;
  color: #f56c6c;
  margin-right: 1px;
}

.price-value {
  font-size: 20px;
  font-weight: 600;
  color: #f56c6c;
}

.original-price {
  margin-left: 6px;
  font-size: 12px;
  color: #909399;
  text-decoration: line-through;
}

.window-info-compact {
  font-size: 12px;
  color: #606266;
}

.divider {
  margin: 0 4px;
  color: #dcdfe6;
}

/* 菜品详细信息 */
.dish-info {
  padding: 0 12px 12px;
}

/* 菜品内容分段 */
.dish-section {
  margin-bottom: 12px;
  border-bottom: 1px dashed #ebeef5;
  padding-bottom: 12px;
}

.dish-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
}

.dish-description {
  font-size: 12px;
  line-height: 1.5;
  color: #606266;
  max-height: 54px;
  overflow-y: auto;
}

/* 菜品属性布局 */
.dish-attributes {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.attribute-row {
  display: flex;
  gap: 16px;
}

.attribute-item {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.attribute-item.full-width {
  width: 100%;
}

.attribute-label {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
}

.attribute-value {
  font-size: 12px;
  color: #606266;
}

.spicy-level {
  display: flex;
  gap: 3px;
}

.spicy-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #dcdfe6;
}

.spicy-dot.active {
  background-color: #f56c6c;
}

.status-available {
  color: #67c23a;
}

.status-sold-out {
  color: #f56c6c;
}

/* 操作按钮 */
.dish-actions {
  display: flex;
  padding: 12px;
  border-top: 1px solid #ebeef5;
  gap: 12px;
  align-items: center;
  background-color: #f9f9f9;
}

.quantity-control {
  display: flex;
  align-items: center;
  gap: 8px;
}

.quantity {
  font-size: 14px;
  min-width: 24px;
  text-align: center;
}

.dish-actions .el-button {
  flex: 1;
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .dish-content-wrapper {
    max-height: none;
  }

  .dish-header {
    gap: 8px;
    padding: 10px;
  }
  
  .dish-image {
    width: 100px;
    height: 100px;
  }
  
  .dish-info {
    padding: 0 10px 10px;
  }
  
  .section-title {
    font-size: 13px;
  }
  
  .dish-actions {
    padding: 10px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .dish-image {
    width: 80px;
    height: 80px;
  }
  
  .dish-price .price-value {
    font-size: 18px;
  }
  
  .attribute-row {
    flex-direction: column;
    gap: 4px;
  }
}
</style>