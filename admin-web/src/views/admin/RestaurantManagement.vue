<template>
    <div class="restaurant-management">
      <div class="page-header">
        <div class="header-left">
          <h1 class="page-title">餐厅管理</h1>
          <p class="page-subtitle">共有 {{ restaurants.length }} 家餐厅，{{ getTotalWindows }} 个窗口</p>
        </div>
        <el-button type="primary" @click="showAddDialog" class="add-btn">
          <el-icon><Plus /></el-icon> 添加餐厅
        </el-button>
      </div>
      
      <!-- 搜索和筛选工具栏 -->
      <div class="filter-toolbar">
        <el-form :inline="true" :model="filterForm" class="filter-form">
          <el-form-item>
            <el-input 
              v-model="filterForm.keyword" 
              placeholder="搜索餐厅名称或位置" 
              clearable
              @clear="filterRestaurants"
              @input="debounceSearch">
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-select 
              v-model="filterForm.status" 
              placeholder="营业状态" 
              clearable
              @change="filterRestaurants">
              <el-option label="正常营业" value="open"></el-option>
              <el-option label="临时关闭" value="closed"></el-option>
              <el-option label="装修中" value="renovation"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button  plain @click="filterRestaurants" class="filter-btn">
              <el-icon><Search /></el-icon> 筛选
            </el-button>
            <el-button @click="resetFilter" class="reset-btn">
              <el-icon><Refresh /></el-icon> 重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>
  
      <!-- 餐厅统计卡片 -->
      <div class="stat-cards">
        <el-card class="stat-card orange-card">
          <div class="stat-icon orange">
            <el-icon><HomeFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ restaurants.length }}</div>
            <div class="stat-label">餐厅总数</div>
          </div>
        </el-card>
        <el-card class="stat-card green-card">
          <div class="stat-icon green">
            <el-icon><ShoppingBag /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ getTotalWindows }}</div>
            <div class="stat-label">窗口总数</div>
          </div>
        </el-card>
        <el-card class="stat-card blue-card">
          <div class="stat-icon blue">
            <el-icon><Grid /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ getTotalFloors }}</div>
            <div class="stat-label">楼层总数</div>
          </div>
        </el-card>
        <el-card class="stat-card purple-card">
          <div class="stat-icon purple">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ getTotalStaff }}</div>
            <div class="stat-label">员工总数</div>
          </div>
        </el-card>
      </div>

      <!-- 加载中状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton-item variant="circle" style="width: 100px; height: 100px" />
        <h4 class="loading-text">正在加载餐厅数据...</h4>
      </div>

      <!-- 无数据显示 -->
      <el-empty 
        v-else-if="filteredRestaurants.length === 0" 
        description="暂无符合条件的餐厅" 
        :image-size="200">
        <el-button type="primary" @click="resetFilter">重置筛选条件</el-button>
      </el-empty>
  
      <!-- 餐厅列表卡片 -->
      <div v-else class="restaurant-cards">
        <el-card 
          v-for="restaurant in paginatedRestaurants" 
          :key="restaurant.id" 
          class="restaurant-card" 
          :body-style="{ padding: '0px' }"
          :class="{'closed-restaurant': restaurant.status === 'closed', 'renovation-restaurant': restaurant.status === 'renovation'}"
        >
          <div class="restaurant-header" :style="{ backgroundImage: `url(${restaurant.imageUrl || defaultImage})` }">
            <div class="restaurant-overlay">
              <h3 class="restaurant-name">{{ restaurant.name }}</h3>
              <div class="restaurant-location">
                <el-icon><Location /></el-icon> {{ restaurant.location }}
              </div>
              <el-tag 
                size="small" 
                :type="getStatusTagType(restaurant.status)"
                class="restaurant-status-tag"
                effect="dark">
                {{ formatStatus(restaurant.status || 'open') }}
              </el-tag>
            </div>
          </div>
          <div class="restaurant-content">
            <div class="restaurant-info">
              <div class="info-item">
                <el-icon><Grid /></el-icon>
                <span>{{ restaurant.floors }}个楼层</span>
              </div>
              <div class="info-item">
                <el-icon><Grid /></el-icon>
                <span>{{ restaurant.areas }}个区域</span>
              </div>
              <div class="info-item">
                <el-icon><ShoppingBag /></el-icon>
                <span>{{ restaurant.windows }}个窗口</span>
              </div>
              <div class="info-item">
                <el-icon><User /></el-icon>
                <span>{{ restaurant.staffCount }}名员工</span>
              </div>
              <div class="info-item" v-if="restaurant.openTime && restaurant.closeTime">
                <el-icon><Clock /></el-icon>
                <span>{{ restaurant.openTime }} - {{ restaurant.closeTime }}</span>
              </div>
            </div>
            <div class="restaurant-description" v-if="restaurant.description">
              <p class="description-text">{{ restaurant.description }}</p>
            </div>
            <div class="restaurant-actions">
              <el-button link @click="editRestaurant(restaurant)" class="action-btn">
                <el-icon><Edit /></el-icon> 编辑信息
              </el-button>
              <el-button link @click="manageAreas(restaurant)" class="action-btn">
                <el-icon><Grid /></el-icon> 楼层管理
              </el-button>
              <el-button link @click="manageWindows(restaurant)" class="action-btn">
                <el-icon><ShoppingBag /></el-icon> 窗口管理
              </el-button>
              <el-dropdown trigger="click" @command="handleCommand($event, restaurant)" class="actions-dropdown">
                <span class="el-dropdown-link">
                  更多操作<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="viewDetails">
                      <el-icon><View /></el-icon> 查看详情
                    </el-dropdown-item>
                    <el-dropdown-item v-if="restaurant.status !== 'open'" command="toggleStatus">
                      <el-icon><Switch /></el-icon> 设为开放
                    </el-dropdown-item>
                    <el-dropdown-item v-else command="toggleStatus">
                      <el-icon><Switch /></el-icon> 设为关闭
                    </el-dropdown-item>
                    <el-dropdown-item command="setRenovation" v-if="restaurant.status !== 'renovation'">
                      <el-icon><Tools /></el-icon> 设为装修中
                    </el-dropdown-item>
                    <el-dropdown-item command="exportData">
                      <el-icon><Download /></el-icon> 导出数据
                    </el-dropdown-item>
                    <el-dropdown-item command="staffManage">
                      <el-icon><User /></el-icon> 员工管理
                    </el-dropdown-item>
                    <el-dropdown-item 
                      command="delete" 
                      divided 
                      class="danger-item">
                      <el-icon><Delete /></el-icon> 删除餐厅
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </el-card>
      </div>
  
      <!-- 餐厅详情对话框 -->
      <el-dialog
        title="餐厅详情"
        v-model="detailsVisible"
        width="700px"
        custom-class="details-dialog"
        :close-on-click-modal="false"
        destroy-on-close
      >
        <div class="restaurant-details" v-if="currentRestaurant">
          <div class="details-header">
            <div class="detail-image">
              <img :src="currentRestaurant.imageUrl || defaultImage" alt="餐厅图片">
            </div>
            <div class="detail-basic">
              <h2 class="detail-name">{{ currentRestaurant.name }}</h2>
              <div class="detail-item">
                <div class="detail-label"><el-icon><Location /></el-icon> 位置:</div>
                <div>{{ currentRestaurant.location }}</div>
              </div>
              <div class="detail-item">
                <div class="detail-label"><el-icon><Clock /></el-icon> 营业时间:</div>
                <div>{{ currentRestaurant.openTime }} - {{ currentRestaurant.closeTime }}</div>
              </div>
              <div class="detail-item">
                <div class="detail-label"><el-icon><InfoFilled /></el-icon> 状态:</div>
                <div>
                  <el-tag
                    :type="getStatusTagType(currentRestaurant.status)"
                    size="small"
                    effect="dark">
                    {{ formatStatus(currentRestaurant.status) }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
          
          <div class="details-info">
            <div class="detail-section">
              <h3 class="section-title"><el-icon><InfoFilled /></el-icon> 基本信息</h3>
              <div class="detail-grid">
                <div class="detail-grid-item">
                  <el-icon><Grid /></el-icon>
                  <div class="grid-info">
                    <div class="grid-value">{{ currentRestaurant.floors }}</div>
                    <div class="grid-label">楼层</div>
                  </div>
                </div>
                <div class="detail-grid-item">
                  <el-icon><Grid /></el-icon>
                  <div class="grid-info">
                    <div class="grid-value">{{ currentRestaurant.areas }}</div>
                    <div class="grid-label">区域</div>
                  </div>
                </div>
                <div class="detail-grid-item">
                  <el-icon><ShoppingBag /></el-icon>
                  <div class="grid-info">
                    <div class="grid-value">{{ currentRestaurant.windows }}</div>
                    <div class="grid-label">窗口</div>
                  </div>
                </div>
                <div class="detail-grid-item">
                  <el-icon><User /></el-icon>
                  <div class="grid-info">
                    <div class="grid-value">{{ currentRestaurant.staffCount }}</div>
                    <div class="grid-label">员工</div>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="detail-section" v-if="currentRestaurant.description">
              <h3 class="section-title"><el-icon><Document /></el-icon> 餐厅描述</h3>
              <p class="detail-description">{{ currentRestaurant.description }}</p>
            </div>
          </div>
          
          <div class="detail-actions">
            <el-button type="primary" plain @click="editRestaurant(currentRestaurant)">
              <el-icon><Edit /></el-icon> 编辑信息
            </el-button>
            <el-button type="success" plain @click="manageWindows(currentRestaurant)">
              <el-icon><ShoppingBag /></el-icon> 窗口管理
            </el-button>
            <el-button type="warning" plain @click="manageAreas(currentRestaurant)">
              <el-icon><Grid /></el-icon> 楼层管理
            </el-button>
            <el-button type="info" plain @click="manageStaff(currentRestaurant)">
              <el-icon><User /></el-icon> 员工管理
            </el-button>
          </div>
        </div>
      </el-dialog>
  
      <!-- 分页控件 - 目前是静态的 -->
      <div class="pagination-container">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="restaurants.length"
          :page-size="10"
          @current-change="handlePageChange">
        </el-pagination>
      </div>

  
    </div>
  </template>
  
  <script>
  import { 
    HomeFilled, 
    ShoppingBag, 
    Grid, 
    User, 
    Plus, 
    Search, 
    Refresh, 
    Edit, 
    Delete, 
    View, 
    Switch, 
    Location, 
    Clock, 
    OfficeBuilding,
    ArrowDown,
    Tools,
    Download,
    InfoFilled,
    Document
  } from '@element-plus/icons-vue';
  import { restaurantAPI } from '@/api/restaurant';

  export default {
    name: 'RestaurantManagement',
    components: {
      HomeFilled,
      ShoppingBag,
      Grid,
      User,
      Plus,
      Search,
      Refresh,
      Edit,
      Delete,
      View,
      Switch,
      Location,
      Clock,
      OfficeBuilding,
      ArrowDown,
      Tools,
      Download,
      InfoFilled,
      Document
    },
    data() {
      return {
        loading: false,
        submitLoading: false,
        restaurants: [], // 移除对store的依赖，直接在组件中管理餐厅数据
        filteredRestaurants: [],
        defaultImage: 'https://via.placeholder.com/800x400?text=餐厅图片',
        dialogVisible: false,
        detailsVisible: false,
        dialogType: 'add', // 'add' 或 'edit'
        restaurantForm: {
          id: null,
          name: '',
          location: '',
          imageUrl: '',
          floors: 1,
          openTime: null,
          closeTime: null,
          status: 'open',
          description: ''
        },
        filterForm: {
          keyword: '',
          status: ''
        },
        currentRestaurant: null,
        rules: {
          name: [{ required: true, message: '请输入餐厅名称', trigger: 'blur' }],
          location: [{ required: true, message: '请输入餐厅位置', trigger: 'blur' }],
          floors: [{ required: true, message: '请输入楼层数', trigger: 'blur' }],
          status: [{ required: true, message: '请选择营业状态', trigger: 'change' }],
          openTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
          closeTime: [{ 
            required: true, 
            message: '请选择结束时间', 
            trigger: 'change' 
          }, {
            validator: (rule, value, callback) => {
              if (this.restaurantForm.openTime && value && value < this.restaurantForm.openTime) {
                callback(new Error('结束时间必须晚于开始时间'));
              } else {
                callback();
              }
            },
            trigger: 'change'
          }]
        },
        debounceTimer: null,
        currentPage: 1
      };
    },
    computed: {
      // 移除对store的依赖，直接计算统计数据
      getTotalWindows() {
        return this.restaurants.reduce((sum, restaurant) => sum + (restaurant.windows || 0), 0);
      },
      
      getTotalFloors() {
        return this.restaurants.reduce((sum, restaurant) => sum + (restaurant.floors || 0), 0);
      },
      
      getTotalStaff() {
        return this.restaurants.reduce((sum, restaurant) => sum + (restaurant.staffCount || 0), 0);
      },
      // 分页后的餐厅列表
      paginatedRestaurants() {
        const start = (this.currentPage - 1) * 10;
        const end = start + 10;
        return this.filteredRestaurants.slice(start, end);
      }
    },
    created() {
      this.getRestaurantList();
      
      // 添加事件监听，以便在餐厅数据更新时刷新列表
      window.addEventListener('restaurantDataUpdated', this.handleDataUpdated);
    },
    beforeUnmount() {
      window.removeEventListener('restaurantDataUpdated', this.handleDataUpdated);
    },
    activated() {
      // 检查localStorage中的标记，看是否需要刷新数据
      const needsRefresh = window.localStorage.getItem('restaurant_data_updated') === 'true';
      if (needsRefresh) {
        this.getRestaurantList();
        window.localStorage.removeItem('restaurant_data_updated');
      }
    },
    methods: {
      // 数据更新事件处理器
      handleDataUpdated() {
        console.log('收到餐厅数据更新事件，正在刷新数据...');
        this.getRestaurantList();
      },
      
      // 获取餐厅列表
      async getRestaurantList() {
        this.loading = true;
        try {
          const response = await restaurantAPI.getRestaurants();
          console.log('API响应:', response); // 调试日志
          if (response && response.code === 200 && response.data) {
            this.restaurants = response.data;
            this.filteredRestaurants = [...this.restaurants];
            console.log('获取到的餐厅数据:', this.restaurants);
          } else {
            console.warn('API响应格式异常:', response);
            this.restaurants = [];
            this.filteredRestaurants = [];
          }
        } catch (error) {
          console.error('获取餐厅列表失败:', error);
          this.$message.error('获取餐厅列表失败');
          this.restaurants = [];
          this.filteredRestaurants = [];
        } finally {
          this.loading = false;
        }
      },
      
      // 处理分页
      handlePageChange(page) {
        this.currentPage = page;
      },
      
      // 防抖搜索
      debounceSearch() {
        clearTimeout(this.debounceTimer);
        this.debounceTimer = setTimeout(() => {
          this.filterRestaurants();
        }, 300);
      },
      
      // 筛选餐厅
      filterRestaurants() {
        const { keyword, status } = this.filterForm;
        
        this.filteredRestaurants = this.restaurants.filter(restaurant => {
          // 按名称或位置搜索
          const keywordMatch = !keyword || 
            restaurant.name.toLowerCase().includes(keyword.toLowerCase()) ||
            restaurant.location.toLowerCase().includes(keyword.toLowerCase());
          
          // 按状态筛选
          const statusMatch = !status || restaurant.status === status;
          
          return keywordMatch && statusMatch;
        });
        
        // 重置分页到第一页
        this.currentPage = 1;
      },
      
      // 重置筛选条件
      resetFilter() {
        this.filterForm = {
          keyword: '',
          status: ''
        };
        this.filteredRestaurants = [...this.restaurants];
        
        // 添加动画效果，通知用户筛选已重置
        this.$notify({
          title: '筛选已重置',
          message: '显示所有餐厅',
          type: 'info',
          position: 'bottom-right'
        });
      },
      
      // 获取状态标签类型
      getStatusTagType(status) {
        const typeMap = {
          'open': 'success',
          'closed': 'info',
          'renovation': 'warning'
        };
        return typeMap[status] || 'info';
      },
      
      // 格式化状态显示文本
      formatStatus(status) {
        const statusMap = {
          'open': '正常营业',
          'closed': '临时关闭',
          'renovation': '装修中'
        };
        return statusMap[status] || status;
      },
      
      // 添加对话框
      showAddDialog() {
        // 跳转到添加页面而不是显示对话框
        this.$router.push('/admin/restaurants/new');
      },
      
      // 编辑餐厅
      editRestaurant(restaurant) {
        // 跳转到编辑页面
        this.$router.push(`/admin/restaurants/${restaurant.id}/edit`);
      },
      
      // 处理下拉菜单命令
      handleCommand(command, restaurant) {
        switch (command) {
          case 'viewDetails':
            this.viewRestaurantDetails(restaurant);
            break;
          case 'toggleStatus':
            this.toggleRestaurantStatus(restaurant);
            break;
          case 'setRenovation':
            this.setRestaurantStatus(restaurant, 'renovation');
            break;
          case 'exportData':
            this.exportRestaurantData(restaurant);
            break;
          case 'staffManage':
            this.manageStaff(restaurant);
            break;
          case 'delete':
            this.confirmDeleteRestaurant(restaurant);
            break;
        }
      },
      
      // 查看餐厅详情
      viewRestaurantDetails(restaurant) {
        this.currentRestaurant = restaurant;
        this.detailsVisible = true;
      },
      
      // 统一处理餐厅状态切换
      async setRestaurantStatus(restaurant, targetStatus) {
        // 状态未变化则不执行
        if (restaurant.status === targetStatus) {
          return;
        }
        
        // 准备显示文本和类型
        let statusText = this.formatStatus(targetStatus);
        let confirmType = 'warning';
        
        if (targetStatus === 'open') {
          confirmType = 'success';
        } else if (targetStatus === 'closed') {
          confirmType = 'info';
        } else if (targetStatus === 'renovation') {
          confirmType = 'warning';
        }
        
        this.$confirm(`确定要将餐厅"${restaurant.name}"状态更改为${statusText}吗？`, '确认操作', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: confirmType,
          distinguishCancelAndClose: true,
          closeOnClickModal: false
        }).then(async () => {
          this.loading = true; // 显示加载状态
          
          try {
            // 使用API更新餐厅状态
            const response = await restaurantAPI.updateRestaurantStatus(restaurant.id, targetStatus);
            
            if (response && response.data) {
              // 更新本地餐厅状态
              const updatedRestaurant = { ...restaurant, status: targetStatus };
              
              // 更新餐厅列表
              const index = this.restaurants.findIndex(r => r.id === restaurant.id);
              if (index !== -1) {
                this.restaurants.splice(index, 1, updatedRestaurant);
              }
              
              // 更新过滤后的餐厅列表
              const filteredIndex = this.filteredRestaurants.findIndex(r => r.id === restaurant.id);
              if (filteredIndex !== -1) {
                this.filteredRestaurants.splice(filteredIndex, 1, updatedRestaurant);
              }
              
              this.$notify({
                title: '状态已更新',
                message: `餐厅"${restaurant.name}"状态已更改为${statusText}`,
                type: confirmType,
                position: 'bottom-right',
                duration: 3000
              });
            }
          } catch (error) {
            this.$message.error('更新餐厅状态失败');
          } finally {
            this.loading = false;
          }
        }).catch(() => {
          // 取消操作
          this.$message({
            type: 'info',
            message: '已取消操作',
            showClose: true
          });
        });
      },
      
      // 切换餐厅状态（现在调用统一的方法）
      toggleRestaurantStatus(restaurant) {
        const targetStatus = restaurant.status === 'open' ? 'closed' : 'open';
        this.setRestaurantStatus(restaurant, targetStatus);
      },
      
      // 确认删除餐厅
      confirmDeleteRestaurant(restaurant) {
        this.$confirm(`确定要删除餐厅"${restaurant.name}"吗？此操作将删除该餐厅下的所有区域和窗口数据，且不可恢复！`, '警告', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning',
          distinguishCancelAndClose: true,
          closeOnClickModal: false
        }).then(async () => {
          this.loading = true; // 显示加载状态
          
          try {
            // 使用API删除餐厅
            const response = await restaurantAPI.deleteRestaurant(restaurant.id);
            
            if (response) {
              // 从列表中移除
              const index = this.restaurants.findIndex(r => r.id === restaurant.id);
              if (index !== -1) {
                this.restaurants.splice(index, 1);
              }
              
              // 从过滤后的列表中移除
              const filteredIndex = this.filteredRestaurants.findIndex(r => r.id === restaurant.id);
              if (filteredIndex !== -1) {
                this.filteredRestaurants.splice(filteredIndex, 1);
              }
              
              this.$message({
                message: '餐厅已成功删除',
                type: 'success'
              });
            }
          } catch (error) {
            console.error('删除餐厅失败:', error);
            this.$message.error('删除餐厅失败');
          } finally {
            this.loading = false;
          }
        }).catch(() => {
          // 取消删除操作
        });
      },
      
      handleImageSuccess(res, file) {
        // 处理不同格式的API响应
        if (res && res.url) {
          this.restaurantForm.imageUrl = res.url;
        } else if (res && res.data && res.data.url) {
          this.restaurantForm.imageUrl = res.data.url;
        } else if (res && typeof res === 'string') {
          // 如果直接返回了URL字符串
          this.restaurantForm.imageUrl = res;
        } else {
          // 在实际项目中，如果上传API尚未实现，可以使用本地文件URL
          const fileRaw = file ? file.raw : null;
          if (fileRaw) {
            this.restaurantForm.imageUrl = URL.createObjectURL(fileRaw);
            
            // 显示提示消息
            this.$message({
              type: 'warning',
              message: '上传API尚未完全实现，图片将仅在本次会话中可见',
              duration: 3000
            });
          }
        }
      },
      
      beforeImageUpload(file) {
        const isImage = file.type.indexOf('image/') === 0;
        const isLt2M = file.size / 1024 / 1024 < 2;
  
        if (!isImage) {
          this.$message.error('上传文件只能是图片格式!');
        }
        if (!isLt2M) {
          this.$message.error('上传图片大小不能超过 2MB!');
        }
        return isImage && isLt2M;
      },
      
      manageAreas(restaurant) {
        if (!restaurant || !restaurant.id) {
          this.$message.error('餐厅信息不完整，无法管理楼层');
          return;
        }
        
        // Set in Vuex for other components that still rely on it
        try {
          this.$store.dispatch('restaurant/setCurrentRestaurant', restaurant.id);
          
          // 跳转到楼层管理页面
          this.$router.push({
            name: 'RestaurantFloors',
            params: { restaurantId: restaurant.id.toString() }
          });
        } catch (error) {
          console.error('跳转到楼层管理页面失败:', error);
          this.$message.error('跳转到楼层管理页面失败，请重试');
        }
      },
      
      manageWindows(restaurant) {
        if (!restaurant || !restaurant.id) {
          this.$message.error('餐厅信息不完整，无法管理窗口');
          return;
        }
        
        // Set in Vuex for other components that still rely on it
        try {
          this.$store.dispatch('restaurant/setCurrentRestaurant', restaurant.id);
          
          // 跳转到窗口管理页面
          this.$router.push({
            name: 'RestaurantWindows',
            params: { restaurantId: restaurant.id.toString() }
          });
        } catch (error) {
          console.error('跳转到窗口管理页面失败:', error);
          this.$message.error('跳转到窗口管理页面失败，请重试');
        }
      },
      
      manageStaff(restaurant) {
        if (!restaurant || !restaurant.id) {
          this.$message.error('餐厅信息不完整，无法管理员工');
          return;
        }
        
        // 跳转到员工管理页面，并携带餐厅ID作为查询参数
        this.$router.push({
          name: 'Staff',
          query: { 
            restaurantId: restaurant.id.toString(),
            restaurantName: restaurant.name
          }
        });
      },
      
      exportRestaurantData(restaurant) {
        // 实现导出餐厅数据的逻辑
        this.loading = true;
        
        try {
          // 使用API导出餐厅数据
          restaurantAPI.exportRestaurantData(restaurant.id).then(response => {
            this.loading = false;
            
            if (response && response.data && response.data.exportUrl) {
              // 创建下载链接
              const link = document.createElement('a');
              link.href = response.data.exportUrl;
              link.download = `restaurant_${restaurant.id}_${restaurant.name}.json`;
              link.click();
              
              this.$notify({
                title: '导出成功',
                message: `已导出餐厅"${restaurant.name}"的数据`,
                type: 'success',
                position: 'bottom-right'
              });
            } else {
              // 模拟导出数据的过程 (如果API没有返回链接)
              setTimeout(() => {
                this.loading = false;
                
                // 创建导出的数据对象
                const exportData = {
                  basicInfo: {
                    id: restaurant.id,
                    name: restaurant.name,
                    location: restaurant.location,
                    floors: restaurant.floors,
                    areas: restaurant.areas,
                    windows: restaurant.windows,
                    staffCount: restaurant.staffCount,
                    status: this.formatStatus(restaurant.status),
                    openTime: restaurant.openTime,
                    closeTime: restaurant.closeTime,
                    description: restaurant.description
                  },
                  exportTime: new Date().toLocaleString(),
                  exportUser: '管理员'
                };
                
                // 将数据转换为JSON字符串
                const dataStr = JSON.stringify(exportData, null, 2);
                
                // 创建一个Blob对象
                const blob = new Blob([dataStr], { type: 'application/json' });
                
                // 创建下载链接
                const link = document.createElement('a');
                link.href = URL.createObjectURL(blob);
                link.download = `restaurant_${restaurant.id}_${restaurant.name}.json`;
                link.click();
                
                this.$notify({
                  title: '导出成功',
                  message: `已导出餐厅"${restaurant.name}"的数据`,
                  type: 'success',
                  position: 'bottom-right'
                });
              }, 800);
            }
          });
        } catch (error) {
          this.loading = false;
          console.error('导出餐厅数据失败:', error);
          this.$message.error('导出餐厅数据失败');
        }
      },
    }
  };
  </script>
  
  <style scoped>
  .restaurant-management {
    padding: 28px;
    background-color: #f8f9fb;
    min-height: calc(100vh - 60px);
  }
  
  /* 页面头部样式 */
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 28px;
    background-color: white;
    padding: 24px 30px;
    border-radius: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
    position: relative;
    overflow: hidden;
  }
  
  .page-header::after {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 4px;
    background: linear-gradient(90deg, #f5f0eb, rgb(152, 145, 138));
  }
  
  .header-left {
    display: flex;
    flex-direction: column;
  }
  
  .page-title {
    font-size: 28px;
    color: #3C4858;
    margin: 0;
    font-weight: 700;
    margin-bottom: 6px;
    letter-spacing: -0.5px;
  }
  
  .page-subtitle {
    font-size: 15px;
    color: #8492A6;
    margin: 0;
    font-weight: 400;
  }
  
  .add-btn {
    background: linear-gradient(145deg, #e9e3dc, #f6f3f0);
    border: none;
    font-weight: 600;
    padding: 12px 24px;
    font-size: 15px;
    border-radius: 8px;
    transition: all 0.3s cubic-bezier(0.2, 0, 0.05, 1);
    letter-spacing: 0.3px;
    height: auto;
  }
  
  .add-btn:hover, .add-btn:focus {
    background: linear-gradient(145deg, #FF8C32, #FF7730);
    transform: translateY(-2px);
    box-shadow: 0 6px 15px rgba(255, 140, 50, 0.3);
  }

  .add-btn:active {
    transform: translateY(0);
  }

  /* 加载中状态样式 */
  .loading-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 60px 0;
  }

  .loading-text {
    color: #8492A6;
    margin-top: 20px;
    font-weight: 500;
    font-size: 16px;
  }

  /* 筛选工具栏样式 */
  .filter-toolbar {
    background-color: white;
    padding: 20px 30px;
    border-radius: 12px;
    margin-bottom: 28px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
    transition: all 0.3s;
  }

  .filter-toolbar:hover {
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  }

  .filter-form {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 16px;
  }

  .filter-btn {
    background: linear-gradient(145deg, #FFFFFF, #F9FAFC);
    border: 1px solid #E0E6ED;
    color: #606266;
    transition: all 0.3s cubic-bezier(0.2, 0, 0.05, 1);
    padding: 12px 20px;
    height: auto;
    border-radius: 8px;
    font-weight: 600;
    letter-spacing: 0.5px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  }

  .filter-btn:hover, .filter-btn:focus {
    background: linear-gradient(145deg, #F2F6FC, #EDF2FC);
    color: #409EFF;
    transform: translateY(-2px);
    box-shadow: 0 6px 12px rgba(0, 0, 0, 0.08);
    border-color: #DCDFE6;
  }
  
  .filter-btn:active {
    transform: translateY(0);
    box-shadow: 0 3px 8px rgba(0, 0, 0, 0.08);
  }

  .reset-btn {
    background: linear-gradient(145deg, #f0f7ff, #e6f0fd);
    transition: all 0.3s cubic-bezier(0.2, 0, 0.05, 1);
    padding: 12px 20px;
    height: auto;
    font-weight: 500;
    border-radius: 8px;
    border: 1px solid rgba(52, 152, 219, 0.15);
    color: #3498DB;
  }

  .reset-btn:hover, .reset-btn:focus {
    background: linear-gradient(145deg, #e1f0ff, #d4e6f9);
    border-color: rgba(52, 152, 219, 0.3);
    color: #2980B9;
    transform: translateY(-2px);
    box-shadow: 0 4px 10px rgba(52, 152, 219, 0.15);
  }
  
  .reset-btn:active {
    transform: translateY(0);
    box-shadow: 0 2px 5px rgba(52, 152, 219, 0.1);
  }

  /* 统计卡片区域样式 */
  .stat-cards {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(270px, 1fr));
    gap: 24px;
    margin-bottom: 32px;
  }

  .stat-card {
    border-radius: 16px;
    overflow: hidden;
    display: flex;
    align-items: center;
    padding: 28px;
    border: none;
    position: relative;
  }

  .stat-card:hover {
    transform: none;
    box-shadow: none;
  }

  .stat-card:hover::after {
    opacity: 0;
  }

  .orange-card {
    background: linear-gradient(135deg, #fff 50%, rgba(255, 158, 44, 0.07) 100%);
    --accent-color: #f1ede9;
  }

  .green-card {
    background: linear-gradient(135deg, #fff 50%, rgba(38, 194, 129, 0.07) 100%);
    --accent-color: #26C281;
  }

  .blue-card {
    background: linear-gradient(135deg, #fff 50%, rgba(52, 152, 219, 0.07) 100%);
    --accent-color: #3498DB;
  }

  .purple-card {
    background: linear-gradient(135deg, #fff 50%, rgba(155, 89, 182, 0.07) 100%);
    --accent-color: #9B59B6;
  }

  .stat-icon {
    width: 64px;
    height: 64px;
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20px;
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
    position: relative;
    z-index: 1;
    overflow: hidden;
  }

  .stat-icon::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(255, 255, 255, 0.1);
    z-index: -1;
    transform: translateY(100%);
    transition: transform 0.4s;
  }

  .stat-card:hover .stat-icon::before {
    transform: translateY(100%);
  }

  .stat-icon i {
    font-size: 28px;
    color: white;
  }

  .stat-icon.orange {
    background: linear-gradient(145deg, #FF9E2C, #FF8C32);
  }

  .stat-icon.green {
    background: linear-gradient(145deg, #26C281, #22AA74);
  }

  .stat-icon.blue {
    background: linear-gradient(145deg, #3498DB, #2E86C1);
  }

  .stat-icon.purple {
    background: linear-gradient(145deg, #9B59B6, #8E44AD);
  }

  .stat-info {
    display: flex;
    flex-direction: column;
  }

  .stat-value {
    font-size: 32px;
    font-weight: bold;
    color: #3C4858;
    line-height: 1.2;
    margin-bottom: 4px;
  }

  .stat-label {
    font-size: 15px;
    color: #8492A6;
    margin-top: 4px;
  }
  
  /* 餐厅卡片样式 */
  .restaurant-cards {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
    gap: 28px;
    margin-bottom: 32px;
  }
  
  .restaurant-card {
    border-radius: 20px;
    overflow: hidden;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
    border: none;
    position: relative;
    background: white;
  }
  
  .restaurant-card:hover {
    transform: none;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  }

  .closed-restaurant {
    opacity: 0.85;
  }

  .closed-restaurant::after {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(240, 242, 245, 0.3);
    z-index: 2;
    pointer-events: none;
    border-radius: 20px;
  }

  .renovation-restaurant::before {
    content: "";
    position: absolute;
    top: 0;
    right: 0;
    width: 80px;
    height: 80px;
    background: linear-gradient(135deg, transparent 50%, rgba(243, 156, 18, 0.9) 50%);
    z-index: 10;
    border-radius: 0 20px 0 0;
  }

  .renovation-restaurant::after {
    content: "\e6da";
    font-family: element-icons!important;
    position: absolute;
    top: 12px;
    right: 12px;
    color: white;
    font-size: 16px;
    z-index: 11;
    transform: rotate(45deg);
    font-weight: bold;
  }
  
  .restaurant-header {
    height: 200px;
    background-size: cover;
    background-position: center;
    position: relative;
    overflow: hidden;
  }

  .restaurant-card:hover .restaurant-header {
    height: 200px;
  }
  
  .restaurant-overlay {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    padding: 25px 20px 20px;
    background: linear-gradient(to top, rgba(0, 0, 0, 0.8), rgba(0, 0, 0, 0.3) 80%, transparent);
    color: white;
  }
  
  .restaurant-name {
    margin: 0 0 8px 0;
    font-size: 24px;
    font-weight: 700;
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.4);
    letter-spacing: -0.3px;
  }
  
  .restaurant-card:hover .restaurant-name {
    transform: none;
  }
  
  .restaurant-location {
    font-size: 14px;
    opacity: 0.9;
    margin-bottom: 6px;
    display: flex;
    align-items: center;
    text-shadow: 0 1px 2px rgba(0, 0, 0, 0.4);
  }

  .restaurant-location i {
    margin-right: 8px;
  }

  .restaurant-status-tag {
    position: absolute;
    top: 15px;
    right: 15px;
    font-weight: 600;
    box-shadow: 0 3px 8px rgba(0, 0, 0, 0.2);
    border: none;
    padding: 5px 12px;
    font-size: 12px;
    letter-spacing: 0.5px;
    backdrop-filter: blur(2px);
    -webkit-backdrop-filter: blur(2px);
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 5px;
  }

  .restaurant-card:hover .restaurant-status-tag {
    transform: none;
  }

  .restaurant-content {
    padding: 20px;
    background-color: white;
    border-bottom-left-radius: 20px;
    border-bottom-right-radius: 20px;
  }
  
  .restaurant-info {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px;
    margin-bottom: 20px;
  }
  
  .info-item {
    display: flex;
    align-items: center;
    font-size: 14px;
    color: #3C4858;
    font-weight: 500;
    transition: color 0.2s ease;
  }
  
  .info-item:hover {
    color: #FF9E2C;
  }
  
  .info-item i {
    margin-right: 10px;
    font-size: 16px;
    background: linear-gradient(145deg, #FF9E2C, #FF8C32);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    padding: 1px;
  }

  .restaurant-description {
    margin-bottom: 20px;
    padding: 15px;
    background-color: #f8f9fb;
    border-radius: 10px;
    border-left: 3px solid #FF9E2C;
    transition: background-color 0.3s ease;
  }
  
  .restaurant-description:hover {
    background-color: #f4f6fa;
  }

  .description-text {
    margin: 0;
    font-size: 14px;
    color: #5D6D7E;
    line-height: 1.6;
  }
  
  .restaurant-actions {
    border-top: 1px solid #EEF2F7;
    padding-top: 20px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
  }

  .action-btn {
    margin-right: 16px;
    transition: color 0.2s ease, transform 0.2s ease;
    font-size: 14px;
    font-weight: 500;
    padding: 6px 2px;
    color: #3C4858;
    position: relative;
  }
  
  .action-btn::before {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    width: 0;
    height: 2px;
    background: #e0dcd7;
    transition: width 0.2s ease;
  }

  .action-btn:hover {
    color: #FF9E2C;
    transform: translateY(-2px);
  }

  .action-btn:hover::before {
    width: 100%;
  }

  .action-btn i {
    margin-right: 6px;
    font-size: 15px;
  }

  .el-dropdown-link {
    cursor: pointer;
    color: #3498DB;
    font-size: 15px;
    transition: all 0.3s;
    font-weight: 500;
    display: flex;
    align-items: center;
    padding: 8px 4px;
    position: relative;
  }
  
  .el-dropdown-link::before {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    width: 0;
    height: 2px;
    background: linear-gradient(90deg, #3498DB, transparent);
    transition: width 0.3s ease;
  }

  .el-dropdown-link:hover {
    color: #FF9E2C;
  }
  
  .el-dropdown-link:hover::before {
    width: 100%;
    background: linear-gradient(90deg, #FF9E2C, transparent);
  }

  .el-dropdown-link i {
    margin-left: 6px;
    transition: transform 0.3s;
  }
  
  .el-dropdown-link:hover i {
    transform: rotate(180deg);
  }

  .danger-item {
    color: #E74C3C;
  }

  /* 分页容器 */
  .pagination-container {
    display: flex;
    justify-content: center;
    margin-top: 40px;
    margin-bottom: 20px;
  }

  :deep(.el-pagination) {
    padding: 14px 20px;
    background: white;
    border-radius: 10px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  }

  :deep(.el-pagination .btn-prev),
  :deep(.el-pagination .btn-next) {
    background: #f8f9fb;
    border-radius: 6px;
    margin: 0 4px;
  }

  :deep(.el-pager li) {
    background: #f8f9fb;
    border-radius: 6px;
    margin: 0 4px;
    font-weight: 500;
    transition: all 0.3s;
  }

  :deep(.el-pager li.active) {
    background: #f8f5f2;
    color: white;
  }

  :deep(.el-pager li:hover) {
    color: #FF9E2C;
  }

  :deep(.el-pager li.active:hover) {
    color: white;
  }
  
  /* 图片上传样式 */
  .restaurant-image-uploader {
    border: 2px dashed #E0E6ED;
    border-radius: 12px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    width: 200px;
    height: 200px;
    transition: all 0.3s;
  }
  
  .restaurant-image-uploader:hover {
    border-color: #FF9E2C;
    background-color: #FFF5EC;
  }

  .upload-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
  }
  
  .restaurant-image-uploader-icon {
    font-size: 32px;
    color: #8492A6;
    margin-bottom: 12px;
  }

  .upload-text {
    font-size: 14px;
    color: #8492A6;
    font-weight: 500;
  }

  .upload-tip {
    font-size: 12px;
    color: #8492A6;
    margin-top: 10px;
  }
  
  .restaurant-image {
    width: 100%;
    height: 100%;
    display: block;
    object-fit: cover;
  }

  /* 自定义对话框样式 */
  :deep(.restaurant-dialog) {
    border-radius: 16px;
    overflow: hidden;
  }

  :deep(.details-dialog) {
    border-radius: 16px;
    overflow: hidden;
  }

  :deep(.el-dialog__header) {
    background-color: #f8f9fb;
    padding: 20px 24px;
    border-bottom: 1px solid #EEF2F7;
    position: relative;
  }

  :deep(.el-dialog__header::after) {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 4px;
    background: linear-gradient(90deg, #FF9E2C, #FFB766);
  }

  :deep(.el-dialog__title) {
    font-weight: 700;
    color: #3C4858;
    font-size: 18px;
  }

  :deep(.el-dialog__body) {
    padding: 30px;
  }

  :deep(.el-dialog__footer) {
    padding: 16px 24px;
    border-top: 1px solid #EEF2F7;
  }

  :deep(.el-form-item__label) {
    font-weight: 600;
    color: #3C4858;
  }

  :deep(.el-input__inner),
  :deep(.el-textarea__inner) {
    border-radius: 8px;
    border-color: #E0E6ED;
    padding: 12px;
    transition: all 0.3s;
  }

  :deep(.el-input__inner:focus),
  :deep(.el-textarea__inner:focus) {
    border-color: #FF9E2C;
    box-shadow: 0 0 0 2px rgba(255, 158, 44, 0.2);
  }

  :deep(.el-input-number__decrease),
  :deep(.el-input-number__increase) {
    border-radius: 4px;
    background: #f8f9fb;
  }

  /* 详情页样式 */
  .restaurant-details {
    color: #3C4858;
  }

  .details-header {
    display: flex;
    margin-bottom: 30px;
    gap: 28px;
  }

  .detail-image {
    width: 240px;
    height: 180px;
    overflow: hidden;
    border-radius: 16px;
    flex-shrink: 0;
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
    position: relative;
  }

  .detail-image::after {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: linear-gradient(145deg, rgba(255, 158, 44, 0.2), transparent);
    pointer-events: none;
  }

  .detail-image img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .detail-image:hover img {
    transform: none;
  }

  .detail-basic {
    flex: 1;
  }

  .detail-name {
    font-size: 28px;
    margin: 0 0 24px 0;
    color: #3C4858;
    font-weight: 700;
    letter-spacing: -0.5px;
  }

  .detail-item {
    margin-bottom: 16px;
    font-size: 15px;
    display: flex;
    align-items: center;
  }

  .detail-label {
    color: #8492A6;
    margin-right: 10px;
    display: flex;
    align-items: center;
    font-weight: 500;
  }

  .detail-label i {
    margin-right: 8px;
  }

  .details-info {
    margin-bottom: 32px;
  }

  .detail-section {
    margin-bottom: 28px;
  }

  .section-title {
    font-size: 20px;
    font-weight: 700;
    margin: 0 0 20px 0;
    color: #3C4858;
    border-left: 4px solid #e6ded5;
    padding-left: 14px;
    display: flex;
    align-items: center;
  }

  .detail-description {
    color: #5D6D7E;
    line-height: 1.8;
    margin: 0;
    padding: 20px;
    background-color: #f8f9fb;
    border-radius: 12px;
    border-left: 3px solid #FF9E2C;
  }

  .detail-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 20px;
  }

  .detail-grid-item {
    display: flex;
    align-items: center;
    background-color: #f8f9fb;
    border-radius: 12px;
    padding: 18px;
    border: 1px solid #EEF2F7;
  }

  .detail-grid-item:hover {
    background-color: #f8f9fb;
    box-shadow: none;
    transform: none;
    border-color: #EEF2F7;
  }

  .detail-grid-item i {
    font-size: 30px;
    color: #FF9E2C;
    margin-right: 16px;
  }

  .grid-info {
    flex: 1;
  }

  .grid-value {
    font-size: 22px;
    font-weight: bold;
    color: #3C4858;
  }

  .grid-label {
    font-size: 13px;
    color: #8492A6;
    margin-top: 4px;
    font-weight: 500;
  }

  .detail-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
  }
  
  .detail-actions .el-button {
    padding: 12px 24px;
    border-radius: 8px;
    font-weight: 600;
    transition: all 0.3s cubic-bezier(0.2, 0, 0.05, 1);
  }
  
  .detail-actions .el-button:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
  }

  /* 修复Element UI样式问题 - 状态颜色系统 */
  :deep(.el-button--primary) {
    background: linear-gradient(145deg, #FF9E2C, #FF8C32);
    border: none;
  }

  :deep(.el-button--primary:hover), :deep(.el-button--primary:focus) {
    background: linear-gradient(145deg, #FF8C32, #FF7730);
    box-shadow: 0 6px 15px rgba(255, 140, 50, 0.3);
  }

  :deep(.el-button--success) {
    background: linear-gradient(145deg, #26C281, #22AA74);
    border: none;
  }

  :deep(.el-button--success:hover), :deep(.el-button--success:focus) {
    background: linear-gradient(145deg, #22AA74, #1E9567);
    box-shadow: 0 6px 15px rgba(38, 194, 129, 0.3);
  }
  
  :deep(.el-button--warning) {
    background: linear-gradient(145deg, #F39C12, #E67E22);
    border: none;
  }

  :deep(.el-button--warning:hover), :deep(.el-button--warning:focus) {
    background: linear-gradient(145deg, #E67E22, #D35400);
    box-shadow: 0 6px 15px rgba(243, 156, 18, 0.3);
  }

  :deep(.el-button--info) {
    background: linear-gradient(145deg, #7F8C8D, #6c7879);
    border: none;
  }

  :deep(.el-button--info:hover), :deep(.el-button--info:focus) {
    background: linear-gradient(145deg, #6c7879, #5a6363);
    box-shadow: 0 6px 15px rgba(127, 140, 141, 0.3);
  }

  :deep(.el-button--danger) {
    background: linear-gradient(145deg, #E74C3C, #C0392B);
    border: none;
  }

  :deep(.el-button--danger:hover), :deep(.el-button--danger:focus) {
    background: linear-gradient(145deg, #C0392B, #A93226);
    box-shadow: 0 6px 15px rgba(231, 76, 60, 0.3);
  }

  /* 标签颜色系统 - 状态差异化 */
  :deep(.el-tag) {
    border: none;
    font-weight: 600;
    border-radius: 6px;
    padding: 0 10px;
    height: 24px;
    line-height: 24px;
  }

  :deep(.el-tag--dark.el-tag--success) {
    background: linear-gradient(145deg, #26C281, #22AA74);
  }

  :deep(.el-tag--dark.el-tag--info) {
    background: linear-gradient(145deg, #7F8C8D, #6c7879);
  }

  :deep(.el-tag--dark.el-tag--warning) {
    background: linear-gradient(145deg, #F39C12, #E67E22);
  }

  :deep(.el-tag--dark.el-tag--danger) {
    background: linear-gradient(145deg, #E74C3C, #C0392B);
  }

  /* 响应式调整 */
  @media (max-width: 992px) {
    .restaurant-cards {
      grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    }
    
    .stat-cards {
      grid-template-columns: repeat(2, 1fr);
    }
  }

  @media (max-width: 768px) {
    .restaurant-management {
      padding: 20px;
    }
    
    .restaurant-cards {
      grid-template-columns: 1fr;
    }
    
    .stat-cards {
      grid-template-columns: 1fr;
    }
    
    .details-header {
      flex-direction: column;
    }
    
    .detail-image {
      width: 100%;
      height: 200px;
    }

    .page-header {
      flex-direction: column;
      align-items: flex-start;
    }

    .add-btn {
      margin-top: 16px;
      width: 100%;
    }
    
    .page-title {
      font-size: 24px;
    }
    
    .filter-form {
      flex-direction: column;
      align-items: stretch;
    }
    
    .filter-form .el-form-item {
      margin-right: 0;
      margin-bottom: 12px;
      width: 100%;
    }
  }
  </style>