<template>
  <div class="menu-history-view">
    <div class="history-header">
      <div class="header-info">
        <h3>菜单历史记录</h3>
        <p>查看各餐厅窗口的历史上架菜单记录</p>
      </div>
      <div class="header-actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          @change="fetchHistoryData"
        />
        <el-select
          v-model="selectedRestaurantId"
          placeholder="选择餐厅"
          clearable
          @change="fetchHistoryData"
        >
          <el-option
            v-for="restaurant in restaurants"
            :key="restaurant.id"
            :label="restaurant.name"
            :value="restaurant.id"
          />
        </el-select>
        <el-button @click="fetchHistoryData" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <div class="history-content">
      <!-- 统计概览 -->
      <div class="stats-overview" v-if="statsData">
        <div class="stat-card">
          <div class="stat-number">{{ statsData.totalMenus }}</div>
          <div class="stat-label">总菜单数</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ statsData.activeMenus }}</div>
          <div class="stat-label">当前上架</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ statsData.totalWindows }}</div>
          <div class="stat-label">涉及窗口</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ statsData.avgDays }}</div>
          <div class="stat-label">平均上架天数</div>
        </div>
      </div>

      <!-- 历史记录表格 -->
      <div class="history-table">
        <el-table
          :data="historyData"
          v-loading="loading"
          stripe
          border
          height="600"
        >
          <el-table-column label="餐厅" prop="restaurant_name" width="120" />
          <el-table-column label="楼层" prop="floor_name" width="100" />
          <el-table-column label="窗口" prop="window_name" width="120" />
          <el-table-column label="菜单名称" prop="menu_name" min-width="150" />
          <el-table-column label="上架日期" prop="date" width="110" sortable />
          <el-table-column label="菜品数量" prop="total_dishes" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small">{{ row.total_dishes }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="平均价格" prop="avg_price" width="100" align="center">
            <template #default="{ row }">
              ¥{{ row.avg_price?.toFixed(2) || '0.00' }}
            </template>
          </el-table-column>
          <el-table-column label="上架时间" prop="activated_at" width="160" sortable>
            <template #default="{ row }">
              {{ formatDateTime(row.activated_at) }}
            </template>
          </el-table-column>
          <el-table-column label="下架时间" prop="deactivated_at" width="160" sortable>
            <template #default="{ row }">
              <span v-if="row.deactivated_at">{{ formatDateTime(row.deactivated_at) }}</span>
              <el-tag v-else type="success" size="small">当前上架</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="上架天数" prop="active_days" width="100" align="center" sortable>
            <template #default="{ row }">
              <el-tag :type="getDaysTagType(row.active_days)" size="small">
                {{ row.active_days }}天
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作员" prop="operator_name" width="100" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button 
                type="text" 
                size="small" 
                @click="viewMenuDetails(row)"
                icon="View"
              >
                查看详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :small="false"
            :disabled="loading"
            :background="true"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </div>

    <!-- 菜单详情对话框 -->
    <MenuDetailsDialog
      v-model="showDetailsDialog"
      :menu-data="selectedMenuData"
    />
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, View } from '@element-plus/icons-vue'
import { menuAPI } from '@/api/menu'
import MenuDetailsDialog from './MenuDetailsDialog.vue'

export default {
  name: 'MenuHistoryView',
  components: {
    Refresh, View,
    MenuDetailsDialog
  },
  setup() {
    // 响应式数据
    const loading = ref(false)
    const dateRange = ref([])
    const selectedRestaurantId = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(20)
    const total = ref(0)
    const historyData = ref([])
    const restaurants = ref([])
    const statsData = ref(null)
    const showDetailsDialog = ref(false)
    const selectedMenuData = ref(null)

    // 获取餐厅列表
    const fetchRestaurants = async () => {
      try {
        const response = await menuAPI.getCanteens()
        if (response.code === 200) {
          restaurants.value = response.data || []
        }
      } catch (error) {
        console.error('获取餐厅列表失败:', error)
      }
    }

    // 获取历史数据
    const fetchHistoryData = async () => {
      loading.value = true
      try {
        const [startDate, endDate] = dateRange.value || []
        
        const params = {
          startDate: startDate || getDefaultStartDate(),
          endDate: endDate || getDefaultEndDate(),
          pageNum: currentPage.value,
          pageSize: pageSize.value
        }

        let response
        if (selectedRestaurantId.value) {
          // 获取特定餐厅的历史记录
          response = await menuAPI.getRestaurantMenuHistory(selectedRestaurantId.value, params)
        } else {
          // 获取所有餐厅的历史记录 
          response = await menuAPI.getAllMenuHistory(params)
        }

        if (response.code === 200) {
          historyData.value = response.data.records || []
          total.value = response.data.total || 0
          statsData.value = response.data.stats || null
        } else {
          throw new Error(response.message || '获取历史数据失败')
        }
      } catch (error) {
        console.error('获取历史数据失败:', error)
        ElMessage.error('获取历史数据失败')
      } finally {
        loading.value = false
      }
    }

    // 获取默认开始日期（30天前）
    const getDefaultStartDate = () => {
      const date = new Date()
      date.setDate(date.getDate() - 30)
      return date.toISOString().split('T')[0]
    }

    // 获取默认结束日期（今天）
    const getDefaultEndDate = () => {
      return new Date().toISOString().split('T')[0]
    }

    // 格式化日期时间
    const formatDateTime = (dateTime) => {
      if (!dateTime) return '-'
      return new Date(dateTime).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    // 获取天数标签类型
    const getDaysTagType = (days) => {
      if (days <= 1) return 'danger'
      if (days <= 7) return 'warning'
      if (days <= 30) return 'success'
      return 'info'
    }

    // 查看菜单详情
    const viewMenuDetails = (row) => {
      selectedMenuData.value = row
      showDetailsDialog.value = true
    }

    // 分页处理
    const handleSizeChange = (newSize) => {
      pageSize.value = newSize
      currentPage.value = 1
      fetchHistoryData()
    }

    const handleCurrentChange = (newPage) => {
      currentPage.value = newPage
      fetchHistoryData()
    }

    // 初始化
    onMounted(() => {
      // 设置默认日期范围
      dateRange.value = [getDefaultStartDate(), getDefaultEndDate()]
      fetchRestaurants()
      fetchHistoryData()
    })

    return {
      loading,
      dateRange,
      selectedRestaurantId,
      currentPage,
      pageSize,
      total,
      historyData,
      restaurants,
      statsData,
      showDetailsDialog,
      selectedMenuData,
      fetchHistoryData,
      formatDateTime,
      getDaysTagType,
      viewMenuDetails,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.menu-history-view {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 20px;
  background: #f8f9fa;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.header-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-info p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.history-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.stat-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  text-align: center;
}

.stat-number {
  font-size: 32px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.history-table {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.pagination-wrapper {
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .history-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .header-actions {
    flex-wrap: wrap;
  }
  
  .stats-overview {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  }
}
</style>
