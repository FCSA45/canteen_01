<template>
  <div class="order-management">
    <!-- 顶部统计卡片 -->
    <div class="statistics-container">
      <el-row :gutter="20">
        <el-col :span="6" v-for="(stat, index) in statistics" :key="index">
          <el-card class="stat-card" :class="[`stat-${stat.type}`]" shadow="hover">
            <div class="stat-icon">
              <el-icon><component :is="stat.icon" /></el-icon>
            </div>
          <div class="stat-content">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-title">{{ stat.title }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    </div>

    <!-- 筛选工具栏 -->
    <el-card class="filter-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="card-title">
            <el-icon><Files /></el-icon>
            <span>订单管理</span>
          </div>
          <div class="card-actions">
          <el-button type="primary" @click="fetchOrders">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="resetFilters">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
          <el-button type="success" @click="exportOrders">
              <el-icon><Download /></el-icon>导出
          </el-button>
          <el-button :type="showAdvancedFilters ? 'primary' : 'info'" link @click="showAdvancedFilters = !showAdvancedFilters">
            {{ showAdvancedFilters ? '收起筛选' : '高级筛选' }}
              <el-icon><component :is="showAdvancedFilters ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
          </el-button>
        </div>
      </div>
      </template>

      <div class="filter-container">
        <div class="filter-row">
          <el-select 
            v-model="canteenFilter" 
            placeholder="选择餐厅" 
            clearable
            @change="windowFilter = ''">
            <template #prefix>
              <el-icon><Location /></el-icon>
            </template>
            <el-option
              v-for="canteen in canteens"
              :key="canteen.id"
              :label="canteen.name"
              :value="canteen.id">
            </el-option>
          </el-select>
          
          <el-select 
            v-model="windowFilter" 
            placeholder="选择窗口" 
            clearable
            :disabled="!canteenFilter">
            <template #prefix>
              <el-icon><Shop /></el-icon>
            </template>
            <el-option
              v-for="window in windows"
              :key="window.id"
              :label="window.name"
              :value="window.id">
            </el-option>
          </el-select>

          <el-select 
            v-model="statusFilter" 
            placeholder="订单状态" 
            clearable>
            <template #prefix>
              <el-icon><Files /></el-icon>
            </template>
            <el-option
              v-for="status in orderStatuses"
              :key="status.value"
              :label="status.label"
              :value="status.value">
            </el-option>
          </el-select>
          
          <el-select 
            v-model="mealTypeFilter" 
            placeholder="就餐方式" 
            clearable>
            <template #prefix>
              <el-icon><TakeawayBox /></el-icon>
            </template>
            <el-option label="堂食" value="dine_in" />
            <el-option label="打包" value="takeout" />
          </el-select>
          
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            :shortcuts="dateShortcuts"
            value-format="YYYY-MM-DD"
          />
        </div>
        
        <el-collapse-transition>
          <div class="advanced-filters" v-if="showAdvancedFilters">
            <el-divider content-position="left">高级筛选</el-divider>
            <div class="filter-row">
            <el-input
              v-model="orderIdFilter"
              placeholder="订单号搜索"
                clearable>
              <template #prefix>
                <el-icon><Document /></el-icon>
              </template>
            </el-input>
            
              <div class="price-range">
                <span class="price-label">价格区间:</span>
              <el-input
                v-model="priceRangeFilter.min"
                placeholder="最小金额"
                  type="number">
                <template #prefix>¥</template>
              </el-input>
              <span class="price-separator">-</span>
              <el-input
                v-model="priceRangeFilter.max"
                placeholder="最大金额"
                  type="number">
                <template #prefix>¥</template>
              </el-input>
            </div>
          </div>
        </div>
        </el-collapse-transition>
      </div>
    </el-card>

    <!-- 批量操作工具栏 -->
    <el-card v-if="selectedOrders && selectedOrders.length > 0" class="batch-card" shadow="never">
      <div class="batch-toolbar">
        <div class="batch-info">
          <el-tag type="info" effect="plain">已选择 {{ selectedOrders.length }} 个订单</el-tag>
    </div>
        <div class="batch-actions">
          <el-button 
            type="primary" 
            :disabled="!canBatchAccept" 
            @click="batchAction('accept')">
            <el-icon><Check /></el-icon>批量接单
          </el-button>
          <el-button 
            type="success" 
            :disabled="!canBatchComplete" 
            @click="batchAction('complete')">
            <el-icon><Check /></el-icon>批量完成
          </el-button>
          <el-button 
            type="danger" 
            :disabled="!canBatchCancel" 
            @click="confirmBatchCancel">
            <el-icon><Close /></el-icon>批量取消
          </el-button>
          <el-button 
            type="warning" 
            @click="batchExport">
            <el-icon><Download /></el-icon>导出所选
          </el-button>
          <el-button 
            plain
            @click="selectedOrders = []">
            <el-icon><Close /></el-icon>取消选择
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 订单表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="filteredOrders"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        border
        row-key="id"
        stripe
        highlight-current-row>
        <el-table-column type="selection" width="55" align="center" />

        <el-table-column label="订单号" min-width="140" prop="order_id">
          <template #default="{ row }">
            <div class="order-id-cell">
              {{ row.order_id }}
            </div>
          </template>
        </el-table-column>

        <el-table-column label="餐厅/窗口" min-width="160">
          <template #default="{ row }">
            <div>{{ row.canteen_name || row.canteen || '未知餐厅' }}</div>
            <div class="text-muted">{{ row.window_name || row.window || '未知窗口' }}</div>
          </template>
        </el-table-column>

        <el-table-column label="订单内容" min-width="280">
          <template #default="{ row }">
            <div class="order-content-container">
              <!-- 订单基本信息 -->
              <div class="order-basic-row">
                <div class="order-number">
                  <span class="label">订单号：</span>
                  <span class="value">{{ row.order_id || row.order_no }}</span>
                </div>
                <div class="pickup-code" v-if="row.pickup_code || row.queue_number">
                  <span class="label">取餐码：</span>
                  <span class="value pickup-code-value">{{ row.pickup_code || row.queue_number || '未生成' }}</span>
                </div>
              </div>
              
              <!-- 商品信息 -->
              <div class="dishes-info">
                <div v-if="row.dishes && row.dishes.length" class="dish-list">
                  <div class="dish-count">
                    <span class="label">共</span>
                    <span class="count">{{ row.dishes.length }}</span>
                    <span class="label">种菜品，</span>
                    <span class="count">{{ row.dishes.reduce((sum, dish) => sum + (dish.quantity || 0), 0) }}</span>
                    <span class="label">件商品</span>
                  </div>
                  <div class="dish-items">
                    <div v-for="(dish, index) in row.dishes.slice(0, 3)" :key="index" class="dish-item">
                      <span class="dish-name">{{ dish.name || dish.dish_name }}</span>
                      <span class="dish-quantity">×{{ dish.quantity }}</span>
                    </div>
                    <div v-if="row.dishes.length > 3" class="more-dishes">
                      +{{ row.dishes.length - 3 }}种更多菜品
                    </div>
                  </div>
                </div>
                <div v-else class="no-dishes">
                  <span class="label">商品数量：</span>
                  <span class="count">{{ row.total_items || row.item_count || '?' }}</span>
                  <span class="label">件</span>
                </div>
              </div>
              
              <!-- 备注信息 -->
              <div class="remark-info">
                <div v-if="row.remark && row.remark.trim()" class="has-remark">
                  <el-icon class="remark-icon"><Document /></el-icon>
                  <span class="remark-text">{{ row.remark.length > 20 ? row.remark.slice(0, 20) + '...' : row.remark }}</span>
                </div>
                <div v-else class="no-remark">
                  <el-icon class="remark-icon"><Document /></el-icon>
                  <span class="remark-text">暂无备注</span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="菜品图片" width="120" align="center">
          <template #default="{ row }">
            <div class="dish-images-container">
              <div v-if="row.dishes && row.dishes.length" class="dish-images">
                <!-- 显示前3个菜品图片 -->
                <div class="image-grid">
                  <div 
                    v-for="(dish, index) in row.dishes.slice(0, 3)" 
                    :key="index" 
                    class="image-item"
                    :class="{ 'single': row.dishes.length === 1, 'double': row.dishes.length === 2 }">
                    <el-image
                      :src="dish.image_url || dish.dish_image || '/default-dish.png'"
                      :alt="dish.name || dish.dish_name"
                      fit="cover"
                      lazy
                      class="dish-image"
                      :preview-src-list="[dish.image_url || dish.dish_image]"
                      preview-teleported>
                      <template #error>
                        <div class="image-error">
                          <el-icon><Picture /></el-icon>
                        </div>
                      </template>
                    </el-image>
                    <div v-if="dish.quantity > 1" class="quantity-badge">×{{ dish.quantity }}</div>
                  </div>
                  <!-- 更多图片指示器 -->
                  <div v-if="row.dishes.length > 3" class="more-images">
                    <el-tooltip :content="`还有${row.dishes.length - 3}种菜品`" placement="top">
                      <div class="more-indicator">
                        <span>+{{ row.dishes.length - 3 }}</span>
                      </div>
                    </el-tooltip>
                  </div>
                </div>
              </div>
              <div v-else class="no-images">
                <el-icon class="no-image-icon"><Picture /></el-icon>
                <span class="no-image-text">暂无图片</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="金额" width="100" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ row.total_amount?.toFixed(2) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="就餐方式" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.meal_type === 'dine_in' ? 'success' : 'warning'" size="small">
              {{ row.meal_type === 'dine_in' ? '堂食' : '打包' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="下单时间" min-width="150">
          <template #default="{ row }">
            {{ formatDateTime(row.created_at) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button 
                v-if="row.status === 'pending'"
                type="primary" 
                size="small"
                @click="handleOrderAction(row, 'accept')">
                接单
              </el-button>
              <el-button
                v-if="row.status === 'accepted'"
                type="success"
                size="small"
                @click="handleOrderAction(row, 'complete')">
                完成
              </el-button>
              <el-button
                v-if="row.status === 'pending' || row.status === 'accepted'"
                type="danger"
                size="small"
                @click="confirmCancel(row)">
                取消
              </el-button>
              <el-button
                type="info"
                size="small"
                @click="showOrderDetail(row)">
                详情
              </el-button>
              
              <el-dropdown 
                size="small"
                @command="(cmd) => handleDropdownCommand(cmd, row)"
                trigger="click">
                <el-button type="info" size="small">
                  更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="print" :icon="Printer">打印小票</el-dropdown-item>
                    <el-dropdown-item command="note" :icon="EditPen">添加备注</el-dropdown-item>
                    <el-dropdown-item command="contact" :icon="Phone">联系顾客</el-dropdown-item>
                    <el-dropdown-item v-if="row.status === 'accepted'" 
                      command="remind" :icon="Clock">催单提醒</el-dropdown-item>
                    <el-dropdown-item command="history" :icon="Document">查看历史</el-dropdown-item>
                    <div class="el-dropdown-divider" v-if="row.status !== 'completed' && row.status !== 'cancelled'"></div>
                    <el-dropdown-item 
                      v-if="row.status !== 'completed' && row.status !== 'cancelled'"
                      command="refund" 
                      :icon="RefreshLeft"
                      style="color: #F56C6C;">
                      申请退款
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页器 -->
      <div class="pagination-container">
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          background
        />
      </div>
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog
      title="订单详情"
      v-model="detailDialogVisible"
      width="700px"
      destroy-on-close
      class="order-detail-dialog">
      <div v-if="currentOrder" class="order-detail">
        <el-tabs>
          <el-tab-pane label="基本信息">
            <div class="detail-header">
              <el-tag size="large" :type="getStatusType(currentOrder.status)" class="status-tag">
                {{ getStatusText(currentOrder.status) }}
              </el-tag>
              <div class="order-id">订单号：{{ currentOrder.order_id }}</div>
            </div>
            
              <el-descriptions :column="2" border>
                <el-descriptions-item label="下单时间">{{ formatDateTime(currentOrder.created_at) }}</el-descriptions-item>
                <el-descriptions-item label="订单金额">
                <span class="amount">¥{{ currentOrder.total_amount?.toFixed(2) }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="餐厅">{{ currentOrder.canteen_name || currentOrder.canteen || '未知餐厅' }}</el-descriptions-item>
                <el-descriptions-item label="窗口">{{ currentOrder.window_name || currentOrder.window || '未知窗口' }}</el-descriptions-item>
                <el-descriptions-item label="就餐方式">
                  <el-tag :type="currentOrder.meal_type === 'dine_in' ? 'success' : 'warning'" size="small">
                    {{ currentOrder.meal_type === 'dine_in' ? '堂食' : '打包' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="支付方式">
                  <el-tag type="info" size="small">{{ getPaymentMethod(currentOrder) }}</el-tag>
                </el-descriptions-item>
              </el-descriptions>

            <div class="detail-section">
              <h4>菜品信息</h4>
              <el-table :data="currentOrder.dishes" border stripe>
                <el-table-column type="index" label="#" width="50" align="center" />
                <el-table-column prop="name" label="菜品名称" min-width="120" />
                <el-table-column prop="price" label="单价" width="100">
                  <template #default="{ row }">¥{{ row.price.toFixed(2) }}</template>
                </el-table-column>
                <el-table-column prop="quantity" label="数量" width="80" align="center" />
                <el-table-column label="小计" width="120" align="right">
                  <template #default="{ row }">
                    ¥{{ (row.price * row.quantity).toFixed(2) }}
                  </template>
                </el-table-column>
              </el-table>
              <div class="order-total">
                <div class="total-item">
                  <span class="label">商品总额：</span>
                  <span class="value">¥{{ currentOrder.total_amount.toFixed(2) }}</span>
                </div>
                <div class="total-item" v-if="currentOrder.discount_amount">
                  <span class="label">优惠金额：</span>
                  <span class="value discount">-¥{{ currentOrder.discount_amount.toFixed(2) }}</span>
                </div>
                <div class="total-item">
                  <span class="label">实付金额：</span>
                  <span class="total-amount">¥{{ (currentOrder.total_amount - (currentOrder.discount_amount || 0)).toFixed(2) }}</span>
                </div>
              </div>
            </div>

            <div class="detail-section">
              <h4>备注信息</h4>
              <el-alert
                v-if="currentOrder.remark"
                :title="currentOrder.remark"
                type="info"
                :closable="false"
                show-icon
              />
              <el-empty v-else description="无备注信息" :image-size="80" />
            </div>

            <div class="detail-section" v-if="currentOrder.admin_note">
              <h4>管理员备注</h4>
              <el-alert
                :title="currentOrder.admin_note"
                type="warning"
                :closable="false"
                show-icon
              />
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="操作记录" v-if="currentOrder.operation_logs && currentOrder.operation_logs.length">
            <el-timeline>
              <el-timeline-item
                v-for="(log, index) in currentOrder.operation_logs"
                :key="index"
                :timestamp="formatDateTime(log.time)"
                :type="getOperationLogType(log.action)">
                <div class="log-content">
                  <div class="log-title">{{ log.action }}</div>
                  <div class="log-operator">操作人：{{ log.operator }}</div>
                  <div class="log-remark" v-if="log.remark">备注：{{ log.remark }}</div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </el-tab-pane>
          
          <el-tab-pane label="退款信息" v-if="currentOrder.status === 'refunded'">
            <div class="refund-info">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="退款金额">
                  <span class="refund-amount">¥{{ currentOrder.refund_info.amount.toFixed(2) }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="退款时间">
                  {{ formatDateTime(currentOrder.refund_info.refund_time) }}
                </el-descriptions-item>
                <el-descriptions-item label="退款原因">
                  {{ getRefundReasonText(currentOrder.refund_info.reason) }}
                </el-descriptions-item>
                <el-descriptions-item label="处理人员">
                  {{ currentOrder.refund_info.operator || '系统' }}
                </el-descriptions-item>
              </el-descriptions>
              
              <div class="refund-description" v-if="currentOrder.refund_info.description">
                <h4>详细说明</h4>
                <p>{{ currentOrder.refund_info.description }}</p>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <el-button 
            v-if="currentOrder && currentOrder.status !== 'cancelled' && currentOrder.status !== 'refunded'"
            type="warning" 
            @click="showRefundDialog(currentOrder)">
            申请退款
          </el-button>
          <el-button 
            v-if="currentOrder && currentOrder.status === 'pending'"
            type="primary" 
            @click="handleOrderAction(currentOrder, 'accept')">
            接受订单
          </el-button>
          <el-button 
            v-if="currentOrder && currentOrder.status === 'accepted'"
            type="success" 
            @click="handleOrderAction(currentOrder, 'complete')">
            完成订单
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 退款对话框 -->
    <el-dialog
      v-model="refundDialogVisible"
      title="订单退款"
      width="500px">
      <div v-if="currentOrder" class="refund-form">
        <el-form :model="refundForm" label-width="100px" ref="refundFormRef">
          <el-form-item label="订单号">
            <span>{{ currentOrder.order_id }}</span>
          </el-form-item>
          <el-form-item label="订单金额">
            <span class="amount">¥{{ currentOrder.total_amount.toFixed(2) }}</span>
          </el-form-item>
          <el-form-item label="退款金额" prop="amount" :rules="[
            { required: true, message: '请输入退款金额' },
            { type: 'number', message: '退款金额必须为数字' },
            { validator: validateRefundAmount }
          ]">
            <el-input-number 
              v-model="refundForm.amount"
              :min="0"
              :max="currentOrder.total_amount"
              :precision="2"
              :step="0.01"
              style="width: 200px">
            </el-input-number>
          </el-form-item>
          <el-form-item label="退款原因" prop="reason" :rules="[
            { required: true, message: '请选择退款原因' }
          ]">
            <el-select v-model="refundForm.reason" placeholder="请选择退款原因">
              <el-option
                v-for="reason in refundReasons"
                :key="reason.value"
                :label="reason.label"
                :value="reason.value">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="详细说明" prop="description">
            <el-input
              v-model="refundForm.description"
              type="textarea"
              :rows="3"
              placeholder="请输入详细说明（选填）">
            </el-input>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="refundDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleRefund" :loading="refunding">
            确认退款
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 统计分析面板 -->
    <div class="analysis-panel" v-if="showAnalysis">
      <el-row :gutter="20">
        <el-col :span="16">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>销售趋势</span>
                <div class="chart-actions">
                  <el-radio-group v-model="chartTimeRange" size="small" @change="updateSalesChart">
                    <el-radio-button value="week">近7天</el-radio-button>
                    <el-radio-button value="month">近30天</el-radio-button>
                  </el-radio-group>
                </div>
              </div>
            </template>
            <div id="sales-chart" style="height: 350px;"></div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="hot-dishes-card">
            <template #header>
              <div class="card-header">
                <span>热销菜品TOP10</span>
                <el-button type="primary" link @click="refreshHotDishes">
                  <el-icon><Refresh /></el-icon>
                </el-button>
              </div>
            </template>
            <el-table :data="hotDishes" style="width: 100%" :show-header="false">
              <el-table-column width="50">
                <template #default="{ $index }">
                  <el-tag 
                    :type="$index < 3 ? 'danger' : 'info'"
                    effect="plain"
                    size="small">
                    {{ $index + 1 }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="菜品"></el-table-column>
              <el-table-column prop="sales" label="销量" width="80">
                <template #default="{ row }">
                  <span class="sales-count">{{ row.sales }}</span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="mt-20">
        <el-col :span="12">
          <el-card class="analysis-card">
            <template #header>
              <div class="card-header">
                <span>订单分布</span>
                <el-select v-model="distributionType" size="small" style="width: 120px">
                  <el-option label="就餐方式" value="meal_type" />
                  <el-option label="订单状态" value="status" />
                  <el-option label="餐厅分布" value="canteen" />
                </el-select>
              </div>
            </template>
            <div id="order-distribution-chart" style="height: 300px;"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="analysis-card">
            <template #header>
              <div class="card-header">
                <span>高峰期分析</span>
                <el-radio-group v-model="peakTimeType" size="small" @change="updatePeakHoursChart">
                  <el-radio-button value="today">今日</el-radio-button>
                  <el-radio-button value="week">本周</el-radio-button>
                </el-radio-group>
              </div>
            </template>
            <div id="peak-hours-chart" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 新增详细分析报表 -->
      <el-row :gutter="20" class="mt-20">
        <el-col :span="24">
          <el-card class="analysis-card">
            <template #header>
              <div class="card-header">
                <span>餐厅业绩分析</span>
                <div class="chart-actions">
                  <el-select v-model="performanceMetric" size="small" style="width: 120px">
                    <el-option label="营业额" value="revenue" />
                    <el-option label="订单量" value="orders" />
                    <el-option label="平均客单价" value="average" />
                  </el-select>
                  <el-select v-model="performancePeriod" size="small" style="width: 120px">
                    <el-option label="今日" value="today" />
                    <el-option label="本周" value="week" />
                    <el-option label="本月" value="month" />
                  </el-select>
                </div>
              </div>
            </template>
            <div id="performance-chart" style="height: 400px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="mt-20">
        <el-col :span="12">
          <el-card class="analysis-card">
            <template #header>
              <div class="card-header">
                <span>退款分析</span>
              </div>
            </template>
            <div id="refund-analysis-chart" style="height: 300px;"></div>
            <div class="refund-statistics">
              <div class="stat-item">
                <span class="label">退款总额</span>
                <span class="value">¥{{ refundStats.totalAmount.toFixed(2) }}</span>
              </div>
              <div class="stat-item">
                <span class="label">退款率</span>
                <span class="value">{{ refundStats.refundRate.toFixed(2) }}%</span>
              </div>
              <div class="stat-item">
                <span class="label">平均处理时长</span>
                <span class="value">{{ refundStats.avgProcessTime }}分钟</span>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="analysis-card">
            <template #header>
              <div class="card-header">
                <span>菜品销量排行</span>
                <el-select v-model="rankingPeriod" size="small" style="width: 120px">
                  <el-option label="今日" value="today" />
                  <el-option label="本周" value="week" />
                  <el-option label="本月" value="month" />
                </el-select>
              </div>
            </template>
            <div id="dish-ranking-chart" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>

  
      
      <el-divider />
      
    </div>

    <!-- 添加订单统计和分析功能 -->
    <el-dialog
      v-model="orderAnalyticsVisible"
      title="订单分析"
      width="800px">
      <div class="analytics-content">
        <div class="analytics-chart">
          <div id="orderAnalyticsChart" style="height: 300px;"></div>
        </div>
        <div class="analytics-controls">
          <el-form label-width="100px">
            <el-form-item label="时间范围">
              <el-date-picker
                v-model="analyticsTimeRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                :shortcuts="dateShortcuts"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
            <el-form-item label="分析类型">
              <el-select v-model="analyticsType" placeholder="请选择分析类型">
                <el-option label="每日" value="daily" />
                <el-option label="每周" value="weekly" />
                <el-option label="每月" value="monthly" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="updateAnalyticsChart">更新分析图表</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, reactive, onMounted, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Printer, EditPen, Phone, Bell, Clock, Document, Flag, Check, RefreshLeft,
  Files, Search, Refresh, Download, ArrowUp, ArrowDown, Location, Shop, 
  TakeawayBox, Close, Timer, ShoppingCart, Picture
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import * as echarts from 'echarts'
import { orderAPI } from '@/api/order'
import { windowAPI } from '@/api/window'
import { canteenAPI } from '@/api/canteen'
import { dishAPI } from '@/api/dish'

export default {
  name: 'OrderManagement',
  
  setup() {
    // 状态和数据
    const loading = ref(false)
    const orders = ref([])
    const currentPage = ref(1)
    const pageSize = ref(20)
    const total = ref(0)
    const canteenFilter = ref('')
    const statusFilter = ref('')
    const dateRange = ref([])
    const detailDialogVisible = ref(false)
    const currentOrder = ref(null)
    const windowFilter = ref('')
    const showAdvancedFilters = ref(false)
    const orderIdFilter = ref('')
    const priceRangeFilter = reactive({ min: null, max: null })
    const mealTypeFilter = ref('')
    const selectedOrders = ref([])
    const orderDetailLoading = ref(false)

    // 热销菜品数据
    const hotDishes = ref([])

    // 统计数据
    const statistics = ref([
      { title: '今日订单', value: 0, type: 'primary', icon: 'ShoppingCart' },
      { title: '待处理', value: 0, type: 'warning', icon: 'Timer' },
      { title: '已完成', value: 0, type: 'success', icon: 'Check' },
      { title: '已取消', value: 0, type: 'danger', icon: 'Close' }
    ])

    // 餐厅和窗口数据
    const canteens = ref([])
    const windows = ref([])

    // 订单状态
    const orderStatuses = [
      { value: 'pending', label: '待处理' },
      { value: 'accepted', label: '已接单' },
      { value: 'completed', label: '已完成' },
      { value: 'cancelled', label: '已取消' }
    ]

    // 日期快捷选项
    const dateShortcuts = [
      {
        text: '今日',
        value: () => {
          const date = new Date()
          return [date, date]
        }
      },
      {
        text: '最近一周',
        value: () => {
          const end = new Date()
          const start = new Date()
          start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
          return [start, end]
        }
      },
      {
        text: '最近一个月',
        value: () => {
          const end = new Date()
          const start = new Date()
          start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
          return [start, end]
        }
      }
    ]

    // 取消原因
    const cancelReasons = [
      { value: 'out_of_stock', label: '商品缺货' },
      { value: 'busy', label: '商家太忙' },
      { value: 'customer_request', label: '顾客要求' },
      { value: 'error_order', label: '错误下单' },
      { value: 'other', label: '其他原因' }
    ]

    // 备注对话框
    const noteDialogVisible = ref(false)
    const noteForm = reactive({
      id: '',
      content: ''
    })

    // 取消订单对话框
    const cancelDialogVisible = ref(false)
    const cancelForm = reactive({
      id: '',
      reason: '',
      remark: ''
    })

    // 过滤后的订单数据
    const filteredOrders = computed(() => {
      return orders.value.filter(order => {
        // 基本筛选条件
        const statusMatch = !statusFilter.value || order.status === statusFilter.value
        const dateMatch = !dateRange.value || dateRange.value.length !== 2 || 
          isDateInRange(order.created_at, dateRange.value)
        const canteenMatch = !canteenFilter.value || order.canteen_id === canteenFilter.value
        const windowMatch = !windowFilter.value || order.window_id === windowFilter.value
        const mealTypeMatch = !mealTypeFilter.value || order.meal_type === mealTypeFilter.value
        
        // 高级筛选条件
        const orderIdMatch = !orderIdFilter.value || 
          order.order_id.toLowerCase().includes(orderIdFilter.value.toLowerCase())
        
        const priceMatch = (!priceRangeFilter.min || order.total_amount >= Number(priceRangeFilter.min)) && 
          (!priceRangeFilter.max || order.total_amount <= Number(priceRangeFilter.max))
        
        return statusMatch && dateMatch && canteenMatch && windowMatch && 
          mealTypeMatch && orderIdMatch && priceMatch
      })
    })

    // 批量操作属性
    const canBatchAccept = computed(() => {
      return selectedOrders.value.some(order => order.status === 'pending')
    })

    const canBatchComplete = computed(() => {
      return selectedOrders.value.some(order => order.status === 'accepted')
    })

    const canBatchCancel = computed(() => {
      return selectedOrders.value.some(order => 
        order.status === 'pending' || order.status === 'accepted'
      )
    })

    // 监听餐厅筛选变化
    watch(canteenFilter, () => {
      windowFilter.value = '' // 重置窗口筛选
      if (canteenFilter.value) {
        // 获取对应餐厅的窗口
        fetchWindowsByCanteen(canteenFilter.value)
      }
    })

    // 判断日期是否在范围内
    const isDateInRange = (dateStr, range) => {
      if (!range || range.length !== 2) return true
      const [start, end] = range
      const date = dayjs(dateStr)
      return date.isAfter(dayjs(start).startOf('day')) && 
             date.isBefore(dayjs(end).endOf('day'))
    }

    // 获取状态类型
    const getStatusType = (status) => {
      const types = {
        pending: 'warning',
        accepted: 'primary',
        completed: 'success',
        cancelled: 'info',
        rejected: 'danger'
      }
      return types[status] || 'info'
    }

    // 获取状态文字
    const getStatusText = (status) => {
      const texts = {
        pending: '待处理',
        accepted: '已接单',
        completed: '已完成',
        cancelled: '已取消',
        rejected: '已拒绝'
      }
      return texts[status] || status
    }

    // 格式化日期时间
    const formatDateTime = (dateTime) => {
      if (!dateTime) return '--'
      return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
    }

    // 获取支付方式
    const getPaymentMethod = (order) => {
      if (!order || !order.payment_method) return '未知'
      
      const methods = {
        'wechat': '微信支付',
        'alipay': '支付宝',
        'campus_card': '校园卡',
        'cash': '现金',
        'credit_card': '信用卡'
      }
      
      return methods[order.payment_method] || order.payment_method
    }

    // 获取操作日志类型
    const getOperationLogType = (action) => {
      const types = {
        '接单': 'primary',
        '完成': 'success',
        '取消': 'danger',
        '修改': 'warning',
        '催单': 'info',
        '退款': 'danger'
      }
      
      for (const key in types) {
        if (action.includes(key)) {
          return types[key]
        }
      }
      
      return 'info'
    }

    // 导出订单数据
    const exportOrders = async () => {
      try {
        loading.value = true
        
        // 组装查询参数
        const params = {
          status: statusFilter.value,
          canteen_id: canteenFilter.value,
          window_id: windowFilter.value,
          meal_type: mealTypeFilter.value,
          date_range: dateRange.value ? dateRange.value.join(',') : undefined,
          order_id: orderIdFilter.value,
          min_price: priceRangeFilter.min,
          max_price: priceRangeFilter.max
        }
        
        const response = await orderAPI.export(params)
        
        // 检查响应类型
        if (response instanceof Blob) {
          // 创建下载链接
          const url = window.URL.createObjectURL(response)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', `订单数据_${dayjs().format('YYYYMMDDHHmmss')}.csv`)
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link)
          window.URL.revokeObjectURL(url)
          
          ElMessage.success('订单数据导出成功')
        } else {
          throw new Error('导出文件格式错误')
        }
      } catch (error) {
        console.error('导出失败:', error)
        ElMessage.error(`订单导出失败: ${error.message || '网络错误'}`)
      } finally {
        loading.value = false
      }
    }

    // 查看订单详情
    const showOrderDetail = (order) => {
      currentOrder.value = order
      detailDialogVisible.value = true
      
      // 同时获取最新的订单详情（可能有更新）
      fetchOrderDetail(order.id)
    }

    // 分页处理
    const handleSizeChange = (val) => {
      pageSize.value = val
      fetchOrders()
    }

    const handleCurrentChange = (val) => {
      currentPage.value = val
      fetchOrders()
    }

    // 获取订单列表
    const fetchOrders = async () => {
      loading.value = true
      try {
        const params = {
          status: statusFilter.value,
          canteen_id: canteenFilter.value,
          window_id: windowFilter.value,
          meal_type: mealTypeFilter.value,
          date_range: dateRange.value ? dateRange.value.join(',') : undefined,
          order_id: orderIdFilter.value,
          min_price: priceRangeFilter.min,
          max_price: priceRangeFilter.max,
          page: currentPage.value,
          limit: pageSize.value
        }
        
        const response = await orderAPI.getList(params)
        
        // 确保orders是数组类型
        let orderList = []
        if (response.data && Array.isArray(response.data.list)) {
          orderList = response.data.list
          total.value = response.data.total || 0
        } else if (response.data && Array.isArray(response.data)) {
          orderList = response.data
          total.value = response.total || response.data.length
        } else {
          orderList = []
          total.value = 0
        }
        
        // 数据标准化处理 - 确保字段兼容性
        orders.value = orderList.map(order => ({
          ...order,
          // 统一字段命名
          order_id: order.order_id || order.order_no,
          canteen: order.canteen || order.canteen_name,
          window: order.window || order.window_name,
          canteen_name: order.canteen_name || order.canteen,
          window_name: order.window_name || order.window
        }))
        
        // 重置选择
        selectedOrders.value = []
        
        // 获取统计数据
        fetchDashboardStats()
      } catch (error) {
        ElMessage.error('获取订单列表失败: ' + (error.message || '未知错误'))
        // 确保发生错误时orders仍然是数组
        orders.value = []
        total.value = 0
      } finally {
        loading.value = false
      }
    }

    // 获取仪表盘统计数据
    const fetchDashboardStats = async () => {
      try {
        const response = await orderAPI.getDashboardStats()
        if (response.data) {
          const stats = response.data
          
          // 更新统计卡片
          statistics.value[0].value = stats.today_orders || 0
          statistics.value[1].value = stats.pending_orders || 0
          statistics.value[2].value = stats.completed_orders || 0
          statistics.value[3].value = stats.cancelled_orders || 0
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
      }
    }

    // 添加重置筛选方法
    const resetFilters = () => {
      canteenFilter.value = ''
      windowFilter.value = ''
      statusFilter.value = ''
      dateRange.value = []
      orderIdFilter.value = ''
      priceRangeFilter.min = null
      priceRangeFilter.max = null
      mealTypeFilter.value = ''
      fetchOrders()
    }

    // 表格选择变化处理
    const handleSelectionChange = (selection) => {
      selectedOrders.value = selection
    }

    // 处理订单操作
    const handleOrderAction = async (order, action) => {
      try {
        loading.value = true
        
        let status = ''
        if (action === 'accept') {
          status = 'accepted'
        } else if (action === 'complete') {
          status = 'completed'
        }
        
        if (!status) return
        
        await orderAPI.updateStatus(order.id, status)
        
        ElMessage.success(`订单${action === 'accept' ? '接单' : '完成'}成功`)
        
            // 刷新订单列表
            fetchOrders()
        
        // 如果是详情页操作，关闭详情对话框
        if (detailDialogVisible.value) {
          detailDialogVisible.value = false
        }
          } catch (error) {
        ElMessage.error(`操作失败: ${error.message || '未知错误'}`)
          } finally {
        loading.value = false
      }
    }

    // 确认取消订单
    const confirmCancel = (order) => {
      cancelForm.id = order.id
      cancelForm.reason = ''
      cancelForm.remark = ''
      cancelDialogVisible.value = true
    }

    // 提交取消
    const submitCancel = async () => {
      if (!cancelForm.reason) {
        ElMessage.warning('请选择取消原因')
        return
      }
      
      try {
        loading.value = true
        
        await orderAPI.cancel(cancelForm.id, {
          reason: cancelForm.reason,
          remark: cancelForm.remark
        })
        
        ElMessage.success('订单取消成功')
        
        // 关闭对话框
        cancelDialogVisible.value = false
        
        // 刷新订单列表
        fetchOrders()
        
        // 如果是详情页操作，关闭详情对话框
        if (detailDialogVisible.value) {
          detailDialogVisible.value = false
        }
      } catch (error) {
        ElMessage.error(`取消失败: ${error.message || '未知错误'}`)
      } finally {
        loading.value = false
      }
    }

    // 添加订单备注
    const addOrderNote = (order) => {
      noteForm.id = order.id
      noteForm.content = order.admin_note || ''
      noteDialogVisible.value = true
    }

    // 提交备注
    const submitNote = async () => {
      if (!noteForm.content.trim()) {
        ElMessage.warning('请输入备注内容')
        return
      }
      
      try {
        loading.value = true
        
        await orderAPI.addNote(noteForm.id, noteForm.content, 'normal')
        
        ElMessage.success('备注添加成功')
        
        // 关闭对话框
        noteDialogVisible.value = false
        
        // 刷新订单列表
        fetchOrders()
        
        // 如果当前正在查看该订单详情，刷新详情
        if (detailDialogVisible.value && currentOrder.value && currentOrder.value.id === noteForm.id) {
          fetchOrderDetail(noteForm.id)
        }
      } catch (error) {
        ElMessage.error(`添加备注失败: ${error.message || '未知错误'}`)
      } finally {
        loading.value = false
      }
    }

    // 打印订单
    const printOrder = async (orderId) => {
      try {
        loading.value = true
        
        const response = await orderAPI.printOrder(orderId)
        
        // 创建打印预览
        const url = window.URL.createObjectURL(new Blob([response]))
        const link = document.createElement('a')
        link.href = url
        link.setAttribute('download', `订单_${orderId}.pdf`)
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        
        ElMessage.success('订单打印成功')
      } catch (error) {
        ElMessage.error(`打印失败: ${error.message || '未知错误'}`)
      } finally {
        loading.value = false
      }
    }

    // 批量导出选中订单
    const batchExport = async () => {
      if (selectedOrders.value.length === 0) {
        ElMessage.warning('请先选择要导出的订单')
        return
      }
      
      try {
        loading.value = true
        
        const orderIds = selectedOrders.value.map(order => order.id)
        const response = await orderAPI.batchExport(orderIds)
        
        // 检查响应类型
        if (response instanceof Blob) {
          // 创建下载链接
          const url = window.URL.createObjectURL(response)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', `所选订单数据_${dayjs().format('YYYYMMDDHHmmss')}.csv`)
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link)
          window.URL.revokeObjectURL(url)
          
          ElMessage.success(`已成功导出${selectedOrders.value.length}个订单的数据`)
        } else {
          throw new Error('导出文件格式错误')
        }
      } catch (error) {
        console.error('批量导出失败:', error)
        ElMessage.error(`批量导出失败: ${error.message || '网络错误'}`)
      } finally {
        loading.value = false
      }
    }

    // 批量操作
    const batchAction = async (action) => {
      try {
        loading.value = true
        
        // 根据操作类型筛选符合条件的订单
        let targetOrders = []
        let status = ''
        
        if (action === 'accept') {
          targetOrders = selectedOrders.value.filter(order => order.status === 'pending')
          status = 'accepted'
        } else if (action === 'complete') {
          targetOrders = selectedOrders.value.filter(order => order.status === 'accepted')
          status = 'completed'
        }
        
        if (targetOrders.length === 0) {
          ElMessage.warning('没有符合条件的订单可以操作')
          return
        }
        
        const orderIds = targetOrders.map(order => order.id)
                  await orderAPI.batchUpdateStatus(orderIds, status, '批量操作')
        
        ElMessage.success(`批量${action === 'accept' ? '接单' : '完成'}操作成功`)
        
        // 刷新订单列表
        fetchOrders()
      } catch (error) {
        ElMessage.error(`批量操作失败: ${error.message || '未知错误'}`)
      } finally {
        loading.value = false
      }
    }

    // 确认批量取消
    const confirmBatchCancel = () => {
      const targetOrders = selectedOrders.value.filter(order => 
        order.status === 'pending' || order.status === 'accepted'
      )
      
      if (targetOrders.length === 0) {
        ElMessage.warning('没有可取消的订单')
        return
      }
      
      ElMessageBox.confirm(
        `确定要取消选中的 ${targetOrders.length} 个订单吗？此操作不可恢复！`,
        '批量取消订单',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(async () => {
        try {
          loading.value = true
          
          const orderIds = targetOrders.map(order => order.id)
          await orderAPI.batchUpdateStatus(orderIds, 'cancelled', '批量取消')
          
          ElMessage.success('批量取消订单成功')
          
          // 刷新订单列表
          fetchOrders()
        } catch (error) {
          ElMessage.error(`批量取消失败: ${error.message || '未知错误'}`)
        } finally {
          loading.value = false
        }
      }).catch(() => {
        // 用户取消操作
      })
    }

    // 处理下拉菜单命令
    const handleDropdownCommand = (command, order) => {
      if (command === 'print') {
        printOrder(order.id)
      } else if (command === 'note') {
        addOrderNote(order)
      } else if (command === 'contact') {
        contactCustomer(order)
      } else if (command === 'remind') {
        sendReminder(order)
      } else if (command === 'history') {
        showOrderHistory(order)
      } else if (command === 'refund') {
        showRefundDialog(order)
      }
    }

    // 标记加急
    const markAsUrgent = async (order) => {
      try {
          loading.value = true
        
        // 更新订单状态
        await orderAPI.updatePriority(order.id, order.is_urgent ? 'normal' : 'urgent', '管理员手动调整')
        
        ElMessage.success(order.is_urgent ? '已取消加急' : '已标记为加急')
        
        // 刷新订单列表
        fetchOrders()
      } catch (error) {
        ElMessage.error(`操作失败: ${error.message || '未知错误'}`)
      } finally {
            loading.value = false
      }
    }

    // 发送催单提醒
    const sendReminder = async (order) => {
      try {
      loading.value = true
        
        await orderAPI.sendReminder(order.id)
        
          ElMessage.success('已发送催单')
        
        // 刷新订单列表
        fetchOrders()
      } catch (error) {
        ElMessage.error(`催单失败: ${error.message || '未知错误'}`)
      } finally {
        loading.value = false
      }
    }

    // 更改订单优先级
    const changePriority = async (order, priority) => {
      try {
      loading.value = true
      
        await orderAPI.updatePriority(order.id, priority, '管理员设置优先级')
          
          const priorityLabel = priorityLevels.find(p => p.value === priority)?.label || priority
          
          ElMessage.success(`订单优先级已更改为"${priorityLabel}"`)
        
        // 刷新订单列表
        fetchOrders()
      } catch (error) {
        ElMessage.error(`更改优先级失败: ${error.message || '未知错误'}`)
      } finally {
        loading.value = false
      }
    }
    
    // 获取窗口列表
    const fetchWindows = async () => {
      try {
        const response = await windowAPI.getWindowList()
        windows.value = response.data || []
      } catch (error) {
        console.error('获取窗口列表失败:', error)
      }
    }

    // 根据餐厅ID获取窗口列表
    const fetchWindowsByCanteen = async (canteenId) => {
      try {
        if (!canteenId) {
          console.error('获取窗口列表失败: 缺少餐厅ID参数')
          return
        }
        const response = await windowAPI.getByRestaurant(canteenId)
        windows.value = response.data || []
      } catch (error) {
        console.error('获取窗口列表失败:', error)
      }
    }

    // 获取餐厅列表
    const fetchCanteens = async () => {
      try {
        const response = await canteenAPI.getList()
        canteens.value = response.data || []
      } catch (error) {
        console.error('获取餐厅列表失败:', error)
      }
    }

    // 获取订单详情
    const fetchOrderDetail = async (orderId) => {
      orderDetailLoading.value = true
      try {
        const response = await orderAPI.getDetail(orderId)
        currentOrder.value = response.data
      } catch (error) {
        ElMessage.error('获取订单详情失败: ' + (error.message || '未知错误'))
      } finally {
        orderDetailLoading.value = false
      }
    }
    
    // 显示退款对话框
    const showRefundDialog = (order) => {
      currentOrder.value = order
      refundForm.amount = order.total_amount
      refundForm.reason = ''
      refundForm.description = ''
      refundDialogVisible.value = true
    }

    // 验证退款金额
    const validateRefundAmount = (rule, value, callback) => {
      if (!currentOrder.value) {
        callback(new Error('订单信息错误'))
        return
      }
      
      if (value <= 0) {
        callback(new Error('退款金额必须大于0'))
        return
      }
      
      if (value > currentOrder.value.total_amount) {
        callback(new Error('退款金额不能超过订单金额'))
        return
      }
      
      callback()
    }

    // 处理退款
    const handleRefund = async () => {
      try {
        refunding.value = true
        
        await orderAPI.refundOrder(currentOrder.value.id, {
          amount: refundForm.amount,
          reason: refundForm.reason,
          description: refundForm.description
        })
        
        ElMessage.success('退款申请提交成功')
        
        refundDialogVisible.value = false
        detailDialogVisible.value = false
        
        // 刷新订单列表
        fetchOrders()
      } catch (error) {
        ElMessage.error(`退款失败: ${error.message || '未知错误'}`)
      } finally {
        refunding.value = false
      }
    }

    // 获取退款原因文字
    const getRefundReasonText = (reason) => {
      const reasons = {
        'quality_issue': '商品质量问题',
        'wrong_order': '订单错误',
        'customer_request': '用户申请退款',
        'merchant_error': '商家原因',
        'other': '其他原因'
      }
      return reasons[reason] || reason
    }

    // 刷新热销菜品
    const refreshHotDishes = async () => {
      try {
        // 模拟热销菜品数据
        hotDishes.value = [
          { name: '宫保鸡丁', sales: 156 },
          { name: '麻婆豆腐', sales: 143 },
          { name: '红烧肉', sales: 128 },
          { name: '糖醋里脊', sales: 115 },
          { name: '青椒肉丝', sales: 98 }
        ]
      } catch (error) {
        console.error('获取热销菜品失败:', error)
      }
    }

    // 更新销售趋势图表
    const updateSalesChart = () => {
      // 图表更新逻辑
      console.log('更新销售趋势图表')
    }

    // 更新分析图表
    const updateAnalyticsChart = () => {
      // 分析图表更新逻辑
      console.log('更新分析图表')
    }

    // 更新高峰期图表
    const updatePeakHoursChart = () => {
      // 高峰期图表更新逻辑
      console.log('更新高峰期图表')
    }

    // 联系顾客
    const contactCustomer = (order) => {
      ElMessageBox.confirm(
        `确定要联系订单 ${order.order_id} 的顾客吗？`,
        '联系顾客',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        }
      ).then(() => {
        // 这里可以集成短信或电话功能
        ElMessage.success('已通知顾客，请注意接听电话')
      }).catch(() => {
        // 用户取消
      })
    }

    // 查看订单历史
    const showOrderHistory = (order) => {
      // 显示订单操作历史
      showOrderDetail(order)
      // 可以添加特定的历史查看逻辑
      ElMessage.info('订单历史记录已在详情中显示')
    }

    // 页面初始化
    onMounted(async () => {
      await Promise.all([
        fetchCanteens(),
        fetchWindows()
      ])
      
      // 获取初始订单数据
      fetchOrders()
      
      // 初始化热销菜品
      refreshHotDishes()
    })

    return {
      loading,
      orders,
      currentPage,
      pageSize,
      total,
      canteenFilter,
      statusFilter,
      dateRange,
      detailDialogVisible,
      currentOrder,
      statistics,
      canteens,
      orderStatuses,
      dateShortcuts,
      filteredOrders,
      getStatusType,
      getStatusText,
      formatDateTime,
      exportOrders,
      showOrderDetail,
      handleSizeChange,
      handleCurrentChange,
      windowFilter,
      windows,
      resetFilters,
      fetchOrders,
      selectedOrders,
      handleSelectionChange,
      canBatchAccept,
      canBatchComplete,
      canBatchCancel,
      batchExport,
      batchAction,
      confirmBatchCancel,
      printOrder,
      addOrderNote,
      sendReminder,
      handleOrderAction,
      confirmCancel,
      getPaymentMethod,
      getOperationLogType,
      showAdvancedFilters,
      orderIdFilter,
      priceRangeFilter,
      mealTypeFilter,
      noteDialogVisible,
      noteForm,
      submitNote,
      cancelDialogVisible,
      cancelForm,
      cancelReasons,
      submitCancel,
      handleDropdownCommand,
      refundDialogVisible: ref(false),
      refundForm: reactive({
        amount: null,
        reason: '',
        description: ''
      }),
      refunding: ref(false),
      refundReasons: [
        { value: 'quality_issue', label: '商品质量问题' },
        { value: 'wrong_order', label: '订单错误' },
        { value: 'customer_request', label: '用户申请退款' },
        { value: 'merchant_error', label: '商家原因' },
        { value: 'other', label: '其他原因' }
      ],
      refundStats: reactive({
        totalAmount: 1250.00,
        refundRate: 3.2,
        avgProcessTime: 15
      }),
      showAnalysis: ref(false),
      orderAnalyticsVisible: ref(false),
      analyticsTimeRange: ref([]),
      analyticsType: ref('daily'),
      chartTimeRange: ref('week'),
      distributionType: ref('meal_type'),
      peakTimeType: ref('today'),
      performanceMetric: ref('revenue'),
      performancePeriod: ref('today'),
      rankingPeriod: ref('today'),
      hotDishes,
      showRefundDialog,
      handleRefund,
      validateRefundAmount,
      getRefundReasonText,
      refreshHotDishes,
      updateSalesChart,
      updateAnalyticsChart,
      updatePeakHoursChart,
      contactCustomer,
      showOrderHistory,
      // 图标组件
      Printer,
      EditPen,
      Phone,
      Bell,
      Clock,
      Document,
      Flag,
      Check,
      RefreshLeft,
      Files,
      Search,
      Refresh,
      Download,
      ArrowUp,
      ArrowDown,
      Location,
      Shop,
      TakeawayBox,
      Close,
      Timer,
      ShoppingCart,
      Picture
    }
  }
}
</script>

<style scoped>
.order-management {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 40px);
}

/* 统计卡片样式 */
.statistics-container {
  margin-bottom: 24px;
}

.stat-card {
  position: relative;
  display: flex;
  align-items: center;
  overflow: hidden;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  height: 100px;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 15px rgba(0, 0, 0, 0.1);
}

.stat-content {
  padding: 0 20px;
  color: #ffffff;
  z-index: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 4px;
  line-height: 1.2;
}

.stat-title {
  font-size: 14px;
  opacity: 0.9;
}

.stat-icon {
  position: absolute;
  top: 50%;
  right: 20px;
  transform: translateY(-50%);
  font-size: 48px;
  opacity: 0.3;
  color: #ffffff;
}

.stat-primary {
  background: linear-gradient(135deg, #1890ff 0%, #36a3f7 100%);
}

.stat-warning {
  background: linear-gradient(135deg, #ffa940 0%, #ffc53d 100%);
}

.stat-success {
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
}

.stat-danger {
  background: linear-gradient(135deg, #ff4d4f 0%, #ff7875 100%);
}

/* 筛选卡片样式 */
.filter-card {
  margin-bottom: 16px;
  border-radius: 8px;
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-actions {
  display: flex;
  gap: 8px;
}

.filter-container {
  padding: 8px 0;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 8px;
}

.filter-row .el-select,
.filter-row .el-input,
.filter-row .el-date-editor {
  width: auto;
  min-width: 160px;
}

.advanced-filters {
  margin-top: 16px;
  padding: 16px;
  background-color: #f9fafc;
  border-radius: 6px;
  border-left: 4px solid #409EFF;
}

.price-range {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price-label {
  font-size: 14px;
  color: #606266;
}

.price-separator {
  color: #909399;
}

/* 批量操作工具栏 */
.batch-card {
  margin-bottom: 16px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #ecf5ff;
  border: 1px solid #d9ecff;
}

.batch-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
}

.batch-info {
  font-size: 14px;
}

.batch-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

/* 表格卡片样式 */
.table-card {
  border-radius: 8px;
  overflow: hidden;
}

.pagination-container {
    margin-top: 16px;
  padding: 10px 0;
  text-align: right;
}

/* 订单表格内部样式 */
.order-id-cell {
  display: flex;
  align-items: center;
  gap: 5px;
}

.priority-tag {
  margin-left: 5px;
}

.text-muted {
  color: #909399;
  font-size: 13px;
  margin-top: 4px;
}

.order-items {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.dish-name {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-right: 8px;
}

.dish-quantity {
  color: #606266;
}

.more-items {
  font-size: 12px;
  color: #909399;
  text-align: center;
  margin-top: 4px;
}

.no-data {
  color: #909399;
  font-size: 13px;
  text-align: center;
}

.order-summary {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.order-basic-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-no-short {
  font-size: 12px;
  color: #606266;
  font-family: 'Courier New', monospace;
  background-color: #f5f7fa;
  padding: 2px 6px;
  border-radius: 3px;
}

.order-amount {
  font-weight: 600;
  color: #E6A23C;
  font-size: 14px;
}

.order-meta {
  display: flex;
  justify-content: flex-start;
}

.amount {
  font-weight: bold;
  color: #ff6b00;
}

.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

/* 订单详情样式 */
.order-detail-dialog :deep(.el-dialog__body) {
  padding: 20px 24px;
}

.detail-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.status-tag {
  margin-right: 15px;
}

.order-id {
  font-size: 16px;
  font-weight: bold;
}

.detail-section {
  margin-top: 24px;
}

.detail-section h4 {
  font-size: 16px;
  margin-bottom: 16px;
  color: #303133;
  font-weight: bold;
}

.order-total {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
}

.total-item {
  display: flex;
  align-items: center;
}

.total-item .label {
  margin-right: 8px;
  color: #606266;
}

.total-item .value {
  min-width: 90px;
  text-align: right;
}

.total-item .discount {
  color: #f56c6c;
}

.total-amount {
  font-size: 18px;
  font-weight: bold;
  color: #ff6b00;
}

.dialog-footer {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 操作日志样式 */
.log-content {
  padding: 8px 0;
}

.log-title {
  font-weight: bold;
  margin-bottom: 5px;
}

.log-operator, .log-remark {
  font-size: 13px;
  color: #909399;
  margin-top: 5px;
}

/* 下拉分隔线 */
.el-dropdown-divider {
  height: 1px;
  margin: 5px 0;
  background-color: #ebeef5;
}

.order-item-count {
  font-size: 12px;
  color: #909399;
  background-color: #f0f2f5;
  padding: 2px 6px;
  border-radius: 3px;
}

.order-note {
  font-size: 12px;
  color: #606266;
  font-style: italic;
}

.no-remark {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
  color: #c0c4cc;
  font-size: 11px;
}

.order-no-display {
  display: flex;
  align-items: center;
  gap: 4px;
}

.order-prefix {
  font-size: 11px;
  color: #909399;
}

.order-suffix {
  font-size: 12px;
  color: #606266;
  font-family: 'Courier New', monospace;
  background-color: #f0f2f5;
  padding: 1px 4px;
  border-radius: 2px;
  font-weight: 500;
}

.order-items-info {
  display: flex;
  align-items: center;
}

.items-count {
  font-size: 11px;
  color: #909399;
  background-color: #e8f4fd;
  padding: 1px 4px;
  border-radius: 2px;
}

.order-remark {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
}

.remark-icon {
  font-size: 12px;
  color: #409eff;
}

.remark-text {
  font-size: 11px;
  color: #606266;
  font-style: italic;
}

.no-remark {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
  color: #c0c4cc;
  font-size: 11px;
}

.dish-images-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 4px;
}

.dish-images {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 2px;
  max-width: 100px;
}

.image-grid {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 2px;
  max-width: 100px;
}

.image-item {
  position: relative;
  border-radius: 4px;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.image-item.single {
  width: 50px;
  height: 50px;
}

.image-item.double {
  width: 48px;
  height: 48px;
}

.image-item:not(.single):not(.double) {
  width: 32px;
  height: 32px;
}

.image-item:hover {
  transform: scale(1.05);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.dish-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  cursor: pointer;
}

.image-error {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background-color: #f5f7fa;
  color: #c0c4cc;
  font-size: 14px;
}

.quantity-badge {
  position: absolute;
  top: -2px;
  right: -2px;
  background-color: #f56c6c;
  color: #fff;
  padding: 1px 4px;
  border-radius: 8px;
  font-size: 10px;
  font-weight: bold;
  line-height: 1;
  min-width: 16px;
  text-align: center;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
}

.more-images {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 2px;
  width: 100%;
}

.more-indicator {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 20px;
  height: 20px;
  background-color: rgba(64, 158, 255, 0.1);
  border: 1px solid #409eff;
  border-radius: 50%;
  color: #409eff;
  font-size: 10px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
}

.more-indicator:hover {
  background-color: #409eff;
  color: #fff;
  transform: scale(1.1);
}

.no-images {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 12px;
  height: 50px;
}

.no-image-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.no-image-text {
  text-align: center;
  font-size: 10px;
}

/* 订单内容容器样式 */
.order-content-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 12px;
}

.order-basic-row {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-number, .pickup-code {
  display: flex;
  align-items: center;
  gap: 4px;
}

.order-number .label, .pickup-code .label {
  color: #909399;
  font-size: 11px;
}

.order-number .value {
  font-family: 'Courier New', monospace;
  font-weight: 500;
  color: #303133;
  background-color: #f0f2f5;
  padding: 1px 4px;
  border-radius: 2px;
}

.pickup-code-value {
  font-family: 'Courier New', monospace;
  font-weight: bold;
  color: #409eff;
  background-color: #ecf5ff;
  padding: 2px 6px;
  border-radius: 3px;
  border: 1px solid #d9ecff;
}

.dishes-info {
  border-top: 1px solid #f0f2f5;
  padding-top: 6px;
}

.dish-count {
  display: flex;
  align-items: center;
  gap: 2px;
  margin-bottom: 4px;
}

.dish-count .label {
  color: #909399;
  font-size: 11px;
}

.dish-count .count {
  font-weight: 600;
  color: #409eff;
  font-size: 12px;
}

.dish-items {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.dish-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1px 0;
}

.dish-name {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: #606266;
  font-size: 11px;
}

.dish-quantity {
  color: #909399;
  font-size: 10px;
  margin-left: 4px;
}

.more-dishes {
  color: #909399;
  font-size: 10px;
  text-align: center;
  margin-top: 2px;
  font-style: italic;
}

.no-dishes {
  display: flex;
  align-items: center;
  gap: 2px;
  color: #909399;
  font-size: 11px;
}

.no-dishes .count {
  font-weight: 600;
  color: #e6a23c;
}

.remark-info {
  border-top: 1px solid #f0f2f5;
  padding-top: 6px;
}

.has-remark, .no-remark {
  display: flex;
  align-items: flex-start;
  gap: 4px;
}

.remark-icon {
  font-size: 12px;
  color: #409eff;
  margin-top: 1px;
  flex-shrink: 0;
}

.has-remark .remark-text {
  color: #606266;
  font-size: 11px;
  line-height: 1.3;
  word-break: break-all;
}

.no-remark .remark-text {
  color: #c0c4cc;
  font-size: 11px;
  font-style: italic;
}
</style> 