<template>
  <div class="suggestion-manager">
    <!-- 筛选工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button-group>
          <el-button 
            :type="statusFilter === '' ? 'primary' : 'default'"
            @click="statusFilter = ''; handleFilter()">
            全部
          </el-button>
          <el-button 
            :type="statusFilter === 'pending' ? 'primary' : 'default'"
            @click="statusFilter = 'pending'; handleFilter()">
            待处理
          </el-button>
          <el-button 
            :type="statusFilter === 'processing' ? 'primary' : 'default'"
            @click="statusFilter = 'processing'; handleFilter()">
            处理中
          </el-button>
          <el-button 
            :type="statusFilter === 'resolved' ? 'primary' : 'default'"
            @click="statusFilter = 'resolved'; handleFilter()">
            已解决
          </el-button>
        </el-button-group>
      </div>
      
      <div class="toolbar-right">
        <el-select
          v-model="filterType"
          placeholder="建议类型"
          clearable
          @change="handleFilter"
          style="width: 150px; margin-right: 12px;">
          <el-option label="全部类型" value=""></el-option>
          <el-option label="服务建议" value="service"></el-option>
          <el-option label="菜品建议" value="food"></el-option>
          <el-option label="环境建议" value="environment"></el-option>
          <el-option label="设施建议" value="facility"></el-option>
          <el-option label="其他建议" value="other"></el-option>
        </el-select>
        
        <el-select
          v-model="filterPriority"
          placeholder="优先级"
          clearable
          @change="handleFilter"
          style="width: 120px; margin-right: 12px;">
          <el-option label="全部优先级" value=""></el-option>
          <el-option label="高优先级" :value="3"></el-option>
          <el-option label="中优先级" :value="2"></el-option>
          <el-option label="低优先级" :value="1"></el-option>
        </el-select>
        
        <el-input
          v-model="searchKeyword"
          placeholder="搜索建议内容"
          clearable
          @input="handleSearch"
          style="width: 250px;">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 建议列表 -->
    <div class="suggestion-list">
      <el-table
        v-loading="loading"
        :data="suggestions"
        stripe
        @row-click="viewDetail">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        
        <el-table-column label="用户信息" width="120">
          <template #default="{ row }">
            <div class="user-info">
              <div class="username">{{ row.username || '匿名用户' }}</div>
              <div class="user-type">{{ getUserTypeText(row.user_type) }}</div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="title" label="建议标题" min-width="200">
          <template #default="{ row }">
            <div class="suggestion-title">
              <span class="title-text">{{ row.title }}</span>
              <div class="suggestion-meta">
                <el-tag size="small" :type="getTypeTag(row.type)">
                  {{ getTypeText(row.type) }}
                </el-tag>
                <el-tag size="small" :type="getPriorityTag(row.priority)" style="margin-left: 4px;">
                  {{ getPriorityText(row.priority) }}
                </el-tag>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="建议内容" min-width="300">
          <template #default="{ row }">
            <div class="suggestion-content">
              <p class="content-preview">{{ getContentPreview(row.content) }}</p>
              <div v-if="row.images && row.images.length" class="image-indicator">
                <el-icon><Picture /></el-icon>
                <span>{{ row.images.length }}张图片</span>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="restaurant_name" label="关联餐厅" width="120">
          <template #default="{ row }">
            <span>{{ row.restaurant_name || '通用建议' }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="created_at" label="提交时间" width="180"></el-table-column>
        
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'pending'"
              type="primary"
              size="small"
              @click.stop="updateSuggestionStatus(row, 'processing')">
              开始处理
            </el-button>
            <el-button
              type="success"
              size="small"
              @click.stop="openReplyDialog(row)">
              回复
            </el-button>
            <el-button
              type="info"
              size="small"
              @click.stop="viewDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange">
        </el-pagination>
      </div>
    </div>

    <!-- 建议详情对话框 -->
    <el-dialog
      v-model="detailDialog.visible"
      title="建议详情"
      width="800px"
      :before-close="closeDetailDialog">
      <div v-if="detailDialog.suggestion" class="suggestion-detail">
        <!-- 基本信息 -->
        <div class="detail-section">
          <h3>基本信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <label>建议标题：</label>
              <span>{{ detailDialog.suggestion.title }}</span>
            </div>
            <div class="info-item">
              <label>建议类型：</label>
              <el-tag :type="getTypeTag(detailDialog.suggestion.type)">
                {{ getTypeText(detailDialog.suggestion.type) }}
              </el-tag>
            </div>
            <div class="info-item">
              <label>优先级：</label>
              <el-tag :type="getPriorityTag(detailDialog.suggestion.priority)">
                {{ getPriorityText(detailDialog.suggestion.priority) }}
              </el-tag>
            </div>
            <div class="info-item">
              <label>当前状态：</label>
              <el-tag :type="getStatusTag(detailDialog.suggestion.status)">
                {{ getStatusText(detailDialog.suggestion.status) }}
              </el-tag>
            </div>
            <div class="info-item">
              <label>用户：</label>
              <span>{{ detailDialog.suggestion.username || '匿名用户' }}</span>
            </div>
            <div class="info-item">
              <label>联系方式：</label>
              <span>{{ detailDialog.suggestion.contact_info || '未提供' }}</span>
            </div>
            <div class="info-item">
              <label>关联餐厅：</label>
              <span>{{ detailDialog.suggestion.restaurant_name || '通用建议' }}</span>
            </div>
            <div class="info-item">
              <label>提交时间：</label>
              <span>{{ detailDialog.suggestion.created_at }}</span>
            </div>
          </div>
        </div>

        <!-- 建议内容 -->
        <div class="detail-section">
          <h3>建议内容</h3>
          <div class="content-display">
            <p>{{ detailDialog.suggestion.content }}</p>
          </div>
        </div>

        <!-- 图片附件 -->
        <div v-if="detailDialog.suggestion.images && detailDialog.suggestion.images.length" class="detail-section">
          <h3>图片附件</h3>
          <div class="image-gallery">
            <el-image
              v-for="(image, index) in detailDialog.suggestion.images"
              :key="index"
              :src="image"
              fit="cover"
              class="detail-image"
              :preview-src-list="detailDialog.suggestion.images"
              :initial-index="index">
            </el-image>
          </div>
        </div>

        <!-- 管理员回复 -->
        <div v-if="detailDialog.suggestion.admin_reply" class="detail-section">
          <h3>管理员回复</h3>
          <div class="reply-content">
            <p>{{ detailDialog.suggestion.admin_reply }}</p>
            <div class="reply-meta">
              <span>回复人：{{ detailDialog.suggestion.replied_by_name || '管理员' }}</span>
              <span>回复时间：{{ detailDialog.suggestion.replied_at }}</span>
            </div>
          </div>
        </div>

        <!-- 状态操作 -->
        <div class="detail-section">
          <h3>状态操作</h3>
          <div class="status-actions">
            <el-button
              v-if="detailDialog.suggestion.status === 'pending'"
              type="primary"
              @click="updateSuggestionStatus(detailDialog.suggestion, 'processing')">
              开始处理
            </el-button>
            <el-button
              v-if="detailDialog.suggestion.status === 'processing'"
              type="success"
              @click="updateSuggestionStatus(detailDialog.suggestion, 'resolved')">
              标记为已解决
            </el-button>
            <el-button
              v-if="detailDialog.suggestion.status !== 'rejected'"
              type="danger"
              @click="updateSuggestionStatus(detailDialog.suggestion, 'rejected')">
              拒绝建议
            </el-button>
            <el-button
              type="warning"
              @click="openReplyDialog(detailDialog.suggestion)">
              回复建议
            </el-button>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 回复对话框 -->
    <el-dialog
      v-model="replyDialog.visible"
      title="回复建议"
      width="600px">
      <div v-if="replyDialog.suggestion" class="reply-dialog-content">
        <!-- 原建议信息 -->
        <div class="original-suggestion">
          <h4>原建议内容</h4>
          <div class="suggestion-info">
            <p><strong>标题：</strong>{{ replyDialog.suggestion.title }}</p>
            <p><strong>内容：</strong>{{ replyDialog.suggestion.content }}</p>
            <p><strong>提交人：</strong>{{ replyDialog.suggestion.username || '匿名用户' }}</p>
          </div>
        </div>

        <!-- 回复表单 -->
        <el-form :model="replyForm" :rules="replyRules" ref="replyFormRef" label-width="80px">
          <el-form-item label="回复内容" prop="content">
            <el-input
              v-model="replyForm.content"
              type="textarea"
              :rows="6"
              placeholder="请输入回复内容..."
              maxlength="1000"
              show-word-limit>
            </el-input>
          </el-form-item>
          
          <el-form-item label="处理状态" prop="status">
            <el-select v-model="replyForm.status" placeholder="选择处理状态">
              <el-option label="处理中" value="processing"></el-option>
              <el-option label="已解决" value="resolved"></el-option>
              <el-option label="已拒绝" value="rejected"></el-option>
            </el-select>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="replyDialog.visible = false">取消</el-button>
          <el-button
            type="primary"
            :loading="replySubmitting"
            @click="submitReply">
            发送回复
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, RefreshLeft, Plus, Document, Check, Close } from '@element-plus/icons-vue'
import { suggestionAPI } from '@/api/review'

// 响应式数据
const loading = ref(false)
const suggestions = ref([])
const searchKeyword = ref('')
const statusFilter = ref('')
const filterType = ref('')
const filterPriority = ref('')

// 分页
const pagination = ref({
  page: 1,
  size: 20,
  total: 0
})

// 详情对话框
const detailDialog = ref({
  visible: false,
  suggestion: null
})

// 回复对话框
const replyDialog = ref({
  visible: false,
  suggestion: null
})

const replyForm = ref({
  content: '',
  status: 'processing'
})

const replyRules = {
  content: [
    { required: true, message: '请输入回复内容', trigger: 'blur' },
    { min: 10, max: 1000, message: '回复内容长度在 10 到 1000 个字符', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择处理状态', trigger: 'change' }
  ]
}

const replyFormRef = ref(null)
const replySubmitting = ref(false)

// 方法
const loadSuggestions = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      size: pagination.value.size,
      keyword: searchKeyword.value || undefined,
      status: statusFilter.value || undefined,
      type: filterType.value || undefined,
      priority: filterPriority.value || undefined
    }
    
    const response = await suggestionAPI.getSuggestions(params)
    suggestions.value = response.data.records || []
    pagination.value.total = response.data.total || 0
    
  } catch (error) {
    console.error('加载建议数据失败:', error)
    ElMessage.error('加载建议数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.value.page = 1
  loadSuggestions()
}

const handleFilter = () => {
  pagination.value.page = 1
  loadSuggestions()
}

const handlePageChange = (page) => {
  pagination.value.page = page
  loadSuggestions()
}

const handleSizeChange = (size) => {
  pagination.value.size = size
  pagination.value.page = 1
  loadSuggestions()
}

// 工具方法
const getUserTypeText = (type) => {
  // 如果type为undefined、null或空字符串，设置默认值为'campus'
  const userType = type || 'campus'
  console.log('用户类型值:', type, '→ 处理后:', userType) // 优化调试日志
  
  const typeMap = {
    'campus': '学生',
    'window_staff': '窗口员工', 
    'admin': '管理员'
  }
  return typeMap[userType] || '未知'
}

const getTypeTag = (type) => {
  const tagMap = {
    'service': 'primary',
    'food': 'success',
    'environment': 'warning',
    'facility': 'info',
    'other': 'default'
  }
  return tagMap[type] || 'default'
}

const getTypeText = (type) => {
  const textMap = {
    'service': '服务建议',
    'food': '菜品建议',
    'environment': '环境建议',
    'facility': '设施建议',
    'other': '其他建议'
  }
  return textMap[type] || '未知类型'
}

const getPriorityTag = (priority) => {
  const tagMap = {
    1: 'info',
    2: 'warning',
    3: 'danger'
  }
  return tagMap[priority] || 'info'
}

const getPriorityText = (priority) => {
  const textMap = {
    1: '低优先级',
    2: '中优先级',
    3: '高优先级'
  }
  return textMap[priority] || '未知'
}

const getStatusTag = (status) => {
  const tagMap = {
    'pending': 'warning',
    'processing': 'primary',
    'resolved': 'success',
    'rejected': 'danger'
  }
  return tagMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    'pending': '待处理',
    'processing': '处理中',
    'resolved': '已解决',
    'rejected': '已拒绝'
  }
  return textMap[status] || '未知状态'
}

const getContentPreview = (content) => {
  return content && content.length > 50 ? content.substring(0, 50) + '...' : content
}

// 查看详情
const viewDetail = (suggestion) => {
  detailDialog.value.suggestion = suggestion
  detailDialog.value.visible = true
}

// 关闭详情对话框
const closeDetailDialog = () => {
  detailDialog.value.visible = false
  detailDialog.value.suggestion = null
}

// 打开回复对话框
const openReplyDialog = (suggestion) => {
  replyDialog.value.suggestion = suggestion
  replyDialog.value.visible = true
  replyForm.value.content = ''
  replyForm.value.status = suggestion.status === 'pending' ? 'processing' : suggestion.status
}

// 关闭回复对话框
const closeReplyDialog = () => {
  replyDialog.value.visible = false
  replyForm.value.content = ''
  replyForm.value.status = 'processing'
  replyFormRef.value?.clearValidate()
}

// 提交回复
const submitReply = async () => {
  await replyFormRef.value?.validate()
  
  replySubmitting.value = true
  try {
    await suggestionAPI.replySuggestion(replyDialog.value.suggestion.id, {
      content: replyForm.value.content,
      status: replyForm.value.status
    })
    
    ElMessage.success('回复发送成功')
    closeReplyDialog()
    loadSuggestions()
  } catch (error) {
    console.error('回复发送失败:', error)
    ElMessage.error('回复发送失败')
  } finally {
    replySubmitting.value = false
  }
}

// 更新建议状态
const updateSuggestionStatus = async (suggestion, status) => {
  try {
    let message = ''
    let confirmText = ''
    
    switch (status) {
      case 'processing':
        message = '确定要将此建议标记为处理中吗？'
        confirmText = '标记为处理中'
        break
      case 'resolved':
        message = '确定要将此建议标记为已解决吗？'
        confirmText = '标记为已解决'
        break
      case 'rejected':
        message = '确定要拒绝此建议吗？'
        confirmText = '拒绝建议'
        break
      default:
        return
    }
    
    await ElMessageBox.confirm(message, '确认操作', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await suggestionAPI.updateSuggestionStatus(suggestion.id, status)
    
    ElMessage.success('状态更新成功')
    loadSuggestions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('状态更新失败:', error)
      ElMessage.error('状态更新失败')
    }
  }
}

// 清空筛选条件
const clearFilters = () => {
  searchKeyword.value = ''
  statusFilter.value = ''
  filterType.value = ''
  filterPriority.value = ''
  pagination.value.page = 1
  loadSuggestions()
}

// 刷新数据
const refreshData = () => {
  loadSuggestions()
}

// 生命周期
onMounted(() => {
  loadSuggestions()
})

// 暴露方法给父组件
defineExpose({
  refreshData
})
</script>

<style scoped>
.suggestion-manager {
  background: white;
  border-radius: 8px;
  overflow: hidden;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: #fafbfc;
  border-bottom: 1px solid #ebeef5;
}

.toolbar-right {
  display: flex;
  align-items: center;
}

.suggestion-list {
  padding: 24px;
}

.user-info .username {
  font-weight: 500;
  color: #2c3e50;
}

.user-info .user-type {
  font-size: 12px;
  color: #95a5a6;
  margin-top: 2px;
}

.suggestion-title {
  max-width: 200px;
}

.title-text {
  font-weight: 500;
  color: #2c3e50;
  display: block;
  margin-bottom: 6px;
}

.suggestion-meta {
  display: flex;
  gap: 4px;
}

.suggestion-content {
  max-width: 300px;
}

.content-preview {
  margin: 0 0 6px 0;
  line-height: 1.4;
  color: #2c3e50;
}

.image-indicator {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.suggestion-detail {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f2f5;
}

.detail-section:last-child {
  border-bottom: none;
}

.detail-section h3 {
  margin: 0 0 16px 0;
  color: #2c3e50;
  font-size: 16px;
  font-weight: 600;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-item label {
  font-weight: 500;
  color: #606266;
  min-width: 80px;
}

.content-display {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 6px;
  line-height: 1.6;
}

.image-gallery {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 12px;
}

.detail-image {
  width: 100%;
  height: 120px;
  border-radius: 6px;
  cursor: pointer;
}

.reply-content {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 6px;
}

.reply-meta {
  margin-top: 12px;
  font-size: 12px;
  color: #909399;
  display: flex;
  gap: 16px;
}

.status-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.reply-dialog-content {
  max-height: 60vh;
  overflow-y: auto;
}

.original-suggestion {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.original-suggestion h4 {
  margin: 0 0 12px 0;
  color: #2c3e50;
}

.suggestion-info p {
  margin: 8px 0;
  line-height: 1.5;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
    gap: 16px;
  }
  
  .toolbar-left,
  .toolbar-right {
    width: 100%;
  }
  
  .toolbar-right {
    flex-direction: column;
    gap: 8px;
  }
  
  .toolbar-right .el-input,
  .toolbar-right .el-select {
    width: 100% !important;
  }
  
  .suggestion-list {
    padding: 16px;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .status-actions {
    flex-direction: column;
  }
}
</style> 