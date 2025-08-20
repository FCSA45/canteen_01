<template>
  <transition name="fade">
    <div class="page-container">
      <back-header title="提交建议" />
      <div class="submit-feedback-wrapper">
        <div class="submit-feedback-container">
          <div class="feedback-header">
            <h2 class="feedback-title">您的建议对我们非常重要</h2>
            <p class="feedback-subtitle">我们期待听到您的声音，让食堂变得更好</p>
          </div>
          
          <el-form :model="feedback" ref="feedbackForm" :rules="rules" class="feedback-form" :disabled="isSubmitting">
            <el-form-item label="建议类型" prop="type">
              <el-select v-model="feedback.type" placeholder="请选择建议类型" :disabled="isSubmitting" class="custom-select">
                <el-option label="菜品建议" value="food">
                  <div class="option-with-icon">
                    <el-icon><Food /></el-icon>
                    <span>菜品建议</span>
                  </div>
                </el-option>
                <el-option label="服务建议" value="service">
                  <div class="option-with-icon">
                    <el-icon><Service /></el-icon>
                    <span>服务建议</span>
                  </div>
                </el-option>
                <el-option label="环境建议" value="environment">
                  <div class="option-with-icon">
                    <el-icon><House /></el-icon>
                    <span>环境建议</span>
                  </div>
                </el-option>
                <el-option label="设施建议" value="facility">
                  <div class="option-with-icon">
                    <el-icon><More /></el-icon>
                    <span>设施建议</span>
                  </div>
                </el-option>
                <el-option label="其他" value="other">
                  <div class="option-with-icon">
                    <el-icon><More /></el-icon>
                    <span>其他</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="相关餐厅" prop="restaurantId">
              <el-select 
                v-model="feedback.restaurantId" 
                placeholder="请选择相关餐厅（可选）" 
                :disabled="isSubmitting || isLoadingRestaurants" 
                class="custom-select"
                clearable
                filterable
              >
                <el-option
                  v-for="restaurant in restaurants"
                  :key="restaurant.id"
                  :label="`${restaurant.name} - ${restaurant.location}`"
                  :value="restaurant.id"
                >
                  <div class="restaurant-option">
                    <div class="restaurant-name">{{ restaurant.name }}</div>
                    <div class="restaurant-location">{{ restaurant.location }}</div>
                    <div class="restaurant-status" :class="restaurant.status">
                      {{ restaurant.status === 'open' ? '营业中' : '暂停营业' }}
                    </div>
                  </div>
                </el-option>
              </el-select>
              <div class="el-form-tip">
                选择与您建议相关的餐厅，有助于我们更好地处理您的建议
              </div>
            </el-form-item>

            <el-form-item label="建议标题" prop="title">
              <el-input 
                v-model="feedback.title" 
                placeholder="请简要概括您的建议..." 
                maxlength="100"
                show-word-limit
                :disabled="isSubmitting"
                class="custom-input"
              />
            </el-form-item>
            
            <el-form-item label="建议内容" prop="content">
              <el-input 
                type="textarea" 
                v-model="feedback.content" 
                placeholder="请详细描述您的建议或遇到的问题，这将帮助我们更好地改进..." 
                :autosize="{ minRows: 3, maxRows: 6 }"
                maxlength="500"
                show-word-limit
                :disabled="isSubmitting"
                class="custom-textarea"
              />
            </el-form-item>

            <el-form-item label="联系方式" prop="contactInfo">
              <el-input 
                v-model="feedback.contactInfo" 
                placeholder="请留下您的联系方式（可选）..." 
                maxlength="50"
                :disabled="isSubmitting"
                class="custom-input"
              />
            </el-form-item>
            
            <el-form-item label="上传图片">
              <div class="upload-section">
                <el-upload
                  class="feedback-upload"
                  action="#"
                  :auto-upload="false"
                  :on-change="handleImageChange"
                  :on-remove="handleImageRemove"
                  :before-upload="beforeUpload"
                  :file-list="feedback.images"
                  :limit="3"
                  :on-exceed="handleExceed"
                  list-type="picture-card"
                  accept=".jpg,.jpeg,.png"
                  :disabled="isSubmitting"
                >
                  <div class="upload-content">
                    <el-icon class="upload-icon"><Plus /></el-icon>
                    <span>添加图片</span>
                  </div>
                </el-upload>
                <div class="el-upload__tip">
                  支持 JPG/PNG 格式，单张图片不超过 2MB，最多上传 3 张
                </div>
              </div>
            </el-form-item>
            
            <el-form-item class="submit-form-item">
              <el-button 
                type="primary" 
                @click="submitFeedback" 
                class="submit-button" 
                :loading="isSubmitting"
                :disabled="isSubmitting"
              >
                {{ isSubmitting ? '提交中...' : '提交建议' }}
              </el-button>
            </el-form-item>
            
            <div class="feedback-tips">
              <div class="tip-item">
                <el-icon><InfoFilled /></el-icon>
                <span>我们会认真查看每一条建议，并持续改进服务</span>
              </div>
              <div class="tip-item">
                <el-icon><Timer /></el-icon>
                <span>建议处理结果将在3-5个工作日内通过消息通知给您</span>
              </div>
            </div>
          </el-form>
        </div>
      </div>
    </div>
  </transition>
</template>

<script>
import BackHeader from '@/views/student/components/BackHeader.vue';
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Food, Service, House, More, InfoFilled, Timer } from '@element-plus/icons-vue';
import { submitSuggestion, uploadSuggestionImage, getRestaurants } from '@/api/suggestion';

export default {
  name: 'SubmitFeedback',
  components: { 
    BackHeader,
    Plus,
    Food,
    Service,
    House,
    More,
    InfoFilled,
    Timer
  },
  setup() {
    const feedbackForm = ref(null);
    const isSubmitting = ref(false);
    const isLoadingRestaurants = ref(false);
    const restaurants = ref([]);
    
    const feedback = ref({
      type: '',
      restaurantId: null,
      title: '',
      content: '',
      contactInfo: '',
      images: [],
      uploadedImageUrls: [] // 存储已上传的图片URL
    });

    const rules = {
      type: [{ required: true, message: '请选择建议类型', trigger: 'change' }],
      title: [
        { required: true, message: '请填写建议标题', trigger: 'blur' },
        { min: 5, max: 100, message: '建议标题长度应在 5 到 100 个字符之间', trigger: 'blur' }
      ],
      content: [
        { required: true, message: '请填写建议内容', trigger: 'blur' },
        { min: 10, max: 500, message: '建议内容长度应在 10 到 500 个字符之间', trigger: 'blur' }
      ]
    };

    // 获取餐厅列表
    const loadRestaurants = async () => {
      try {
        isLoadingRestaurants.value = true;
        const response = await getRestaurants();
        
        if (response.code === 200) {
          restaurants.value = response.data || [];
          console.log('餐厅列表加载成功:', restaurants.value.length, '个餐厅');
        } else {
          console.error('获取餐厅列表失败:', response.message);
          ElMessage.warning('获取餐厅列表失败，将无法选择餐厅');
        }
      } catch (error) {
        console.error('获取餐厅列表异常:', error);
        ElMessage.warning('获取餐厅列表失败，请检查网络连接');
      } finally {
        isLoadingRestaurants.value = false;
      }
    };

    // 页面加载时获取餐厅列表
    onMounted(() => {
      loadRestaurants();
    });

    // 处理图片上传前的验证
    const beforeUpload = (file) => {
      const isImage = /^image\/(jpeg|png|jpg)$/.test(file.type);
      const isLt2M = file.size / 1024 / 1024 < 2;

      if (!isImage) {
        ElMessage.error('只能上传 JPG/PNG 格式的图片！');
        return false;
      }
      if (!isLt2M) {
        ElMessage.error('图片大小不能超过 2MB！');
        return false;
      }
      return true;
    };

    // 处理超出上传数量限制
    const handleExceed = () => {
      ElMessage.warning('最多只能上传 3 张图片');
    };

    // 处理图片改变
    const handleImageChange = async (file, fileList) => {
      if (beforeUpload(file.raw)) {
        // 创建本地预览URL
        const url = URL.createObjectURL(file.raw);
        feedback.value.images = fileList.map(item => ({
          ...item,
          url: item === file ? url : item.url
        }));

        // 立即上传图片到MinIO服务器
        try {
          console.log('开始上传图片到MinIO服务...');
          const response = await uploadSuggestionImage(file.raw);
          console.log('MinIO上传响应:', response);
          
          if (response.code === 200 && response.data && response.data.url) {
            // 将MinIO返回的图片URL添加到列表中
            feedback.value.uploadedImageUrls.push(response.data.url);
            console.log('图片上传成功，URL:', response.data.url);
            ElMessage.success('图片上传成功');
          } else {
            console.error('图片上传失败，响应格式错误:', response);
            ElMessage.error(response.message || '图片上传失败');
            // 上传失败，移除该图片
            handleImageRemove(file);
          }
        } catch (error) {
          console.error('图片上传异常:', error);
          ElMessage.error('图片上传失败，请重试');
          // 上传失败，移除该图片
          handleImageRemove(file);
        }
      }
    };

    // 处理图片移除
    const handleImageRemove = (file) => {
      if (file.url && file.url.startsWith('blob:')) {
        URL.revokeObjectURL(file.url);
      }
      const index = feedback.value.images.indexOf(file);
      if (index !== -1) {
        feedback.value.images.splice(index, 1);
        // 同时移除对应的服务器图片URL
        if (feedback.value.uploadedImageUrls.length > index) {
          feedback.value.uploadedImageUrls.splice(index, 1);
        }
      }
    };

    const submitFeedback = async () => {
      if (!feedbackForm.value) return;
      
      try {
        await feedbackForm.value.validate();
        isSubmitting.value = true;
        
        // 构建提交数据，符合后端SuggestionSubmitDTO格式
        const submitData = {
          type: feedback.value.type,
          restaurantId: feedback.value.restaurantId, // 新增餐厅ID字段
          title: feedback.value.title,
          content: feedback.value.content,
          contactInfo: feedback.value.contactInfo || null,
          images: feedback.value.uploadedImageUrls, // 使用上传后的图片URL列表
          priority: 2, // 默认中等优先级
          tags: [] // 如果需要标签，可以添加标签选择
        };

        console.log('提交建议数据格式检查:');
        console.log('- type:', typeof submitData.type, submitData.type);
        console.log('- restaurantId:', typeof submitData.restaurantId, submitData.restaurantId);
        console.log('- title:', typeof submitData.title, submitData.title);
        console.log('- content:', typeof submitData.content, submitData.content);
        console.log('- contactInfo:', typeof submitData.contactInfo, submitData.contactInfo);
        console.log('- images:', Array.isArray(submitData.images), submitData.images);
        console.log('- priority:', typeof submitData.priority, submitData.priority);
        console.log('- tags:', Array.isArray(submitData.tags), submitData.tags);
        console.log('完整提交数据:', JSON.stringify(submitData, null, 2));
        
        // 调用API提交建议
        console.log('开始调用API提交建议...');
        const response = await submitSuggestion(submitData);
        console.log('API响应:', response);
        
        if (response.code === 200) {
          ElMessage.success(response.message || '建议提交成功！');
          
          // 清理预览URL
          feedback.value.images.forEach(file => {
            if (file.url && file.url.startsWith('blob:')) {
              URL.revokeObjectURL(file.url);
            }
          });
          
          // 添加确认对话框
          ElMessageBox.confirm(
            '您确定要清空表单吗？',
            '提示',
            {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }
          ).then(() => {
            // 清空表单
            feedback.value = { 
              type: '', 
              restaurantId: null,
              title: '', 
              content: '', 
              contactInfo: '', 
              images: [], 
              uploadedImageUrls: [] 
            };
            feedbackForm.value.resetFields();
          }).catch(() => {
            // 用户取消操作
          });
        } else {
          console.error('建议提交失败，响应代码:', response.code, '消息:', response.message);
          ElMessage.error(response.message || '建议提交失败，请重试');
        }
      } catch (error) {
        console.error('提交建议异常详情:', error);
        console.error('错误类型:', typeof error);
        console.error('错误消息:', error.message);
        console.error('错误响应:', error.response);
        
        if (error.response?.data?.message) {
          ElMessage.error(error.response.data.message);
        } else if (error.response?.data?.code) {
          ElMessage.error(`请求失败，错误代码：${error.response.data.code}`);
        } else if (error.message) {
          ElMessage.error(error.message);
        } else {
          ElMessage.error('建议提交失败，请检查网络连接或联系管理员');
        }
      } finally {
        isSubmitting.value = false;
      }
    };

    return { 
      feedbackForm,
      feedback,
      isSubmitting,
      isLoadingRestaurants,
      restaurants,
      rules,
      submitFeedback,
      handleImageChange,
      handleImageRemove,
      beforeUpload,
      handleExceed,
      loadRestaurants
    };
  }
}
</script>

<style scoped>
.page-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.submit-feedback-wrapper {
  padding: 8px;
}

.submit-feedback-container {
  padding: 16px;
  background-color: #ffffff;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  max-width: 800px;
  margin: 0 auto;
  transition: all 0.3s ease;
}

.feedback-header {
  text-align: center;
  margin-bottom: 16px;
}

.feedback-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px;
}

.feedback-subtitle {
  font-size: 13px;
  color: #606266;
  margin: 0;
}

.feedback-form {
  margin-bottom: 12px;
}

:deep(.el-form-item) {
  margin-bottom: 16px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #303133;
  padding-bottom: 6px;
  font-size: 14px;
}

.custom-select {
  width: 100%;
}

.custom-select :deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  border-radius: 6px;
  padding: 0 12px;
  height: 36px;
  transition: all 0.3s ease;
}

.custom-select :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #409eff inset;
}

.custom-select :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #409eff inset, 0 0 8px rgba(64, 158, 255, 0.15);
}

.option-with-icon {
  display: flex;
  align-items: center;
  gap: 6px;
}

.option-with-icon .el-icon {
  font-size: 16px;
  color: #409eff;
}

.custom-input :deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  border-radius: 6px;
  padding: 0 12px;
  height: 36px;
  transition: all 0.3s ease;
}

.custom-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #409eff inset;
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #409eff inset, 0 0 8px rgba(64, 158, 255, 0.15);
}

.custom-textarea :deep(.el-textarea__inner) {
  padding: 12px;
  border-radius: 6px;
  transition: all 0.3s ease;
  font-size: 13px;
  line-height: 1.5;
  min-height: 100px !important;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
}

.custom-textarea :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px #409eff inset;
}

.custom-textarea :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px #409eff inset, 0 0 8px rgba(64, 158, 255, 0.15);
}

.custom-textarea :deep(.el-input__count) {
  color: #909399;
  background: transparent;
  font-size: 11px;
  padding: 3px 6px;
}

.upload-section {
  width: 100%;
}

.feedback-upload :deep(.el-upload--picture-card) {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  border: 2px dashed #dcdfe6;
  background-color: #fafafa;
  transition: all 0.3s ease;
  margin-right: 8px;
  margin-bottom: 8px;
}

.feedback-upload :deep(.el-upload--picture-card:hover) {
  border-color: #409eff;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.06);
}

.upload-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.upload-icon {
  font-size: 20px;
  margin-bottom: 4px;
  color: #c0c4cc;
}

.upload-content span {
  font-size: 10px;
}

.feedback-upload :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  transition: all 0.3s ease;
  margin-right: 8px;
  margin-bottom: 8px;
  overflow: hidden;
}

.feedback-upload :deep(.el-upload-list--picture-card .el-upload-list__item:hover) {
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.06);
}

.el-upload__tip {
  font-size: 11px;
  color: #909399;
  margin-top: 8px;
  line-height: 1.4;
}

.submit-form-item {
  margin-top: 20px;
  margin-bottom: 12px !important;
}

.submit-button {
  width: 100%;
  height: 40px;
  font-size: 14px;
  font-weight: 500;
  border-radius: 8px;
  background: linear-gradient(135deg, #409eff, #007aff);
  border: none;
  transition: all 0.3s ease;
}

.submit-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.25);
}

.submit-button:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.25);
}

.feedback-tips {
  background-color: #f0f7ff;
  border-radius: 8px;
  padding: 12px;
  margin-top: 16px;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 8px;
}

.tip-item:last-child {
  margin-bottom: 0;
}

.tip-item .el-icon {
  color: #409eff;
  margin-top: 1px;
  flex-shrink: 0;
  font-size: 12px;
}

.tip-item span {
  font-size: 12px;
  color: #606266;
  line-height: 1.4;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 移动端优化 */
@media screen and (max-width: 768px) {
  .submit-feedback-wrapper {
    padding: 6px;
  }
  
  .submit-feedback-container {
    padding: 14px;
    border-radius: 8px;
  }

  .feedback-header {
    margin-bottom: 14px;
  }
  
  .feedback-title {
    font-size: 16px;
    margin-bottom: 5px;
  }
  
  .feedback-subtitle {
    font-size: 12px;
  }

  :deep(.el-form-item) {
    margin-bottom: 14px;
  }

  :deep(.el-form-item__label) {
    font-size: 13px;
    padding-bottom: 5px;
  }

  .custom-select :deep(.el-input__wrapper) {
    height: 34px;
    padding: 0 10px;
  }

  .custom-input :deep(.el-input__wrapper) {
    height: 34px;
    padding: 0 10px;
  }

  .custom-textarea :deep(.el-textarea__inner) {
    min-height: 90px !important;
    padding: 10px;
    font-size: 12px;
  }

  .feedback-upload :deep(.el-upload--picture-card),
  .feedback-upload :deep(.el-upload-list--picture-card .el-upload-list__item) {
    width: 70px;
    height: 70px;
    margin-right: 6px;
    margin-bottom: 6px;
  }

  .upload-icon {
    font-size: 18px;
    margin-bottom: 3px;
  }

  .upload-content span {
    font-size: 9px;
  }

  .el-upload__tip {
    font-size: 10px;
    margin-top: 6px;
  }

  .submit-button {
    height: 36px;
    font-size: 13px;
  }

  .submit-form-item {
    margin-top: 16px;
    margin-bottom: 10px !important;
  }

  .feedback-tips {
    padding: 10px;
    margin-top: 12px;
  }

  .tip-item {
    gap: 6px;
    margin-bottom: 6px;
  }

  .tip-item .el-icon {
    font-size: 11px;
  }

  .tip-item span {
    font-size: 11px;
  }
}

@media screen and (max-width: 480px) {
  .submit-feedback-wrapper {
    padding: 4px;
  }
  
  .submit-feedback-container {
    padding: 12px;
    border-radius: 6px;
  }

  .feedback-header {
    margin-bottom: 12px;
  }
  
  .feedback-title {
    font-size: 15px;
    margin-bottom: 4px;
  }
  
  .feedback-subtitle {
    font-size: 11px;
  }

  :deep(.el-form-item) {
    margin-bottom: 12px;
  }
  
  :deep(.el-form-item__label) {
    font-size: 12px;
    padding-bottom: 4px;
  }

  .custom-select :deep(.el-input__wrapper) {
    height: 32px;
    padding: 0 8px;
  }

  .custom-input :deep(.el-input__wrapper) {
    height: 32px;
    padding: 0 8px;
  }
  
  .feedback-upload :deep(.el-upload--picture-card), 
  .feedback-upload :deep(.el-upload-list--picture-card .el-upload-list__item) {
    width: 60px;
    height: 60px;
    margin-right: 5px;
    margin-bottom: 5px;
    border-radius: 6px;
  }
  
  .upload-icon {
    font-size: 16px;
    margin-bottom: 2px;
  }

  .upload-content span {
    font-size: 8px;
  }
  
  .custom-textarea :deep(.el-textarea__inner) {
    min-height: 80px !important;
    padding: 8px;
    font-size: 11px;
  }

  .custom-textarea :deep(.el-input__count) {
    font-size: 10px;
    padding: 2px 4px;
  }

  .el-upload__tip {
    font-size: 9px;
    margin-top: 5px;
  }
  
  .submit-button {
    height: 34px;
    font-size: 12px;
  }

  .submit-form-item {
    margin-top: 14px;
    margin-bottom: 8px !important;
  }
  
  .feedback-tips {
    padding: 8px;
    margin-top: 10px;
  }
  
  .tip-item {
    gap: 5px;
    margin-bottom: 5px;
  }

  .tip-item .el-icon {
    font-size: 10px;
  }
  
  .tip-item span {
    font-size: 10px;
    line-height: 1.3;
  }
}

.restaurant-option {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.restaurant-name {
  font-weight: 500;
  font-size: 14px;
  color: #303133;
}

.restaurant-location {
  font-size: 12px;
  color: #909399;
}

.restaurant-status {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 12px;
  display: inline-block;
  width: fit-content;
}

.restaurant-status.open {
  background-color: #f0f9ff;
  color: #409eff;
}

.restaurant-status.closed {
  background-color: #fef0f0;
  color: #f56c6c;
}

.el-form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
  line-height: 1.4;
}
</style> 