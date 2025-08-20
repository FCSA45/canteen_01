<template>
  <div class="favorite-list">
    <back-header title="我的收藏" />
    
    <!-- 搜索和筛选区域 -->
    <div class="filter-section">
      <el-input
        v-model="searchQuery"
        placeholder="搜索菜品名称"
        class="search-input"
        clearable
        :prefix-icon="Search"
      />
      <div class="filter-buttons">
        <el-select
          v-model="selectedCanteen"
          placeholder="选择餐厅"
          clearable
          class="filter-select"
        >
          <el-option
            v-for="canteen in canteenOptions"
            :key="canteen"
            :label="canteen"
            :value="canteen"
          />
        </el-select>
        
        <el-select
          v-model="selectedWindow"
          placeholder="选择窗口"
          clearable
          class="filter-select"
        >
          <el-option
            v-for="window in windowOptions"
            :key="window"
            :label="window"
            :value="window"
          />
        </el-select>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="3" animated />
    </div>
    
    <!-- 空状态 -->
    <el-empty 
      v-else-if="filteredFavorites.length === 0" 
      :description="searchQuery || selectedCanteen || selectedWindow ? '没有找到符合条件的菜品' : '暂无收藏的菜品'"
      :image-size="180" 
    />
    
    <!-- 菜品列表 -->
    <transition-group 
      v-else 
      name="list"
      tag="div"
      class="favorites-container"
    >
      <el-card
        v-for="dish in filteredFavorites"
        :key="dish.id"
        class="dish-card"
        :body-style="{ padding: '0px' }"
        shadow="hover"
      >
        <div class="dish-content">
          <div class="dish-image">
            <el-image 
              :src="dish.image_url" 
              fit="cover"
              loading="lazy"
              :preview-src-list="[dish.image_url]"
            >
              <template #placeholder>
                <div class="image-placeholder">
                  <el-icon class="is-loading"><Loading /></el-icon>
                </div>
              </template>
              <template #error>
                <div class="image-placeholder">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div class="collect-time">
              <el-icon><Calendar /></el-icon>
              {{ formatDate(dish.collectedAt) }}
            </div>
          </div>
          <div class="dish-info">
            <div class="dish-header">
              <h3>{{ dish.name }}</h3>
              <div class="price">¥{{ dish.price }}</div>
            </div>
            
            <div class="location-info">
              <el-tag size="small" type="success" effect="dark">
                <el-icon><Location /></el-icon>
                {{ dish.canteen }}
              </el-tag>
              <el-tag size="small" type="warning">{{ dish.window }}</el-tag>
            </div>
            
            <div class="dish-stats">
              <div class="stat-item" :style="{ color: getRatingColor(dish.rating) }">
                <el-icon><Star /></el-icon>
                <span>{{ dish.rating }}分</span>
              </div>
              <div class="stat-item">
                <el-icon><Timer /></el-icon>
                <span>等待{{ dish.waitTime }}分钟</span>
              </div>
              <div class="stat-item">
                <el-icon><Sell /></el-icon>
                <span>月售{{ dish.monthlySales || 0 }}</span>
              </div>
            </div>
            
            <div class="tags-container" v-if="dish.tags && dish.tags.length">
              <el-tag 
                v-for="tag in dish.tags" 
                :key="tag"
                size="small"
                effect="light"
                class="dish-tag"
              >
                {{ tag }}
              </el-tag>
            </div>
            
            <div class="actions">
              <el-button 
                type="primary" 
                size="small" 
                plain
                @click="viewDishDetail(dish.id)"
              >
                查看详情
              </el-button>
              <el-popconfirm
                title="确定取消收藏该菜品吗？"
                @confirm="removeFavorite(dish.id)"
                confirm-button-text="确定"
                cancel-button-text="取消"
              >
                <template #reference>
                  <el-button 
                    type="danger" 
                    size="small" 
                    plain
                    :loading="removing === dish.id"
                  >
                    {{ removing === dish.id ? '取消中...' : '取消收藏' }}
                  </el-button>
                </template>
              </el-popconfirm>
            </div>
          </div>
        </div>
      </el-card>
    </transition-group>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Picture, Loading, Star, Timer, Search, 
  Location, Calendar, Sell 
} from '@element-plus/icons-vue'
import BackHeader from '../components/BackHeader.vue'
import { formatDate } from '@/utils/date'  // 假设有这个工具函数
import { getFavoriteDishes, unfavoriteDish } from '@/api/dish'

export default {
  name: 'FavoriteList',
  components: { 
    Picture, 
    BackHeader, 
    Loading,
    Star,
    Timer,
    Search,
    Location,
    Calendar,
    Sell
  },
  setup() {
    const favorites = ref([])
    const loading = ref(true)
    const removing = ref(null)
    const searchQuery = ref('')
    const selectedCanteen = ref('')
    const selectedWindow = ref('')

    // 获取收藏菜品
    const fetchFavorites = async () => {
      try {
        loading.value = true
        const response = await getFavoriteDishes({
          page: 1,
          size: 100  // 获取足够多的收藏
        })
        
        if (response.code === 200) {
          // 处理返回的数据结构
          const data = response.data.records || response.data.list || response.data || []
          favorites.value = data.map(item => ({
            id: item.targetId || item.id,
            name: item.targetName || item.name,
            price: item.targetPrice || item.price,
            image_url: item.targetImage || item.imageUrl || item.image,
            description: item.targetDescription || item.description,
            canteen: item.canteenName || item.restaurantName || '未知餐厅',
            window: item.windowName || '未知窗口',
            rating: item.rating || 4.5,
            waitTime: item.waitTime || 10,
            monthlySales: item.monthlySales || 0,
            tags: item.tags || [],
            collectedAt: item.createdAt || item.favoriteTime || item.createTime,
            targetType: item.targetType || 'dish'
          }))
        } else {
          throw new Error(response.message || '获取收藏列表失败')
        }
      } catch (error) {
        console.error('获取收藏列表失败:', error)
        ElMessage.error('获取收藏列表失败')
        favorites.value = []
      } finally {
        loading.value = false
      }
    }

    // 计算餐厅选项
    const canteenOptions = computed(() => {
      return [...new Set(favorites.value.map(dish => dish.canteen))]
    })

    // 计算窗口选项
    const windowOptions = computed(() => {
      return [...new Set(favorites.value.map(dish => dish.window))]
    })

    // 过滤后的收藏列表
    const filteredFavorites = computed(() => {
      return favorites.value.filter(dish => {
        const matchQuery = !searchQuery.value || 
          dish.name.toLowerCase().includes(searchQuery.value.toLowerCase())
        const matchCanteen = !selectedCanteen.value || 
          dish.canteen === selectedCanteen.value
        const matchWindow = !selectedWindow.value || 
          dish.window === selectedWindow.value
        return matchQuery && matchCanteen && matchWindow
      })
    })

    const removeFavorite = async (dishId) => {
      try {
        removing.value = dishId
        
        // 使用菜品收藏API取消收藏
        const response = await unfavoriteDish(dishId)
        
        if (response.code === 200) {
          favorites.value = favorites.value.filter(item => item.id !== dishId)
          ElMessage.success('已取消收藏')
        } else {
          throw new Error(response.message || '取消收藏失败')
        }
      } catch (error) {
        if (error !== 'cancel') {  // 不是用户取消操作
          console.error('取消收藏失败:', error)
          ElMessage.error(error.message || '操作失败')
        }
      } finally {
        removing.value = null
      }
    }

    const getRatingColor = (rating) => {
      if (rating >= 4.5) return '#ff6b6b'
      if (rating >= 4.0) return '#ff922b'
      if (rating >= 3.5) return '#51cf66'
      return '#868e96'
    }

    const viewDishDetail = (dish) => {
      // 跳转到菜品详情页 - 这里需要在实际使用时导入useRouter
      console.log('查看菜品详情:', dish.id)
      // router.push({
      //   path: `/student/dish-detail/${dish.id}`,
      //   query: { from: 'favorites' }
      // })
    }

    onMounted(() => {
      fetchFavorites()
    })

    return {
      favorites,
      loading,
      removing,
      searchQuery,
      selectedCanteen,
      selectedWindow,
      canteenOptions,
      windowOptions,
      filteredFavorites,
      removeFavorite,
      getRatingColor,
      viewDishDetail,
      formatDate,
      Search
    }
  }
}
</script>

<style scoped>
.favorite-list {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 8px;
}

.filter-section {
  background: white;
  border-radius: 10px;
  padding: 12px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.search-input {
  margin-bottom: 10px;
}

:deep(.search-input .el-input__inner) {
  height: 32px;
  font-size: 13px;
  border-radius: 8px;
}

.filter-buttons {
  display: flex;
  gap: 8px;
}

.filter-select {
  flex: 1;
}

:deep(.filter-select .el-input__inner) {
  height: 32px;
  font-size: 13px;
}

.loading-wrapper {
  background: white;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.favorites-container {
  display: grid;
  grid-template-columns: 1fr;
  gap: 8px;
}

.dish-card {
  border-radius: 10px;
  overflow: hidden;
  transition: all 0.3s ease;
  border: 1px solid #ebeef5;
}

.dish-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.dish-content {
  display: flex;
  padding: 12px;
  gap: 12px;
}

.dish-image {
  width: 80px;
  height: 80px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
}

.dish-image :deep(.el-image) {
  width: 100%;
  height: 100%;
  border-radius: 8px;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
}

.collect-time {
  position: absolute;
  bottom: 2px;
  left: 2px;
  right: 2px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  font-size: 9px;
  padding: 2px 4px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 2px;
}

.collect-time .el-icon {
  font-size: 8px;
}

.dish-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.dish-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 6px;
}

.dish-header h3 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  margin-right: 8px;
}

.price {
  font-size: 16px;
  font-weight: 600;
  color: #f56c6c;
  flex-shrink: 0;
}

.location-info {
  display: flex;
  gap: 6px;
  margin-bottom: 6px;
}

.location-info .el-tag {
  height: 20px;
  line-height: 18px;
  font-size: 10px;
  padding: 0 6px;
}

.location-info .el-tag .el-icon {
  font-size: 8px;
  margin-right: 2px;
}

.dish-stats {
  display: flex;
  gap: 12px;
  margin-bottom: 6px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 10px;
  color: #909399;
}

.stat-item .el-icon {
  font-size: 10px;
}

.tags-container {
  margin-bottom: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.dish-tag {
  height: 18px;
  line-height: 16px;
  font-size: 9px;
  padding: 0 4px;
}

.actions {
  display: flex;
  gap: 6px;
  margin-top: auto;
}

.actions .el-button {
  height: 28px;
  padding: 0 12px;
  font-size: 11px;
  flex: 1;
}

/* 列表动画 */
.list-enter-active,
.list-leave-active {
  transition: all 0.5s ease;
}

.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateY(30px);
}

.list-move {
  transition: transform 0.5s ease;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .favorite-list {
    padding: 6px;
  }

  .filter-section {
    padding: 10px;
    margin-bottom: 10px;
  }

  .search-input {
    margin-bottom: 8px;
  }

  :deep(.search-input .el-input__inner) {
    height: 28px;
    font-size: 12px;
  }

  .filter-buttons {
    gap: 6px;
  }

  :deep(.filter-select .el-input__inner) {
    height: 28px;
    font-size: 12px;
  }

  .favorites-container {
    gap: 6px;
  }

  .dish-content {
    padding: 10px;
    gap: 10px;
  }

  .dish-image {
    width: 70px;
    height: 70px;
  }

  .dish-header h3 {
    font-size: 13px;
  }

  .price {
    font-size: 14px;
  }

  .location-info .el-tag {
    height: 18px;
    line-height: 16px;
    font-size: 9px;
    padding: 0 4px;
  }

  .stat-item {
    font-size: 9px;
  }

  .dish-tag {
    height: 16px;
    line-height: 14px;
    font-size: 8px;
    padding: 0 3px;
  }

  .actions .el-button {
    height: 26px;
    font-size: 10px;
    padding: 0 8px;
  }
}

@media (max-width: 480px) {
  .favorite-list {
    padding: 4px;
  }

  .filter-section {
    padding: 8px;
    margin-bottom: 8px;
  }

  .search-input {
    margin-bottom: 6px;
  }

  :deep(.search-input .el-input__inner) {
    height: 26px;
    font-size: 11px;
  }

  .filter-buttons {
    flex-direction: column;
    gap: 6px;
  }

  :deep(.filter-select .el-input__inner) {
    height: 26px;
    font-size: 11px;
  }

  .favorites-container {
    gap: 4px;
  }

  .dish-content {
    padding: 8px;
    gap: 8px;
  }

  .dish-image {
    width: 60px;
    height: 60px;
  }

  .collect-time {
    font-size: 8px;
    padding: 1px 3px;
  }

  .collect-time .el-icon {
    font-size: 7px;
  }

  .dish-header h3 {
    font-size: 12px;
  }

  .price {
    font-size: 13px;
  }

  .location-info {
    gap: 4px;
    margin-bottom: 4px;
  }

  .location-info .el-tag {
    height: 16px;
    line-height: 14px;
    font-size: 8px;
    padding: 0 3px;
  }

  .dish-stats {
    gap: 8px;
    margin-bottom: 4px;
  }

  .stat-item {
    font-size: 8px;
  }

  .stat-item .el-icon {
    font-size: 8px;
  }

  .tags-container {
    margin-bottom: 6px;
    gap: 3px;
  }

  .dish-tag {
    height: 14px;
    line-height: 12px;
    font-size: 7px;
    padding: 0 2px;
  }

  .actions {
    gap: 4px;
  }

  .actions .el-button {
    height: 24px;
    font-size: 9px;
    padding: 0 6px;
  }
}
</style> 