<!-- 搜索和筛选组件 -->
<template>
  <div class="search-filter-area">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="searchQueryModel"
        placeholder="搜索订单号/学生姓名"
        clearable
        class="search-input"
        @input="handleInputChange"
        @clear="clearSearch"
        @keyup.enter="handleSearchClick"
        :loading="searching"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      
      <div class="search-buttons-group">
        <el-button type="primary" @click="handleSearchClick" class="search-button" :loading="searching">
          <el-icon><Search /></el-icon>
          <span class="search-text">搜索</span>
        </el-button>
        
        <el-popover
          placement="bottom"
          :width="300"
          trigger="click"
          popper-class="filter-popover"
          v-model="showFilter"
        >
          <template #reference>
            <el-button type="primary" class="filter-button" :class="{ 'has-filters': hasActiveFilters }">
              <el-icon><Filter /></el-icon>
              <span class="filter-text">筛选</span>
              <el-badge v-if="activeFiltersCount > 0" :value="activeFiltersCount" class="filter-badge" />
            </el-button>
          </template>
          
          <div class="filter-form">
            <div class="filter-form-header">
              <h3>订单筛选</h3>
              <el-button
                link
                @click="handleResetFilterClick"
                :disabled="!hasActiveFilters"
                class="clear-btn"
              >
                清除全部
              </el-button>
            </div>
            
            <div class="filter-form-body">
              <el-form label-position="top" size="small">
                <el-form-item label="筛选条件">
                  <el-select
                    v-model="filterTypeModel"
                    placeholder="请选择"
                    class="full-width"
                    @change="handleFilterTypeChange"
                    clearable
                  >
                    <el-option label="订单号" value="orderNo" />
                    <el-option label="学生姓名" value="studentName" />
                    <el-option label="用餐方式" value="mealType" />
                    <el-option label="订单金额" value="totalAmount" />
                    <el-option label="下单日期" value="createDate" />
                    <el-option label="支付方式" value="paymentMethod" />
                  </el-select>
                </el-form-item>
                
                <template v-if="filterTypeModel === 'createDate'">
                  <el-form-item label="日期范围">
                    <el-date-picker
                      v-model="dateRangeModel"
                      type="daterange"
                      range-separator="至"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                      class="full-width"
                      value-format="YYYY-MM-DD"
                      :shortcuts="dateShortcuts"
                    />
                  </el-form-item>
                </template>
                
                <template v-else-if="filterTypeModel === 'orderNo' || filterTypeModel === 'studentName'">
                  <el-form-item :label="getFieldLabel(filterTypeModel)">
                    <el-input
                      v-model="filterValueModel"
                      :placeholder="`请输入${getFieldLabel(filterTypeModel)}`"
                      clearable
                      class="full-width"
                    />
                  </el-form-item>
                </template>
                
                <template v-else-if="filterTypeModel === 'mealType'">
                  <el-form-item label="用餐方式">
                    <el-select
                      v-model="filterValueModel"
                      placeholder="请选择"
                      clearable
                      class="full-width"
                    >
                      <el-option label="堂食" value="dine_in" />
                      <el-option label="外带" value="takeout" />
                    </el-select>
                  </el-form-item>
                </template>
                
                <template v-else-if="filterTypeModel === 'paymentMethod'">
                  <el-form-item label="支付方式">
                    <el-select
                      v-model="filterValueModel"
                      placeholder="请选择"
                      clearable
                      class="full-width"
                    >
                      <el-option label="微信支付" value="wechat_pay" />
                      <el-option label="支付宝" value="alipay" />
                      <el-option label="现金" value="cash" />
                      <el-option label="校园卡" value="campus_card" />
                    </el-select>
                  </el-form-item>
                </template>
                
                <template v-else-if="filterTypeModel === 'totalAmount'">
                  <el-form-item label="金额范围">
                    <div class="price-range">
                      <el-input-number
                        v-model="priceRangeModel.min"
                        :min="0"
                        :precision="2"
                        placeholder="最小金额"
                        class="price-input"
                        controls-position="right"
                      />
                      <span class="price-separator">-</span>
                      <el-input-number
                        v-model="priceRangeModel.max"
                        :min="0"
                        :precision="2"
                        placeholder="最大金额"
                        class="price-input"
                        controls-position="right"
                      />
                    </div>
                  </el-form-item>
                </template>
              </el-form>
            </div>
            
            <div class="filter-form-footer">
              <el-button type="primary" @click="handleFilterClick" class="apply-filter-btn" :loading="searching">
                应用筛选
              </el-button>
            </div>
          </div>
        </el-popover>
      </div>
    </div>

    <!-- 筛选标签展示区域 -->
    <div class="filter-toolbar" v-if="hasActiveFilters">
      <div class="filter-labels">
        <div class="active-filter-chip">
          <span>已筛选 ({{ activeFiltersCount }})</span>
          <el-button 
            link 
            @click="handleResetFilterClick" 
            class="reset-filter-btn"
          >
            <el-icon><Close /></el-icon>
          </el-button>
        </div>

        <div v-if="searchQueryModel" class="filter-chip">
          <span>关键词: {{ searchQueryModel }}</span>
        </div>

        <div v-if="filterTypeModel === 'createDate' && dateRangeModel && dateRangeModel.length === 2" class="filter-chip">
          <span>日期: {{ dateRangeModel[0] }} 至 {{ dateRangeModel[1] }}</span>
        </div>
        
        <div v-if="filterTypeModel === 'mealType' && filterValueModel" class="filter-chip">
          <span>用餐方式: {{ getMealTypeLabel(filterValueModel) }}</span>
        </div>
        
        <div v-if="filterTypeModel === 'paymentMethod' && filterValueModel" class="filter-chip">
          <span>支付方式: {{ getPaymentMethodLabel(filterValueModel) }}</span>
        </div>
        
        <div v-if="filterTypeModel === 'totalAmount' && (priceRangeModel.min !== null || priceRangeModel.max !== null)" class="filter-chip">
          <span>价格: {{ priceRangeModel.min || '0' }} - {{ priceRangeModel.max || '不限' }}元</span>
        </div>
        
        <div v-if="(filterTypeModel === 'orderNo' || filterTypeModel === 'studentName') && filterValueModel" class="filter-chip">
          <span>{{ getFieldLabel(filterTypeModel) }}: {{ filterValueModel }}</span>
        </div>
      </div>
    </div>

    <!-- 搜索结果统计 -->
    <div v-if="searchResults.total !== null && searchResults.searched" class="search-results-info">
      <span class="results-count">
        找到 {{ searchResults.total }} 条结果
        <span v-if="searchResults.keyword">关于 "{{ searchResults.keyword }}"</span>
      </span>
      <el-button link @click="clearSearchResults" class="clear-results-btn">
        <el-icon><Close /></el-icon>
        清除搜索
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, defineProps, defineEmits } from 'vue'
import { Search, Filter, Close } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { mobileOrderAPI } from '@/api/mobileOrder'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  filterType: {
    type: String,
    default: ''
  },
  filterValue: {
    type: String,
    default: ''
  },
  dateRange: {
    type: Array,
    default: () => []
  },
  priceRange: {
    type: Object,
    default: () => ({
      min: null,
      max: null
    })
  },
  hasActiveFilters: {
    type: Boolean,
    default: false
  },
  windowId: {
    type: Number,
    required: true
  }
})

const emit = defineEmits([
  'update:modelValue', 
  'update:filterType', 
  'update:filterValue', 
  'update:dateRange', 
  'update:priceRange', 
  'search', 
  'filter', 
  'reset-filter',
  'search-results'
])

// 搜索状态
const searching = ref(false)
const searchResults = ref({
  total: null,
  keyword: '',
  searched: false
})

// 本地状态
const searchQueryModel = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})
const filterTypeModel = ref(props.filterType)
const filterValueModel = ref(props.filterValue)
const dateRangeModel = ref(props.dateRange)
const priceRangeModel = ref({...props.priceRange})
const showFilter = ref(false)

// 活跃筛选项计数
const activeFiltersCount = computed(() => {
  let count = 0
  if (searchQueryModel.value) count++
  if (filterTypeModel.value && filterValueModel.value) count++
  if (filterTypeModel.value === 'createDate' && dateRangeModel.value && dateRangeModel.value.length === 2) count++
  if (filterTypeModel.value === 'totalAmount' && (priceRangeModel.value.min !== null || priceRangeModel.value.max !== null)) count++
  return count
})

// 日期快捷选项
const dateShortcuts = [
  {
    text: '最近一周',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
      return [start, end]
    },
  },
  {
    text: '最近一月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
      return [start, end]
    },
  },
  {
    text: '本月',
    value: () => {
      const end = new Date()
      const start = new Date(end.getFullYear(), end.getMonth(), 1)
      return [start, end]
    },
  },
]

// 获取字段标签
const getFieldLabel = (field) => {
  const fieldLabels = {
    orderNo: '订单号',
    studentName: '学生姓名',
    mealType: '用餐方式',
    totalAmount: '订单金额',
    createDate: '下单日期',
    paymentMethod: '支付方式'
  }
  return fieldLabels[field] || field
}

// 获取用餐方式标签
const getMealTypeLabel = (value) => {
  const mealTypeLabels = {
    dine_in: '堂食',
    takeout: '外带'
  }
  return mealTypeLabels[value] || value
}

// 获取支付方式标签
const getPaymentMethodLabel = (value) => {
  const paymentMethodLabels = {
    wechat_pay: '微信支付',
    alipay: '支付宝',
    cash: '现金',
    campus_card: '校园卡'
  }
  return paymentMethodLabels[value] || value
}

// 构建搜索参数
const buildSearchParams = () => {
  const params = {
    page: 1,
    limit: 20
  }

  // 关键词搜索
  if (searchQueryModel.value) {
    params.keyword = searchQueryModel.value
  }

  // 筛选条件
  if (filterTypeModel.value && filterValueModel.value) {
    if (filterTypeModel.value === 'orderNo') {
      params.keyword = filterValueModel.value
      params.filterType = 'orderNo'
    } else if (filterTypeModel.value === 'studentName') {
      params.keyword = filterValueModel.value
      params.filterType = 'customerName'
    } else if (filterTypeModel.value === 'mealType') {
      params.filterType = 'mealType'
      params.filterValue = filterValueModel.value
    } else if (filterTypeModel.value === 'paymentMethod') {
      params.filterType = 'paymentMethod'
      params.filterValue = filterValueModel.value
    }
  }

  // 日期范围
  if (filterTypeModel.value === 'createDate' && dateRangeModel.value && dateRangeModel.value.length === 2) {
    params.dateStart = dateRangeModel.value[0]
    params.dateEnd = dateRangeModel.value[1]
  }

  // 价格范围
  if (filterTypeModel.value === 'totalAmount') {
    if (priceRangeModel.value.min !== null) {
      params.priceMin = priceRangeModel.value.min
    }
    if (priceRangeModel.value.max !== null) {
      params.priceMax = priceRangeModel.value.max
    }
  }

  return params
}

// 执行搜索
const performSearch = async () => {
  if (!props.windowId) {
    ElMessage.error('窗口ID不能为空')
    return
  }

  try {
    searching.value = true
    const params = buildSearchParams()
    
    const response = await mobileOrderAPI.searchOrders(props.windowId, params)
    
    if (response.code === 200) {
      const data = response.data
      searchResults.value = {
        total: data.total || 0,
        keyword: params.keyword || '',
        searched: true
      }
      
      // 通知父组件搜索结果
      emit('search-results', {
        list: data.list || [],
        total: data.total || 0,
        params
      })
      
      ElMessage.success(`找到 ${data.total || 0} 条结果`)
    } else {
      throw new Error(response.message || '搜索失败')
    }
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error(error.message || '搜索失败')
    searchResults.value = {
      total: 0,
      keyword: '',
      searched: false
    }
  } finally {
    searching.value = false
  }
}

// 监听props变化，更新本地状态
watch(() => props.modelValue, (newVal) => {
  searchQueryModel.value = newVal
})

watch(() => props.filterType, (newVal) => {
  filterTypeModel.value = newVal
})

watch(() => props.filterValue, (newVal) => {
  filterValueModel.value = newVal
})

watch(() => props.dateRange, (newVal) => {
  dateRangeModel.value = newVal
})

watch(() => props.priceRange, (newVal) => {
  priceRangeModel.value = {...newVal}
})

// 处理搜索输入变化
const handleInputChange = () => {
  emit('update:modelValue', searchQueryModel.value)
}

// 清空搜索
const clearSearch = () => {
  searchQueryModel.value = ''
  emit('update:modelValue', '')
  searchResults.value = {
    total: null,
    keyword: '',
    searched: false
  }
}

// 清除搜索结果
const clearSearchResults = () => {
  searchResults.value = {
    total: null,
    keyword: '',
    searched: false
  }
  emit('search-results', {
    list: [],
    total: 0,
    cleared: true
  })
}

// 处理搜索点击
const handleSearchClick = () => {
  if (!searchQueryModel.value && !filterTypeModel.value) {
    ElMessage.warning('请输入搜索关键词或设置筛选条件')
    return
  }
  
  performSearch()
  emit('search')
}

// 处理筛选类型变化
const handleFilterTypeChange = () => {
  filterValueModel.value = ''
  emit('update:filterType', filterTypeModel.value)
  emit('update:filterValue', '')
  
  if (filterTypeModel.value !== 'createDate') {
    dateRangeModel.value = []
    emit('update:dateRange', [])
  }
  
  if (filterTypeModel.value !== 'totalAmount') {
    priceRangeModel.value = { min: null, max: null }
    emit('update:priceRange', { min: null, max: null })
  }
}

// 处理筛选按钮点击
const handleFilterClick = () => {
  emit('update:filterType', filterTypeModel.value)
  
  if (filterTypeModel.value === 'createDate') {
    emit('update:dateRange', dateRangeModel.value)
  } else if (filterTypeModel.value === 'totalAmount') {
    emit('update:priceRange', priceRangeModel.value)
  } else {
    emit('update:filterValue', filterValueModel.value)
  }
  
  showFilter.value = false
  
  // 自动执行搜索
  performSearch()
  emit('filter')
}

// 处理重置筛选
const handleResetFilterClick = () => {
  searchQueryModel.value = ''
  filterTypeModel.value = ''
  filterValueModel.value = ''
  dateRangeModel.value = []
  priceRangeModel.value = { min: null, max: null }
  
  emit('update:modelValue', '')
  emit('update:filterType', '')
  emit('update:filterValue', '')
  emit('update:dateRange', [])
  emit('update:priceRange', { min: null, max: null })
  
  searchResults.value = {
    total: null,
    keyword: '',
    searched: false
  }
  
  showFilter.value = false
  emit('reset-filter')
  
  // 通知父组件清除搜索结果
  emit('search-results', {
    list: [],
    total: 0,
    cleared: true
  })
}

// 暴露方法给父组件
defineExpose({
  performSearch,
  clearSearchResults,
  buildSearchParams
})
</script>

<style scoped>
/* 搜索和筛选区域优化 */
.search-filter-area {
  padding: 0 16px;
  margin-bottom: 15px;
}

.search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  width: 100%;
}

.search-input {
  flex: 1;
  margin-right: 10px;
}

:deep(.search-input .el-input__inner) {
  border-radius: 8px;
  height: 38px;
}

.search-buttons-group {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
  position: relative;
}

.search-button, 
.filter-button {
  white-space: nowrap;
  border-radius: 8px;
  height: 38px;
  padding: 0 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.filter-button.has-filters {
  background-color: #1a6fc9;
  border-color: #1a6fc9;
}

.filter-badge {
  position: absolute;
  top: -5px;
  right: -5px;
}

:deep(.filter-badge .el-badge__content) {
  min-width: 16px;
  height: 16px;
  line-height: 16px;
  font-size: 10px;
  padding: 0 4px;
  border: 2px solid white;
}

.filter-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
}

.filter-labels {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
}

.filter-chip,
.active-filter-chip {
  background-color: #f5f7fa;
  color: #606266;
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  max-width: 160px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.active-filter-chip {
  background-color: #e6f1fc;
  color: #1a6fc9;
  font-weight: 500;
}

.reset-filter-btn {
  padding: 2px;
  font-size: 12px;
  margin-left: 5px;
}

/* 搜索结果信息 */
.search-results-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f0f9ff;
  border: 1px solid #bae6fd;
  border-radius: 8px;
  padding: 8px 12px;
  margin-bottom: 10px;
  font-size: 13px;
}

.results-count {
  color: #0369a1;
  font-weight: 500;
}

.clear-results-btn {
  padding: 0;
  font-size: 12px;
  color: #6b7280;
}

/* 筛选表单弹窗 */
:deep(.filter-popover) {
  padding: 0;
  border-radius: 10px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.15);
}

.filter-form {
  padding: 0;
}

.filter-form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.filter-form-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.filter-form-body {
  padding: 15px;
  max-height: 50vh;
  overflow-y: auto;
}

.filter-form-footer {
  padding: 10px 15px;
  text-align: right;
  border-top: 1px solid #f0f0f0;
}

.full-width {
  width: 100%;
}

.price-range {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price-input {
  flex: 1;
}

.price-separator {
  color: #909399;
}

.apply-filter-btn {
  width: 100%;
}

/* 响应式适配 */
@media screen and (max-width: 480px) {
  /* 搜索和筛选区域优化 */
  .search-filter-area {
    padding: 0 12px;
  }
  
  .search-bar {
    margin-bottom: 8px;
  }
  
  .search-input {
    margin-right: 8px;
  }
  
  .search-buttons-group {
    gap: 6px;
  }
  
  .search-button, 
  .filter-button {
    padding: 0 12px;
    height: 36px;
  }
  
  :deep(.search-input .el-input__inner) {
    height: 36px;
    font-size: 13px;
  }
  
  :deep(.search-input .el-input__prefix) {
    left: 8px;
  }
  
  :deep(.search-input .el-input__inner) {
    padding-left: 30px;
  }
  
  .search-text {
    display: none;
  }

  .filter-text {
    display: none;
  }

  /* 搜索结果信息适配 */
  .search-results-info {
    padding: 6px 10px;
    font-size: 12px;
  }
}

@media screen and (max-width: 360px) {
  .search-button, 
  .filter-button {
    padding: 0 10px;
  }
}
</style> 