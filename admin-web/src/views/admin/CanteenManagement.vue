<template>
  <div class="canteen-management">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <el-icon><School /></el-icon>
          食堂管理
        </h1>
        <p class="page-description">管理校园食堂基础信息，统筹餐饮服务</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          新增食堂
        </el-button>
      </div>
    </div>

    <!-- 筛选和搜索 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" clearable placeholder="全部状态">
            <el-option label="营业中" value="open" />
            <el-option label="关闭" value="closed" />
            <el-option label="装修中" value="renovation" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-input
            v-model="filterForm.keyword"
            placeholder="搜索食堂名称或位置"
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
        <div class="table-title">食堂列表</div>
        <div class="table-actions">
          <el-button @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="canteenList"
        class="canteen-table"
      >
        <el-table-column prop="name" label="食堂名称" min-width="150">
          <template #default="{ row }">
            <div class="canteen-name">
              <el-avatar
                v-if="row.image"
                :src="row.image"
                :size="40"
                class="canteen-avatar"
              />
              <div class="name-info">
                <div class="name-text">{{ row.name }}</div>
                <div class="code-text">{{ row.code }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="location" label="位置" width="200" />

        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="营业时间" width="200">
          <template #default="{ row }">
            {{ row.open_time }} - {{ row.close_time }}
          </template>
        </el-table-column>

        <el-table-column prop="capacity" label="容纳人数" width="120">
          <template #default="{ row }">
            {{ row.capacity || '--' }}
          </template>
        </el-table-column>

        <el-table-column prop="manager" label="负责人" width="120">
          <template #default="{ row }">
            <div v-if="row.manager">
              <div>{{ row.manager }}</div>
              <div class="manager-phone">{{ row.manager_phone }}</div>
            </div>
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
                    <el-dropdown-item command="changeStatus">修改状态</el-dropdown-item>
                    <el-dropdown-item command="restaurants">餐厅管理</el-dropdown-item>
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
        ref="canteenFormRef"
        :model="canteenForm"
        :rules="canteenRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="食堂名称" prop="name">
              <el-input v-model="canteenForm.name" placeholder="请输入食堂名称" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="食堂编码" prop="code">
              <el-input v-model="canteenForm.code" placeholder="请输入食堂编码" />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="位置描述" prop="location">
              <el-input v-model="canteenForm.location" placeholder="请输入位置描述" />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="详细地址">
              <el-input v-model="canteenForm.address" placeholder="请输入详细地址" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="营业状态" prop="status">
              <el-select v-model="canteenForm.status" placeholder="请选择营业状态">
                <el-option label="营业中" value="open" />
                <el-option label="关闭" value="closed" />
                <el-option label="装修中" value="renovation" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="容纳人数">
              <el-input-number 
                v-model="canteenForm.capacity" 
                :min="0" 
                placeholder="请输入容纳人数" 
                class="full-width"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="开始时间" prop="open_time">
              <el-time-picker
                v-model="canteenForm.open_time"
                format="HH:mm:ss"
                value-format="HH:mm:ss"
                placeholder="请选择开始营业时间"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="结束时间" prop="close_time">
              <el-time-picker
                v-model="canteenForm.close_time"
                format="HH:mm:ss"
                value-format="HH:mm:ss"
                placeholder="请选择结束营业时间"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="负责人">
              <el-input v-model="canteenForm.manager" placeholder="请输入负责人姓名" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="canteenForm.manager_phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="食堂电话">
              <el-input v-model="canteenForm.phone" placeholder="请输入食堂电话" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="排序顺序">
              <el-input-number 
                v-model="canteenForm.sort_order" 
                :min="0" 
                placeholder="请输入排序顺序" 
                class="full-width"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="食堂描述">
              <el-input
                v-model="canteenForm.description"
                type="textarea"
                :rows="4"
                placeholder="请输入食堂描述"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="食堂图片">
              <el-upload
                :action="uploadUrl"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleImageSuccess"
                :before-upload="beforeImageUpload"
                class="image-uploader"
              >
                <img v-if="canteenForm.image" :src="canteenForm.image" class="uploaded-image" />
                <el-icon v-else class="image-uploader-icon"><Plus /></el-icon>
              </el-upload>
              <div class="upload-tip">建议尺寸: 400x300px，支持jpg、png格式</div>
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

    <!-- 修改状态对话框 -->
    <el-dialog
      v-model="statusDialogVisible"
      title="修改食堂状态"
      width="400px"
      destroy-on-close
    >
      <el-form :model="statusForm" label-width="80px">
        <el-form-item label="新状态">
          <el-select v-model="statusForm.status" placeholder="请选择状态">
            <el-option label="营业中" value="open" />
            <el-option label="关闭" value="closed" />
            <el-option label="装修中" value="renovation" />
          </el-select>
        </el-form-item>
        <el-form-item label="变更原因">
          <el-input 
            v-model="statusForm.reason" 
            type="textarea" 
            :rows="3"
            placeholder="请输入变更原因" 
          />
        </el-form-item>
        <el-form-item label="预期恢复" v-if="statusForm.status !== 'open'">
          <el-date-picker
            v-model="statusForm.expected_resume"
            type="datetime"
            placeholder="选择预期恢复时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="statusDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleStatusChange">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { 
  Plus, Search, RefreshRight, Download, School, ArrowDown
} from '@element-plus/icons-vue'
import { canteenAPI } from '@/api/canteen'
import dayjs from 'dayjs'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const canteenList = ref([])

// 分页
const pagination = reactive({
  page: 1,
  limit: 20,
  total: 0
})

// 筛选表单
const filterForm = reactive({
  status: '',
  keyword: ''
})

// 对话框相关
const dialogVisible = ref(false)
const statusDialogVisible = ref(false)
const currentCanteen = ref(null)
const isEditing = ref(false)

const dialogTitle = computed(() => {
  return isEditing.value ? '编辑食堂' : '新增食堂'
})

// 表单数据
const canteenForm = reactive({
  name: '',
  code: '',
  location: '',
  address: '',
  description: '',
  image: '',
  status: 'open',
  open_time: '06:30:00',
  close_time: '21:30:00',
  capacity: null,
  phone: '',
  manager: '',
  manager_phone: '',
  sort_order: 0
})

const statusForm = reactive({
  status: '',
  reason: '',
  expected_resume: ''
})

// 表单验证规则
const canteenRules = {
  name: [
    { required: true, message: '请输入食堂名称', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入食堂编码', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入位置描述', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择营业状态', trigger: 'change' }
  ],
  open_time: [
    { required: true, message: '请选择开始营业时间', trigger: 'change' }
  ],
  close_time: [
    { required: true, message: '请选择结束营业时间', trigger: 'change' }
  ]
}

const canteenFormRef = ref()

// 上传相关 - 使用完整的API地址
const uploadUrl = `${import.meta.env.VITE_API_BASE_URL || 'http://60.205.136.133:8081'}/admin/upload/image`
const uploadHeaders = {
  'Authorization': `Bearer ${localStorage.getItem('token')}`
}

// 方法
const fetchCanteenList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.page,
      limit: pagination.limit,
      ...filterForm
    }

    const response = await canteenAPI.getList(params)
    canteenList.value = response.data.list || []
    pagination.total = response.data.total || 0
  } catch (error) {
    ElMessage.error('获取食堂列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchCanteenList()
}

const resetFilter = () => {
  Object.assign(filterForm, {
    status: '',
    keyword: ''
  })
  handleSearch()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchCanteenList()
}

const handlePageSizeChange = (size) => {
  pagination.limit = size
  pagination.page = 1
  fetchCanteenList()
}

const showCreateDialog = () => {
  isEditing.value = false
  resetForm()
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  isEditing.value = true
  Object.assign(canteenForm, { ...row })
  currentCanteen.value = row
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(canteenForm, {
    name: '',
    code: '',
    location: '',
    address: '',
    description: '',
    image: '',
    status: 'open',
    open_time: '06:30:00',
    close_time: '21:30:00',
    capacity: null,
    phone: '',
    manager: '',
    manager_phone: '',
    sort_order: 0
  })
  canteenFormRef.value?.resetFields()
}

const handleSubmit = async () => {
  try {
    await canteenFormRef.value.validate()
    
    const submitData = { ...canteenForm }
    
    if (isEditing.value) {
      await canteenAPI.update(currentCanteen.value.id, submitData)
      ElMessage.success('更新成功')
    } else {
      await canteenAPI.create(submitData)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchCanteenList()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败')
    }
  }
}

const handleDropdownCommand = (command, row) => {
  currentCanteen.value = row
  switch (command) {
    case 'changeStatus':
      showStatusDialog(row)
      break
    case 'restaurants':
      router.push(`/admin/restaurants?canteen_id=${row.id}`)
      break
    case 'delete':
      handleDelete(row)
      break
  }
}

const showStatusDialog = (row) => {
  statusForm.status = row.status
  statusForm.reason = ''
  statusForm.expected_resume = ''
  statusDialogVisible.value = true
}

const handleStatusChange = async () => {
  try {
    await canteenAPI.updateStatus(currentCanteen.value.id, statusForm)
    ElMessage.success('状态修改成功')
    statusDialogVisible.value = false
    fetchCanteenList()
  } catch (error) {
    ElMessage.error('状态修改失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个食堂吗？删除后将无法恢复！', '确认删除', {
      type: 'warning'
    })
    
    await canteenAPI.delete(row.id)
    ElMessage.success('删除成功')
    fetchCanteenList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleExport = async () => {
  try {
    const params = { ...filterForm }
    const response = await canteenAPI.export(params)
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `食堂数据_${dayjs().format('YYYY-MM-DD')}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

// 图片上传
const handleImageSuccess = (response) => {
  if (response.code === 200) {
    canteenForm.image = response.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error('图片上传失败')
  }
}

const beforeImageUpload = (file) => {
  const isValidType = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type)
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isValidType) {
    ElMessage.error('上传图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
    return false
  }
  return true
}

// 辅助方法
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm')
}

const getStatusType = (status) => {
  const types = {
    open: 'success',
    closed: 'danger',
    renovation: 'warning'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    open: '营业中',
    closed: '关闭',
    renovation: '装修中'
  }
  return texts[status] || status
}

// 生命周期
onMounted(() => {
  fetchCanteenList()
})
</script>

<style scoped>
.canteen-management {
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

.canteen-name {
  display: flex;
  align-items: center;
  gap: 12px;
}

.canteen-avatar {
  flex-shrink: 0;
}

.name-info {
  flex: 1;
  min-width: 0;
}

.name-text {
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.code-text {
  font-size: 12px;
  color: var(--el-text-color-regular);
  margin-top: 2px;
}

.manager-phone {
  font-size: 12px;
  color: var(--el-text-color-regular);
  margin-top: 2px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.full-width {
  width: 100%;
}

.image-uploader {
  display: inline-block;
}

.uploaded-image {
  width: 100px;
  height: 75px;
  object-fit: cover;
  border-radius: 4px;
  display: block;
}

.image-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 75px;
  text-align: center;
  line-height: 75px;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  transition: border-color 0.3s;
}

.image-uploader-icon:hover {
  border-color: #409eff;
  color: #409eff;
}

.upload-tip {
  color: var(--el-text-color-placeholder);
  font-size: 12px;
  margin-top: 4px;
}

.text-muted {
  color: var(--el-text-color-placeholder);
}
</style> 