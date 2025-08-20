<template>
  <div class="community-square">
    <!-- 顶部搜索栏 -->
    <div class="header-section">
      <div class="search-bar">
        <!-- 身份管理入口 -->
        <div class="identity-section">
          <el-dropdown trigger="click" @command="handleIdentityCommand">
            <div class="current-identity-display">
              <div 
                class="identity-avatar-small" 
                :style="{ backgroundColor: currentIdentity.bgColor }"
              >
                <img 
                  v-if="currentIdentity.avatar" 
                  :src="currentIdentity.avatar" 
                  :alt="currentIdentity.name"
                  class="avatar-img"
                />
                <div v-else class="avatar-placeholder-small">
                  {{ currentIdentity.name && currentIdentity.name.length > 0 ? currentIdentity.name.charAt(0) : '用' }}
                </div>
              </div>
              <div class="identity-info-small">
                <div class="identity-name-small">{{ currentIdentity.name }}</div>
                <div class="identity-type-small">{{ currentIdentity.type === 'real' ? '真实' : '社区' }}</div>
              </div>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            
            <template #dropdown>
              <el-dropdown-menu class="identity-dropdown">
                <el-dropdown-item 
                  command="switch"
                  icon="Switch"
                  class="dropdown-header"
                >
                  切换身份
                </el-dropdown-item>
                <el-dropdown-item 
                  :command="{ action: 'select', identity: realIdentity }"
                  :class="{ active: currentIdentity.type === 'real' }"
                  class="identity-option"
                >
                  <div class="option-content">
                    <div class="option-avatar real">
                      {{ realIdentity.name && realIdentity.name.length > 0 ? realIdentity.name.charAt(0) : '用' }}
                    </div>
                    <div class="option-info">
                      <div class="option-name">{{ realIdentity.name }}</div>
                      <div class="option-desc">真实身份</div>
                    </div>
                    <el-icon v-if="currentIdentity.type === 'real'" class="check-icon">
                      <Check />
                    </el-icon>
                  </div>
                </el-dropdown-item>
                
                <el-dropdown-item 
                  v-for="profile in communityProfiles.slice(0, 3)" 
                  :key="profile.id"
                  :command="{ action: 'select', identity: { type: 'community', ...profile } }"
                  :class="{ active: currentIdentity.id === profile.id && currentIdentity.type === 'community' }"
                  class="identity-option"
                >
                  <div class="option-content">
                    <div 
                      class="option-avatar" 
                      :style="{ backgroundColor: profile.backgroundColor }"
                    >
                      <img 
                        v-if="profile.communityAvatar" 
                        :src="profile.communityAvatar" 
                        :alt="profile.communityNickname"
                        class="option-avatar-img"
                      />
                      <div v-else class="option-avatar-text">
                        {{ profile.communityNickname && profile.communityNickname.length > 0 ? profile.communityNickname.charAt(0) : '用' }}
                      </div>
                    </div>
                    <div class="option-info">
                      <div class="option-name">{{ profile.communityNickname }}</div>
                      <div class="option-desc">{{ profile.postCount }}帖 · {{ profile.likeReceivedCount }}赞</div>
                    </div>
                    <el-icon 
                      v-if="currentIdentity.id === profile.id && currentIdentity.type === 'community'" 
                      class="check-icon"
                    >
                      <Check />
                    </el-icon>
                  </div>
                </el-dropdown-item>
                
                <el-dropdown-item divided command="manage" icon="Setting">
                  管理身份
                </el-dropdown-item>
                <el-dropdown-item command="create" icon="Plus">
                  创建新身份
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        
        <el-input
          v-model="searchKeyword"
          placeholder="搜索帖子、话题..."
          prefix-icon="Search"
          @keyup.enter="handleSearch"
          @click="showSearchModal"
          readonly
          clearable
        />
        <el-button type="primary" @click="showSearchModal" class="search-btn">
          搜索
        </el-button>
      </div>
    </div>

    <!-- 分类选项卡 -->
    <div class="category-tabs">
      <el-scrollbar>
        <div class="tabs-container">
          <div 
            v-for="category in categories" 
            :key="category.id"
            :class="['tab-item', { active: activeCategory === category.id }]"
            @click="switchCategory(category.id)"
          >
            <span class="tab-icon">{{ category.icon }}</span>
            <span class="tab-name">{{ category.name }}</span>
            <span v-if="category.postCount" class="post-count">{{ category.postCount }}</span>
          </div>
        </div>
      </el-scrollbar>
    </div>

    <!-- 排序选项 -->
    <div class="sort-options">
      <el-radio-group v-model="sortType" @change="handleSortChange" size="small">
        <el-radio-button value="latest">最新</el-radio-button>
        <el-radio-button value="hot">热门</el-radio-button>
        <el-radio-button value="comment">评论</el-radio-button>
      </el-radio-group>
      
      <el-button 
        type="primary" 
        size="small" 
        @click="navigateToCreatePost"
        class="create-btn"
      >
        <el-icon><Plus /></el-icon>
        发布
      </el-button>
    </div>

    <!-- 帖子列表 -->
    <div class="post-list-container">
      <el-scrollbar class="post-scrollbar">
        <div 
          v-infinite-scroll="loadMorePosts"
          :infinite-scroll-disabled="loading || noMore"
          class="post-list"
        >
          <!-- 置顶帖子 -->
          <div v-if="topPosts.length > 0 && currentPage === 1" class="top-posts-section">
            <div class="section-title">
              <el-icon><Top /></el-icon>
              置顶帖子
            </div>
            <PostCard
              v-for="post in topPosts"
              :key="`top-${post.id}`"
              :post="post"
              :is-top="true"
              @like="handlePostLike"
              @collect="handlePostCollect"
              @comment="navigateToPostDetail"
              @click="navigateToPostDetail"
            />
          </div>

          <!-- 普通帖子 -->
          <div class="normal-posts-section">
            <PostCard
              v-for="post in posts"
              :key="post.id"
              :post="post"
              @like="handlePostLike"
              @collect="handlePostCollect"
              @comment="navigateToPostDetail"
              @click="navigateToPostDetail"
            />
          </div>

          <!-- 加载状态 -->
          <div v-if="loading" class="loading-container">
            <el-skeleton :rows="3" animated />
          </div>

          <!-- 没有更多数据 -->
          <div v-if="noMore && posts.length > 0" class="no-more">
            <el-divider>没有更多帖子了</el-divider>
          </div>

          <!-- 空状态 -->
          <div v-if="!loading && posts.length === 0" class="empty-state">
            <el-empty description="暂无帖子">
              <el-button type="primary" @click="navigateToCreatePost">
                发布第一个帖子
              </el-button>
            </el-empty>
          </div>
        </div>
      </el-scrollbar>
    </div>

    <!-- 悬浮发布按钮 -->
    <el-button
      type="primary"
      class="floating-create-btn"
      circle
      size="large"
      @click="navigateToCreatePost"
    >
      <el-icon size="20"><Edit /></el-icon>
    </el-button>

    <!-- 搜索模态框 -->
    <SearchModal
      v-model="searchModalVisible"
      @select-post="handleSelectPost"
    />
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Search, Top, Edit, ArrowDown, Check } from '@element-plus/icons-vue'
import PostCard from './components/PostCard.vue'
import SearchModal from './components/SearchModal.vue'
import { useCommunityStore } from '@/store/community'
import { useCommunityIdentityStore } from '@/stores/community-identity'
import { useUserStore } from '@/stores/user'
import { 
  getPostList, 
  getTopPosts, 
  getCategoryList, 
  togglePostLike, 
  togglePostCollection,
  searchPosts 
} from '@/api/community'

export default {
  name: 'CommunitySquare',
  components: {
    PostCard,
    SearchModal,
    Plus,
    Search,
    Top,
    Edit,
    ArrowDown,
    Check
  },
  setup() {
    const router = useRouter()
    const communityStore = useCommunityStore()
    const identityStore = useCommunityIdentityStore()
    const userStore = useUserStore()
    
    // 响应式数据
    const searchKeyword = ref('')
    const searchModalVisible = ref(false)
    const activeCategory = ref(0) // 0表示全部
    const sortType = ref('latest')
    const loading = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const noMore = ref(false)
    
    const posts = ref([])
    const topPosts = ref([])
    const categories = ref([
      { id: 0, name: '全部', icon: '📋', postCount: 0 }
    ])

    // 计算属性 - 身份相关
    const communityProfiles = computed(() => identityStore.profiles)
    
    const realIdentity = computed(() => ({
      type: 'real',
      id: 'real',
      name: userStore.realName || '真实身份',
      bgColor: '#409eff'
    }))
    
    const currentIdentity = computed(() => {
      const current = identityStore.currentIdentity
      if (current.type === 'real') {
        return realIdentity.value
      } else {
        const profile = identityStore.profiles.find(p => p.id === current.id)
        return profile ? {
          type: 'community',
          id: profile.id,
          name: profile.communityNickname,
          avatar: profile.communityAvatar,
          bgColor: profile.backgroundColor,
          postCount: profile.postCount || 0,
          likeReceivedCount: profile.likeReceivedCount || 0
        } : realIdentity.value
      }
    })

    // 使用状态管理
    const initializeStore = async () => {
      try {
        await communityStore.loadCategories()
        categories.value = communityStore.categories
      } catch (error) {
        console.error('初始化失败:', error)
      }
    }

    // 显示搜索模态框
    const showSearchModal = () => {
      searchModalVisible.value = true
    }

    // 处理搜索结果选择
    const handleSelectPost = (post) => {
      navigateToPostDetail(post)
    }

    // 加载分类列表
    const loadCategories = async () => {
      try {
        const response = await getCategoryList()
        if (response.code === 200) {
          categories.value = [
            { id: 0, name: '全部', icon: '📋', postCount: 0 },
            ...response.data.map(cat => ({
              id: cat.id,
              name: cat.name,
              icon: cat.icon || '📝',
              postCount: cat.postCount || 0
            }))
          ]
        }
      } catch (error) {
        console.error('加载分类失败:', error)
      }
    }

    // 加载置顶帖子
    const loadTopPosts = async () => {
      try {
        const params = {}
        if (activeCategory.value > 0) {
          params.categoryId = activeCategory.value
        }
        const response = await getTopPosts(params)
        if (response.code === 200) {
          topPosts.value = response.data || []
        }
      } catch (error) {
        console.error('加载置顶帖子失败:', error)
      }
    }

    // 加载帖子列表
    const loadPosts = async (isRefresh = false) => {
      if (loading.value) return
      
      loading.value = true
      
      try {
        const params = {
          current: isRefresh ? 1 : currentPage.value,
          size: pageSize.value,
          orderBy: sortType.value
        }
        
        if (activeCategory.value > 0) {
          params.categoryId = activeCategory.value
        }

        let response
        if (searchKeyword.value.trim()) {
          params.keyword = searchKeyword.value.trim()
          response = await searchPosts(params)
        } else {
          response = await getPostList(params)
        }

        if (response.code === 200) {
          const newPosts = response.data.records || []
          
          if (isRefresh) {
            posts.value = newPosts
            currentPage.value = 1
            noMore.value = false
          } else {
            posts.value.push(...newPosts)
          }
          
          // 判断是否还有更多数据
          if (newPosts.length < pageSize.value) {
            noMore.value = true
          } else {
            currentPage.value++
          }
        }
      } catch (error) {
        console.error('加载帖子失败:', error)
        ElMessage.error('加载帖子失败')
      } finally {
        loading.value = false
      }
    }

    // 加载更多帖子
    const loadMorePosts = () => {
      if (!loading.value && !noMore.value) {
        loadPosts(false)
      }
    }

    // 刷新数据
    const refreshData = async () => {
      await Promise.all([
        loadTopPosts(),
        loadPosts(true)
      ])
    }

    // 切换分类
    const switchCategory = (categoryId) => {
      if (activeCategory.value !== categoryId) {
        activeCategory.value = categoryId
        // 使用状态管理
        communityStore.setCategory(categoryId)
        refreshData()
      }
    }

    // 排序变化
    const handleSortChange = () => {
      // 使用状态管理
      communityStore.setSort(sortType.value)
      refreshData()
    }

    // 搜索处理
    const handleSearch = () => {
      // 使用状态管理
      communityStore.setSearchKeyword(searchKeyword.value)
      refreshData()
    }

    // 帖子点赞
    const handlePostLike = async (post) => {
      try {
        const response = await togglePostLike(post.id)
        if (response.code === 200) {
          // 更新点赞状态
          post.isLiked = !post.isLiked
          post.likeCount += post.isLiked ? 1 : -1
          
          // 更新状态管理
          communityStore.togglePostLike(post.id, post.isLiked)
          
          ElMessage.success(post.isLiked ? '点赞成功' : '取消点赞')
        }
      } catch (error) {
        console.error('点赞操作失败:', error)
        ElMessage.error('操作失败')
      }
    }

    // 帖子收藏
    const handlePostCollect = async (post) => {
      try {
        const response = await togglePostCollection(post.id)
        if (response.code === 200) {
          // 更新收藏状态
          post.isCollected = !post.isCollected
          post.collectCount += post.isCollected ? 1 : -1
          
          // 更新状态管理
          communityStore.togglePostCollect(post.id, post.isCollected)
          
          ElMessage.success(post.isCollected ? '收藏成功' : '取消收藏')
        }
      } catch (error) {
        console.error('收藏操作失败:', error)
        ElMessage.error('操作失败')
      }
    }

    // 导航到帖子详情
    const navigateToPostDetail = (post) => {
      router.push(`/student/post/${post.id}`)
    }

    // 导航到发布帖子
    const navigateToCreatePost = () => {
      router.push('/student/create-post')
    }

    // 身份管理相关方法
    const handleIdentityCommand = (command) => {
      if (typeof command === 'string') {
        if (command === 'manage') {
          router.push('/student/community/identity-manager')
        } else if (command === 'create') {
          router.push('/student/community/identity-manager')
        }
      } else if (command.action === 'select') {
        // 切换身份
        if (command.identity.type === 'real') {
          identityStore.setCurrentIdentity({ type: 'real' })
        } else {
          identityStore.setCurrentIdentity({ 
            type: 'community', 
            id: command.identity.id 
          })
        }
        ElMessage.success(`已切换到${command.identity.name}`)
      }
    }

    // 初始化身份数据
    const initializeIdentity = async () => {
      try {
        await identityStore.loadProfiles()
      } catch (error) {
        console.error('加载身份数据失败:', error)
      }
    }

    // 监听分类和排序变化
    watch([activeCategory, sortType], () => {
      refreshData()
    })

    // 组件挂载时加载数据
    onMounted(async () => {
      await initializeStore()
      await loadCategories()
      await refreshData()
      await initializeIdentity()
    })

    return {
      searchKeyword,
      searchModalVisible,
      activeCategory,
      sortType,
      loading,
      noMore,
      posts,
      topPosts,
      categories,
      currentPage,
      showSearchModal,
      handleSelectPost,
      switchCategory,
      handleSortChange,
      handleSearch,
      handlePostLike,
      handlePostCollect,
      navigateToPostDetail,
      navigateToCreatePost,
      loadMorePosts,
      refreshData,
      handleIdentityCommand,
      // 身份相关
      currentIdentity,
      realIdentity,
      communityProfiles
    }
  }
}
</script>

<style scoped>
.community-square {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  position: relative;
}

/* 头部搜索区域 */
.header-section {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  padding: 16px;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.08);
}

.search-bar {
  display: flex;
  gap: 8px;
  max-width: 600px;
  margin: 0 auto;
  align-items: center;
}

/* 身份管理入口样式 */
.identity-section {
  flex-shrink: 0;
}

.current-identity-display {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  border-radius: 20px;
  background: rgba(64, 158, 255, 0.1);
  border: 1px solid rgba(64, 158, 255, 0.2);
  cursor: pointer;
  transition: all 0.3s;
  user-select: none;
}

.current-identity-display:hover {
  background: rgba(64, 158, 255, 0.15);
  border-color: #409eff;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.identity-avatar-small {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
}

.identity-avatar-small .avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder-small {
  color: white;
  font-size: 12px;
}

.identity-info-small {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.identity-name-small {
  font-size: 12px;
  font-weight: 600;
  color: #303133;
  line-height: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 60px;
}

.identity-type-small {
  font-size: 10px;
  color: #606266;
  line-height: 1;
}

.dropdown-arrow {
  font-size: 10px;
  color: #909399;
  transition: transform 0.3s;
}

.current-identity-display:hover .dropdown-arrow {
  color: #409eff;
  transform: rotate(180deg);
}

/* 身份下拉菜单样式 */
.identity-dropdown {
  min-width: 240px !important;
  border-radius: 12px !important;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12) !important;
  border: 1px solid rgba(0, 0, 0, 0.06) !important;
}

.dropdown-header {
  background: rgba(64, 158, 255, 0.05) !important;
  color: #409eff !important;
  font-weight: 600 !important;
  pointer-events: none !important;
}

.identity-option {
  padding: 0 !important;
}

.identity-option:hover {
  background: rgba(64, 158, 255, 0.05) !important;
}

.identity-option.active {
  background: rgba(64, 158, 255, 0.1) !important;
}

.option-content {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  width: 100%;
}

.option-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
  color: white;
  font-size: 12px;
  font-weight: 600;
}

.option-avatar.real {
  background: #409eff;
}

.option-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.option-avatar-text {
  color: white;
}

.option-info {
  flex: 1;
  min-width: 0;
}

.option-name {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
  line-height: 1.2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.option-desc {
  font-size: 11px;
  color: #909399;
  line-height: 1;
  margin-top: 2px;
}

.check-icon {
  color: #67c23a;
  font-size: 14px;
  flex-shrink: 0;
}

/* 分类选项卡 */
.category-tabs {
  background: white;
  padding: 16px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 84px;
  z-index: 99;
  backdrop-filter: blur(20px);
}

.tabs-container {
  display: flex;
  gap: 8px;
  padding: 0 16px;
  min-width: max-content;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 12px 20px;
  border-radius: 24px;
  background: #f8f9fa;
  color: #666;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  font-weight: 500;
  font-size: 14px;
  white-space: nowrap;
  user-select: none;
  border: 1px solid transparent;
}

.tab-item:hover {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.tab-item.active {
  background: linear-gradient(135deg, #409eff, #667eea);
  color: white;
  border-color: #409eff;
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.4);
}

.tab-icon {
  font-size: 16px;
  line-height: 1;
}

.tab-name {
  font-weight: 600;
}

.post-count {
  background: rgba(255, 255, 255, 0.3);
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.tab-item.active .post-count {
  background: rgba(255, 255, 255, 0.2);
}

/* 排序选项 */
.sort-options {
  background: white;
  padding: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 152px;
  z-index: 98;
  backdrop-filter: blur(20px);
}

.sort-options :deep(.el-radio-group) {
  background: #f8f9fa;
  border-radius: 20px;
  padding: 4px;
}

.sort-options :deep(.el-radio-button__inner) {
  border-radius: 16px;
  border: none;
  background: transparent;
  padding: 8px 16px;
  font-weight: 500;
  transition: all 0.3s;
}

.sort-options :deep(.el-radio-button:first-child .el-radio-button__inner) {
  border-radius: 16px;
}

.sort-options :deep(.el-radio-button:last-child .el-radio-button__inner) {
  border-radius: 16px;
}

.sort-options :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #409eff, #667eea);
  color: white;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.create-btn {
  border-radius: 20px;
  padding: 0 20px;
  background: linear-gradient(135deg, #52c41a, #73d13d);
  border: none;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(82, 196, 26, 0.3);
  transition: all 0.3s;
}

.create-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(82, 196, 26, 0.4);
}

/* 帖子列表容器 */
.post-list-container {
  flex: 1;
  background: transparent;
  padding: 0 16px 16px;
}

.post-scrollbar {
  height: calc(100vh - 220px);
}

.post-list {
  max-width: 680px;
  margin: 0 auto;
  padding-top: 16px;
}

/* 置顶帖子区域 */
.top-posts-section {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 16px;
  padding: 12px 20px;
  background: linear-gradient(135deg, #fff5f5, #ffe7e7);
  border-radius: 16px;
  border-left: 4px solid #ff4757;
}

.section-title .el-icon {
  color: #ff4757;
  font-size: 18px;
}

/* 加载状态 */
.loading-container {
  padding: 24px;
  text-align: center;
}

.loading-container :deep(.el-skeleton__item) {
  border-radius: 12px;
}

/* 没有更多数据 */
.no-more {
  padding: 24px 0;
  text-align: center;
}

.no-more :deep(.el-divider__text) {
  color: #999;
  font-size: 13px;
  background: transparent;
}

/* 空状态 */
.empty-state {
  padding: 60px 20px;
  text-align: center;
}

.empty-state :deep(.el-empty__description p) {
  color: #999;
  font-size: 15px;
}

.empty-state :deep(.el-button) {
  border-radius: 20px;
  padding: 12px 24px;
  background: linear-gradient(135deg, #409eff, #667eea);
  border: none;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.3);
}

/* 悬浮发布按钮 */
.floating-create-btn {
  position: fixed;
  bottom: 24px;
  right: 24px;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #52c41a, #73d13d);
  border: none;
  box-shadow: 0 8px 32px rgba(82, 196, 26, 0.4);
  z-index: 1000;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.floating-create-btn:hover {
  transform: translateY(-4px) scale(1.1);
  box-shadow: 0 12px 48px rgba(82, 196, 26, 0.6);
}

.floating-create-btn .el-icon {
  color: white;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .header-section {
    padding: 12px 16px;
  }
  
  .search-bar {
    gap: 8px;
  }
  
  .search-btn {
    padding: 0 16px;
    font-size: 14px;
  }
  
  .category-tabs {
    top: 72px;
    padding: 12px 0;
  }
  
  .tabs-container {
    gap: 6px;
    padding: 0 12px;
  }
  
  .tab-item {
    padding: 10px 16px;
    font-size: 13px;
  }
  
  .tab-icon {
    font-size: 14px;
  }
  
  .sort-options {
    top: 128px;
    padding: 12px 16px;
  }
  
  .sort-options :deep(.el-radio-button__inner) {
    padding: 6px 12px;
    font-size: 13px;
  }
  
  .create-btn {
    padding: 0 16px;
    font-size: 13px;
  }
  
  .post-list-container {
    padding: 0 12px 12px;
  }
  
  .post-scrollbar {
    height: calc(100vh - 180px);
  }
  
  .post-list {
    padding-top: 12px;
  }
  
  .section-title {
    font-size: 15px;
    padding: 10px 16px;
    margin-bottom: 12px;
  }
  
  .floating-create-btn {
    width: 48px;
    height: 48px;
    bottom: 20px;
    right: 20px;
  }
  
  .floating-create-btn .el-icon {
    font-size: 18px;
  }
}

@media (max-width: 480px) {
  .header-section {
    padding: 10px 12px;
  }
  
  .category-tabs {
    top: 64px;
  }
  
  .sort-options {
    top: 116px;
    padding: 10px 12px;
  }
  
  .post-list-container {
    padding: 0 8px 8px;
  }
  
  .floating-create-btn {
    width: 44px;
    height: 44px;
    bottom: 16px;
    right: 16px;
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .community-square {
    background: linear-gradient(135deg, #1a1a1a 0%, #2d3748 100%);
  }
  
  .header-section {
    background: rgba(42, 42, 42, 0.95);
    border-bottom-color: rgba(255, 255, 255, 0.1);
  }
  
  .category-tabs {
    background: rgba(42, 42, 42, 0.95);
    border-bottom-color: rgba(255, 255, 255, 0.1);
  }
  
  .tab-item {
    background: #3a3a3a;
    color: #ccc;
  }
  
  .tab-item:hover {
    background: rgba(64, 158, 255, 0.2);
  }
  
  .sort-options {
    background: rgba(42, 42, 42, 0.95);
    border-bottom-color: rgba(255, 255, 255, 0.1);
  }
  
  .sort-options :deep(.el-radio-group) {
    background: #3a3a3a;
  }
  
  .section-title {
    background: linear-gradient(135deg, #2d1b1b, #3a2222);
    color: #e8e8e8;
  }
}

/* 滚动条样式 */
:deep(.el-scrollbar__bar) {
  opacity: 0.6;
}

:deep(.el-scrollbar__thumb) {
  background: linear-gradient(135deg, #409eff, #667eea);
  border-radius: 8px;
}

/* 动画效果 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.post-list > * {
  animation: fadeInUp 0.6s ease-out;
}

/* 骨架屏优化 */
:deep(.el-skeleton) {
  padding: 16px;
  background: white;
  border-radius: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

:deep(.el-skeleton__item) {
  background: linear-gradient(90deg, #f2f2f2 25%, rgba(255, 255, 255, 0.6) 37%, #f2f2f2 63%);
  background-size: 400% 100%;
  animation: skeleton-loading 1.4s ease infinite;
}

@keyframes skeleton-loading {
  0% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0 50%;
  }
}

.search-bar :deep(.el-input) {
  flex: 1;
}

.search-bar :deep(.el-input__wrapper) {
  border-radius: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(64, 158, 255, 0.2);
  transition: all 0.3s;
}

.search-bar :deep(.el-input__wrapper:hover) {
  box-shadow: 0 6px 24px rgba(64, 158, 255, 0.2);
  border-color: #409eff;
}

.search-btn {
  border-radius: 24px;
  padding: 0 24px;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.3);
  background: linear-gradient(135deg, #409eff, #667eea);
  border: none;
  font-weight: 600;
  transition: all 0.3s;
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 32px rgba(64, 158, 255, 0.4);
}
</style> 