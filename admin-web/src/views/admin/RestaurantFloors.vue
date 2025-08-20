<template>
  <div class="floor-management">
    <div class="page-header">
      <div class="header-left">
        <el-button @click="goBack" class="back-btn">
          <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
        <h1 class="page-title">{{ restaurantName }} - 楼层管理</h1>
      </div>
      <el-button type="primary" @click="showAddDialog" class="add-btn">
        <el-icon><Plus /></el-icon> 添加楼层
      </el-button>
    </div>

    <!-- 页面内容 -->
    <div class="page-content">
      <el-empty v-if="floors.length === 0" description="暂无楼层数据，请添加楼层"></el-empty>
      
      <!-- 楼层信息卡片 -->
      <div v-else class="floor-cards">
        <el-card v-for="floor in floors" :key="floor.id" class="floor-card">
          <div class="floor-card-header">
            <div class="floor-icon" :style="{ backgroundColor: getRandomColor(floor.id) }">
              {{ floor.name.substr(0, 1) }}
            </div>
            <div class="floor-info">
              <h3 class="floor-name">{{ floor.name }}</h3>
              <div class="floor-meta">
                <span class="floor-number">
                  <el-icon><OfficeBuilding /></el-icon> {{ floor.level }}楼
                </span>
                <span class="floor-capacity" v-if="floor.capacity">
                  <el-icon><User /></el-icon> 容纳 {{ floor.capacity }} 人
                </span>
              </div>
            </div>
          </div>
          
          <div class="floor-details">
            <div class="detail-item">
              <span class="detail-label">开放状态：</span>
              <el-tag :type="floor.status === 'open' ? 'success' : 'danger'" size="small">
                {{ floor.status === 'open' ? '开放中' : '已关闭' }}
              </el-tag>
            </div>
            <div class="detail-item">
              <span class="detail-label">窗口数量：</span>
              <span class="detail-value">{{ floor.windowCount }} 个</span>
            </div>
            <div class="detail-item" v-if="floor.type">
              <span class="detail-label">楼层类型：</span>
              <span class="detail-value">{{ formatFloorType(floor.type) }}</span>
            </div>
            <div class="detail-item detail-description">
              <span class="detail-label">楼层说明：</span>
              <span class="detail-value">{{ floor.description || '暂无说明' }}</span>
            </div>
          </div>
          
          <div class="floor-actions">
            <el-button link @click="editFloor(floor)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button link :disabled="floor.windowCount > 0" @click="confirmDelete(floor)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
            <el-button link @click="toggleFloorStatus(floor)">
              <el-icon><component :is="floor.status === 'open' ? 'Close' : 'Check'" /></el-icon>
              {{ floor.status === 'open' ? '关闭' : '开放' }}
            </el-button>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 添加/编辑楼层对话框 -->
    <el-dialog 
      :title="dialogType === 'add' ? '添加楼层' : '编辑楼层'" 
      v-model="dialogVisible"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="floorForm" :rules="rules" ref="floorForm" label-width="100px">
        <el-form-item label="楼层名称" prop="name">
          <el-input v-model="floorForm.name" placeholder="请输入楼层名称"></el-input>
        </el-form-item>
        <el-form-item label="楼层层数" prop="level">
          <el-input-number v-model="floorForm.level" :min="1" :max="10" label="楼层"></el-input-number>
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="floorForm.capacity" :min="1" :max="1000" label="容纳人数"></el-input-number>
        </el-form-item>
        <el-form-item label="楼层类型" prop="type" v-if="showTypeField">
          <el-select v-model="floorForm.type" placeholder="请选择楼层类型">
            <el-option label="普通就餐区" value="dining"></el-option>
            <el-option label="自助餐区" value="buffet"></el-option>
            <el-option label="快餐区" value="fastfood"></el-option>
            <el-option label="教工食堂" value="teacher"></el-option>
            <el-option label="特色餐区" value="special"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="开放状态" prop="status">
          <el-radio-group v-model="floorForm.status">
            <el-radio value="open">开放</el-radio>
            <el-radio value="closed">关闭</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="楼层说明">
          <el-input type="textarea" v-model="floorForm.description" :rows="3" placeholder="请输入楼层说明"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitFloorForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { 
  ArrowLeft, 
  Plus, 
  Edit, 
  Delete, 
  Check, 
  Close, 
  OfficeBuilding, 
  User 
} from '@element-plus/icons-vue';
import { mapState } from 'vuex';
import { restaurantAPI } from '@/api/restaurant';

export default {
  name: 'RestaurantFloors',
  components: {
    ArrowLeft,
    Plus,
    Edit,
    Delete,
    Check,
    Close,
    OfficeBuilding,
    User
  },
  data() {
    return {
      restaurantId: null,
      restaurantName: '未知餐厅',
      restaurantInfo: {}, // 餐厅信息，包含floors字段
      floors: [],
      dialogVisible: false,
      dialogType: 'add', // 'add' 或 'edit'
      floorForm: {
        id: null,
        name: '',
        level: 1,
        capacity: 200,
        status: 'open',
        type: '',
        windowCount: 0,
        description: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入楼层名称', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
        ],
        level: [
          { required: true, message: '请输入楼层', trigger: 'blur' },
          { validator: this.validateLevel, trigger: 'blur' }
        ],
        capacity: [
          { required: true, message: '请输入容纳人数', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择开放状态', trigger: 'change' }
        ]
      },
      colorCache: {}, // 用于缓存楼层颜色
      showTypeField: false, // 是否显示楼层类型字段
      loading: false, // 加载状态
    };
  },
  computed: {
    ...mapState('restaurant', ['currentRestaurantId']),
  },
  async created() {
    // 从路由参数获取餐厅ID
    const routeId = this.$route.params.restaurantId;
    this.restaurantId = routeId ? parseInt(routeId) : this.currentRestaurantId;
    
    if (!this.restaurantId) {
      this.$message.error('无法获取餐厅ID，请返回餐厅列表重试');
      this.$router.push({ name: 'RestaurantManagement' });
      return;
    }
    
    // 获取餐厅信息以显示餐厅名称
    await this.getRestaurantInfo();
    
    // 获取楼层列表
    await this.getFloorList();
    
    // 根据不同餐厅，决定是否显示楼层类型字段
    this.showTypeField = [2, 5].includes(this.restaurantId); // 沁园餐厅和仲园餐厅显示类型
  },
  methods: {
    goBack() {
      this.$router.push({ name: 'RestaurantManagement' });
    },
    
    // 获取餐厅信息
    async getRestaurantInfo() {
      try {
        if (!this.restaurantId) {
          this.$message.error('餐厅ID不存在');
          this.goBack();
          return;
        }
        
        const response = await restaurantAPI.getRestaurantById(this.restaurantId);
        if (response && response.data) {
          this.restaurantInfo = response.data;
          this.restaurantName = response.data.name;
        } else {
          this.$message.warning('未找到餐厅信息');
          this.restaurantName = '未知餐厅';
          this.restaurantInfo = {};
        }
      } catch (error) {
        console.error('获取餐厅信息失败:', error);
        this.$message.error('获取餐厅信息失败');
        this.restaurantName = '未知餐厅';
      }
    },
    
    async getFloorList() {
      this.loading = true;
      try {
        if (!this.restaurantId) {
          this.$message.error('餐厅ID不存在，无法获取楼层列表');
          this.floors = [];
          return;
        }
        
        const response = await restaurantAPI.getFloors(this.restaurantId);
        if (response && response.data) {
          this.floors = Array.isArray(response.data) ? response.data : [];
          if (this.floors.length === 0) {
            this.$message.info('该餐厅暂无楼层数据');
          }
        } else {
          this.floors = [];
          this.$message.warning('获取楼层列表返回数据为空');
        }
      } catch (error) {
        console.error('获取楼层列表失败:', error);
        this.$message.error('获取楼层列表失败: ' + (error.message || '未知错误'));
        this.floors = [];
      } finally {
        this.loading = false;
      }
    },
    
    async showAddDialog() {
      this.dialogType = 'add';
      this.floorForm = {
        id: null,
        name: '',
        level: 1,
        capacity: 200,
        status: 'open',
        type: '',
        windowCount: 0,
        description: ''
      };
      
      // 获取已使用的楼层级别，自动建议下一个可用的level
      try {
        const response = await restaurantAPI.getUsedLevels(this.restaurantId);
        if (response && response.data) {
          const usedLevels = response.data;
          // 找到下一个可用的level（从1开始递增）
          let nextLevel = 1;
          while (usedLevels.includes(nextLevel)) {
            nextLevel++;
          }
          this.floorForm.level = nextLevel;
        }
      } catch (error) {
        console.error('获取已用楼层级别失败:', error);
        // 如果获取失败，使用默认值1
        this.floorForm.level = 1;
      }
      
      this.dialogVisible = true;
    },
    
    editFloor(floor) {
      this.dialogType = 'edit';
      this.floorForm = { ...floor };
      this.dialogVisible = true;
    },
    
    async submitFloorForm() {
      this.$refs.floorForm.validate(async valid => {
        if (valid) {
          try {
            this.loading = true;
            
            if (this.dialogType === 'add') {
              // 添加新楼层
              const response = await restaurantAPI.createFloor(this.restaurantId, this.floorForm);
              if (response && response.data) {
                this.$message.success('添加楼层成功');
              }
            } else {
              // 更新楼层信息
              const response = await restaurantAPI.updateFloor(
                this.restaurantId, 
                this.floorForm.id, 
                this.floorForm
              );
              if (response && response.data) {
                this.$message.success('更新楼层信息成功');
              }
            }
            
            // 重新获取楼层列表
            await this.getFloorList();
            this.dialogVisible = false;
                      } catch (error) {
            console.error('保存楼层信息失败:', error);
            
            // 处理重复level的错误信息
            let errorMessage = '保存楼层信息失败';
            if (error.response && error.response.data && error.response.data.message) {
              const backendMessage = error.response.data.message;
              if (backendMessage.includes('已存在') && backendMessage.includes('楼')) {
                errorMessage = backendMessage;
              } else {
                errorMessage = '保存楼层信息失败: ' + backendMessage;
              }
            } else if (error.message) {
              errorMessage = '保存楼层信息失败: ' + error.message;
            }
            
            this.$message.error(errorMessage);
          } finally {
            this.loading = false;
          }
        }
      });
    },
    
    confirmDelete(floor) {
      if (floor.windowCount > 0) {
        this.$message.warning('该楼层包含窗口，无法删除');
        return;
      }
      
      this.$confirm(`确认删除楼层"${floor.name}"吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          this.loading = true;
          const response = await restaurantAPI.deleteFloor(this.restaurantId, floor.id);
          if (response) {
            this.$message.success('删除楼层成功');
            // 重新获取楼层列表
            await this.getFloorList();
          }
        } catch (error) {
          console.error('删除楼层失败:', error);
          this.$message.error('删除楼层失败');
        } finally {
          this.loading = false;
        }
      }).catch(() => {
        // 取消删除操作
      });
    },
    
    // 验证楼层级别是否超过餐厅设定的楼层数
    validateLevel(rule, value, callback) {
      if (!value) {
        callback(new Error('请输入楼层级别'));
        return;
      }
      
      const level = parseInt(value);
      if (isNaN(level) || level <= 0) {
        callback(new Error('楼层级别必须为正整数'));
        return;
      }
      
      // 检查是否超过餐厅设定的楼层数
      if (this.restaurantInfo.floors && level > this.restaurantInfo.floors) {
        callback(new Error(`楼层级别不能超过餐厅设定的楼层数(${this.restaurantInfo.floors}楼)`));
        return;
      }
      
      callback();
    },
    
    async toggleFloorStatus(floor) {
      try {
        this.loading = true;
        const newStatus = floor.status === 'open' ? 'closed' : 'open';
        
        const response = await restaurantAPI.toggleFloorStatus(
          this.restaurantId,
          floor.id,
          newStatus
        );
        
        if (response && response.data) {
          this.$message.success(`楼层已${newStatus === 'open' ? '开放' : '关闭'}`);
          
          // 重新获取楼层列表
          await this.getFloorList();
        }
      } catch (error) {
        console.error('切换楼层状态失败:', error);
        this.$message.error('切换楼层状态失败');
      } finally {
        this.loading = false;
      }
    },
    
    formatFloorType(type) {
      const typeMap = {
        dining: '普通就餐区',
        buffet: '自助餐区',
        fastfood: '快餐区',
        teacher: '教工食堂',
        special: '特色餐区'
      };
      return typeMap[type] || type;
    },
    
    getRandomColor(id) {
      // 为每个楼层生成固定的颜色
      if (this.colorCache[id]) {
        return this.colorCache[id];
      }
      
      // 预定义的柔和颜色
      const colors = [
        '#FF9E2C', // 主题色
        '#42B983', // 绿色
        '#409EFF', // 蓝色
        '#F56C6C', // 红色
        '#E6A23C', // 黄色
        '#909399', // 灰色
        '#6B7FD7', // 紫蓝
        '#67C23A', // 绿色
        '#FF7046', // 橙红
        '#9370DB'  // 紫色
      ];
      
      const color = colors[id % colors.length];
      this.colorCache[id] = color;
      return color;
    }
  }
};
</script>

<style scoped>
.floor-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: center;
}

.back-btn {
  margin-right: 16px;
}

.page-title {
  font-size: 22px;
  color: #304156;
  margin: 0;
  font-weight: 600;
}

.add-btn {
  background-color: #FF9E2C;
  border-color: #FF9E2C;
}

.add-btn:hover, .add-btn:focus {
  background-color: #f08c1a;
  border-color: #f08c1a;
}

.page-content {
  min-height: 400px;
}

.floor-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
}

.floor-card {
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
}

.floor-card:hover {
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-4px);
}

.floor-card-header {
  display: flex;
  align-items: center;
  padding-bottom: 14px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 14px;
}

.floor-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
  color: white;
  margin-right: 16px;
}

.floor-info {
  flex: 1;
}

.floor-name {
  margin: 0 0 6px 0;
  font-size: 18px;
}

.floor-meta {
  display: flex;
  gap: 12px;
  font-size: 14px;
  color: #606266;
}

.floor-number i, .floor-capacity i {
  margin-right: 4px;
}

.floor-details {
  margin-bottom: 16px;
}

.detail-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
}

.detail-label {
  color: #909399;
  min-width: 80px;
}

.detail-value {
  color: #606266;
}

.detail-description {
  align-items: flex-start;
}

.floor-actions {
  border-top: 1px solid #ebeef5;
  padding-top: 12px;
  display: flex;
  justify-content: flex-end;
}

.floor-actions .el-button {
  margin-left: 12px;
}

.el-button.is-disabled {
  color: #c0c4cc;
  background-color: transparent;
  border-color: transparent;
}
</style> 