<template>
  <div class="post-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">帖子管理</h1>
      <p class="page-description">管理和审核社区帖子内容</p>
    </div>

    <!-- 搜索和筛选 -->
    <el-card class="filter-card" shadow="hover">
      <el-form :model="queryParams" :inline="true" label-width="80px">
        <el-form-item label="关键词">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索标题或内容"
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
        
        <el-form-item label="发布状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="已发布" value="published" />
            <el-option label="草稿" value="draft" />
            <el-option label="已删除" value="deleted" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="分类">
          <el-select v-model="queryParams.categoryId" placeholder="全部分类" clearable style="width: 150px">
            <el-option label="美食分享" :value="1" />
            <el-option label="菜品推荐" :value="2" />
            <el-option label="用餐体验" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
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
        
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="post-title">
              <el-tag v-if="row.is_top" type="danger" size="small" style="margin-right: 5px">置顶</el-tag>
              <el-tag v-if="row.is_essence" type="warning" size="small" style="margin-right: 5px">精华</el-tag>
              <span @click="viewPostDetail(row)" class="title-link">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="author_name" label="作者" width="120" align="center" />
        
        <el-table-column prop="category_name" label="分类" width="100" align="center" />
        
        <el-table-column prop="view_count" label="浏览" width="80" align="center" />
        <el-table-column prop="like_count" label="点赞" width="80" align="center" />
        <el-table-column prop="comment_count" label="评论" width="80" align="center" />
        
        <el-table-column prop="audit_status" label="审核状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getAuditStatusColor(row.audit_status)">
              {{ getAuditStatusText(row.audit_status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="发布状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="created_at" label="创建时间" width="160" align="center" />
        
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="info" @click="viewPostDetail(row)">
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
                  <el-dropdown-item command="top">
                    <el-icon><Top /></el-icon>
                    {{ row.is_top ? '取消置顶' : '设为置顶' }}
                  </el-dropdown-item>
                  <el-dropdown-item command="essence">
                    <el-icon><Star /></el-icon>
                    {{ row.is_essence ? '取消精华' : '设为精华' }}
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

    <!-- 帖子详情对话框 -->
    <el-dialog v-model="detailVisible" title="帖子详情" width="80%" top="5vh">
      <div v-if="currentPost" class="post-detail">
        <div class="post-meta">
          <h2>{{ currentPost.title }}</h2>
          <div class="meta-info">
            <span>作者：{{ currentPost.author_name }}</span>
            <span>分类：{{ currentPost.category_name }}</span>
            <span>创建时间：{{ currentPost.created_at }}</span>
            <span>浏览：{{ currentPost.view_count }}</span>
            <span>点赞：{{ currentPost.like_count }}</span>
            <span>评论：{{ currentPost.comment_count }}</span>
          </div>
        </div>
        
        <div class="post-content">
          <h3>内容</h3>
          <div v-html="currentPost.content"></div>
        </div>
        
        <div class="post-images" v-if="currentPost.images">
          <h3>图片</h3>
          <el-image
            v-for="(image, index) in getImages(currentPost.images)"
            :key="index"
            :src="image"
            style="width: 150px; height: 150px; margin: 5px"
            fit="cover"
            :preview-src-list="getImages(currentPost.images)"
          />
        </div>
        
        <div class="audit-info" v-if="currentPost.audit_status !== 'pending'">
          <h3>审核信息</h3>
          <p>审核状态：{{ getAuditStatusText(currentPost.audit_status) }}</p>
          <p v-if="currentPost.audit_reason">审核原因：{{ currentPost.audit_reason }}</p>
          <p v-if="currentPost.audited_by_name">审核人：{{ currentPost.audited_by_name }}</p>
          <p v-if="currentPost.audited_at">审核时间：{{ currentPost.audited_at }}</p>
        </div>
      </div>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog v-model="auditVisible" title="帖子审核" width="500px">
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
          <p>已选择 {{ multipleSelection.length }} 个帖子</p>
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
  Operation,
  Top,
  Star
} from '@element-plus/icons-vue'
import { communityAPI } from '@/api'

// 数据定义
const loading = ref(false)
const tableData = ref([])
const multipleSelection = ref([])
const detailVisible = ref(false)
const auditVisible = ref(false)
const batchAuditVisible = ref(false)
const currentPost = ref(null)
const currentAuditPost = ref(null)
const dateRange = ref([])

// 查询参数
const queryParams = reactive({
  keyword: '',
  auditStatus: '',
  status: '',
  categoryId: null,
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
    
    console.log('🔄 开始获取帖子数据...')
    const response = await communityAPI.getPostsPage(params)
    console.log('📡 帖子管理API响应:', response)
    
    if (response && response.code === 200) {
      console.log('✅ 帖子数据获取成功')
      tableData.value = response.data.records || []
      pagination.total = response.data.total || 0
      console.log('📊 帖子列表数据:', tableData.value)
      console.log('📊 总数据量:', pagination.total)
    } else {
      console.log('❌ 帖子数据获取失败，响应代码:', response?.code)
    }
  } catch (error) {
    console.error('❌ 获取帖子数据失败:', error)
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
    categoryId: null,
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

// 查看帖子详情
const viewPostDetail = async (row) => {
  try {
    const response = await communityAPI.getPostDetail(row.id)
    if (response && response.code === 200) {
      currentPost.value = response.data
      detailVisible.value = true
    }
  } catch (error) {
    console.error('获取帖子详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 处理操作
const handleAction = (command, row) => {
  switch (command) {
    case 'audit':
      showAuditDialog(row)
      break
    case 'top':
      handleSetTop(row)
      break
    case 'essence':
      handleSetEssence(row)
      break
    case 'delete':
      handleDelete(row)
      break
  }
}

// 显示审核对话框
const showAuditDialog = (row) => {
  currentAuditPost.value = row
  auditForm.auditStatus = 'approved'
  auditForm.auditReason = ''
  auditVisible.value = true
}

// 确认审核
const confirmAudit = async () => {
  try {
    loading.value = true
    await communityAPI.auditPost(
      currentAuditPost.value.id,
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

// 设置置顶
const handleSetTop = async (row) => {
  try {
    const isTop = !row.is_top
    await communityAPI.setPostTop(row.id, isTop, adminId.value)
    ElMessage.success(isTop ? '设置置顶成功' : '取消置顶成功')
    fetchData()
  } catch (error) {
    console.error('设置置顶失败:', error)
    ElMessage.error('操作失败')
  }
}

// 设置精华
const handleSetEssence = async (row) => {
  try {
    const isEssence = !row.is_essence
    await communityAPI.setPostEssence(row.id, isEssence, adminId.value)
    ElMessage.success(isEssence ? '设置精华成功' : '取消精华成功')
    fetchData()
  } catch (error) {
    console.error('设置精华失败:', error)
    ElMessage.error('操作失败')
  }
}

// 删除帖子
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除帖子"${row.title}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await communityAPI.deletePost(row.id, adminId.value, '管理员删除')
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
    const postIds = multipleSelection.value.map(item => item.id)
    await communityAPI.batchAuditPosts(
      postIds,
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
    await ElMessageBox.confirm(`确定要删除选中的 ${multipleSelection.value.length} 个帖子吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    for (const post of multipleSelection.value) {
      await communityAPI.deletePost(post.id, adminId.value, '批量删除')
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
    draft: 'info',
    deleted: 'danger'
  }
  return colors[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    published: '已发布',
    draft: '草稿',
    deleted: '已删除'
  }
  return texts[status] || '未知'
}

const getImages = (imagesStr) => {
  if (!imagesStr) return []
  try {
    return JSON.parse(imagesStr)
  } catch {
    return []
  }
}

// 生命周期
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.post-management {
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

.post-title {
  display: flex;
  align-items: center;
}

.title-link {
  color: #409eff;
  cursor: pointer;
  text-decoration: none;
}

.title-link:hover {
  text-decoration: underline;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.post-detail .post-meta h2 {
  color: #2c3e50;
  margin-bottom: 15px;
}

.post-detail .meta-info {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  margin-bottom: 20px;
  color: #7f8c8d;
  font-size: 0.9rem;
}

.post-detail .post-content,
.post-detail .post-images,
.post-detail .audit-info {
  margin-bottom: 20px;
}

.post-detail h3 {
  color: #2c3e50;
  margin-bottom: 10px;
  border-bottom: 2px solid #409eff;
  padding-bottom: 5px;
}

@media (max-width: 768px) {
  .post-management {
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
  
  .post-detail .meta-info {
    flex-direction: column;
    gap: 5px;
  }
}
</style> 