<template>
  <div class="report-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">举报管理</h1>
      <p class="page-description">处理和管理用户举报内容</p>
    </div>

    <!-- 搜索和筛选 -->
    <el-card class="filter-card" shadow="hover">
      <el-form :model="queryParams" :inline="true" label-width="80px">
        <el-form-item label="关键词">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索举报原因或描述"
            style="width: 200px"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        
        <el-form-item label="处理状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="待处理" value="pending" />
            <el-option label="处理中" value="processing" />
            <el-option label="已解决" value="resolved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="举报类型">
          <el-select v-model="queryParams.reportType" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="垃圾信息" value="spam" />
            <el-option label="不当内容" value="inappropriate" />
            <el-option label="恶意攻击" value="harassment" />
            <el-option label="虚假信息" value="fake" />
            <el-option label="侵权内容" value="copyright" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="目标类型">
          <el-select v-model="queryParams.targetType" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="帖子" value="post" />
            <el-option label="评论" value="comment" />
            <el-option label="用户" value="user" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="举报人ID">
          <el-input
            v-model="queryParams.reporterId"
            placeholder="输入举报人ID"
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
            @click="handleBatchProcess('resolved')"
          >
            <el-icon><Check /></el-icon>
            批量处理完成
          </el-button>
          <el-button
            type="warning"
            :disabled="!multipleSelection.length"
            @click="handleBatchProcess('rejected')"
          >
            <el-icon><Close /></el-icon>
            批量拒绝
          </el-button>
          <el-button
            type="info"
            :disabled="!multipleSelection.length"
            @click="handleBatchProcess('processing')"
          >
            <el-icon><Clock /></el-icon>
            批量标记处理中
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
        
        <el-table-column prop="reporter_name" label="举报人" width="120" align="center" />
        
        <el-table-column prop="target_type" label="目标类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTargetTypeColor(row.target_type)" size="small">
              {{ getTargetTypeText(row.target_type) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="target_title" label="目标内容" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span @click="viewTargetDetail(row)" class="target-link">
              {{ row.target_title || row.target_content || '无标题内容' }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column prop="report_type" label="举报类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getReportTypeColor(row.report_type)" size="small">
              {{ getReportTypeText(row.report_type) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="reason" label="举报原因" min-width="150" show-overflow-tooltip />
        
        <el-table-column prop="status" label="处理状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="handler_name" label="处理人" width="120" align="center" />
        
        <el-table-column prop="created_at" label="举报时间" width="160" align="center" />
        
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="info" @click="viewReportDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            
            <el-dropdown @command="(command) => handleAction(command, row)">
              <el-button size="small" type="primary" :disabled="row.status === 'resolved'">
                操作 <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="process" v-if="row.status === 'pending'">
                    <el-icon><EditPen /></el-icon>
                    处理
                  </el-dropdown-item>
                  <el-dropdown-item command="resolve" v-if="row.status !== 'resolved'">
                    <el-icon><Check /></el-icon>
                    标记已解决
                  </el-dropdown-item>
                  <el-dropdown-item command="reject" v-if="row.status !== 'rejected'">
                    <el-icon><Close /></el-icon>
                    拒绝处理
                  </el-dropdown-item>
                  <el-dropdown-item 
                    command="deleteContent" 
                    v-if="(row.target_type === 'post' || row.target_type === 'comment') && row.status !== 'resolved'"
                    divided
                  >
                    <el-icon><Delete /></el-icon>
                    删除{{ row.target_type === 'post' ? '帖子' : '评论' }}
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

    <!-- 举报详情对话框 -->
    <el-dialog v-model="detailVisible" title="举报详情" width="75%" top="5vh">
      <div v-if="currentReport" class="report-detail">
        <div class="report-meta">
          <h3>举报信息</h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="meta-info">
                <p><strong>举报ID：</strong>{{ currentReport.id }}</p>
                <p><strong>举报人：</strong>{{ currentReport.reporter_name }}</p>
                <p><strong>目标类型：</strong>{{ getTargetTypeText(currentReport.target_type) }}</p>
                <p><strong>举报类型：</strong>{{ getReportTypeText(currentReport.report_type) }}</p>
                <p><strong>举报时间：</strong>{{ currentReport.created_at }}</p>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="meta-info">
                <p><strong>处理状态：</strong>{{ getStatusText(currentReport.status) }}</p>
                <p><strong>处理人：</strong>{{ currentReport.handler_name || '暂无' }}</p>
                <p><strong>处理时间：</strong>{{ currentReport.handle_time || '暂无' }}</p>
                <p><strong>最后更新：</strong>{{ currentReport.updated_at }}</p>
              </div>
            </el-col>
          </el-row>
        </div>
        
        <div class="report-content">
          <h3>举报详情</h3>
          <div class="content-section">
            <h4>举报原因</h4>
            <p class="reason-text">{{ currentReport.reason || '无具体原因' }}</p>
          </div>
          
          <div class="content-section" v-if="currentReport.description">
            <h4>详细描述</h4>
            <p class="description-text">{{ currentReport.description }}</p>
          </div>
        </div>
        
        <div class="target-content">
          <h3>被举报内容</h3>
          <div class="target-info">
            <p><strong>内容标题：</strong>{{ currentReport.target_title || '无标题' }}</p>
            <p><strong>内容摘要：</strong>{{ currentReport.target_content || '无内容' }}</p>
          </div>
        </div>
        
        <div class="evidence-section" v-if="currentReport.evidence_urls">
          <h3>举报证据</h3>
          <div class="evidence-images">
            <el-image
              v-for="(image, index) in getEvidenceImages(currentReport.evidence_urls)"
              :key="index"
              :src="image"
              style="width: 150px; height: 150px; margin: 5px"
              fit="cover"
              :preview-src-list="getEvidenceImages(currentReport.evidence_urls)"
            />
          </div>
        </div>
        
        <div class="handle-result" v-if="currentReport.handle_result">
          <h3>处理结果</h3>
          <div class="result-content">
            <p>{{ currentReport.handle_result }}</p>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 处理举报对话框 -->
    <el-dialog v-model="processVisible" title="处理举报" width="600px">
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="处理状态">
          <el-radio-group v-model="processForm.status">
            <el-radio value="processing">处理中</el-radio>
            <el-radio value="resolved">已解决</el-radio>
            <el-radio value="rejected">拒绝处理</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="处理结果" required>
          <el-input
            v-model="processForm.handleResult"
            type="textarea"
            :rows="4"
            placeholder="请详细说明处理结果和采取的措施..."
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmProcess" :loading="loading">确认处理</el-button>
      </template>
    </el-dialog>

    <!-- 批量处理对话框 -->
    <el-dialog v-model="batchProcessVisible" title="批量处理" width="600px">
      <el-form :model="batchProcessForm" label-width="100px">
        <el-form-item label="选择项目">
          <p>已选择 {{ multipleSelection.length }} 个举报</p>
        </el-form-item>
        
        <el-form-item label="处理状态">
          <el-radio-group v-model="batchProcessForm.status">
            <el-radio value="processing">批量标记处理中</el-radio>
            <el-radio value="resolved">批量标记已解决</el-radio>
            <el-radio value="rejected">批量拒绝处理</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="处理结果" required>
          <el-input
            v-model="batchProcessForm.handleResult"
            type="textarea"
            :rows="4"
            placeholder="请说明批量处理的结果..."
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="batchProcessVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBatchProcess" :loading="loading">确认处理</el-button>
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
  Clock,
  View,
  ArrowDown,
  EditPen,
  Delete
} from '@element-plus/icons-vue'
import { communityAPI } from '@/api'

// 数据定义
const loading = ref(false)
const tableData = ref([])
const multipleSelection = ref([])
const detailVisible = ref(false)
const processVisible = ref(false)
const batchProcessVisible = ref(false)
const currentReport = ref(null)
const currentProcessReport = ref(null)
const dateRange = ref([])

// 查询参数
const queryParams = reactive({
  keyword: '',
  status: '',
  reportType: '',
  targetType: '',
  reporterId: null,
  startTime: '',
  endTime: ''
})

// 分页参数
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 处理表单
const processForm = reactive({
  status: 'resolved',
  handleResult: ''
})

// 批量处理表单
const batchProcessForm = reactive({
  status: 'resolved',
  handleResult: ''
})

// 计算属性
const handlerId = computed(() => {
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
    
    console.log('🔄 开始获取举报数据...')
    const response = await communityAPI.getReportsPage(params)
    console.log('📡 举报管理API响应:', response)
    
    if (response && response.code === 200) {
      console.log('✅ 举报数据获取成功')
      tableData.value = response.data.records || []
      pagination.total = response.data.total || 0
      console.log('📊 举报列表数据:', tableData.value)
      console.log('📊 总数据量:', pagination.total)
    } else {
      console.log('❌ 举报数据获取失败，响应代码:', response?.code)
    }
  } catch (error) {
    console.error('❌ 获取举报数据失败:', error)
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
    status: '',
    reportType: '',
    targetType: '',
    reporterId: null,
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

// 查看举报详情
const viewReportDetail = async (row) => {
  try {
    const response = await communityAPI.getReportDetail(row.id)
    if (response.data && response.data.success) {
      currentReport.value = response.data.data
      detailVisible.value = true
    }
  } catch (error) {
    console.error('获取举报详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 查看目标内容详情
const viewTargetDetail = (row) => {
  ElMessage.info(`查看${getTargetTypeText(row.target_type)}详情 ID: ${row.target_id}`)
}

// 处理操作
const handleAction = (command, row) => {
  switch (command) {
    case 'process':
      showProcessDialog(row)
      break
    case 'resolve':
      quickProcess(row, 'resolved')
      break
    case 'reject':
      quickProcess(row, 'rejected')
      break
    case 'deleteContent':
      handleDeleteContent(row)
      break
  }
}

// 显示处理对话框
const showProcessDialog = (row) => {
  currentProcessReport.value = row
  processForm.status = 'resolved'
  processForm.handleResult = ''
  processVisible.value = true
}

// 快速处理
const quickProcess = async (row, status) => {
  const statusText = getStatusText(status)
  try {
    await ElMessageBox.confirm(`确定要将此举报标记为"${statusText}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const result = status === 'resolved' ? '已处理完成' : '拒绝处理此举报'
    await communityAPI.handleReport(row.id, status, result, handlerId.value)
    ElMessage.success('处理成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('处理失败:', error)
      ElMessage.error('处理失败')
    }
  }
}

// 确认处理
const confirmProcess = async () => {
  if (!processForm.handleResult.trim()) {
    ElMessage.warning('请填写处理结果')
    return
  }
  
  try {
    loading.value = true
    await communityAPI.handleReport(
      currentProcessReport.value.id,
      processForm.status,
      processForm.handleResult,
      handlerId.value
    )
    ElMessage.success('处理成功')
    processVisible.value = false
    fetchData()
  } catch (error) {
    console.error('处理失败:', error)
    ElMessage.error('处理失败')
  } finally {
    loading.value = false
  }
}

// 批量处理
const handleBatchProcess = (status) => {
  batchProcessForm.status = status
  batchProcessForm.handleResult = ''
  batchProcessVisible.value = true
}

// 确认批量处理
const confirmBatchProcess = async () => {
  if (!batchProcessForm.handleResult.trim()) {
    ElMessage.warning('请填写处理结果')
    return
  }
  
  try {
    loading.value = true
    const reportIds = multipleSelection.value.map(item => item.id)
    await communityAPI.batchHandleReports(
      reportIds,
      batchProcessForm.status,
      batchProcessForm.handleResult,
      handlerId.value
    )
    ElMessage.success('批量处理成功')
    batchProcessVisible.value = false
    fetchData()
  } catch (error) {
    console.error('批量处理失败:', error)
    ElMessage.error('批量处理失败')
  } finally {
    loading.value = false
  }
}

// 删除被举报内容
const handleDeleteContent = async (row) => {
  const contentType = row.target_type === 'post' ? '帖子' : '评论'
  const contentTitle = row.target_content || row.target_title || `ID: ${row.target_id}`
  
  try {
    await ElMessageBox.confirm(
      `确定要删除被举报的${contentType}吗？\n\n内容：${contentTitle}\n\n删除后将无法恢复，同时该举报将自动标记为已解决。`,
      `删除${contentType}`,
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: false
      }
    )
    
    loading.value = true
    
    // 根据目标类型调用相应的删除API
    if (row.target_type === 'post') {
      await communityAPI.deletePost(row.target_id, handlerId.value, `因举报删除：${row.reason}`)
    } else if (row.target_type === 'comment') {
      await communityAPI.deleteComment(row.target_id, handlerId.value, `因举报删除：${row.reason}`)
    }
    
    // 删除成功后，自动将举报标记为已解决
    await communityAPI.handleReport(
      row.id,
      'resolved',
      `已删除被举报的${contentType}`,
      handlerId.value
    )
    
    ElMessage.success(`${contentType}删除成功，举报已标记为已解决`)
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`删除${contentType}失败:`, error)
      ElMessage.error(`删除${contentType}失败`)
    }
  } finally {
    loading.value = false
  }
}

// 工具方法
const getStatusColor = (status) => {
  const colors = {
    pending: 'warning',
    processing: 'info',
    resolved: 'success',
    rejected: 'danger'
  }
  return colors[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    pending: '待处理',
    processing: '处理中',
    resolved: '已解决',
    rejected: '已拒绝'
  }
  return texts[status] || '未知'
}

const getTargetTypeColor = (type) => {
  const colors = {
    post: 'primary',
    comment: 'success',
    user: 'warning'
  }
  return colors[type] || 'info'
}

const getTargetTypeText = (type) => {
  const texts = {
    post: '帖子',
    comment: '评论',
    user: '用户'
  }
  return texts[type] || '未知'
}

const getReportTypeColor = (type) => {
  const colors = {
    spam: 'warning',
    inappropriate: 'danger',
    harassment: 'danger',
    fake: 'warning',
    copyright: 'info',
    other: ''
  }
  return colors[type] || ''
}

const getReportTypeText = (type) => {
  const texts = {
    spam: '垃圾信息',
    inappropriate: '不当内容',
    harassment: '恶意攻击',
    fake: '虚假信息',
    copyright: '侵权内容',
    other: '其他'
  }
  return texts[type] || '未知'
}

const getEvidenceImages = (evidenceStr) => {
  if (!evidenceStr) return []
  try {
    return JSON.parse(evidenceStr)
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
.report-management {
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

.target-link {
  color: #409eff;
  cursor: pointer;
  text-decoration: none;
}

.target-link:hover {
  text-decoration: underline;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* 详情页面样式 */
.report-detail h3 {
  color: #2c3e50;
  margin-bottom: 15px;
  border-bottom: 2px solid #409eff;
  padding-bottom: 5px;
}

.report-detail h4 {
  color: #409eff;
  margin: 15px 0 10px 0;
  font-size: 1rem;
}

.report-detail .meta-info p {
  margin: 8px 0;
  color: #2c3e50;
}

.content-section {
  margin-bottom: 20px;
}

.reason-text,
.description-text {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #409eff;
  margin: 10px 0;
  line-height: 1.6;
}

.target-info {
  background: #fdf6ec;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #e6a23c;
  margin-bottom: 20px;
}

.target-info p {
  margin: 8px 0;
  color: #606266;
}

.evidence-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.result-content {
  background: #f0f9ff;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #67c23a;
  margin-bottom: 20px;
}

.result-content p {
  margin: 0;
  color: #2c3e50;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .report-management {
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
  
  .evidence-images {
    justify-content: center;
  }
}
</style> 