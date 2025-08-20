<template>
  <div class="inventory-container">
    <!-- Page Header Section with improved visual design -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="page-title">库存管理</h2>
        <p class="page-description">管理、监控和优化您的库存物料</p>
      </div>
      <div class="header-actions">
        <el-button-group class="primary-actions">
          <el-button type="primary" @click="handleAdd" class="action-button">
            <el-icon><Plus /></el-icon>添加物料
          </el-button>
          <el-tooltip content="批量导入物料数据" placement="top">
            <el-button type="primary" plain @click="handleImport" class="action-button">
              <el-icon><Upload /></el-icon>批量导入
            </el-button>
          </el-tooltip>
          <el-dropdown split-button type="primary" @click="handleExport" @command="handleExportCommand" class="export-dropdown">
            <template #default>
              <div class="dropdown-label">
                <el-icon><Download /></el-icon>
                <span>导出数据</span>
              </div>
            </template>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="all">导出全部数据</el-dropdown-item>
                <el-dropdown-item command="current">导出当前筛选数据</el-dropdown-item>
                <el-dropdown-item command="template">下载导入模板</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-button-group>
      </div>
    </div>

    <div class="content-wrapper">
      <!-- Sidebar with filters and quick stats -->
      <div class="sidebar">
        <div class="sidebar-section">
          <h3 class="sidebar-title">库存筛选</h3>
          <el-form :model="searchForm" class="sidebar-form">
            <el-form-item label="选择餐厅">
              <el-select 
                v-model="searchForm.restaurantId" 
                placeholder="选择餐厅" 
                clearable
                class="full-width"
                @change="handleRestaurantChange"
              >
                <el-option
                  v-for="restaurant in restaurantList || []"
                  :key="restaurant.id"
                  :label="restaurant.name"
                  :value="restaurant.id"
                >
                  <div class="restaurant-option">
                    <span class="restaurant-name">{{ restaurant.name }}</span>
                    <span class="restaurant-location">{{ restaurant.location }}</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="物料名称">
              <el-input 
                v-model="searchForm.name" 
                placeholder="搜索物料名称"
                clearable
                prefix-icon="Search"
                @keyup.enter="handleSearch"
              />
            </el-form-item>
            <el-form-item label="物料类型">
              <el-select 
                v-model="searchForm.type" 
                placeholder="选择物料类型" 
                clearable
                class="full-width"
              >
                <el-option
                  v-for="item in materialTypes || []"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                  <el-tag :type="item.tagType" size="small">{{ item.label }}</el-tag>
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="库存状态">
              <el-select 
                v-model="searchForm.status" 
                placeholder="选择库存状态" 
                clearable
                class="full-width"
              >
                <el-option
                  v-for="item in statusOptions || []"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                  <div class="status-option">
                    <div class="status-indicator" :class="item.value"></div>
                    <span>{{ item.label }}</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
            <div class="form-actions">
              <el-button type="primary" @click="handleSearch" class="search-btn">
                <el-icon><Search /></el-icon>查询
              </el-button>
              <el-button @click="resetSearch" plain>
                <el-icon><Refresh /></el-icon>重置
              </el-button>
            </div>
          </el-form>
        </div>
        
        <div class="sidebar-section">
          <h3 class="sidebar-title">库存概览</h3>
          <div class="sidebar-stats">
            <div 
              v-for="(stat, index) in inventoryStats" 
              :key="index" 
              class="stat-pill" 
              :class="stat.type"
              @click="handleStatCardClick(stat.type)"
            >
              <el-icon class="stat-icon"><component :is="stat.icon" /></el-icon>
              <div class="stat-info">
                <div class="stat-title">{{ stat.title }}</div>
                <div class="stat-value">{{ stat.value }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Main content area with chart and table -->
      <div class="main-content">
        <!-- Chart Cards -->
        <div class="chart-section" v-if="showCharts">
          <div class="section-header">
            <h3 class="section-title">
              <el-icon><DataAnalysis /></el-icon>
              库存数据分析
            </h3>
            <el-button size="small" text @click="toggleCharts" class="section-action">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
          
          <div class="chart-grid">
            <el-card class="chart-card">
              <template #header>
                <div class="chart-header">
                  <span class="chart-title">库存状态分布</span>
                  <el-radio-group v-model="chartView" size="small" class="chart-toggle">
                    <el-radio-button value="pie">
                      <el-icon><PieChart /></el-icon>
                    </el-radio-button>
                    <el-radio-button value="bar">
                      <el-icon><Histogram /></el-icon>
                    </el-radio-button>
                  </el-radio-group>
                </div>
              </template>
              <div class="chart-container" ref="statusChartRef"></div>
            </el-card>
            
            <el-card class="chart-card">
              <template #header>
                <div class="chart-header">
                  <span class="chart-title">物料类型分布</span>
                  <el-select v-model="materialChartType" size="small" class="chart-select">
                    <el-option label="按数量统计" value="count" />
                    <el-option label="按库存量统计" value="stock" />
                  </el-select>
                </div>
              </template>
              <div class="chart-container" ref="typeChartRef"></div>
            </el-card>
          </div>
        </div>
        
        <!-- Table Section with Active Filters -->
        <div class="table-section">
          <div class="section-header with-actions">
            <div class="left-section">
              <h3 class="section-title">
                <el-icon><Goods /></el-icon>
                物料列表
              </h3>
              <div class="filter-tags">
                <el-tag v-if="filteredTotal > 0" type="info" effect="plain" class="count-tag">
                  共 {{ filteredTotal }} 项
                </el-tag>
                <el-tag v-if="searchActive" type="warning" effect="plain" class="filter-tag">
                  <el-icon><Filter /></el-icon>已筛选
                  <el-icon class="clear-icon" @click="resetSearch"><Close /></el-icon>
                </el-tag>
              </div>
            </div>
            
            <div class="table-actions">
              <el-button-group>
                <el-tooltip content="刷新数据" placement="top">
                  <el-button @click="refreshData" :loading="tableLoading" circle>
                    <el-icon><Refresh /></el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip content="图表统计" placement="top">
                  <el-button :type="showCharts ? 'primary' : ''" @click="toggleCharts" circle>
                    <el-icon><DataAnalysis /></el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip content="表格设置" placement="top">
                  <el-button @click="showTableSettings = true" circle>
                    <el-icon><Setting /></el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip content="批量操作" placement="top">
                  <el-button 
                    :type="multipleSelection.length > 0 ? 'danger' : ''" 
                    :disabled="inventoryList.length === 0" 
                    @click="showBatchPanel = !showBatchPanel"
                    circle
                  >
                    <el-badge :value="multipleSelection.length" :hidden="multipleSelection.length === 0">
                      <el-icon><Operation /></el-icon>
                    </el-badge>
                  </el-button>
                </el-tooltip>
              </el-button-group>
            </div>
          </div>
          
          <!-- Batch Operations Panel -->
          <div class="batch-operation-panel" v-if="showBatchPanel && multipleSelection.length > 0">
            <div class="panel-content">
              <div class="panel-info">
                <el-icon class="panel-icon"><Operation /></el-icon>
                <div class="panel-text">
                  <div class="panel-title">批量操作</div>
                  <div class="panel-subtitle">已选择 <span class="highlight">{{ multipleSelection.length }}</span> 项</div>
                </div>
              </div>
              
              <div class="panel-actions">
                <el-button type="primary" size="small" @click="handleBatchRestock">
                  <el-icon><TopRight /></el-icon>批量补货
                </el-button>
                <el-button type="warning" size="small" @click="handleBatchUpdate">
                  <el-icon><Edit /></el-icon>批量修改
                </el-button>
                <el-button type="danger" size="small" @click="handleBatchDelete">
                  <el-icon><Delete /></el-icon>批量删除
                </el-button>
              </div>
            </div>
            
            <el-button class="close-panel" text @click="showBatchPanel = false">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
          
          <!-- Enhanced Table with Visual Improvements -->
          <el-card class="table-card" :body-style="{ padding: 0 }">
            <el-table 
              :data="inventoryList" 
              stripe 
              style="width: 100%"
              :header-cell-style="{ backgroundColor: '#fafafa' }"
              v-loading="tableLoading"
              @selection-change="handleSelectionChange"
              class="inventory-table"
            >
              <el-table-column type="selection" width="48" fixed="left" />
              <el-table-column label="物料信息" min-width="240">
                <template #default="{ row }">
                  <div class="material-info-cell">
                    <div class="material-name">{{ row.name }}</div>
                    <el-tag :type="getMaterialTagType(row.type)" size="small" class="material-type-tag">
                      {{ getMaterialLabel(row.type) }}
                    </el-tag>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="库存状态" width="180" align="center">
                <template #default="{ row }">
                  <div class="stock-status-cell">
                    <div class="status-badge" :class="getStatusText(row.stock, row.threshold)">
                      <el-icon class="status-icon">
                        <component :is="getStatusIcon(row.stock, row.threshold)" />
                      </el-icon>
                      <span class="status-text">{{ getStatusLabel(getStatusText(row.stock, row.threshold)) }}</span>
                    </div>
                    <div class="progress-container">
                      <el-progress 
                        :percentage="Math.min(100, (row.stock && row.threshold && row.threshold > 0) ? (row.stock / row.threshold) * 100 : 0)" 
                        :status="getProgressStatus(row.stock, row.threshold)"
                        :stroke-width="6"
                        :show-text="false"
                      />
                      <span class="progress-text">{{ (row.stock && row.threshold && row.threshold > 0) ? Math.round((row.stock / row.threshold) * 100) : 0 }}%</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="库存数量" width="150" align="center">
                <template #default="{ row }">
                  <div class="inventory-quantity">
                    <span class="quantity-value">{{ row.stock }}</span>
                    <span class="quantity-unit">{{ row.unit }}</span>
                    <div class="threshold-info">
                      <el-icon><InfoFilled /></el-icon>
                      <span>阈值: {{ row.threshold }} {{ row.unit }}</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="更新时间" width="170" align="center">
                <template #default="{ row }">
                  <div class="update-time">
                    <el-tooltip :content="row.updateTime" placement="top">
                      <div class="time-info">
                        <div class="time-value">{{ formatDate(row.updateTime) }}</div>
                        <div class="time-ago">{{ getTimeAgo(row.updateTime) }}</div>
                      </div>
                    </el-tooltip>
                  </div>
                </template>
              </el-table-column>
              <el-table-column fixed="right" label="操作" width="180" align="center">
                <template #default="{ row }">
                  <div class="action-buttons">
                    <el-button type="primary" size="small" plain @click="handleEdit(row)" class="action-btn">
                      <el-icon><Edit /></el-icon>
                    </el-button>
                    <el-button type="success" size="small" plain @click="handleRestock(row)" class="action-btn">
                      <el-icon><TopRight /></el-icon>
                    </el-button>
                    <el-dropdown trigger="click">
                      <el-button type="info" size="small" plain class="action-btn">
                        <el-icon><Operation /></el-icon>
                      </el-button>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item @click="viewHistory(row)">
                            <el-icon><Timer /></el-icon>操作记录
                          </el-dropdown-item>
                          <el-dropdown-item @click="viewDetails(row)">
                            <el-icon><InfoFilled /></el-icon>详细信息
                          </el-dropdown-item>
                          <el-dropdown-item divided @click="handleDelete(row)">
                            <span style="color: #F56C6C">
                              <el-icon><Delete /></el-icon>删除物料
                            </span>
                          </el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>
                  </div>
                </template>
              </el-table-column>
            </el-table>
            
            <!-- Improved Pagination -->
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
        </div>
      </div>
    </div>

    <!-- Redesigned Dialog Components - Add/Edit Material -->
    <el-dialog
      :title="dialogType === 'add' ? '添加物料' : '编辑物料'"
      v-model="dialogVisible"
      width="500px"
      destroy-on-close
      custom-class="material-dialog"
    >
      <el-form
        ref="materialFormRef"
        :model="materialForm"
        :rules="materialRules"
        label-width="100px"
        class="material-form"
      >
        <el-form-item label="物料名称" prop="name">
          <el-input v-model="materialForm.name" placeholder="请输入物料名称" />
        </el-form-item>
        <el-form-item label="物料类型" prop="type">
          <el-select 
            v-model="materialForm.type" 
            placeholder="请选择物料类型"
            class="full-width"
          >
            <el-option
              v-for="item in materialTypes || []"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            >
              <el-tag :type="item.tagType" size="small">{{ item.label }}</el-tag>
            </el-option>
          </el-select>
        </el-form-item>
        
        <!-- Fix for the row structure -->
        <div class="form-row">
          <el-form-item label="当前库存" prop="stock" class="half-width">
            <el-input-number v-model="materialForm.stock" :min="0" style="width: 100%" />
          </el-form-item>
          
          <el-form-item label="单位" prop="unit" class="half-width">
            <el-input v-model="materialForm.unit" placeholder="请输入单位" />
          </el-form-item>
        </div>
        
        <el-form-item label="预警阈值" prop="threshold">
          <el-input-number v-model="materialForm.threshold" :min="0" style="width: 100%" />
        </el-form-item>
        
        <div class="form-tips" v-if="materialForm.stock && materialForm.threshold">
          <el-alert
            :type="materialForm.stock < materialForm.threshold ? 'warning' : 'success'"
            :title="materialForm.stock < materialForm.threshold ? '库存低于预警阈值' : '库存充足'"
            :description="'当前库存为阈值的 ' + Math.round((materialForm.stock / materialForm.threshold) * 100) + '%'"
            show-icon
            :closable="false"
          />
        </div>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitMaterialForm" :loading="submitLoading">
            {{ dialogType === 'add' ? '添加' : '保存' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- Redesigned Restock Dialog -->
    <el-dialog
      title="物料补货"
      v-model="restockDialogVisible"
      width="500px"
      destroy-on-close
      custom-class="restock-dialog"
    >
      <div class="restock-content" v-if="currentRestockItem">
        <div class="material-preview">
          <div class="preview-header">
            <div class="material-name">{{ currentRestockItem.name }}</div>
            <el-tag :type="getMaterialTagType(currentRestockItem.type)" size="small">
              {{ getMaterialLabel(currentRestockItem.type) }}
            </el-tag>
          </div>
          
          <div class="stock-overview">
            <div class="stock-item">
              <div class="item-label">当前库存</div>
              <div class="item-value">
                <span class="primary-value">{{ currentRestockItem.stock }}</span>
                <span class="unit">{{ currentRestockItem.unit }}</span>
              </div>
            </div>
            <div class="divider"></div>
            <div class="stock-item">
              <div class="item-label">预警阈值</div>
              <div class="item-value">
                <span>{{ currentRestockItem.threshold }}</span>
                <span class="unit">{{ currentRestockItem.unit }}</span>
              </div>
            </div>
          </div>
          
          <div class="stock-status">
            <div class="status-badge large" :class="getStatusText(currentRestockItem.stock, currentRestockItem.threshold)">
              <el-icon class="status-icon">
                <component :is="getStatusIcon(currentRestockItem.stock, currentRestockItem.threshold)" />
              </el-icon>
              <span>{{ getStatusLabel(getStatusText(currentRestockItem.stock, currentRestockItem.threshold)) }}</span>
            </div>
            <el-progress 
              :percentage="Math.min(100, (currentRestockItem.stock && currentRestockItem.threshold && currentRestockItem.threshold > 0) ? (currentRestockItem.stock / currentRestockItem.threshold) * 100 : 0)" 
              :status="getProgressStatus(currentRestockItem.stock, currentRestockItem.threshold)"
              :stroke-width="8"
              :format="() => (currentRestockItem.stock && currentRestockItem.threshold && currentRestockItem.threshold > 0) ? `${Math.round((currentRestockItem.stock / currentRestockItem.threshold) * 100)}%` : '0%'"
              class="stock-progress"
            />
          </div>
        </div>
      
        <el-divider>补货信息</el-divider>
        
        <el-form
          ref="restockFormRef"
          :model="restockForm"
          :rules="restockRules"
          label-width="100px"
          class="restock-form"
        >
          <el-form-item label="补货数量" prop="amount">
            <div class="amount-input">
              <el-input-number 
                v-model="restockForm.amount" 
                :min="1" 
                controls-position="right"
                class="amount-number"
              />
              <div class="unit-label" v-if="currentRestockItem">
                {{ currentRestockItem.unit }}
              </div>
            </div>
          </el-form-item>
          
          <div class="stock-projection" v-if="currentRestockItem && restockForm.amount">
            <div class="projection-formula">
              <div class="formula-item">
                <div class="formula-value current">{{ currentRestockItem.stock }}</div>
                <div class="formula-label">当前库存</div>
              </div>
              <div class="formula-operator">
                <el-icon><Plus /></el-icon>
              </div>
              <div class="formula-item">
                <div class="formula-value added">{{ restockForm.amount }}</div>
                <div class="formula-label">补货数量</div>
              </div>
              <div class="formula-operator">
                <el-icon><Connection /></el-icon>
              </div>
              <div class="formula-item">
                <div class="formula-value result">{{ currentRestockItem.stock + restockForm.amount }}</div>
                <div class="formula-label">补货后库存</div>
              </div>
            </div>
            
            <div class="projection-status">
              <div class="status-comparison">
                <div class="status-item">
                  <div class="status-label">补货前</div>
                  <el-tag 
                    :type="getStatusTagType(getStatusText(currentRestockItem.stock, currentRestockItem.threshold))" 
                    size="small"
                  >
                    {{ getStatusLabel(getStatusText(currentRestockItem.stock, currentRestockItem.threshold)) }}
                  </el-tag>
                </div>
                <el-icon><ArrowRight /></el-icon>
                <div class="status-item">
                  <div class="status-label">补货后</div>
                  <el-tag 
                    :type="getStatusTagType(getStatusText(currentRestockItem.stock + restockForm.amount, currentRestockItem.threshold))" 
                    size="small"
                  >
                    {{ getStatusLabel(getStatusText(currentRestockItem.stock + restockForm.amount, currentRestockItem.threshold)) }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
          
          <el-form-item label="补货日期" prop="date">
            <el-date-picker
              v-model="restockForm.date"
              type="date"
              placeholder="选择补货日期"
              style="width: 100%"
              :disabledDate="(time) => time > new Date()"
            />
          </el-form-item>
          
          <el-form-item label="补货备注" prop="remark">
            <el-input
              v-model="restockForm.remark"
              type="textarea"
              placeholder="请输入补货备注，如：供应商、批次、价格等信息"
              :rows="3"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="restockDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitRestockForm" :loading="restockLoading">
            确认补货
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- Other dialogs remain similar with styling adjustments -->
    <el-dialog
      title="批量导入"
      v-model="importDialogVisible"
      width="500px"
      custom-class="import-dialog"
    >
      <div class="import-dialog-content">
        <el-upload
          class="inventory-upload"
          :auto-upload="false"
          :on-change="handleFileChange"
          :on-error="handleUploadError"
          :before-upload="beforeUpload"
          drag
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="upload-text">
            将文件拖到此处，或<em>点击上传</em>
          </div>
          <template #tip>
            <div class="upload-tip">
              只能上传 xlsx/xls 文件，且不超过 10MB
            </div>
          </template>
        </el-upload>

        <div class="upload-actions" style="margin-top: 15px; text-align: center;">
          <el-button type="primary" @click="handleManualUpload" :loading="uploadLoading">
            <el-icon><Upload /></el-icon>开始上传
          </el-button>
        </div>

        <div class="import-guidelines">
          <h4 class="guidelines-title">导入指南</h4>
          <div class="guidelines-steps">
            <div class="guideline-step">
              <div class="step-number">1</div>
              <div class="step-text">下载并填写标准导入模板</div>
            </div>
            <div class="guideline-step">
              <div class="step-number">2</div>
              <div class="step-text">确保必填项（名称、类型、单位）已填写</div>
            </div>
            <div class="guideline-step">
              <div class="step-number">3</div>
              <div class="step-text">库存和阈值必须为正数</div>
            </div>
            <div class="guideline-step">
              <div class="step-number">4</div>
              <div class="step-text">上传文件并等待处理完成</div>
            </div>
          </div>
          
          <el-button type="primary" class="template-button" @click="downloadTemplate">
            <el-icon><Download /></el-icon>下载导入模板
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- Table Settings Dialog -->
    <el-dialog
      title="表格设置"
      v-model="showTableSettings"
      width="500px"
      custom-class="settings-dialog"
    >
      <el-form
        :model="tableSettings"
        label-width="120px"
        class="settings-form"
      >
        <el-form-item>
          <template #label>
            <div class="setting-label">
              <el-icon><View /></el-icon>
              <span>显示边框</span>
            </div>
          </template>
          <el-switch v-model="tableSettings.showBorder" />
        </el-form-item>
        <el-form-item>
          <template #label>
            <div class="setting-label">
              <el-icon><Menu /></el-icon>
              <span>显示斑马线</span>
            </div>
          </template>
          <el-switch v-model="tableSettings.stripe" />
        </el-form-item>
        <el-form-item>
          <template #label>
            <div class="setting-label">
              <el-icon><Sort /></el-icon>
              <span>显示索引</span>
            </div>
          </template>
          <el-switch v-model="tableSettings.showIndex" />
        </el-form-item>
        <el-form-item>
          <template #label>
            <div class="setting-label">
              <el-icon><Pointer /></el-icon>
              <span>高亮当前行</span>
            </div>
          </template>
          <el-switch v-model="tableSettings.highlightCurrentRow" />
        </el-form-item>
        <el-form-item>
          <template #label>
            <div class="setting-label">
              <el-icon><TopRight /></el-icon>
              <span>固定表头</span>
            </div>
          </template>
          <el-switch v-model="tableSettings.fixedHeader" />
        </el-form-item>
        <el-form-item>
          <template #label>
            <div class="setting-label">
              <el-icon><DocumentRemove /></el-icon>
              <span>空数据文本</span>
            </div>
          </template>
          <el-input v-model="tableSettings.emptyText" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showTableSettings = false">取消</el-button>
          <el-button type="primary" @click="applyTableSettings">应用设置</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { 
  Plus, Minus, Search, Upload, Download, 
  Refresh, Delete, Edit, Setting, TopRight, 
  Close, Filter, InfoFilled, Timer, Warning, 
  Operation, ArrowUp, ArrowDown, Check, Histogram,
  PieChart, DataAnalysis, Goods, Money, ArrowRight,
  Connection, CircleCheck, CircleClose
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import * as echarts from 'echarts/core'
import { inventoryAPI } from '@/api/inventory'
// 假设用户信息存储在用户store中 - 根据实际项目结构调整
// import { useUserStore } from '@/stores/user' // 如果有用户store的话

// 搜索表单
const searchForm = ref({
  name: '',
  type: '',
  status: '',
  restaurantId: null
})

// 餐厅列表
const restaurantList = ref([])

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(100)

// 批量操作相关 - 添加缺失的声明
const multipleSelection = ref([])
const selectedRows = ref([])
const showBatchPanel = ref(false)

// 搜索状态 - 计算属性，根据搜索表单内容自动判断
const searchActive = computed(() => {
  return Boolean(searchForm.value.name || searchForm.value.type || searchForm.value.status || searchForm.value.restaurantId);
})

// 用户store - 临时处理，避免uploadHeaders错误
const userStore = ref({ token: '' }) // 根据实际项目调整

// 库存列表数据 - 改为空数组，通过API获取
const inventoryList = ref([])

// 获取状态类型
const getStatusType = (stock, threshold) => {
  if (stock <= threshold * 0.3) return 'danger'
  if (stock <= threshold * 0.7) return 'warning'
  return 'success'
}

// 获取状态文本
const getStatusText = (stock, threshold) => {
  if (stock <= threshold * 0.3) return 'insufficient'
  if (stock <= threshold * 0.7) return 'warning'
  return 'sufficient'
}

// 获取状态图标
const getStatusIcon = (stock, threshold) => {
  if (stock <= threshold * 0.3) return 'CircleCloseFilled'
  if (stock <= threshold * 0.7) return 'Warning'
  return 'CircleCheck'
}

// 获取状态显示文本
const getStatusLabel = (status) => {
  if (!status || !statusOptions.value || !Array.isArray(statusOptions.value)) return '';
  const option = statusOptions.value.find(opt => opt && opt.value === status);
  return option ? option.label : '';
}

// 物料类型选项
const materialTypes = ref([
  { label: '蔬菜', value: 'vegetable', tagType: 'success' },
  { label: '肉类', value: 'meat', tagType: 'danger' },
  { label: '调味料', value: 'seasoning', tagType: 'warning' },
  { label: '主食', value: 'staple', tagType: 'info' }
])

// 状态选项
const statusOptions = ref([
  { label: '充足', value: 'sufficient', tagType: 'success' },
  { label: '预警', value: 'warning', tagType: 'warning' },
  { label: '不足', value: 'insufficient', tagType: 'danger' }
])

// 弹窗相关
const dialogVisible = ref(false)
const dialogType = ref('add')
const materialFormRef = ref(null)
const materialForm = ref({
  name: '',
  type: '',
  stock: 0,
  unit: '',
  threshold: 0
})

// 表单校验规则
const materialRules = {
  name: [{ required: true, message: '请输入物料名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择物料类型', trigger: 'change' }],
  stock: [{ required: true, message: '请输入库存数量', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
  threshold: [{ required: true, message: '请输入预警阈值', trigger: 'blur' }]
}

// 补货相关
const restockDialogVisible = ref(false)
const restockFormRef = ref(null)
const restockForm = ref({
  id: null,
  amount: 1,
  remark: '',
  date: new Date()
})

const restockRules = {
  amount: [
    { required: true, message: '请输入补货数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '补货数量必须大于0', trigger: 'blur' }
  ],
  date: [
    { required: true, message: '请选择补货日期', trigger: 'change' }
  ]
}

// 导入导出相关
const importDialogVisible = ref(false)
// 修正接口路径，与后端保持一致
const uploadUrl = ref('/admin/inventory/batch-import')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.value.token}`
}))
const uploadLoading = ref(false)
const selectedFile = ref(null)

// 获取库存列表
const fetchInventoryList = async () => {
  try {
    tableLoading.value = true;
    // searchActive 现在是计算属性，无需手动设置

    // 构建API查询参数
    const params = {
      page: currentPage.value,
      limit: pageSize.value,
      name: searchForm.value.name || undefined,
      category: searchForm.value.type || undefined, // 前端仍使用type，但API参数为category
      status: searchForm.value.status || undefined,
      restaurantId: searchForm.value.restaurantId || undefined
    };

    // 调用API获取数据
    const response = await inventoryAPI.getList(params);
    
    if (response && response.data && response.code === 200) {
      // 假设后端返回格式为 { code: 200, data: { items: [], total: 0 }, message: '' }
      inventoryList.value = response.data.items || response.data || [];
      total.value = response.data.total || 0;
      
      // 更新图表数据
      updateCharts();
      
      ElMessage.success('数据加载成功');
    } else {
      console.warn('API返回结果异常:', response);
      ElMessage.warning('数据加载异常');
      inventoryList.value = [];
      total.value = 0;
    }
  } catch (error) {
    console.error('获取库存列表失败:', error);
    ElMessage.error('获取库存列表失败，请检查网络连接');
    // 异常情况清空数据
    inventoryList.value = [];
    total.value = 0;
  } finally {
    tableLoading.value = false;
  }
};

// 处理搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchInventoryList()
}

// 重置搜索
const resetSearch = async () => {
  searchForm.value = {
    name: '',
    type: '',
    status: '',
    restaurantId: null
  }
  await nextTick()
  handleSearch()
}

// 获取餐厅列表
const fetchRestaurantList = async () => {
  try {
    const response = await inventoryAPI.getRestaurants();
    if (response && response.code === 200) {
      restaurantList.value = response.data || [];
    } else {
      console.warn('获取餐厅列表失败:', response);
      ElMessage.warning('获取餐厅列表失败');
    }
  } catch (error) {
    console.error('获取餐厅列表失败:', error);
    ElMessage.error('获取餐厅列表失败');
  }
}

// 处理餐厅变更
const handleRestaurantChange = () => {
  currentPage.value = 1;
  fetchInventoryList();
}

// 处理添加
const handleAdd = () => {
  dialogType.value = 'add'
  materialForm.value = {
    name: '',
    type: '',
    stock: 0,
    unit: '',
    threshold: 0
  }
  dialogVisible.value = true
}

// 处理编辑
const handleEdit = (row) => {
  dialogType.value = 'edit'
  materialForm.value = { ...row }
  dialogVisible.value = true
}

// 提交物料表单（本地实现）
const submitMaterialForm = async () => {
  if (!materialFormRef.value) return
  
  await materialFormRef.value.validate(async (valid) => {
    if (valid && validateMaterialForm(materialForm.value)) {
      try {
        submitLoading.value = true;
        
        if (dialogType.value === 'add') {
          // 使用API添加新物料
          await inventoryAPI.add(materialForm.value);
          ElMessage.success('添加成功')
        } else {
          // 使用API更新物料
          await inventoryAPI.update(materialForm.value.id, materialForm.value);
          ElMessage.success('更新成功')
        }
        
        dialogVisible.value = false
        fetchInventoryList()
      } catch (error) {
        console.error('提交物料表单失败:', error);
        ElMessage.error(dialogType.value === 'add' ? '添加失败' : '更新失败')
      } finally {
        submitLoading.value = false;
      }
    }
  })
}

// 处理补货
const handleRestock = (row) => {
  currentRestockItem.value = { ...row };
  restockForm.value = {
    id: row.id,
    amount: 1,
    remark: '',
    date: new Date()
  };
  restockDialogVisible.value = true;
};

// 提交补货表单（本地实现）
const submitRestockForm = async () => {
  if (!restockFormRef.value) return;

  await restockFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        restockLoading.value = true;
        
        // 调用API进行补货操作
        await inventoryAPI.restock(restockForm.value.id, {
          amount: restockForm.value.amount,
          remark: restockForm.value.remark,
          date: restockForm.value.date
        });
        
        ElMessage({
          type: 'success',
          message: `补货成功！${currentRestockItem.value.name}的库存已更新`,
          duration: 3000
        });
        
        restockDialogVisible.value = false;
        fetchInventoryList();
      } catch (error) {
        console.error('补货失败:', error);
        ElMessage.error('补货失败');
      } finally {
        restockLoading.value = false;
      }
    }
  });
};

// 处理删除（本地实现）
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除 ${row.name} 吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    
    // 调用API删除物料
    await inventoryAPI.delete(row.id);
    
    ElMessage.success('删除成功')
    fetchInventoryList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error);
      ElMessage.error('删除失败')
    }
  }
}

// 处理导入
const handleImport = () => {
  selectedFile.value = null;
  uploadLoading.value = false;
  importDialogVisible.value = true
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

// 处理文件选择
const handleFileChange = (file, fileList) => {
  selectedFile.value = file.raw
}

const handleUploadSuccess = async (response, file) => {
  try {
    ElMessage.success('导入成功');
    importDialogVisible.value = false;
    // 刷新列表数据
    await fetchInventoryList();
  } catch (error) {
    console.error('导入处理失败:', error);
    ElMessage.error('导入处理失败');
  }
}

const handleUploadError = (error) => {
  console.error('上传失败:', error);
  ElMessage.error('导入失败，请检查文件格式和内容');
}

// 手动上传处理
const handleManualUpload = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请选择要上传的文件');
    return;
  }
  
  if (!beforeUpload(selectedFile.value)) {
    return;
  }
  
  try {
    uploadLoading.value = true;
    const formData = new FormData();
    formData.append('file', selectedFile.value);
    
    const response = await inventoryAPI.batchImport(formData);
    
    if (response && response.code === 200) {
      ElMessage.success('批量导入成功');
      importDialogVisible.value = false;
      selectedFile.value = null;
      fetchInventoryList();
    } else {
      ElMessage.error(response?.message || '导入失败');
    }
  } catch (error) {
    console.error('批量导入失败:', error);
    ElMessage.error('批量导入失败: ' + (error.message || '未知错误'));
  } finally {
    uploadLoading.value = false;
  }
};

// 修改导出函数
const handleExport = () => {
  try {
    // 直接导出所有数据
    inventoryAPI.export({ all: true });
    ElMessage.success('导出全部数据请求已发送，请稍候');
  } catch (error) {
    console.error('导出请求失败:', error);
    ElMessage.error('导出失败');
  }
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1 // 切换每页显示数量时重置为第一页
  fetchInventoryList()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  window.scrollTo({ top: 0, behavior: 'smooth' }) // 添加平滑滚动
  fetchInventoryList()
}

// 修改表格中状态列的显示
const getStatusTagType = (status) => {
  if (!statusOptions) return '';
  const option = statusOptions.find(opt => opt.value === status)
  return option ? option.tagType : ''
}

// 修改表格中物料类型的显示
const getMaterialTagType = (type) => {
  if (!type || !materialTypes.value || !Array.isArray(materialTypes.value)) {
    return 'info'; // 默认返回info类型而不是空字符串
  }
  const material = materialTypes.value.find(item => item && item.value === type);
  return material && material.tagType ? material.tagType : 'info'; // 确保有默认值
}

// 获取物料标签文本
const getMaterialLabel = (type) => {
  if (!type || !materialTypes.value || !Array.isArray(materialTypes.value)) {
    return type || '未知类型'; // 返回原type值或默认文本
  }
  const material = materialTypes.value.find(item => item && item.value === type);
  return material && material.label ? material.label : (type || '未知类型'); // 确保有默认值
}

// 添加表单提交前的数据验证
const validateMaterialForm = (form) => {
  if (form.threshold < form.stock) {
    ElMessage.warning('预警阈值不能小于当前库存')
    return false
  }
  return true
}

// 统计数据
const inventoryStats = computed(() => {
  // 计算统计数据 - 基于真实的inventoryList数据
  const total = inventoryList.value.length;
  const lowStock = inventoryList.value.filter(item => 
    item.stock <= item.threshold * 0.3
  ).length;
  const warningStock = inventoryList.value.filter(item => 
    item.stock > item.threshold * 0.3 && item.stock <= item.threshold * 0.7
  ).length;
  const sufficientStock = inventoryList.value.filter(item => 
    item.stock > item.threshold * 0.7
  ).length;
  
  return [
    {
      title: '物料总数',
      value: total,
      change: '全部库存物料',
      type: 'info',
      icon: 'Goods'
    },
    {
      title: '库存充足',
      value: sufficientStock,
      change: total > 0 ? `占比 ${Math.round((sufficientStock / total) * 100)}%` : '暂无数据',
      type: 'success',
      icon: 'CircleCheck'
    },
    {
      title: '库存预警',
      value: warningStock,
      change: total > 0 ? `占比 ${Math.round((warningStock / total) * 100)}%` : '暂无数据',
      type: 'warning',
      icon: 'Warning'
    },
    {
      title: '库存不足',
      value: lowStock,
      change: total > 0 ? `占比 ${Math.round((lowStock / total) * 100)}%` : '暂无数据',
      type: 'danger',
      icon: 'CircleClose'
    }
  ];
});

// 获取进度条状态
const getProgressStatus = (stock, threshold) => {
  if (stock <= threshold * 0.3) return 'exception';
  if (stock <= threshold * 0.7) return 'warning';
  return 'success';
};

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString);
  return date.toLocaleDateString();
};

// 获取时间差
const getTimeAgo = (dateString) => {
  const date = new Date(dateString);
  const now = new Date();
  const diffMs = now - date;
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));
  
  if (diffDays === 0) {
    return '今天';
  } else if (diffDays === 1) {
    return '昨天';
  } else if (diffDays < 30) {
    return `${diffDays}天前`;
  } else if (diffDays < 365) {
    return `${Math.floor(diffDays / 30)}个月前`;
  } else {
    return `${Math.floor(diffDays / 365)}年前`;
  }
};

// 为缺失的功能添加临时实现
const currentRestockItem = ref(null);
const submitLoading = ref(false);
const restockLoading = ref(false);
const tableLoading = ref(false);
const loading = ref(false);
const viewHistory = (row) => {
  ElMessage.info(`查看 ${row.name} 的操作记录（功能开发中）`);
};
const viewDetails = (row) => {
  ElMessage.info(`查看 ${row.name} 的详细信息（功能开发中）`);
};
const downloadTemplate = async () => {
  try {
    ElMessage.info('正在准备下载模板...');
    
    // 调用API下载模板
    const response = await inventoryAPI.downloadTemplate();
    
    // 处理blob响应
    const blob = response.data || response;
    
    // 检查是否为有效的blob
    if (!(blob instanceof Blob)) {
      throw new Error('下载的文件格式不正确');
    }
    
    // 创建下载链接
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = '库存物料导入模板.xlsx';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
    
    ElMessage.success('模板下载成功');
  } catch (error) {
    console.error('下载模板失败:', error);
    ElMessage.error('下载模板失败: ' + (error.message || '未知错误'));
  }
};

// 图表相关变量和函数
const showCharts = ref(false);
const chartView = ref('pie');
const materialChartType = ref('count');
const statusChartRef = ref(null);
const typeChartRef = ref(null);
let statusChart = null;
let typeChart = null;

// 表格设置
const showTableSettings = ref(false);
const tableSettingsVisible = ref(false);
const tableSettings = ref({
  showBorder: true,
  stripe: true,
  showIndex: false,
  highlightCurrentRow: true,
  fixedHeader: true,
  emptyText: '暂无数据'
});

// 筛选后的总数
const filteredTotal = computed(() => {
  // 使用后端返回的总数，而不是当前页的数据长度
  return total.value || 0;
});

// 刷新数据
const refreshData = async () => {
  tableLoading.value = true;
  await new Promise(resolve => setTimeout(resolve, 600));
  fetchInventoryList();
  
  // 如果图表可见，也刷新图表
  if (showCharts.value) {
    await nextTick();
    initStatusChart();
    initTypeChart();
  }
  
  tableLoading.value = false;
  ElMessage.success('数据已刷新');
};

// 切换图表显示并添加动画效果
const toggleCharts = () => {
  showCharts.value = !showCharts.value;
  if (showCharts.value) {
    // 在图表显示后初始化
    nextTick(() => {
      initStatusChart();
      initTypeChart();
    });
  }
};

// 初始化库存状态图表
const initStatusChart = () => {
  if (statusChart) {
    statusChart.dispose();
  }
  
  statusChart = echarts.init(statusChartRef.value);
  
  // 计算各状态物料数量
  const statusData = calculateStatusData();
  
  let option;
  if (chartView.value === 'pie') {
    option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        data: statusData.map(item => item.name)
      },
      series: [
        {
          name: '库存状态',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: true,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: true,
            formatter: '{b}: {d}%'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: '16',
              fontWeight: 'bold'
            }
          },
          data: statusData
        }
      ]
    };
  } else {
    option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      xAxis: {
        type: 'category',
        data: statusData.map(item => item.name)
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          data: statusData.map(item => ({
            value: item.value,
            itemStyle: { color: item.itemStyle.color }
          })),
          type: 'bar'
        }
      ]
    };
  }
  
  statusChart.setOption(option);
  
  window.addEventListener('resize', () => {
    statusChart.resize();
  });
};

// 计算状态数据
const calculateStatusData = () => {
  const sufficient = inventoryList.value.filter(item => item.stock > item.threshold * 0.7).length;
  const warning = inventoryList.value.filter(item => 
    item.stock <= item.threshold * 0.7 && item.stock > item.threshold * 0.3
  ).length;
  const insufficient = inventoryList.value.filter(item => item.stock <= item.threshold * 0.3).length;
  
  return [
    { name: '库存充足', value: sufficient, itemStyle: { color: '#67C23A' } },
    { name: '库存预警', value: warning, itemStyle: { color: '#E6A23C' } },
    { name: '库存不足', value: insufficient, itemStyle: { color: '#F56C6C' } }
  ];
};

// 初始化物料类型图表
const initTypeChart = () => {
  if (typeChart) {
    typeChart.dispose();
  }
  
  typeChart = echarts.init(typeChartRef.value);
  
  // 计算各类型物料数据
  const typeData = calculateTypeData();
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      data: typeData.map(item => item.name)
    },
    series: [
      {
        name: '物料类型',
        type: 'pie',
        radius: '55%',
        center: ['40%', '50%'],
        data: typeData,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  };
  
  typeChart.setOption(option);
  
  window.addEventListener('resize', () => {
    typeChart.resize();
  });
};

// 计算类型数据
const calculateTypeData = () => {
  const typeMap = {};
  
  materialTypes.value.forEach(type => {
    typeMap[type.value] = {
      name: type.label,
      value: 0,
      stockValue: 0,
      itemStyle: { color: getTypeColor(type.tagType) }
    };
  });
  
  inventoryList.value.forEach(item => {
    if (typeMap[item.type]) {
      typeMap[item.type].value += 1;
      typeMap[item.type].stockValue += item.stock;
    }
  });
  
  return Object.values(typeMap).map(item => ({
    name: item.name,
    value: materialChartType.value === 'count' ? item.value : item.stockValue,
    itemStyle: item.itemStyle
  }));
};

// 获取类型颜色
const getTypeColor = (type) => {
  const colors = {
    success: '#67C23A',
    danger: '#F56C6C',
    warning: '#E6A23C',
    info: '#909399',
    primary: '#409EFF'
  };
  
  return colors[type] || colors.info;
};

// 监听图表视图变化
watch(chartView, () => {
  if (showCharts.value) {
    nextTick(() => {
      initStatusChart();
    });
  }
});

// 监听物料图表类型变化
watch(materialChartType, () => {
  if (showCharts.value) {
    nextTick(() => {
      initTypeChart();
    });
  }
});

// 批量操作相关变量已在上方声明

// 表格选中项变更处理
const handleSelectionChange = (selection) => {
  multipleSelection.value = selection;
  selectedRows.value = selection; // 同步更新selectedRows
};

// 处理统计卡片点击
const handleStatCardClick = (type) => {
  // 根据卡片类型设置对应的筛选条件
  resetSearch();
  
  if (type === 'success') {
    searchForm.value.status = 'sufficient';
  } else if (type === 'warning') {
    searchForm.value.status = 'warning';
  } else if (type === 'danger') {
    searchForm.value.status = 'insufficient';
  }
  
  handleSearch();
  if (!showCharts.value) {
    toggleCharts();
  }
};

// 批量操作
const handleBatchRestock = () => {
  ElMessageBox.confirm(
    `确定要对已选择的 ${multipleSelection.value.length} 个物料进行补货操作吗？`,
    '批量补货',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    ElMessage.info('批量补货功能正在开发中');
  }).catch(() => {});
};

const handleBatchUpdate = () => {
  ElMessageBox.confirm(
    `确定要对已选择的 ${multipleSelection.value.length} 个物料进行批量修改操作吗？`,
    '批量修改',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    ElMessage.info('批量修改功能正在开发中');
  }).catch(() => {});
};

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的物料');
    return;
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedRows.value.length} 个物料吗？此操作不可逆`,
      '批量删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    loading.value = true;
    
    // 获取选中项的ID列表
    const ids = selectedRows.value.map(row => row.id);
    
    // 调用API批量删除
    const { success, message } = await inventoryAPI.batchDelete(ids);
    
    if (success) {
      ElMessage.success('批量删除成功');
      // 刷新列表
      fetchInventoryList();
      // 清空选中项
      selectedRows.value = [];
    } else {
      ElMessage.error(message || '批量删除失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除出错:', error);
      ElMessage.error('批量删除失败');
    }
  } finally {
    loading.value = false;
  }
}

// 搜索激活状态已在上方声明为响应式变量

// 导出处理
const handleExportCommand = command => {
  try {
    // 根据命令选择不同的导出方式
    if (command === 'all') {
      // 导出所有数据
      inventoryAPI.export({ all: true });
      ElMessage.success('导出全部数据请求已发送，请稍候');
    } else if (command === 'selected') {
      // 导出选中数据
      if (selectedRows.value.length === 0) {
        ElMessage.warning('请先选择要导出的数据');
        return;
      }
      
      // 获取选中项的ID列表
      const ids = selectedRows.value.map(row => row.id);
      inventoryAPI.export({ ids });
      ElMessage.success('导出选中数据请求已发送，请稍候');
    } else if (command === 'filter') {
      // 导出筛选后的数据
      const params = { ...searchForm };
      inventoryAPI.export(params);
      ElMessage.success('导出筛选数据请求已发送，请稍候');
    }
  } catch (error) {
    console.error('导出请求失败:', error);
    ElMessage.error('导出失败');
  }
}

// 应用表格设置
const applyTableSettings = () => {
  // 在实际应用中，这里可以将设置保存到本地存储或后端
  showTableSettings.value = false;
  ElMessage.success('表格设置已应用');
  
  // 这里可以根据设置更新表格的属性
  // 例如可以使用动态CSS或者直接修改表格的props
  nextTick(() => {
    refreshData();
  });
}

// 初始化
onMounted(() => {
  Promise.all([
    fetchRestaurantList(),
    fetchInventoryList(),
    fetchMaterialTypes(),
    fetchStatusOptions()
  ]).catch(error => {
    console.error('初始化数据加载失败:', error);
    ElMessage.error('数据加载失败，请刷新页面重试');
  });
})

// 更新图表数据
const updateCharts = () => {
  if (showCharts.value) {
    nextTick(() => {
      if (statusChart) {
        initStatusChart();
      }
      if (typeChart) {
        initTypeChart();
      }
    });
  }
};

// 获取物料类型字典数据
const fetchMaterialTypes = async () => {
  try {
    const response = await inventoryAPI.getMaterialTypes();
    if (response && response.data && response.code === 200) {
      // 更新物料类型数据
      materialTypes.value = response.data;
      console.log('物料类型数据加载成功');
    } else {
      console.warn('获取物料类型数据异常，使用默认数据');
      // 保持默认数据不变
    }
  } catch (error) {
    console.error('获取物料类型失败:', error);
    // 保留默认数据，不做处理
    ElMessage.warning('物料类型数据加载失败，使用默认数据');
  }
};

// 获取库存状态字典数据
const fetchStatusOptions = async () => {
  try {
    const response = await inventoryAPI.getStatusOptions();
    if (response && response.data && response.code === 200) {
      // 更新状态选项数据
      statusOptions.value = response.data;
      console.log('库存状态数据加载成功');
    } else {
      console.warn('获取库存状态数据异常，使用默认数据');
      // 保持默认数据不变
    }
  } catch (error) {
    console.error('获取库存状态失败:', error);
    // 保留默认数据，不做处理
    ElMessage.warning('库存状态数据加载失败，使用默认数据');
  }
};
</script>

<style scoped>
.inventory-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 64px);
  overflow-x: hidden; /* 防止水平溢出 */
  width: 100%;
}

/* Page Header */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  background-color: #fff;
  padding: 20px 24px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  flex-wrap: wrap; /* 允许在较小的屏幕上换行 */
  gap: 16px; /* 添加间距，防止换行时元素紧贴 */
}

.page-title {
  font-size: 22px;
  color: #303133;
  margin: 0 0 8px 0;
  font-weight: 600;
  position: relative;
  padding-left: 16px;
}

.page-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 22px;
  background-color: #1890ff;
  border-radius: 2px;
}

.page-description {
  color: #606266;
  margin: 0;
  font-size: 14px;
}

.primary-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap; /* 允许按钮换行 */
}

.action-button {
  display: flex;
  align-items: center;
  gap: 6px;
}

.dropdown-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* Content Layout */
.content-wrapper {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 24px;
}

/* Sidebar */
.sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.sidebar-section {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  color: #303133;
}

.sidebar-form {
  padding: 20px;
}

.full-width {
  width: 100%;
}

.form-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
}

.search-btn {
  flex: 1;
}

/* Restaurant Option */
.restaurant-option {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.restaurant-name {
  font-weight: 500;
  color: #303133;
}

.restaurant-location {
  font-size: 12px;
  color: #909399;
}

/* Stats Pills */
.sidebar-stats {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.stat-pill {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-radius: 8px;
  background-color: #f5f7fa;
  cursor: pointer;
  transition: all 0.3s ease;
}

.stat-pill:hover {
  transform: translateX(5px);
}

.stat-pill.success {
  background-color: #f6ffed;
  border-left: 4px solid #52c41a;
}

.stat-pill.warning {
  background-color: #fffbe6;
  border-left: 4px solid #faad14;
}

.stat-pill.danger {
  background-color: #fff1f0;
  border-left: 4px solid #f5222d;
}

.stat-pill.info {
  background-color: #e6f7ff;
  border-left: 4px solid #1890ff;
}

.stat-icon {
  font-size: 24px;
  margin-right: 12px;
  color: #8c8c8c;
}

.stat-pill.success .stat-icon {
  color: #52c41a;
}

.stat-pill.warning .stat-icon {
  color: #faad14;
}

.stat-pill.danger .stat-icon {
  color: #f5222d;
}

.stat-pill.info .stat-icon {
  color: #1890ff;
}

.stat-info {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

/* Main Content */
.main-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
  max-width: 100%; /* 确保内容不会超出容器 */
  overflow-x: hidden; /* 防止水平溢出 */
}

/* Chart Section */
.chart-section {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  padding: 20px;
  animation: fadeIn 0.5s ease;
  width: 100%;
  overflow-x: auto; /* 允许图表区域在必要时滚动，而不影响整个页面 */
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #303133;
}

.chart-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-card {
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  border-radius: 8px;
  overflow: hidden;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.chart-container {
  height: 300px;
  min-width: 200px; /* 确保图表有最小宽度 */
}

/* Table Section */
.table-section {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  padding: 20px;
  max-width: 100%;
  overflow-x: auto; /* 允许表格区域在必要时滚动，而不影响整个页面 */
}

.section-header.with-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap; /* 允许在较小的屏幕上换行 */
  gap: 12px; /* 添加间距，防止换行时元素紧贴 */
}

.left-section {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap; /* 允许在较小的屏幕上换行 */
}

.filter-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap; /* 允许标签换行 */
}

.count-tag, .filter-tag {
  display: flex;
  align-items: center;
  gap: 4px;
}

.clear-icon {
  cursor: pointer;
  margin-left: 4px;
  transition: all 0.2s ease;
}

.clear-icon:hover {
  color: #f56c6c;
  transform: scale(1.2);
}

/* Batch Operations Panel */
.batch-operation-panel {
  background-color: #f5f7fa;
  padding: 12px 16px;
  border-radius: 8px;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  position: relative;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border-left: 4px solid #f56c6c;
  animation: slideDown 0.3s ease;
  flex-wrap: wrap; /* 允许在较小的屏幕上换行 */
  gap: 12px; /* 添加间距，防止换行时元素紧贴 */
}

.panel-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  flex-wrap: wrap; /* 允许在较小的屏幕上换行 */
  gap: 12px; /* 添加间距，防止换行时元素紧贴 */
}

.panel-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap; /* 允许在较小的屏幕上换行 */
}

.panel-icon {
  font-size: 24px;
  color: #f56c6c;
}

.panel-title {
  font-weight: 600;
  color: #303133;
}

.panel-subtitle {
  font-size: 12px;
  color: #606266;
}

.highlight {
  color: #f56c6c;
  font-weight: 600;
}

.panel-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap; /* 允许按钮换行 */
}

/* Table Styling */
.table-card {
  margin-top: 16px;
  border: none;
  box-shadow: none;
  overflow: hidden;
  width: 100%;
}

.inventory-table {
  border-radius: 8px;
  overflow: auto; /* 允许表格横向滚动 */
  width: 100%;
}

.material-info-cell {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.material-name {
  font-weight: 600;
  color: #303133;
}

.material-type-tag {
  align-self: flex-start;
}

.stock-status-cell {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
}

.status-badge.sufficient {
  background-color: #f6ffed;
  color: #52c41a;
}

.status-badge.warning {
  background-color: #fffbe6;
  color: #faad14;
}

.status-badge.insufficient {
  background-color: #fff1f0;
  color: #f56c6c;
}

.status-icon {
  font-size: 14px;
}

.progress-container {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-text {
  font-size: 12px;
  color: #606266;
  min-width: 36px;
  text-align: right;
}

.inventory-quantity {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.quantity-value {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.quantity-unit {
  font-size: 12px;
  color: #909399;
}

.threshold-info {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.update-time {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.time-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.time-value {
  font-size: 14px;
  color: #303133;
}

.time-ago {
  font-size: 12px;
  color: #909399;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap; /* 允许按钮换行 */
}

.action-btn {
  padding: 6px;
}

/* Pagination */
.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding: 16px;
  border-top: 1px solid #f0f0f0;
  overflow-x: auto; /* 允许分页组件横向滚动 */
  width: 100%;
}

/* Dialog Styling */
.material-dialog {
  border-radius: 8px;
}

.material-form {
  padding: 20px 0;
}

.form-row {
  display: flex;
  gap: 16px;
  margin-bottom: 18px;
  flex-wrap: wrap; /* 允许表单行换行 */
}

.half-width {
  flex: 1;
  min-width: 180px; /* 设置最小宽度，防止过窄 */
}

.form-tips {
  margin-top: 16px;
}

/* Restock Dialog */
.restock-dialog {
  border-radius: 8px;
}

.restock-content {
  padding: 0 20px;
}

.material-preview {
  background-color: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap; /* 允许换行 */
  gap: 8px;
}

.stock-overview {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  flex-wrap: wrap; /* 允许换行 */
  gap: 16px;
}

.stock-item {
  text-align: center;
  flex: 1;
  min-width: 120px; /* 设置最小宽度，防止过窄 */
}

.divider {
  width: 1px;
  background-color: #e8e8e8;
  margin: 0 16px;
  display: none; /* 在移动设备上隐藏分隔线 */
}

.item-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.item-value {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.primary-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.unit {
  font-size: 12px;
  color: #909399;
}

.stock-status {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.status-badge.large {
  padding: 6px 12px;
  font-size: 14px;
  justify-content: center;
}

.stock-progress {
  margin-top: 8px;
}

.amount-input {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap; /* 允许换行 */
}

.amount-number {
  flex: 1;
  min-width: 180px; /* 设置最小宽度，防止过窄 */
}

.unit-label {
  font-size: 14px;
  color: #606266;
  min-width: 30px;
}

.stock-projection {
  background-color: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
}

.projection-formula {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap; /* 允许换行 */
}

.formula-item {
  text-align: center;
  min-width: 80px; /* 设置最小宽度，防止过窄 */
}

.formula-value {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.formula-value.current {
  color: #909399;
}

.formula-value.added {
  color: #1890ff;
}

.formula-value.result {
  color: #52c41a;
}

.formula-label {
  font-size: 12px;
  color: #909399;
}

.formula-operator {
  color: #909399;
  display: flex;
  align-items: center;
  justify-content: center;
}

.projection-status {
  display: flex;
  justify-content: center;
}

.status-comparison {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap; /* 允许换行 */
  justify-content: center;
}

.status-item {
  text-align: center;
  min-width: 80px; /* 设置最小宽度，防止过窄 */
}

.status-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

/* Import Dialog */
.import-dialog {
  border-radius: 8px;
}

.import-dialog-content {
  padding: 20px 0;
}

.inventory-upload {
  width: 100%;
}

.upload-text {
  margin: 10px 0;
  font-size: 14px;
  color: #606266;
}

.upload-text em {
  color: #1890ff;
  font-style: normal;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.import-guidelines {
  margin-top: 24px;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.guidelines-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 16px 0;
  color: #303133;
}

.guidelines-steps {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.guideline-step {
  display: flex;
  align-items: center;
  gap: 12px;
}

.step-number {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background-color: #1890ff;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
}

.step-text {
  font-size: 14px;
  color: #606266;
}

.template-button {
  width: 100%;
}

/* Settings Dialog */
.settings-dialog {
  border-radius: 8px;
}

.settings-form {
  padding: 20px 0;
}

.setting-label {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* Animations */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Responsive Adjustments */
@media (max-width: 1200px) {
  .content-wrapper {
    grid-template-columns: 250px 1fr;
  }
  
  .chart-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 992px) {
  .content-wrapper {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    margin-bottom: 24px;
  }
  
  .chart-grid {
    grid-template-columns: 1fr;
  }
  
  .divider {
    display: none;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .header-actions {
    width: 100%;
  }
  
  .panel-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .panel-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .stock-overview {
    flex-direction: column;
    align-items: center;
  }
  
  .stock-item {
    width: 100%;
  }
  
  .projection-formula {
    flex-direction: column;
    align-items: center;
  }
  
  .formula-operator {
    transform: rotate(90deg);
    margin: 8px 0;
  }
  
  .action-buttons {
    justify-content: flex-start;
  }
  
  .inventory-table {
    width: 100%;
    overflow-x: auto;
  }
  
  .inventory-table .el-table {
    width: 100%;
    min-width: 800px; /* 确保在小屏幕上表格内容不会被压缩 */
  }
  
  .pagination-container {
    justify-content: center;
    flex-wrap: wrap;
  }
}

@media (max-width: 576px) {
  .form-row {
    flex-direction: column;
    gap: 0;
  }
  
  .export-dropdown {
    width: 100%;
  }
  
  .action-button, .el-button-group .el-button {
    width: 100%;
  }
  
  .primary-actions {
    width: 100%;
    flex-direction: column;
  }
  
  .pagination-container .el-pagination {
    flex-wrap: wrap;
    justify-content: center;
  }
}
</style> 