<template>
  <div class="todo-management">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <el-icon><Memo /></el-icon>
          待办事项管理
        </h1>
        <p class="page-description">管理系统待办事项，提高工作效率</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          新增待办事项
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6" v-for="stat in statistics" :key="stat.key">
          <el-card class="stat-card" :class="`stat-${stat.type}`">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon><component :is="stat.icon" /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stat.value }}</div>
                <div class="stat-label">{{ stat.label }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 筛选和搜索 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" clearable placeholder="全部状态">
            <el-option label="待处理" value="pending" />
            <el-option label="已完成" value="completed" />
            <el-option label="已过期" value="overdue" />
          </el-select>
        </el-form-item>

        <el-form-item label="优先级">
          <el-select v-model="filterForm.priority" clearable placeholder="全部优先级">
            <el-option label="紧急" value="urgent" />
            <el-option label="高" value="high" />
            <el-option label="普通" value="normal" />
            <el-option label="低" value="low" />
          </el-select>
        </el-form-item>

        <el-form-item label="分类">
          <el-select v-model="filterForm.category" clearable placeholder="全部分类">
            <el-option label="系统管理" value="system" />
            <el-option label="订单管理" value="order" />
            <el-option label="库存管理" value="inventory" />
            <el-option label="设备维护" value="maintenance" />
          </el-select>
        </el-form-item>

        <el-form-item label="负责人">
          <el-select v-model="filterForm.assignee_id" clearable placeholder="全部负责人">
            <el-option 
              v-for="assignee in assignees" 
              :key="assignee.id" 
              :label="assignee.name" 
              :value="assignee.id" 
            />
          </el-select>
        </el-form-item>

        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item>
          <el-input
            v-model="filterForm.keyword"
            placeholder="搜索标题或内容"
            clearable
            class="search-input"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetFilter">
            <el-icon><RefreshRight /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <div class="table-header">
        <div class="table-title">待办事项列表</div>
        <div class="table-actions">
          <el-button 
            type="primary" 
            :disabled="selectedTodos.length === 0"
            @click="handleBatchComplete"
          >
            批量完成
          </el-button>
          <el-button 
            type="danger" 
            :disabled="selectedTodos.length === 0"
            @click="handleBatchDelete"
          >
            批量删除
          </el-button>
          <el-button @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="todoList"
        @selection-change="handleSelectionChange"
        class="todo-table"
      >
        <el-table-column type="selection" width="55" />
        
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <div class="todo-title" @click="showTodoDetail(row)">
              <el-tag 
                v-if="row.priority !== 'normal'"
                :type="getPriorityType(row.priority)"
                size="small"
                class="priority-tag"
              >
                {{ getPriorityText(row.priority) }}
              </el-tag>
              <span class="title-text">{{ row.title }}</span>
              <el-tag v-if="row.is_overdue" type="danger" size="small">已过期</el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag :type="getCategoryType(row.category)">
              {{ getCategoryText(row.category) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="assignee_name" label="负责人" width="120" />

        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="progress" label="进度" width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.progress" :stroke-width="8" />
          </template>
        </el-table-column>

        <el-table-column prop="deadline" label="截止时间" width="160">
          <template #default="{ row }">
            <span v-if="row.deadline">
              {{ formatDateTime(row.deadline) }}
            </span>
            <span v-else class="text-muted">未设置</span>
          </template>
        </el-table-column>

        <el-table-column prop="created_at" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.created_at) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button-group>
              <el-button 
                v-if="row.status === 'pending'"
                type="success" 
                size="small"
                @click="handleComplete(row)"
              >
                完成
              </el-button>
              <el-button 
                type="primary" 
                size="small"
                @click="showEditDialog(row)"
              >
                编辑
              </el-button>
              <el-dropdown @command="(cmd) => handleDropdownCommand(cmd, row)">
                <el-button type="info" size="small">
                  更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="clone">克隆</el-dropdown-item>
                    <el-dropdown-item command="assign">分配</el-dropdown-item>
                    <el-dropdown-item command="progress">更新进度</el-dropdown-item>
                    <el-dropdown-item command="priority">设置优先级</el-dropdown-item>
                    <el-dropdown-item command="deadline">设置截止时间</el-dropdown-item>
                    <el-dropdown-item divided command="delete" style="color: #f56c6c">删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          :current-page="pagination.page"
          :page-size="pagination.limit"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handlePageSizeChange"
          @current-change="handlePageChange"
          background
        />
      </div>
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      destroy-on-close
    >
      <el-form
        ref="todoFormRef"
        :model="todoForm"
        :rules="todoRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="标题" prop="title">
              <el-input v-model="todoForm.title" placeholder="请输入待办事项标题" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="todoForm.category" placeholder="请选择分类">
                <el-option label="系统管理" value="system" />
                <el-option label="订单管理" value="order" />
                <el-option label="库存管理" value="inventory" />
                <el-option label="设备维护" value="maintenance" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="todoForm.priority" placeholder="请选择优先级">
                <el-option label="紧急" value="urgent" />
                <el-option label="高" value="high" />
                <el-option label="普通" value="normal" />
                <el-option label="低" value="low" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="负责人">
              <el-select v-model="todoForm.assignee_id" clearable placeholder="请选择负责人">
                <el-option 
                  v-for="assignee in assignees" 
                  :key="assignee.id" 
                  :label="assignee.name" 
                  :value="assignee.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="截止时间">
              <el-date-picker
                v-model="todoForm.deadline"
                type="datetime"
                placeholder="请选择截止时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="内容">
              <el-input
                v-model="todoForm.content"
                type="textarea"
                :rows="4"
                placeholder="请输入详细内容"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="标签">
              <el-tag
                v-for="tag in todoForm.tags"
                :key="tag"
                closable
                @close="removeTag(tag)"
                class="tag-item"
              >
                {{ tag }}
              </el-tag>
              <el-input
                v-if="inputVisible"
                ref="inputRef"
                v-model="inputValue"
                class="tag-input"
                size="small"
                @keyup.enter="handleInputConfirm"
                @blur="handleInputConfirm"
              />
              <el-button v-else class="tag-new" size="small" @click="showInput">
                + 新标签
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 待办事项详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="待办事项详情"
      width="900px"
      destroy-on-close
    >
      <div v-if="currentTodo" class="todo-detail">
        <div class="detail-header">
          <h3>{{ currentTodo.title }}</h3>
          <div class="detail-tags">
            <el-tag 
              :type="getPriorityType(currentTodo.priority)"
              class="priority-tag"
            >
              {{ getPriorityText(currentTodo.priority) }}
            </el-tag>
            <el-tag :type="getStatusType(currentTodo.status)">
              {{ getStatusText(currentTodo.status) }}
            </el-tag>
            <el-tag :type="getCategoryType(currentTodo.category)">
              {{ getCategoryText(currentTodo.category) }}
            </el-tag>
          </div>
        </div>

        <el-row :gutter="20" class="detail-info">
          <el-col :span="12">
            <div class="info-item">
              <span class="label">负责人：</span>
              <span class="value">{{ currentTodo.assignee_name || '未分配' }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="label">创建人：</span>
              <span class="value">{{ currentTodo.creator_name }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="label">截止时间：</span>
              <span class="value">{{ currentTodo.deadline || '未设置' }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="label">完成进度：</span>
              <span class="value">
                <el-progress :percentage="currentTodo.progress" :stroke-width="8" />
              </span>
            </div>
          </el-col>
        </el-row>

        <div class="detail-content">
          <h4>详细内容</h4>
          <p>{{ currentTodo.content || '暂无详细内容' }}</p>
        </div>

        <div v-if="currentTodo.tags && currentTodo.tags.length > 0" class="detail-tags-section">
          <h4>标签</h4>
          <el-tag
            v-for="tag in currentTodo.tags"
            :key="tag"
            class="tag-item"
          >
            {{ tag }}
          </el-tag>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Search, RefreshRight, Download, Memo, 
  ArrowDown, Timer, Check, Document, Warning
} from '@element-plus/icons-vue'
import { todoAPI } from '@/api/todo'
import dayjs from 'dayjs'

// 响应式数据
const loading = ref(false)
const todoList = ref([])
const selectedTodos = ref([])
const assignees = ref([])
const dateRange = ref([])

// 分页
const pagination = reactive({
  page: 1,
  limit: 20,
  total: 0
})

// 筛选表单
const filterForm = reactive({
  status: '',
  priority: '',
  category: '',
  assignee_id: '',
  keyword: ''
})

// 统计数据
const statistics = ref([
  { key: 'total', label: '总数', value: 0, icon: 'Document', type: 'primary' },
  { key: 'pending', label: '待处理', value: 0, icon: 'Timer', type: 'warning' },
  { key: 'completed', label: '已完成', value: 0, icon: 'Check', type: 'success' },
  { key: 'overdue', label: '已过期', value: 0, icon: 'Warning', type: 'danger' }
])

// 对话框相关
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentTodo = ref(null)
const isEditing = ref(false)

const dialogTitle = computed(() => {
  return isEditing.value ? '编辑待办事项' : '新增待办事项'
})

// 表单数据
const todoForm = reactive({
  title: '',
  content: '',
  category: '',
  priority: 'normal',
  assignee_id: '',
  deadline: '',
  tags: []
})

// 表单验证规则
const todoRules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  priority: [
    { required: true, message: '请选择优先级', trigger: 'change' }
  ]
}

const todoFormRef = ref()

// 标签输入相关
const inputVisible = ref(false)
const inputValue = ref('')
const inputRef = ref()

// 方法
const fetchTodoList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.page,
      limit: pagination.limit,
      ...filterForm
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.date_start = dateRange.value[0]
      params.date_end = dateRange.value[1]
    }

    const response = await todoAPI.getList(params)
    todoList.value = response.data.list || []
    pagination.total = response.data.total || 0
    
    // 更新统计数据
    if (response.data.statistics) {
      statistics.value.forEach(stat => {
        if (response.data.statistics[`${stat.key}_count`] !== undefined) {
          stat.value = response.data.statistics[`${stat.key}_count`]
        } else if (stat.key === 'total') {
          stat.value = response.data.statistics.total_todos || 0
        }
      })
    }
  } catch (error) {
    ElMessage.error('获取待办事项列表失败')
  } finally {
    loading.value = false
  }
}

const fetchAssignees = async () => {
  try {
    const response = await todoAPI.getAssignees()
    assignees.value = response.data || []
  } catch (error) {
    console.error('获取负责人列表失败:', error)
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchTodoList()
}

const resetFilter = () => {
  Object.assign(filterForm, {
    status: '',
    priority: '',
    category: '',
    assignee_id: '',
    keyword: ''
  })
  dateRange.value = []
  handleSearch()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchTodoList()
}

const handlePageSizeChange = (size) => {
  pagination.limit = size
  pagination.page = 1
  fetchTodoList()
}

const handleSelectionChange = (selection) => {
  selectedTodos.value = selection
}

const showCreateDialog = () => {
  isEditing.value = false
  resetForm()
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  isEditing.value = true
  Object.assign(todoForm, {
    ...row,
    tags: row.tags || []
  })
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(todoForm, {
    title: '',
    content: '',
    category: '',
    priority: 'normal',
    assignee_id: '',
    deadline: '',
    tags: []
  })
  todoFormRef.value?.resetFields()
}

const handleSubmit = async () => {
  try {
    await todoFormRef.value.validate()
    
    const submitData = { ...todoForm }
    
    if (isEditing.value) {
      await todoAPI.update(currentTodo.value.id, submitData)
      ElMessage.success('更新成功')
    } else {
      await todoAPI.add(submitData)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchTodoList()
  } catch (error) {
    if (error !== false) { // 表单验证失败时不显示错误
      ElMessage.error('操作失败')
    }
  }
}

const handleComplete = async (row) => {
  try {
    await todoAPI.complete(row.id)
    ElMessage.success('任务已完成')
    fetchTodoList()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleBatchComplete = async () => {
  try {
    const ids = selectedTodos.value.map(item => item.id)
    await todoAPI.batchAction({
      action: 'complete',
      todo_ids: ids
    })
    ElMessage.success('批量完成成功')
    fetchTodoList()
  } catch (error) {
    ElMessage.error('批量操作失败')
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要删除选中的待办事项吗？', '确认删除', {
      type: 'warning'
    })
    
    const ids = selectedTodos.value.map(item => item.id)
    await todoAPI.batchAction({
      action: 'delete',
      todo_ids: ids
    })
    ElMessage.success('批量删除成功')
    fetchTodoList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
    }
  }
}

const handleDropdownCommand = (command, row) => {
  switch (command) {
    case 'clone':
      handleClone(row)
      break
    case 'assign':
      handleAssign(row)
      break
    case 'progress':
      handleUpdateProgress(row)
      break
    case 'priority':
      handleUpdatePriority(row)
      break
    case 'deadline':
      handleSetDeadline(row)
      break
    case 'delete':
      handleDelete(row)
      break
  }
}

const handleClone = async (row) => {
  try {
    await todoAPI.clone(row.id)
    ElMessage.success('克隆成功')
    fetchTodoList()
  } catch (error) {
    ElMessage.error('克隆失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个待办事项吗？', '确认删除', {
      type: 'warning'
    })
    
    await todoAPI.delete(row.id)
    ElMessage.success('删除成功')
    fetchTodoList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const showTodoDetail = async (row) => {
  try {
    const response = await todoAPI.getDetail(row.id)
    currentTodo.value = response.data
    detailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取详情失败')
  }
}

const handleExport = async () => {
  try {
    const params = { ...filterForm }
    if (dateRange.value && dateRange.value.length === 2) {
      params.date_start = dateRange.value[0]
      params.date_end = dateRange.value[1]
    }
    
    const response = await todoAPI.export(params)
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `待办事项_${dayjs().format('YYYY-MM-DD')}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

// 标签相关方法
const removeTag = (tag) => {
  todoForm.tags.splice(todoForm.tags.indexOf(tag), 1)
}

const showInput = () => {
  inputVisible.value = true
  nextTick(() => {
    inputRef.value?.focus()
  })
}

const handleInputConfirm = () => {
  if (inputValue.value && !todoForm.tags.includes(inputValue.value)) {
    todoForm.tags.push(inputValue.value)
  }
  inputVisible.value = false
  inputValue.value = ''
}

// 辅助方法
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm')
}

const getPriorityType = (priority) => {
  const types = {
    urgent: 'danger',
    high: 'warning',
    normal: '',
    low: 'info'
  }
  return types[priority] || ''
}

const getPriorityText = (priority) => {
  const texts = {
    urgent: '紧急',
    high: '高',
    normal: '普通',
    low: '低'
  }
  return texts[priority] || priority
}

const getStatusType = (status) => {
  const types = {
    pending: 'warning',
    completed: 'success',
    cancelled: 'info'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    pending: '待处理',
    completed: '已完成',
    cancelled: '已取消'
  }
  return texts[status] || status
}

const getCategoryType = (category) => {
  const types = {
    system: 'primary',
    order: 'success',
    inventory: 'warning',
    maintenance: 'danger',
    other: 'info'
  }
  return types[category] || ''
}

const getCategoryText = (category) => {
  const texts = {
    system: '系统管理',
    order: '订单管理',
    inventory: '库存管理',
    maintenance: '设备维护',
    other: '其他'
  }
  return texts[category] || category
}

// 生命周期
onMounted(() => {
  fetchTodoList()
  fetchAssignees()
})
</script>

<style scoped>
.todo-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.header-content h1 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.page-description {
  margin: 0;
  color: var(--el-text-color-regular);
}

.stats-section {
  margin-bottom: 20px;
}

.stat-card {
  height: 80px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  height: 100%;
  padding: 16px;
}

.stat-icon {
  font-size: 24px;
  margin-right: 12px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
}

.stat-primary .stat-icon {
  background: #e1f3ff;
  color: #409eff;
}

.stat-warning .stat-icon {
  background: #fdf6ec;
  color: #e6a23c;
}

.stat-success .stat-icon {
  background: #f0f9ff;
  color: #67c23a;
}

.stat-danger .stat-icon {
  background: #fef0f0;
  color: #f56c6c;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: var(--el-text-color-regular);
  margin-top: 4px;
}

.filter-card,
.table-card {
  margin-bottom: 20px;
}

.filter-form {
  margin: 0;
}

.search-input {
  width: 200px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.table-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.table-actions {
  display: flex;
  gap: 8px;
}

.todo-title {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.title-text {
  flex: 1;
  color: var(--el-color-primary);
}

.title-text:hover {
  text-decoration: underline;
}

.priority-tag {
  margin-right: 8px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.tag-item {
  margin-right: 8px;
  margin-bottom: 4px;
}

.tag-input {
  width: 90px;
  margin-right: 8px;
}

.tag-new {
  border: 1px dashed #d9d9d9;
  background: #fafafa;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.detail-header h3 {
  margin: 0;
  font-size: 18px;
  color: var(--el-text-color-primary);
}

.detail-tags {
  display: flex;
  gap: 8px;
}

.detail-info {
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.info-item .label {
  font-weight: 600;
  color: var(--el-text-color-regular);
  width: 80px;
}

.info-item .value {
  color: var(--el-text-color-primary);
  flex: 1;
}

.detail-content,
.detail-tags-section {
  margin-bottom: 20px;
}

.detail-content h4,
.detail-tags-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-regular);
}

.detail-content p {
  margin: 0;
  line-height: 1.6;
  color: var(--el-text-color-primary);
}

.text-muted {
  color: var(--el-text-color-placeholder);
}
</style> 