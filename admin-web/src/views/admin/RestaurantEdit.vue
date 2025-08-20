<template>
    <div class="restaurant-edit">
      <div class="page-header">
        <div class="header-left">
          <h1 class="page-title">{{ isNewRestaurant ? '添加餐厅' : '编辑餐厅' }}</h1>
          <p class="page-subtitle">{{ isNewRestaurant ? '添加新的餐厅信息' : `编辑 "${restaurantForm.name}" 餐厅信息` }}</p>
        </div>
        <div class="header-actions">
          <el-button @click="goBack" plain>
            <el-icon><ArrowLeft /></el-icon> 返回列表
          </el-button>
          <el-button type="primary" @click="submitRestaurantForm" :loading="submitLoading">
            <el-icon><Check /></el-icon> 保存餐厅信息
          </el-button>
        </div>
      </div>
  
      <!-- 表单卡片 -->
      <el-card class="form-card">
        <el-form :model="restaurantForm" :rules="rules" ref="restaurantForm" label-width="100px" class="restaurant-form">
          <el-row :gutter="30">
            <el-col :xs="24" :sm="24" :md="14" :lg="16">
              <!-- 基础信息 -->
              <div class="form-section">
                <h3 class="section-title">基础信息</h3>
                
                <el-form-item label="餐厅名称" prop="name">
                  <el-input v-model="restaurantForm.name" placeholder="请输入餐厅名称"></el-input>
                </el-form-item>
                
                <el-form-item label="餐厅位置" prop="location">
                  <el-input v-model="restaurantForm.location" placeholder="请输入餐厅位置"></el-input>
                </el-form-item>
                
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="楼层数" prop="floors">
                      <el-input-number v-model="restaurantForm.floors" :min="1" :max="10" controls-position="right" style="width: 100%"></el-input-number>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="状态" prop="status">
                      <el-select v-model="restaurantForm.status" placeholder="请选择状态" style="width: 100%">
                        <el-option label="正常营业" value="open"></el-option>
                        <el-option label="临时关闭" value="closed"></el-option>
                        <el-option label="装修中" value="renovation"></el-option>
                      </el-select>
                    </el-form-item>
                  </el-col>
                </el-row>
                
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="开始时间" prop="openTime">
                      <el-time-picker
                        v-model="restaurantForm.openTime"
                        placeholder="开始时间"
                        format="HH:mm"
                        style="width: 100%">
                      </el-time-picker>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="结束时间" prop="closeTime">
                      <el-time-picker
                        v-model="restaurantForm.closeTime"
                        placeholder="结束时间"
                        format="HH:mm"
                        style="width: 100%">
                      </el-time-picker>
                    </el-form-item>
                  </el-col>
                </el-row>
                
                <el-form-item label="餐厅介绍" prop="description">
                  <el-input v-model="restaurantForm.description" type="textarea" :rows="4" placeholder="请输入餐厅介绍"></el-input>
                </el-form-item>
              </div>
              
              <!-- 统计信息 -->
              <div v-if="!isNewRestaurant" class="form-section">
                <h3 class="section-title">统计信息</h3>
                <div class="stats-grid">
                  <div class="stat-item">
                    <el-icon><Grid /></el-icon>
                    <div class="stat-content">
                      <div class="stat-value">{{ restaurantForm.areas || 0 }}</div>
                      <div class="stat-label">区域数</div>
                    </div>
                  </div>
                  <div class="stat-item">
                    <el-icon><ShoppingBag /></el-icon>
                    <div class="stat-content">
                      <div class="stat-value">{{ restaurantForm.windows || 0 }}</div>
                      <div class="stat-label">窗口数</div>
                    </div>
                  </div>
                  <div class="stat-item">
                    <el-icon><User /></el-icon>
                    <div class="stat-content">
                      <div class="stat-value">{{ restaurantForm.staffCount || 0 }}</div>
                      <div class="stat-label">员工数</div>
                    </div>
                  </div>
                </div>
              </div>
            </el-col>
            
            <el-col :xs="24" :sm="24" :md="10" :lg="8">
              <!-- 图片上传区 -->
              <div class="form-section">
                <h3 class="section-title">餐厅图片</h3>
                <el-form-item prop="imageUrl">
                  <div 
                    class="restaurant-image-uploader" 
                    @click="triggerFileSelect">
                    <img v-if="restaurantForm.imageUrl" :src="restaurantForm.imageUrl" class="restaurant-image">
                    <div v-else class="upload-placeholder">
                      <el-icon class="upload-icon"><Plus /></el-icon>
                      <span class="upload-text">点击上传餐厅图片</span>
                    </div>
                    <!-- 隐藏的文件输入框 -->
                    <input
                      type="file"
                      ref="fileInput"
                      style="display: none"
                      accept="image/jpeg,image/png,image/jpg"
                      @change="handleFileChange"
                    />
                  </div>
                  <div class="upload-tip">支持 JPG、PNG 格式，文件大小不超过 2MB</div>
                  
                  <!-- 添加同步状态显示 -->
                  <div v-if="imageSyncStatus" class="sync-status" :class="imageSyncStatus.status">
                    <el-icon v-if="imageSyncStatus.status === 'synced'"><Check /></el-icon>
                    <el-icon v-else-if="imageSyncStatus.status === 'syncing'"><Loading /></el-icon>
                    <el-icon v-else><Connection /></el-icon>
                    <span>{{ imageSyncStatus.message }}</span>
                  </div>
                </el-form-item>
              </div>
              
              <!-- 关联操作区 -->
              <div v-if="!isNewRestaurant" class="form-section">
                <h3 class="section-title">快捷操作</h3>
                <div class="quick-actions">
                  <el-button type="primary" @click="manageAreas" class="action-btn">
                    <el-icon><Grid /></el-icon> 楼层管理
                  </el-button>
                  <el-button type="success" @click="manageWindows" class="action-btn">
                    <el-icon><ShoppingBag /></el-icon> 窗口管理
                  </el-button>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-form>
      </el-card>
      
      <!-- 底部操作栏 -->
      <div class="bottom-actions">
        <el-button @click="goBack" plain>取消</el-button>
        <el-button type="primary" @click="submitRestaurantForm" :loading="submitLoading">保存餐厅信息</el-button>
      </div>
    </div>
  </template>
  
  <script>
  import { 
    ArrowLeft, 
    Check,
    Grid, 
    ShoppingBag, 
    User, 
    Plus, 
    Connection,
    Loading
  } from '@element-plus/icons-vue';
  import { restaurantAPI } from '@/api/restaurant';
  
  export default {
    name: 'RestaurantEdit',
    components: {
      ArrowLeft,
      Check,
      Grid,
      ShoppingBag,
      User,
      Plus,
      Connection,
      Loading
    },
    data() {
      return {
        restaurantId: null,
        isNewRestaurant: true,
        submitLoading: false,
        imageSyncStatus: null,
        restaurantForm: {
          id: null,
          name: '',
          location: '',
          imageUrl: '',
          floors: 1,
          areas: 0,
          windows: 0,
          staffCount: 0,
          openTime: null,
          closeTime: null,
          status: 'open',
          description: ''
        },
        defaultImage: 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI2MDAiIGhlaWdodD0iNDAwIiBmaWxsPSIjRkY5RTJDIj48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSIjRkY5RTJDIj48L3JlY3Q+PHRleHQgeD0iNTAlIiB5PSI1MCUiIGRvbWluYW50LWJhc2VsaW5lPSJtaWRkbGUiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZvbnQtZmFtaWx5PSJBcmlhbCwgc2Fucy1zZXJpZiIgZm9udC1zaXplPSIyNHB4IiBmaWxsPSIjRkZGRkZGIj7ppJDljoXlm77niYc8L3RleHQ+PC9zdmc+',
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
        }
      };
    },
    created() {
      // 从路由参数获取餐厅ID
      this.restaurantId = this.$route.params.id;
      this.isNewRestaurant = !this.restaurantId || this.restaurantId === 'new';
      
      if (!this.isNewRestaurant) {
        this.loadRestaurantData();
      }
    },
    mounted() {
      // 初始化菜单和表单数据
      this.initData();
      
      // 添加网络状态监听
      window.addEventListener('online', this.handleNetworkChange);
      window.addEventListener('offline', this.handleNetworkChange);
      
      // 如果当前在线，检查是否有待同步的图片
      if (navigator.onLine) {
        this.checkPendingImageUploads();
      }
    },
    
    beforeDestroy() {
      // 移除网络状态监听
      window.removeEventListener('online', this.handleNetworkChange);
      window.removeEventListener('offline', this.handleNetworkChange);
    },
    methods: {
      // 加载餐厅数据
      loadRestaurantData() {
        // 如果是添加新餐厅，不需要加载数据
        if (this.isNewRestaurant) {
          return;
        }
        
        // 显示加载状态
        this.loading = true;
        
        // 使用API获取餐厅数据
        restaurantAPI.getRestaurantById(this.restaurantId)
          .then(response => {
            if (response && response.data) {
              this.processRestaurantData(response.data);
            } else {
              this.$message.error('未找到餐厅数据');
              this.goBack();
            }
          })
          .catch(error => {
            console.error('获取餐厅数据失败:', error);
            this.$message.error('获取餐厅数据失败');
            this.goBack();
          })
          .finally(() => {
            this.loading = false;
          });
      },
      
      // 处理餐厅数据（时间格式转换等）
      processRestaurantData(restaurant) {
        // 处理时间字段 - 如果是字符串格式，转换为Date对象
        let openTime = restaurant.openTime;
        let closeTime = restaurant.closeTime;
        
        if (openTime && typeof openTime === 'string') {
          const [hours, minutes] = openTime.split(':').map(Number);
          const date = new Date();
          date.setHours(hours, minutes, 0, 0);
          openTime = date;
        }
        
        if (closeTime && typeof closeTime === 'string') {
          const [hours, minutes] = closeTime.split(':').map(Number);
          const date = new Date();
          date.setHours(hours, minutes, 0, 0);
          closeTime = date;
        }
        
        this.restaurantForm = {
          ...restaurant,
          openTime: openTime,
          closeTime: closeTime
        };
        
        // 检查图片同步状态
        this.checkImageSyncStatus();
      },
      
      // 检查图片同步状态
      checkImageSyncStatus() {
        if (!this.restaurantForm.imageUrl) return;
        
        // 如果图片是Base64格式，可能需要同步
        if (this.restaurantForm.imageUrl.startsWith('data:image')) {
          // 检查同步队列中的状态
          let syncQueue = JSON.parse(localStorage.getItem('imageSyncQueue') || '[]');
          
          // 查找所有该餐厅的图片记录（可能有多个）
          const imageRecords = syncQueue.filter(item => item.restaurantId == this.restaurantId);
          
          if (imageRecords.length > 0) {
            // 查找匹配的图片记录
            let found = false;
            
            for (const record of imageRecords) {
              // 从localStorage获取图片数据
              const storedImage = localStorage.getItem(`image_${record.imageId}`);
              
              // 如果找到匹配的图片数据
              if (storedImage === this.restaurantForm.imageUrl) {
                found = true;
                
                // 设置同步状态
                if (record.synced) {
                  this.imageSyncStatus = {
                    status: 'synced',
                    message: '已同步到服务器'
                  };
                } else {
                  // 检查网络状态
                  if (navigator.onLine) {
                    this.imageSyncStatus = {
                      status: 'pending',
                      message: '等待同步到服务器...'
                    };
                    // 尝试同步
                    this.syncImages();
                  } else {
                    this.imageSyncStatus = {
                      status: 'pending',
                      message: '离线状态，等待网络恢复后同步'
                    };
                  }
                }
                break;
              }
            }
            
            if (!found) {
              // 图片存在但不在同步队列中，可能是从其他地方加载的
              // 添加到同步队列
              this.addImageToSyncQueue(this.restaurantId, this.restaurantForm.imageUrl);
            }
          } else {
            // 没有该餐厅的图片记录，添加到同步队列
            this.addImageToSyncQueue(this.restaurantId, this.restaurantForm.imageUrl);
          }
        } else {
          // 不是Base64格式，应该是已上传到服务器的URL
          this.imageSyncStatus = {
            status: 'synced',
            message: '已同步到服务器'
          };
        }
      },
      
      // 提交表单
      submitRestaurantForm() {
        this.$refs.restaurantForm.validate(valid => {
          if (valid) {
            this.submitLoading = true;
            
            // 处理时间字段 - 将Date对象转换为字符串格式
            const formData = { ...this.restaurantForm };
            
            if (formData.openTime instanceof Date) {
              const hours = formData.openTime.getHours().toString().padStart(2, '0');
              const minutes = formData.openTime.getMinutes().toString().padStart(2, '0');
              formData.openTime = `${hours}:${minutes}`;
            }
            
            if (formData.closeTime instanceof Date) {
              const hours = formData.closeTime.getHours().toString().padStart(2, '0');
              const minutes = formData.closeTime.getMinutes().toString().padStart(2, '0');
              formData.closeTime = `${hours}:${minutes}`;
            }
            
            // 检查是否有待同步的图片，如果有，尝试同步
            this.checkPendingImageUploads();
            
            // 标记图片信息
            let imageId = null;
            
            if (formData.imageUrl && formData.imageUrl.startsWith('data:image')) {
              // 如果图片是Base64格式，需要创建引用
              // 首先查找这个图片是否已经有引用
              const syncQueue = JSON.parse(localStorage.getItem('imageSyncQueue') || '[]');
              const records = syncQueue.filter(item => item.restaurantId == this.restaurantId);
              
              for (const record of records) {
                const storedImage = localStorage.getItem(`image_${record.imageId}`);
                if (storedImage === formData.imageUrl) {
                  // 找到匹配的图片，使用它的ID
                  imageId = record.imageId;
                  break;
                }
              }
              
              if (!imageId && this.isNewRestaurant) {
                // 新餐厅且没有找到匹配的图片ID，创建一个新的
                imageId = `img_${Date.now()}_${Math.floor(Math.random() * 1000)}`;
                // 单独存储图片数据
                try {
                  localStorage.setItem(`image_${imageId}`, formData.imageUrl);
                } catch (error) {
                  console.error('存储图片时出错:', error);
                  this.$message.warning('图片数据较大，可能无法完全保存');
                }
              }
              
              if (imageId) {
                // 将图片数据替换为引用
                formData.imageUrl = `ref:${imageId}`;
              }
            }
            
            // 使用API提交数据
            if (this.isNewRestaurant) {
              // 创建新餐厅
              restaurantAPI.createRestaurant(formData)
                .then(response => {
                  if (response && response.data) {
                    // 如果有新的图片引用，更新同步队列中的餐厅ID
                    if (imageId) {
                      this.updateImageRestaurantId(imageId, response.data.id);
                    }
                    
                    this.$message({
                      message: '餐厅添加成功',
                      type: 'success',
                      showClose: true,
                      duration: 2000
                    });
                    
                    // 返回列表页
                    this.goBack();
                  }
                })
                .catch(error => {
                  console.error('添加餐厅失败:', error);
                  this.$message.error('添加餐厅失败');
                })
                .finally(() => {
                  this.submitLoading = false;
                });
            } else {
              // 更新餐厅
              restaurantAPI.updateRestaurant(this.restaurantId, formData)
                .then(response => {
                  if (response) {
                    this.$message({
                      message: '餐厅信息更新成功',
                      type: 'success',
                      showClose: true,
                      duration: 2000
                    });
                    
                    // 标记需要刷新数据
                    window.localStorage.setItem('restaurant_data_updated', 'true');
                    
                    // 发送更新事件
                    const event = new CustomEvent('restaurantDataUpdated');
                    window.dispatchEvent(event);
                    
                    // 返回列表页
                    this.goBack();
                  }
                })
                .catch(error => {
                  console.error('更新餐厅信息失败:', error);
                  this.$message.error('更新餐厅信息失败');
                })
                .finally(() => {
                  this.submitLoading = false;
                });
            }
          }
        });
      },
      
      // 更新图片同步队列中的餐厅ID
      updateImageRestaurantId(imageId, restaurantId) {
        try {
          // 获取同步队列
          let syncQueue = JSON.parse(localStorage.getItem('imageSyncQueue') || '[]');
          if (syncQueue.length === 0) return;
          
          let updated = false;
          
          // 更新队列中的ID
          syncQueue.forEach(item => {
            if (item.imageId === imageId) {
              item.restaurantId = restaurantId;
              updated = true;
            }
          });
          
          if (updated) {
            // 保存回本地存储
            localStorage.setItem('imageSyncQueue', JSON.stringify(syncQueue));
            console.log(`已更新同步队列中的餐厅ID：${restaurantId}`);
          }
        } catch (error) {
          console.error('更新同步队列时出错:', error);
        }
      },
      
      // 检查是否有待同步的图片
      checkPendingImageUploads() {
        try {
          // 检查是否有网络连接
          if (!navigator.onLine) {
            console.log('当前处于离线状态，无法同步图片');
            return;
          }
          
          // 获取同步队列
          const syncQueue = JSON.parse(localStorage.getItem('imageSyncQueue') || '[]');
          if (syncQueue.length === 0) return;
          
          console.log(`发现 ${syncQueue.length} 个待同步图片`);
          
          // 遍历队列，尝试上传每一个图片
          const promises = syncQueue.map(item => this.syncImage(item));
          
          // 处理所有同步结果
          Promise.allSettled(promises).then(results => {
            const succeeded = results.filter(r => r.status === 'fulfilled').length;
            console.log(`同步完成: ${succeeded}/${results.length} 个图片成功同步`);
            
            // 更新同步队列
            const updatedQueue = syncQueue.filter(item => {
              const result = results.find(r => 
                r.status === 'fulfilled' && 
                r.value.imageId === item.imageId
              );
              return !result; // 保留未成功同步的项目
            });
            
            localStorage.setItem('imageSyncQueue', JSON.stringify(updatedQueue));
            
            // 如果当前编辑的餐厅图片已同步，刷新图片状态
            if (this.restaurantId) {
              this.refreshImageSyncStatus();
            }
          });
        } catch (error) {
          console.error('检查待同步图片时出错:', error);
        }
      },
      
      // 同步单个图片
      syncImage(item) {
        return new Promise((resolve, reject) => {
          const { imageId, restaurantId } = item;
          const imageData = localStorage.getItem(`image_${imageId}`);
          
          if (!imageData) {
            console.error(`未找到图片数据: ${imageId}`);
            reject(new Error(`Missing image data for ${imageId}`));
            return;
          }
          
          // 模拟API上传
          console.log(`正在上传图片: ${imageId} 关联餐厅: ${restaurantId}`);
          
          // 模拟上传延迟和成功率
          setTimeout(() => {
            // 95%的成功率
            if (Math.random() > 0.05) {
              // 上传成功，标记图片为已同步
              console.log(`图片 ${imageId} 上传成功`);
              
              // 将同步状态存储在localStorage中
              // 实际项目中，这部分逻辑应该在服务端处理
              const syncedImages = JSON.parse(localStorage.getItem('syncedImages') || '[]');
              syncedImages.push(imageId);
              localStorage.setItem('syncedImages', JSON.stringify(syncedImages));
              
              resolve({ imageId, success: true });
            } else {
              // 模拟上传失败
              console.error(`图片 ${imageId} 上传失败，将在下次尝试`);
              reject(new Error(`Upload failed for ${imageId}`));
            }
          }, 1500);
        });
      },
      
      // 刷新图片同步状态
      refreshImageSyncStatus() {
        try {
          // 如果当前餐厅有图片引用，检查其同步状态
          if (this.restaurantForm.imageUrl && this.restaurantForm.imageUrl.startsWith('ref:')) {
            const imageId = this.restaurantForm.imageUrl.substring(4);
            const syncedImages = JSON.parse(localStorage.getItem('syncedImages') || '[]');
            
            this.imageSyncStatus = {
              status: syncedImages.includes(imageId) ? 'synced' : 'pending',
              message: syncedImages.includes(imageId) ? '已同步到服务器' : '等待同步到服务器...'
            };
            console.log(`更新图片同步状态: ${this.imageSyncStatus.status}`);
          }
        } catch (error) {
          console.error('刷新图片同步状态时出错:', error);
        }
      },
      
      goBack() {
        // 发送一个自定义事件，通知主页刷新数据
        window.localStorage.setItem('restaurant_data_updated', 'true');
        
        // 使用自定义事件，通知其他组件数据已更新
        const event = new CustomEvent('restaurantDataUpdated');
        window.dispatchEvent(event);
        
        this.$router.push({ name: 'RestaurantManagement' });
      },
      
      // 处理文件选择
      handleFileChange(e) {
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
        this.imageSyncStatus = {
          status: 'syncing',
          message: '正在上传图片...'
        };
        
        // 保存旧图片URL（用于上传成功后删除）
        const oldImageUrl = this.restaurantForm.imageUrl;
        
        // 调用餐厅图片上传API
        restaurantAPI.uploadImage(file, this.restaurantForm.name)
        .then(result => {
          if (result.code === 200 && result.data) {
            // 更新表单中的图片URL
            this.restaurantForm.imageUrl = result.data.url;
            
            // 更新同步状态
            this.imageSyncStatus = {
              status: 'synced',
              message: '图片上传成功'
            };
            
            // 如果有旧图片，尝试删除
            if (oldImageUrl && oldImageUrl !== this.restaurantForm.imageUrl && 
                !oldImageUrl.startsWith('data:') && !oldImageUrl.includes('placeholder')) {
              this.deleteOldImage(oldImageUrl);
            }
            
            // 3秒后隐藏同步状态
            setTimeout(() => {
              this.imageSyncStatus = null;
            }, 3000);
              
              this.$message.success('图片上传成功');
          } else {
            throw new Error(result.message || '上传失败');
          }
        })
        .catch(error => {
          console.error('图片上传失败:', error);
          
          this.imageSyncStatus = {
            status: 'error',
            message: '图片上传失败: ' + (error.message || '未知错误')
          };
          
          this.$message.error('图片上传失败: ' + (error.message || '未知错误'));
        });
        
        // 清空文件输入框，以便可以重新选择同一文件
        e.target.value = '';
      },
      
      // 删除旧图片
      deleteOldImage(imageUrl) {
        if (!imageUrl) return;
        
        // 调用删除图片API
        restaurantAPI.deleteImage(imageUrl)
        .then(result => {
          if (result.code === 200) {
            console.log('旧图片删除成功');
          } else {
            console.warn('旧图片删除失败:', result.message);
          }
        })
        .catch(error => {
          console.error('删除旧图片出错:', error);
        });
      },
      
      // 添加图片到同步队列
      addImageToSyncQueue(restaurantId, imageData) {
        try {
          // 获取已有的同步队列
          let syncQueue = JSON.parse(localStorage.getItem('imageSyncQueue') || '[]');
          
          // 生成唯一的图片ID
          const imageId = `img_${Date.now()}_${Math.floor(Math.random() * 1000)}`;
          
          // 添加新的图片到队列，但不包含图片数据本身
          syncQueue.push({
            restaurantId,
            imageId,
            timestamp: Date.now(),
            synced: false
          });
          
          // 保存队列信息（不含图片数据）到localStorage
          localStorage.setItem('imageSyncQueue', JSON.stringify(syncQueue));
          
          // 单独存储图片数据，使用imageId作为键
          localStorage.setItem(`image_${imageId}`, imageData);
          
          // 立即更新对应餐厅的图片引用到localStorage中的restaurants数据
          this.updateRestaurantImageInStorage(restaurantId, imageId, imageData);
          
          // 尝试同步队列中的图片
          this.syncImages();
        } catch (error) {
          console.error('存储图片时出错:', error);
          this.$message.error('存储图片失败，存储空间可能已满');
          
          // 存储失败时，依然显示图片但不进行同步
          this.imageSyncStatus = {
            status: 'error',
            message: '图片存储失败，仅在本次会话中可见'
          };
        }
      },
      
      // 更新餐厅图片到localStorage
      updateRestaurantImageInStorage(restaurantId, imageId, imageData) {
        try {
          // 从localStorage获取所有餐厅数据
          const restaurantsData = localStorage.getItem('restaurants');
          
          if (restaurantsData) {
            const restaurants = JSON.parse(restaurantsData);
            const index = restaurants.findIndex(r => r.id == restaurantId);
            
            if (index !== -1) {
              // 更新餐厅图片引用，使用imageId而不是完整数据
              restaurants[index].imageUrl = `ref:${imageId}`;
              
              // 保存回localStorage
              localStorage.setItem('restaurants', JSON.stringify(restaurants));
              
              // 触发自定义事件通知其他组件数据已更新
              const event = new CustomEvent('restaurantDataUpdated', { 
                detail: restaurants 
              });
              window.dispatchEvent(event);
              
              console.log('已更新餐厅图片引用到共享存储中');
            }
          }
        } catch (error) {
          console.error('更新餐厅图片引用时出错:', error);
        }
      },
      
      // 同步图片到后端 - 兼容之前版本的方法
      syncImages() {
        this.checkPendingImageUploads();
      },
      
      // 跳转到楼层管理页面
      manageAreas() {
        this.$router.push({
          name: 'RestaurantFloors',
          params: { restaurantId: this.restaurantId }
        });
      },
      
      // 跳转到窗口管理页面
      manageWindows() {
        this.$router.push({
          name: 'RestaurantWindows',
          params: { restaurantId: this.restaurantId }
        });
      },
      
      // 添加手动文件选择处理函数，以防上传组件不工作
      triggerFileSelect() {
        const fileInput = this.$refs.fileInput;
        if (fileInput) {
          fileInput.click();
        } else {
          console.warn('未找到文件输入框');
        }
      },
      
      // 处理网络状态变化
      handleNetworkChange(event) {
        const isOnline = event.type === 'online';
        console.log(`网络状态变化: ${isOnline ? '在线' : '离线'}`);
        
        if (isOnline) {
          // 有网络时尝试同步图片
          this.checkPendingImageUploads();
        }
      },
      
      // 初始化数据
      initData() {
        // 图片上传区域已通过Vue模板@click绑定，无需重复添加事件监听
        console.log('餐厅编辑页面初始化完成');
      },
    }
  };
  </script>
  
  <style scoped>
  .restaurant-edit {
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
  
  .header-actions {
    display: flex;
    gap: 16px;
  }
  
  /* 表单卡片样式 */
  .form-card {
    border-radius: 12px;
    margin-bottom: 28px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
    transition: all 0.3s;
    overflow: visible;
  }
  
  .form-card:hover {
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  }
  
  .restaurant-form {
    margin-top: 10px;
  }
  
  .form-section {
    margin-bottom: 36px;
    position: relative;
  }
  
  .section-title {
    font-size: 18px;
    font-weight: 600;
    margin: 0 0 24px 0;
    color: #3C4858;
    border-left: 4px solid #FF9E2C;
    padding-left: 12px;
    line-height: 1.2;
  }
  
  /* 图片上传样式 */
  .restaurant-image-uploader {
    border: 2px dashed #E0E6ED;
    border-radius: 12px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    width: 100%;
    height: 300px;
    transition: all 0.3s;
    display: flex;
    justify-content: center;
    align-items: center;
  }
  
  .restaurant-image-uploader:hover {
    border-color: #FF9E2C;
    background-color: #FFF5EC;
    transform: translateY(-2px);
    box-shadow: 0 6px 12px rgba(255, 158, 44, 0.15);
  }
  
  .restaurant-image-uploader:active {
    transform: translateY(0);
    box-shadow: 0 2px 6px rgba(255, 158, 44, 0.1);
  }
  
  .upload-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    user-select: none;
  }
  
  .upload-icon {
    font-size: 40px;
    color: #FF9E2C;
    margin-bottom: 12px;
    transition: all 0.3s;
  }
  
  .restaurant-image-uploader:hover .upload-icon {
    transform: scale(1.1);
  }
  
  .upload-text {
    font-size: 16px;
    color: #8492A6;
    font-weight: 500;
    transition: all 0.3s;
  }
  
  .restaurant-image-uploader:hover .upload-text {
    color: #FF9E2C;
  }
  
  .upload-tip {
    font-size: 12px;
    color: #8492A6;
    margin-top: 10px;
    text-align: center;
  }
  
  .restaurant-image {
    width: 100%;
    height: 100%;
    display: block;
    object-fit: cover;
  }
  
  /* 统计信息栅格 */
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    margin-bottom: 16px;
  }
  
  .stat-item {
    background: #f8f9fb;
    border-radius: 12px;
    padding: 16px;
    display: flex;
    align-items: center;
    transition: all 0.3s;
    border: 1px solid #EEF2F7;
  }
  
  .stat-item:hover {
    background: #FFF5EC;
    transform: translateY(-4px);
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.06);
    border-color: rgba(255, 158, 44, 0.2);
  }
  
  .stat-item i {
    font-size: 24px;
    color: #FF9E2C;
    margin-right: 12px;
  }
  
  .stat-content {
    display: flex;
    flex-direction: column;
  }
  
  .stat-value {
    font-size: 20px;
    font-weight: bold;
    color: #3C4858;
    line-height: 1;
  }
  
  .stat-label {
    font-size: 12px;
    color: #8492A6;
    margin-top: 4px;
  }
  
  /* 底部操作栏 */
  .bottom-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    padding: 24px 0;
    margin-top: 16px;
  }
  
  /* 快捷操作区域 */
  .quick-actions {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  
  .action-btn {
    width: 100%;
    padding: 12px;
    font-weight: 600;
    transition: all 0.3s cubic-bezier(0.2, 0, 0.05, 1);
  }
  
  .action-btn:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
  }
  
  /* 响应式调整 */
  @media (max-width: 768px) {
    .restaurant-edit {
      padding: 20px;
    }
    
    .page-header {
      flex-direction: column;
      align-items: flex-start;
    }
    
    .header-actions {
      margin-top: 16px;
      width: 100%;
    }
    
    .header-actions .el-button {
      flex: 1;
    }
    
    .stats-grid {
      grid-template-columns: 1fr;
    }
  }
  
  /* 同步状态样式 */
  .sync-status {
    margin-top: 10px;
    padding: 6px 12px;
    border-radius: 4px;
    display: flex;
    align-items: center;
    font-size: 12px;
    gap: 6px;
  }
  
  .sync-status.synced {
    background-color: rgba(103, 194, 58, 0.1);
    color: #67c23a;
  }
  
  .sync-status.syncing {
    background-color: rgba(64, 158, 255, 0.1);
    color: #409eff;
  }
  
  .sync-status.pending {
    background-color: rgba(230, 162, 60, 0.1);
    color: #e6a23c;
  }
  </style>