<template>
  <div class="notification-management">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <el-icon><Bell /></el-icon>
          通知管理
        </h1>
        <p class="page-description">管理系统通知消息，支持多端推送和个性化配置</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          新增通知
        </el-button>
      </div>
    </div>

    <!-- 筛选和搜索 -->
    <el-card class="filter-card">
      <!-- 快速筛选标签 -->
      <div class="quick-filters">
        <div class="quick-filter-group">
          <span class="filter-label">状态筛选：</span>
          <el-tag
            v-for="status in statusOptions"
            :key="status.value"
            :type="filterForm.status === status.value ? 'primary' : ''"
            :effect="filterForm.status === status.value ? 'dark' : 'plain'"
            class="quick-tag"
            @click="handleQuickFilter('status', status.value)"
          >
            {{ status.label }}
          </el-tag>
          <el-tag
            :type="!filterForm.status ? 'primary' : ''"
            :effect="!filterForm.status ? 'dark' : 'plain'"
            class="quick-tag"
            @click="handleQuickFilter('status', '')"
          >
            全部状态
          </el-tag>
        </div>

        <div class="quick-filter-group">
          <span class="filter-label">通知范围：</span>
          <el-tag
            :type="filterForm.restaurantId === 'global' ? 'primary' : ''"
            :effect="filterForm.restaurantId === 'global' ? 'dark' : 'plain'"
            class="quick-tag"
            @click="handleQuickFilter('restaurantId', 'global')"
          >
            全局通知
          </el-tag>
          <el-tag
            :type="filterForm.restaurantId === 'restaurant' ? 'primary' : ''"
            :effect="filterForm.restaurantId === 'restaurant' ? 'dark' : 'plain'"
            class="quick-tag"
            @click="handleQuickFilter('restaurantId', 'restaurant')"
          >
            餐厅通知
          </el-tag>
          <el-tag
            :type="!filterForm.restaurantId ? 'primary' : ''"
            :effect="!filterForm.restaurantId ? 'dark' : 'plain'"
            class="quick-tag"
            @click="handleQuickFilter('restaurantId', '')"
          >
            全部范围
          </el-tag>
        </div>
      </div>

      <!-- 详细筛选器 -->
      <el-form :model="filterForm" class="filter-form">
        <el-row :gutter="16">
          <el-col :sm="24" :md="6">
            <el-form-item label="通知状态">
              <el-select v-model="filterForm.status" clearable placeholder="选择状态" style="width: 100%">
                <el-option label="草稿" value="draft">
                  <span style="float: left">草稿</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">未发布</span>
                </el-option>
                <el-option label="已发布" value="published">
                  <span style="float: left">已发布</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">正在使用</span>
                </el-option>
                <el-option label="已归档" value="archived">
                  <span style="float: left">已归档</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">历史数据</span>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :sm="24" :md="6">
            <el-form-item label="目标用户">
              <el-select v-model="filterForm.userType" clearable placeholder="选择用户类型" style="width: 100%">
                <el-option label="全部用户" value="all">
                  <span style="float: left">全部用户</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">广播</span>
                </el-option>
                <el-option label="学生用户" value="campus">
                  <span style="float: left">学生用户</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">校园端</span>
                </el-option>
                <el-option label="窗口员工" value="window_staff">
                  <span style="float: left">窗口员工</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">移动端</span>
                </el-option>
                <el-option label="管理员" value="admin">
                  <span style="float: left">管理员</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">后台</span>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :sm="24" :md="6">
            <el-form-item label="通知类型">
              <el-select v-model="filterForm.type" clearable placeholder="选择类型" style="width: 100%">
                <el-option-group label="学生端通知">
                  <el-option label="用餐通知" value="meal" />
                  <el-option label="订单通知" value="order" />
                  <el-option label="优惠活动" value="promotion" />
                  <el-option label="校园公告" value="campus" />
                  <el-option label="食堂动态" value="canteen" />
                  <el-option label="系统通知" value="system" />
                </el-option-group>
                <el-option-group label="移动端通知">
                  <el-option label="活动通知" value="activity" />
                </el-option-group>
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :sm="24" :md="6">
            <el-form-item label="餐厅范围">
              <el-select 
                v-model="filterForm.specificRestaurantId" 
                clearable 
                placeholder="选择餐厅" 
                style="width: 100%"
                filterable
                :loading="restaurantLoading"
              >
                <el-option label="全局通知" value="null">
                  <span style="float: left">全局通知</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">所有餐厅</span>
                </el-option>
                <el-option
                  v-for="restaurant in restaurantList"
                  :key="restaurant.id"
                  :label="restaurant.name"
                  :value="restaurant.id"
                >
                  <span style="float: left">{{ restaurant.name }}</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">{{ restaurant.location }}</span>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :sm="24" :md="12">
            <el-form-item label="搜索内容">
              <el-input
                v-model="filterForm.keyword"
                placeholder="搜索通知标题、内容..."
                clearable
                style="width: 100%"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>

          <el-col :sm="24" :md="6">
            <el-form-item label="创建时间">
              <el-date-picker
                v-model="filterForm.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 100%"
                size="default"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>

          <el-col :sm="24" :md="6">
            <el-form-item label=" " class="filter-actions">
              <el-button type="primary" @click="handleSearch" style="width: 100%">
                <el-icon><Search /></el-icon>
                搜索筛选
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="24">
            <div class="filter-footer">
              <div class="filter-stats">
                <el-text type="info" size="small">
                  当前筛选：{{ getFilterSummary() }}
                </el-text>
              </div>
              <div class="filter-actions-right">
                <el-button @click="resetFilter" text>
                  <el-icon><RefreshRight /></el-icon>
                  重置筛选
                </el-button>
                <el-button @click="showAdvancedFilter" text type="primary" v-if="!showAdvanced">
                  高级筛选
                </el-button>
                <el-button @click="showAdvancedFilter" text v-else>
                  收起高级
                </el-button>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <div class="table-header">
        <div class="table-title">通知列表（共 {{ pagination.total }} 条）</div>
        <div class="table-actions">
          <el-button 
            type="primary" 
            :disabled="selectedNotifications.length === 0"
            @click="handleBatchPublish"
          >
            批量发布
          </el-button>
          <el-button 
            type="warning" 
            :disabled="selectedNotifications.length === 0"
            @click="handleBatchArchive"
          >
            批量归档
          </el-button>
          <el-button 
            type="danger" 
            :disabled="selectedNotifications.length === 0"
            @click="handleBatchDelete"
          >
            批量删除
          </el-button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="notificationList"
        @selection-change="handleSelectionChange"
        class="notification-table"
      >
        <el-table-column type="selection" width="55" />
        
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <div class="notification-title" @click="showNotificationDetail(row)">
              <el-tag 
                v-if="row.priority && row.priority > 2"
                :type="getPriorityType(row.priority)"
                size="small"
                class="priority-tag"
              >
                {{ getPriorityText(row.priority) }}
              </el-tag>
              <span class="title-text">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="userType" label="目标用户" width="120">
          <template #default="{ row }">
            <el-tag :type="getUserTypeColor(row.userType)">
              {{ getUserTypeText(row.userType) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="restaurantId" label="通知范围" width="140">
          <template #default="{ row }">
            <el-tag v-if="!row.restaurantId" type="info" effect="plain">
              全局通知
            </el-tag>
            <el-tag v-else type="warning" effect="plain">
              {{ getRestaurantName(row.restaurantId) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="isRead" label="阅读状态" width="100">
          <template #default="{ row }">
            <el-icon v-if="row.isRead === 1" color="#67c23a"><Select /></el-icon>
            <el-icon v-else color="#f56c6c"><Close /></el-icon>
          </template>
        </el-table-column>

        <el-table-column prop="sendTime" label="发送时间" width="160">
          <template #default="{ row }">
            <span v-if="row.sendTime">
              {{ formatDateTime(row.sendTime) }}
            </span>
            <span v-else class="text-muted">未发送</span>
          </template>
        </el-table-column>

        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button-group>
              <el-button 
                v-if="row.status === 'draft'"
                type="success" 
                size="small"
                @click="handlePublish(row)"
              >
                发布
              </el-button>
              <el-button 
                v-if="row.status === 'draft'"
                type="primary" 
                size="small"
                @click="showEditDialog(row)"
              >
                编辑
              </el-button>
              <el-button 
                type="info" 
                size="small"
                @click="showNotificationDetail(row)"
              >
                详情
              </el-button>
              <el-button 
                v-if="row.status === 'published'"
                type="warning" 
                size="small"
                @click="handleArchive(row)"
              >
                归档
              </el-button>
              <el-button 
                type="danger" 
                size="small"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          :current-page="pagination.page"
          :page-size="pagination.size"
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
      width="900px"
      destroy-on-close
    >
      <el-form
        ref="notificationFormRef"
        :model="notificationForm"
        :rules="notificationRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="通知标题" prop="title">
              <el-input v-model="notificationForm.title" placeholder="请输入通知标题" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="目标用户" prop="userType">
              <el-select v-model="notificationForm.userType" placeholder="请选择目标用户">
                <el-option label="全部用户" value="all" />
                <el-option label="学生用户" value="campus" />
                <el-option label="窗口员工" value="window_staff" />
                <el-option label="管理员" value="admin" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="通知类型" prop="type">
              <el-select v-model="notificationForm.type" placeholder="请选择类型">
                <el-option-group label="学生端">
                  <el-option label="用餐通知" value="meal" />
                  <el-option label="订单通知" value="order" />
                  <el-option label="优惠活动" value="promotion" />
                  <el-option label="校园公告" value="campus" />
                  <el-option label="食堂动态" value="canteen" />
                  <el-option label="系统通知" value="system" />
                </el-option-group>
                <el-option-group label="移动端">
                  <el-option label="活动通知" value="activity" />
                </el-option-group>
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="通知状态" prop="status">
              <el-select v-model="notificationForm.status" placeholder="请选择状态">
                <el-option label="草稿" value="draft" />
                <el-option label="已发布" value="published" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="通知范围">
              <el-radio-group v-model="notificationScope" @change="handleScopeChange">
                <el-radio label="global">全局通知（所有餐厅）</el-radio>
                <el-radio label="restaurant">指定餐厅通知</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>

          <el-col v-if="notificationScope === 'restaurant'" :span="24">
            <el-form-item label="目标餐厅" prop="restaurantId">
              <el-select 
                v-model="notificationForm.restaurantId" 
                placeholder="请选择餐厅"
                filterable
                clearable
                :loading="restaurantLoading"
              >
                <el-option
                  v-for="restaurant in restaurantList"
                  :key="restaurant.id"
                  :label="`${restaurant.name} (${restaurant.location})`"
                  :value="restaurant.id"
                >
                  <span style="float: left">{{ restaurant.name }}</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">
                    {{ restaurant.location }}
                  </span>
                </el-option>
              </el-select>
              <div class="form-tip">
                选择特定餐厅后，通知将只发送给该餐厅相关的用户
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="通知内容" prop="content">
              <el-input
                v-model="notificationForm.content"
                type="textarea"
                :rows="6"
                placeholder="请输入通知内容"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">
            {{ isEditing ? '更新' : '创建' }}
          </el-button>
          <el-button 
            v-if="!isEditing" 
            type="success" 
            @click="handleSubmitAndPublish"
          >
            创建并发布
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 通知详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="通知详情"
      width="900px"
      destroy-on-close
    >
      <div v-if="currentNotification" class="notification-detail">
        <div class="detail-header">
          <h3>{{ currentNotification.title }}</h3>
          <div class="detail-tags">
            <el-tag :type="getPriorityType(currentNotification.priority)">
              {{ getPriorityText(currentNotification.priority) }}
            </el-tag>
            <el-tag :type="getStatusType(currentNotification.status)">
              {{ getStatusText(currentNotification.status) }}
            </el-tag>
            <el-tag :type="getTypeColor(currentNotification.type)">
              {{ getTypeText(currentNotification.type) }}
            </el-tag>
            <el-tag :type="getUserTypeColor(currentNotification.userType)">
              {{ getUserTypeText(currentNotification.userType) }}
            </el-tag>
          </div>
        </div>

        <el-row :gutter="20" class="detail-info">
          <el-col :span="12">
            <div class="info-item">
              <span class="label">通知ID：</span>
              <span class="value">{{ currentNotification.id }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="label">阅读状态：</span>
              <span class="value">
                <el-tag :type="currentNotification.isRead === 1 ? 'success' : 'danger'" size="small">
                  {{ currentNotification.isRead === 1 ? '已读' : '未读' }}
                </el-tag>
              </span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="label">发送时间：</span>
              <span class="value">{{ currentNotification.sendTime ? formatDateTime(currentNotification.sendTime) : '未发送' }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="label">阅读时间：</span>
              <span class="value">{{ currentNotification.readTime ? formatDateTime(currentNotification.readTime) : '未阅读' }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="label">创建时间：</span>
              <span class="value">{{ formatDateTime(currentNotification.createdAt) }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="label">通知范围：</span>
              <span class="value">
                <el-tag v-if="!currentNotification.restaurantId" type="info" effect="plain">
                  全局通知
                </el-tag>
                <el-tag v-else type="warning" effect="plain">
                  {{ getRestaurantName(currentNotification.restaurantId) }}
                </el-tag>
              </span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="label">链接信息：</span>
              <span class="value">
                {{ currentNotification.linkType ? `${currentNotification.linkType}:${currentNotification.linkId}` : '无链接' }}
              </span>
            </div>
          </el-col>
        </el-row>

        <div class="detail-content">
          <h4>通知内容</h4>
          <p>{{ currentNotification.content }}</p>
        </div>

        <div v-if="currentNotification.image" class="detail-image">
          <h4>通知图片</h4>
          <el-image 
            :src="currentNotification.image" 
            style="max-width: 100%; max-height: 300px;"
            fit="contain"
            :preview-src-list="[currentNotification.image]"
          />
        </div>

        <div v-if="currentNotification.data" class="detail-data">
          <h4>附加数据</h4>
          <pre>{{ formatJsonData(currentNotification.data) }}</pre>
        </div>
      </div>
    </el-dialog>

    <!-- 统计分析对话框 -->
    <el-dialog
      v-model="statisticsDialogVisible"
      title="通知统计分析"
      width="1000px"
      destroy-on-close
    >
      <div v-loading="statisticsLoading" class="statistics-content">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-item">
                <div class="stat-number">{{ statistics.total || 0 }}</div>
                <div class="stat-label">总通知数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-item">
                <div class="stat-number">{{ statistics.published || 0 }}</div>
                <div class="stat-label">已发布</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-item">
                <div class="stat-number">{{ statistics.draft || 0 }}</div>
                <div class="stat-label">草稿</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-item">
                <div class="stat-number">{{ statistics.archived || 0 }}</div>
                <div class="stat-label">已归档</div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card>
              <div slot="header">按用户类型分布</div>
              <div v-if="statistics.byUserType">
                <div v-for="(count, userType) in statistics.byUserType" :key="userType" class="type-stat">
                  <span>{{ getUserTypeText(userType) }}</span>
                  <el-tag>{{ count }}</el-tag>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <div slot="header">按通知类型分布</div>
              <div v-if="statistics.byType">
                <div v-for="(count, type) in statistics.byType" :key="type" class="type-stat">
                  <span>{{ getTypeText(type) }}</span>
                  <el-tag>{{ count }}</el-tag>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, RefreshRight, Bell, DataAnalysis, Select, Close } from '@element-plus/icons-vue'
import { notificationsAPI } from '@/api/notifications'
import dayjs from 'dayjs'

// 响应式数据
const loading = ref(false)
const notificationList = ref([])
const selectedNotifications = ref([])

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 筛选表单
const filterForm = reactive({
  status: '',
  userType: '',
  type: '',
  keyword: '',
  restaurantId: '',
  specificRestaurantId: '',
  dateRange: null
})

// 新增数据
const showAdvanced = ref(false)

// 状态选项
const statusOptions = [
  { label: '草稿', value: 'draft' },
  { label: '已发布', value: 'published' },
  { label: '已归档', value: 'archived' }
]

// 对话框相关
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const statisticsDialogVisible = ref(false)
const currentNotification = ref(null)
const isEditing = ref(false)
const statisticsLoading = ref(false)
const statistics = ref({})

const dialogTitle = computed(() => {
  return isEditing.value ? '编辑通知' : '新增通知'
})

// 表单数据
const notificationForm = reactive({
  title: '',
  content: '',
  type: '',
  userType: 'all',
  status: 'draft',
  restaurantId: null
})

// 餐厅相关数据
const restaurantList = ref([])
const restaurantLoading = ref(false)
const notificationScope = ref('global') // 'global' 或 'restaurant'

// 表单验证规则
const notificationRules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ],
  userType: [
    { required: true, message: '请选择目标用户', trigger: 'change' }
  ]
}

const notificationFormRef = ref()

// 方法
const fetchNotificationList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...filterForm
    }

    // 处理餐厅筛选逻辑
    if (filterForm.restaurantId === 'global') {
      // 只查询全局通知（restaurantId为null的）
      params.restaurantId = 'null'
    } else if (filterForm.restaurantId === 'restaurant') {
      // 只查询餐厅通知（restaurantId不为null的）
      params.restaurantId = 'not_null'
    } else if (filterForm.specificRestaurantId) {
      // 查询特定餐厅的通知
      if (filterForm.specificRestaurantId === 'null') {
        params.restaurantId = 'null'
      } else {
        params.restaurantId = filterForm.specificRestaurantId
      }
    }

    // 处理时间范围
    if (filterForm.dateRange && filterForm.dateRange.length === 2) {
      params.startDate = filterForm.dateRange[0]
      params.endDate = filterForm.dateRange[1]
    }

    // 过滤空值参数
    Object.keys(params).forEach(key => {
      if (params[key] === '' || params[key] === null || params[key] === undefined) {
        delete params[key]
      }
    })

    // 移除不需要传递给后端的前端筛选字段
    delete params.specificRestaurantId
    delete params.dateRange

    const response = await notificationsAPI.getNotificationList(params)
    if (response.code === 200) {
      notificationList.value = response.data.list || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.message || '获取通知列表失败')
    }
  } catch (error) {
    ElMessage.error('获取通知列表失败：' + (error.message || '网络错误'))
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchNotificationList()
}

const resetFilter = () => {
  Object.assign(filterForm, {
    status: '',
    userType: '',
    type: '',
    keyword: '',
    restaurantId: '',
    specificRestaurantId: '',
    dateRange: null
  })
  handleSearch()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchNotificationList()
}

const handlePageSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchNotificationList()
}

const handleSelectionChange = (selection) => {
  selectedNotifications.value = selection
}

const showCreateDialog = () => {
  isEditing.value = false
  resetForm()
  // 如果餐厅列表为空，先加载
  if (restaurantList.value.length === 0) {
    fetchRestaurantList()
  }
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  isEditing.value = true
  Object.assign(notificationForm, {
    ...row,
  })
  // 设置通知范围
  if (row.restaurantId) {
    notificationScope.value = 'restaurant'
  } else {
    notificationScope.value = 'global'
  }
  currentNotification.value = row
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(notificationForm, {
    title: '',
    content: '',
    type: '',
    userType: 'all',
    status: 'draft',
    restaurantId: null
  })
  notificationScope.value = 'global'
  notificationFormRef.value?.resetFields()
}

const handleSubmit = async () => {
  try {
    await notificationFormRef.value.validate()
    
    const submitData = { ...notificationForm }
    
    if (isEditing.value) {
      const response = await notificationsAPI.updateNotification(currentNotification.value.id, submitData)
      if (response.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        fetchNotificationList()
      } else {
        ElMessage.error(response.message || '更新失败')
      }
    } else {
      const response = await notificationsAPI.createNotification(submitData)
      if (response.code === 200) {
        ElMessage.success('创建成功')
        dialogVisible.value = false
        fetchNotificationList()
      } else {
        ElMessage.error(response.message || '创建失败')
      }
    }
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败：' + (error.message || '网络错误'))
    }
  }
}

const handleSubmitAndPublish = async () => {
  try {
    await notificationFormRef.value.validate()
    
    const submitData = { ...notificationForm, status: 'published' }
    
    const response = await notificationsAPI.createNotification(submitData)
    if (response.code === 200) {
      ElMessage.success('创建并发布成功')
      dialogVisible.value = false
      fetchNotificationList()
    } else {
      ElMessage.error(response.message || '创建失败')
    }
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败：' + (error.message || '网络错误'))
    }
  }
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发布这个通知吗？', '确认发布', {
      type: 'warning'
    })
    
    const response = await notificationsAPI.publishNotification(row.id)
    if (response.code === 200) {
      ElMessage.success('发布成功')
      fetchNotificationList()
    } else {
      ElMessage.error(response.message || '发布失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('发布失败：' + (error.message || '网络错误'))
    }
  }
}

const handleArchive = async (row) => {
  try {
    await ElMessageBox.confirm('确定要归档这个通知吗？', '确认归档', {
      type: 'warning'
    })
    
    // 使用更新接口将状态改为archived
    const response = await notificationsAPI.updateNotification(row.id, { status: 'archived' })
    if (response.code === 200) {
      ElMessage.success('归档成功')
      fetchNotificationList()
    } else {
      ElMessage.error(response.message || '归档失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('归档失败：' + (error.message || '网络错误'))
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个通知吗？删除后无法恢复！', '确认删除', {
      type: 'warning'
    })
    
    const response = await notificationsAPI.deleteNotification(row.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      fetchNotificationList()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败：' + (error.message || '网络错误'))
    }
  }
}

const handleBatchPublish = async () => {
  try {
    await ElMessageBox.confirm('确定要批量发布选中的通知吗？', '确认批量发布', {
      type: 'warning'
    })
    
    const ids = selectedNotifications.value.map(item => item.id)
    const response = await notificationsAPI.batchAction({
      action: 'publish',
      ids: ids
    })
    
    if (response.code === 200) {
      ElMessage.success(`批量发布成功，处理了 ${ids.length} 条通知`)
      fetchNotificationList()
    } else {
      ElMessage.error(response.message || '批量发布失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量发布失败：' + (error.message || '网络错误'))
    }
  }
}

const handleBatchArchive = async () => {
  try {
    await ElMessageBox.confirm('确定要批量归档选中的通知吗？', '确认批量归档', {
      type: 'warning'
    })
    
    const ids = selectedNotifications.value.map(item => item.id)
    const response = await notificationsAPI.batchAction({
      action: 'archive',
      ids: ids
    })
    
    if (response.code === 200) {
      ElMessage.success(`批量归档成功，处理了 ${ids.length} 条通知`)
      fetchNotificationList()
    } else {
      ElMessage.error(response.message || '批量归档失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量归档失败：' + (error.message || '网络错误'))
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要批量删除选中的通知吗？删除后无法恢复！', '确认批量删除', {
      type: 'warning'
    })
    
    const ids = selectedNotifications.value.map(item => item.id)
    const response = await notificationsAPI.batchAction({
      action: 'delete',
      ids: ids
    })
    
    if (response.code === 200) {
      ElMessage.success(`批量删除成功，处理了 ${ids.length} 条通知`)
      fetchNotificationList()
    } else {
      ElMessage.error(response.message || '批量删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败：' + (error.message || '网络错误'))
    }
  }
}

const showNotificationDetail = async (row) => {
  try {
    const response = await notificationsAPI.getNotificationDetail(row.id)
    if (response.code === 200) {
      currentNotification.value = response.data
      detailDialogVisible.value = true
    } else {
      ElMessage.error(response.message || '获取详情失败')
    }
  } catch (error) {
    ElMessage.error('获取详情失败：' + (error.message || '网络错误'))
  }
}

const showStatistics = async () => {
  try {
    statisticsLoading.value = true
    statisticsDialogVisible.value = true
    
    const response = await notificationsAPI.getStatistics()
    if (response.code === 200) {
      statistics.value = response.data
    } else {
      ElMessage.error(response.message || '获取统计数据失败')
    }
  } catch (error) {
    ElMessage.error('获取统计数据失败：' + (error.message || '网络错误'))
  } finally {
    statisticsLoading.value = false
  }
}

// 辅助方法
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
}

const formatJsonData = (data) => {
  if (!data) return ''
  try {
    return JSON.stringify(JSON.parse(data), null, 2)
  } catch (e) {
    return data
  }
}

const getPriorityType = (priority) => {
  const p = Number(priority)
  if (p >= 3) return 'danger'
  if (p === 2) return 'warning'
  return 'info'
}

const getPriorityText = (priority) => {
  const p = Number(priority)
  if (p >= 3) return '高'
  if (p === 2) return '中'
  return '低'
}

const getStatusType = (status) => {
  const types = {
    draft: 'info',
    published: 'success',
    archived: 'warning'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    draft: '草稿',
    published: '已发布',
    archived: '已归档'
  }
  return texts[status] || status
}

const getUserTypeColor = (userType) => {
  const colors = {
    all: 'primary',
    campus: 'success',
    window_staff: 'warning',
    admin: 'danger'
  }
  return colors[userType] || ''
}

const getUserTypeText = (userType) => {
  const texts = {
    all: '全部用户',
    campus: '学生用户',
    window_staff: '窗口员工',
    admin: '管理员'
  }
  return texts[userType] || userType
}

const getTypeColor = (type) => {
  const colors = {
    // 学生端
    meal: 'success',
    order: 'success',
    promotion: 'warning',
    campus: 'info',
    canteen: 'primary',
    system: 'primary',
    // 移动端
    activity: 'success'
  }
  return colors[type] || ''
}

const getTypeText = (type) => {
  const texts = {
    // 学生端
    meal: '用餐通知',
    order: '订单通知',
    promotion: '优惠活动',
    campus: '校园公告',
    canteen: '食堂动态',
    system: '系统通知',
    // 移动端
    activity: '活动通知'
  }
  return texts[type] || type
}

// 餐厅相关方法
const fetchRestaurantList = async () => {
  try {
    restaurantLoading.value = true
    const response = await notificationsAPI.getRestaurants()
    if (response.code === 200) {
      restaurantList.value = response.data || []
    } else {
      ElMessage.error('获取餐厅列表失败：' + response.message)
    }
  } catch (error) {
    ElMessage.error('获取餐厅列表失败：' + (error.message || '网络错误'))
  } finally {
    restaurantLoading.value = false
  }
}

const handleScopeChange = (scope) => {
  if (scope === 'global') {
    // 全局通知，清空餐厅选择
    notificationForm.restaurantId = null
  }
}

const getRestaurantName = (restaurantId) => {
  if (!restaurantId) return '全局通知'
  const restaurant = restaurantList.value.find(r => r.id === restaurantId)
  return restaurant ? restaurant.name : `餐厅#${restaurantId}`
}

// 新增方法
const handleQuickFilter = (field, value) => {
  filterForm[field] = filterForm[field] === value ? '' : value
  handleSearch()
}

const showAdvancedFilter = () => {
  showAdvanced.value = !showAdvanced.value
}

const getFilterSummary = () => {
  const filters = []
  
  if (filterForm.status) {
    const statusText = statusOptions.find(s => s.value === filterForm.status)?.label
    filters.push(`状态=${statusText}`)
  }
  
  if (filterForm.userType) {
    const userTypeText = getUserTypeText(filterForm.userType)
    filters.push(`用户=${userTypeText}`)
  }
  
  if (filterForm.type) {
    const typeText = getTypeText(filterForm.type)
    filters.push(`类型=${typeText}`)
  }
  
  if (filterForm.specificRestaurantId === 'null') {
    filters.push('范围=全局通知')
  } else if (filterForm.specificRestaurantId) {
    const restaurantName = getRestaurantName(filterForm.specificRestaurantId)
    filters.push(`餐厅=${restaurantName}`)
  }
  
  if (filterForm.keyword) {
    filters.push(`关键词="${filterForm.keyword}"`)
  }
  
  if (filterForm.dateRange && filterForm.dateRange.length === 2) {
    filters.push(`时间=${filterForm.dateRange[0]}至${filterForm.dateRange[1]}`)
  }
  
  return filters.length > 0 ? filters.join('，') : '无筛选条件'
}

// 生命周期
onMounted(() => {
  fetchNotificationList()
  fetchRestaurantList() // 初始化时加载餐厅列表
})
</script>

<style scoped>
.notification-management {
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

.header-actions {
  display: flex;
  gap: 12px;
}

.filter-card,
.table-card {
  margin-bottom: 20px;
}

.filter-form {
  margin: 0;
}

/* 快速筛选样式 */
.quick-filters {
  margin-bottom: 20px;
  padding: 16px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.quick-filter-group {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  flex-wrap: wrap;
  gap: 8px;
}

.quick-filter-group:last-child {
  margin-bottom: 0;
}

.filter-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-regular);
  margin-right: 12px;
  white-space: nowrap;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.3s ease;
  margin: 0;
}

.quick-tag:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 筛选表单样式 */
.filter-form .el-form-item {
  margin-bottom: 16px;
}

.filter-form .el-form-item__label {
  font-weight: 500;
  color: var(--el-text-color-regular);
}

.filter-actions {
  display: flex;
  align-items: end;
}

/* 筛选器底部 */
.filter-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid var(--el-border-color-lighter);
  margin-top: 8px;
}

.filter-stats {
  flex: 1;
}

.filter-actions-right {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .quick-filter-group {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .filter-label {
    margin-bottom: 8px;
    margin-right: 0;
  }
  
  .filter-footer {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }
  
  .filter-actions-right {
    width: 100%;
    justify-content: flex-end;
  }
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

.notification-title {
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
  flex-wrap: wrap;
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
  width: 100px;
  flex-shrink: 0;
}

.info-item .value {
  color: var(--el-text-color-primary);
  flex: 1;
}

.detail-content,
.detail-image,
.detail-data {
  margin-bottom: 20px;
}

.detail-content h4,
.detail-image h4,
.detail-data h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-regular);
}

.detail-content p {
  margin: 0;
  line-height: 1.6;
  color: var(--el-text-color-primary);
  white-space: pre-wrap;
}

.detail-data pre {
  background: var(--el-fill-color-lighter);
  padding: 12px;
  border-radius: 4px;
  margin: 0;
  font-size: 12px;
  overflow-x: auto;
}

.text-muted {
  color: var(--el-text-color-placeholder);
}

.statistics-content {
  min-height: 400px;
}

.stat-card {
  text-align: center;
}

.stat-item {
  padding: 20px;
}

.stat-number {
  font-size: 36px;
  font-weight: bold;
  color: var(--el-color-primary);
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: var(--el-text-color-regular);
}

.type-stat {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.type-stat:last-child {
  border-bottom: none;
}

.form-tip {
  margin-top: 4px;
  font-size: 12px;
  color: var(--el-text-color-placeholder);
  line-height: 1.4;
}

.el-select .el-select__tags {
  max-width: calc(100% - 32px);
}
</style> 