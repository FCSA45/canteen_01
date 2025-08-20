<template>
  <div class="exchange-management">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">
          <el-icon><Trophy /></el-icon>
          GUET积分兑换管理
        </h1>
        <p class="page-subtitle">管理GUET食堂特色物品兑换和兑换码验证</p>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="showAddItemDialog" size="large">
          <el-icon><Plus /></el-icon>
          添加物品
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon total">
              <el-icon><DataBoard /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statistics.total_exchanges || 0 }}</div>
              <div class="stat-label">总兑换数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon pending">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statistics.pending_count || 0 }}</div>
              <div class="stat-label">待领取</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon claimed">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statistics.claimed_count || 0 }}</div>
              <div class="stat-label">已领取</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon success">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statistics.success_rate || 0 }}%</div>
              <div class="stat-label">成功率</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 功能标签页 -->
    <el-tabs v-model="activeTab" class="main-tabs">
      <!-- 兑换码验证 -->
      <el-tab-pane label="兑换码验证" name="verify">
        <div class="tab-content">
          <div class="verify-section">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>兑换码验证</span>
                  <el-tag type="info">扫码或手动输入兑换码</el-tag>
                </div>
              </template>
              
              <div class="verify-form">
                <el-form :model="verifyForm" label-width="100px">
                  <el-form-item label="兑换码">
                    <el-input 
                      v-model="verifyForm.exchangeCode" 
                      placeholder="请输入8位兑换码"
                      size="large"
                      maxlength="8"
                      clearable
                      @keyup.enter="previewExchangeCode"
                    >
                      <template #append>
                        <el-button @click="previewExchangeCode" :loading="verifyLoading">
                          <el-icon><Search /></el-icon>
                          查询
                        </el-button>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="领取地点">
                    <el-select v-model="verifyForm.claimLocation" size="large">
                      <el-option v-for="location in availableLocations" :key="location.id" :label="location.name" :value="location.name" />
                    </el-select>
                  </el-form-item>
                </el-form>
              </div>

              <!-- 兑换码预览信息 -->
              <div v-if="codeInfo" class="code-preview">
                <el-divider>兑换码信息</el-divider>
                <div class="code-info-grid">
                  <div class="info-item">
                    <label>兑换码:</label>
                    <span class="code-value">{{ codeInfo.exchange_code }}</span>
                  </div>
                  <div class="info-item">
                    <label>物品名称:</label>
                    <span>{{ codeInfo.item_name }}</span>
                  </div>
                  <div class="info-item">
                    <label>分类:</label>
                    <el-tag>{{ getCategoryLabel(codeInfo.item_category) }}</el-tag>
                  </div>
                  <div class="info-item">
                    <label>数量:</label>
                    <span>{{ codeInfo.quantity }}</span>
                  </div>
                  <div class="info-item">
                    <label>消费积分:</label>
                    <span class="points">{{ codeInfo.points_used }}</span>
                  </div>
                  <div class="info-item">
                    <label>用户:</label>
                    <span>{{ codeInfo.username }}（{{ codeInfo.nickname }}）</span>
                  </div>
                  <div class="info-item">
                    <label>生成时间:</label>
                    <span>{{ formatDateTime(codeInfo.generated_at) }}</span>
                  </div>
                  <div class="info-item">
                    <label>过期时间:</label>
                    <span>{{ formatDateTime(codeInfo.expires_at) }}</span>
                  </div>
                  <div class="info-item">
                    <label>状态:</label>
                    <el-tag :type="getStatusType(codeInfo.current_status)">
                      {{ getStatusLabel(codeInfo.current_status) }}
                    </el-tag>
                  </div>
                </div>

                <div class="verify-actions">
                  <el-button 
                    type="success" 
                    size="large"
                    @click="confirmVerify"
                    :loading="confirmLoading"
                    :disabled="codeInfo.current_status !== 'pending'"
                  >
                    <el-icon><Check /></el-icon>
                    确认领取
                  </el-button>
                  <el-button size="large" @click="resetVerifyForm">
                    <el-icon><RefreshLeft /></el-icon>
                    重置
                  </el-button>
                </div>
              </div>
            </el-card>
          </div>
        </div>
      </el-tab-pane>

      <!-- 物品管理 -->
      <el-tab-pane label="物品管理" name="items">
        <div class="tab-content">
          <!-- 搜索筛选 -->
          <div class="search-section">
            <el-form :model="itemsQuery" :inline="true">
              <el-form-item label="分类">
                <el-select v-model="itemsQuery.category" @change="loadExchangeItems">
                  <el-option label="全部" value="all" />
                  <el-option label="校园纪念品" value="memorial" />
                  <el-option label="学习用品" value="study" />
                  <el-option label="生活用品" value="life" />
                  <el-option label="数码配件" value="digital" />
                </el-select>
              </el-form-item>
              <el-form-item label="状态">
                <el-select v-model="itemsQuery.status" @change="loadExchangeItems">
                  <el-option label="全部" value="" />
                  <el-option label="正常" value="active" />
                  <el-option label="下架" value="inactive" />
                  <el-option label="售罄" value="sold_out" />
                </el-select>
              </el-form-item>
              <el-form-item label="排序">
                <el-select v-model="itemsQuery.orderBy" @change="loadExchangeItems">
                  <el-option label="默认排序" value="sort" />
                  <el-option label="积分升序" value="points_asc" />
                  <el-option label="积分降序" value="points_desc" />
                  <el-option label="销量降序" value="sales_desc" />
                  <el-option label="库存升序" value="stock_asc" />
                  <el-option label="库存降序" value="stock_desc" />
                  <el-option label="创建时间降序" value="created_desc" />
                </el-select>
              </el-form-item>
            </el-form>
          </div>

          <!-- 物品列表 -->
          <el-table 
            :data="exchangeItems" 
            v-loading="itemsLoading" 
            stripe
            border
            style="width: 100%"
          >
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="name" label="物品名称" min-width="150">
              <template #default="{ row }">
                <div class="item-name">
                  <span class="name">{{ row.name }}</span>
                  <el-tag v-if="row.is_featured" type="danger" size="small">精选</el-tag>
                  <el-tag v-if="row.is_new" type="success" size="small">新品</el-tag>
                  <el-tag v-if="row.is_hot" type="warning" size="small">热门</el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="code" label="编码" width="130" />
            <el-table-column prop="category" label="分类" width="100">
              <template #default="{ row }">
                <el-tag>{{ getCategoryLabel(row.category) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="points_required" label="所需积分" width="100">
              <template #default="{ row }">
                <span class="points">{{ row.points_required }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="stock" label="库存" width="80">
              <template #default="{ row }">
                <span :class="{ 'low-stock': row.stock <= 10 }">{{ row.stock }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="sales_count" label="销量" width="80" />
            <el-table-column prop="pending_count" label="待领取" width="80" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getItemStatusType(row.status)">
                  {{ getItemStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="editItem(row)">编辑</el-button>
        <el-button size="small" type="danger" @click="confirmDeleteItem(row)">删除</el-button>
                <el-dropdown @command="handleItemAction">
                  <el-button size="small" type="primary">
                    更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item :command="{action: 'status', row}">
                        状态管理
                      </el-dropdown-item>
                      <el-dropdown-item :command="{action: 'stock', row}">
                        库存管理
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
              v-model:current-page="itemsQuery.page"
              v-model:page-size="itemsQuery.size"
              :page-sizes="[10, 20, 50, 100]"
              :total="itemsTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadExchangeItems"
              @current-change="loadExchangeItems"
            />
          </div>
        </div>
      </el-tab-pane>

      <!-- 兑换记录 -->
      <el-tab-pane label="兑换记录" name="records">
        <div class="tab-content">
          <!-- 搜索筛选 -->
          <div class="search-section">
            <el-form :model="recordsQuery" :inline="true">
              <el-form-item label="状态">
                <el-select v-model="recordsQuery.status" @change="loadExchangeRecords">
                  <el-option label="全部" value="" />
                  <el-option label="待领取" value="pending" />
                  <el-option label="已领取" value="claimed" />
                  <el-option label="已过期" value="expired" />
                  <el-option label="已取消" value="cancelled" />
                </el-select>
              </el-form-item>
              <el-form-item label="分类">
                <el-select v-model="recordsQuery.category" @change="loadExchangeRecords">
                  <el-option label="全部" value="" />
                  <el-option label="校园纪念品" value="memorial" />
                  <el-option label="学习用品" value="study" />
                  <el-option label="生活用品" value="life" />
                  <el-option label="数码配件" value="digital" />
                </el-select>
              </el-form-item>
              <el-form-item label="用户">
                <el-input 
                  v-model="recordsQuery.username" 
                  placeholder="搜索用户名或昵称"
                  @keyup.enter="loadExchangeRecords"
                  clearable
                />
              </el-form-item>
              <el-form-item label="日期范围">
                <el-date-picker
                  v-model="recordsDateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  @change="handleDateRangeChange"
                  clearable
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="loadExchangeRecords">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 记录列表 -->
          <el-table 
            :data="exchangeRecords" 
            v-loading="recordsLoading" 
            stripe
            border
            style="width: 100%"
          >
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="exchange_code" label="兑换码" width="100">
              <template #default="{ row }">
                <span class="code-value">{{ row.exchange_code }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="username" label="用户" width="120">
              <template #default="{ row }">
                <div>
                  <div>{{ row.username }}</div>
                  <small style="color: #999;">{{ row.nickname }}</small>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="item_name" label="物品名称" min-width="150" />
            <el-table-column prop="quantity" label="数量" width="60" />
            <el-table-column prop="points_used" label="积分" width="80">
              <template #default="{ row }">
                <span class="points">{{ row.points_used }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="current_status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.current_status)">
                  {{ getStatusLabel(row.current_status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="generated_at" label="生成时间" width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.generated_at) }}
              </template>
            </el-table-column>
            <el-table-column prop="expires_at" label="过期时间" width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.expires_at) }}
              </template>
            </el-table-column>
            <el-table-column prop="claimed_at" label="领取时间" width="160">
              <template #default="{ row }">
                {{ row.claimed_at ? formatDateTime(row.claimed_at) : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="claim_location" label="领取地点" width="120">
              <template #default="{ row }">
                {{ row.claim_location || '-' }}
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="recordsQuery.page"
              v-model:page-size="recordsQuery.size"
              :page-sizes="[10, 20, 50, 100]"
              :total="recordsTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadExchangeRecords"
              @current-change="loadExchangeRecords"
            />
          </div>
        </div>
      </el-tab-pane>

      <!-- 统计分析 -->
      <el-tab-pane label="统计分析" name="statistics">
        <div class="tab-content">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-card>
                <template #header>
                  <span>热门物品排行</span>
                </template>
                <div v-loading="itemStatsLoading">
                  <div v-for="item in itemStatistics" :key="item.id" class="stat-item">
                    <div class="item-info">
                      <span class="item-name">{{ item.name }}</span>
                      <el-tag size="small">{{ getCategoryLabel(item.category) }}</el-tag>
                    </div>
                    <div class="item-stats">
                      <span class="stat-value">{{ item.period_exchange_count }}</span>
                      <span class="stat-label">次兑换</span>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card>
                <template #header>
                  <span>积分消耗排行</span>
                </template>
                <div v-loading="itemStatsLoading">
                  <div v-for="item in pointsStatistics" :key="item.id" class="stat-item">
                    <div class="item-info">
                      <span class="item-name">{{ item.name }}</span>
                      <el-tag size="small">{{ getCategoryLabel(item.category) }}</el-tag>
                    </div>
                    <div class="item-stats">
                      <span class="stat-value points">{{ item.period_points_consumed }}</span>
                      <span class="stat-label">积分</span>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>

      <!-- 地点管理 -->
      <el-tab-pane label="地点管理" name="locations">
        <div class="tab-content">
          <!-- 搜索筛选 -->
          <div class="search-section">
            <el-form :model="locationsQuery" :inline="true">
              <el-form-item label="地点名称">
                <el-input 
                  v-model="locationsQuery.name" 
                  placeholder="搜索地点名称"
                  @keyup.enter="loadExchangeLocations"
                  clearable
                />
              </el-form-item>
              <el-form-item label="地点类型">
                <el-select v-model="locationsQuery.locationType" @change="loadExchangeLocations">
                  <el-option label="全部" value="" />
                  <el-option label="食堂" value="canteen" />
                  <el-option label="办公室" value="office" />
                  <el-option label="商店" value="store" />
                  <el-option label="其他" value="other" />
                </el-select>
              </el-form-item>
              <el-form-item label="状态">
                <el-select v-model="locationsQuery.status" @change="loadExchangeLocations">
                  <el-option label="全部" value="" />
                  <el-option label="正常" value="active" />
                  <el-option label="暂停" value="inactive" />
                  <el-option label="维护中" value="maintenance" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="loadExchangeLocations">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
                <el-button type="success" @click="showAddLocationDialog">
                  <el-icon><Plus /></el-icon>
                  添加地点
                </el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 地点列表 -->
          <el-table 
            :data="exchangeLocations" 
            v-loading="locationsLoading" 
            stripe
            border
            style="width: 100%"
          >
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="name" label="地点名称" min-width="120" />
            <el-table-column prop="code" label="编码" width="120" />
            <el-table-column prop="location_type" label="类型" width="80">
              <template #default="{ row }">
                <el-tag>{{ getLocationTypeLabel(row.location_type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="address" label="地址" min-width="150" show-overflow-tooltip />
            <el-table-column prop="contact_person" label="联系人" width="80" />
            <el-table-column prop="contact_phone" label="联系电话" width="120" />
            <el-table-column prop="working_hours" label="工作时间" width="150" show-overflow-tooltip />
            <el-table-column prop="capacity" label="处理能力" width="80">
              <template #default="{ row }">
                {{ row.capacity }}/天
              </template>
            </el-table-column>
            <el-table-column prop="item_count" label="关联物品" width="80" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getLocationStatusType(row.status)">
                  {{ getLocationStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="editLocation(row)">编辑</el-button>
                <el-dropdown @command="handleLocationAction" trigger="click">
                  <el-button size="small" type="primary">
                    更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item :command="{action: 'status', row}">
                        状态管理
                      </el-dropdown-item>
                      <el-dropdown-item :command="{action: 'delete', row}" divided>
                        删除地点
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
              v-model:current-page="locationsQuery.page"
              v-model:page-size="locationsQuery.size"
              :page-sizes="[10, 20, 50, 100]"
              :total="locationsTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadExchangeLocations"
              @current-change="loadExchangeLocations"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 添加/编辑物品对话框 -->
    <ItemDialog 
      v-model="itemDialogVisible" 
      :item="currentItem"
      @success="handleItemSuccess"
    />

    <!-- 状态管理对话框 -->
    <StatusDialog 
      v-model="statusDialogVisible" 
      :item="currentItem"
      @success="handleStatusSuccess"
    />

    <!-- 库存管理对话框 -->
    <StockDialog 
      v-model="stockDialogVisible" 
      :item="currentItem"
      @success="handleStockSuccess"
    />

    <!-- 地点管理对话框 -->
    <LocationDialog 
      v-model="locationDialogVisible" 
      :location="currentLocation"
      @success="handleLocationSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Trophy, Plus, DataBoard, Clock, Check, TrendCharts, 
  Search, RefreshLeft, ArrowDown 
} from '@element-plus/icons-vue'
import { exchangeAPI } from '@/api/exchange'
import ItemDialog from './components/ItemDialog.vue'
import StatusDialog from './components/StatusDialog.vue'
import StockDialog from './components/StockDialog.vue'
import LocationDialog from './components/LocationDialog.vue'

// 响应式数据
const activeTab = ref('verify')
const statistics = ref({})

// 兑换码验证相关
const verifyForm = reactive({
  exchangeCode: '',
  claimLocation: ''
})
const codeInfo = ref(null)
const verifyLoading = ref(false)
const confirmLoading = ref(false)
const availableLocations = ref([]) // 可用兑换地点列表

// 物品管理相关
const exchangeItems = ref([])
const itemsLoading = ref(false)
const itemsTotal = ref(0)
const itemsQuery = reactive({
  category: 'all',
  status: '',
  orderBy: 'sort',
  page: 1,
  size: 20
})

// 兑换记录相关
const exchangeRecords = ref([])
const recordsLoading = ref(false)
const recordsTotal = ref(0)
const recordsQuery = reactive({
  status: '',
  category: '',
  username: '',
  startDate: '',
  endDate: '',
  page: 1,
  size: 20
})
const recordsDateRange = ref([])

// 地点管理相关
const exchangeLocations = ref([])
const locationsLoading = ref(false)
const locationsTotal = ref(0)
const locationsQuery = reactive({
  name: '',
  locationType: '',
  status: '',
  page: 1,
  size: 20
})

// 统计相关
const itemStatistics = ref([])
const pointsStatistics = ref([])
const itemStatsLoading = ref(false)

// 对话框相关
const itemDialogVisible = ref(false)
const statusDialogVisible = ref(false)
const stockDialogVisible = ref(false)
const locationDialogVisible = ref(false)
const currentItem = ref(null)
const currentLocation = ref(null)

// 计算属性
const getCategoryLabel = (category) => {
  const map = {
    memorial: '校园纪念品',
    study: '学习用品', 
    life: '生活用品',
    digital: '数码配件'
  }
  return map[category] || category
}

const getLocationTypeLabel = (type) => {
  const map = {
    canteen: '食堂',
    office: '办公室',
    store: '商店',
    other: '其他'
  }
  return map[type] || type
}

const getLocationStatusType = (status) => {
  const map = {
    active: 'success',
    inactive: 'warning',
    maintenance: 'danger'
  }
  return map[status] || 'info'
}

const getLocationStatusLabel = (status) => {
  const map = {
    active: '正常',
    inactive: '暂停',
    maintenance: '维护中'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    pending: 'warning',
    claimed: 'success',
    expired: 'danger',
    cancelled: 'info'
  }
  return map[status] || 'info'
}

const getStatusLabel = (status) => {
  const map = {
    pending: '待领取',
    claimed: '已领取',
    expired: '已过期',
    cancelled: '已取消'
  }
  return map[status] || status
}

const getItemStatusType = (status) => {
  const map = {
    active: 'success',
    inactive: 'warning',
    sold_out: 'danger'
  }
  return map[status] || 'info'
}

const getItemStatusLabel = (status) => {
  const map = {
    active: '正常',
    inactive: '下架',
    sold_out: '售罄'
  }
  return map[status] || status
}

const formatDateTime = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

// 删除物品
const confirmDeleteItem = (row) => {
  ElMessageBox.confirm(`确定要删除“${row.name}”吗？此操作不可撤销`, '提示', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await exchangeAPI.deleteExchangeItem(row.id)
      ElMessage.success('删除成功')
      loadExchangeItems()
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

// 方法
const loadStatistics = async () => {
  try {
    const res = await exchangeAPI.getStatisticsOverview(7)
    statistics.value = res.data || {}
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载可用兑换地点
const loadAvailableLocations = async () => {
  try {
    const res = await exchangeAPI.getActiveExchangeLocations()
    availableLocations.value = res.data || []
    // 设置默认兑换地点为第一个可用地点
    if (availableLocations.value.length > 0 && !verifyForm.claimLocation) {
      verifyForm.claimLocation = availableLocations.value[0].name
    }
  } catch (error) {
    console.error('加载兑换地点失败:', error)
  }
}

const previewExchangeCode = async () => {
  if (!verifyForm.exchangeCode.trim()) {
    ElMessage.warning('请输入兑换码')
    return
  }

  verifyLoading.value = true
  try {
    const res = await exchangeAPI.getExchangeCodeInfo(verifyForm.exchangeCode.trim())
    codeInfo.value = res.data
  } catch (error) {
    ElMessage.error(error.message || '查询兑换码失败')
    codeInfo.value = null
  } finally {
    verifyLoading.value = false
  }
}

const confirmVerify = async () => {
  if (!codeInfo.value) return

  confirmLoading.value = true
  try {
    const res = await exchangeAPI.verifyExchangeCode(
      verifyForm.exchangeCode.trim(),
      verifyForm.claimLocation
    )
    ElMessage.success('兑换码验证成功，物品已确认领取')
    resetVerifyForm()
    loadStatistics()
  } catch (error) {
    ElMessage.error(error.message || '验证失败')
  } finally {
    confirmLoading.value = false
  }
}

const resetVerifyForm = () => {
  verifyForm.exchangeCode = ''
  verifyForm.claimLocation = ''
  codeInfo.value = null
}

const loadExchangeItems = async () => {
  itemsLoading.value = true
  try {
    const res = await exchangeAPI.getExchangeItems(itemsQuery)
    exchangeItems.value = res.data.items || []
    itemsTotal.value = res.data.total || 0
  } catch (error) {
    console.error('加载物品列表失败:', error)
  } finally {
    itemsLoading.value = false
  }
}

const loadExchangeRecords = async () => {
  recordsLoading.value = true
  try {
    const res = await exchangeAPI.getExchangeRecords(recordsQuery)
    exchangeRecords.value = res.data.records || []
    recordsTotal.value = res.data.total || 0
  } catch (error) {
    console.error('加载兑换记录失败:', error)
  } finally {
    recordsLoading.value = false
  }
}

const loadItemStatistics = async () => {
  itemStatsLoading.value = true
  try {
    // 加载兑换量排行
    const exchangeRes = await exchangeAPI.getItemStatistics({
      days: 7,
      orderBy: 'period_exchange_desc',
      limit: 10
    })
    itemStatistics.value = exchangeRes.data || []

    // 加载积分消耗排行
    const pointsRes = await exchangeAPI.getItemStatistics({
      days: 7,
      orderBy: 'points_desc',
      limit: 10
    })
    pointsStatistics.value = pointsRes.data || []
  } catch (error) {
    console.error('加载物品统计失败:', error)
  } finally {
    itemStatsLoading.value = false
  }
}

const handleDateRangeChange = (dates) => {
  if (dates && dates.length === 2) {
    recordsQuery.startDate = dates[0].toISOString().split('T')[0]
    recordsQuery.endDate = dates[1].toISOString().split('T')[0]
  } else {
    recordsQuery.startDate = ''
    recordsQuery.endDate = ''
  }
  loadExchangeRecords()
}

const showAddItemDialog = () => {
  currentItem.value = null
  itemDialogVisible.value = true
}

const editItem = (item) => {
  currentItem.value = { ...item }
  itemDialogVisible.value = true
}

const handleItemAction = ({ action, row }) => {
  currentItem.value = { ...row }
  if (action === 'status') {
    statusDialogVisible.value = true
  } else if (action === 'stock') {
    stockDialogVisible.value = true
  }
}

const handleItemSuccess = () => {
  loadExchangeItems()
  loadStatistics()
}

const handleStatusSuccess = () => {
  loadExchangeItems()
}

const handleStockSuccess = () => {
  loadExchangeItems()
}

const loadExchangeLocations = async () => {
  locationsLoading.value = true
  try {
    const res = await exchangeAPI.getExchangeLocations(locationsQuery)
    exchangeLocations.value = res.data.locations || []
    locationsTotal.value = res.data.total || 0
  } catch (error) {
    console.error('加载地点列表失败:', error)
  } finally {
    locationsLoading.value = false
  }
}

const showAddLocationDialog = () => {
  currentLocation.value = null
  locationDialogVisible.value = true
}

const editLocation = (location) => {
  currentLocation.value = { ...location }
  locationDialogVisible.value = true
}

const handleLocationAction = ({ action, row }) => {
  if (action === 'status') {
    currentLocation.value = { ...row }
    locationDialogVisible.value = true
  } else if (action === 'delete') {
    ElMessageBox.confirm('确定要删除该地点吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      exchangeAPI.deleteExchangeLocation(row.id).then(() => {
        ElMessage.success('地点删除成功')
        loadExchangeLocations()
      }).catch(error => {
        console.error('删除地点失败:', error)
        ElMessage.error(error.message || '删除地点失败')
      })
    })
  }
}

const handleLocationSuccess = () => {
  loadExchangeLocations()
}

// 生命周期
onMounted(() => {
  loadStatistics()
  loadAvailableLocations() // 加载兑换地点
  loadExchangeItems()
  loadExchangeRecords()
  loadItemStatistics()
  loadExchangeLocations()
})
</script>

<style scoped>
.exchange-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  font-size: 24px;
  color: #333;
}

.page-subtitle {
  margin: 5px 0 0 0;
  color: #666;
  font-size: 14px;
}

.stats-cards {
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
  color: white;
}

.stat-icon.total { background: #409eff; }
.stat-icon.pending { background: #e6a23c; }
.stat-icon.claimed { background: #67c23a; }
.stat-icon.success { background: #f56c6c; }

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  display: block;
}

.stat-label {
  color: #666;
  font-size: 14px;
}

.main-tabs {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.tab-content {
  padding: 20px 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.verify-form {
  margin-bottom: 20px;
}

.code-preview {
  margin-top: 20px;
}

.code-info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 15px;
  margin: 20px 0;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.info-item label {
  font-weight: bold;
  color: #666;
  font-size: 12px;
}

.code-value {
  font-family: 'Courier New', monospace;
  background: #f5f5f5;
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: bold;
}

.points {
  color: #f56c6c;
  font-weight: bold;
}

.verify-actions {
  margin-top: 20px;
  text-align: center;
}

.search-section {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.item-name {
  display: flex;
  align-items: center;
  gap: 5px;
  flex-wrap: wrap;
}

.name {
  font-weight: bold;
}

.low-stock {
  color: #f56c6c;
  font-weight: bold;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item:last-child {
  border-bottom: none;
}

.item-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.item-name {
  font-weight: bold;
}

.item-stats {
  display: flex;
  align-items: center;
  gap: 5px;
}

.stat-value {
  font-size: 18px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  color: #666;
  font-size: 12px;
}
</style> 