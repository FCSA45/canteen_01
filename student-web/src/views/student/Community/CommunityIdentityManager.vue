<template>
  <div class="community-identity-manager">
    <div class="page-header">
      <div class="header-content">
        <div class="title-section">
          <el-button 
            type="text" 
            @click="goBack" 
            class="back-btn"
          >
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h1 class="page-title">
            <el-icon><User /></el-icon>
            社区身份管理
          </h1>
        </div>
        <p class="page-description">
          管理您的社区身份，创建不同的身份用于不同的社区交流场景
        </p>
      </div>
      
      <div class="header-actions">
        <el-button 
          type="primary" 
          @click="showCreateModal = true"
          :disabled="profiles.length >= maxProfiles"
        >
          <el-icon><Plus /></el-icon>
          创建新身份
        </el-button>
        
        <el-tooltip 
          v-if="profiles.length >= maxProfiles"
          content="最多创建10个社区身份"
          placement="bottom"
        >
          <el-icon class="help-icon"><QuestionFilled /></el-icon>
        </el-tooltip>
      </div>
    </div>

    <!-- 统计概览 -->
    <div class="stats-overview">
      <el-row :gutter="16">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon primary">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ profiles.length }}</div>
              <div class="stat-label">社区身份</div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon success">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ totalPosts }}</div>
              <div class="stat-label">总发帖数</div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon warning">
              <el-icon><ChatLineRound /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ totalComments }}</div>
              <div class="stat-label">总评论数</div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon danger">
              <el-icon><Star /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ totalLikes }}</div>
              <div class="stat-label">总获赞数</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 身份列表 -->
    <div class="identity-list">
      <div class="list-header">
        <h2>身份列表</h2>
        <div class="list-actions">
          <el-select 
            v-model="filterStatus" 
            placeholder="状态筛选"
            style="width: 120px"
            @change="handleFilterChange"
          >
            <el-option label="全部" value="all" />
            <el-option label="激活" value="active" />
            <el-option label="停用" value="inactive" />
          </el-select>
          
          <el-input
            v-model="searchKeyword"
            placeholder="搜索身份昵称"
            style="width: 200px"
            clearable
            @input="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </div>

      <div v-loading="loading" class="identity-cards">
        <div 
          v-for="profile in filteredProfiles" 
          :key="profile.id"
          class="identity-card"
          :class="{ 
            'is-default': profile.isDefault,
            'is-inactive': !profile.isActive 
          }"
        >
          <!-- 身份头像和基本信息 -->
          <div class="card-header">
            <div class="avatar-section">
              <div 
                class="identity-avatar" 
                :style="{ backgroundColor: profile.backgroundColor }"
              >
                <img 
                  v-if="profile.communityAvatar" 
                  :src="profile.communityAvatar" 
                  :alt="profile.communityNickname"
                  class="avatar-img"
                />
                <div v-else class="avatar-placeholder">
                  {{ profile.communityNickname && profile.communityNickname.length > 0 ? profile.communityNickname.charAt(0) : '用' }}
                </div>
              </div>
              
              <div class="basic-info">
                <div class="nickname">
                  {{ profile.communityNickname }}
                  <el-tag v-if="profile.isDefault" type="success" size="small">默认</el-tag>
                  <el-tag v-if="!profile.isActive" type="danger" size="small">停用</el-tag>
                </div>
                <div class="bio" v-if="profile.bio">{{ profile.bio }}</div>
                <div class="create-time">
                  创建于 {{ formatDate(profile.createdAt) }}
                </div>
              </div>
            </div>
            
            <div class="card-actions">
              <el-dropdown trigger="click" @command="handleCommand">
                <el-button type="text" size="small">
                  <el-icon><MoreFilled /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item 
                      :command="{ action: 'edit', profile }"
                      icon="Edit"
                    >
                      编辑身份
                    </el-dropdown-item>
                    <el-dropdown-item 
                      v-if="!profile.isDefault"
                      :command="{ action: 'setDefault', profile }"
                      icon="Star"
                    >
                      设为默认
                    </el-dropdown-item>
                    <el-dropdown-item 
                      :command="{ action: 'toggleActive', profile }"
                      :icon="profile.isActive ? 'Hide' : 'View'"
                    >
                      {{ profile.isActive ? '停用身份' : '激活身份' }}
                    </el-dropdown-item>
                    <el-dropdown-item 
                      :command="{ action: 'viewPosts', profile }"
                      icon="Document"
                    >
                      查看发帖
                    </el-dropdown-item>
                    <el-dropdown-item 
                      :command="{ action: 'delete', profile }"
                      class="danger"
                      icon="Delete"
                    >
                      删除身份
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>

          <!-- 个性标签 -->
          <div v-if="profile.personalityTags" class="tags-section">
            <el-tag
              v-for="tag in parsePersonalityTags(profile.personalityTags)"
              :key="tag"
              size="small"
              class="personality-tag"
            >
              {{ tag }}
            </el-tag>
          </div>

          <!-- 统计数据 -->
          <div class="stats-section">
            <div class="stat-item">
              <span class="stat-number">{{ profile.postCount || 0 }}</span>
              <span class="stat-text">发帖</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">{{ profile.commentCount || 0 }}</span>
              <span class="stat-text">评论</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">{{ profile.likeReceivedCount || 0 }}</span>
              <span class="stat-text">获赞</span>
            </div>
          </div>

          <!-- 快捷操作 -->
          <div class="quick-actions">
            <el-button 
              size="small" 
              @click="switchToIdentity(profile)"
              :disabled="!profile.isActive"
            >
              切换身份
            </el-button>
            <el-button 
              size="small" 
              type="primary" 
              @click="editProfile(profile)"
            >
              编辑
            </el-button>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="filteredProfiles.length === 0 && !loading" class="empty-state">
          <el-empty 
            :description="searchKeyword ? '未找到匹配的身份' : '还没有创建社区身份'"
            :image-size="120"
          >
            <el-button 
              v-if="!searchKeyword" 
              type="primary" 
              @click="showCreateModal = true"
            >
              创建第一个身份
            </el-button>
          </el-empty>
        </div>
      </div>
    </div>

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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User,
  Plus,
  QuestionFilled,
  ChatDotRound,
  ChatLineRound,
  Star,
  Search,
  MoreFilled,
  Edit,
  Hide,
  View,
  Document,
  Delete,
  ArrowLeft
} from '@element-plus/icons-vue'
import { useCommunityIdentityStore } from '@/stores/community-identity'
import CreateProfileModal from '@/components/Community/CreateProfileModal.vue'
import EditProfileModal from '@/components/Community/EditProfileModal.vue'

export default {
  name: 'CommunityIdentityManager',
  components: {
    User,
    Plus,
    QuestionFilled,
    ChatDotRound,
    ChatLineRound,
    Star,
    Search,
    MoreFilled,
    Edit,
    Hide,
    View,
    Document,
    Delete,
    ArrowLeft,
    CreateProfileModal,
    EditProfileModal
  },
  setup() {
    const router = useRouter()
    const identityStore = useCommunityIdentityStore()
    
    // 响应式数据
    const loading = ref(false)
    const showCreateModal = ref(false)
    const showEditModal = ref(false)
    const editingProfile = ref(null)
    const filterStatus = ref('all')
    const searchKeyword = ref('')
    const maxProfiles = 10
    
    // 计算属性
    const profiles = computed(() => identityStore.profiles)
    
    const filteredProfiles = computed(() => {
      let result = profiles.value
      
      // 状态筛选
      if (filterStatus.value === 'active') {
        result = result.filter(p => p.isActive)
      } else if (filterStatus.value === 'inactive') {
        result = result.filter(p => !p.isActive)
      }
      
      // 关键词搜索
      if (searchKeyword.value) {
        const keyword = searchKeyword.value.toLowerCase()
        result = result.filter(p => 
          p.communityNickname.toLowerCase().includes(keyword) ||
          (p.bio && p.bio.toLowerCase().includes(keyword))
        )
      }
      
      return result
    })
    
    const totalPosts = computed(() => {
      return profiles.value.reduce((sum, profile) => sum + (profile.postCount || 0), 0)
    })
    
    const totalComments = computed(() => {
      return profiles.value.reduce((sum, profile) => sum + (profile.commentCount || 0), 0)
    })
    
    const totalLikes = computed(() => {
      return profiles.value.reduce((sum, profile) => sum + (profile.likeReceivedCount || 0), 0)
    })
    
    // 方法
    const formatDate = (dateString) => {
      if (!dateString) return '-'
      try {
        return new Date(dateString).toLocaleDateString('zh-CN')
      } catch (error) {
        return '-'
      }
    }
    
    const parsePersonalityTags = (tagsString) => {
      try {
        const tags = JSON.parse(tagsString || '[]')
        return Array.isArray(tags) ? tags : []
      } catch (error) {
        return []
      }
    }
    
    const handleFilterChange = () => {
      // 筛选状态改变时的处理
    }
    
    const handleSearch = () => {
      // 搜索输入时的处理
    }
    
    const handleCommand = async (command) => {
      const { action, profile } = command
      
      switch (action) {
        case 'edit':
          editProfile(profile)
          break
        case 'setDefault':
          await setDefaultProfile(profile)
          break
        case 'toggleActive':
          await toggleProfileActive(profile)
          break
        case 'viewPosts':
          viewProfilePosts(profile)
          break
        case 'delete':
          await deleteProfile(profile)
          break
      }
    }
    
    const editProfile = (profile) => {
      editingProfile.value = profile
      showEditModal.value = true
    }
    
    const setDefaultProfile = async (profile) => {
      try {
        await identityStore.setDefaultProfile(profile.id)
        ElMessage.success('默认身份设置成功')
      } catch (error) {
        ElMessage.error('设置默认身份失败')
      }
    }
    
    const toggleProfileActive = async (profile) => {
      try {
        const newStatus = !profile.isActive
        await identityStore.setProfileActive(profile.id, newStatus)
        ElMessage.success(`身份已${newStatus ? '激活' : '停用'}`)
      } catch (error) {
        ElMessage.error(`${profile.isActive ? '停用' : '激活'}身份失败`)
      }
    }
    
    const viewProfilePosts = (profile) => {
      // 跳转到该身份的发帖列表页面
      router.push({
        name: 'CommunityProfilePosts',
        params: { profileId: profile.id }
      })
    }
    
    const deleteProfile = async (profile) => {
      try {
        await ElMessageBox.confirm(
          '删除后该身份发布的内容仍会保留，但无法再使用此身份。确定要删除吗？',
          '删除社区身份',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        await identityStore.deleteProfile(profile.id)
        ElMessage.success('身份删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除身份失败')
        }
      }
    }
    
    const switchToIdentity = (profile) => {
      identityStore.setCurrentIdentity({
        type: 'community',
        id: profile.id
      })
      ElMessage.success(`已切换到身份：${profile.communityNickname}`)
    }
    
    const handleCreateSuccess = () => {
      ElMessage.success('社区身份创建成功')
      loadProfiles()
    }
    
    const handleEditSuccess = () => {
      ElMessage.success('身份信息更新成功')
      loadProfiles()
    }
    
    const loadProfiles = async () => {
      loading.value = true
      try {
        await identityStore.loadProfiles()
        await identityStore.loadStats()
      } catch (error) {
        console.error('加载身份列表失败:', error)
      } finally {
        loading.value = false
      }
    }
    
    const goBack = () => {
      router.back()
    }
    
    // 初始化
    onMounted(() => {
      loadProfiles()
    })
    
    return {
      loading,
      showCreateModal,
      showEditModal,
      editingProfile,
      filterStatus,
      searchKeyword,
      maxProfiles,
      profiles,
      filteredProfiles,
      totalPosts,
      totalComments,
      totalLikes,
      formatDate,
      parsePersonalityTags,
      handleFilterChange,
      handleSearch,
      handleCommand,
      editProfile,
      switchToIdentity,
      handleCreateSuccess,
      handleEditSuccess,
      goBack
    }
  }
}
</script>

<style scoped>
.community-identity-manager {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.header-content {
  flex: 1;
}

.title-section {
  display: flex;
  align-items: center;
  gap: 8px;
}

.back-btn {
  padding: 8px 12px;
  color: #409eff;
  font-size: 14px;
  font-weight: 500;
  background: none;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 4px;
}

.back-btn:hover {
  background: rgba(64, 158, 255, 0.1);
  color: #337ecc;
  transform: translateX(-2px);
}

.back-btn:active {
  transform: translateX(-1px);
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-description {
  font-size: 14px;
  color: #606266;
  margin: 0;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.help-icon {
  color: #909399;
  cursor: help;
}

.stats-overview {
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  gap: 16px;
  transition: transform 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.stat-icon.primary {
  background: linear-gradient(135deg, #409eff, #66b3ff);
}

.stat-icon.success {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.stat-icon.warning {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.stat-icon.danger {
  background: linear-gradient(135deg, #f56c6c, #f78989);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.identity-list {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.list-header h2 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.list-actions {
  display: flex;
  gap: 12px;
}

.identity-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.identity-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  transition: all 0.3s ease;
  background: white;
}

.identity-card:hover {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.identity-card.is-default {
  border-color: #67c23a;
  background: linear-gradient(135deg, #f0f9ff, #ecf5ff);
}

.identity-card.is-inactive {
  opacity: 0.6;
  background: #f5f7fa;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.avatar-section {
  display: flex;
  gap: 12px;
  flex: 1;
}

.identity-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  color: white;
  font-size: 18px;
  font-weight: bold;
}

.basic-info {
  flex: 1;
  min-width: 0;
}

.nickname {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.bio {
  font-size: 12px;
  color: #606266;
  margin-bottom: 4px;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.create-time {
  font-size: 11px;
  color: #909399;
}

.card-actions {
  flex-shrink: 0;
}

.tags-section {
  margin-bottom: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.personality-tag {
  font-size: 11px;
  height: 20px;
  line-height: 18px;
  padding: 0 6px;
}

.stats-section {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  padding: 8px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item {
  text-align: center;
  flex: 1;
}

.stat-number {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.stat-text {
  font-size: 11px;
  color: #909399;
  margin-top: 2px;
}

.quick-actions {
  display: flex;
  gap: 8px;
}

.quick-actions .el-button {
  flex: 1;
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 40px 20px;
}

/* 下拉菜单危险操作样式 */
:deep(.el-dropdown-menu__item.danger) {
  color: #f56c6c;
}

:deep(.el-dropdown-menu__item.danger:hover) {
  background-color: #fef0f0;
  color: #f56c6c;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .community-identity-manager {
    padding: 12px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
    padding: 16px 0;
  }
  
  .page-title {
    font-size: 20px;
    text-align: center;
  }
  
  .page-description {
    text-align: center;
    font-size: 13px;
  }
  
  .header-actions {
    justify-content: center;
  }
  
  /* 移动端统计概览优化 */
  .stats-overview {
    margin-bottom: 16px;
  }
  
  .stats-overview :deep(.el-row) {
    margin: 0 -4px;
  }
  
  .stats-overview :deep(.el-col) {
    padding: 0 4px;
    margin-bottom: 8px;
  }
  
  .stat-card {
    padding: 12px;
    flex-direction: column;
    text-align: center;
    gap: 8px;
  }
  
  .stat-icon {
    width: 36px;
    height: 36px;
    font-size: 16px;
  }
  
  .stat-value {
    font-size: 20px;
  }
  
  .stat-label {
    font-size: 11px;
  }
  
  /* 身份列表区域优化 */
  .identity-list {
    padding: 16px;
    margin: 0 -12px;
  }
  
  .list-header {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  
  .list-header h2 {
    font-size: 16px;
    text-align: center;
  }
  
  .list-actions {
    flex-direction: column;
    gap: 8px;
  }
  
  .list-actions .el-select,
  .list-actions .el-input {
    width: 100% !important;
  }
  
  /* 身份卡片网格优化 */
  .identity-cards {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  
  .identity-card {
    padding: 16px;
    border-radius: 12px;
  }
  
  .card-header {
    margin-bottom: 12px;
  }
  
  .avatar-section {
    gap: 12px;
  }
  
  .identity-avatar {
    width: 44px;
    height: 44px;
  }
  
  .avatar-placeholder {
    font-size: 16px;
  }
  
  .nickname {
    font-size: 15px;
    flex-wrap: wrap;
    gap: 6px;
  }
  
  .bio {
    font-size: 12px;
    -webkit-line-clamp: 1;
  }
  
  .create-time {
    font-size: 10px;
  }
  
  /* 标签区域优化 */
  .tags-section {
    margin-bottom: 10px;
  }
  
  .personality-tag {
    font-size: 10px;
    height: 18px;
    line-height: 16px;
    padding: 0 4px;
  }
  
  /* 统计区域优化 */
  .stats-section {
    padding: 6px 0;
    margin-bottom: 10px;
  }
  
  .stat-number {
    font-size: 14px;
  }
  
  .stat-text {
    font-size: 10px;
  }
  
  /* 快捷操作优化 */
  .quick-actions {
    gap: 6px;
  }
  
  .quick-actions .el-button {
    padding: 6px 12px;
    font-size: 12px;
    border-radius: 16px;
  }
  
  /* 空状态优化 */
  .empty-state {
    padding: 30px 16px;
  }
  
  .empty-state :deep(.el-empty) {
    padding: 20px 0;
  }
  
  .empty-state :deep(.el-empty__description) {
    margin: 12px 0;
    font-size: 13px;
  }
  
  .empty-state :deep(.el-button) {
    padding: 8px 16px;
    font-size: 13px;
  }
}

/* 更小屏幕适配 */
@media (max-width: 480px) {
  .community-identity-manager {
    padding: 8px;
  }
  
  .page-header {
    padding: 12px 0;
  }
  
  .page-title {
    font-size: 18px;
  }
  
  .page-description {
    font-size: 12px;
  }
  
  .header-actions .el-button {
    padding: 8px 12px;
    font-size: 12px;
  }
  
  /* 超小屏幕统计卡片 */
  .stats-overview :deep(.el-col) {
    margin-bottom: 6px;
  }
  
  .stat-card {
    padding: 10px;
    gap: 6px;
  }
  
  .stat-icon {
    width: 32px;
    height: 32px;
    font-size: 14px;
  }
  
  .stat-value {
    font-size: 18px;
  }
  
  .stat-label {
    font-size: 10px;
  }
  
  /* 身份列表优化 */
  .identity-list {
    padding: 12px;
  }
  
  .list-header h2 {
    font-size: 15px;
  }
  
  .identity-cards {
    gap: 10px;
  }
  
  .identity-card {
    padding: 12px;
  }
  
  .identity-avatar {
    width: 40px;
    height: 40px;
  }
  
  .avatar-placeholder {
    font-size: 14px;
  }
  
  .nickname {
    font-size: 14px;
  }
  
  .bio {
    font-size: 11px;
  }
  
  .create-time {
    font-size: 9px;
  }
  
  .quick-actions .el-button {
    padding: 4px 8px;
    font-size: 11px;
  }
}

/* 下拉菜单移动端优化 */
@media (max-width: 768px) {
  :deep(.el-dropdown-menu) {
    min-width: 120px;
  }
  
  :deep(.el-dropdown-menu__item) {
    padding: 8px 12px;
    font-size: 13px;
  }
}
</style> 