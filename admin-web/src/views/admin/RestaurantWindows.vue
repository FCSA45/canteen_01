<template>
  <div class="window-management">
    <div class="page-header">
      <div class="header-left">
        <el-button @click="goBack" class="back-btn">
          <el-icon><component :is="icons.arrowLeft" /></el-icon> 返回
        </el-button>
        <h1 class="page-title">{{ restaurantName }} - 窗口管理</h1>
      </div>
      <el-button type="primary" @click="showAddDialog" class="add-btn" :loading="loading.form">
        <el-icon><component :is="icons.plus" /></el-icon> 添加窗口
      </el-button>
    </div>

    <!-- 筛选工具栏 -->
    <div class="filter-toolbar">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="所在楼层">
          <el-select v-model="filterForm.floorId" placeholder="选择楼层" clearable @change="filterWindows">
            <el-option
              v-for="floor in floors"
              :key="floor.id"
              :label="floor.name"
              :value="floor.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="窗口状态">
          <el-select v-model="filterForm.status" placeholder="选择状态" clearable @change="filterWindows">
            <el-option
              v-for="status in statusOptions"
              :key="status.value"
              :label="status.label"
              :value="status.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="窗口名称">
          <el-input 
            v-model="filterForm.keyword" 
            placeholder="搜索窗口" 
            clearable 
            @input="debounceSearch"
          >
            <template #prefix>
              <el-icon><component :is="icons.search" /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="info" plain @click="resetFilter">
            <el-icon><component :is="icons.refresh" /></el-icon> 重置筛选
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 页面内容 -->
    <div class="page-content">
      <!-- 加载中状态 -->
      <div v-if="loading.table" class="loading-container">
        <el-skeleton :rows="5" animated />
      </div>
      
      <!-- 空状态 -->
      <el-empty 
        v-else-if="filteredWindows.length === 0" 
        description="暂无窗口数据"
        :image-size="200">
        <el-button type="primary" @click="showAddDialog">添加窗口</el-button>
      </el-empty>
      
      <!-- 窗口列表表格 -->
      <div v-else>
        <el-table
          :data="displayedWindows"
          border
          stripe
          style="width: 100%"
          :header-cell-style="{ backgroundColor: '#F5F7FA' }"
          v-loading="loading.table"
        >
          <el-table-column prop="id" label="窗口编号" width="80" align="center"></el-table-column>
          <el-table-column prop="name" label="窗口名称" min-width="140" align="center">
            <template #default="scope">
              {{ scope.row.name }}
              <el-tag v-if="scope.row.isPopular" size="small" type="danger" effect="plain">热门</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="image" label="窗口图片" width="100" align="center">
            <template #default="scope">
              <div class="table-image-container">
                <img 
                  v-if="scope.row.image" 
                  :src="scope.row.image" 
                  class="table-window-image" 
                  @error="handleImageError"
                />
                <span v-else class="no-image-placeholder">无图片</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="floor" label="所在楼层" width="100">
            <template #default="scope">
              {{ getFloorName(scope.row.floorId) }}
            </template>
          </el-table-column>
          <el-table-column prop="position" label="窗口位置" width="120">
            <template #default="scope">
              {{ scope.row.position || '未设置' }}
            </template>
          </el-table-column>
          <el-table-column prop="windowType" label="窗口类型" width="120">
            <template #default="scope">
              {{ scope.row.windowType || '未设置' }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="营业状态" width="100" align="center">
            <template #default="scope">
              <el-tag :type="getStatusTagType(scope.row.status)" size="small">
                {{ formatStatus(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="operatingHours" label="营业时间" width="160">
            <template #default="scope">
              {{ formatBusinessHours(scope.row) }}
            </template>
          </el-table-column>
          <el-table-column prop="dishCount" label="菜品数量" width="90" align="center">
            <template #default="scope">
              <el-button link @click="viewDishes(scope.row)">
                {{ scope.row.dishCount || 0 }}
                <el-icon class="el-icon--right"><component :is="icons.view" /></el-icon>
              </el-button>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="240" align="center" fixed="right">
            <template #default="scope">
              <el-tooltip content="编辑窗口" placement="top" :enterable="false">
                <el-button type="primary" size="small" circle @click="editWindow(scope.row)">
                  <el-icon><component :is="icons.edit" /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="scope.row.status === 'open' ? '临时关闭' : '开放营业'" placement="top" :enterable="false">
                <el-button 
                  :type="scope.row.status === 'open' ? 'info' : 'success'" 
                  size="small" 
                  circle
                  @click="toggleWindowStatus(scope.row)">
                  <el-icon><component :is="scope.row.status === 'open' ? icons.close : icons.check" /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="查看菜品" placement="top" :enterable="false">
                <el-button type="warning" size="small" circle @click="viewDishes(scope.row)">
                  <el-icon><component :is="icons.view" /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="删除窗口" placement="top" :enterable="false">
                <el-button type="danger" size="small" circle @click="confirmDelete(scope.row)">
                  <el-icon><component :is="icons.delete" /></el-icon>
                </el-button>
              </el-tooltip>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页器 -->
        <div class="pagination-container">
          <el-pagination
            @current-change="handlePageChange"
            :current-page="pagination.currentPage"
            :page-size="pagination.pageSize"
            layout="total, prev, pager, next, jumper"
            :total="pagination.total">
          </el-pagination>
        </div>
      </div>
    </div>

    <!-- 添加/编辑窗口对话框 -->
    <el-dialog 
      :title="dialogType === 'add' ? '添加窗口' : '编辑窗口'" 
      v-model="dialogVisible"
      width="550px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <el-form :model="windowForm" :rules="rules" ref="windowForm" label-width="100px" v-loading="loading.form">
        <el-form-item label="窗口名称" prop="name">
          <el-input v-model="windowForm.name" placeholder="请输入窗口名称" maxlength="20" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="所在楼层" prop="floorId">
          <el-select v-model="windowForm.floorId" placeholder="请选择楼层" style="width: 100%">
            <el-option
              v-for="floor in floors"
              :key="floor.id"
              :label="floor.name"
              :value="floor.id"
              :disabled="floor.status === 'closed'">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="窗口位置" prop="position">
          <el-input 
            v-model="windowForm.position" 
            placeholder="请输入窗口位置（如：左侧、右侧、中部、靠窗等）" 
            maxlength="50" 
            show-word-limit>
          </el-input>
          <div class="form-tip">建议填写：左侧、右侧、中部、靠窗、入口等位置描述</div>
        </el-form-item>
        <el-form-item label="窗口类型" prop="windowType">
          <el-input 
            v-model="windowForm.windowType" 
            placeholder="请输入窗口类型（如：主食窗口、小炒窗口、饮品窗口等）" 
            maxlength="50" 
            show-word-limit>
          </el-input>
          <div class="form-tip">建议填写：主食窗口、小炒窗口、面食窗口、特色窗口、小吃窗口、饮品窗口、综合窗口等</div>
        </el-form-item>
        <el-form-item label="营业时间" required>
          <div class="time-range-picker">
            <el-form-item prop="openTime" class="time-picker-item">
              <el-time-picker
                v-model="windowForm.openTime"
                placeholder="开始时间"
                format="HH:mm"
                style="width: 100%">
              </el-time-picker>
            </el-form-item>
            <span class="time-separator">至</span>
            <el-form-item prop="closeTime" class="time-picker-item">
              <el-time-picker
                v-model="windowForm.closeTime"
                placeholder="结束时间"
                format="HH:mm"
                style="width: 100%">
              </el-time-picker>
            </el-form-item>
          </div>
        </el-form-item>
        <el-form-item label="营业状态" prop="status">
          <el-radio-group v-model="windowForm.status">
            <el-radio value="open">正常营业</el-radio>
            <el-radio value="closed">临时关闭</el-radio>
            <el-radio value="renovation">装修中</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="分配员工">
          <el-select 
            v-model="windowForm.assignedStaffIds" 
            multiple 
            placeholder="请选择分配到该窗口的员工" 
            style="width: 100%"
            :loading="loading.staff">
            <el-option
              v-for="staff in availableStaff"
              :key="staff.id"
              :label="`${staff.realName} (${staff.staffId})`"
              :value="staff.id">
              <div class="staff-option">
                <span>{{ staff.realName }}</span>
                <span class="staff-id">工号: {{ staff.staffId }}</span>
              </div>
            </el-option>
          </el-select>
          <div class="form-tip">可选择多个员工分配到该窗口，员工只能分配到一个窗口</div>
        </el-form-item>
        <el-form-item label="热门窗口">
          <el-switch
            v-model="windowForm.isPopular"
            active-color="#FF4949"
            inactive-color="#DCDFE6">
          </el-switch>
          <span class="form-tip">将窗口标记为热门后，会在点餐页面优先展示</span>
        </el-form-item>
        <el-form-item label="窗口图片">
          <div class="window-image-uploader" @click="triggerImageFileSelect">
            <img v-if="windowForm.image" :src="windowForm.image" class="window-image">
            <div v-else class="image-upload-placeholder">
              <el-icon class="upload-icon"><component :is="icons.plus" /></el-icon>
              <span class="upload-text">点击上传窗口图片</span>
            </div>
            <!-- 隐藏的文件输入框 -->
            <input
              type="file"
              ref="imageFileInput"
              style="display: none"
              accept="image/jpeg,image/png,image/jpg"
              @change="handleImageFileChange"
            />
          </div>
          <div class="upload-tip">支持 JPG、PNG 格式，文件大小不超过 2MB</div>
          
          <!-- 图片上传状态显示 -->
          <div v-if="imageUploadStatus" class="upload-status" :class="imageUploadStatus.status">
            <el-icon v-if="imageUploadStatus.status === 'success'"><component :is="icons.check" /></el-icon>
            <el-icon v-else-if="imageUploadStatus.status === 'uploading'"><el-icon class="is-loading"><Loading /></el-icon></el-icon>
            <el-icon v-else><Close /></el-icon>
            <span>{{ imageUploadStatus.message }}</span>
          </div>
        </el-form-item>
        <el-form-item label="窗口介绍">
          <el-input 
            type="textarea" 
            v-model="windowForm.description" 
            :rows="3" 
            placeholder="请输入窗口介绍"
            maxlength="200"
            show-word-limit>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false" :disabled="loading.form">取 消</el-button>
          <el-button type="primary" @click="submitWindowForm" :loading="loading.form">确 定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 查看菜品对话框 -->
    <el-dialog
      title="窗口菜品列表"
      v-model="dishDialogVisible"
      width="700px">
      <div v-if="selectedWindow" class="dish-dialog-header">
        <h3>{{ selectedWindow.name }} - 菜品列表</h3>
        <p>共 {{ selectedWindow.dishCount || 0 }} 个菜品</p>
      </div>
      
      <!-- 加载中状态 -->
      <div v-if="dishLoading" class="dish-loading">
        <el-skeleton :rows="3" animated />
      </div>
      
      <!-- 暂无菜品状态 -->
      <div v-else class="dish-list-placeholder">
        <el-empty description="暂无菜品数据，请前往菜品管理添加菜品" :image-size="150"></el-empty>
        <div class="dish-dialog-footer">
          <el-button type="primary" @click="gotoDishManager">
            前往菜品管理
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
/* 员工选择选项样式 */
.staff-option {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.staff-id {
  font-size: 12px;
  color: #909399;
}

/* 表单提示样式 */
.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.4;
}

/* 时间选择器样式 */
.time-range-picker {
  display: flex;
  align-items: center;
  gap: 12px;
}

.time-picker-item {
  flex: 1;
  margin-bottom: 0 !important;
}

.time-separator {
  color: #606266;
  font-weight: 500;
}

/* 窗口图片上传样式 */
.window-image-uploader {
  border: 2px dashed #E0E6ED;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 200px;
  height: 150px;
  transition: all 0.3s;
  display: flex;
  justify-content: center;
  align-items: center;
}

.window-image-uploader:hover {
  border-color: #FF9E2C;
  background-color: #FFF5EC;
}

.window-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #8492A6;
}

.upload-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
}

.upload-status {
  margin-top: 8px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.upload-status.success {
  color: #67C23A;
  background-color: #F0F9FF;
}

.upload-status.uploading {
  color: #409EFF;
  background-color: #F0F9FF;
}

.upload-status.error {
  color: #F56C6C;
  background-color: #FEF0F0;
}

/* 表格中的图片显示样式 */
.table-image-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 60px;
}

.table-window-image {
  width: 60px;
  height: 40px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #EBEEF5;
}

.no-image-placeholder {
  color: #C0C4CC;
  font-size: 12px;
}

.image-error-text {
  color: #F56C6C;
  font-size: 12px;
}

/* 操作按钮样式 */
.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
}

.window-management {
  padding: 20px;
  background-color: #f4f6f9;
  min-height: calc(100vh - 84px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background-color: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
}

.back-btn {
  margin-right: 16px;
  font-size: 14px;
}

.page-title {
  font-size: 22px;
  color: #304156;
  margin: 0;
  font-weight: 600;
  position: relative;
  padding-left: 15px;
  border-left: 4px solid #FF9E2C;
}

.add-btn {
  background-color: #FF9E2C;
  border-color: #FF9E2C;
  transition: all 0.3s;
}

.add-btn:hover, .add-btn:focus {
  background-color: #f08c1a;
  border-color: #f08c1a;
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(255, 158, 44, 0.3);
}

.filter-toolbar {
  background-color: #fff;
  padding: 16px 20px;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.filter-form .el-form-item {
  margin-bottom: 0;
  margin-right: 20px;
}

.page-content {
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  padding: 0;
  margin-bottom: 20px;
  overflow: hidden;
}

.loading-container {
  padding: 30px;
}

.window-name-cell {
  display: flex;
  align-items: center;
}

.window-name {
  margin-right: 10px;
  font-weight: 500;
}

.dish-dialog-header {
  margin-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 15px;
}

.dish-dialog-header h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #303133;
}

.dish-dialog-header p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.dish-list-placeholder {
  min-height: 200px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 30px 0;
}

.dish-loading {
  padding: 20px;
  min-height: 200px;
}

.dish-dialog-footer {
  margin-top: 20px;
  text-align: center;
}

.pagination-container {
  padding: 15px 20px;
  text-align: right;
  background-color: #fff;
  border-top: 1px solid #ebeef5;
}

/* 表格样式调整 */
::v-deep .el-table th {
  background-color: #F5F7FA !important;
  color: #606266;
  font-weight: bold;
}

::v-deep .el-table--striped .el-table__body tr.el-table__row--striped td {
  background-color: #FAFAFA;
}

::v-deep .el-tag--mini {
  height: 18px;
  line-height: 16px;
  padding: 0 6px;
}

::v-deep .el-button--mini {
  padding: 7px;
}

::v-deep .el-dialog__body {
  padding: 20px 30px;
}

/* 添加响应式调整 */
@media screen and (max-width: 768px) {
  .window-management {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-left {
    margin-bottom: 15px;
    width: 100%;
  }
  
  .add-btn {
    width: 100%;
  }
  
  .filter-form {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .filter-form .el-form-item {
    width: 100%;
    margin-right: 0;
    margin-bottom: 10px;
  }
  
  .time-range-picker {
    flex-direction: column;
  }
  
  .time-picker-item {
    width: 100%;
    margin-bottom: 10px;
  }
  
  .time-separator {
    width: 100%;
    text-align: center;
    margin: 5px 0;
  }
}

/* 添加一些动画效果 */
.el-table__row {
  transition: all 0.3s;
}

.el-table__row:hover {
  background-color: #f0f7ff !important;
  transform: translateY(-2px);
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style>

<script>
import {
  Edit,
  Delete,
  View,
  Check,
  Close,
  Plus,
  ArrowLeft,
  Search,
  Refresh,
  Loading
} from '@element-plus/icons-vue';
import { mapState } from 'vuex';
import { markRaw } from 'vue';
import { restaurantAPI } from '@/api/restaurant';

export default {
  name: 'RestaurantWindows',
  data() {
    return {
      icons: markRaw({
        edit: Edit,
        delete: Delete,
        view: View,
        close: Close,
        check: Check,
        plus: Plus,
        arrowLeft: ArrowLeft,
        search: Search,
        refresh: Refresh,
        loading: Loading
      }),
      restaurantId: null,
      windows: [], // Array to store all windows
      loading: {
        table: false,
        form: false,
        staff: false,
      },
      filteredWindows: [],
      filterForm: {
        floorId: '',
        status: '',
        keyword: ''
      },
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      },
      dialogVisible: false,
      dialogType: 'add', // 'add' 或 'edit'
      windowForm: {
        id: null,
        name: '',
        floorId: '',
        position: '',
        windowType: '',
        status: 'open',
        isPopular: false,
        openTime: '',
        closeTime: '',
        description: '',
        assignedStaffIds: [],
        image: ''
      },

      statusOptions: [
        { label: '正常营业', value: 'open' },
        { label: '临时关闭', value: 'closed' },
        { label: '装修中', value: 'renovation' }
      ],
      rules: {
        name: [
          { required: true, message: '请输入窗口名称', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
        ],
        floorId: [
          { required: true, message: '请选择所在楼层', trigger: 'change' }
        ],
        position: [
          { required: true, message: '请输入窗口位置', trigger: 'blur' },
          { min: 1, max: 50, message: '位置描述长度在 1 到 50 个字符', trigger: 'blur' }
        ],
        windowType: [
          { required: true, message: '请输入窗口类型', trigger: 'blur' },
          { min: 1, max: 50, message: '窗口类型长度在 1 到 50 个字符', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择营业状态', trigger: 'change' }
        ],
        openTime: [
          { required: true, message: '请选择开始时间', trigger: 'change' }
        ],
        closeTime: [
          { required: true, message: '请选择结束时间', trigger: 'change' }
        ]
      },
      dishDialogVisible: false,
      dishLoading: false,
      selectedWindow: null,
      windowDishes: [],
      debounceTimer: null,
      restaurantName: '未知餐厅',
      floors: [],
      availableStaff: [], // 可分配的员工列表
      imageUploadStatus: null
    };
  },
  computed: {
    ...mapState('restaurant', ['currentRestaurantId']),
    displayedWindows() {
      if (!this.filteredWindows || !Array.isArray(this.filteredWindows)) {
        return [];
      }
      const start = (this.pagination.currentPage - 1) * this.pagination.pageSize;
      const end = start + this.pagination.pageSize;
      return this.filteredWindows.slice(start, end);
    }
  },
  created() {
    // 从路由参数获取餐厅ID
    this.restaurantId = parseInt(this.$route.params.restaurantId) || this.currentRestaurantId;
    
    // 如果store中没有设置当前餐厅ID，则设置它
    if (this.currentRestaurantId !== this.restaurantId) {
      this.$store.dispatch('restaurant/setCurrentRestaurant', this.restaurantId);
    }
    
    // 初始化filteredWindows为空数组，防止首次渲染时访问undefined
    this.filteredWindows = [];
    
    // 获取餐厅信息
    this.getRestaurantInfo();
    
    // 获取楼层信息
    this.getFloorList();
    
    // 获取员工列表
    this.getAvailableStaff();
    
    // 获取窗口列表
    this.getWindowList();
  },
  methods: {
    goBack() {
      this.$router.push({ name: 'RestaurantManagement' });
    },
    
    async getRestaurantInfo() {
      try {
        const response = await restaurantAPI.getRestaurantById(this.restaurantId);
        if (response && response.data) {
          this.restaurantName = response.data.name;
        }
      } catch (error) {
        console.error('获取餐厅信息失败:', error);
        this.$message.error('获取餐厅信息失败');
      }
    },
    
    async getFloorList() {
      try {
        const response = await restaurantAPI.getFloors(this.restaurantId);
        if (response && response.data) {
          this.floors = response.data;
        } else {
          this.floors = [];
        }
      } catch (error) {
        console.error('获取楼层列表失败:', error);
        this.$message.error('获取楼层列表失败');
        this.floors = [];
      }
    },
    
    async getAvailableStaff() {
      try {
        this.loading.staff = true;
        // 获取餐厅所有员工用于显示选择
        const response = await restaurantAPI.getRestaurantStaff(this.restaurantId);
        if (response && response.data) {
          this.availableStaff = response.data;
        } else {
          this.availableStaff = [];
        }
      } catch (error) {
        console.error('获取员工列表失败:', error);
        this.$message.error('获取员工列表失败');
        this.availableStaff = [];
      } finally {
        this.loading.staff = false;
      }
    },
    
    async loadWindowStaff(windowId) {
      try {
        const response = await restaurantAPI.getWindowStaff(this.restaurantId, windowId);
        if (response && response.data) {
          // 将已分配的员工ID设置到窗口表单中
          this.windowForm.assignedStaffIds = response.data.map(staff => staff.id);
        } else {
          this.windowForm.assignedStaffIds = [];
        }
      } catch (error) {
        console.error('获取窗口员工失败:', error);
        this.windowForm.assignedStaffIds = [];
      }
    },
    
    async getAvailableStaffForEdit(windowId) {
      try {
        this.loading.staff = true;
        // 获取未分配的员工
        const unassignedResponse = await restaurantAPI.getUnassignedStaff(this.restaurantId);
        // 获取当前窗口的员工
        const windowStaffResponse = await restaurantAPI.getWindowStaff(this.restaurantId, windowId);
        
        let unassignedStaff = [];
        let windowStaff = [];
        
        if (unassignedResponse && unassignedResponse.data) {
          unassignedStaff = unassignedResponse.data;
        }
        
        if (windowStaffResponse && windowStaffResponse.data) {
          windowStaff = windowStaffResponse.data;
        }
        
        // 合并未分配员工和当前窗口员工
        this.availableStaff = [...unassignedStaff, ...windowStaff];
      } catch (error) {
        console.error('获取可分配员工失败:', error);
        this.$message.error('获取可分配员工失败');
        this.availableStaff = [];
      } finally {
        this.loading.staff = false;
      }
    },
    
    async getWindowList() {
      try {
        this.loading.table = true;
        
        // 使用API获取窗口列表
        const response = await restaurantAPI.getWindows(this.restaurantId);
        if (response && response.data) {
          // 存储窗口数据
          this.windows = response.data;
          
          // 应用过滤
          this.filterWindows();
        } else {
          this.windows = [];
          this.filteredWindows = [];
        }
        
        this.pagination.total = this.filteredWindows.length;
      } catch (error) {
        console.error('获取窗口列表失败', error);
        this.$message.error('获取窗口列表失败');
        this.windows = [];
        this.filteredWindows = [];
        this.pagination.total = 0;
      } finally {
        this.loading.table = false;
      }
    },
    
    getFloorName(floorId) {
      if (!floorId || !this.floors) return '未知楼层';
      const floor = this.floors.find(f => f && f.id === floorId);
      return floor ? floor.name : '未知楼层';
    },
    

    
    formatStatus(status) {
      if (!status || !this.statusOptions) return status || '';
      const option = this.statusOptions.find(opt => opt && opt.value === status);
      return option ? option.label : (status || '');
    },
    
    getStatusTagType(status) {
      if (!status) return '';
      const typeMap = {
        open: 'success',
        closed: 'info',
        renovation: 'warning'
      };
      return typeMap[status] || '';
    },
    
    handlePageChange(page) {
      this.pagination.currentPage = page;
    },
    
    debounceSearch() {
      // 使用防抖处理搜索
      clearTimeout(this.debounceTimer);
      this.debounceTimer = setTimeout(() => {
        this.filterWindows();
      }, 300);
    },
    
    async filterWindows() {
      try {
        this.loading.table = true;
        this.pagination.currentPage = 1;
        
        // 根据筛选条件过滤窗口列表
        if (!Array.isArray(this.windows)) {
          this.filteredWindows = [];
          this.pagination.total = 0;
          return;
        }
        
        this.filteredWindows = this.windows.filter(window => {
          if (!window) return false;
          
          let match = true;
          
          // 楼层筛选
          if (this.filterForm.floorId && window.floorId !== this.filterForm.floorId) {
            match = false;
          }
          
          // 状态筛选
          if (this.filterForm.status && window.status !== this.filterForm.status) {
            match = false;
          }
          
          // 关键词筛选
          if (this.filterForm.keyword && 
              (!window.name || 
               !window.name.toLowerCase().includes(this.filterForm.keyword.toLowerCase()))) {
            match = false;
          }
          
          return match;
        });
        
        this.pagination.total = this.filteredWindows.length;
      } catch (error) {
        console.error('筛选窗口失败', error);
        this.$message.error('筛选窗口失败');
        this.filteredWindows = [];
        this.pagination.total = 0;
      } finally {
        this.loading.table = false;
      }
    },
    
    resetFilter() {
      this.filterForm = {
        floorId: '',
        status: '',
        keyword: ''
      };
      this.filterWindows();
    },
    
    async showAddDialog() {
      this.dialogType = 'add';
      this.windowForm = {
        id: null,
        name: '',
        floorId: '',
        position: '',
        windowType: '',
        status: 'open',
        isPopular: false,
        openTime: '',
        closeTime: '',
        description: '',
        assignedStaffIds: [],
        image: ''
      };
      
      // 获取最新的可分配员工列表
      await this.getAvailableStaff();
      
      this.$nextTick(() => {
        this.$refs.windowForm && this.$refs.windowForm.clearValidate();
      });
      this.dialogVisible = true;
    },
    
    async editWindow(window) {
      if (!window) {
        this.$message.warning('无效的窗口数据');
        return;
      }
      this.dialogType = 'edit';
      this.windowForm = JSON.parse(JSON.stringify(window)); // 深拷贝，避免直接修改
      
      // 获取当前窗口已分配的员工
      await this.loadWindowStaff(window.id);
      
      // 获取可分配的员工列表（包括当前窗口的员工）
      await this.getAvailableStaffForEdit(window.id);
      
      this.$nextTick(() => {
        this.$refs.windowForm && this.$refs.windowForm.clearValidate();
      });
      this.dialogVisible = true;
    },
    
    async submitWindowForm() {
      this.$refs.windowForm.validate(async (valid) => {
        if (valid) {
          this.loading.form = true;
          try {
            const windowData = { ...this.windowForm };
            let windowId = null;
            
            if (this.dialogType === 'add') {
              // 添加新窗口
              const response = await restaurantAPI.createWindow(this.restaurantId, windowData);
              if (response && response.data) {
                windowId = response.data.id;
                this.$message.success('窗口添加成功');
              }
            } else {
              // 更新窗口
              windowId = windowData.id;
              const response = await restaurantAPI.updateWindow(
                this.restaurantId, 
                windowData.id, 
                windowData
              );
              if (response && response.data) {
                this.$message.success('窗口更新成功');
              }
            }
            
            // 处理员工分配
            if (windowId && windowData.assignedStaffIds) {
              if (this.dialogType === 'add') {
                // 新窗口直接分配
                await this.assignStaffToWindow(windowId, windowData.assignedStaffIds);
              } else {
                // 编辑窗口需要对比并更新分配
                await this.updateStaffAssignments(windowId, windowData.assignedStaffIds);
              }
            }
            
            // 重新获取窗口列表
            await this.getWindowList();
            
            // 强制刷新数据显示
            this.$nextTick(() => {
              this.$forceUpdate();
            });
            
            // 关闭对话框
            this.dialogVisible = false;
          } catch (error) {
            console.error('保存窗口信息失败', error);
            this.$message.error('保存窗口信息失败');
          } finally {
            this.loading.form = false;
          }
        }
      });
    },
    
    async assignStaffToWindow(windowId, staffIds) {
      try {
        for (const staffId of staffIds) {
          await restaurantAPI.assignStaffToWindow(this.restaurantId, windowId, staffId);
        }
      } catch (error) {
        console.error('分配员工失败:', error);
        this.$message.warning('员工分配可能部分失败，请检查员工分配情况');
      }
    },

    async updateStaffAssignments(windowId, newStaffIds) {
      try {
        // 获取当前窗口的员工
        const currentStaffResponse = await restaurantAPI.getWindowStaff(this.restaurantId, windowId);
        const currentStaffIds = (currentStaffResponse && currentStaffResponse.data) 
          ? currentStaffResponse.data.map(staff => staff.id) 
          : [];
        
        // 计算需要移除的员工
        const toRemove = currentStaffIds.filter(id => !newStaffIds.includes(id));
        
        // 计算需要添加的员工
        const toAdd = newStaffIds.filter(id => !currentStaffIds.includes(id));
        
        // 移除员工
        for (const staffId of toRemove) {
          await restaurantAPI.unassignStaffFromWindow(this.restaurantId, windowId, staffId);
        }
        
        // 添加员工
        for (const staffId of toAdd) {
          await restaurantAPI.assignStaffToWindow(this.restaurantId, windowId, staffId);
        }
      } catch (error) {
        console.error('更新员工分配失败:', error);
        this.$message.warning('员工分配更新可能部分失败，请检查员工分配情况');
      }
    },
    
    confirmDelete(window) {
      this.$confirm(`确认删除窗口"${window.name}"吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          this.loading.table = true;
          const response = await restaurantAPI.deleteWindow(this.restaurantId, window.id);
          if (response) {
            this.$message.success('删除窗口成功');
            // 重新获取窗口列表
            await this.getWindowList();
          }
        } catch (error) {
          console.error('删除窗口失败', error);
          this.$message.error('删除窗口失败');
        } finally {
          this.loading.table = false;
        }
      }).catch(() => {
        // 取消删除
      });
    },
    
    async toggleWindowStatus(window) {
      try {
        this.loading.table = true;
        const newStatus = window.status === 'open' ? 'closed' : 'open';
        
        const response = await restaurantAPI.toggleWindowStatus(
          this.restaurantId, 
          window.id, 
          newStatus
        );
        
        if (response && response.data) {
          this.$message.success(`窗口已${newStatus === 'open' ? '开放' : '关闭'}`);
          
          // 重新获取窗口列表
          await this.getWindowList();
          
          // 强制刷新数据显示
          this.$nextTick(() => {
            this.$forceUpdate();
          });
        }
      } catch (error) {
        console.error('切换窗口状态失败', error);
        this.$message.error('切换窗口状态失败');
      } finally {
        this.loading.table = false;
      }
    },
    
    async viewDishes(window) {
      if (!window) {
        this.$message.warning('无效的窗口数据');
        return;
      }
      this.selectedWindow = window;
      this.dishDialogVisible = true;
      this.dishLoading = true;
      this.windowDishes = [];
      
      try {
        // 实际应用中应调用API获取窗口菜品列表
        // 模拟API请求延迟
        await new Promise(resolve => setTimeout(resolve, 500));
        
        // 暂时使用空数组作为菜品数据
        this.windowDishes = [];
      } catch (error) {
        console.error('获取窗口菜品失败', error);
        this.$message.error('获取窗口菜品失败');
      } finally {
        this.dishLoading = false;
      }
    },
    
    gotoDishManager() {
      if (this.selectedWindow) {
        this.$router.push({ 
          name: 'WindowDishes', 
          params: { 
            restaurantId: this.restaurantId,
            windowId: this.selectedWindow.id
          }
        });
      } else {
        this.$router.push({ name: 'DishManagement' });
      }
    },
    
    // 触发图片文件选择
    triggerImageFileSelect() {
      const fileInput = this.$refs.imageFileInput;
      if (fileInput) {
        fileInput.click();
      }
    },
    
    // 处理图片文件选择
    handleImageFileChange(e) {
      const file = e.target.files[0];
      if (!file) return;
      
      // 验证文件类型和大小
      const isImage = file.type.startsWith('image/');
      const isLt2M = file.size / 1024 / 1024 < 2;
      
      if (!isImage) {
        this.$message.error('只能上传图片文件!');
        return;
      }
      
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB!');
        return;
      }
      
      // 显示上传中状态
      this.imageUploadStatus = {
        status: 'uploading',
        message: '正在上传图片...'
      };
      
      // 调用窗口图片上传API
      restaurantAPI.uploadWindowImage(file, 'window')
      .then(result => {
        if (result.code === 200 && result.data) {
          // 更新表单中的图片URL
          this.windowForm.image = result.data.url;
          
          // 更新上传状态
          this.imageUploadStatus = {
            status: 'success',
            message: '图片上传成功'
          };
          
          // 3秒后隐藏状态
          setTimeout(() => {
            this.imageUploadStatus = null;
          }, 3000);
          
          this.$message.success('窗口图片上传成功');
        } else {
          throw new Error(result.message || '上传失败');
        }
      })
      .catch(error => {
        console.error('图片上传失败:', error);
        
        this.imageUploadStatus = {
          status: 'error',
          message: '图片上传失败: ' + (error.message || '未知错误')
        };
        
        this.$message.error('图片上传失败');
      });
      
      // 清空文件输入框，以便可以重新选择同一文件
      e.target.value = '';
    },
    
    // 处理图片加载错误
    handleImageError(e) {
      // 更安全的图片错误处理
      const imgElement = e.target;
      if (imgElement) {
        // 隐藏图片
        imgElement.style.display = 'none';
        
        // 查找父容器并添加错误状态
        const container = imgElement.parentElement;
        if (container) {
          // 添加错误提示文本
          if (!container.querySelector('.image-error-text')) {
            const errorText = document.createElement('span');
            errorText.className = 'image-error-text no-image-placeholder';
            errorText.textContent = '图片加载失败';
            container.appendChild(errorText);
          }
        }
      }
    },
    
    // 格式化营业时间显示
    formatBusinessHours(window) {
      if (!window || (!window.openTime && !window.closeTime)) {
        return '未设置';
      }
      
      // 格式化单个时间
      const formatTime = (timeStr) => {
        if (!timeStr) return '';
        
        try {
          // 处理各种时间格式
          let timeValue = timeStr;
          
          // 如果是完整的日期时间格式
          if (typeof timeStr === 'string' && (timeStr.includes('T') || timeStr.includes('-'))) {
            const date = new Date(timeStr);
            if (!isNaN(date.getTime())) {
              return date.toLocaleTimeString('zh-CN', { 
                hour: '2-digit', 
                minute: '2-digit',
                hour12: false 
              });
            }
          }
          
          // 如果是Date对象
          if (timeStr instanceof Date) {
            return timeStr.toLocaleTimeString('zh-CN', { 
              hour: '2-digit', 
              minute: '2-digit',
              hour12: false 
            });
          }
          
          // 如果是HH:mm格式的字符串
          if (typeof timeStr === 'string' && /^\d{1,2}:\d{2}$/.test(timeStr)) {
            return timeStr;
          }
          
          // 如果是HH:mm:ss格式，去掉秒数
          if (typeof timeStr === 'string' && /^\d{1,2}:\d{2}:\d{2}$/.test(timeStr)) {
            return timeStr.substring(0, 5);
          }
          
          // 其他情况，尝试转换为字符串
          return String(timeStr);
        } catch (error) {
          console.error('格式化时间失败:', error, timeStr);
          return timeStr ? String(timeStr) : '';
        }
      };
      
      const openTime = formatTime(window.openTime);
      const closeTime = formatTime(window.closeTime);
      
      if (!openTime && !closeTime) {
        return '未设置';
      }
      
      if (!openTime) {
        return `结束：${closeTime}`;
      }
      
      if (!closeTime) {
        return `开始：${openTime}`;
      }
      
      return `${openTime} - ${closeTime}`;
    }
  }
};
</script>

<style scoped>
.window-management {
  padding: 20px;
  background-color: #f4f6f9;
  min-height: calc(100vh - 84px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background-color: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
}

.back-btn {
  margin-right: 16px;
  font-size: 14px;
}

.page-title {
  font-size: 22px;
  color: #304156;
  margin: 0;
  font-weight: 600;
  position: relative;
  padding-left: 15px;
  border-left: 4px solid #FF9E2C;
}

.add-btn {
  background-color: #FF9E2C;
  border-color: #FF9E2C;
  transition: all 0.3s;
}

.add-btn:hover, .add-btn:focus {
  background-color: #f08c1a;
  border-color: #f08c1a;
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(255, 158, 44, 0.3);
}

.filter-toolbar {
  background-color: #fff;
  padding: 16px 20px;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.filter-form .el-form-item {
  margin-bottom: 0;
  margin-right: 20px;
}

.page-content {
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  padding: 0;
  margin-bottom: 20px;
  overflow: hidden;
}

.loading-container {
  padding: 30px;
}

.window-name-cell {
  display: flex;
  align-items: center;
}

.window-name {
  margin-right: 10px;
  font-weight: 500;
}

.dish-dialog-header {
  margin-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 15px;
}

.dish-dialog-header h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #303133;
}

.dish-dialog-header p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.dish-list-placeholder {
  min-height: 200px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 30px 0;
}

.dish-loading {
  padding: 20px;
  min-height: 200px;
}

.dish-dialog-footer {
  margin-top: 20px;
  text-align: center;
}

.pagination-container {
  padding: 15px 20px;
  text-align: right;
  background-color: #fff;
  border-top: 1px solid #ebeef5;
}

/* 表格样式调整 */
::v-deep .el-table th {
  background-color: #F5F7FA !important;
  color: #606266;
  font-weight: bold;
}

::v-deep .el-table--striped .el-table__body tr.el-table__row--striped td {
  background-color: #FAFAFA;
}

::v-deep .el-tag--mini {
  height: 18px;
  line-height: 16px;
  padding: 0 6px;
}

::v-deep .el-button--mini {
  padding: 7px;
}

::v-deep .el-dialog__body {
  padding: 20px 30px;
}

/* 添加响应式调整 */
@media screen and (max-width: 768px) {
  .window-management {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-left {
    margin-bottom: 15px;
    width: 100%;
  }
  
  .add-btn {
    width: 100%;
  }
  
  .filter-form {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .filter-form .el-form-item {
    width: 100%;
    margin-right: 0;
    margin-bottom: 10px;
  }
  
  .time-range-picker {
    flex-direction: column;
  }
  
  .time-picker-item {
    width: 100%;
    margin-bottom: 10px;
  }
  
  .time-separator {
    width: 100%;
    text-align: center;
    margin: 5px 0;
  }
}

/* 添加一些动画效果 */
.el-table__row {
  transition: all 0.3s;
}

.el-table__row:hover {
  background-color: #f0f7ff !important;
  transform: translateY(-2px);
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style> 