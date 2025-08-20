<template>
  <div class="edit-profile-container">
    <back-header title="编辑个人信息" />
    
    <div class="edit-profile-wrapper">
      <div class="edit-profile-content">
        <!-- 头像部分 -->
        <div class="avatar-section">
          <div class="section-title">头像</div>
          <div class="avatar-upload-area">
            <el-upload 
              class="avatar-uploader" 
              action="#" 
              :show-file-list="false" 
              :auto-upload="false" 
              :on-change="handleAvatarChange"
              :before-upload="beforeAvatarUpload"
              accept="image/*"
            >
              <div class="avatar-container">
                <img v-if="form.avatar" :src="form.avatar" class="avatar-preview" />
                <div v-else class="avatar-placeholder">
                  <el-icon class="upload-icon"><Plus /></el-icon>
                  <span>上传头像</span>
                </div>
                <div class="avatar-overlay">
                  <el-icon class="edit-icon"><Edit /></el-icon>
                </div>
              </div>
            </el-upload>
            <div class="upload-tips">支持 JPG/PNG 格式，大小不超过 2MB</div>
          </div>
        </div>

        <!-- 基本信息表单 -->
        <div class="form-section">
          <div class="section-title">基本信息</div>
          <el-form 
            ref="profileFormRef" 
            :model="form" 
            :rules="rules" 
            class="profile-form"
          >
            <el-form-item label="学号" prop="studentId">
              <el-input 
                v-model="form.studentId" 
                disabled 
                placeholder="学号不可修改"
                class="custom-input"
              >
                <template #prefix>
                  <el-icon><School /></el-icon>
                </template>
              </el-input>
              <div class="form-tip">学号不可修改</div>
            </el-form-item>

            <el-form-item label="姓名" prop="name">
              <el-input 
                v-model="form.name" 
                maxlength="20" 
                show-word-limit 
                placeholder="请输入您的真实姓名"
                class="custom-input"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item label="手机号" prop="phone">
              <el-input 
                v-model="form.phone" 
                disabled
                placeholder="手机号不可修改"
                class="custom-input"
              >
                <template #prefix>
                  <span class="phone-prefix">+86</span>
                </template>
              </el-input>
              <div class="form-tip">这里不可以修改手机号</div>
            </el-form-item>

            <el-form-item label="邮箱" prop="email">
              <el-input 
                v-model="form.email" 
                disabled
                placeholder="邮箱不可修改"
                class="custom-input"
              >
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
              <div class="form-tip">邮箱在此处不可修改</div>
            </el-form-item>

            <el-form-item label="个人简介" prop="bio">
              <el-input 
                type="textarea" 
                v-model="form.bio" 
                :autosize="{ minRows: 3, maxRows: 5 }"
                maxlength="200"
                show-word-limit
                placeholder="简单介绍一下自己..."
                class="custom-textarea"
              />
            </el-form-item>

            <el-form-item label="密码" prop="password">
              <el-input 
                v-model="form.password" 
                disabled
                placeholder="密码不可修改"
                class="custom-input"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
              <div class="form-tip">密码不可在此修改，如需更改请前往安全设置</div>
            </el-form-item>
          </el-form>
        </div>

        <!-- 保存按钮 -->
        <div class="save-section">
          <el-button 
            type="primary" 
            @click="handleSave" 
            :loading="isSaving"
            class="save-button"
          >
            <el-icon v-if="!isSaving"><Check /></el-icon>
            {{ isSaving ? '保存中...' : '保存修改' }}
          </el-button>
        </div>

        <!-- 提示信息 -->
        <div class="tips-section">
          <div class="tip-item">
            <el-icon><InfoFilled /></el-icon>
            <span>修改个人信息后，请确保信息真实有效</span>
          </div>
          <div class="tip-item">
            <el-icon><Lock /></el-icon>
            <span>您的个人信息将被严格保密，仅用于身份验证</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { 
  Plus, 
  Edit, 
  School, 
  User, 
  Message, 
  Check, 
  InfoFilled, 
  Lock 
} from '@element-plus/icons-vue'
import BackHeader from '@/views/student/components/BackHeader.vue'
import { getUserInfo, updateUserInfo, uploadAvatar } from '@/api/userInfo'

export default {
  name: 'EditProfile',
  components: {
    BackHeader,
    Plus,
    Edit,
    School,
    User,
    Message,
    Check,
    InfoFilled,
    Lock
  },
  setup() {
    const router = useRouter()
    const store = useStore()
    const profileFormRef = ref(null)
    const isSaving = ref(false)
    
    const form = ref({
      studentId: '',
      name: '',
      phone: '',
      email: '',
      bio: '',
      avatar: '',
      password: '******'
    })

    const rules = {
      name: [
        { required: true, message: '请输入姓名', trigger: 'blur' },
        { min: 2, max: 20, message: '姓名长度应在2-20个字符之间', trigger: 'blur' }
      ]
    }

    // 清理头像blob URL的函数
    const cleanupAvatarBlob = () => {
      if (form.value.avatar && form.value.avatar.startsWith('blob:')) {
        URL.revokeObjectURL(form.value.avatar)
      }
    }

    // 组件销毁时清理blob URL
    onUnmounted(() => {
      cleanupAvatarBlob()
    })

    // 加载用户信息
    const loadUserInfo = async () => {
      try {
        // 先从API获取最新用户信息
        const response = await getUserInfo()
        if (response.code === 200) {
          const userInfo = response.data
          form.value = {
            studentId: userInfo.studentId || '',
            name: userInfo.name || '',
            phone: userInfo.phone || '',
            email: userInfo.email || '',
            bio: userInfo.bio || '',
            avatar: userInfo.avatar || '',
            password: '******'
          }
        } else {
          // API失败时从store获取
          const userInfo = store.getters['user/userInfo'] || {}
          form.value = {
            studentId: userInfo.studentId || '',
            name: userInfo.name || '',
            phone: userInfo.phone || '',
            email: userInfo.email || '',
            bio: userInfo.bio || '',
            avatar: userInfo.avatar || '',
            password: '******'
          }
        }
      } catch (error) {
        console.error('加载用户信息失败:', error)
        // API失败时从store获取
        const userInfo = store.getters['user/userInfo'] || {}
        form.value = {
          studentId: userInfo.studentId || '',
          name: userInfo.name || '',
          phone: userInfo.phone || '',
          email: userInfo.email || '',
          bio: userInfo.bio || '',
          avatar: userInfo.avatar || '',
          password: '******'
        }
      }
    }

    // 头像上传前验证
    const beforeAvatarUpload = (file) => {
      const isImage = /^image\/(jpeg|png|jpg)$/.test(file.type)
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isImage) {
        ElMessage.error('只能上传 JPG/PNG 格式的图片！')
        return false
      }
      if (!isLt2M) {
        ElMessage.error('图片大小不能超过 2MB！')
        return false
      }
      return true
    }

    // 处理头像更改
    const handleAvatarChange = async (file) => {
      if (beforeAvatarUpload(file.raw)) {
        try {
          // 显示上传进度
          ElMessage.info('正在上传头像...')
          
          // 上传头像到服务器
          const response = await uploadAvatar(file.raw)
          if (response.code === 200) {
            form.value.avatar = response.data
            ElMessage.success('头像上传成功')
          } else {
            ElMessage.error(response.message || '头像上传失败')
            // 失败时显示本地预览
            if (form.value.avatar && form.value.avatar.startsWith('blob:')) {
              URL.revokeObjectURL(form.value.avatar)
            }
            form.value.avatar = URL.createObjectURL(file.raw)
          }
        } catch (error) {
          console.error('头像上传失败:', error)
          ElMessage.error(error.message || '头像上传失败，将显示本地预览')
          // 失败时显示本地预览
          if (form.value.avatar && form.value.avatar.startsWith('blob:')) {
            URL.revokeObjectURL(form.value.avatar)
          }
          form.value.avatar = URL.createObjectURL(file.raw)
        }
      }
    }

    // 保存修改
    const handleSave = async () => {
      if (!profileFormRef.value) return
      
      try {
        await profileFormRef.value.validate()
        isSaving.value = true
        
        // 调用真实API更新用户信息
        const response = await updateUserInfo({
          name: form.value.name,
          bio: form.value.bio,
          avatar: form.value.avatar
        })
        
        if (response.code === 200) {
          // 更新store中的用户信息
          await store.dispatch('user/updateUserInfo', {
            name: form.value.name,
            bio: form.value.bio,
            avatar: form.value.avatar
          })
          
          ElMessage.success('个人信息更新成功')
          
          // 返回上一页
          setTimeout(() => {
            router.back()
          }, 500)
        } else {
          ElMessage.error(response.message || '保存失败，请稍后重试')
        }
        
      } catch (error) {
        console.error('保存用户信息失败:', error)
        if (error.response && error.response.data) {
          ElMessage.error(error.response.data.message || '请检查表单填写是否正确')
        } else {
          ElMessage.error(error.message || '保存失败，请稍后重试')
        }
      } finally {
        isSaving.value = false
      }
    }

    onMounted(() => {
      loadUserInfo()
    })

    return {
      form,
      rules,
      profileFormRef,
      isSaving,
      beforeAvatarUpload,
      handleAvatarChange,
      handleSave
    }
  }
}
</script>

<style scoped>
.edit-profile-container {
  background: #f5f7fa;
  min-height: 100vh;
}

.edit-profile-wrapper {
  padding: 8px;
  max-width: 100%;
  margin: 0 auto;
}

.edit-profile-content {
  max-width: 600px;
  margin: 0 auto;
}

.avatar-section, .form-section {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 12px;
  padding: 18px;
  border: 1px solid #f0f0f0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 2px solid #f0f2f5;
  text-align: center;
  position: relative;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 50%;
  transform: translateX(-50%);
  width: 30px;
  height: 2px;
  background: linear-gradient(135deg, #409eff, #007aff);
  border-radius: 1px;
}

.avatar-upload-area {
  text-align: center;
  padding: 8px 0;
}

.avatar-uploader {
  display: inline-block;
}

.avatar-container {
  position: relative;
  width: 88px;
  height: 88px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s;
  margin: 0 auto 12px;
  background: #fafafa;
}

.avatar-container:hover {
  border-color: #409eff;
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.avatar-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
  background: #fafafa;
}

.upload-icon {
  font-size: 22px;
  margin-bottom: 4px;
  color: #c0c4cc;
}

.avatar-placeholder span {
  font-size: 11px;
  font-weight: 500;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  border-radius: 50%;
}

.avatar-container:hover .avatar-overlay {
  opacity: 1;
}

.edit-icon {
  color: #fff;
  font-size: 18px;
}

.upload-tips {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
  padding: 0 20px;
}

.profile-form {
  margin: 0;
}

.profile-form :deep(.el-form-item) {
  margin-bottom: 22px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
}

.profile-form :deep(.el-form-item__label) {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  line-height: 1.5;
  padding: 0 0 8px 0;
  text-align: left;
  width: 100% !important;
}

.profile-form :deep(.el-form-item__content) {
  margin-left: 0 !important;
  width: 100%;
}

.custom-input :deep(.el-input__wrapper),
.custom-textarea :deep(.el-textarea__inner) {
  border-radius: 10px;
  padding: 14px 16px;
  box-shadow: 0 0 0 1px #e4e7ed inset;
  transition: all 0.3s;
  font-size: 14px;
  background: #fafafa;
}

.custom-input :deep(.el-input__wrapper) {
  height: 46px;
  display: flex;
  align-items: center;
}

.custom-input :deep(.el-input__wrapper:hover),
.custom-textarea :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px #409eff inset;
  background: #fff;
}

.custom-input :deep(.el-input__wrapper.is-focus),
.custom-textarea :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2) inset;
  background: #fff;
}

.custom-input :deep(.el-input__inner) {
  height: 100%;
  line-height: 1.5;
}

.custom-textarea :deep(.el-textarea__inner) {
  font-size: 13px;
  line-height: 1.6;
  min-height: 90px !important;
  resize: none;
}

.phone-prefix {
  color: #909399;
  font-size: 14px;
  font-weight: 500;
  padding-right: 10px;
  border-right: 1px solid #e4e7ed;
  margin-right: 10px;
}

.form-tip {
  margin-top: 6px;
  font-size: 11px;
  color: #909399;
  line-height: 1.4;
  text-align: center;
  padding: 0 4px;
}

.save-section {
  padding: 8px 16px 20px;
}

.save-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #409eff, #007aff);
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.save-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
}

.save-button:active {
  transform: translateY(0);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.tips-section {
  background: linear-gradient(135deg, #f0f7ff, #e3f2fd);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
  border: 1px solid #e3f2fd;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 12px;
  font-size: 12px;
  color: #606266;
  line-height: 1.5;
}

.tip-item:last-child {
  margin-bottom: 0;
}

.tip-item .el-icon {
  color: #409eff;
  font-size: 15px;
  margin-top: 1px;
  flex-shrink: 0;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .edit-profile-wrapper {
    padding: 6px;
  }

  .edit-profile-content {
    max-width: 100%;
  }

  .avatar-section, .form-section {
    padding: 16px;
    margin-bottom: 10px;
    border-radius: 10px;
  }

  .section-title {
    font-size: 15px;
    margin-bottom: 14px;
    padding-bottom: 6px;
  }

  .avatar-container {
    width: 76px;
    height: 76px;
    margin-bottom: 10px;
  }

  .upload-icon {
    font-size: 20px;
    margin-bottom: 3px;
  }

  .avatar-placeholder span {
    font-size: 10px;
  }

  .upload-tips {
    margin-top: 6px;
    font-size: 11px;
    padding: 0 15px;
  }

  .profile-form :deep(.el-form-item) {
    margin-bottom: 18px;
  }

  .profile-form :deep(.el-form-item__label) {
    font-size: 13px;
    padding-bottom: 6px;
  }

  .custom-input :deep(.el-input__wrapper) {
    height: 42px;
    padding: 12px 14px;
  }

  .custom-textarea :deep(.el-textarea__inner) {
    padding: 12px 14px;
    font-size: 12px;
    min-height: 80px !important;
  }

  .phone-prefix {
    font-size: 13px;
    padding-right: 8px;
    margin-right: 8px;
  }

  .form-tip {
    margin-top: 4px;
    font-size: 10px;
  }

  .save-button {
    height: 44px;
    font-size: 15px;
    border-radius: 10px;
  }

  .tips-section {
    padding: 14px;
    border-radius: 10px;
  }

  .tip-item {
    font-size: 11px;
    gap: 8px;
    margin-bottom: 10px;
  }

  .tip-item .el-icon {
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .edit-profile-wrapper {
    padding: 4px;
  }

  .avatar-section, .form-section {
    padding: 14px;
    margin-bottom: 8px;
    border-radius: 8px;
  }

  .section-title {
    font-size: 14px;
    margin-bottom: 12px;
    padding-bottom: 5px;
  }

  .avatar-container {
    width: 68px;
    height: 68px;
    margin-bottom: 8px;
    border-width: 2px;
  }

  .upload-icon {
    font-size: 18px;
    margin-bottom: 2px;
  }

  .avatar-placeholder span {
    font-size: 9px;
  }

  .upload-tips {
    margin-top: 5px;
    font-size: 10px;
    padding: 0 10px;
  }

  .profile-form :deep(.el-form-item) {
    margin-bottom: 16px;
  }

  .profile-form :deep(.el-form-item__label) {
    font-size: 12px;
    padding-bottom: 5px;
  }

  .custom-input :deep(.el-input__wrapper) {
    height: 38px;
    padding: 10px 12px;
    border-radius: 8px;
  }

  .custom-textarea :deep(.el-textarea__inner) {
    padding: 10px 12px;
    font-size: 11px;
    min-height: 70px !important;
    border-radius: 8px;
  }

  .phone-prefix {
    font-size: 12px;
    padding-right: 6px;
    margin-right: 6px;
  }

  .form-tip {
    margin-top: 3px;
    font-size: 9px;
  }

  .save-section {
    padding: 6px 14px 16px;
  }

  .save-button {
    height: 40px;
    font-size: 14px;
    gap: 6px;
    border-radius: 8px;
  }

  .tips-section {
    padding: 12px;
    border-radius: 8px;
    margin-bottom: 16px;
  }

  .tip-item {
    font-size: 10px;
    gap: 6px;
    margin-bottom: 8px;
  }

  .tip-item .el-icon {
    font-size: 12px;
  }
}

/* 表单对齐优化 */
@media (max-width: 576px) {
  .edit-profile-wrapper {
    padding: 2px;
  }
  
  .edit-profile-content {
    padding: 0 2px;
  }

  .avatar-section, .form-section {
    margin: 0 2px 6px 2px;
    padding: 12px;
  }

  .section-title {
    font-size: 13px;
    margin-bottom: 10px;
  }

  .profile-form :deep(.el-form-item) {
    margin-bottom: 14px;
  }

  .custom-input :deep(.el-input__wrapper),
  .custom-textarea :deep(.el-textarea__inner) {
    font-size: 13px;
  }

  .save-section {
    padding: 4px 12px 12px;
  }

  .save-button {
    height: 38px;
    font-size: 13px;
  }
}
</style> 