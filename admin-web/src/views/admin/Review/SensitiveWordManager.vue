<template>
  <div class="sensitive-word-manager">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>
          添加敏感词
        </el-button>
        <el-button type="success" @click="openImportDialog">
          <el-icon><Upload /></el-icon>
          批量导入
        </el-button>
        <el-button 
          type="warning" 
          :disabled="!selectedWords.length"
          @click="batchDelete">
          <el-icon><Delete /></el-icon>
          批量删除
        </el-button>
      </div>
      
      <div class="toolbar-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索敏感词"
          clearable
          @input="handleSearch"
          style="width: 250px; margin-right: 12px;">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        
        <el-select
          v-model="filterType"
          placeholder="选择类型"
          clearable
          @change="handleFilter"
          style="width: 150px; margin-right: 12px;">
          <el-option label="全部类型" value=""></el-option>
          <el-option label="通用" value="general"></el-option>
          <el-option label="脏话" value="profanity"></el-option>
          <el-option label="垃圾信息" value="spam"></el-option>
        </el-select>
        
        <el-select
          v-model="filterStatus"
          placeholder="选择状态"
          clearable
          @change="handleFilter"
          style="width: 120px;">
          <el-option label="全部状态" value=""></el-option>
          <el-option label="启用" :value="1"></el-option>
          <el-option label="禁用" :value="0"></el-option>
        </el-select>
      </div>
    </div>

    <!-- 敏感词列表 -->
    <div class="word-table">
      <el-table
        v-loading="loading"
        :data="sensitiveWords"
        stripe
        @selection-change="handleSelectionChange"
        @sort-change="handleSortChange">
        <el-table-column type="selection" width="50"></el-table-column>
        
        <el-table-column prop="id" label="ID" width="80" sortable="custom"></el-table-column>
        
        <el-table-column prop="word" label="敏感词" min-width="120" sortable="custom">
          <template #default="{ row }">
            <span class="word-text">{{ row.word }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="severity" label="严重程度" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getSeverityTag(row.severity)">
              {{ getSeverityText(row.severity) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="action" label="处理方式" width="100">
          <template #default="{ row }">
            <el-tag :type="getActionTag(row.action)">
              {{ getActionText(row.action) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="replacement" label="替换文本" width="120">
          <template #default="{ row }">
            <span class="replacement-text">{{ row.replacement || '-' }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="toggleStatus(row)">
            </el-switch>
          </template>
        </el-table-column>
        
        <el-table-column prop="created_at" label="创建时间" width="180" sortable="custom"></el-table-column>
        
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="openEditDialog(row)">
              编辑
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="deleteWord(row)">
              删除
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

    <!-- 统计信息 -->
    <div class="stats-panel">
      <el-row :gutter="16">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-number">{{ stats.totalWords || 0 }}</div>
            <div class="stat-label">总敏感词数</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-number">{{ stats.activeWords || 0 }}</div>
            <div class="stat-label">启用中</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-number">{{ stats.highSeverity || 0 }}</div>
            <div class="stat-label">高严重程度</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-number">{{ stats.todayAdded || 0 }}</div>
            <div class="stat-label">今日新增</div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="wordDialog.visible"
      :title="wordDialog.isEdit ? '编辑敏感词' : '添加敏感词'"
      width="500px"
      :before-close="closeWordDialog">
      <el-form
        :model="wordForm"
        :rules="wordRules"
        ref="wordFormRef"
        label-width="100px">
        <el-form-item label="敏感词" prop="word">
          <el-input
            v-model="wordForm.word"
            placeholder="请输入敏感词"
            maxlength="50"
            show-word-limit>
          </el-input>
        </el-form-item>
        
        <el-form-item label="类型" prop="type">
          <el-select v-model="wordForm.type" placeholder="选择类型" style="width: 100%;">
            <el-option label="通用" value="general"></el-option>
            <el-option label="脏话" value="profanity"></el-option>
            <el-option label="垃圾信息" value="spam"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="严重程度" prop="severity">
          <el-radio-group v-model="wordForm.severity">
            <el-radio :value="1">轻微</el-radio>
            <el-radio :value="2">中等</el-radio>
            <el-radio :value="3">严重</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="处理方式" prop="action">
          <el-select v-model="wordForm.action" placeholder="选择处理方式" style="width: 100%;">
            <el-option label="替换" value="replace"></el-option>
            <el-option label="阻止" value="block"></el-option>
            <el-option label="审核" value="review"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item 
          label="替换文本" 
          prop="replacement"
          v-if="wordForm.action === 'replace'">
          <el-input
            v-model="wordForm.replacement"
            placeholder="请输入替换文本"
            maxlength="50">
          </el-input>
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="wordForm.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用">
          </el-switch>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="wordDialog.visible = false">取消</el-button>
          <el-button
            type="primary"
            :loading="wordSubmitting"
            @click="submitWord">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 批量导入对话框 -->
    <el-dialog
      v-model="importDialog.visible"
      title="批量导入敏感词"
      width="600px">
      <div class="import-content">
        <el-alert
          title="导入说明"
          type="info"
          :closable="false"
          style="margin-bottom: 20px;">
          <template #default>
            <ul style="margin: 0; padding-left: 20px;">
              <li>支持文本文件(.txt)和Excel文件(.xlsx)格式</li>
              <li>文本文件每行一个敏感词</li>
              <li>Excel文件第一列为敏感词，第二列为类型(可选)</li>
              <li>最大支持1000个敏感词</li>
            </ul>
          </template>
        </el-alert>
        
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :on-change="handleFileChange"
          :before-remove="handleFileRemove"
          accept=".txt,.xlsx,.xls"
          :limit="1">
          <template #trigger>
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              选择文件
            </el-button>
          </template>
          <template #tip>
            <div class="el-upload__tip">
              只能上传 .txt/.xlsx 文件，且不超过 5MB
            </div>
          </template>
        </el-upload>
        
        <div v-if="importPreview.length" class="preview-section">
          <h4>预览前10条数据：</h4>
          <el-table :data="importPreview.slice(0, 10)" stripe>
            <el-table-column prop="word" label="敏感词" width="200"></el-table-column>
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getTypeTag(row.type)">{{ getTypeText(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="severity" label="严重程度" width="100">
              <template #default="{ row }">
                <el-tag :type="getSeverityTag(row.severity)">{{ getSeverityText(row.severity) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="action" label="处理方式">
              <template #default="{ row }">
                <el-tag :type="getActionTag(row.action)">{{ getActionText(row.action) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <p style="margin-top: 10px; color: #909399;">
            共 {{ importPreview.length }} 条数据，显示前10条
          </p>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="importDialog.visible = false">取消</el-button>
          <el-button
            type="primary"
            :disabled="!importPreview.length"
            :loading="importSubmitting"
            @click="submitImport">
            确认导入
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload, Delete, Search } from '@element-plus/icons-vue'
import { sensitiveWordAPI } from '@/api/review'

// 响应式数据
const loading = ref(false)
const sensitiveWords = ref([])
const selectedWords = ref([])
const searchKeyword = ref('')
const filterType = ref('')
const filterStatus = ref('')

// 分页
const pagination = ref({
  page: 1,
  size: 20,
  total: 0
})

// 排序
const sortConfig = ref({
  prop: '',
  order: ''
})

// 统计数据
const stats = ref({
  totalWords: 0,
  activeWords: 0,
  highSeverity: 0,
  todayAdded: 0
})

// 添加/编辑对话框
const wordDialog = ref({
  visible: false,
  isEdit: false
})

const wordForm = ref({
  id: null,
  word: '',
  type: 'general',
  severity: 1,
  action: 'replace',
  replacement: '***',
  status: 1
})

const wordRules = {
  word: [
    { required: true, message: '请输入敏感词', trigger: 'blur' },
    { min: 1, max: 50, message: '敏感词长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ],
  severity: [
    { required: true, message: '请选择严重程度', trigger: 'change' }
  ],
  action: [
    { required: true, message: '请选择处理方式', trigger: 'change' }
  ]
}

const wordFormRef = ref(null)
const wordSubmitting = ref(false)

// 批量导入对话框
const importDialog = ref({
  visible: false
})

const importPreview = ref([])
const importSubmitting = ref(false)
const uploadRef = ref(null)

// 方法
const loadSensitiveWords = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      size: pagination.value.size,
      keyword: searchKeyword.value || undefined,
      type: filterType.value || undefined,
      status: filterStatus.value || undefined,
      sort_field: sortConfig.value.prop || undefined,
      sort_order: sortConfig.value.order || undefined
    }
    
    const response = await sensitiveWordAPI.getSensitiveWords(params)
    sensitiveWords.value = response.data.records || []
    pagination.value.total = response.data.total || 0
    
    // 获取统计数据
    const statsResponse = await sensitiveWordAPI.getSensitiveWords({ stats_only: true })
    stats.value = statsResponse.data.stats || {
      totalWords: 0,
      activeWords: 0,
      highSeverity: 0,
      todayAdded: 0
    }
    
  } catch (error) {
    console.error('加载敏感词数据失败:', error)
    ElMessage.error('加载敏感词数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.value.page = 1
  loadSensitiveWords()
}

const handleFilter = () => {
  pagination.value.page = 1
  loadSensitiveWords()
}

const handleSelectionChange = (selection) => {
  selectedWords.value = selection
}

const handleSortChange = ({ prop, order }) => {
  sortConfig.value = { prop, order }
  loadSensitiveWords()
}

const handlePageChange = (page) => {
  pagination.value.page = page
  loadSensitiveWords()
}

const handleSizeChange = (size) => {
  pagination.value.size = size
  pagination.value.page = 1
  loadSensitiveWords()
}

// 工具方法
const getTypeTag = (type) => {
  const tagMap = {
    'general': 'primary',
    'profanity': 'danger',
    'spam': 'warning'
  }
  return tagMap[type] || 'info'
}

const getTypeText = (type) => {
  const textMap = {
    'general': '通用',
    'profanity': '脏话',
    'spam': '垃圾信息'
  }
  return textMap[type] || '未知'
}

const getSeverityTag = (severity) => {
  const tagMap = {
    1: 'info',
    2: 'warning',
    3: 'danger'
  }
  return tagMap[severity] || 'info'
}

const getSeverityText = (severity) => {
  const textMap = {
    1: '轻微',
    2: '中等',
    3: '严重'
  }
  return textMap[severity] || '未知'
}

const getActionTag = (action) => {
  const tagMap = {
    'replace': 'primary',
    'block': 'danger',
    'review': 'warning'
  }
  return tagMap[action] || 'info'
}

const getActionText = (action) => {
  const textMap = {
    'replace': '替换',
    'block': '阻止',
    'review': '审核'
  }
  return textMap[action] || '未知'
}

const getStatusTag = (status) => {
  return status === 1 ? 'success' : 'info'
}

const getStatusText = (status) => {
  return status === 1 ? '启用' : '禁用'
}

// 添加敏感词
const openAddDialog = () => {
  wordDialog.value.visible = true
  wordDialog.value.isEdit = false
  wordForm.value = {
    id: null,
    word: '',
    type: 'general',
    severity: 1,
    action: 'replace',
    replacement: '***',
    status: 1
  }
}

// 编辑敏感词
const openEditDialog = (word) => {
  wordDialog.value.visible = true
  wordDialog.value.isEdit = true
  wordForm.value = { ...word }
}

// 关闭对话框
const closeWordDialog = () => {
  wordDialog.value.visible = false
  wordForm.value = {
    id: null,
    word: '',
    type: 'general',
    severity: 1,
    action: 'replace',
    replacement: '***',
    status: 1
  }
  wordFormRef.value?.clearValidate()
}

// 提交敏感词
const submitWord = async () => {
  await wordFormRef.value?.validate()
  
  wordSubmitting.value = true
  try {
    if (wordDialog.value.isEdit) {
      await sensitiveWordAPI.updateSensitiveWord(wordForm.value.id, wordForm.value)
      ElMessage.success('敏感词更新成功')
    } else {
      await sensitiveWordAPI.createSensitiveWord(wordForm.value)
      ElMessage.success('敏感词添加成功')
    }
    
    closeWordDialog()
    loadSensitiveWords()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  } finally {
    wordSubmitting.value = false
  }
}

// 删除敏感词
const deleteWord = async (word) => {
  try {
    await ElMessageBox.confirm('确定要删除这个敏感词吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await sensitiveWordAPI.deleteSensitiveWord(word.id)
    ElMessage.success('删除成功')
    loadSensitiveWords()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 批量删除
const batchDelete = async () => {
  if (selectedWords.value.length === 0) {
    ElMessage.warning('请选择要删除的敏感词')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedWords.value.length} 个敏感词吗？`, '批量删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const wordIds = selectedWords.value.map(word => word.id)
    await sensitiveWordAPI.batchDeleteSensitiveWords(wordIds)
    
    ElMessage.success(`成功删除 ${selectedWords.value.length} 个敏感词`)
    selectedWords.value = []
    loadSensitiveWords()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// 切换状态
const toggleStatus = async (word) => {
  try {
    const newStatus = word.status === 1 ? 0 : 1
    await sensitiveWordAPI.updateWordStatus(word.id, newStatus)
    
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    loadSensitiveWords()
  } catch (error) {
    console.error('状态更新失败:', error)
    ElMessage.error('状态更新失败')
  }
}

// 打开导入对话框
const openImportDialog = () => {
  importDialog.value.visible = true
  importPreview.value = []
  uploadRef.value?.clearFiles()
}

// 处理文件上传
const handleFileChange = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    try {
      const text = e.target.result
      const lines = text.split('\n').filter(line => line.trim())
      
      importPreview.value = lines.map((line, index) => {
        const parts = line.split(',')
        return {
          word: parts[0]?.trim() || '',
          type: parts[1]?.trim() || 'general',
          severity: parseInt(parts[2]?.trim()) || 1,
          action: parts[3]?.trim() || 'replace',
          replacement: parts[4]?.trim() || '***'
        }
      })
    } catch (error) {
      ElMessage.error('文件格式错误')
    }
  }
  reader.readAsText(file.raw)
  
  return false // 阻止自动上传
}

// 处理文件移除
const handleFileRemove = () => {
  importPreview.value = []
  return true
}

// 提交导入
const submitImport = async () => {
  if (importPreview.value.length === 0) {
    ElMessage.warning('请选择要导入的文件')
    return
  }
  
  importSubmitting.value = true
  try {
    await sensitiveWordAPI.importSensitiveWords({
      words: importPreview.value
    })
    
    ElMessage.success(`成功导入 ${importPreview.value.length} 个敏感词`)
    importDialog.value.visible = false
    loadSensitiveWords()
  } catch (error) {
    console.error('导入失败:', error)
    ElMessage.error('导入失败')
  } finally {
    importSubmitting.value = false
  }
}

// 清空筛选条件
const clearFilters = () => {
  searchKeyword.value = ''
  filterType.value = ''
  filterStatus.value = ''
  pagination.value.page = 1
  loadSensitiveWords()
}

// 刷新数据
const refreshData = () => {
  loadSensitiveWords()
}

// 生命周期
onMounted(() => {
  loadSensitiveWords()
})

// 暴露方法给父组件
defineExpose({
  refreshData
})
</script>

<style scoped>
.sensitive-word-manager {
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

.toolbar-left {
  display: flex;
  gap: 12px;
}

.toolbar-right {
  display: flex;
  align-items: center;
}

.word-table {
  padding: 24px;
}

.word-text {
  font-weight: 500;
  color: #2c3e50;
}

.replacement-text {
  font-family: monospace;
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.stats-panel {
  padding: 20px 24px;
  background: #f8f9fa;
  border-top: 1px solid #ebeef5;
}

.stat-card {
  text-align: center;
  padding: 16px;
  border: 1px solid #e8f4f8;
  border-radius: 8px;
  background: white;
}

.stat-number {
  font-size: 24px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #7f8c8d;
}

.import-content {
  max-height: 500px;
  overflow-y: auto;
}

.preview-section {
  margin-top: 20px;
  border-top: 1px solid #ebeef5;
  padding-top: 16px;
}

.preview-section h4 {
  margin: 0 0 12px 0;
  color: #2c3e50;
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
    justify-content: space-between;
  }
  
  .toolbar-right {
    flex-direction: column;
    gap: 8px;
  }
  
  .toolbar-right .el-input,
  .toolbar-right .el-select {
    width: 100% !important;
  }
  
  .word-table {
    padding: 16px;
  }
  
  .stats-panel {
    padding: 16px;
  }
}
</style> 