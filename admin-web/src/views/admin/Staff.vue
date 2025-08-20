<template>
  <div class="staff-container">
    <!-- 搜索和操作栏 -->
    <el-card class="filter-card">
      <template #header>
        <div class="header-content">
          <div class="left">
            <h3>员工管理</h3>
          </div>
          <div class="right">
            <el-button type="primary" @click="handleAdd" class="action-button">
              <el-icon><Plus /></el-icon>添加员工
            </el-button>
            <el-button type="success" @click="handleImport" class="action-button">
              <el-icon><Upload /></el-icon>批量导入
            </el-button>
            <el-button @click="handleExport" class="action-button">
              <el-icon><Download /></el-icon>导出数据
            </el-button>
            <el-button type="info" @click="downloadTemplate" class="action-button">
              <el-icon><Document /></el-icon>下载导入模板
            </el-button>
          </div>
        </div>
      </template>

      <!-- 数据统计卡片 -->
      <div class="statistics-cards" v-if="showStatistics">
        <div class="stat-card">
          <div class="stat-icon"><el-icon><User /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ totalStaff }}</div>
            <div class="stat-label">员工总数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon green"><el-icon><CircleCheckFilled /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ activeStaff }}</div>
            <div class="stat-label">在职员工</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon primary"><el-icon><Shop /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ restaurantDistribution.length }}</div>
            <div class="stat-label">餐厅覆盖</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon warning"><el-icon><Briefcase /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ staffWithoutWindow }}</div>
            <div class="stat-label">待分配窗口</div>
          </div>
        </div>
      </div>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <div class="search-form-content">
          <div class="search-conditions">
            <el-form-item label="员工姓名">
              <el-input 
                v-model="searchForm.name" 
                placeholder="请输入员工姓名" 
                clearable
                @keyup.enter="handleSearch"
                style="width: 200px"
                class="custom-input"
              />
            </el-form-item>
            <el-form-item label="邮箱地址">
              <el-input 
                v-model="searchForm.email" 
                placeholder="请输入邮箱地址" 
                clearable
                @keyup.enter="handleSearch"
                style="width: 220px"
                class="custom-input"
              />
            </el-form-item>
            <el-form-item label="性别">
              <div class="filter-wrapper">
                <el-select 
                  v-model="searchForm.gender" 
                  placeholder="请选择性别"
                  clearable
                  style="width: 120px"
                  class="custom-select"
                >
                  <el-option
                    v-for="gender in genderOptions"
                    :key="gender.value"
                    :label="gender.label"
                    :value="gender.value"
                  >
                    <el-tag :type="gender.type" size="small" class="option-tag">
                      <el-icon><component :is="gender.icon" /></el-icon>
                      {{ gender.label }}
                    </el-tag>
                  </el-option>
                </el-select>
              </div>
              <div class="tag-wrapper" v-if="searchForm.gender">
                <el-tag 
                  :type="getGenderType(searchForm.gender)"
                  class="filter-tag"
                  closable
                  @close="searchForm.gender = ''"
                >
                  当前选择：{{ getGenderLabel(searchForm.gender) }}
                </el-tag>
              </div>
            </el-form-item>
            <el-form-item label="所属餐厅">
              <div class="filter-wrapper">
                <el-select 
                  v-model="searchForm.restaurantId" 
                  placeholder="请选择餐厅"
                  clearable
                  filterable
                  style="width: 180px"
                  class="custom-select"
                  @change="handleSearchRestaurantChange"
                >
                  <el-option
                    v-for="restaurant in restaurants"
                    :key="restaurant.id"
                    :label="restaurant.name"
                    :value="restaurant.id"
                  >
                    <el-tag size="small" type="primary" class="option-tag">{{ restaurant.name }}</el-tag>
                  </el-option>
                </el-select>
              </div>
              <div class="tag-wrapper" v-if="searchForm.restaurantId">
                <el-tag 
                  type="primary"
                  class="filter-tag"
                  closable
                  @close="handleClearRestaurant"
                >
                  当前选择：{{ getRestaurantLabel(searchForm.restaurantId) }}
                </el-tag>
              </div>
            </el-form-item>
            <el-form-item label="所属窗口">
              <div class="filter-wrapper">
                <el-select 
                  v-model="searchForm.windowId" 
                  placeholder="请选择窗口"
                  clearable
                  filterable
                  style="width: 200px"
                  class="custom-select"
                  :disabled="!searchForm.restaurantId"
                >
                  <el-option
                    v-for="window in searchFilteredWindows"
                    :key="window.id"
                    :label="window.name"
                    :value="window.id"
                  >
                    <el-tag size="small" type="info" class="option-tag">{{ window.name }}</el-tag>
                  </el-option>
                </el-select>
              </div>
              <div class="tag-wrapper" v-if="searchForm.windowId">
                <el-tag 
                  type="info"
                  class="filter-tag"
                  closable
                  @close="searchForm.windowId = ''"
                >
                  当前选择：{{ getSearchWindowLabel(searchForm.windowId) }}
                </el-tag>
              </div>
            </el-form-item>
            <el-form-item label="工作状态">
              <div class="filter-wrapper">
                <el-select 
                  v-model="searchForm.status" 
                  placeholder="请选择状态"
                  clearable
                  style="width: 200px"
                  class="custom-select"
                >
                  <el-option
                    v-for="status in statusOptions"
                    :key="status.value"
                    :label="status.label"
                    :value="status.value"
                  >
                    <el-tag :type="status.type" size="small" class="option-tag">{{ status.label }}</el-tag>
                  </el-option>
                </el-select>
              </div>
              <div class="tag-wrapper" v-if="searchForm.status">
                <el-tag 
                  :type="getStatusType(searchForm.status)"
                  class="filter-tag"
                  closable
                  @close="searchForm.status = ''"
                >
                  当前选择：{{ getStatusLabel(searchForm.status) }}
                </el-tag>
              </div>
            </el-form-item>
          </div>
          <div class="search-buttons">
            <el-button type="primary" @click="handleSearch" class="action-button">
              <el-icon><Search /></el-icon>查询
            </el-button>
            <el-button @click="resetSearch" class="action-button">
              <el-icon><Refresh /></el-icon>重置
            </el-button>
          </div>
        </div>
      </el-form>
    </el-card>

    <!-- 员工列表 -->
    <el-card class="staff-table">
      <!-- 批量操作区域 -->
      <div class="batch-actions" v-show="multipleSelection.length > 0">
        <el-alert
          type="info"
          :closable="false"
          show-icon
        >
          <template #title>
            <span>已选择 {{ multipleSelection.length }} 名员工</span>
          </template>
          <div class="batch-buttons">
            <el-dropdown @command="handleBatchCommand">
              <el-button type="primary" size="small">
                <el-icon style="margin-right: 4px;"><Tools /></el-icon>批量操作<el-icon style="margin-left: 4px;"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="assignRestaurant">分配到餐厅</el-dropdown-item>
                  <el-dropdown-item command="assignWindow" :disabled="!batchRestaurantId">分配到窗口</el-dropdown-item>
                  <el-dropdown-item command="updateStatus">更新状态</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>批量删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button size="small" @click="clearSelection">
              <el-icon><Close /></el-icon>取消选择
            </el-button>
          </div>
        </el-alert>
      </div>
      
      <el-table 
        :data="staffList" 
        stripe 
        style="width: 100%" 
        border 
        class="custom-table" 
        ref="staffTableRef"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column type="index" label="序号" width="90" align="center">
          <template #default="scope">
            <span>{{ (currentPage - 1) * pageSize + scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="员工信息" min-width="200">
          <template #default="{ row }">
            <div class="staff-info">
              <el-avatar :size="45" :src="row.avatar" @error="handleAvatarError" class="staff-avatar" />
              <div class="info-detail">
                <div class="name">{{ row.real_name || row.name }}</div>
                <div class="staff-id">工号: {{ row.staff_id || '-' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="140" align="center">
          <template #default="{ row }">
            <span class="phone-text">{{ row.phone || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tooltip :content="row.email" placement="top" :disabled="!row.email">
              <span class="email-text">{{ row.email || '-' }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getGenderType(row.gender)" size="small" class="gender-tag">
              <el-icon>
                <Male v-if="getGenderLabel(row.gender) === '男'" />
                <Female v-else />
              </el-icon>
              {{ getGenderLabel(row.gender) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="restaurant_name" label="所属餐厅" min-width="120" show-overflow-tooltip />
        <el-table-column prop="floor_name" label="所属楼层" min-width="100" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.floor_name || '未分配' }}
          </template>
        </el-table-column>
        <el-table-column prop="window_name" label="所属窗口" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.window_name || '未分配' }}
          </template>
        </el-table-column>
        
        <el-table-column prop="salary" label="月薪" width="100" align="center">
          <template #default="{ row }">
            <span class="salary-text">{{ row.salary ? `¥${row.salary}` : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="hire_date" label="入职日期" width="120" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" class="status-tag">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="180" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="handleEdit(row)" class="table-action-btn">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(row)" class="table-action-btn">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          @update:current-page="val => currentPage = val"
          @update:page-size="val => pageSize = val"
          background
          class="custom-pagination"
        />
      </div>
    </el-card>

    <!-- 添加/编辑员工对话框 -->
    <el-dialog
      :title="dialogType === 'add' ? '新增员工' : '编辑员工'"
      v-model="dialogVisible"
      width="90%"
      max-width="800px"
      class="staff-dialog"
      :close-on-click-modal="false"
      center
    >
      <div class="dialog-content">
        <el-form :model="staffForm" label-width="110px" :rules="staffFormRules" class="staff-form" ref="staffFormRef">
          <!-- 基本信息分组 -->
          <div class="form-group">
            <div class="group-header">
              <el-icon class="group-icon"><User /></el-icon>
              <span class="group-title">基本信息</span>
            </div>
            <!-- 只在新增模式下显示用户名和密码 -->
            <div class="form-row" v-if="dialogType === 'add'">
              <el-form-item label="用户名" prop="username" class="form-item">
                <el-input 
                  v-model="staffForm.username" 
                  placeholder="请输入登录用户名"
                  prefix-icon="User"
                  clearable
                />
              </el-form-item>
              <el-form-item label="密码" prop="password" class="form-item">
                <el-input 
                  v-model="staffForm.password" 
                  type="password"
                  placeholder="请输入登录密码"
                  prefix-icon="Lock"
                  clearable
                  show-password
                />
              </el-form-item>
            </div>
            <div class="form-row">
              <el-form-item label="员工姓名" prop="realName" class="form-item">
                <el-input 
                  v-model="staffForm.realName" 
                  placeholder="请输入员工真实姓名"
                  prefix-icon="UserFilled"
                  clearable
                />
              </el-form-item>
              <el-form-item label="联系电话" prop="phone" class="form-item">
                <el-input 
                  v-model="staffForm.phone" 
                  placeholder="请输入11位手机号"
                  prefix-icon="Phone"
                  clearable
                />
              </el-form-item>
            </div>
            <div class="form-row">
              <el-form-item label="性别" prop="gender" class="form-item">
                <el-radio-group v-model="staffForm.gender" class="gender-radio-group">
                  <el-radio :value="1" class="gender-radio">
                    <el-icon><Male /></el-icon>
                    男
                  </el-radio>
                  <el-radio :value="2" class="gender-radio">
                    <el-icon><Female /></el-icon>
                    女
                  </el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="身份证号" prop="idCard" class="form-item">
                <el-input 
                  v-model="staffForm.idCard" 
                  placeholder="请输入18位身份证号"
                  prefix-icon="CreditCard"
                  clearable
                  maxlength="18"
                />
              </el-form-item>
            </div>
            <el-form-item label="邮箱地址" prop="email">
              <el-input 
                v-model="staffForm.email" 
                placeholder="请输入邮箱地址（选填）"
                prefix-icon="Message"
                clearable
              />
            </el-form-item>
          </div>

          <!-- 工作信息分组 -->
          <div class="form-group">
            <div class="group-header">
              <el-icon class="group-icon"><Briefcase /></el-icon>
              <span class="group-title">工作信息</span>
            </div>
            <div class="form-row">
              <el-form-item label="所属餐厅" class="form-item">
                <el-select 
                  v-model="staffForm.restaurantId" 
                  placeholder="请选择所属餐厅"
                  clearable
                  filterable
                  @change="handleRestaurantChange"
                >
                  <el-option
                    v-for="restaurant in restaurants"
                    :key="restaurant.id"
                    :label="restaurant.name"
                    :value="restaurant.id"
                  >
                    <span class="restaurant-option">
                      <el-icon><Shop /></el-icon>
                      {{ restaurant.name }}
                    </span>
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="所属窗口" class="form-item">
                <el-select 
                  v-model="staffForm.windowId" 
                  placeholder="请选择工作窗口（选填）"
                  clearable
                  filterable
                  :disabled="!staffForm.restaurantId"
                >
                  <el-option
                    v-for="window in filteredWindows"
                    :key="window.id"
                    :label="window.name"
                    :value="window.id"
                  >
                    <span class="window-option">
                      <el-icon><Shop /></el-icon>
                      {{ window.name }}
                    </span>
                  </el-option>
                </el-select>
              </el-form-item>
            </div>
            <div class="form-row">
              <el-form-item label="月薪（元）" class="form-item">
                <el-input-number 
                  v-model="staffForm.salary" 
                  :precision="2" 
                  :step="100" 
                  :min="0" 
                  :max="99999.99"
                  style="width: 100%" 
                  placeholder="请输入月薪"
                  controls-position="right"
                />
              </el-form-item>
            </div>
            <div class="form-row">
              <el-form-item label="入职日期" class="form-item">
                <el-date-picker
                  v-model="staffForm.hireDate"
                  type="date"
                  placeholder="选择入职日期"
                  style="width: 100%"
                  prefix-icon="Calendar"
                  :clearable="false"
                />
              </el-form-item>
            </div>
          </div>

          <!-- 状态设置分组 -->
          <div class="form-group">
            <div class="group-header">
              <el-icon class="group-icon"><Setting /></el-icon>
              <span class="group-title">状态设置</span>
            </div>
            <el-form-item label="工作状态" prop="status">
              <el-radio-group v-model="staffForm.status" class="status-radio-group">
                <el-radio :value="1" class="status-radio status-active">
                  <el-icon><CircleCheckFilled /></el-icon>
                  在职
                </el-radio>
                <el-radio :value="0" class="status-radio status-disabled">
                  <el-icon><CircleCloseFilled /></el-icon>
                  禁用
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </div>
        </el-form>
      </div>
      
      <template #footer>
        <div class="dialog-footer-custom">
          <el-button @click="dialogVisible = false" size="large" class="cancel-btn">
            <el-icon><Close /></el-icon>
            取消
          </el-button>
          <el-button type="primary" @click="handleSave" size="large" class="save-btn">
            <el-icon><Check /></el-icon>
            {{ dialogType === 'add' ? '立即创建' : '保存修改' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 添加导入对话框 -->
    <el-dialog
      title="批量导入员工"
      v-model="importDialogVisible"
      width="500px"
    >
      <el-upload
        class="upload-demo"
        drag
        action="#"
        :auto-upload="false"
        :on-change="handleFileChange"
        :before-upload="beforeUpload"
        :file-list="fileList"
        accept=".xlsx,.xls"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            只能上传 xlsx/xls 文件，且不超过 10MB
            <el-button type="primary" link @click="downloadTemplate">
              下载模板
            </el-button>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="importDialogVisible = false">取消</el-button>
          <el-button 
            type="primary" 
            @click="submitImport"
            :loading="importing"
            :disabled="!fileList.length"
          >
            开始导入
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 批量操作对话框 -->
    <el-dialog
      :title="batchDialogType === 'restaurant' ? '分配到餐厅' : batchDialogType === 'window' ? '分配到窗口' : '更新状态'"
      v-model="batchDialogVisible"
      width="500px"
    >
      <el-form :model="batchForm" label-width="110px" :rules="batchFormRules" class="batch-form" ref="batchFormRef">
        <div class="form-group">
          <div class="group-header">
            <el-icon class="group-icon"><Shop /></el-icon>
            <span class="group-title">{{ batchDialogType === 'restaurant' ? '餐厅' : batchDialogType === 'window' ? '窗口' : '状态' }}</span>
          </div>
          <div class="form-row">
            <el-form-item label="选择" prop="value">
              <el-select v-model="batchForm.value" placeholder="请选择">
                <el-option
                  v-for="item in batchOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </div>
        </div>
      </el-form>
      <template #footer>
        <div class="dialog-footer-custom">
          <el-button @click="batchDialogVisible = false" size="large" class="cancel-btn">
            <el-icon><Close /></el-icon>
            取消
          </el-button>
          <el-button type="primary" @click="handleBatchSave" size="large" class="save-btn">
            <el-icon><Check /></el-icon>
            {{ batchDialogType === 'restaurant' ? '保存' : batchDialogType === 'window' ? '保存' : '保存' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { 
  Plus, Upload, Download, Search, Refresh, UploadFilled, 
  Edit, Delete, Document, User, Briefcase, Setting, UserFilled, 
  Phone, Message, Shop, Dish, Service, Coin, CircleCheckFilled, 
  CircleCloseFilled, Close, Check, Male, Female, CreditCard, Lock,
  Tools, ArrowDown
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as XLSX from 'xlsx'
import { useUserStore } from '@/stores/user'
import { staffAPI } from '@/api/staff'
import ExcelJS from 'exceljs'

const userStore = useUserStore()

// 搜索表单
const searchForm = ref({
  name: '',
  email: '',
  gender: '',
  restaurantId: '',
  windowId: '',
  status: ''
})

// 窗口选项
const windows = ref([])
const restaurants = ref([])
const filteredWindows = ref([])
const searchFilteredWindows = ref([])

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 员工列表数据
const staffList = ref([])

// 表格选择项
const multipleSelection = ref([])
const staffTableRef = ref(null)

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add')
const staffForm = ref({
  realName: '',
  phone: '',
  email: '',
  gender: 1,
  idCard: '',
  restaurantId: null,
  windowId: '',
  hireDate: '',
  salary: 0,
  status: 1
})

// 修改状态选项配置（支持数字和字符串）
const statusOptions = [
  { label: '在职', value: 1, type: 'success' },
  { label: '禁用', value: 0, type: 'danger' }
]

// 性别选项配置
const genderOptions = [
  { label: '男', value: 1, type: 'primary', icon: 'Male' },
  { label: '女', value: 2, type: 'success', icon: 'Female' }
]

// 获取窗口标签文本
const getWindowLabel = (value) => {
  const window = windows.value.find(w => w.value === value)
  return window ? window.label : value
}

// 获取性别标签文本
const getGenderLabel = (value) => {
  console.log('=== 性别标签映射详细信息 ===')
  console.log('原始性别值:', value, '类型:', typeof value)
  
  // 处理null、undefined、空字符串等边界情况
  if (value === null || value === undefined || value === '') {
    console.log('检测到空值，默认返回"未知"')
    console.log('========================')
    return '未知'
  }
  
  // 确保value是数字类型，处理各种输入格式
  let numericValue
  if (typeof value === 'string') {
    numericValue = parseInt(value.trim())
    // 如果parseInt返回NaN，使用0作为默认值
    if (isNaN(numericValue)) {
      numericValue = 0
    }
  } else if (typeof value === 'boolean') {
    // 警告：如果仍然收到boolean类型，说明后端修复未生效
    console.warn('警告：仍然收到boolean类型的gender值，后端修复可能未生效')
    // 临时处理：由于MyBatis将所有非0整数转换为true，无法区分1和2
    // 这种情况下返回"数据异常"提示
    console.log('========================')
    return '数据异常(boolean)'
  } else {
    numericValue = Number(value)
    // 如果转换失败，使用0作为默认值
    if (isNaN(numericValue)) {
      numericValue = 0
    }
  }
  
  console.log('转换后性别数字值:', numericValue, '类型:', typeof numericValue)
  
  const gender = genderOptions.find(g => g.value === numericValue)
  console.log('性别查找结果:', gender)
  
  const result = gender ? gender.label : (numericValue === 1 ? '男' : numericValue === 2 ? '女' : '未知')
  console.log('最终性别标签:', result)
  console.log('========================')
  return result
}

// 获取性别类型
const getGenderType = (value) => {
  const numericValue = typeof value === 'string' ? parseInt(value) : value
  const gender = genderOptions.find(g => g.value === numericValue)
  return gender ? gender.type : 'info'
}

// 获取餐厅标签文本
const getRestaurantLabel = (restaurantId) => {
  const restaurant = restaurants.value.find(r => r.id === restaurantId)
  return restaurant ? restaurant.name : '未知餐厅'
}

// 获取搜索窗口标签文本
const getSearchWindowLabel = (windowId) => {
  const window = searchFilteredWindows.value.find(w => w.id === windowId)
  return window ? window.name : '未知窗口'
}

// 处理搜索餐厅变化
const handleSearchRestaurantChange = async (restaurantId) => {
  // 清空窗口选择
  searchForm.value.windowId = ''
  
  if (restaurantId) {
    // 根据餐厅ID获取窗口列表
    try {
      const response = await staffAPI.getWindows({ restaurantId })
      if (response && response.code === 200) {
        searchFilteredWindows.value = response.data || []
      } else {
        searchFilteredWindows.value = []
      }
    } catch (error) {
      console.error('获取窗口列表失败:', error)
      searchFilteredWindows.value = []
    }
  } else {
    searchFilteredWindows.value = []
  }
}

// 处理清除餐厅
const handleClearRestaurant = () => {
  searchForm.value.restaurantId = ''
  searchForm.value.windowId = ''
  searchFilteredWindows.value = []
}

// 日期格式转换函数（用于表单输入）
const formatDateForInput = (dateValue) => {
  if (!dateValue) return ''
  
  try {
    // 如果是字符串，尝试解析
    if (typeof dateValue === 'string') {
      let date
      
      // 处理ISO 8601格式 (例如：2025-06-08T16:00:00.000+00:00)
      if (dateValue.includes('T') && (dateValue.includes('+') || dateValue.includes('Z'))) {
        date = new Date(dateValue)
      } else {
        // 处理其他日期格式，统一分隔符为-
        const dateStr = dateValue.replace(/[.\-\/]/g, '-')
        date = new Date(dateStr)
      }
      
      if (isNaN(date.getTime())) {
        console.warn('无法解析日期:', dateValue)
        return ''
      }
      
      // 返回YYYY-MM-DD格式（Element Plus日期选择器需要的格式）
      return date.toISOString().split('T')[0]
    }
    
    // 如果是Date对象
    if (dateValue instanceof Date && !isNaN(dateValue.getTime())) {
      return dateValue.toISOString().split('T')[0]
    }
    
    console.warn('未知的日期格式:', dateValue, typeof dateValue)
    return ''
  } catch (error) {
    console.error('日期格式转换错误:', error, '原始值:', dateValue)
    return ''
  }
}

// 获取状态标签文本
const getStatusLabel = (value) => {
  console.log('=== 状态标签映射详细信息 ===')
  console.log('原始值:', value, '类型:', typeof value)
  
  // 处理null、undefined、空字符串等边界情况
  if (value === null || value === undefined || value === '') {
    console.log('检测到空值，默认返回"禁用"')
    console.log('========================')
    return '禁用'
  }
  
  // 确保value是数字类型，处理各种输入格式
  let numericValue
  if (typeof value === 'string') {
    numericValue = parseInt(value.trim())
    // 如果parseInt返回NaN，使用0作为默认值
    if (isNaN(numericValue)) {
      numericValue = 0
    }
  } else if (typeof value === 'boolean') {
    // 修复boolean映射：MyBatis将Integer字段转换为boolean
    // 后端status=1(在职)→前端boolean=true，后端status=0(禁用)→前端boolean=false
    numericValue = value ? 1 : 0
  } else {
    numericValue = Number(value)
    // 如果转换失败，使用0作为默认值
    if (isNaN(numericValue)) {
      numericValue = 0
    }
  }
  
  console.log('转换后数字值:', numericValue, '类型:', typeof numericValue)
  console.log('可用状态选项:', statusOptions)
  
  // 在statusOptions中查找匹配的状态
  const status = statusOptions.find(s => s.value === numericValue)
  console.log('查找结果:', status)
  
  // 如果找到匹配项，返回对应标签；否则使用备用映射
  let label
  if (status) {
    label = status.label
  } else {
    // 备用映射：1=在职，0=禁用，其他=未知
    if (numericValue === 1) {
      label = '在职'
    } else if (numericValue === 0) {
      label = '禁用'
    } else {
      label = '未知'
    }
  }
  
  console.log('最终状态标签:', label)
  console.log('========================')
  return label
}

// 获取状态类型
const getStatusType = (value) => {
  const status = statusOptions.find(s => s.value === value)
  return status ? status.type : 'info'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const statusOption = statusOptions.find(s => s.value === status)
  return statusOption ? statusOption.type : 'info'
}



// 处理搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchStaffList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    name: '',
    email: '',
    gender: '',
    restaurantId: '',
    windowId: '',
    status: ''
  }
  searchFilteredWindows.value = []
  currentPage.value = 1
  fetchStaffList()
}

// 处理添加
const handleAdd = () => {
  dialogType.value = 'add'
  staffForm.value = {
    username: '',
    password: '',
    realName: '',
    phone: '',
    email: '',
    gender: 1,
    idCard: '',
    restaurantId: null,
    windowId: '',
    hireDate: '',
    salary: 0,
    status: 1
  }
  dialogVisible.value = true
}

// 处理编辑
const handleEdit = async (row) => {
  try {
    dialogType.value = 'edit'
    
    // 显示加载状态
    const loadingMessage = ElMessage({
      message: '正在加载员工详情...',
      type: 'info',
      duration: 0 // 持续显示直到手动关闭
    })
    
    // 调用后端API获取完整的员工详情
    const response = await staffAPI.getStaffDetail(row.id)
    
    // 关闭加载消息
    loadingMessage.close()
    
    if (response && response.code === 200) {
      const staffDetail = response.data
      console.log('员工详情数据:', staffDetail)
      
      // 映射后端字段名到前端表单字段名
      staffForm.value = {
        id: staffDetail.id,
        realName: staffDetail.realName || staffDetail.real_name || '',
        phone: staffDetail.phone || '',
        email: staffDetail.email || '',
        gender: staffDetail.gender || 1,
        idCard: staffDetail.idCard || staffDetail.id_card || '',
        restaurantId: staffDetail.restaurantId || staffDetail.restaurant_id || null,
        windowId: staffDetail.windowId || staffDetail.window_id || '',
        hireDate: formatDateForInput(staffDetail.hireDate || staffDetail.hire_date),
        salary: staffDetail.salary || 0,
        status: staffDetail.status !== undefined ? staffDetail.status : 1
      }
      
      console.log('映射后的表单数据:', staffForm.value)
      
      // 如果选择了餐厅，需要加载对应的窗口列表
      if (staffForm.value.restaurantId) {
        await handleRestaurantChange(staffForm.value.restaurantId)
      }
      
      dialogVisible.value = true
    } else {
      console.error('获取员工详情失败:', response?.message || '未知错误')
      ElMessage.error('获取员工详情失败：' + (response?.message || '未知错误'))
      
      // 如果获取详情失败，仍然尝试使用列表数据
      staffForm.value = {
        id: row.id,
        realName: row.real_name || row.realName || '',
        phone: row.phone || '',
        email: row.email || '',
        gender: row.gender || 1,
        idCard: row.idCard || row.id_card || '',
        restaurantId: row.restaurant_id || row.restaurantId || null,
        windowId: row.window_id || row.windowId || '',
        hireDate: formatDateForInput(row.hire_date || row.hireDate),
        salary: row.salary || 0,
        status: row.status !== undefined ? row.status : 1
      }
      
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('编辑员工失败:', error)
    ElMessage.error('加载员工信息失败：' + (error.message || '未知错误'))
    
    // 出错时仍然尝试使用列表数据作为备选方案
    staffForm.value = {
      id: row.id,
      realName: row.real_name || row.realName || '',
      phone: row.phone || '',
      email: row.email || '',
      gender: row.gender || 1,
      idCard: row.idCard || row.id_card || '',
      restaurantId: row.restaurant_id || row.restaurantId || null,
      windowId: row.window_id || row.windowId || '',
      hireDate: formatDateForInput(row.hire_date || row.hireDate),
      salary: row.salary || 0,
      status: row.status !== undefined ? row.status : 1
    }
    
    dialogVisible.value = true
  }
}



// 处理删除
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除员工 ${row.name} 吗？此操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async () => {
      try {
        const { code, message } = await staffAPI.deleteStaff(row.id)
        if (code === 200) {
          ElMessage.success(message || '删除成功')
          fetchStaffList()
        } else {
          ElMessage.error(message || '删除失败')
        }
      } catch (error) {
        console.error('删除失败:', error)
        ElMessage.error('删除失败')
      }
    })
    .catch(() => {})
}

// 处理保存
const handleSave = async () => {
  try {
    if (dialogType.value === 'add') {
      const { code, message } = await staffAPI.createStaff(staffForm.value)
      if (code === 200) {
        ElMessage.success(message || '添加成功')
        dialogVisible.value = false
        fetchStaffList()
      } else {
        ElMessage.error(message || '添加失败')
      }
    } else {
      const { code, message } = await staffAPI.updateStaff(staffForm.value.id, staffForm.value)
      if (code === 200) {
        ElMessage.success(message || '修改成功')
        dialogVisible.value = false
        fetchStaffList()
      } else {
        ElMessage.error(message || '修改失败')
      }
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

// 处理导入
const handleImport = () => {
  importDialogVisible.value = true
  fileList.value = []
}

// 处理导出
const handleExport = async () => {
  try {
    ElMessage.info('正在准备导出数据...')
    const params = { ...searchForm.value, exportAll: true }
    console.log('导出请求参数:', params)
    await staffAPI.export(params)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出错误:', error)
    ElMessage.error(`导出失败: ${error.message || '未知错误'}`)
  }
}

// 上传相关处理函数
const beforeUpload = (file) => {
  const isExcel = /\.(xlsx|xls)$/.test(file.name.toLowerCase())
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isExcel) {
    ElMessage.error('只能上传 Excel 文件!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB!')
    return false
  }
  return true
}

// 处理文件变化
const handleFileChange = (file) => {
  fileList.value = [file.raw]
}

// 下载模板
const downloadTemplate = async () => {
  try {
    ElMessage.info('正在准备下载模板...')
    await staffAPI.downloadTemplate()
    // http.download方法成功执行就表示下载成功
    ElMessage.success('模板下载成功')
  } catch (error) {
    console.error('模板下载失败:', error)
    ElMessage.error('模板下载失败: ' + (error.message || '服务器错误'))
    
    // 使用前端生成的模板作为备选方案
    ElMessage.info('将生成本地备用模板...')
    generateTemplateLocally()
  }
}

// 本地生成模板的备选方案
const generateTemplateLocally = () => {
  try {
    // 创建工作簿
    const workbook = new ExcelJS.Workbook()
    const worksheet = workbook.addWorksheet('员工数据')
    
    // 设置表头（与后端模板一致）
    worksheet.columns = [
      { header: '员工姓名*', key: 'name', width: 15 },
      { header: '身份证号*', key: 'idCard', width: 20 },
      { header: '手机号*', key: 'phone', width: 20 },
      { header: '邮箱', key: 'email', width: 25 },
      { header: '性别*', key: 'gender', width: 10 },
      { header: '所属餐厅', key: 'restaurant', width: 20 },
      { header: '所属楼层', key: 'floor', width: 15 },
      { header: '所属窗口', key: 'window', width: 15 },
      { header: '入职状态*', key: 'status', width: 15 }
    ]
    
    // 设置样式
    worksheet.getRow(1).font = { bold: true }
    
    // 导出文件
    workbook.xlsx.writeBuffer().then(buffer => {
      const blob = new Blob([buffer], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = '员工导入模板.xlsx'
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
      ElMessage.success('本地模板生成成功')
    })
  } catch (error) {
    console.error('本地生成模板失败:', error)
    ElMessage.error('本地生成模板失败')
  }
}

// 读取Excel文件
const readExcelFile = (file) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = (e) => {
      try {
        const data = e.target.result
        const workbook = XLSX.read(data, { type: 'array' })
        const firstSheetName = workbook.SheetNames[0]
        const worksheet = workbook.Sheets[firstSheetName]
        const jsonData = XLSX.utils.sheet_to_json(worksheet, { header: 1 })
        
        // 移除表头
        jsonData.shift()
        resolve(jsonData)
      } catch (error) {
        reject(new Error('文件解析失败'))
      }
    }
    reader.onerror = () => reject(new Error('文件读取失败'))
    reader.readAsArrayBuffer(file)
  })
}



// 完善导入数据验证
const validateImportData = (data) => {
  if (!data || !data.length) {
    ElMessage.error('文件内容为空')
    return false
  }
  
  // 验证每行数据
  const isValid = data.every((row, index) => {
    console.log(`验证第 ${index + 1} 行数据:`, row)
    
    // 检查字段数量（应该是9个字段）
    if (row.length !== 9) {
      ElMessage.error(`第 ${index + 2} 行数据格式不正确，应包含9个字段，实际包含${row.length}个字段`)
      return false
    }
    
    // 验证员工姓名（第1个字段，必填）
    if (!row[0] || row[0].toString().trim().length < 2 || row[0].toString().trim().length > 20) {
      ElMessage.error(`第 ${index + 2} 行员工姓名长度应在2-20个字符之间`)
      return false
    }
    
    // 验证身份证号（第2个字段，必填）
    const idCard = row[1] ? row[1].toString().trim() : ''
    if (!idCard) {
      ElMessage.error(`第 ${index + 2} 行身份证号不能为空`)
      return false
    }
    if (!/^[1-9]\d{5}(18|19|20)\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/.test(idCard)) {
      ElMessage.error(`第 ${index + 2} 行身份证号格式不正确`)
      return false
    }
    
    // 验证手机号（第3个字段，必填）
    const phone = row[2] ? row[2].toString().trim() : ''
    if (!phone) {
      ElMessage.error(`第 ${index + 2} 行手机号不能为空`)
      return false
    }
    if (!/^1[3-9]\d{9}$/.test(phone)) {
      ElMessage.error(`第 ${index + 2} 行手机号格式不正确`)
      return false
    }
    
    // 验证邮箱（第4个字段，选填）
    const email = row[3] ? row[3].toString().trim() : ''
    if (email && !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(email)) {
      ElMessage.error(`第 ${index + 2} 行邮箱格式不正确`)
      return false
    }
    
    // 验证性别（第5个字段，必填）
    const gender = row[4] ? row[4].toString().trim() : ''
    if (!gender) {
      ElMessage.error(`第 ${index + 2} 行性别不能为空`)
      return false
    }
    const validGenders = ['男', '女']
    if (!validGenders.includes(gender)) {
      ElMessage.error(`第 ${index + 2} 行性别只能是"男"或"女"`)
      return false
    }
    
    // 验证所属餐厅（第6个字段，选填）
    const restaurant = row[5] ? row[5].toString().trim() : ''
    // 如果填写了餐厅名称，可以进一步验证餐厅是否存在（暂时跳过）
    
    // 验证所属楼层（第7个字段，选填）
    const floor = row[6] ? row[6].toString().trim() : ''
    // 楼层可以为空或任意文本
    
    // 验证所属窗口（第8个字段，选填）
    const window = row[7] ? row[7].toString().trim() : ''
    // 窗口可以为空或任意文本
    
    // 验证入职状态（第9个字段，必填）
    const status = row[8] ? row[8].toString().trim() : ''
    if (!status) {
      ElMessage.error(`第 ${index + 2} 行入职状态不能为空`)
      return false
    }
    const validStatuses = ['在职', '禁用']
    if (!validStatuses.includes(status)) {
      ElMessage.error(`第 ${index + 2} 行入职状态只能是"在职"或"禁用"`)
      return false
    }
    
    return true
  })
  
  return isValid
}

// 修改提交导入
const submitImport = async () => {
  if (!fileList.value.length) return
  
  importing.value = true
  const file = fileList.value[0]
  
  try {
    const data = await readExcelFile(file)
    // 验证数据格式
    if (validateImportData(data)) {
      // 直接传递file对象给batchImport方法，让它自己处理FormData创建
      const { code, message, data: importResult } = await staffAPI.batchImport(file)
      
      if (code === 200) {
        ElMessage.success(message || `成功导入 ${importResult?.success || data.length} 条数据`)
        importDialogVisible.value = false
        fetchStaffList() // 刷新列表
      } else {
        ElMessage.error(message || '导入失败')
      }
    }
  } catch (error) {
    ElMessage.error('导入失败：' + error.message)
  } finally {
    importing.value = false
    fileList.value = []
  }
}

// 获取员工列表
const fetchStaffList = async () => {
  try {
    console.log('=== 员工列表筛选参数详细调试 ===');
    console.log('当前页码:', currentPage.value);
    console.log('每页条数:', pageSize.value);
    console.log('搜索表单完整数据:', searchForm.value);
    console.log('筛选参数类型检查:');
    console.log('- 姓名关键词:', searchForm.value.name, '类型:', typeof searchForm.value.name);
    console.log('- 邮箱:', searchForm.value.email, '类型:', typeof searchForm.value.email);
    console.log('- 性别:', searchForm.value.gender, '类型:', typeof searchForm.value.gender);
    console.log('- 餐厅ID:', searchForm.value.restaurantId, '类型:', typeof searchForm.value.restaurantId);
    console.log('- 窗口ID:', searchForm.value.windowId, '类型:', typeof searchForm.value.windowId);
    console.log('- 状态:', searchForm.value.status, '类型:', typeof searchForm.value.status);
    console.log('================================');
    
    const response = await staffAPI.getStaffList({
      page: currentPage.value,
      limit: pageSize.value,
      keyword: searchForm.value.name,
      email: searchForm.value.email,
      gender: searchForm.value.gender,
      restaurantId: searchForm.value.restaurantId,
      windowId: searchForm.value.windowId,
      status: searchForm.value.status
    });
    
    console.log('员工列表API响应:', response);
    
    if (response && response.code === 200) {
      // 添加详细的数据结构调试
      console.log('=== 后端返回数据结构调试 ===');
      console.log('response.data:', response.data);
      console.log('response.data.total:', response.data?.total, '类型:', typeof response.data?.total);
      console.log('response.data.records:', response.data?.records);
      console.log('response.data.records长度:', response.data?.records?.length);
      console.log('==========================');
      
      // 确保员工列表数据格式正确
      const staffRecords = response.data?.records || response.data?.list || [];
      console.log('原始后端数据示例:', staffRecords[0]);
      console.log('是否应用前端分页:', !response.data?.records);
      
      // 如果后端返回的不是records格式（分页格式），则手动应用前端分页
      let processedRecords = staffRecords;
      if (!response.data?.records && staffRecords.length > pageSize.value) {
        // 手动前端分页
        const startIndex = (currentPage.value - 1) * pageSize.value;
        const endIndex = startIndex + pageSize.value;
        processedRecords = staffRecords.slice(startIndex, endIndex);
        console.log('已应用前端分页，当前页数据条数:', processedRecords.length);
      }
      
      staffList.value = processedRecords.map(staff => {
        // 修复餐厅名称显示：优先使用restaurant_name，如为null则显示"未分配"
        const restaurantName = staff.restaurant_name || '未分配';
        
        // 修复状态显示：确保正确映射status字段
        const statusValue = staff.status;
        
        // 详细记录映射过程
        const mappedStaff = {
          id: staff.id || '未知',
          staff_id: staff.staffId || staff.staff_id || '-',
          real_name: staff.realName || staff.real_name || '未知',
          name: staff.realName || staff.real_name || '未知', // 兼容显示
          phone: staff.phone || '-',
          email: staff.email || '-',
          gender: staff.gender || null,
          idCard: staff.idCard || staff.id_card || '-',
          window_id: staff.windowId || staff.window_id || null,
          window_name: staff.window_name || '未分配',
          restaurant_id: staff.restaurantId || staff.restaurant_id || null,
          restaurant_name: restaurantName,
          floor_name: staff.floor_name || '未分配',
          salary: staff.salary || 0,
          hire_date: staff.hireDate || staff.hire_date || '-',
          status: statusValue,
          created_at: staff.createdAt || staff.created_at || '-',
          avatar: staff.avatar || '' // 默认头像
        };
        
        return mappedStaff;
      });
      
      // 确保total总数正确
      total.value = response.data?.total || staffRecords.length || 0;
      console.log('=== total赋值调试 ===');
      console.log('response.data?.total:', response.data?.total);
      console.log('staffRecords.length:', staffRecords.length);
      console.log('最终赋值给total.value:', total.value);
      console.log('==================');
      console.log('员工列表数据已更新，条数:', staffList.value.length);
      console.log('映射后的员工数据示例:', staffList.value[0]);
    } else {
      console.error('获取员工列表失败:', response?.message || '未知错误');
      ElMessage.error('获取员工列表失败');
      // 设置空数据
      staffList.value = [];
      total.value = 0;
    }
  } catch (error) {
    console.error('获取员工列表失败:', error);
    ElMessage.error('获取员工列表失败：' + (error.message || '未知错误'));
    // 设置空数据
    staffList.value = [];
    total.value = 0;
  }
};

// 获取窗口列表
const fetchWindows = async () => {
  try {
    console.log('正在获取窗口列表');
    const response = await staffAPI.getWindows({});
    console.log('窗口列表API响应:', response);
    
    if (response && response.code === 200) {
      // 确保窗口数据格式正确，转换为页面所需格式
      windows.value = (response.data || []).map(window => ({
        label: window.name || '未命名窗口',
        value: window.id || 0
      }));
      console.log('窗口列表数据已更新，条数:', windows.value.length);
    } else {
      console.error('获取窗口列表失败:', response?.message || '未知错误');
      // 使用默认窗口列表作为备选方案
      windows.value = [
        { label: '1号窗口', value: 'window1' },
        { label: '2号窗口', value: 'window2' },
        { label: '3号窗口', value: 'window3' }
      ];
    }
  } catch (error) {
    console.error('获取窗口列表失败:', error);
    // 使用默认窗口列表作为备选方案
    windows.value = [
      { label: '1号窗口', value: 'window1' },
      { label: '2号窗口', value: 'window2' },
      { label: '3号窗口', value: 'window3' }
    ];
  }
};

// 导入相关
const importDialogVisible = ref(false)
const fileList = ref([])
const importing = ref(false)

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1 // 切换每页显示数量时重置为第一页
  fetchStaffList()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  window.scrollTo({ top: 0, behavior: 'smooth' }) // 添加平滑滚动
  fetchStaffList()
}

// 表单验证规则
const staffFormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入员工姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在2到20个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  idCard: [
    { pattern: /^[1-9]\d{5}(18|19|20)\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/, message: '请输入正确的身份证号', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择工作状态', trigger: 'change' }
  ]
}

// 添加餐厅变化处理函数
const handleRestaurantChange = async (restaurantId) => {
  // 清空窗口选择
  staffForm.value.windowId = ''
  
  if (restaurantId) {
    // 根据餐厅ID获取窗口列表
    try {
      const response = await staffAPI.getWindows({ restaurantId })
      if (response && response.code === 200) {
        filteredWindows.value = response.data || []
      } else {
        filteredWindows.value = []
      }
    } catch (error) {
      console.error('获取窗口列表失败:', error)
      filteredWindows.value = []
    }
  } else {
    filteredWindows.value = []
  }
}

// 修改获取餐厅列表方法
const fetchRestaurants = async () => {
  try {
    const response = await staffAPI.getRestaurants()
    if (response && response.code === 200) {
      restaurants.value = response.data || []
    } else {
      console.error('获取餐厅列表失败:', response?.message || '未知错误')
      restaurants.value = []
    }
  } catch (error) {
    console.error('获取餐厅列表失败:', error)
    restaurants.value = []
  }
}

// 在初始化数据时获取餐厅列表
const initData = async () => {
  console.log('开始初始化员工管理页面数据')
  try {
    // 获取餐厅列表
    await fetchRestaurants()
    
    // 如果搜索表单中已经设置了餐厅ID，加载对应的窗口列表
    if (searchForm.value.restaurantId) {
      await handleSearchRestaurantChange(searchForm.value.restaurantId);
    }
    
    // 先获取窗口列表
    await fetchWindows()
    
    // 确保窗口列表有数据
    if (!windows.value || windows.value.length === 0) {
      console.warn('窗口列表为空，使用默认窗口数据')
      windows.value = [
        { label: '1号窗口 (默认)', value: 'window1' },
        { label: '2号窗口 (默认)', value: 'window2' },
        { label: '3号窗口 (默认)', value: 'window3' }
      ]
    } else {
      console.log('窗口列表获取成功，数量:', windows.value.length)
    }
    
    // 再获取员工列表
    await fetchStaffList()
    
    console.log('员工管理页面数据初始化完成, 员工列表数量:', staffList.value.length)
  } catch (error) {
    console.error('初始化数据失败:', error)
    ElMessage.error('数据加载失败，请刷新页面重试')
    
    // 出错时加载默认数据
    restaurants.value = []
    windows.value = [
      { label: '1号窗口 (默认)', value: 'window1' },
      { label: '2号窗口 (默认)', value: 'window2' },
      { label: '3号窗口 (默认)', value: 'window3' }
    ]
    
    staffList.value = []
    total.value = 0
  }
}

// 在组件挂载时初始化数据
onMounted(() => {
  // 检查URL查询参数，判断是否需要预设餐厅筛选条件
  const urlParams = new URLSearchParams(window.location.search);
  const restaurantId = urlParams.get('restaurantId');
  const restaurantName = urlParams.get('restaurantName');
  
  if (restaurantId) {
    // 如果URL中包含餐厅ID，预设筛选条件
    console.log(`从URL参数中检测到餐厅ID: ${restaurantId}, 餐厅名称: ${restaurantName}`);
    
    // 显示筛选提示
    if (restaurantName) {
      ElMessage.info(`正在显示"${restaurantName}"的员工列表`);
    }
    
    // 将餐厅ID设置到搜索表单中
    searchForm.value.restaurantId = restaurantId;
  }
  
  // 初始化数据
  initData();
});

// 处理头像加载错误
const handleAvatarError = (e) => {
  // 如果头像加载失败，使用默认头像
  e.target.src = 'https://cube.elemecdn.com/9/c2/f0ee8a3c7c9638a54940382568c9dpng.png'
}

// 处理表格选择项变化
const handleSelectionChange = (selection) => {
  multipleSelection.value = selection;
}

// 批量操作相关变量
const batchRestaurantId = ref(null)
const batchWindowId = ref(null)
const batchStatusValue = ref(1)
const batchDialogVisible = ref(false)
const batchDialogType = ref('') // 'restaurant', 'window', 'status'
const batchForm = ref({
  value: ''
})
const batchFormRef = ref(null)
const batchFormRules = {
  value: [
    { required: true, message: '请选择必填项', trigger: 'change' }
  ]
}

// 批量操作选项计算属性
const batchOptions = computed(() => {
  if (batchDialogType.value === 'restaurant') {
    // 返回餐厅选项
    return restaurants.value.map(item => ({
      label: item.name,
      value: item.id
    }));
  } else if (batchDialogType.value === 'window') {
    // 根据选择的餐厅返回窗口选项
    if (!batchRestaurantId.value) return [];
    
    // 加载指定餐厅的窗口
    const options = filteredWindows.value.map(item => ({
      label: item.name,
      value: item.id
    }));
    
    return options;
  } else if (batchDialogType.value === 'status') {
    // 返回状态选项
    return statusOptions.map(item => ({
      label: item.label,
      value: item.value
    }));
  }
  return [];
})

// 处理批量保存操作
const handleBatchSave = async () => {
  if (!batchForm.value.value) {
    ElMessage.warning('请选择必填项');
    return;
  }
  
  try {
    const selectedIds = multipleSelection.value.map(item => item.id);
    
    if (batchDialogType.value === 'restaurant') {
      // 批量分配餐厅
      const restaurantId = batchForm.value.value;
      
      // 调用API进行批量更新
      const updatePromises = selectedIds.map(id => {
        return staffAPI.updateStaff(id, { restaurantId, windowId: null });
      });
      
      await Promise.all(updatePromises);
      
      // 更新成功后更新批量操作状态
      batchRestaurantId.value = restaurantId;
      ElMessage.success(`成功将${selectedIds.length}名员工分配到餐厅`);
    } else if (batchDialogType.value === 'window') {
      // 批量分配窗口
      const windowId = batchForm.value.value;
      
      // 调用API进行批量更新
      const updatePromises = selectedIds.map(id => {
        return staffAPI.updateStaff(id, { windowId, restaurantId: batchRestaurantId.value });
      });
      
      await Promise.all(updatePromises);
      
      ElMessage.success(`成功将${selectedIds.length}名员工分配到窗口`);
    } else if (batchDialogType.value === 'status') {
      // 批量更新状态
      const status = batchForm.value.value;
      
      // 调用API进行批量状态更新
      const updatePromises = selectedIds.map(id => {
        return staffAPI.updateStaffStatus(id, status);
      });
      
      await Promise.all(updatePromises);
      
      ElMessage.success(`成功更新${selectedIds.length}名员工状态`);
    }
    
    // 关闭对话框并刷新列表
    batchDialogVisible.value = false;
    fetchStaffList();
  } catch (error) {
    console.error('批量操作失败:', error);
    ElMessage.error('批量操作失败: ' + (error.message || '未知错误'));
  }
}

// 清除表格选择
const clearSelection = () => {
  staffTableRef.value?.clearSelection();
}

// 处理批量操作命令
const handleBatchCommand = (command) => {
  if (!multipleSelection.value || multipleSelection.value.length === 0) {
    ElMessage.warning('请先选择员工');
    return;
  }

  switch (command) {
    case 'assignRestaurant':
      batchDialogType.value = 'restaurant';
      batchRestaurantId.value = null;
      batchWindowId.value = null;
      batchDialogVisible.value = true;
      break;
    case 'assignWindow':
      // 检查是否已经选择了餐厅
      if (!batchRestaurantId.value) {
        ElMessage.warning('请先进行"分配到餐厅"操作');
        return;
      }
      batchDialogType.value = 'window';
      batchWindowId.value = null;
      batchDialogVisible.value = true;
      break;
    case 'updateStatus':
      batchDialogType.value = 'status';
      batchStatusValue.value = 1; // 默认设为在职
      batchDialogVisible.value = true;
      break;
    case 'delete':
      confirmBatchDelete();
      break;
    default:
      break;
  }
}

// 确认批量删除
const confirmBatchDelete = () => {
  if (!multipleSelection.value || multipleSelection.value.length === 0) {
    return;
  }

  const count = multipleSelection.value.length;
  const ids = multipleSelection.value.map(item => item.id);

  ElMessageBox.confirm(
    `确定要删除选中的 ${count} 名员工吗？此操作不可恢复！`,
    '批量删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const { code, message } = await staffAPI.batchDeleteStaff(ids);
      if (code === 200) {
        ElMessage.success(message || `成功删除 ${count} 名员工`);
        clearSelection();
        fetchStaffList(); // 刷新列表
      } else {
        ElMessage.error(message || '批量删除失败');
      }
    } catch (error) {
      console.error('批量删除失败:', error);
      ElMessage.error('批量删除失败: ' + (error.message || '未知错误'));
    }
  }).catch(() => {});
}

// 是否显示统计卡片
const showStatistics = ref(true)

// 统计数据计算属性
const totalStaff = computed(() => staffList.value.length)

const activeStaff = computed(() => 
  staffList.value.filter(staff => staff.status === 1 || staff.status === true).length
)

const restaurantDistribution = computed(() => {
  const distribution = {};
  staffList.value.forEach(staff => {
    if (staff.restaurant_id) {
      if (!distribution[staff.restaurant_id]) {
        distribution[staff.restaurant_id] = {
          id: staff.restaurant_id,
          name: staff.restaurant_name || '未命名餐厅',
          count: 0
        };
      }
      distribution[staff.restaurant_id].count++;
    }
  });
  return Object.values(distribution);
})

const staffWithoutWindow = computed(() => 
  staffList.value.filter(staff => 
    (staff.status === 1 || staff.status === true) && 
    staff.restaurant_id && 
    !staff.window_id
  ).length
)
</script>

<style scoped>
.staff-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 64px);
}

.filter-card {
  margin-bottom: 24px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: box-shadow 0.3s ease;
}

.filter-card:hover {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
}

.filter-card :deep(.el-card__header) {
  padding: 20px 24px;
  border-bottom: 1px solid #ebeef5;
  background-color: #f9fafc;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2f3d;
  display: flex;
  align-items: center;
}

.header-content .right {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.action-button {
  padding: 10px 16px;
  font-weight: 500;
  border-radius: 8px;
  transition: all 0.3s;
  font-size: 14px;
}

.action-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}

.search-form {
  background-color: #ffffff;
  padding: 24px;
  border-radius: 8px;
}

.search-form-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 16px;
}

.search-conditions {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  flex: 1;
}

.search-buttons {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.filter-wrapper {
  width: 100%;
}

.tag-wrapper {
  margin-top: 8px;
}

.el-form-item {
  margin-bottom: 0;
  min-width: 280px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
}

.filter-tag {
  width: 100%;
  padding: 0 12px;
  height: 32px;
  line-height: 30px;
  font-size: 13px;
  border-radius: 6px;
}

.staff-table {
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: box-shadow 0.3s ease;
}

.staff-table:hover {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
}

.staff-table :deep(.el-card__body) {
  padding: 0;
}

.custom-table {
  --el-table-header-text-color: #1f2f3d;
  --el-table-header-bg-color: #f5f7fa;
  --el-table-row-hover-bg-color: #f9fafc;
  --el-table-border-color: #ebeef5;
  margin-bottom: 0;
}

.custom-table :deep(th) {
  font-weight: 600;
  font-size: 14px;
  padding: 16px 12px;
  background-color: #f5f7fa;
}

.custom-table :deep(td) {
  padding: 16px 12px;
  vertical-align: middle;
  line-height: 1.5;
}

.staff-info {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px 0;
}

.staff-avatar {
  border: 2px solid #ebeef5;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  flex-shrink: 0;
}

.info-detail {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
  min-width: 0; /* 确保文本能够正确溢出 */
}

.name {
  font-weight: 600;
  font-size: 15px;
  color: #1f2f3d;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.contact {
  font-size: 13px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 手机号样式 */
.phone-text {
  color: #409eff;
  font-weight: 500;
  font-size: 14px;
  font-family: 'Courier New', monospace;
}

/* 员工信息样式 */
.staff-id {
  color: #909399;
  font-size: 11px;
  margin-top: 2px;
}

/* 邮箱样式 */
.email-text {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #606266;
  font-size: 14px;
}

.email-text:hover {
  color: var(--el-color-primary);
  text-decoration: underline;
  cursor: pointer;
}

/* 手机号样式 */
.phone-text {
  color: #409eff;
  font-weight: 500;
  font-size: 14px;
  font-family: 'Courier New', monospace;
}

/* 员工信息样式 */
.staff-id {
  color: #909399;
  font-size: 11px;
  margin-top: 2px;
}

.status-tag {
  padding: 6px 10px;
  border-radius: 6px;
  font-weight: 500;
  font-size: 13px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
  white-space: nowrap;
  display: inline-block;
}

.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.table-action-btn {
  font-size: 12px;
  border-radius: 4px;
  transition: all 0.3s;
  margin: 2px;
}

.table-action-btn:hover {
  transform: translateY(-1px);
}

.pagination {
  margin-top: 0;
  padding: 20px 24px;
  display: flex;
  justify-content: flex-end;
  background-color: #fff;
  border-top: 1px solid #ebeef5;
}

.custom-pagination {
  padding: 4px;
  border-radius: 8px;
}

.custom-input,
.custom-select {
  border-radius: 8px;
}

:deep(.el-input__wrapper),
:deep(.el-select__wrapper) {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

:deep(.el-input__wrapper:hover),
:deep(.el-select__wrapper:hover) {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.option-tag {
  width: 100%;
  padding: 4px 8px;
  font-size: 12px;
  border-radius: 4px;
}

/* 弹窗样式优化 */
:deep(.el-dialog) {
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  overflow: hidden;
}

:deep(.el-dialog__header) {
  margin: 0;
  padding: 20px 24px;
  border-bottom: 1px solid #ebeef5;
  background-color: #f9fafc;
}

:deep(.el-dialog__body) {
  padding: 24px;
}

:deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid #ebeef5;
  background-color: #f9fafc;
}

/* 上传组件样式优化 */
.upload-demo {
  text-align: center;
  padding: 32px 24px;
  background-color: #f9fafc;
  border: 2px dashed #d9d9d9;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-demo:hover {
  border-color: var(--el-color-primary);
  background-color: #f5f7fa;
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
}

.el-upload__tip {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
  color: #909399;
}

/* 响应式布局优化 */
@media (max-width: 1400px) {
  .search-conditions {
    flex-wrap: wrap;
  }
  
  .el-form-item {
    min-width: 240px;
  }
}

@media (max-width: 768px) {
  .staff-container {
    padding: 16px;
  }
  
  .header-content {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }
  
  .header-content .right {
    width: 100%;
    justify-content: flex-start;
  }
  
  .search-form {
    padding: 16px;
  }
  
  .search-conditions {
    flex-direction: column;
  }
  
  .el-form-item {
    width: 100%;
  }
  
  .search-buttons {
    width: 100%;
    justify-content: flex-end;
    margin-top: 16px;
  }
}

/* 动画效果 */
.el-table-column--animate {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.el-tag {
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.el-tag:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.el-button {
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.el-button:active {
  transform: scale(0.98);
}

/* 添加排班相关样式 */
.schedule-info {
  margin-bottom: 24px;
}

.schedule-calendar {
  margin-top: 24px;
}

.calendar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.calendar-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2f3d;
}

.calendar-actions {
  display: flex;
  gap: 12px;
}

:deep(.el-descriptions) {
  padding: 16px;
  background-color: #f9fafc;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

:deep(.el-descriptions__title) {
  font-size: 16px;
  font-weight: 600;
  color: #1f2f3d;
}

/* 手机号样式 */
.phone-text {
  color: #409eff;
  font-weight: 500;
  font-size: 14px;
  font-family: 'Courier New', monospace;
}

/* 员工信息样式 */
.staff-id {
  color: #909399;
  font-size: 11px;
  margin-top: 2px;
}

/* 员工对话框美化样式 */
.staff-dialog :deep(.el-dialog) {
  border-radius: 16px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.staff-dialog :deep(.el-dialog__header) {
  padding: 24px 32px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px 16px 0 0;
  color: white;
  font-size: 18px;
  font-weight: 600;
}

.dialog-content {
  padding: 20px;
  background-color: #fafbfc;
  min-height: auto;
  max-height: 70vh;
  overflow-y: auto;
}

.staff-form {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  max-width: 100%;
  box-sizing: border-box;
}

.form-group {
  margin-bottom: 32px;
  position: relative;
}

.form-group:last-child {
  margin-bottom: 0;
}

.group-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #f0f2f5;
  position: relative;
}

.group-header::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 40px;
  height: 2px;
  background: linear-gradient(90deg, #409eff, #67c23a);
}

.group-icon {
  font-size: 18px;
  color: #409eff;
  margin-right: 12px;
  padding: 8px;
  background-color: #ecf5ff;
  border-radius: 8px;
}

.group-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 16px;
}

@media (max-width: 800px) {
  .form-row {
    grid-template-columns: 1fr;
    gap: 16px;
  }
}

.form-item {
  margin-bottom: 0 !important;
}

.staff-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
  line-height: 32px;
}

.staff-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
}

.staff-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.staff-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.staff-form :deep(.el-select) {
  width: 100%;
}

.staff-form :deep(.el-select__wrapper) {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
}

.staff-form :deep(.el-select__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.staff-form :deep(.el-date-picker) {
  width: 100%;
  min-width: 200px;
}

.staff-form :deep(.el-input-number) {
  width: 100%;
  min-width: 160px;
}

.staff-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.staff-form :deep(.el-form-item__content) {
  max-width: 100%;
  flex: 1;
  overflow: hidden;
}

.window-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-radio-group {
  display: flex;
  gap: 24px;
}

.status-radio {
  display: flex;
  align-items: center;
  padding: 12px 24px;
  border: 2px solid #e4e7ed;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: white;
  margin-right: 0 !important;
}

.status-radio:hover {
  border-color: #c0c4cc;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.status-radio.is-checked {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.status-active.is-checked {
  border-color: #67c23a;
  background-color: #f0f9ff;
}

.status-disabled.is-checked {
  border-color: #f56c6c;
  background-color: #fef0f0;
}

.status-radio :deep(.el-radio__input) {
  display: none;
}

.status-radio :deep(.el-radio__label) {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  margin-left: 0;
}

.dialog-footer-custom {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 24px 32px;
  background-color: #f9fafc;
  border-top: 1px solid #e4e7ed;
}

.cancel-btn,
.save-btn {
  padding: 12px 32px;
  font-weight: 500;
  border-radius: 8px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 120px;
  justify-content: center;
}

.cancel-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.save-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

/* 响应式调整 */
@media (max-width: 900px) {
  .dialog-content {
    padding: 16px;
  }
  
  .staff-form {
    padding: 16px;
  }
  
  .form-row {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .group-header {
    margin-bottom: 16px;
    padding-bottom: 8px;
  }
  
  .form-group {
    margin-bottom: 24px;
  }
  
  .status-radio-group {
    flex-direction: column;
    gap: 12px;
  }
  
  .status-radio {
    padding: 10px 20px;
  }
  
  .staff-dialog :deep(.el-dialog) {
    width: 95% !important;
    margin: 10px auto;
  }
  
  .dialog-footer-custom {
    padding: 16px 20px;
    flex-direction: column;
  }
  
  .cancel-btn,
  .save-btn {
    width: 100%;
    margin: 0;
  }
}

@media (max-width: 600px) {
  .staff-form :deep(.el-form-item__label) {
    font-size: 13px;
    min-width: 90px;
  }
  
  .group-title {
    font-size: 14px;
  }
  
  .group-icon {
    font-size: 16px;
    padding: 6px;
  }
}

/* 批量操作相关样式 */
.batch-actions {
  margin-bottom: 16px;
}

.batch-actions :deep(.el-alert) {
  padding: 10px 16px;
  display: flex;
  align-items: center;
}

.batch-actions :deep(.el-alert__content) {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.batch-buttons {
  display: flex;
  gap: 12px;
}

.batch-form {
  padding: 16px;
  background-color: #f9fafc;
  border-radius: 8px;
}

/* 响应式调整 */

/* 统计卡片样式 */
.statistics-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background-color: white;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: #ecf5ff;
  color: #409eff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.green {
  background-color: #f0f9eb;
  color: #67c23a;
}

.stat-icon.warning {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.stat-icon.primary {
  background-color: #ecf5ff;
  color: #409eff;
}

.stat-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}
</style> 