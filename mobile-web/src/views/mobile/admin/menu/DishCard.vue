<template>
    <div class="dish-card" :class="{ 'unavailable': !dish.is_available }">
        <!-- 菜品主要信息区域 -->
        <div class="dish-main">
            <!-- 左侧图片区域 -->
            <div class="dish-image-container">
                <div class="dish-image">
                    <el-image 
                        :src="dish.image || dish.image_url" 
                        fit="cover"
                        lazy>
                        <template #placeholder>
                            <div class="image-loading">
                                <el-icon class="loading-icon"><Loading /></el-icon>
                            </div>
                        </template>
                        <template #error>
                            <div class="image-placeholder">
                                <el-icon><Picture /></el-icon>
                            </div>
                        </template>
                    </el-image>
                </div>
                <!-- 状态标识 -->
                <div v-if="!dish.is_available" class="status-badge">
                    下架
                </div>
            </div>

            <!-- 右侧信息区域 -->
            <div class="dish-info">
                <div class="dish-header">
                    <h3 class="dish-name">{{ dish.name }}</h3>
                    <div class="dish-price">¥{{ dish.price }}</div>
                </div>
                
                <div class="dish-details">
                    <div class="detail-item" v-if="dish.category_name">
                        <span class="detail-label">分类:</span>
                        <span class="detail-value">{{ dish.category_name }}</span>
                    </div>
                    <div class="detail-item" v-if="dish.stock !== undefined">
                        <span class="detail-label">库存:</span>
                        <span class="detail-value" :class="{ 'low-stock': dish.stock < 10 }">
                            {{ dish.stock }}
                        </span>
                    </div>
                </div>

                <!-- 描述信息 -->
                <div v-if="dish.description" class="dish-description">
                    {{ dish.description }}
                </div>
            </div>
        </div>

        <!-- 底部操作区域 -->
        <div class="dish-actions" v-if="editable">
            <el-button 
                :type="dish.is_available ? 'warning' : 'success'" 
                size="large"
                @click="$emit('toggle-status', dish)"
                class="status-btn">
                <el-icon>
                    <component :is="dish.is_available ? 'Hide' : 'View'" />
                </el-icon>
                {{ dish.is_available ? '下架' : '上架' }}
            </el-button>
            
            <el-button 
                type="primary" 
                size="large"
                @click="$emit('edit', dish)"
                class="edit-btn">
                <el-icon><Edit /></el-icon>
                编辑
            </el-button>
            
            <el-button 
                size="large"
                @click="showMoreActions = !showMoreActions"
                class="more-btn">
                <el-icon><MoreFilled /></el-icon>
            </el-button>
        </div>

        <!-- 展开的更多操作 -->
        <div v-if="showMoreActions && editable" class="more-actions">
            <el-button 
                type="info" 
                size="large"
                @click="$emit('view-stats', dish)"
                class="action-btn">
                <el-icon><DataLine /></el-icon>
                统计
            </el-button>
            
            <el-button 
                type="danger" 
                size="large"
                @click="$emit('delete', dish)"
                class="action-btn">
                <el-icon><Delete /></el-icon>
                删除
            </el-button>
        </div>
    </div>
</template>

<script setup>
import { ref } from 'vue'
import { 
    Picture, 
    Loading, 
    Edit, 
    View, 
    Hide, 
    MoreFilled, 
    DataLine, 
    Delete 
} from '@element-plus/icons-vue'

const props = defineProps({
    dish: {
        type: Object,
        required: true
    },
    editable: {
        type: Boolean,
        default: false
    }
})

const emit = defineEmits(['toggle-status', 'edit', 'delete', 'view-stats'])

const showMoreActions = ref(false)
</script>

<style scoped>
.dish-card {
    background: white;
    border-radius: 16px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    transition: all 0.3s ease;
    margin-bottom: 16px;
}

.dish-card:active {
    transform: scale(0.98);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.dish-card.unavailable {
    opacity: 0.7;
    background: #f8f9fa;
}

/* 主要信息区域 */
.dish-main {
    display: flex;
    padding: 16px;
    gap: 16px;
}

/* 图片容器 */
.dish-image-container {
    position: relative;
    flex-shrink: 0;
}

.dish-image {
    width: 100px;
    height: 100px;
    border-radius: 12px;
    overflow: hidden;
    background: #f5f7fa;
}

.dish-image :deep(.el-image) {
    width: 100%;
    height: 100%;
}

.image-loading,
.image-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #c0c4cc;
    background: #f5f7fa;
}

.loading-icon {
    animation: rotate 1s linear infinite;
}

@keyframes rotate {
    from { transform: rotate(0deg); }
    to { transform: rotate(360deg); }
}

.status-badge {
    position: absolute;
    top: -8px;
    right: -8px;
    background: #f56c6c;
    color: white;
    padding: 4px 8px;
    border-radius: 8px;
    font-size: 12px;
    font-weight: 500;
    z-index: 1;
}

/* 信息区域 */
.dish-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    min-height: 100px;
}

.dish-header {
    margin-bottom: 12px;
}

.dish-name {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 8px 0;
    line-height: 1.3;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.dish-price {
    font-size: 20px;
    font-weight: 700;
    color: #f56c6c;
}

.dish-details {
    display: flex;
    flex-direction: column;
    gap: 6px;
    margin-bottom: 8px;
}

.detail-item {
    display: flex;
    align-items: center;
    gap: 8px;
}

.detail-label {
    font-size: 13px;
    color: #909399;
    min-width: 32px;
}

.detail-value {
    font-size: 14px;
    color: #606266;
    font-weight: 500;
}

.detail-value.low-stock {
    color: #f56c6c;
}

.dish-description {
    font-size: 13px;
    color: #909399;
    line-height: 1.4;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

/* 操作按钮区域 */
.dish-actions {
    display: flex;
    padding: 12px 16px;
    gap: 8px;
    background: #fafbfc;
    border-top: 1px solid #f0f0f0;
}

.status-btn {
    flex: 1;
    height: 44px;
    font-size: 15px;
    font-weight: 600;
    border-radius: 12px;
}

.edit-btn {
    flex: 1;
    height: 44px;
    font-size: 15px;
    font-weight: 600;
    border-radius: 12px;
}

.more-btn {
    width: 44px;
    height: 44px;
    border-radius: 12px;
    padding: 0;
    display: flex;
    align-items: center;
    justify-content: center;
}

/* 更多操作区域 */
.more-actions {
    display: flex;
    padding: 0 16px 16px;
    gap: 8px;
    background: #fafbfc;
}

.action-btn {
    flex: 1;
    height: 40px;
    font-size: 14px;
    border-radius: 10px;
}

/* 移动端优化 */
@media (max-width: 480px) {
    .dish-main {
        padding: 12px;
        gap: 12px;
    }
    
    .dish-image {
        width: 80px;
        height: 80px;
    }
    
    .dish-info {
        min-height: 80px;
    }
    
    .dish-name {
        font-size: 16px;
    }
    
    .dish-price {
        font-size: 18px;
    }
    
    .dish-actions {
        padding: 10px 12px;
        gap: 6px;
    }
    
    .status-btn,
    .edit-btn {
        height: 40px;
        font-size: 14px;
    }
    
    .more-btn {
        width: 40px;
        height: 40px;
    }
    
    .more-actions {
        padding: 0 12px 12px;
        gap: 6px;
    }
    
    .action-btn {
        height: 36px;
        font-size: 13px;
    }
}

/* 超小屏幕优化 */
@media (max-width: 360px) {
    .dish-main {
        flex-direction: column;
        gap: 12px;
    }
    
    .dish-image-container {
        align-self: center;
    }
    
    .dish-info {
        text-align: center;
    }
    
    .dish-details {
        align-items: center;
    }
    
    .detail-item {
        justify-content: center;
    }
}

/* 不可用状态样式 */
.dish-card.unavailable .dish-image::after {
    content: '';
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.3);
    border-radius: 12px;
}

.dish-card.unavailable .dish-name {
    color: #909399;
}

.dish-card.unavailable .dish-price {
    color: #c0c4cc;
}
</style> 