<template>
  <div class="identity-selector">
    <!-- 当前选中的身份显示 -->
    <div class="current-identity" @click="showSelector = !showSelector">
      <div class="identity-avatar">
        <img 
          v-if="currentIdentity.avatar" 
          :src="currentIdentity.avatar" 
          :alt="currentIdentity.name"
          class="avatar-img"
        />
        <div v-else class="avatar-placeholder" :style="{ backgroundColor: currentIdentity.bgColor }">
          {{ currentIdentity.name && currentIdentity.name.length > 0 ? currentIdentity.name.charAt(0) : '用' }}
        </div>
      </div>
      
      <div class="identity-info">
        <div class="identity-name">{{ currentIdentity.name }}</div>
        <div class="identity-type">{{ currentIdentity.type === 'real' ? '真实身份' : '社区身份' }}</div>
      </div>
      
      <el-icon class="dropdown-icon" :class="{ rotate: showSelector }">
        <ArrowDown />
      </el-icon>
    </div>

    <!-- 身份选择下拉面板 -->
    <transition name="slide-down">
      <div v-if="showSelector" class="selector-panel">
        <div class="selector-header">
          <span>选择发布身份</span>
          <el-button 
            type="primary" 
            size="small" 
            @click="showCreateModal = true"
            class="create-btn"
          >
            <el-icon><Plus /></el-icon>
            新建身份
          </el-button>
        </div>

        <div class="identity-list">
          <!-- 真实身份 -->
          <div 
            class="identity-item"
            :class="{ active: currentIdentity.type === 'real' }"
            @click="selectIdentity('real')"
          >
            <div class="identity-avatar">
              <img 
                v-if="realIdentity.avatar" 
                :src="realIdentity.avatar" 
                :alt="realIdentity.name"
                class="avatar-img"
              />
              <div v-else class="avatar-placeholder real">
                {{ realIdentity.name && realIdentity.name.length > 0 ? realIdentity.name.charAt(0) : '用' }}
              </div>
            </div>
            
            <div class="identity-info">
              <div class="identity-name">{{ realIdentity.name }}</div>
              <div class="identity-desc">真实身份</div>
            </div>
            
            <el-icon v-if="currentIdentity.type === 'real'" class="check-icon">
              <Check />
            </el-icon>
          </div>

          <!-- 社区身份列表 -->
          <div 
            v-for="profile in communityProfiles" 
            :key="profile.id"
            class="identity-item"
            :class="{ active: currentIdentity.id === profile.id && currentIdentity.type === 'community' }"
            @click="selectIdentity('community', profile)"
          >
            <div class="identity-avatar">
              <img 
                v-if="profile.communityAvatar" 
                :src="profile.communityAvatar" 
                :alt="profile.communityNickname"
                class="avatar-img"
              />
              <div 
                v-else 
                class="avatar-placeholder" 
                :style="{ backgroundColor: profile.backgroundColor }"
              >
                {{ profile.communityNickname && profile.communityNickname.length > 0 ? profile.communityNickname.charAt(0) : '用' }}
              </div>
            </div>
            
            <div class="identity-info">
              <div class="identity-name">{{ profile.communityNickname }}</div>
              <div class="identity-desc">
                <span class="post-count">{{ profile.postCount }}帖</span>
                <span class="like-count">{{ profile.likeReceivedCount }}赞</span>
                <el-tag v-if="profile.isDefault" size="small" type="success">默认</el-tag>
              </div>
            </div>
            
            <div class="identity-actions">
              <el-icon 
                v-if="currentIdentity.id === profile.id && currentIdentity.type === 'community'" 
                class="check-icon"
              >
                <Check />
              </el-icon>
              <el-dropdown 
                @click.stop
                trigger="click"
                placement="bottom-end"
              >
                <el-icon class="more-icon">
                  <MoreFilled />
                </el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="editProfile(profile)">编辑</el-dropdown-item>
                    <el-dropdown-item 
                      v-if="!profile.isDefault"
                      @click="setDefaultProfile(profile.id)"
                    >
                      设为默认
                    </el-dropdown-item>
                    <el-dropdown-item 
                      @click="deleteProfile(profile.id)"
                      class="danger"
                    >
                      删除
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </div>

        <div class="selector-footer">
          <el-button size="small" @click="manageCommunityProfiles">
            管理社区身份
          </el-button>
        </div>
      </div>
    </transition>

    <!-- 创建身份模态框 -->
    <CreateProfileModal
      v-model="showCreateModal"
      @success="handleCreateSuccess"
    />

    <!-- 编辑身份模态框 -->
    <EditProfileModal
      v-model="showEditModal"
      :profile="editingProfile"
      @success="handleEditSuccess"
    />
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted, watch, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  ArrowDown, 
  Plus, 
  Check, 
  MoreFilled 
} from '@element-plus/icons-vue'
import { useCommunityIdentityStore } from '@/stores/community-identity'
import { useUserStore } from '@/stores/user'
import CreateProfileModal from './CreateProfileModal.vue'
import EditProfileModal from './EditProfileModal.vue'

export default {
  name: 'IdentitySelector',
  components: {
    ArrowDown,
    Plus,
    Check,
    MoreFilled,
    CreateProfileModal,
    EditProfileModal
  },
  emits: ['change'],
  setup(props, { emit }) {
    const identityStore = useCommunityIdentityStore()
    const userStore = useUserStore()
    
    // 响应式数据
    const showSelector = ref(false)
    const showCreateModal = ref(false)
    const showEditModal = ref(false)
    const editingProfile = ref(null)
    
    // 计算属性
    const realIdentity = computed(() => ({
      type: 'real',
      name: userStore.userInfo?.nickname || userStore.userInfo?.username || '用户',
      avatar: userStore.userInfo?.avatar,
      bgColor: '#409eff'
    }))
    
    const communityProfiles = computed(() => identityStore.profiles)
    
    const currentIdentity = computed(() => {
      const current = identityStore.currentIdentity
      if (current.type === 'real') {
        return {
          type: 'real',
          name: realIdentity.value.name,
          avatar: realIdentity.value.avatar,
          bgColor: '#409eff'
        }
      } else {
        const profile = communityProfiles.value.find(p => p.id === current.id)
        return {
          type: 'community',
          id: profile?.id,
          name: profile?.communityNickname || '社区身份',
          avatar: profile?.communityAvatar,
          bgColor: profile?.backgroundColor || '#409eff'
        }
      }
    })
    
    // 方法
    const selectIdentity = (type, profile = null) => {
      let newIdentity = { type }
      
      if (type === 'community' && profile) {
        newIdentity.id = profile.id
      }
      
      identityStore.setCurrentIdentity(newIdentity)
      showSelector.value = false
      emit('change', newIdentity)
    }
    
    const handleCreateSuccess = (newProfile) => {
      ElMessage.success('社区身份创建成功')
      identityStore.loadProfiles() // 刷新身份列表
      
      // 自动选中新创建的身份
      selectIdentity('community', newProfile)
    }
    
    const editProfile = (profile) => {
      editingProfile.value = profile
      showEditModal.value = true
    }
    
    const handleEditSuccess = () => {
      ElMessage.success('身份信息更新成功')
      identityStore.loadProfiles() // 刷新身份列表
    }
    
    const setDefaultProfile = async (profileId) => {
      try {
        await identityStore.setDefaultProfile(profileId)
        ElMessage.success('默认身份设置成功')
      } catch (error) {
        ElMessage.error('设置默认身份失败')
      }
    }
    
    const deleteProfile = async (profileId) => {
      try {
        await ElMessageBox.confirm(
          '删除后该身份发布的内容仍会保留，但无法再使用此身份。确定要删除吗？',
          '删除社区身份',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        await identityStore.deleteProfile(profileId)
        ElMessage.success('身份删除成功')
        
        // 如果删除的是当前选中的身份，切换到真实身份
        if (currentIdentity.value.type === 'community' && 
            currentIdentity.value.id === profileId) {
          selectIdentity('real')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除身份失败')
        }
      }
    }
    
    const manageCommunityProfiles = () => {
      showSelector.value = false
      // 跳转到身份管理页面
      // router.push('/student/community/identity-manager')
    }
    
    // 初始化
    onMounted(async () => {
      await identityStore.loadProfiles()
      
      // 如果没有设置当前身份，使用默认身份
      if (!identityStore.currentIdentity.type) {
        const defaultProfile = communityProfiles.value.find(p => p.isDefault)
        if (defaultProfile) {
          selectIdentity('community', defaultProfile)
        } else {
          selectIdentity('real')
        }
      }
    })
    
    // 点击外部关闭选择器
    const handleClickOutside = (event) => {
      if (!event.target.closest('.identity-selector')) {
        showSelector.value = false
      }
    }
    
    onMounted(() => {
      document.addEventListener('click', handleClickOutside)
    })
    
    onUnmounted(() => {
      document.removeEventListener('click', handleClickOutside)
    })
    
    return {
      showSelector,
      showCreateModal,
      showEditModal,
      editingProfile,
      realIdentity,
      communityProfiles,
      currentIdentity,
      selectIdentity,
      handleCreateSuccess,
      editProfile,
      handleEditSuccess,
      setDefaultProfile,
      deleteProfile,
      manageCommunityProfiles
    }
  }
}
</script>

<style scoped>
.identity-selector {
  position: relative;
  z-index: 100;
}

.current-identity {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  transition: all 0.3s ease;
}

.current-identity:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.identity-avatar {
  width: 32px;
  height: 32px;
  margin-right: 8px;
  position: relative;
}

.avatar-img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 14px;
}

.avatar-placeholder.real {
  background-color: #409eff;
}

.identity-info {
  flex: 1;
  min-width: 0;
}

.identity-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.identity-type {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.dropdown-icon {
  margin-left: 8px;
  transition: transform 0.3s ease;
}

.dropdown-icon.rotate {
  transform: rotate(180deg);
}

.selector-panel {
  position: absolute;
  top: 100%;
  left: 0;
  right: auto; /* 固定宽度时不强制拉伸到父宽度 */
  width: 320px; /* 保证文字不被挤成竖排 */
  background: white;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-top: 4px;
  z-index: 1000;
}

.selector-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  gap: 8px;
}

.selector-header span {
  white-space: nowrap; /* 防止标题被压成竖排 */
}

.create-btn {
  padding: 4px 8px;
  font-size: 12px;
}

.identity-list {
  max-height: 220px; /* 更紧凑的高度，避免挡住太多内容 */
  overflow-y: auto;
  overflow-x: hidden; /* 防止出现水平滚动条 */
  padding: 6px 0;
}

.identity-item {
  display: flex;
  align-items: center;
  padding: 6px 12px;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.identity-item:hover {
  background-color: #f5f7fa;
}

.identity-item.active {
  background-color: #ecf5ff;
}

.identity-item .identity-avatar {
  margin-right: 12px;
}

.identity-item .identity-info {
  flex: 1;
  min-width: 0;
}

.identity-desc {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 2px;
  font-size: 12px;
  color: #909399;
}

.post-count, .like-count {
  color: #909399;
}

.identity-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.check-icon {
  color: #67c23a;
}

.more-icon {
  padding: 4px;
  cursor: pointer;
  border-radius: 4px;
  transition: background-color 0.2s ease;
}

.more-icon:hover {
  background-color: #f0f0f0;
}

.selector-footer {
  padding: 8px 16px;
  border-top: 1px solid #f0f0f0;
  text-align: center;
}

/* 动画效果 */
.slide-down-enter-active,
.slide-down-leave-active {
  transition: all 0.3s ease;
}

.slide-down-enter-from {
  opacity: 0;
  transform: translateY(-10px);
}

.slide-down-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 危险操作样式 */
:deep(.el-dropdown-menu__item.danger) {
  color: #f56c6c;
}

:deep(.el-dropdown-menu__item.danger:hover) {
  background-color: #fef0f0;
  color: #f56c6c;
}
</style> 