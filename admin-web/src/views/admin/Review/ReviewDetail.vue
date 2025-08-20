<template>
  <div class="review-detail">
    <div class="detail-content">
      <!-- 用户信息 -->
      <div class="user-section">
        <h3>用户信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <label>用户名：</label>
            <span>{{ processedReview.username || '匿名用户' }}</span>
          </div>
          <div class="info-item">
            <label>用户类型：</label>
            <el-tag :type="getUserTypeTag(processedReview.user_type)">
              {{ getUserTypeText(processedReview.user_type) }}
            </el-tag>
          </div>
          <div class="info-item">
            <label>是否匿名：</label>
            <el-tag :type="processedReview.is_anonymous ? 'warning' : 'success'">
              {{ processedReview.is_anonymous ? '匿名' : '实名' }}
            </el-tag>
          </div>
        </div>
      </div>

      <!-- 评价信息 -->
      <div class="review-section">
        <h3>评价信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <label>餐厅：</label>
            <span>{{ processedReview.restaurant_name }}</span>
          </div>
          <div class="info-item">
            <label>窗口：</label>
            <span>{{ processedReview.window_name }}</span>
          </div>
          <div class="info-item">
            <label>评价类型：</label>
            <el-tag>{{ getReviewTypeText(processedReview.type) }}</el-tag>
          </div>
          <div class="info-item">
            <label>订单ID：</label>
            <span>{{ processedReview.order_id || '无关联订单' }}</span>
          </div>
        </div>
      </div>

      <!-- 评分信息 -->
      <div class="rating-section">
        <h3>评分信息</h3>
        <div class="rating-grid">
          <div class="rating-item">
            <label>总评分：</label>
            <el-rate
              :model-value="processedReview.rating"
              disabled
              allow-half
              :colors="['#FF9500', '#FF9500', '#FF9500']">
            </el-rate>
            <span class="stat-number">{{ processedReview.rating }}</span>
          </div>
          <div class="rating-item" v-if="processedReview.taste_rating">
            <label>口味评分：</label>
            <el-rate
              :model-value="processedReview.taste_rating"
              disabled
              allow-half
              :colors="['#FF9500', '#FF9500', '#FF9500']">
            </el-rate>
            <span class="stat-number">{{ processedReview.taste_rating }}</span>
          </div>
          <div class="rating-item" v-if="processedReview.service_rating">
            <label>服务评分：</label>
            <el-rate
              :model-value="processedReview.service_rating"
              disabled
              allow-half
              :colors="['#FF9500', '#FF9500', '#FF9500']">
            </el-rate>
            <span class="stat-number">{{ processedReview.service_rating }}</span>
          </div>
          <div class="rating-item" v-if="processedReview.speed_rating">
            <label>速度评分：</label>
            <el-rate
              :model-value="processedReview.speed_rating"
              disabled
              allow-half
              :colors="['#FF9500', '#FF9500', '#FF9500']">
            </el-rate>
            <span class="stat-number">{{ processedReview.speed_rating }}</span>
          </div>
          <div class="rating-item" v-if="processedReview.environment_rating">
            <label>环境评分：</label>
            <el-rate
              :model-value="processedReview.environment_rating"
              disabled
              allow-half
              :colors="['#FF9500', '#FF9500', '#FF9500']">
            </el-rate>
            <span class="stat-number">{{ processedReview.environment_rating }}</span>
          </div>
        </div>
      </div>

      <!-- 评价内容 -->
      <div class="content-section">
        <h3>评价内容</h3>
        <div class="review-content">
          <p class="content-text">{{ processedReview.content }}</p>
          
          <!-- 评价图片 -->
          <div v-if="processedReview.images && processedReview.images.length" class="image-gallery">
            <h4>评价图片</h4>
            <el-image
              v-for="(image, index) in processedReview.images"
              :key="index"
              :src="image"
              :preview-src-list="processedReview.images"
              fit="cover"
              class="review-image">
            </el-image>
          </div>
          
          <!-- 评价标签 -->
          <div v-if="processedReview.tags && processedReview.tags.length" class="review-tags">
            <h4>评价标签</h4>
            <div class="tags-container">
              <el-tag
                v-for="tag in processedReview.tags"
                :key="tag"
                type="info"
                class="review-tag">
                {{ tag }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>

      <!-- 统计信息 -->
      <div class="stats-section">
        <h3>统计信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <label>点赞数：</label>
            <span class="stat-number">{{ processedReview.like_count || 0 }}</span>
          </div>
          <div class="info-item">
            <label>回复数：</label>
            <span class="stat-number">{{ processedReview.reply_count || 0 }}</span>
          </div>
          <div class="info-item">
            <label>状态：</label>
            <el-tag :type="getStatusType(processedReview.status)">
              {{ getStatusText(processedReview.status) }}
            </el-tag>
          </div>
          <div class="info-item">
            <label>创建时间：</label>
            <span>{{ processedReview.created_at }}</span>
          </div>
          <div class="info-item">
            <label>更新时间：</label>
            <span>{{ processedReview.updated_at }}</span>
          </div>
        </div>
      </div>

      <!-- 回复历史 -->
      <div v-if="replies && replies.length" class="replies-section">
        <h3>回复历史</h3>
        <div class="replies-list">
          <div
            v-for="reply in replies"
            :key="reply.id"
            class="reply-item">
            <div class="reply-header">
              <div class="replier-info">
                <span class="replier-name">{{ reply.replier_name }}</span>
                <el-tag size="small" :type="getReplyTypeTag(reply.replier_type)">
                  {{ getReplyTypeText(reply.replier_type) }}
                </el-tag>
              </div>
              <span class="reply-time">{{ reply.created_at }}</span>
            </div>
            <div class="reply-content">{{ reply.content }}</div>
          </div>
        </div>
      </div>

      <!-- 操作历史 -->
      <div v-if="operations && operations.length" class="operations-section">
        <h3>操作历史</h3>
        <el-timeline>
          <el-timeline-item
            v-for="operation in operations"
            :key="operation.id"
            :timestamp="operation.created_at"
            placement="top">
            <div class="operation-item">
              <div class="operation-title">
                <strong>{{ operation.action_text }}</strong>
                <el-tag size="small" type="info">{{ operation.operator_name }}</el-tag>
              </div>
              <div v-if="operation.remark" class="operation-remark">
                {{ operation.remark }}
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="action-buttons">
      <el-button
        type="primary"
        @click="openReplyDialog">
        <el-icon><ChatDotRound /></el-icon>
        管理员回复
      </el-button>
      <el-button
        v-if="processedReview.status === 'normal'"
        type="warning"
        @click="hideReview">
        <el-icon><Hide /></el-icon>
        隐藏评价
      </el-button>
      <el-button
        v-if="processedReview.status === 'hidden'"
        type="success"
        @click="showReview">
        <el-icon><View /></el-icon>
        显示评价
      </el-button>
      <el-button
        type="primary"
        @click="exportDetail">
        <el-icon><Download /></el-icon>
        导出详情
      </el-button>
    </div>

    <!-- 回复对话框 -->
    <el-dialog
      v-model="replyDialogVisible"
      title="管理员回复"
      width="600px"
      :before-close="() => { replyDialogVisible = false; replyForm.content = '' }">
      
      <div class="reply-dialog-content">
        <!-- 原评价信息 -->
        <div class="original-review">
          <h4>原评价</h4>
          <div class="review-info">
            <p><strong>用户：</strong>{{ processedReview.username || '匿名用户' }}</p>
            <p><strong>评分：</strong>{{ processedReview.rating }} 分</p>
            <p><strong>内容：</strong>{{ processedReview.content }}</p>
          </div>
        </div>

        <!-- 回复表单 -->
        <el-form
          ref="replyFormRef"
          :model="replyForm"
          :rules="replyRules"
          label-width="80px">
          <el-form-item label="回复内容" prop="content">
            <el-input
              v-model="replyForm.content"
              type="textarea"
              :rows="4"
              placeholder="请输入回复内容..."
              maxlength="500"
              show-word-limit />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="replyDialogVisible = false">取消</el-button>
          <el-button
            type="primary"
            :loading="replySubmitting"
            @click="submitReply">
            发送回复
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, Hide, View, Download } from '@element-plus/icons-vue'
import { reviewAPI } from '@/api/review'

// Props
const props = defineProps({
  review: {
    type: Object,
    required: true
  }
})

// Emits
const emit = defineEmits(['refresh'])

// 响应式数据
const replies = ref([])
const operations = ref([])
const replyDialogVisible = ref(false)
const replySubmitting = ref(false)

const replyForm = ref({
  content: ''
})

const replyRules = {
  content: [
    { required: true, message: '请输入回复内容', trigger: 'blur' },
    { min: 1, max: 500, message: '回复内容长度在 1 到 500 个字符', trigger: 'blur' }
  ]
}

const replyFormRef = ref(null)

// 计算属性：处理review数据，确保JSON字段被正确解析
const processedReview = computed(() => {
  const review = { ...props.review }
  
  // 处理标签数据
  if (review.tags) {
    try {
      if (typeof review.tags === 'string') {
        review.tags = JSON.parse(review.tags)
      }
      if (!Array.isArray(review.tags)) {
        review.tags = []
      }
    } catch (error) {
      console.warn('解析评价标签失败:', error, 'tags:', review.tags)
      review.tags = []
    }
  } else {
    review.tags = []
  }
  
  // 处理图片数据
  if (review.images) {
    try {
      if (typeof review.images === 'string') {
        review.images = JSON.parse(review.images)
      }
      if (!Array.isArray(review.images)) {
        review.images = []
      }
    } catch (error) {
      console.warn('解析评价图片失败:', error, 'images:', review.images)
      review.images = []
    }
  } else {
    review.images = []
  }
  
  return review
})

// 工具方法
const getUserTypeTag = (type) => {
  const tagMap = {
    'campus': 'primary',
    'window_staff': 'success',
    'admin': 'warning'
  }
  return tagMap[type] || 'info'
}

const getUserTypeText = (type) => {
  const typeMap = {
    'campus': '学生',
    'window_staff': '窗口员工',
    'admin': '管理员'
  }
  return typeMap[type] || '未知'
}

const getReviewTypeTag = (type) => {
  const tagMap = {
    'dish': 'success',
    'window': 'primary',
    'canteen': 'warning',
    'order': 'info'
  }
  return tagMap[type] || 'info'
}

const getReviewTypeText = (type) => {
  const typeMap = {
    'dish': '菜品评价',
    'window': '窗口评价',
    'canteen': '食堂评价',
    'order': '订单评价'
  }
  return typeMap[type] || '未知类型'
}

const getStatusType = (status) => {
  const typeMap = {
    'normal': 'success',
    'hidden': 'warning',
    'deleted': 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    'normal': '正常',
    'hidden': '已隐藏',
    'deleted': '已删除'
  }
  return textMap[status] || '未知'
}

const getReplyTypeTag = (type) => {
  const tagMap = {
    'admin': 'warning',
    'window_staff': 'success',
    'campus': 'primary',
    'system': 'info'
  }
  return tagMap[type] || 'primary'
}

const getReplyTypeText = (type) => {
  const textMap = {
    'admin': '管理员',
    'window_staff': '窗口员工',
    'campus': '学生用户',
    'system': '系统'
  }
  return textMap[type] || '未知'
}

// 加载回复历史
const loadReplies = async () => {
  try {
    const response = await reviewAPI.getReviewDetail(processedReview.value.id)
    replies.value = response.data.replies || []
  } catch (error) {
    console.error('加载回复历史失败:', error)
  }
}

// 加载操作历史
const loadOperations = async () => {
  try {
    const response = await reviewAPI.getReviewOperations(processedReview.value.id)
    operations.value = response.data || []
  } catch (error) {
    console.error('加载操作历史失败:', error)
  }
}

// 打开回复对话框
const openReplyDialog = () => {
  replyDialogVisible.value = true
}

// 提交回复
const submitReply = async () => {
  await replyFormRef.value?.validate()
  
  replySubmitting.value = true
  try {
    await reviewAPI.replyReview(processedReview.value.id, {
      content: replyForm.value.content
    })
    
    ElMessage.success('回复发送成功')
    replyDialogVisible.value = false
    replyForm.value.content = ''
    
    // 刷新数据
    await loadReplies()
    await loadOperations()
    emit('refresh')
  } catch (error) {
    console.error('回复发送失败:', error)
    ElMessage.error('回复发送失败')
  } finally {
    replySubmitting.value = false
  }
}

// 隐藏评价
const hideReview = async () => {
  try {
    await ElMessageBox.confirm('确定要隐藏这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await reviewAPI.updateReviewStatus(processedReview.value.id, 'hidden')
    
    ElMessage.success('评价已隐藏')
    emit('refresh')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('隐藏评价失败:', error)
      ElMessage.error('隐藏评价失败')
    }
  }
}

// 显示评价
const showReview = async () => {
  try {
    await reviewAPI.updateReviewStatus(processedReview.value.id, 'normal')
    
    ElMessage.success('评价已显示')
    emit('refresh')
  } catch (error) {
    console.error('显示评价失败:', error)
    ElMessage.error('显示评价失败')
  }
}

// 导出详情
const exportDetail = async () => {
  try {
    const blob = await reviewAPI.exportReviews({ 
      review_ids: [processedReview.value.id],
      include_details: true 
    })
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `评价详情_${processedReview.value.id}_${new Date().toISOString().split('T')[0]}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 生命周期
onMounted(() => {
  loadReplies()
  loadOperations()
})
</script>

<style scoped>
.review-detail {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-content {
  padding: 20px 0;
}

.user-section,
.review-section,
.rating-section,
.content-section,
.stats-section,
.replies-section,
.operations-section {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f2f5;
}

.user-section:last-child,
.review-section:last-child,
.rating-section:last-child,
.content-section:last-child,
.stats-section:last-child,
.replies-section:last-child,
.operations-section:last-child {
  border-bottom: none;
}

h3 {
  margin: 0 0 16px 0;
  color: #2c3e50;
  font-size: 18px;
  font-weight: 600;
}

h4 {
  margin: 12px 0 8px 0;
  color: #34495e;
  font-size: 14px;
  font-weight: 500;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
}

.rating-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.info-item,
.rating-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-item label,
.rating-item label {
  font-weight: 500;
  color: #606266;
  min-width: 80px;
}

.stat-number {
  font-weight: 600;
  color: #409EFF;
}

.review-content {
  background: #fafbfc;
  padding: 16px;
  border-radius: 8px;
}

.content-text {
  margin: 0 0 16px 0;
  line-height: 1.6;
  color: #2c3e50;
  font-size: 14px;
}

.image-gallery {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 12px;
  margin-top: 8px;
}

.review-image {
  width: 100%;
  height: 120px;
  border-radius: 6px;
  cursor: pointer;
  transition: transform 0.2s ease;
}

.review-image:hover {
  transform: scale(1.02);
}

.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.review-tag {
  font-size: 12px;
}

.replies-list {
  space-y: 12px;
}

.reply-item {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 12px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.replier-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.replier-name {
  font-weight: 500;
  color: #2c3e50;
}

.reply-time {
  font-size: 12px;
  color: #909399;
}

.reply-content {
  line-height: 1.5;
  color: #2c3e50;
}

.operation-item {
  background: white;
  padding: 12px;
  border-radius: 6px;
  border-left: 3px solid #409EFF;
}

.operation-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.operation-remark {
  font-size: 12px;
  color: #7f8c8d;
  margin-top: 4px;
}

.action-buttons {
  display: flex;
  gap: 12px;
  justify-content: center;
  padding: 20px 0;
  border-top: 1px solid #f0f2f5;
  margin-top: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .rating-grid {
    grid-template-columns: 1fr;
  }
  
  .image-gallery {
    grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
  }
  
  .review-image {
    height: 80px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .reply-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
}
</style> 