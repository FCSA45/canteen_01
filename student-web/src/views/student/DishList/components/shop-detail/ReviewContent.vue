<template>
  <div class="review-content">
    <!-- 概览与筛选 -->
    <div v-if="!loading" class="summary-and-filters">
      <div class="summary">
        <div class="avg-score">
          <div class="score">{{ (stats.avgRating || 0).toFixed(1) }}</div>
          <el-rate :model-value="Number(stats.avgRating) || 0" disabled show-score size="small" />
          <div class="count">共 {{ total }} 条评价</div>
        </div>
        <div class="distribution" v-if="stats.distribution && stats.distribution.length">
          <div class="dist-item" v-for="(d, idx) in stats.distribution" :key="idx">
            <span class="star-label">{{ 5 - idx }}星</span>
            <div class="bar">
              <div class="bar-inner" :style="{ width: calcDistWidth(d.count) }"></div>
            </div>
            <span class="star-count">{{ d.count }}</span>
          </div>
        </div>
      </div>
      <div class="filters">
        <el-check-tag :checked="filter.type==='all'" @change="() => applyFilter('all')">全部</el-check-tag>
        <el-check-tag :checked="filter.type==='withImage'" @change="() => applyFilter('withImage')">有图</el-check-tag>
        <el-check-tag :checked="filter.type==='good'" @change="() => applyFilter('good')">好评(≥4)</el-check-tag>
        <el-check-tag :checked="filter.type==='medium'" @change="() => applyFilter('medium')">中评(=3)</el-check-tag>
        <el-check-tag :checked="filter.type==='bad'" @change="() => applyFilter('bad')">差评(≤2)</el-check-tag>
      </div>
    </div>
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="3" animated />
    </div>
    
    <!-- 评价列表 -->
  <div v-else-if="reviews.length > 0" class="review-list">
      <div v-for="review in reviews" :key="review.id" class="review-item">
        <!-- 用户信息 -->
        <div class="review-header">
          <div class="user-info">
            <div class="user-avatar">
              <el-avatar :size="32" :src="review.userAvatar">
                <span>{{ review.username?.charAt(0) || '匿' }}</span>
              </el-avatar>
            </div>
            <div class="user-details">
              <div class="username">{{ review.username || '匿名用户' }}</div>
              <div class="review-time">{{ formatTime(review.createdAt) }}</div>
            </div>
          </div>
          <div class="review-rating">
            <el-rate 
              :model-value="review.rating" 
              disabled 
              show-score 
              score-template="{value}分"
              size="small"
            />
          </div>
        </div>
        
        <!-- 评价内容 -->
        <div class="review-body">
          <p class="review-text" v-if="review.content">{{ review.content }}</p>
          
          <!-- 评价图片 -->
          <div v-if="review.images && review.images.length > 0" class="review-images">
            <el-image
              v-for="(image, index) in review.images"
              :key="index"
              :src="image"
              :preview-src-list="review.images"
              fit="cover"
              class="review-image"
            >
              <template #error>
                <div class="image-error">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
          
          <!-- 评价标签 -->
          <div v-if="review.tags && review.tags.length > 0" class="review-tags">
            <el-tag
              v-for="tag in review.tags"
              :key="tag"
              size="small"
              type="info"
              effect="light"
            >
              {{ tag }}
            </el-tag>
          </div>
          
          <!-- 分项评分 -->
          <div v-if="hasDetailRatings(review)" class="detail-ratings">
            <div v-if="review.tasteRating" class="rating-item">
              <span class="rating-label">口味</span>
              <el-rate :model-value="review.tasteRating" disabled size="small" />
            </div>
            <div v-if="review.serviceRating" class="rating-item">
              <span class="rating-label">服务</span>
              <el-rate :model-value="review.serviceRating" disabled size="small" />
            </div>
            <div v-if="review.speedRating" class="rating-item">
              <span class="rating-label">速度</span>
              <el-rate :model-value="review.speedRating" disabled size="small" />
            </div>
          </div>
        </div>
        
        <!-- 点赞和回复 -->
        <div class="review-actions">
          <div class="action-left">
            <el-button 
              text 
              size="small"
              :type="review.liked ? 'primary' : 'default'"
              :icon="Star"
              @click="toggleLike(review)"
            >
              <span>{{ review.likeCount || 0 }}</span>
            </el-button>
            <el-button 
              text 
              size="small"
              :icon="ChatRound"
              v-if="review.replyCount > 0"
            >
              <span>{{ review.replyCount }}</span>
            </el-button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 空状态 -->
    <div v-else class="empty-state">
      <el-empty description="暂无评价数据">
        <template #image>
          <el-icon size="50" color="#C0C4CC"><ChatRound /></el-icon>
        </template>
      </el-empty>
    </div>
    
    <!-- 加载更多 -->
    <div v-if="hasMore && !loading" class="load-more">
      <el-button @click="loadMore" :loading="loadingMore" plain>
        加载更多评价
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { Picture, Star, ChatRound } from '@element-plus/icons-vue';
// 修正：窗口评价列表走 window 接口路径，后端已实现 /student/api/windows/{id}/reviews
import { getWindowReviews } from '@/api/window';
// 统计与热门标签保持从 review 接口获取，若后端未实现会在本组件内静默失败
import { getWindowStats, getPopularTags, likeReview, unlikeReview } from '@/api/review';
import dayjs from 'dayjs';

const props = defineProps({
  windowId: {
    type: [String, Number],
    required: true
  }
});

const emit = defineEmits(['update-count']);

// 响应式数据
const loading = ref(true);
const loadingMore = ref(false);
const reviews = ref([]);
const page = ref(1);
const pageSize = ref(10);
const total = ref(0);

// 概览&筛选
const stats = ref({ avgRating: 0, distribution: [] });
const filter = ref({ type: 'all' });

// 计算属性
const hasMore = computed(() => {
  return reviews.value.length < total.value;
});

// 格式化时间
const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm');
};

// 检查是否有详细评分
const hasDetailRatings = (review) => {
  return review.tasteRating || review.serviceRating || review.speedRating || review.environmentRating;
};

// 处理点赞
const toggleLike = async (review) => {
  try {
    if (review.liked) {
      await unlikeReview(review.id);
      review.liked = false;
      review.likeCount = Math.max(0, (review.likeCount || 0) - 1);
    } else {
      await likeReview(review.id);
      review.liked = true;
      review.likeCount = (review.likeCount || 0) + 1;
    }
  } catch (e) {
    ElMessage.error('操作失败，请稍后再试');
  }
};

// 加载评价数据
const loadReviews = async (isLoadMore = false) => {
  try {
    if (isLoadMore) {
      loadingMore.value = true;
      page.value++;
    } else {
      loading.value = true;
      page.value = 1;
      reviews.value = [];
    }
    
    // 构造筛选参数
    const params = { page: page.value, size: pageSize.value };
    if (filter.value.type === 'good') params.minRating = 4;
    if (filter.value.type === 'medium') params.minRating = 3; // 后端暂不支持区间，前端再做一次筛选
    if (filter.value.type === 'bad') params.minRating = 1; // 同上
    if (filter.value.type === 'withImage') params.hasImage = true;
    
    const response = await getWindowReviews(props.windowId, params);
    
    console.log('评价API响应:', response);
    
    if (response && response.code === 200 && response.data) {
      const newReviews = response.data.records || [];
      
      // 处理评价数据
      const processedReviews = newReviews.map(review => ({
        ...review,
        images: review.images ? (typeof review.images === 'string' ? JSON.parse(review.images) : review.images) : [],
        tags: review.tags ? (typeof review.tags === 'string' ? JSON.parse(review.tags) : review.tags) : [],
        liked: !!review.liked
      }));
      
      // 若后端不支持 hasImage / 区间过滤，这里前端兜底
      let filtered = processedReviews;
      if (filter.value.type === 'withImage') {
        filtered = filtered.filter(r => Array.isArray(r.images) && r.images.length > 0);
      } else if (filter.value.type === 'medium') {
        filtered = filtered.filter(r => Number(r.rating) === 3);
      } else if (filter.value.type === 'bad') {
        filtered = filtered.filter(r => Number(r.rating) <= 2);
      } else if (filter.value.type === 'good') {
        filtered = filtered.filter(r => Number(r.rating) >= 4);
      }

      if (isLoadMore) {
        reviews.value.push(...filtered);
      } else {
        reviews.value = filtered;
      }
      
      total.value = response.data.total || 0;
      // 通知父组件更新Tab计数
      emit('update-count', total.value);
      console.log('评价数据加载成功，共', total.value, '条');
    } else {
      console.warn('评价API返回异常:', response);
      if (response?.code === 500) {
        ElMessage.warning('评价服务暂时不可用');
      } else {
        ElMessage.error(response?.message || '加载评价失败');
      }
    }
  } catch (error) {
    console.error('加载评价失败:', error);
    if (error.response?.status === 500) {
      ElMessage.warning('评价服务暂时不可用，请稍后重试');
    } else {
      ElMessage.error('加载评价失败');
    }
  } finally {
    loading.value = false;
    loadingMore.value = false;
  }
};

// 加载更多
const loadMore = () => {
  loadReviews(true);
};

// 暴露刷新方法
const refresh = () => {
  // 刷新统计 + 列表
  Promise.allSettled([loadStats(), loadTags()]).finally(() => loadReviews(false));
};

defineExpose({
  refresh
});

// 评分统计
const loadStats = async () => {
  try {
    const res = await getWindowStats(props.windowId);
    if (res && res.code === 200 && res.data) {
      const d = res.data;
      stats.value = {
        avgRating: Number(d.averageRating) || 0,
        distribution: Array.isArray(d.distribution) ? d.distribution : []
      };
    }
  } catch (e) {
    // 静默失败
  }
};

// 热门标签（可用于后续扩展）
const popularTags = ref([]);
const loadTags = async () => {
  try {
    const res = await getPopularTags({ windowId: props.windowId });
    if (res && res.code === 200 && Array.isArray(res.data)) {
      popularTags.value = res.data;
    }
  } catch (e) {
    // 忽略
  }
};

// 计算分布条宽度
const calcDistWidth = (count) => {
  const max = Math.max(...(stats.value.distribution || []).map(i => i.count || 0), 1);
  const pct = Math.min(100, Math.round((count / max) * 100));
  return pct + '%';
};

// 筛选
const applyFilter = (type) => {
  filter.value.type = type;
  loadReviews(false);
};

// 生命周期
onMounted(() => {
  console.log('ReviewContent mounted, windowId:', props.windowId);
  if (props.windowId) {
    refresh();
  } else {
    console.warn('ReviewContent: windowId is missing');
    loading.value = false;
  }
});
</script>

<style scoped>
.review-content {
  padding: 0;
  background: #f8f9fa;
  min-height: 400px;
}

.summary-and-filters {
  background: #fff;
  padding: 12px 12px 8px 12px;
  margin-bottom: 6px;
}

.summary {
  display: flex;
  gap: 12px;
}

.avg-score {
  display: flex;
  align-items: center;
  gap: 8px;
}

.avg-score .score {
  font-size: 20px;
  font-weight: 700;
  color: #ff6b35;
}

.avg-score .count {
  font-size: 12px;
  color: #999;
}

.distribution {
  flex: 1;
}

.dist-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 4px 0;
}

.star-label { font-size: 12px; color: #666; width: 28px; }
.bar { flex: 1; height: 8px; background: #f3f4f6; border-radius: 4px; overflow: hidden; }
.bar-inner { height: 8px; background: #ff9db1; }
.star-count { font-size: 12px; color: #666; width: 28px; text-align: right; }

.filters {
  display: flex;
  gap: 8px;
  padding-top: 8px;
}

.loading-container {
  padding: 16px;
}

.review-list {
  background: #fff;
}

.review-item {
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.review-item:last-child {
  border-bottom: none;
}

.review-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 8px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.username {
  font-size: 13px;
  font-weight: 500;
  color: #333;
}

.review-time {
  font-size: 11px;
  color: #999;
}

.review-rating {
  flex-shrink: 0;
}

.review-body {
  margin-bottom: 8px;
}

.review-text {
  font-size: 13px;
  line-height: 1.4;
  color: #333;
  margin: 0 0 8px 0;
}

.review-images {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.review-image {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  cursor: pointer;
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #ccc;
}

.review-tags {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.detail-ratings {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 8px;
  background: #f8f9fa;
  border-radius: 4px;
  margin-bottom: 8px;
}

.rating-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.rating-label {
  font-size: 11px;
  color: #666;
  width: 28px;
  flex-shrink: 0;
}

.review-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.action-left {
  display: flex;
  gap: 12px;
}

.empty-state {
  padding: 40px 16px;
  text-align: center;
}

.load-more {
  padding: 16px;
  text-align: center;
  background: #fff;
  margin-top: 4px;
}

/* 移动端适配 */
@media screen and (max-width: 480px) {
  .review-item {
    padding: 10px;
  }
  
  .user-info {
    gap: 6px;
  }
  
  .user-details {
    gap: 1px;
  }
  
  .username {
    font-size: 12px;
  }
  
  .review-time {
    font-size: 10px;
  }
  
  .review-text {
    font-size: 12px;
    line-height: 1.3;
    margin: 0 0 6px 0;
  }
  
  .review-images {
    gap: 4px;
    margin-bottom: 6px;
  }
  
  .review-image {
    width: 50px;
    height: 50px;
  }
  
  .review-tags {
    gap: 3px;
    margin-bottom: 6px;
  }
  
  .detail-ratings {
    padding: 6px;
    margin-bottom: 6px;
  }
  
  .rating-item {
    gap: 4px;
  }
  
  .rating-label {
    width: 24px;
    font-size: 10px;
  }
  
  .action-left {
    gap: 8px;
  }
  
  .empty-state {
    padding: 30px 12px;
  }
  
  .load-more {
    padding: 12px;
  }
}

/* 超小屏幕适配 */
@media screen and (max-width: 360px) {
  .review-item {
    padding: 8px;
  }
  
  .review-header {
    margin-bottom: 6px;
  }
  
  .review-body {
    margin-bottom: 6px;
  }
  
  .review-text {
    font-size: 11px;
    margin: 0 0 4px 0;
  }
  
  .review-images {
    gap: 3px;
    margin-bottom: 4px;
  }
  
  .review-image {
    width: 45px;
    height: 45px;
  }
  
  .detail-ratings {
    padding: 4px;
    margin-bottom: 4px;
  }
  
  .empty-state {
    padding: 25px 10px;
  }
}
</style> 