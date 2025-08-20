<template>
  <div class="my-reviews">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="back-button">
        <el-button @click="goBack" class="custom-back-btn" link>
          <div class="back-content">
            <el-icon class="back-icon"><ArrowLeft /></el-icon>
            <span class="back-text">返回</span>
          </div>
        </el-button>
      </div>
      <h1 class="page-title">我的评价</h1>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-section">
      <el-row :gutter="16">
        <el-col :span="12" :xs="24">
          <el-select
            v-model="filterForm.type"
            placeholder="评价类型"
            clearable
            @change="handleFilterChange">
            <el-option label="全部" value=""></el-option>
            <el-option label="订单评价" value="order"></el-option>
            <el-option label="菜品评价" value="dish"></el-option>
            <el-option label="窗口评价" value="window"></el-option>
          </el-select>
        </el-col>
        <el-col :span="12" :xs="24">
          <el-select
            v-model="filterForm.rating"
            placeholder="评分筛选"
            clearable
            @change="handleFilterChange">
            <el-option label="全部评分" value=""></el-option>
            <el-option label="5星好评" :value="5"></el-option>
            <el-option label="4星以上" :value="4"></el-option>
            <el-option label="3星以上" :value="3"></el-option>
            <el-option label="差评(1-2星)" :value="2"></el-option>
          </el-select>
        </el-col>
      </el-row>
    </div>

    <!-- 评价列表 -->
    <div class="reviews-content" v-loading="loading">
      <div v-if="reviews.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无评价记录">
          <el-button type="primary" @click="goToOrders">去下单</el-button>
        </el-empty>
      </div>

      <div v-else class="reviews-list">
        <div
          v-for="review in reviews"
          :key="review.id"
          class="review-item"
          @click="viewReviewDetail(review)">
          
          <!-- 评价头部 -->
          <div class="review-header">
            <div class="review-info">
              <div class="review-target">
                <span class="target-type">{{ getReviewTypeLabel(review.type) }}</span>
                <span class="target-name">{{ getTargetName(review) }}</span>
              </div>
              <div class="review-time">{{ formatTime(review.created_at) }}</div>
            </div>
            <div class="review-rating">
              <el-rate
                v-model="review.rating"
                disabled
                show-score
                text-color="#ff9900"
                size="small">
              </el-rate>
            </div>
          </div>

          <!-- 评价内容 -->
          <div class="review-content">
            <p class="content-text">{{ review.content }}</p>
            
            <!-- 评价标签 -->
            <div class="review-tags" v-if="review.tagList && review.tagList.length > 0">
              <el-tag
                v-for="tag in review.tagList.slice(0, 3)"
                :key="tag"
                type="success"
                size="small"
                class="tag-item">
                {{ tag }}
              </el-tag>
              <span v-if="review.tagList.length > 3" class="more-tags">
                +{{ review.tagList.length - 3 }}
              </span>
            </div>

            <!-- 评价图片 -->
            <div class="review-images" v-if="review.imageList && review.imageList.length > 0">
              <el-image
                v-for="(image, index) in review.imageList.slice(0, 3)"
                :key="index"
                :src="image"
                class="review-image"
                fit="cover"
                @click.stop="previewImages(review.imageList, index)">
              </el-image>
              <div v-if="review.imageList.length > 3" class="more-images">
                +{{ review.imageList.length - 3 }}
              </div>
            </div>
          </div>

          <!-- 商家回复 -->
          <div class="merchant-reply" v-if="review.merchant_reply">
            <div class="reply-label">商家回复：</div>
            <div class="reply-content">{{ review.merchant_reply }}</div>
            <div class="reply-time">{{ formatTime(review.merchant_reply_time) }}</div>
          </div>

          <!-- 操作按钮 -->
          <div class="review-actions">
            <el-button
              size="small"
              type="primary"
              link
              @click.stop="editReview(review)">
              编辑
            </el-button>
            <el-button
              size="small"
              type="danger"
              link
              @click.stop="deleteReview(review)">
              删除
            </el-button>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange">
        </el-pagination>
      </div>
    </div>

    <!-- 评价详情弹窗 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="评价详情"
      width="90%"
      :max-width="600"
      class="review-detail-dialog">
      <div v-if="selectedReview" class="review-detail">
        <!-- 详情内容与OrderDetail中的查看评价弹窗相同 -->
        <div class="review-header">
          <div class="rating-info">
            <span class="overall-rating">总评分：</span>
            <el-rate 
              v-model="selectedReview.rating" 
              disabled 
              show-score 
              text-color="#ff9900">
            </el-rate>
          </div>
          <div class="review-time">{{ formatTime(selectedReview.created_at) }}</div>
        </div>
        
        <div class="detail-ratings" v-if="hasDetailRatings(selectedReview)">
          <div class="rating-item">
            <span>口味：</span>
            <el-rate v-model="selectedReview.taste_rating" disabled size="small"></el-rate>
          </div>
          <div class="rating-item">
            <span>服务：</span>
            <el-rate v-model="selectedReview.service_rating" disabled size="small"></el-rate>
          </div>
          <div class="rating-item">
            <span>速度：</span>
            <el-rate v-model="selectedReview.speed_rating" disabled size="small"></el-rate>
          </div>
        </div>

        <div class="review-content">
          <h4>评价内容</h4>
          <p>{{ selectedReview.content }}</p>
        </div>

        <div class="review-tags" v-if="selectedReview.tagList && selectedReview.tagList.length > 0">
          <h4>评价标签</h4>
          <div class="tags">
            <el-tag v-for="tag in selectedReview.tagList" :key="tag" type="success" size="small">
              {{ tag }}
            </el-tag>
          </div>
        </div>

        <div class="review-images" v-if="selectedReview.imageList && selectedReview.imageList.length > 0">
          <h4>评价图片</h4>
          <div class="images">
            <el-image
              v-for="(image, index) in selectedReview.imageList"
              :key="index"
              :src="image"
              :preview-src-list="selectedReview.imageList"
              :initial-index="index"
              class="review-image"
              fit="cover">
            </el-image>
          </div>
        </div>

        <div class="merchant-reply" v-if="selectedReview.merchant_reply">
          <h4>商家回复</h4>
          <div class="reply-content">{{ selectedReview.merchant_reply }}</div>
          <div class="reply-time">{{ formatTime(selectedReview.merchant_reply_time) }}</div>
        </div>
      </div>
    </el-dialog>

    <!-- 编辑评价弹窗 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑评价"
      width="90%"
      :max-width="600"
      class="edit-review-dialog">
      <ReviewForm
        v-if="editDialogVisible && selectedReview"
        :order-id="selectedReview.order_id"
        :user-id="getCurrentUserId()"
        :restaurant-id="selectedReview.restaurant_id"
        :window-id="selectedReview.window_id"
        :initial-data="selectedReview"
        @success="handleEditSuccess"
        @cancel="editDialogVisible = false" />
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElImageViewer } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getMyReviews, deleteMyReview } from '@/api/review'
import { getUserInfo } from '@/utils/auth'
import ReviewForm from '@/components/ReviewForm.vue'

export default {
  name: 'MyReviews',
  components: {
    ArrowLeft,
    ReviewForm
  },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const reviews = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const detailDialogVisible = ref(false)
    const editDialogVisible = ref(false)
    const selectedReview = ref(null)

    // 筛选表单
    const filterForm = reactive({
      type: '',
      rating: ''
    })

    // 获取当前用户ID
    const getCurrentUserId = () => {
      const userInfo = getUserInfo()
      return userInfo?.id || null
    }

    // 获取我的评价列表
    const fetchMyReviews = async () => {
      loading.value = true
      try {
        const userId = getCurrentUserId()
        if (!userId) {
          ElMessage.error('请先登录')
          return
        }

        const params = {
          userId: userId,
          type: filterForm.type || undefined,
          rating: filterForm.rating || undefined,
          page: currentPage.value,
          size: pageSize.value
        }

        const response = await getMyReviews(params)
        if (response.code === 200) {
          reviews.value = response.data.list || []
          total.value = response.data.total || 0
        } else {
          ElMessage.error(response.message || '获取评价列表失败')
        }
      } catch (error) {
        console.error('获取评价列表失败:', error)
        ElMessage.error('获取评价列表失败')
      } finally {
        loading.value = false
      }
    }

    // 获取评价类型标签
    const getReviewTypeLabel = (type) => {
      const labels = {
        order: '订单评价',
        dish: '菜品评价',
        window: '窗口评价',
        canteen: '餐厅评价'
      }
      return labels[type] || '未知类型'
    }

    // 获取评价目标名称
    const getTargetName = (review) => {
      switch (review.type) {
        case 'order':
          return review.order_no || '订单'
        case 'dish':
          return review.dish_name || '菜品'
        case 'window':
          return review.window_name || '窗口'
        case 'canteen':
          return review.restaurant_name || '餐厅'
        default:
          return '未知'
      }
    }

    // 格式化时间
    const formatTime = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleString('zh-CN')
    }

    // 判断是否有详细评分
    const hasDetailRatings = (review) => {
      return review.taste_rating || review.service_rating || review.speed_rating
    }

    // 查看评价详情
    const viewReviewDetail = (review) => {
      selectedReview.value = review
      detailDialogVisible.value = true
    }

    // 编辑评价
    const editReview = (review) => {
      selectedReview.value = review
      editDialogVisible.value = true
    }

    // 删除评价
    const deleteReview = async (review) => {
      try {
        await ElMessageBox.confirm('确定要删除这条评价吗？', '确认删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        const userId = getCurrentUserId()
        const response = await deleteMyReview(review.id, userId)
        
        if (response.code === 200) {
          ElMessage.success('删除成功')
          fetchMyReviews()
        } else {
          ElMessage.error(response.message || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除评价失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    // 预览图片
    const previewImages = (images, index) => {
      ElImageViewer({
        urlList: images,
        initialIndex: index
      })
    }

    // 处理编辑成功
    const handleEditSuccess = () => {
      editDialogVisible.value = false
      ElMessage.success('评价修改成功')
      fetchMyReviews()
    }

    // 筛选条件变化
    const handleFilterChange = () => {
      currentPage.value = 1
      fetchMyReviews()
    }

    // 分页大小变化
    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
      fetchMyReviews()
    }

    // 当前页变化
    const handleCurrentChange = (page) => {
      currentPage.value = page
      fetchMyReviews()
    }

    // 返回上一页
    const goBack = () => {
      router.back()
    }

    // 去下单
    const goToOrders = () => {
      router.push('/student/home')
    }

    onMounted(() => {
      fetchMyReviews()
    })

    return {
      loading,
      reviews,
      total,
      currentPage,
      pageSize,
      filterForm,
      detailDialogVisible,
      editDialogVisible,
      selectedReview,
      getCurrentUserId,
      getReviewTypeLabel,
      getTargetName,
      formatTime,
      hasDetailRatings,
      viewReviewDetail,
      editReview,
      deleteReview,
      previewImages,
      handleEditSuccess,
      handleFilterChange,
      handleSizeChange,
      handleCurrentChange,
      goBack,
      goToOrders
    }
  }
}
</script>

<style scoped>
.my-reviews {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.back-button {
  margin-bottom: 16px;
}

.custom-back-btn {
  padding: 8px 0;
  color: #666;
  font-size: 16px;
}

.back-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.back-icon {
  font-size: 18px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.filter-section {
  margin-bottom: 24px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.reviews-content {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  min-height: 400px;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 300px;
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.review-item {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafafa;
}

.review-item:hover {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.1);
  transform: translateY(-2px);
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.review-info {
  flex: 1;
}

.review-target {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.target-type {
  padding: 2px 8px;
  background: #e1f3d8;
  color: #67c23a;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.target-name {
  font-weight: 500;
  color: #333;
}

.review-time {
  font-size: 12px;
  color: #999;
}

.review-rating {
  margin-left: 16px;
}

.review-content {
  margin-bottom: 16px;
}

.content-text {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  text-overflow: ellipsis;
}

.review-tags {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.tag-item {
  margin: 0;
}

.more-tags {
  font-size: 12px;
  color: #999;
}

.review-images {
  display: flex;
  gap: 8px;
  align-items: center;
}

.review-image {
  width: 60px;
  height: 60px;
  border-radius: 6px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.review-image:hover {
  transform: scale(1.05);
}

.more-images {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 60px;
  height: 60px;
  background: #f5f7fa;
  border-radius: 6px;
  font-size: 12px;
  color: #999;
}

.merchant-reply {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  border-left: 3px solid #409eff;
  margin-bottom: 12px;
}

.reply-label {
  font-size: 12px;
  color: #409eff;
  font-weight: 500;
  margin-bottom: 4px;
}

.reply-content {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
  margin-bottom: 4px;
}

.reply-time {
  font-size: 11px;
  color: #999;
}

.review-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

/* 评价详情样式 */
.review-detail {
  padding: 20px;
}

.review-detail .review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.rating-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.overall-rating {
  font-weight: 500;
  color: #333;
}

.detail-ratings {
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.detail-ratings .rating-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.detail-ratings .rating-item:last-child {
  margin-bottom: 0;
}

.detail-ratings .rating-item span {
  width: 40px;
  font-size: 14px;
  color: #666;
}

.review-detail .review-content {
  margin-bottom: 20px;
}

.review-detail .review-content h4 {
  font-size: 16px;
  color: #333;
  margin: 0 0 10px 0;
}

.review-detail .review-content p {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0;
  white-space: pre-wrap;
}

.review-detail .review-tags {
  margin-bottom: 20px;
}

.review-detail .review-tags h4 {
  font-size: 16px;
  color: #333;
  margin: 0 0 10px 0;
}

.review-detail .review-tags .tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.review-detail .review-images h4 {
  font-size: 16px;
  color: #333;
  margin: 0 0 10px 0;
}

.review-detail .review-images .images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.review-detail .review-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.review-detail .review-image:hover {
  transform: scale(1.05);
}

.review-detail .merchant-reply {
  margin-bottom: 20px;
}

.review-detail .merchant-reply h4 {
  font-size: 16px;
  color: #333;
  margin: 0 0 10px 0;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .my-reviews {
    padding: 16px;
  }

  .page-title {
    font-size: 20px;
  }

  .filter-section {
    padding: 16px;
  }

  .reviews-content {
    padding: 16px;
  }

  .review-item {
    padding: 16px;
  }

  .review-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .review-rating {
    margin-left: 0;
  }

  .review-target {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }

  .review-images {
    flex-wrap: wrap;
  }

  .review-image,
  .more-images {
    width: 50px;
    height: 50px;
  }

  .review-actions {
    justify-content: flex-start;
  }

  .review-detail {
    padding: 16px;
  }

  .review-detail .review-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .rating-info {
    flex-direction: column;
    align-items: flex-start;
  }

  .overall-rating {
    margin-bottom: 8px;
  }

  .detail-ratings .rating-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .detail-ratings .rating-item span {
    width: 100%;
  }
}
</style> 