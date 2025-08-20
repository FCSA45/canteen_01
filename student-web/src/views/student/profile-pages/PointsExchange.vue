<template>
  <div class="points-exchange-container">
    <back-header title="积分兑换" />
    
    <div class="points-info-card">
      <div class="points-info-left">
        <div class="current-points">
          <span class="points-label">当前积分</span>
          <div class="points-value">{{ currentPoints }}</div>
        </div>
        <el-button class="history-btn" text @click="goToHistory">
          <el-icon><Histogram /></el-icon>
          <span>积分明细</span>
        </el-button>
      </div>
      <el-button type="primary" class="rules-btn" @click="goToRules">
        积分规则
        <el-icon><ArrowRight /></el-icon>
      </el-button>
    </div>
    
    <!-- 分类选择 -->
    <SwipeNavigation
      :items="categories"
      :activeItem="activeCategory"
      :showIndicator="true"
      :enableInertia="true"
      @change="handleCategoryChange"
      class="category-navigation"
    />
    
    <!-- 兑换物品列表 -->
    <div class="exchange-list" v-loading="loading">
      <el-card 
        v-for="item in exchangeItems" 
        :key="item.id"
        class="exchange-item"
        :class="{ 'disabled': currentPoints < item.points_required || item.stock <= 0 }"
        shadow="hover"
        @click="handleItemClick(item)"
      >
        <div class="exchange-content">
          <div class="image-container">
            <el-image 
              :src="item.image || getDefaultImage(item.category)" 
              class="exchange-image"
              fit="cover"
            >
              <template #error>
                <div class="image-placeholder">
                  <el-icon>{{ getCategoryIcon(item.category) }}</el-icon>
                </div>
              </template>
            </el-image>
            <div v-if="item.is_hot" class="hot-badge">🔥 热门</div>
            <div v-if="item.is_new" class="new-badge">🌟 新品</div>
          </div>
          <div class="exchange-info">
            <h3 class="item-title">{{ item.name }}</h3>
            <p class="item-desc">{{ item.description }}</p>
            <div class="item-tags" v-if="item.tags">
              <el-tag 
                v-for="tag in getItemTags(item.tags)" 
                :key="tag" 
                size="small" 
                type="info"
              >{{ tag }}</el-tag>
            </div>
            <div class="exchange-meta">
              <div class="exchange-points">
                所需积分：<span class="points">{{ item.points_required }}</span>
              </div>
              <div class="stock-info" v-if="item.stock !== null">
                库存：<span :class="{ 'low-stock': item.stock <= 5 }">{{ item.stock }}</span>
              </div>
            </div>
          </div>
        </div>
        <div class="exchange-action">
          <el-button 
            type="primary" 
            :disabled="currentPoints < item.points_required || item.stock <= 0"
            @click.stop="showExchangeDialog(item)"
            class="exchange-btn"
            :class="{ 'insufficient': currentPoints < item.points_required }"
          >
            <template v-if="item.stock <= 0">
              <el-icon><WarningFilled /></el-icon>
              <span>库存不足</span>
            </template>
            <template v-else-if="currentPoints < item.points_required">
              <el-icon><WarningFilled /></el-icon>
              <span>积分不足</span>
            </template>
            <template v-else>
              <el-icon><GoodsFilled /></el-icon>
              <span>立即兑换</span>
            </template>
          </el-button>
        </div>
      </el-card>
      
      <!-- 暂无数据 -->
      <div v-if="!loading && exchangeItems.length === 0" class="empty-state">
        <el-icon><Present /></el-icon>
        <p>暂无可兑换的物品</p>
      </div>
    </div>
    
    <!-- 分页 -->
    <el-pagination
      v-if="total > 0"
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
    
    <div class="exchange-tips">
      <p>
        <el-icon><InfoFilled /></el-icon>
        <span>积分兑换后不可退还，请谨慎选择</span>
      </p>
    </div>
    
    <!-- 兑换确认对话框 -->
    <ExchangeDialog
      v-model:visible="exchangeDialogVisible"
      :item="selectedItem"
      :currentPoints="currentPoints"
      @confirm="handleExchangeConfirm"
    />
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { 
  ArrowRight, 
  Histogram, 
  Ticket, 
  Present, 
  WarningFilled, 
  GoodsFilled,
  InfoFilled
} from '@element-plus/icons-vue'
import BackHeader from '../components/BackHeader.vue'
import ExchangeDialog from './ExchangeDialog.vue'
import SwipeNavigation from '@/components/SwipeNavigation.vue'
import { 
  getExchangeItems, 
  getExchangeCategories,
  redeemItemWithLocation 
} from '@/api/exchange'
import { getPoints } from '@/api/user'

export default {
  name: 'PointsExchange',
  components: { 
    BackHeader,
    ExchangeDialog,
    SwipeNavigation,
    ArrowRight,
    Histogram,
    Ticket,
    Present,
    WarningFilled,
    GoodsFilled,
    InfoFilled
  },
  
  setup() {
    const router = useRouter()
    const store = useStore()
    
    // 数据状态
    const loading = ref(false)
    const currentPoints = ref(0)
    const activeCategory = ref('all')
    const exchangeItems = ref([])
    const categories = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(20)
    
    // 对话框状态
    const exchangeDialogVisible = ref(false)
    const selectedItem = ref(null)
    
    // 获取当前积分
    const loadCurrentPoints = async () => {
      try {
        const userInfo = store.getters['user/userInfo']
        if (userInfo && userInfo.points) {
          currentPoints.value = userInfo.points
        } else {
          const response = await getPoints()
          if (response.code === 200) {
            currentPoints.value = response.data.points || 0
          }
        }
      } catch (error) {
        console.error('获取积分失败:', error)
      }
    }
    
    // 获取兑换分类
    const loadCategories = async () => {
      try {
        const response = await getExchangeCategories()
        if (response.code === 200) {
          categories.value = response.data || []
        }
      } catch (error) {
        console.error('获取分类失败:', error)
        // 使用默认分类
        categories.value = [
          { id: 'all', name: '全部', icon: '🛍️' },
          { id: 'memorial', name: '纪念品', icon: '🎓' },
          { id: 'study', name: '学习用品', icon: '📚' },
          { id: 'life', name: '生活用品', icon: '🏠' },
          { id: 'digital', name: '数码配件', icon: '📱' }
        ]
      }
    }
    
    // 获取兑换物品列表
    const loadExchangeItems = async () => {
      try {
        loading.value = true
        const response = await getExchangeItems({
          category: activeCategory.value,
          page: currentPage.value,
          size: pageSize.value
        })
        
        if (response.code === 200) {
          const data = response.data
          exchangeItems.value = data.items || []
          total.value = data.total || 0
        }
      } catch (error) {
        console.error('获取兑换物品失败:', error)
        ElMessage.error('获取兑换物品失败')
      } finally {
        loading.value = false
      }
    }
    
    // 处理分类切换
    const handleCategoryChange = (categoryItem) => {
      // 如果传入的是对象，取id；如果是字符串，直接使用
      const categoryId = typeof categoryItem === 'object' ? categoryItem.id : categoryItem
      activeCategory.value = categoryId
      currentPage.value = 1
      loadExchangeItems()
    }
    
    // 处理分页
    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
      loadExchangeItems()
    }
    
    const handleCurrentChange = (page) => {
      currentPage.value = page
      loadExchangeItems()
    }
    
    // 处理物品点击
    const handleItemClick = (item) => {
      if (currentPoints.value < item.points_required || item.stock <= 0) {
        return
      }
      showExchangeDialog(item)
    }
    
    // 显示兑换对话框
    const showExchangeDialog = (item) => {
      selectedItem.value = item
      exchangeDialogVisible.value = true
    }
    
    // 处理兑换确认
    const handleExchangeConfirm = async (exchangeData) => {
      try {
        const response = await redeemItemWithLocation({
          itemId: exchangeData.itemId,
          quantity: exchangeData.quantity,
          locationId: exchangeData.locationId
        })
        
        if (response.code === 200) {
          ElMessage.success('兑换成功！兑换码：' + response.data.exchangeCode)
          
          // 更新积分
          currentPoints.value = response.data.remainingPoints
          store.commit('user/UPDATE_POINTS', currentPoints.value)
          
          // 刷新物品列表
          loadExchangeItems()
          
          // 关闭对话框
          exchangeDialogVisible.value = false
        } else {
          ElMessage.error(response.message || '兑换失败')
        }
      } catch (error) {
        console.error('兑换失败:', error)
        ElMessage.error('兑换失败，请稍后重试')
      }
    }
    
    // 工具方法
    const getDefaultImage = (category) => {
      const imageMap = {
        memorial: '/images/memorial-default.png',
        study: '/images/study-default.png',
        life: '/images/life-default.png',
        digital: '/images/digital-default.png'
      }
      return imageMap[category] || '/images/gift-default.png'
    }
    
    const getCategoryIcon = (category) => {
      const iconMap = {
        memorial: Ticket,
        study: Present,
        life: Present,
        digital: Present
      }
      return iconMap[category] || Present
    }
    
    const getItemTags = (tags) => {
      if (!tags) return []
      return typeof tags === 'string' ? tags.split(',') : tags
    }
    
    // 导航方法
    const goToRules = () => {
      router.push('/student/points-rules')
    }
    
    const goToHistory = () => {
      router.push('/student/points-history')
    }
    
    // 初始化
    onMounted(async () => {
      await loadCurrentPoints()
      await loadCategories()
      await loadExchangeItems()
    })
    
    return {
      // 数据
      loading,
      currentPoints,
      activeCategory,
      exchangeItems,
      categories,
      total,
      currentPage,
      pageSize,
      
      // 对话框
      exchangeDialogVisible,
      selectedItem,
      
      // 方法
      handleCategoryChange,
      handleSizeChange,
      handleCurrentChange,
      handleItemClick,
      showExchangeDialog,
      handleExchangeConfirm,
      getDefaultImage,
      getCategoryIcon,
      getItemTags,
      goToRules,
      goToHistory
    }
  }
}
</script>

<style scoped>
.points-exchange-container {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 16px;
  max-width: 800px;
  margin: 0 auto;
}

.points-info-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #409eff, #007aff);
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  color: white;
}

.points-info-left {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.current-points {
  display: flex;
  flex-direction: column;
}

.points-label {
  font-size: 14px;
  opacity: 0.9;
}

.points-value {
  font-size: 32px;
  font-weight: 600;
  margin-top: 4px;
}

.history-btn {
  color: white;
  opacity: 0.9;
  padding: 0;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.history-btn:hover {
  opacity: 1;
  color: white;
}

.rules-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.rules-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

.category-navigation {
  margin-bottom: 20px;
}

.exchange-list {
  display: grid;
  gap: 16px;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  margin-bottom: 20px;
}

.exchange-item {
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  border: none;
  cursor: pointer;
  position: relative;
}

.exchange-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08) !important;
}

.exchange-item.disabled {
  opacity: 0.8;
  cursor: not-allowed;
}

.exchange-content {
  display: flex;
  align-items: flex-start;
  margin-bottom: 16px;
}

.image-container {
  width: 100px;
  height: 100px;
  margin-right: 16px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  position: relative;
}

.exchange-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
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
  font-size: 32px;
}

.hot-badge, .new-badge {
  position: absolute;
  top: 4px;
  right: 4px;
  background: rgba(255, 77, 79, 0.9);
  color: white;
  padding: 2px 6px;
  border-radius: 8px;
  font-size: 10px;
  font-weight: 500;
}

.new-badge {
  background: rgba(103, 194, 58, 0.9);
}

.exchange-info {
  flex: 1;
  min-width: 0;
}

.item-title {
  margin: 0 0 8px;
  font-size: 18px;
  color: #303133;
  font-weight: 600;
}

.item-desc {
  margin: 0 0 8px;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
}

.item-tags {
  margin-bottom: 8px;
}

.item-tags .el-tag {
  margin-right: 4px;
}

.exchange-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.exchange-points {
  font-size: 14px;
  color: #606266;
}

.points {
  color: #f56c6c;
  font-weight: 600;
  font-size: 16px;
}

.stock-info {
  font-size: 12px;
  color: #909399;
}

.low-stock {
  color: #f56c6c;
  font-weight: 600;
}

.exchange-action {
  display: flex;
  justify-content: flex-end;
}

.exchange-btn {
  border-radius: 20px;
  padding: 8px 16px;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.3s ease;
}

.exchange-btn:not(:disabled):hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.exchange-btn.insufficient {
  background-color: #909399;
  border-color: #909399;
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

.empty-state .el-icon {
  font-size: 64px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.pagination {
  display: flex;
  justify-content: center;
  margin: 20px 0;
}

.exchange-tips {
  margin-top: 24px;
  background: #f0f7ff;
  border-radius: 8px;
  padding: 12px 16px;
}

.exchange-tips p {
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 14px;
}

.exchange-tips .el-icon {
  color: #409eff;
}

@media (max-width: 768px) {
  .points-exchange-container {
    padding: 12px;
  }
  
  .points-info-card {
    padding: 16px;
  }
  
  .points-value {
    font-size: 28px;
  }
  
  .category-navigation {
    margin-bottom: 16px;
  }
  
  .exchange-list {
    grid-template-columns: 1fr;
  }
  
  .exchange-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
}

@media (max-width: 480px) {
  .points-info-card {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .rules-btn {
    align-self: flex-end;
  }
  
  .image-container {
    width: 80px;
    height: 80px;
  }
  
  .item-title {
    font-size: 16px;
  }
}
</style>