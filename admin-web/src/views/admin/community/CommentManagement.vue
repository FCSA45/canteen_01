<template>
  <div class="comment-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">评论管理</h1>
      <p class="page-description">管理和审核社区评论内容</p>
    </div>

    <!-- 搜索和筛选 -->
    <el-card class="filter-card" shadow="hover">
      <el-form :model="queryParams" :inline="true" label-width="80px">
        <el-form-item label="关键词">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索评论内容"
            style="width: 200px"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        
        <el-form-item label="审核状态">
          <el-select v-model="queryParams.auditStatus" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="评论状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="正常" value="published" />
            <el-option label="已删除" value="deleted" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="帖子ID">
          <el-input
            v-model="queryParams.postId"
            placeholder="输入帖子ID"
            style="width: 120px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="用户ID">
          <el-input
            v-model="queryParams.userId"
            placeholder="输入用户ID"
            style="width: 120px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="创建时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :loading="loading">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 工具栏 -->
    <el-card class="toolbar-card" shadow="hover">
      <div class="toolbar">
        <div class="left-actions">
          <el-button
            type="success"
            :disabled="!multipleSelection.length"
            @click="handleBatchAudit('approved')"
          >
            <el-icon><Check /></el-icon>
            批量通过
          </el-button>
          <el-button
            type="warning"
            :disabled="!multipleSelection.length"
            @click="handleBatchAudit('rejected')"
          >
            <el-icon><Close /></el-icon>
            批量拒绝
          </el-button>
          <el-button
            type="danger"
            :disabled="!multipleSelection.length"
            @click="handleBatchDelete"
          >
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </div>
        
        <div class="right-actions">
          <el-button @click="fetchData" :loading="loading">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="hover">
      <el-table
        v-loading="loading"
        :data="tableData"
        @selection-change="handleSelectionChange"
        style="width: 100%"
        stripe
        border
      >
        <el-table-column type="selection" width="55" align="center" />
        
        <el-table-column prop="id" label="ID" width="80" align="center" />
        
        <el-table-column prop="content" label="评论内容" min-width="250" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="comment-content">
              <span @click="viewCommentDetail(row)" class="content-link">
                {{ row.content || '暂无内容' }}
              </span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="user_name" label="评论者" width="120" align="center" />
        
        <el-table-column prop="post_title" label="所属帖子" width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="post-title-link" @click="viewPostDetail(row.post_id)">
              {{ row.post_title || '未知帖子' }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column prop="parent_id" label="回复类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.parent_id ? 'info' : 'primary'" size="small">
              {{ row.parent_id ? '回复' : '评论' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="like_count" label="点赞数" width="80" align="center" />
        
        <el-table-column prop="audit_status" label="审核状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getAuditStatusColor(row.audit_status)">
              {{ getAuditStatusText(row.audit_status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="评论状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="created_at" label="创建时间" width="160" align="center" />
        
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="info" @click="viewCommentDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            
            <el-dropdown @command="(command) => handleAction(command, row)">
              <el-button size="small" type="primary">
                操作 <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="audit" v-if="row.audit_status === 'pending'">
                    <el-icon><Operation /></el-icon>
                    审核
                  </el-dropdown-item>
                  <el-dropdown-item command="delete" divided>
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :small="false"
          :disabled="loading"
          :background="true"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <!-- 评论详情对话框 -->
    <el-dialog v-model="detailVisible" title="评论详情" width="70%" top="5vh">
      <div v-if="currentComment" class="comment-detail">
        <div class="comment-meta">
          <h3>评论信息</h3>
          <div class="meta-info">
            <p><strong>评论ID：</strong>{{ currentComment.id }}</p>
            <p><strong>评论者：</strong>{{ currentComment.user_name }}</p>
            <p><strong>所属帖子：</strong>{{ currentComment.post_title }}</p>
            <p><strong>评论类型：</strong>{{ currentComment.parent_id ? '回复评论' : '直接评论' }}</p>
            <p><strong>点赞数：</strong>{{ currentComment.like_count || 0 }}</p>
            <p><strong>创建时间：</strong>{{ currentComment.created_at }}</p>
          </div>
        </div>
        
        <div class="comment-content-detail">
          <h3>评论内容</h3>
          <div class="content-text">{{ currentComment.content || '暂无内容' }}</div>
        </div>
        
        <div class="parent-comment" v-if="currentComment.parent_content">
          <h3>回复的评论</h3>
          <div class="parent-content">
            <p><strong>原评论者：</strong>{{ currentComment.parent_user_name }}</p>
            <p><strong>原评论内容：</strong>{{ currentComment.parent_content }}</p>
          </div>
        </div>
        
        <div class="audit-info" v-if="currentComment.audit_status !== 'pending'">
          <h3>审核信息</h3>
          <p><strong>审核状态：</strong>{{ getAuditStatusText(currentComment.audit_status) }}</p>
          <p v-if="currentComment.audit_reason"><strong>审核原因：</strong>{{ currentComment.audit_reason }}</p>
          <p v-if="currentComment.audited_by_name"><strong>审核人：</strong>{{ currentComment.audited_by_name }}</p>
          <p v-if="currentComment.audited_at"><strong>审核时间：</strong>{{ currentComment.audited_at }}</p>
        </div>
      </div>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog v-model="auditVisible" title="评论审核" width="500px">
      <el-form :model="auditForm" label-width="80px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.auditStatus">
            <el-radio value="approved">通过</el-radio>
            <el-radio value="rejected">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="审核原因" v-if="auditForm.auditStatus === 'rejected'">
          <el-input
            v-model="auditForm.auditReason"
            type="textarea"
            :rows="3"
            placeholder="请输入拒绝原因..."
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAudit" :loading="loading">确认</el-button>
      </template>
    </el-dialog>

    <!-- 批量审核对话框 -->
    <el-dialog v-model="batchAuditVisible" title="批量审核" width="500px">
      <el-form :model="batchAuditForm" label-width="80px">
        <el-form-item label="选择项目">
          <p>已选择 {{ multipleSelection.length }} 个评论</p>
        </el-form-item>
        
        <el-form-item label="审核结果">
          <el-radio-group v-model="batchAuditForm.auditStatus">
            <el-radio value="approved">批量通过</el-radio>
            <el-radio value="rejected">批量拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="审核原因" v-if="batchAuditForm.auditStatus === 'rejected'">
          <el-input
            v-model="batchAuditForm.auditReason"
            type="textarea"
            :rows="3"
            placeholder="请输入拒绝原因..."
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="batchAuditVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBatchAudit" :loading="loading">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Refresh,
  Check,
  Close,
  Delete,
  View,
  ArrowDown,
  Operation
} from '@element-plus/icons-vue'
import { communityAPI } from '@/api'

// 数据定义
const loading = ref(false)
const tableData = ref([])
const multipleSelection = ref([])
const detailVisible = ref(false)
const auditVisible = ref(false)
const batchAuditVisible = ref(false)
const currentComment = ref(null)
const currentAuditComment = ref(null)
const dateRange = ref([])

// 查询参数
const queryParams = reactive({
  keyword: '',
  auditStatus: '',
  status: '',
  postId: null,
  userId: null,
  startTime: '',
  endTime: ''
})

// 分页参数
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 审核表单
const auditForm = reactive({
  auditStatus: 'approved',
  auditReason: ''
})

// 批量审核表单
const batchAuditForm = reactive({
  auditStatus: 'approved',
  auditReason: ''
})

// 计算属性
const adminId = computed(() => {
  // 获取当前管理员ID，这里暂时使用固定值
  return 1
})

// 获取数据
const fetchData = async () => {
  try {
    loading.value = true
    
    // 处理日期范围
    if (dateRange.value && dateRange.value.length === 2) {
      queryParams.startTime = dateRange.value[0]
      queryParams.endTime = dateRange.value[1]
    } else {
      queryParams.startTime = ''
      queryParams.endTime = ''
    }
    
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...queryParams
    }
    
    console.log('🔄 开始获取评论数据...')
    const response = await communityAPI.getCommentsPage(params)
    console.log('📡 评论管理API响应:', response)
    
    if (response && response.code === 200) {
      console.log('✅ 评论数据获取成功')
      tableData.value = response.data.records || []
      pagination.total = response.data.total || 0
      console.log('📊 评论列表数据:', tableData.value)
      console.log('📊 总数据量:', pagination.total)
    } else {
      console.log('❌ 评论数据获取失败，响应代码:', response?.code)
    }
  } catch (error) {
    console.error('❌ 获取评论数据失败:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

// 重置
const handleReset = () => {
  Object.assign(queryParams, {
    keyword: '',
    auditStatus: '',
    status: '',
    postId: null,
    userId: null,
    startTime: '',
    endTime: ''
  })
  dateRange.value = []
  handleSearch()
}

// 选择变化
const handleSelectionChange = (selection) => {
  multipleSelection.value = selection
}

// 查看评论详情
const viewCommentDetail = async (row) => {
  try {
    const response = await communityAPI.getCommentDetail(row.id)
    if (response && response.code === 200) {
      currentComment.value = response.data
      detailVisible.value = true
    }
  } catch (error) {
    console.error('获取评论详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 查看帖子详情
const viewPostDetail = (postId) => {
  // 这里可以跳转到帖子详情页面或打开帖子详情对话框
  ElMessage.info(`查看帖子 ID: ${postId}`)
}

// 处理操作
const handleAction = (command, row) => {
  switch (command) {
    case 'audit':
      showAuditDialog(row)
      break
    case 'delete':
      handleDelete(row)
      break
  }
}

// 显示审核对话框
const showAuditDialog = (row) => {
  currentAuditComment.value = row
  auditForm.auditStatus = 'approved'
  auditForm.auditReason = ''
  auditVisible.value = true
}

// 确认审核
const confirmAudit = async () => {
  try {
    loading.value = true
    await communityAPI.auditComment(
      currentAuditComment.value.id,
      auditForm.auditStatus,
      auditForm.auditReason,
      adminId.value
    )
    ElMessage.success('审核成功')
    auditVisible.value = false
    fetchData()
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error('审核失败')
  } finally {
    loading.value = false
  }
}

// 删除评论
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除这条评论吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await communityAPI.deleteComment(row.id, adminId.value, '管理员删除')
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 批量审核
const handleBatchAudit = (status) => {
  batchAuditForm.auditStatus = status
  batchAuditForm.auditReason = ''
  batchAuditVisible.value = true
}

// 确认批量审核
const confirmBatchAudit = async () => {
  try {
    loading.value = true
    const commentIds = multipleSelection.value.map(item => item.id)
    await communityAPI.batchAuditComments(
      commentIds,
      batchAuditForm.auditStatus,
      batchAuditForm.auditReason,
      adminId.value
    )
    ElMessage.success('批量审核成功')
    batchAuditVisible.value = false
    fetchData()
  } catch (error) {
    console.error('批量审核失败:', error)
    ElMessage.error('批量审核失败')
  } finally {
    loading.value = false
  }
}

// 批量删除
const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${multipleSelection.value.length} 个评论吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    for (const comment of multipleSelection.value) {
      await communityAPI.deleteComment(comment.id, adminId.value, '批量删除')
    }
    
    ElMessage.success('批量删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// 工具方法
const getAuditStatusColor = (status) => {
  const colors = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return colors[status] || 'info'
}

const getAuditStatusText = (status) => {
  const texts = {
    pending: '待审核',
    approved: '已通过',
    rejected: '已拒绝'
  }
  return texts[status] || '未知'
}

const getStatusColor = (status) => {
  const colors = {
    published: 'success',
    deleted: 'danger'
  }
  return colors[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    published: '正常',
    deleted: '已删除'
  }
  return texts[status] || '未知'
}

// 生命周期
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.comment-management {
  padding: 20px;
  background: #f5f7fa;
}

.page-header {
  text-align: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 2rem;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 10px;
}

.page-description {
  color: #7f8c8d;
  margin: 0;
}

.filter-card,
.toolbar-card,
.table-card {
  margin-bottom: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.left-actions,
.right-actions {
  display: flex;
  gap: 10px;
}

.comment-content {
  max-width: 250px;
}

.content-link {
  color: #409eff;
  cursor: pointer;
  text-decoration: none;
}

.content-link:hover {
  text-decoration: underline;
}

.post-title-link {
  color: #67c23a;
  cursor: pointer;
  text-decoration: none;
}

.post-title-link:hover {
  text-decoration: underline;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.comment-detail .comment-meta h3,
.comment-detail .comment-content-detail h3,
.comment-detail .parent-comment h3,
.comment-detail .audit-info h3 {
  color: #2c3e50;
  margin-bottom: 15px;
  border-bottom: 2px solid #409eff;
  padding-bottom: 5px;
}

.comment-detail .meta-info p,
.comment-detail .audit-info p {
  margin: 8px 0;
  color: #2c3e50;
}

.comment-detail .content-text {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #409eff;
  margin-bottom: 20px;
  line-height: 1.6;
}

.comment-detail .parent-content {
  background: #fdf6ec;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #e6a23c;
  margin-bottom: 20px;
}

.comment-detail .parent-content p {
  margin: 5px 0;
  color: #606266;
}

@media (max-width: 768px) {
  .comment-management {
    padding: 10px;
  }
  
  .toolbar {
    flex-direction: column;
    gap: 10px;
  }
  
  .left-actions,
  .right-actions {
    width: 100%;
    justify-content: center;
  }
}
</style> 