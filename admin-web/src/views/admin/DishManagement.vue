<template>
  <div class="dish-management">
    <!-- 现代化顶部工具栏 -->
    <div class="modern-header">
      <div class="header-left">
        <h2>菜品管理</h2>
        <div class="quick-stats">
          <span class="stat-item">
            <span class="stat-value">{{ totalDishCount }}</span>
            <span class="stat-text">总计</span>
          </span>
          <span class="stat-divider">|</span>
          <span class="stat-item">
            <span class="stat-value">{{ activeDishCount }}</span>
            <span class="stat-text">上架</span>
          </span>
          <span class="stat-divider">|</span>
          <span class="stat-item">
            <span class="stat-value">¥{{ averagePrice }}</span>
            <span class="stat-text">均价</span>
          </span>
          <span class="stat-divider">|</span>
          <span class="stat-item">
            <span class="stat-value">{{ categoryCount }}</span>
            <span class="stat-text">分类</span>
          </span>
        </div>
      </div>
      
      <div class="header-actions">
        <el-input
          v-model="globalSearchQuery"
          placeholder="搜索菜品名称、类别..."
          clearable
          class="modern-search"
          size="large">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        
        <el-button type="info" @click="showImportDialog" size="large">
          <el-icon><Upload /></el-icon>
          导入
        </el-button>
        
        <el-button type="info" @click="exportAllDishes" size="large">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
        
        <el-button type="warning" @click="showCategoryManager = true" size="large">
          <el-icon><Collection /></el-icon>
          类别管理
        </el-button>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 侧边筛选面板 -->
      <div class="sidebar-filters" :class="{ 'collapsed': sidebarCollapsed }">
        <div class="sidebar-header">
          <h4>筛选条件</h4>
          <el-button 
            type="text" 
            @click="sidebarCollapsed = !sidebarCollapsed"
            class="collapse-btn">
            <el-icon><ArrowLeft v-if="!sidebarCollapsed" /><ArrowRight v-else /></el-icon>
            </el-button>
          </div>
          
        <div class="filter-groups" v-if="!sidebarCollapsed">
          <div class="filter-group">
            <label>菜品类别</label>
            <el-select 
              v-model="categoryFilter" 
              placeholder="选择类别" 
              clearable>
              <el-option label="全部类别" value=""></el-option>
              <el-option
                v-for="category in categories"
                :key="category"
                :label="category"
                :value="category">
              </el-option>
            </el-select>
          </div>

          <div class="filter-group">
            <label>上架状态</label>
            <el-select 
              v-model="statusFilter" 
              placeholder="选择状态" 
              clearable>
              <el-option label="全部状态" value=""></el-option>
              <el-option label="已上架" :value="1"></el-option>
              <el-option label="已下架" :value="0"></el-option>
            </el-select>
          </div>

          <div class="filter-group">
            <label>价格区间</label>
            <el-select 
              v-model="priceRangeFilter" 
              placeholder="选择价格" 
              clearable>
              <el-option label="全部价格" value=""></el-option>
              <el-option label="10元以下" value="0-10"></el-option>
              <el-option label="10-20元" value="10-20"></el-option>
              <el-option label="20-30元" value="20-30"></el-option>
              <el-option label="30元以上" value="30-999"></el-option>
            </el-select>
          </div>

          <div class="filter-actions">
            <el-button @click="resetFilters" type="info" plain size="small">
              <el-icon><RefreshRight /></el-icon>
              重置
            </el-button>
          </div>

          <!-- 导入导出区域 -->
          <div class="import-export-actions">
            <div class="action-title">数据管理</div>
            <el-button 
              type="success" 
              @click="showImportDialog" 
              size="small"
              block>
              <el-icon><Upload /></el-icon>
              导入菜品
            </el-button>
            <el-button 
              type="primary" 
              @click="exportDishes" 
              size="small"
              block>
              <el-icon><Download /></el-icon>
              导出菜品
            </el-button>
          </div>
          
          <!-- 快速操作区域 -->
          <div class="quick-actions" v-if="selectedDishes.length">
            <div class="selection-info">
              已选择 <strong>{{ selectedDishes.length }}</strong> 项
            </div>
            <el-button 
              type="warning" 
              @click="showQuickAssignDialog"
              size="small"
              block>
              <el-icon><Operation /></el-icon>
              批量分配
            </el-button>
            <el-button 
              type="danger" 
              @click="batchDelete" 
              size="small"
              block>
              <el-icon><Delete /></el-icon>
              批量删除
            </el-button>
          </div>
        </div>
      </div>

      <!-- 内容区域 -->
      <div class="content-area">
        <!-- 内容头部工具栏 -->
        <div class="content-toolbar">
          <div class="toolbar-left">
            <span class="result-count">找到 {{ filteredDishes.length }} 道菜品</span>
            
            <div class="view-switcher">
              <el-button-group size="small">
            <el-button 
                  :type="viewMode === 'grid' ? 'primary' : 'default'"
                  @click="viewMode = 'grid'">
                  <el-icon><Grid /></el-icon>
            </el-button>
                <el-button 
                  :type="viewMode === 'table' ? 'primary' : 'default'"
                  @click="viewMode = 'table'">
                  <el-icon><List /></el-icon>
                </el-button>
              </el-button-group>
          </div>
        </div>

          <div class="toolbar-right">
            <el-select v-model="sortBy" placeholder="排序" size="small" style="width: 140px">
              <el-option label="创建时间" value="created_at"></el-option>
              <el-option label="价格升序" value="price_asc"></el-option>
              <el-option label="价格降序" value="price_desc"></el-option>
              <el-option label="名称A-Z" value="name_asc"></el-option>
            </el-select>
                </div>
                </div>

        <!-- 菜品展示区域 -->
        <div class="dishes-container" v-loading="loading">
          <!-- 卡片视图 -->
          <div v-if="viewMode === 'grid'" class="modern-dishes-grid">
            <div 
              v-for="dish in paginatedDishes" 
              :key="dish.id"
              class="modern-dish-card"
              :class="{ 'selected': selectedDishes.includes(dish) }">
              
              <!-- 选择框 -->
              <div class="card-checkbox">
                <el-checkbox 
                  :model-value="selectedDishes.includes(dish)"
                  @change="toggleDishSelection(dish, $event)">
                </el-checkbox>
                </div>

              <!-- 菜品图片 -->
              <div class="dish-image-container">
                <el-image 
                  :src="dish.imageUrl" 
                  class="dish-image"
                  :preview-src-list="[dish.imageUrl]"
                  fit="cover">
                  <template #error>
                    <div class="image-error">
                      <el-icon><Picture /></el-icon>
                </div>
                  </template>
                </el-image>
                
                <!-- 状态标签 -->
                <div class="status-badge">
                  <el-tag 
                    :type="dish.status === '1' ? 'success' : 'info'"
                    size="small"
                    effect="light">
                    {{ dish.status === '1' ? '上架' : '下架' }}
                  </el-tag>
                </div>
                </div>

              <!-- 菜品信息 -->
              <div class="dish-info">
                <h4 class="dish-name" :title="dish.name">{{ dish.name }}</h4>
                <p class="dish-description" :title="dish.description">{{ dish.description || '暂无描述' }}</p>
                
                <div class="dish-meta">
                  <el-tag :type="getCategoryType(dish.category)" size="small" class="category-tag">
                    {{ dish.category }}
                  </el-tag>
                  <span class="dish-price">¥{{ dish.price }}</span>
                </div>

                <!-- 快速操作 -->
                <div class="card-actions">
                  <el-button type="primary" link @click="editDish(dish)" size="small">
                    编辑
                  </el-button>
                  <el-button type="success" link @click="quickAssignSingle(dish)" size="small">
                    分配
                  </el-button>
                  <el-button type="warning" link @click="duplicateDish(dish)" size="small">
                    复制
                  </el-button>
                  <el-button type="danger" link @click="deleteDish(dish.id)" size="small">
                    删除
                  </el-button>
                </div>

                <!-- 状态开关 -->
                <div class="status-switch">
                  <el-switch
                    :model-value="dish.status"
                    :active-value="'1'"
                    :inactive-value="'0'"
                    @change="handleStatusChange(dish, $event)"
                    size="small">
                  </el-switch>
                </div>
              </div>
            </div>
        </div>

          <!-- 列表视图 -->
          <div v-else class="modern-dishes-table">
          <el-table 
            :data="paginatedDishes"
            @selection-change="handleSelectionChange"
              style="width: 100%">
            <el-table-column type="selection" width="55"></el-table-column>
              
              <el-table-column prop="name" label="菜品信息" min-width="250">
              <template #default="{ row }">
                  <div class="table-dish-info">
                  <el-image 
                      :src="row.imageUrl" 
                      :preview-src-list="[row.imageUrl]"
                      class="table-dish-image">
                    <template #error>
                        <div class="table-image-placeholder">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
                    <div class="table-dish-details">
                      <h5 :title="row.name">{{ row.name }}</h5>
                      <p :title="row.description">{{ row.description || '暂无描述' }}</p>
                  </div>
                </div>
              </template>
            </el-table-column>
              
            <el-table-column prop="category" label="类别" width="120">
              <template #default="{ row }">
                <el-tag :type="getCategoryType(row.category)" size="small">
                  {{ row.category }}
                </el-tag>
              </template>
            </el-table-column>
              
            <el-table-column prop="price" label="价格" width="120">
              <template #default="{ row }">
                <span class="price">¥{{ row.price }}</span>
              </template>
            </el-table-column>
              
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-switch
                  :model-value="row.status"
                    :active-value="'1'"
                    :inactive-value="'0'"
                    @change="handleStatusChange(row, $event)"
                    size="small">
                </el-switch>
              </template>
            </el-table-column>
              
            <el-table-column label="操作" width="250" fixed="right">
              <template #default="{ row }">
                  <div class="table-actions">
                    <el-button type="primary" link @click="editDish(row)" size="small">编辑</el-button>
                    <el-button type="success" link @click="quickAssignSingle(row)" size="small">分配</el-button>
                    <el-button type="warning" link @click="duplicateDish(row)" size="small">复制</el-button>
                    <el-button type="danger" link @click="deleteDish(row.id)" size="small">删除</el-button>
                  </div>
              </template>
            </el-table-column>
          </el-table>
          </div>

          <!-- 分页 -->
          <div class="modern-pagination">
            <el-pagination
              :current-page="currentPage"
              :page-size="pageSize"
              :page-sizes="[12, 24, 48, 96]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange">
            </el-pagination>
          </div>
        </div>
      </div>
    </div>

    <!-- 浮动操作按钮 -->
    <div class="floating-actions">
      <el-button 
        type="primary" 
        size="large"
        circle
        @click="showAddDishDialog"
        class="fab-primary">
        <el-icon><Plus /></el-icon>
      </el-button>
    </div>

    <!-- 对话框保持不变 -->
    <!-- 快速分配对话框 -->
    <el-dialog
      v-model="quickAssignVisible"
      title="快速分配到窗口"
      width="60%">
      <div class="quick-assign-content">
        <div class="assign-dish-info" v-if="selectedDishForAssign">
          <el-image 
            :src="selectedDishForAssign.imageUrl" 
            class="assign-dish-image">
            <template #error>
              <div class="image-placeholder">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
          <div class="assign-dish-details">
            <h4>{{ selectedDishForAssign.name }}</h4>
            <p>{{ selectedDishForAssign.description }}</p>
            <el-tag :type="getCategoryType(selectedDishForAssign.category)" size="small">
              {{ selectedDishForAssign.category }}
            </el-tag>
          </div>
        </div>
        
        <div class="assign-dishes-info" v-else>
          <h4>批量分配 {{ selectedDishes.length }} 道菜品</h4>
          <div class="batch-dishes-preview">
            <el-tag 
              v-for="dish in selectedDishes" 
              :key="dish.id"
              :type="getCategoryType(dish.category)"
              class="dish-tag">
              {{ dish.name }}
            </el-tag>
          </div>
        </div>
        
        <div class="assign-windows">
          <h5>选择要分配的窗口：</h5>
          <el-checkbox-group v-model="selectedWindowsForAssign">
            <div class="windows-grid">
              <el-checkbox 
                v-for="window in allWindows" 
                :key="window.id"
                :label="window.id"
                class="window-checkbox">
                <div class="window-info">
                  <strong>{{ window.name }}</strong>
                  <span>{{ getWindowLocation(window) }}</span>
                </div>
              </el-checkbox>
            </div>
          </el-checkbox-group>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="quickAssignVisible = false">取消</el-button>
        <el-button type="primary" @click="executeQuickAssign" :loading="loading">
          确认分配
        </el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑菜品对话框 -->
    <el-dialog
      v-model="dishDialogVisible"
      :title="dialogType === 'add' ? '新增菜品' : '编辑菜品'"
      width="60%"
      @close="resetDishForm">
      <el-form 
        :model="dishForm" 
        :rules="rules" 
        ref="dishFormRef"
        label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="菜品名称" prop="name">
              <el-input v-model="dishForm.name" placeholder="请输入菜品名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜品类别" prop="category">
              <el-select v-model="dishForm.category" placeholder="请选择类别">
                <el-option
                  v-for="category in categories"
                  :key="category"
                  :label="category"
                  :value="category">
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number 
                v-model="dishForm.price" 
                :min="0" 
                :precision="2"
                placeholder="请输入价格">
              </el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="dishForm.status">
                <el-radio :value="1">上架</el-radio>
                <el-radio :value="0">下架</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="菜品图片">
          <el-upload
            class="dish-uploader"
            :action="uploadUrl"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :data="uploadData"
            name="file">
            <img v-if="dishForm.imageUrl" :src="dishForm.imageUrl" class="uploaded-image">
            <div v-else class="uploader-placeholder">
              <el-icon class="uploader-icon"><Plus /></el-icon>
              <div>点击上传图片</div>
            </div>
          </el-upload>
          <div class="upload-tip">
            支持 JPG、PNG、GIF 格式，文件大小不超过 10MB
          </div>
        </el-form-item>

        <el-form-item label="菜品描述">
          <el-input
            v-model="dishForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入菜品描述">
          </el-input>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dishDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveDish" :loading="loading">
            {{ dialogType === 'add' ? '添加' : '保存' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 导入菜品对话框 -->
    <el-dialog v-model="importDialogVisible" title="导入菜品" width="70%">
      <div class="import-area">
        <el-alert
          title="导入说明"
          description="支持Excel文件导入和JSON数据导入。推荐使用Excel格式，更方便数据整理。"
          type="info"
          :closable="false">
        </el-alert>
        
        <el-tabs v-model="importMethod" class="import-tabs">
          <el-tab-pane label="Excel文件" name="excel">
            <div class="excel-import-area">
              <div class="template-download">
                <el-button type="primary" @click="downloadTemplate" size="small">
                  <el-icon><Download /></el-icon>
                  下载Excel模板
                </el-button>
                <span class="template-tip">请先下载模板，按格式填写数据后上传</span>
              </div>
              
              <el-upload
                class="import-uploader"
                drag
                action=""
                :auto-upload="false"
                :on-change="handleExcelFileChange"
                accept=".xlsx,.xls">
                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                <div class="el-upload__text">
                  将Excel文件拖到此处，或<em>点击上传</em>
                </div>
                <template #tip>
                  <div class="el-upload__tip">
                    支持 .xlsx 和 .xls 格式，文件大小不超过10MB
                  </div>
                </template>
              </el-upload>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="JSON数据" name="json">
            <el-upload
              class="import-uploader"
              drag
              action=""
              :auto-upload="false"
              :on-change="handleJsonFileChange"
              accept=".json,.txt">
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">
                将JSON文件拖到此处，或<em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  只能上传 JSON 格式文件
                </div>
              </template>
            </el-upload>
          </el-tab-pane>
          
          <el-tab-pane label="文本输入" name="text">
          <el-input 
              v-model="importTextData"
            type="textarea"
              :rows="10"
              placeholder="请粘贴菜品数据 JSON 格式，例如：
[
  {
    &quot;name&quot;: &quot;宫保鸡丁&quot;,
    &quot;category&quot;: &quot;大荤&quot;,
    &quot;price&quot;: 12.5,
    &quot;description&quot;: &quot;经典川菜&quot;,
    &quot;imageUrl&quot;: &quot;http://example.com/image.jpg&quot;
  }
]">
          </el-input>
          </el-tab-pane>
        </el-tabs>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="importDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="executeImport" :loading="importLoading">
            开始导入
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 批量分配对话框 -->
    <el-dialog v-model="assignDialogVisible" title="批量分配菜品" width="50%">
      <div class="assign-info">
        <p>将要分配 <strong>{{ selectedDishes.length }}</strong> 个菜品到指定窗口</p>
        <div class="selected-dishes-preview">
          <el-tag
            v-for="dish in selectedDishes.slice(0, 3)"
            :key="dish.id"
            size="small"
            style="margin-right: 8px;">
            {{ dish.name }}
          </el-tag>
          <span v-if="selectedDishes.length > 3">等{{ selectedDishes.length }}个菜品</span>
          </div>
      </div>
      
      <el-form :model="assignForm" label-width="100px">
        <el-form-item label="目标窗口" required>
          <el-select v-model="assignForm.windowId" placeholder="请选择目标窗口">
            <el-option
              v-for="window in availableWindows"
              :key="window.id"
              :label="`${window.name} (${window.restaurantName})`"
              :value="window.id">
            </el-option>
          </el-select>
              </el-form-item>
            </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="assignDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="executeAssign" :loading="assignLoading">
            确认分配
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 类别管理对话框 -->
    <el-dialog v-model="showCategoryManager" title="菜品类别管理" width="70%">
      <div class="category-manager">
        <div class="manager-header">
          <h4>当前类别列表</h4>
          <el-button type="primary" @click="showAddCategoryDialog">
            <el-icon><Plus /></el-icon>
            新增类别
          </el-button>
        </div>

        <div class="category-list">
          <div 
            v-for="(category, index) in categories" 
            :key="category"
            class="category-item">
            <div class="category-info">
              <div class="category-visual">
                <el-icon class="category-icon" :style="{ color: getCategoryTypeColor(category) }">
                  <Bowl v-if="getCategoryIcon(category) === 'Bowl'" />
                  <Apple v-else-if="getCategoryIcon(category) === 'Apple'" />
                  <CoffeeCup v-else-if="getCategoryIcon(category) === 'CoffeeCup'" />
                  <Orange v-else-if="getCategoryIcon(category) === 'Orange'" />
                  <Star v-else-if="getCategoryIcon(category) === 'Star'" />
                  <Picture v-else />
                </el-icon>
                <span class="category-name">{{ category }}</span>
              </div>
              <div class="category-stats">
                <el-tag size="small" type="info">
                  {{ getCategoryDishCount(category) }} 道菜品
                </el-tag>
              </div>
            </div>
            <div class="category-actions">
              <el-button type="primary" link @click="editCategory(category, index)">
                编辑
              </el-button>
              <el-button type="danger" link @click="deleteCategory(category, index)">
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showCategoryManager = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑类别对话框 -->
    <el-dialog
      v-model="categoryDialogVisible"
      :title="categoryDialogType === 'add' ? '新增类别' : '编辑类别'"
      width="50%"
      @close="resetCategoryForm">
      <el-form :model="categoryForm" label-width="120px">
        <el-form-item label="类别名称" required>
          <el-input v-model="categoryForm.name" placeholder="请输入类别名称"></el-input>
        </el-form-item>
        
        <el-form-item label="图标">
          <el-select v-model="categoryForm.icon" placeholder="选择图标">
            <el-option 
              v-for="(label, icon) in categoryIcons" 
              :key="icon"
              :label="label"
              :value="icon">
              <div style="display: flex; align-items: center; gap: 8px;">
                <el-icon>
                  <Bowl v-if="icon === 'Bowl'" />
                  <Apple v-else-if="icon === 'Apple'" />
                  <CoffeeCup v-else-if="icon === 'CoffeeCup'" />
                  <Orange v-else-if="icon === 'Orange'" />
                  <Star v-else-if="icon === 'Star'" />
                  <Picture v-else />
                </el-icon>
                <span>{{ label }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="颜色">
          <el-color-picker v-model="categoryForm.color" :predefine="categoryColors"></el-color-picker>
        </el-form-item>
        
        <el-form-item label="描述">
          <el-input 
            v-model="categoryForm.description"
            type="textarea"
            :rows="2"
            placeholder="请输入类别描述">
          </el-input>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">
          {{ categoryDialogType === 'add' ? '添加' : '保存' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Search, Picture, Upload, Bowl, Check, Money, Grid, List,
  Delete, Download, RefreshRight, Operation, ArrowLeft, ArrowRight, UploadFilled, Collection, Apple, CoffeeCup, Orange, Star
} from '@element-plus/icons-vue'
import { dishAPI } from '@/api/dish'

export default {
  name: 'DishManagement',
  components: {
    Plus, Search, Picture, Upload, Bowl, Check, Money, Grid, List,
    Delete, Download, RefreshRight, Operation, ArrowLeft, ArrowRight, UploadFilled, Collection, Apple, CoffeeCup, Orange, Star
  },
  setup() {
    // 基础响应式数据
    const globalSearchQuery = ref('')
    const categoryFilter = ref('')
    const statusFilter = ref('')
    const priceRangeFilter = ref('')
    const currentPage = ref(1)
    const pageSize = ref(12)
    const loading = ref(false)
    const viewMode = ref('grid')
    const sortBy = ref('created_at')
    const sidebarCollapsed = ref(false)
    
    // 对话框控制
    const dishDialogVisible = ref(false)
    const quickAssignVisible = ref(false)
    const importDialogVisible = ref(false)
    const assignDialogVisible = ref(false)
    const showCategoryManager = ref(false)
    const categoryDialogVisible = ref(false)
    const dialogType = ref('add')

    // 导入相关数据
    const importLoading = ref(false)
    const importMethod = ref('excel')
    const importTextData = ref('')
    const importFileData = ref(null)
    const excelFileData = ref(null)
    
    // 分配相关数据
    const assignLoading = ref(false)
    const assignForm = reactive({
      windowId: null
    })
    
    // 类别管理相关数据
    const categoryForm = reactive({
      name: '',
      icon: 'Bowl',
      color: '#409eff',
      description: ''
    })
    
    const categoryDialogType = ref('add')
    const editingCategoryIndex = ref(-1)
    
    // 数据集合
    const allDishes = ref([])
    const allWindows = ref([])
    const selectedDishes = ref([])
    const selectedWindowsForAssign = ref([])
    const selectedDishForAssign = ref(null)

    // 表单数据
    const dishForm = reactive({
      name: '',
      category: '',
      price: 0,
      imageUrl: '',
      description: '',
      status: '1', // 改为字符串格式以匹配开关组件
      categoryId: null,
      windowId: 1, // 设置默认窗口ID
      restaurantId: 1 // 设置默认餐厅ID
    })

    // 表单验证规则
    const rules = {
      name: [
        { required: true, message: '请输入菜品名称', trigger: 'blur' },
        { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
      ],
      category: [
        { required: true, message: '请选择菜品类别', trigger: 'change' }
      ],
      price: [
        { required: true, message: '请输入价格', trigger: 'blur' }
      ]
    }

    // 菜品类别配置（支持动态修改）
    const categories = ref([
      '主食', '大荤', '小荤', '素菜', 
      '汤品', '特色炒菜', '面食',
      '饮品', '水果', '小吃'
    ])

    // 从本地存储加载自定义类别
    const loadCategories = () => {
      // 初始化默认类别
      const defaultCategories = [
        '主食', '大荤', '小荤', '素菜', 
        '汤品', '特色炒菜', '面食',
        '饮品', '水果', '小吃'
      ]
      
      try {
        const saved = localStorage.getItem('dish-categories')
        if (saved) {
          const parsed = JSON.parse(saved)
          if (Array.isArray(parsed) && parsed.length > 0) {
            // 验证每个元素都是字符串
            const validCategories = parsed.filter(item => typeof item === 'string' && item.trim().length > 0)
            if (validCategories.length > 0) {
              categories.value = validCategories
              console.log('成功加载自定义类别:', validCategories)
              return
            }
          }
        }
      } catch (error) {
        console.warn('加载自定义类别失败:', error)
      }
      
      // 使用默认值
      categories.value = [...defaultCategories]
      console.log('使用默认类别:', categories.value)
    }

    // 计算属性
    const totalDishCount = computed(() => Array.isArray(allDishes.value) ? allDishes.value.length : 0)
    const activeDishCount = computed(() => 
      Array.isArray(allDishes.value) ? allDishes.value.filter(d => d.status === '1').length : 0
    )
    const averagePrice = computed(() => {
      if (!Array.isArray(allDishes.value) || !allDishes.value.length) return '0.00'
      const total = allDishes.value.reduce((sum, dish) => sum + dish.price, 0)
      return (total / allDishes.value.length).toFixed(2)
    })
    const categoryCount = computed(() => 
      Array.isArray(allDishes.value) ? new Set(allDishes.value.map(dish => dish.category)).size : 0
    )

    // 筛选后的菜品数据
    const filteredDishes = computed(() => {
      if (!Array.isArray(allDishes.value)) return []
      
      let filtered = [...allDishes.value]
      
      if (globalSearchQuery.value) {
        filtered = filtered.filter(dish => 
          dish.name.toLowerCase().includes(globalSearchQuery.value.toLowerCase()) ||
          dish.category.includes(globalSearchQuery.value)
        )
      }
      
      if (categoryFilter.value) {
        filtered = filtered.filter(dish => dish.category === categoryFilter.value)
      }
      
      if (statusFilter.value !== '') {
        filtered = filtered.filter(dish => dish.status === String(statusFilter.value))
      }
      
      if (priceRangeFilter.value) {
        const [min, max] = priceRangeFilter.value.split('-').map(Number)
        filtered = filtered.filter(dish => dish.price >= min && dish.price < max)
      }

      // 排序
      if (sortBy.value === 'price_asc') {
        filtered.sort((a, b) => a.price - b.price)
      } else if (sortBy.value === 'price_desc') {
        filtered.sort((a, b) => b.price - a.price)
      } else if (sortBy.value === 'name_asc') {
        filtered.sort((a, b) => a.name.localeCompare(b.name))
      }
      
      return filtered
    })

    const paginatedDishes = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredDishes.value.slice(start, end)
    })

    const total = computed(() => filteredDishes.value.length)

    // 可用窗口列表
    const availableWindows = computed(() => {
      // 模拟窗口数据，实际项目中应该从API获取
      return [
        { id: 1, name: '第1窗口', restaurantName: '第1餐厅' },
        { id: 2, name: '第2窗口', restaurantName: '第1餐厅' },
        { id: 3, name: '第3窗口', restaurantName: '第1餐厅' }
      ]
    })

    // 菜品操作方法
    const showAddDishDialog = () => {
      dialogType.value = 'add'
      resetDishForm()
      dishDialogVisible.value = true
    }

    const editDish = (dish) => {
      dialogType.value = 'edit'
      Object.assign(dishForm, dish)
      dishDialogVisible.value = true
    }

    const duplicateDish = (dish) => {
      dialogType.value = 'add'
      Object.assign(dishForm, {
        ...dish,
        id: undefined,
        name: `${dish.name} - 副本`
      })
      dishDialogVisible.value = true
    }

    const resetDishForm = () => {
      Object.assign(dishForm, {
        name: '',
        category: '',
        price: 0,
        imageUrl: '',
        description: '',
        status: '1',
        categoryId: null,
        windowId: 1,
        restaurantId: 1
      })
    }

    const saveDish = async () => {
      loading.value = true
      try {
        // 添加调试日志
        console.log('保存菜品数据:', dishForm)
        console.log('图片URL:', dishForm.imageUrl)
        
        if (dialogType.value === 'add') {
          const response = await dishAPI.add(dishForm)
          if (response.code === 200) {
          ElMessage.success('添加成功')
          }
        } else {
          const response = await dishAPI.update(dishForm.id, dishForm)
          if (response.code === 200) {
          ElMessage.success('更新成功')
        }
        }
        await fetchAllDishes()
        dishDialogVisible.value = false
      } catch (error) {
        console.error('操作失败:', error)
        ElMessage.error('操作失败: ' + (error.message || '未知错误'))
      } finally {
        loading.value = false
      }
    }

    const deleteDish = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除这个菜品吗？此操作不可逆', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await dishAPI.delete(id)
        if (response.code === 200) {
        ElMessage.success('删除成功')
          await fetchAllDishes()
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          ElMessage.error('删除失败: ' + (error.message || '未知错误'))
        }
      }
    }

    const handleStatusChange = async (dish, status) => {
      try {
        const response = await dishAPI.updateStatus(dish.id, status)
        if (response.code === 200) {
        dish.status = status
          ElMessage.success(`${dish.name} 状态已更新为 ${status === '1' ? '上架' : '下架'}`)
        }
      } catch (error) {
        console.error('状态更新失败:', error)
        ElMessage.error('状态更新失败')
        dish.status = status === '1' ? '0' : '1'
      }
    }

    // 选择相关方法
    const toggleDishSelection = (dish, selected) => {
      if (selected) {
        selectedDishes.value.push(dish)
      } else {
        const index = selectedDishes.value.findIndex(d => d.id === dish.id)
        if (index > -1) {
          selectedDishes.value.splice(index, 1)
        }
      }
    }

    const handleSelectionChange = (selection) => {
      selectedDishes.value = selection
    }

    // 快速分配方法
    const quickAssignSingle = (dish) => {
      selectedDishForAssign.value = dish
      selectedWindowsForAssign.value = []
      quickAssignVisible.value = true
    }

    const executeQuickAssign = async () => {
      if (!selectedWindowsForAssign.value.length) {
        ElMessage.warning('请选择至少一个窗口')
        return
      }

        loading.value = true
      try {
        const dishesToAssign = selectedDishForAssign.value ? [selectedDishForAssign.value] : selectedDishes.value
        
        for (const windowId of selectedWindowsForAssign.value) {
          await menuAPI.updateWindowMenu(windowId, {
            dishes: dishesToAssign,
            action: 'add'
          })
        }

        ElMessage.success(`成功分配 ${dishesToAssign.length} 道菜品到 ${selectedWindowsForAssign.value.length} 个窗口`)
        quickAssignVisible.value = false
        selectedDishes.value = []
      } catch (error) {
        console.error('分配失败:', error)
        ElMessage.error('分配失败')
      } finally {
        loading.value = false
      }
    }

    const getWindowLocation = (window) => {
      return `${window.restaurant_name || ''} ${window.floor_name || ''}`
    }

    // 批量操作
    const batchDelete = async () => {
      if (!selectedDishes.value.length) {
        ElMessage.warning('请先选择要删除的菜品')
        return
      }
      
      try {
        await ElMessageBox.confirm(`确定要删除选中的 ${selectedDishes.value.length} 个菜品吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const dishIds = selectedDishes.value.map(dish => dish.id)
        const response = await dishAPI.batchDelete(dishIds)
        
        if (response.code === 200) {
        ElMessage.success('批量删除成功')
          await fetchAllDishes()
        selectedDishes.value = []
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('批量删除失败: ' + (error.message || '未知错误'))
        }
      }
    }

    // 导入导出
    // showImportDialog 方法已在下方定义

    const exportAllDishes = async () => {
      try {
        await dishAPI.export()
        ElMessage.success('导出成功')
      } catch (error) {
        ElMessage.error('导出失败')
      }
    }

    // 工具方法
    const getCategoryType = (category) => {
      const types = {
        '主食': 'info',
        '大荤': 'danger',
        '小荤': 'warning',
        '素菜': 'success',
        '汤品': 'info',
        '特色炒菜': 'primary',
        '面食': 'info',
        '饮品': 'info',
        '水果': 'success',
        '小吃': 'warning'
      }
      return types[category] || 'info'
    }

    // 类别相关辅助方法
    const getCategoryIcon = (category) => {
      const iconMap = {
        '主食': 'Bowl',
        '大荤': 'Bowl', 
        '小荤': 'Bowl',
        '素菜': 'Apple',
        '汤品': 'Bowl',
        '特色炒菜': 'Star',
        '面食': 'Bowl',
        '饮品': 'CoffeeCup',
        '水果': 'Orange',
        '小吃': 'Star'
      }
      return iconMap[category] || 'Bowl'
    }

    const getCategoryTypeColor = (category) => {
      const colorMap = {
        '主食': '#f56c6c',
        '大荤': '#e6a23c', 
        '小荤': '#f89c12',
        '素菜': '#67c23a',
        '汤品': '#5cb7f8',
        '特色炒菜': '#e6a23c',
        '面食': '#d48806',
        '饮品': '#409eff',
        '水果': '#95d475',
        '小吃': '#e6a23c'
      }
      return colorMap[category] || '#909399'
    }

    const getCategoryDishCount = (category) => {
      if (!Array.isArray(allDishes.value)) return 0
      return allDishes.value.filter(dish => dish.category === category).length
    }

    const resetFilters = () => {
      globalSearchQuery.value = ''
      categoryFilter.value = ''
      statusFilter.value = ''
      priceRangeFilter.value = ''
      currentPage.value = 1
      ElMessage.info('筛选条件已重置')
    }

    // 分页方法
    const handleSizeChange = (val) => {
      pageSize.value = val
      currentPage.value = 1
    }

    const handleCurrentChange = (val) => {
      currentPage.value = val
    }

    // 上传相关 - 使用完整的API地址
    const uploadUrl = `${import.meta.env.VITE_API_BASE_URL || 'http://60.205.136.133:8081'}/admin/dishes/upload-image`
    
    // 上传时携带的额外数据
    const uploadData = computed(() => ({
      dishName: dishForm.name || 'unnamed_dish'
    }))
    
    const handleUploadSuccess = (response) => {
      if (response.code === 200) {
        dishForm.imageUrl = response.data.url
        ElMessage.success('菜品图片上传成功')
      } else {
        ElMessage.error(response.message || '图片上传失败')
      }
    }

    const beforeUpload = (file) => {
      // 检查文件类型
      const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp', 'image/bmp']
      const isValidType = allowedTypes.includes(file.type)
      
      // 检查文件大小 (10MB)
      const isValidSize = file.size / 1024 / 1024 < 10

      if (!isValidType) {
        ElMessage.error('只能上传 JPG、PNG、GIF、WebP、BMP 格式的图片文件!')
        return false
      }
      if (!isValidSize) {
        ElMessage.error('图片大小不能超过 10MB!')
        return false
      }
      
      return true
    }

    // API调用方法
    const fetchAllDishes = async () => {
      try {
        loading.value = true
        const response = await dishAPI.getList()
        if (response.code === 200 && response.data) {
          // 后端返回的数据格式：{records: [...], total: 2, current: 1, size: 10}
          allDishes.value = response.data.records || []
          console.log('获取菜品数据:', response.data) // 调试日志
        } else {
          allDishes.value = []
        }
      } catch (error) {
        console.error('获取菜品列表失败:', error)
        ElMessage.error('获取菜品列表失败')
        allDishes.value = []
      } finally {
        loading.value = false
      }
    }

    const fetchAllWindows = async () => {
      try {
        // 暂时不获取窗口数据，专注于菜品管理
        allWindows.value = []
      } catch (error) {
        console.error('获取窗口数据失败:', error)
      }
    }

    // 导入导出功能
    const showImportDialog = () => {
      importDialogVisible.value = true
      importTextData.value = ''
      importFileData.value = null
      excelFileData.value = null
    }

    const handleExcelFileChange = (file) => {
      excelFileData.value = file.raw
    }

    const handleJsonFileChange = (file) => {
      importFileData.value = file.raw
      
      if (file.raw && file.raw.type === 'application/json') {
        const reader = new FileReader()
        reader.onload = (e) => {
          importTextData.value = e.target.result
        }
        reader.readAsText(file.raw)
      }
    }

    const downloadTemplate = async () => {
      try {
        const response = await dishAPI.downloadTemplate()
        
        // 处理axios响应，获取blob数据
        const blob = response.data || response
        
        // 检查是否为有效的blob
        if (!(blob instanceof Blob)) {
          throw new Error('下载的文件格式不正确')
        }
        
        const url = URL.createObjectURL(blob)
        
        // 创建下载链接并触发下载
        const link = document.createElement('a')
        link.href = url
        link.download = '菜品导入模板.xlsx'
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        URL.revokeObjectURL(url)
        
        ElMessage.success('模板下载成功')
      } catch (error) {
        console.error('模板下载失败:', error)
        ElMessage.error('模板下载失败: ' + (error.message || '未知错误'))
      }
    }

    const executeImport = async () => {
      try {
        if (importMethod.value === 'excel') {
          // Excel文件导入
          if (!excelFileData.value) {
            ElMessage.warning('请选择Excel文件')
            return
          }
          await performExcelImport(excelFileData.value)
        } else if (importMethod.value === 'json') {
          // JSON数据导入
          let dishData = []
          
          if (importFileData.value) {
            const reader = new FileReader()
            reader.onload = async (e) => {
              try {
                dishData = JSON.parse(e.target.result)
                await performJsonImport(dishData)
      } catch (error) {
                ElMessage.error('文件格式不正确，请上传有效的JSON文件')
              }
            }
            reader.readAsText(importFileData.value)
            return
          } else if (importTextData.value) {
            try {
              dishData = JSON.parse(importTextData.value)
            } catch (error) {
              ElMessage.error('JSON格式不正确，请检查数据格式')
              return
            }
            await performJsonImport(dishData)
          } else {
            ElMessage.warning('请选择文件或输入数据')
            return
          }
        }
      } catch (error) {
        console.error('导入失败:', error)
        ElMessage.error('导入失败: ' + (error.message || '未知错误'))
      }
    }

    const performExcelImport = async (file) => {
      importLoading.value = true
      
      try {
        const response = await dishAPI.importExcel(file)
        if (response.code === 200) {
          const result = response.data
          ElMessage.success(`Excel导入完成！成功 ${result.successCount} 个，失败 ${result.errorCount} 个`)
          if (result.errorMessages && result.errorMessages.length > 0) {
            console.log('导入错误详情:', result.errorMessages)
          }
          importDialogVisible.value = false
          await fetchAllDishes()
        } else {
          ElMessage.error(response.message || 'Excel导入失败')
        }
      } catch (error) {
        console.error('Excel导入异常:', error)
        ElMessage.error('Excel导入异常: ' + (error.message || '未知错误'))
      } finally {
        importLoading.value = false
      }
    }

    const performJsonImport = async (dishData) => {
      if (!Array.isArray(dishData)) {
        ElMessage.error('数据格式不正确，请提供菜品数组')
        return
      }

      importLoading.value = true
      
      try {
        const response = await dishAPI.import(dishData)
        if (response.code === 200) {
          const result = response.data
          ElMessage.success(`JSON导入完成！成功 ${result.successCount} 个，失败 ${result.errorCount} 个`)
          if (result.errorMessages && result.errorMessages.length > 0) {
            console.log('导入错误详情:', result.errorMessages)
          }
          importDialogVisible.value = false
          await fetchAllDishes()
        } else {
          ElMessage.error(response.message || 'JSON导入失败')
        }
      } catch (error) {
        console.error('JSON导入异常:', error)
        ElMessage.error('JSON导入异常: ' + (error.message || '未知错误'))
      } finally {
        importLoading.value = false
      }
    }

    const exportDishes = async () => {
      try {
        // 获取当前筛选的菜品数据
        const dataToExport = filteredDishes.value.map(dish => ({
          name: dish.name,
          category: dish.category,
          price: dish.price,
          description: dish.description,
          imageUrl: dish.imageUrl,
          status: dish.status
        }))

        // 创建下载链接
        const dataStr = JSON.stringify(dataToExport, null, 2)
        const blob = new Blob([dataStr], { type: 'application/json' })
        const url = URL.createObjectURL(blob)
        
        // 创建下载链接并触发下载
        const link = document.createElement('a')
        link.href = url
        link.download = `菜品数据_${new Date().getTime()}.json`
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        URL.revokeObjectURL(url)
        
        ElMessage.success(`已导出 ${dataToExport.length} 个菜品数据`)
      } catch (error) {
        console.error('导出失败:', error)
        ElMessage.error('导出失败: ' + (error.message || '未知错误'))
      }
    }

    // 批量分配功能
    const showQuickAssignDialog = () => {
      if (!selectedDishes.value.length) {
        ElMessage.warning('请先选择要分配的菜品')
        return
      }
      assignForm.windowId = null
      assignDialogVisible.value = true
    }

    const executeAssign = async () => {
      if (!assignForm.windowId) {
        ElMessage.warning('请选择目标窗口')
        return
      }

      assignLoading.value = true
      
      try {
        const dishIds = selectedDishes.value.map(dish => dish.id)
        const response = await dishAPI.batchAssign(dishIds, assignForm.windowId)
        
        if (response.code === 200) {
          ElMessage.success(response.message || '分配成功')
          assignDialogVisible.value = false
          selectedDishes.value = []
          await fetchAllDishes()
        } else {
          ElMessage.error(response.message || '分配失败')
        }
      } catch (error) {
        console.error('分配失败:', error)
        ElMessage.error('分配失败: ' + (error.message || '未知错误'))
      } finally {
        assignLoading.value = false
      }
    }

    // 类别管理方法
    const showAddCategoryDialog = () => {
      categoryDialogType.value = 'add'
      resetCategoryForm()
      categoryDialogVisible.value = true
    }

    const editCategory = (category, index) => {
      categoryDialogType.value = 'edit'
      editingCategoryIndex.value = index
      Object.assign(categoryForm, {
        name: category,
        icon: categoryIcons[category] || 'Bowl',
        color: categoryColors[category] || '#409eff',
        description: `${category}类菜品`
      })
      categoryDialogVisible.value = true
    }

    const resetCategoryForm = () => {
      Object.assign(categoryForm, {
        name: '',
        icon: 'Bowl',
        color: '#409eff',
        description: ''
      })
      editingCategoryIndex.value = -1
    }

    const saveCategory = () => {
      if (!categoryForm.name.trim()) {
        ElMessage.warning('请输入类别名称')
        return
      }

      // 确保 categories 是数组 - 强化检查
      if (!Array.isArray(categories.value)) {
        console.warn('categories 不是数组，当前值为:', categories.value, '类型:', typeof categories.value)
        categories.value = [
          '主食', '大荤', '小荤', '素菜', 
          '汤品', '特色炒菜', '面食',
          '饮品', '水果', '小吃'
        ]
      }

      try {
        if (categoryDialogType.value === 'add') {
          // 安全检查类别是否已存在
          const categoryExists = Array.isArray(categories.value) && categories.value.includes(categoryForm.name)
          if (categoryExists) {
            ElMessage.warning('该类别已存在')
            return
          }
          
          // 添加新类别
          if (Array.isArray(categories.value)) {
            categories.value.push(categoryForm.name)
            ElMessage.success('类别添加成功')
          } else {
            ElMessage.error('类别数据异常，请刷新页面重试')
            return
          }
        } else {
          // 编辑现有类别
          if (!Array.isArray(categories.value) || editingCategoryIndex.value < 0 || editingCategoryIndex.value >= categories.value.length) {
            ElMessage.error('类别数据异常，请刷新页面重试')
            return
          }
          
          const oldCategory = categories.value[editingCategoryIndex.value]
          categories.value[editingCategoryIndex.value] = categoryForm.name
          
          // 更新所有使用该类别的菜品
          if (Array.isArray(allDishes.value)) {
            allDishes.value.forEach(dish => {
              if (dish && dish.category === oldCategory) {
                dish.category = categoryForm.name
              }
            })
          }
          
          ElMessage.success('类别修改成功')
        }

        categoryDialogVisible.value = false
        
        // 保存到本地存储
        try {
          localStorage.setItem('dish-categories', JSON.stringify(categories.value))
        } catch (storageError) {
          console.warn('保存类别到本地存储失败:', storageError)
        }
      } catch (error) {
        console.error('保存类别时发生错误:', error)
        ElMessage.error('保存类别失败，请重试')
      }
    }

    const deleteCategory = async (category, index) => {
      try {
        await ElMessageBox.confirm(`确定要删除"${category}"类别吗？注意：删除后该类别下的所有菜品将需要重新分类。`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        // 确保 categories 是数组
        if (!Array.isArray(categories.value)) {
          ElMessage.error('类别数据异常，请刷新页面重试')
          return
        }

        // 检查是否有菜品使用这个类别
        const dishesUsingCategory = allDishes.value.filter(dish => dish.category === category)
        if (dishesUsingCategory.length > 0) {
          ElMessage.warning(`无法删除：还有 ${dishesUsingCategory.length} 道菜品使用此类别`)
          return
        }

        categories.value.splice(index, 1)
        ElMessage.success('类别删除成功')
        
        // 保存到本地存储
        localStorage.setItem('dish-categories', JSON.stringify(categories.value))
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    // 类别图标和颜色配置
    const categoryIcons = {
      'Bowl': '碗',
      'Apple': '苹果',
      'CoffeeCup': '咖啡',
      'Orange': '橙子',
      'Star': '星星',
      'Picture': '图片'
    }

    const categoryColors = [
      '#409eff', '#67c23a', '#e6a23c', '#f56c6c', 
      '#909399', '#c71585', '#ff6347', '#32cd32',
      '#4169e1', '#ff1493', '#00ced1', '#ffd700'
    ]

    // 监听筛选条件变化
    watch([globalSearchQuery, categoryFilter, statusFilter, priceRangeFilter], () => {
      currentPage.value = 1
    })

    // 页面初始化
    onMounted(async () => {
      // 加载自定义类别
      loadCategories()
      
      await Promise.all([
        fetchAllDishes(),
        fetchAllWindows()
      ])
    })

    return {
      // 响应式数据
      globalSearchQuery,
      categoryFilter,
      statusFilter,
      priceRangeFilter,
      currentPage,
      pageSize,
      loading,
      viewMode,
      sortBy,
      dishDialogVisible,
      quickAssignVisible,
      importDialogVisible,
      assignDialogVisible,
      showCategoryManager,
      categoryDialogVisible,
      dialogType,
      importLoading,
      importMethod,
      importTextData,
      importFileData,
      assignLoading,
      assignForm,
      allDishes,
      allWindows,
      selectedDishes,
      selectedWindowsForAssign,
      selectedDishForAssign,
      dishForm,
      rules,
      categories,
      uploadUrl,
      uploadData,

      // 计算属性
      totalDishCount,
      activeDishCount,
      averagePrice,
      categoryCount,
      filteredDishes,
      paginatedDishes,
      total,
      availableWindows,

      // 方法
      showAddDishDialog,
      editDish,
      duplicateDish,
      resetDishForm,
      saveDish,
      deleteDish,
      handleStatusChange,
      toggleDishSelection,
      handleSelectionChange,
      quickAssignSingle,
      showQuickAssignDialog,
      executeQuickAssign,
      executeAssign,
      getWindowLocation,
      batchDelete,
      showImportDialog,
      handleExcelFileChange,
      handleJsonFileChange,
      downloadTemplate,
      executeImport,
      performExcelImport,
      performJsonImport,
      exportDishes,
      exportAllDishes,
      getCategoryType,
      resetFilters,
      handleSizeChange,
      handleCurrentChange,
      handleUploadSuccess,
      beforeUpload,
      fetchAllDishes,
      fetchAllWindows,

      // 新增侧边栏折叠状态
      sidebarCollapsed,
      
      // 类别管理相关
      loadCategories,
      showAddCategoryDialog,
      editCategory,
      deleteCategory,
      resetCategoryForm,
      saveCategory,
      getCategoryIcon,
      getCategoryTypeColor,
      getCategoryDishCount,
      categoryForm,
      categoryDialogType,
      editingCategoryIndex,
      categoryIcons,
      categoryColors
    }
  }
}
</script>

<style scoped>
.dish-management {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

/* 现代化顶部工具栏 */
.modern-header {
  background: white;
  padding: 24px 28px;
  border-radius: 12px;
  margin-bottom: 28px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.header-left h2 {
  margin: 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.quick-stats {
  display: flex;
  gap: 8px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 2px;
  line-height: 1.2;
}

.stat-text {
  font-size: 13px;
  color: #909399;
  line-height: 1.2;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.modern-search {
  width: 280px;
}

/* 主要内容区域 */
.main-content {
  display: flex;
  gap: 24px;
}

/* 侧边筛选面板 */
.sidebar-filters {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 3px 16px rgba(0,0,0,0.12);
  border: 1px solid #f0f0f0;
  width: 280px;
  min-width: 280px;
  transition: all 0.3s ease;
  position: relative;
}

.sidebar-filters.collapsed {
  width: 60px;
  min-width: 60px;
  padding: 20px 12px;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.sidebar-header h4 {
  margin: 0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.collapse-btn {
  padding: 4px;
  min-height: auto;
  border: none;
  background: none;
  color: #909399;
  transition: all 0.3s ease;
}

.collapse-btn:hover {
  color: #409eff;
  background: #f0f9ff;
}

.filter-groups {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-group label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin: 0;
}

.filter-group .el-select {
  width: 100%;
}

.filter-actions {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.quick-actions {
  margin-top: 20px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}

.selection-info {
  color: #606266;
  font-size: 14px;
  margin-bottom: 12px;
  text-align: center;
}

.quick-actions .el-button {
  margin-bottom: 8px;
}

.quick-actions .el-button:last-child {
  margin-bottom: 0;
}

.stat-divider {
  color: #e4e7ed;
  margin: 0 8px;
}

/* 内容区域 */
.content-area {
  background: white;
  border-radius: 12px;
  box-shadow: 0 3px 16px rgba(0,0,0,0.12);
  border: 1px solid #f0f0f0;
  flex: 1;
  min-width: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 内容头部工具栏 */
.content-toolbar {
  background: #fafbfc;
  padding: 16px 24px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.toolbar-right {
  display: flex;
  align-items: center;
}

.view-switcher {
  display: flex;
  align-items: center;
}

.result-count {
  color: #606266;
  font-size: 14px;
  white-space: nowrap;
  font-weight: 500;
}

/* 菜品展示区域 */
.dishes-container {
  padding: 24px;
  flex: 1;
  overflow-y: auto;
  background: #fafbfc;
}

/* 卡片网格 */
.modern-dishes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
  min-height: 200px;
}

.modern-dish-card {
  background: white;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  overflow: hidden;
  transition: all 0.3s ease;
  position: relative;
  display: flex;
  flex-direction: column;
  height: 100%;
  max-height: 300px;
}

.modern-dish-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
  border-color: #409eff;
}

.modern-dish-card.selected {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.card-checkbox {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 2;
}

.dish-image-container {
  position: relative;
  height: 120px;
  overflow: hidden;
}

.dish-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 48px;
}

.status-badge {
  position: absolute;
  top: 12px;
  right: 12px;
}

.dish-info {
  padding: 10px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.dish-name {
  margin: 0 0 4px 0;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dish-description {
  margin: 0 0 8px 0;
  font-size: 13px;
  color: #909399;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
  min-height: 34px;
}

.dish-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  margin-top: auto;
}

.category-tag {
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dish-price {
  color: #f56c6c;
  font-weight: 600;
  font-size: 16px;
  white-space: nowrap;
}

.card-actions {
  display: flex;
  gap: 6px;
  justify-content: center;
  margin-bottom: 6px;
}

.card-actions .el-button {
  font-size: 11px;
  padding: 1px 4px;
}

.status-switch {
  display: flex;
  justify-content: center;
}

/* 列表视图 */
.modern-dishes-table {
  padding: 0;
  overflow-x: auto;
}

.responsive-table {
  min-width: 800px;
}

.table-dish-info {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.table-dish-image {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid #ebeef5;
  flex-shrink: 0;
}

.table-image-placeholder {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 8px;
  color: #c0c4cc;
  border: 1px solid #ebeef5;
  flex-shrink: 0;
}

.table-dish-details {
  min-width: 0;
  flex: 1;
}

.table-dish-details h5 {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.table-dish-details p {
  margin: 0;
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
}

.table-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
}

.price {
  color: #f56c6c;
  font-weight: 600;
  font-size: 16px;
}

/* 分页 */
.modern-pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  padding: 20px;
  background: white;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}

/* 浮动操作按钮 */
.floating-actions {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 1000;
}

.fab-primary {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  box-shadow: 0 4px 20px rgba(64, 158, 255, 0.3);
  transition: all 0.3s ease;
  border: none;
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: white;
}

.fab-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(64, 158, 255, 0.4);
  background: linear-gradient(135deg, #66b1ff 0%, #85c1ff 100%);
}

.fab-primary:active {
  transform: translateY(0);
}

.fab-primary .el-icon {
  font-size: 24px;
}

/* 对话框样式 */
.quick-assign-content {
  max-height: 60vh;
  overflow-y: auto;
  padding: 4px;
}

.assign-dish-info {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.assign-dish-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.image-placeholder {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 8px;
  color: #c0c4cc;
  font-size: 32px;
  flex-shrink: 0;
}

.assign-dish-details {
  flex: 1;
  min-width: 0;
}

.assign-dish-details h4 {
  margin: 0 0 8px 0;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.assign-dish-details p {
  margin: 0 0 8px 0;
  color: #606266;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.assign-dishes-info h4 {
  margin: 0 0 16px 0;
  color: #303133;
}

.batch-dishes-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 20px;
  max-height: 120px;
  overflow-y: auto;
}

.dish-tag {
  margin: 0;
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.assign-windows h5 {
  margin: 0 0 16px 0;
  color: #303133;
}

.windows-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}

.window-checkbox {
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.window-checkbox:hover {
  border-color: #409eff;
  background: #f0f9ff;
}

.window-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.window-info strong {
  color: #303133;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.window-info span {
  color: #909399;
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 图片上传组件 */
.dish-uploader :deep(.el-upload) {
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.dish-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.2);
}

.dish-uploader .uploaded-image {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
  display: block;
}

.dish-uploader .uploader-placeholder {
  width: 120px;
  height: 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fafafa;
}

.dish-uploader .uploader-icon {
  font-size: 28px;
  color: #8c939d;
  margin-bottom: 8px;
}

.dish-uploader .uploader-placeholder div {
  font-size: 14px;
  color: #8c939d;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
  line-height: 1.4;
}

/* 对话框响应式 */
@media (max-width: 768px) {
  .assign-dish-info {
    flex-direction: column;
    text-align: center;
  }
  
  .windows-grid {
    grid-template-columns: 1fr;
  }
  
  .batch-dishes-preview {
    justify-content: center;
  }
  
  .sidebar-filters {
    width: 100%;
    min-width: auto;
  }
  
  .sidebar-filters.collapsed {
    width: 100%;
    min-width: auto;
  }
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .main-content {
    flex-direction: column;
  }
  
  .modern-header {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }
  
  .header-actions {
    justify-content: center;
    flex-wrap: wrap;
  }
}

@media (max-width: 992px) {
  .content-toolbar {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .toolbar-left,
  .toolbar-right {
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .dish-management {
    padding: 12px;
  }
  
  .modern-header,
  .content-toolbar {
    padding: 18px;
  }
  
  .modern-dishes-grid {
    grid-template-columns: 1fr;
    gap: 16px;
    padding: 16px;
  }
  
  .btn-text {
    display: inline;
  }
}

@media (max-width: 480px) {
  .dish-management {
    padding: 8px;
  }
  
  .modern-header {
    padding: 16px;
    margin-bottom: 20px;
  }
  
  .content-toolbar {
    padding: 14px;
  }
  
  .modern-dishes-grid {
    padding: 12px;
  }
  
  .modern-dish-card {
    margin: 0;
  }
  
  .action-row {
    flex-direction: column;
    gap: 4px;
  }
  
  .header-left h2 {
    font-size: 20px;
  }
  
  .stat-card {
    padding: 10px 12px;
    gap: 8px;
  }
  
  .stat-icon {
    width: 36px;
    height: 36px;
    font-size: 18px;
  }
  
  .stat-number {
    font-size: 18px;
  }
  
  .stat-label {
    font-size: 12px;
  }
  
  .btn-text {
    display: none;
  }
  
  .reset-btn .btn-text,
  .batch-btn .btn-text,
  .view-btn .btn-text {
    display: none;
  }
}

/* 导入导出区域样式 */
.import-export-actions {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.import-export-actions .action-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.import-export-actions .el-button {
  margin-bottom: 8px;
}

/* 导入对话框样式 */
.import-area {
  margin: 20px 0;
}

.import-tabs {
  margin-top: 20px;
}

.excel-import-area {
  margin-top: 15px;
}

.template-download {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 6px;
  border: 1px solid #e1e4e8;
}

.template-tip {
  color: #666;
  font-size: 14px;
}

.import-uploader {
  width: 100%;
}

.import-uploader .el-upload {
  width: 100%;
}

.import-uploader .el-upload-dragger {
  width: 100%;
}

/* 分配对话框样式 */
.assign-info {
  margin-bottom: 20px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.selected-dishes-preview {
  margin-top: 12px;
}

.selected-dishes-preview .el-tag {
  margin-right: 8px;
  margin-bottom: 4px;
}

/* 类别管理样式 */
.category-manager {
  padding: 20px 0;
}

.manager-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.manager-header h4 {
  margin: 0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.category-list {
  max-height: 400px;
  overflow-y: auto;
}

.category-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 12px;
  background: #fafbfc;
  transition: all 0.3s ease;
}

.category-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.category-info {
  display: flex;
  align-items: center;
  gap: 20px;
  flex: 1;
}

.category-visual {
  display: flex;
  align-items: center;
  gap: 12px;
}

.category-icon {
  font-size: 20px;
}

.category-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.category-stats {
  margin-left: auto;
}

.category-actions {
  display: flex;
  gap: 8px;
}
</style>
