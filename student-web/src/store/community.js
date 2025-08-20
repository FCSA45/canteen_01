import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  getPostList,
  getCategoryList,
  getUserPosts,
  getUserLikedPosts,
  getUserCollectedPosts,
  getCommunityStats
} from '@/api/community'

export const useCommunityStore = defineStore('community', () => {
  // 状态
  const posts = ref([])
  const categories = ref([])
  const currentCategory = ref(0)
  const currentSort = ref('latest')
  const searchKeyword = ref('')
  
  // 用户相关状态
  const userPosts = ref([])
  const userLikedPosts = ref([])
  const userCollectedPosts = ref([])
  const userStats = ref({
    postCount: 0,
    likeCount: 0,
    collectCount: 0,
    followCount: 0,
    followerCount: 0
  })
  
  // 社区统计
  const communityStats = ref({
    totalPosts: 0,
    totalUsers: 0,
    totalComments: 0,
    todayPosts: 0
  })
  
  // 分页状态
  const currentPage = ref(1)
  const pageSize = ref(10)
  const hasMore = ref(true)
  const loading = ref(false)

  // 计算属性
  const filteredPosts = computed(() => {
    let filtered = posts.value
    
    // 按分类过滤
    if (currentCategory.value > 0) {
      filtered = filtered.filter(post => post.categoryId === currentCategory.value)
    }
    
    // 按关键词搜索
    if (searchKeyword.value.trim()) {
      const keyword = searchKeyword.value.trim().toLowerCase()
      filtered = filtered.filter(post => 
        post.title.toLowerCase().includes(keyword) ||
        post.content.toLowerCase().includes(keyword) ||
        (post.tags && post.tags.some(tag => tag.toLowerCase().includes(keyword)))
      )
    }
    
    return filtered
  })

  const getCategoryById = computed(() => {
    return (id) => categories.value.find(cat => cat.id === id)
  })

  const getCategoryName = computed(() => {
    return (id) => {
      const category = categories.value.find(cat => cat.id === id)
      return category ? category.name : '未知分类'
    }
  })

  // Actions
  const loadCategories = async () => {
    try {
      const response = await getCategoryList()
      if (response.code === 200) {
        categories.value = [
          { id: 0, name: '全部', icon: '📋', postCount: 0 },
          ...response.data
        ]
      }
    } catch (error) {
      console.error('加载分类失败:', error)
      throw error
    }
  }

  const loadPosts = async (refresh = false) => {
    if (loading.value) return
    
    loading.value = true
    
    try {
      const params = {
        current: refresh ? 1 : currentPage.value,
        size: pageSize.value,
        orderBy: currentSort.value
      }
      
      if (currentCategory.value > 0) {
        params.categoryId = currentCategory.value
      }
      
      if (searchKeyword.value.trim()) {
        params.keyword = searchKeyword.value.trim()
      }
      
      const response = await getPostList(params)
      
      if (response.code === 200) {
        const newPosts = response.data.records || []
        
        if (refresh) {
          posts.value = newPosts
          currentPage.value = 1
          hasMore.value = true
        } else {
          posts.value.push(...newPosts)
        }
        
        // 判断是否还有更多数据
        if (newPosts.length < pageSize.value) {
          hasMore.value = false
        } else {
          currentPage.value++
        }
      }
    } catch (error) {
      console.error('加载帖子失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const loadMorePosts = () => {
    if (!loading.value && hasMore.value) {
      return loadPosts(false)
    }
  }

  const refreshPosts = () => {
    return loadPosts(true)
  }

  const setCategory = (categoryId) => {
    if (currentCategory.value !== categoryId) {
      currentCategory.value = categoryId
      return refreshPosts()
    }
  }

  const setSort = (sortType) => {
    if (currentSort.value !== sortType) {
      currentSort.value = sortType
      return refreshPosts()
    }
  }

  const setSearchKeyword = (keyword) => {
    searchKeyword.value = keyword
    return refreshPosts()
  }

  const addPost = (post) => {
    posts.value.unshift(post)
    userStats.value.postCount++
  }

  const updatePost = (postId, updatedData) => {
    const index = posts.value.findIndex(post => post.id === postId)
    if (index !== -1) {
      Object.assign(posts.value[index], updatedData)
    }
    
    // 同时更新用户帖子列表
    const userIndex = userPosts.value.findIndex(post => post.id === postId)
    if (userIndex !== -1) {
      Object.assign(userPosts.value[userIndex], updatedData)
    }
  }

  const removePost = (postId) => {
    const index = posts.value.findIndex(post => post.id === postId)
    if (index !== -1) {
      posts.value.splice(index, 1)
      userStats.value.postCount = Math.max(0, userStats.value.postCount - 1)
    }
    
    // 同时从用户帖子列表中移除
    const userIndex = userPosts.value.findIndex(post => post.id === postId)
    if (userIndex !== -1) {
      userPosts.value.splice(userIndex, 1)
    }
  }

  const togglePostLike = (postId, isLiked) => {
    const post = posts.value.find(p => p.id === postId)
    if (post) {
      post.isLiked = isLiked
      post.likeCount += isLiked ? 1 : -1
    }
    
    // 更新用户统计
    if (isLiked) {
      userStats.value.likeCount++
    } else {
      userStats.value.likeCount = Math.max(0, userStats.value.likeCount - 1)
    }
  }

  const togglePostCollect = (postId, isCollected) => {
    const post = posts.value.find(p => p.id === postId)
    if (post) {
      post.isCollected = isCollected
      post.collectCount += isCollected ? 1 : -1
    }
    
    // 更新用户统计
    if (isCollected) {
      userStats.value.collectCount++
    } else {
      userStats.value.collectCount = Math.max(0, userStats.value.collectCount - 1)
    }
  }

  const updateCommentCount = (postId, increment = true) => {
    const post = posts.value.find(p => p.id === postId)
    if (post) {
      if (increment) {
        post.commentCount++
      } else {
        post.commentCount = Math.max(0, post.commentCount - 1)
      }
    }
  }

  // 用户相关数据加载
  const loadUserPosts = async (userId, params = {}) => {
    try {
      const response = await getUserPosts({ userId, ...params })
      if (response.code === 200) {
        userPosts.value = response.data.records || []
        return response.data
      }
    } catch (error) {
      console.error('加载用户帖子失败:', error)
      throw error
    }
  }

  const loadUserLikedPosts = async (params = {}) => {
    try {
      const response = await getUserLikedPosts(params)
      if (response.code === 200) {
        userLikedPosts.value = response.data.records || []
        return response.data
      }
    } catch (error) {
      console.error('加载用户点赞帖子失败:', error)
      throw error
    }
  }

  const loadUserCollectedPosts = async (params = {}) => {
    try {
      const response = await getUserCollectedPosts(params)
      if (response.code === 200) {
        userCollectedPosts.value = response.data.records || []
        return response.data
      }
    } catch (error) {
      console.error('加载用户收藏帖子失败:', error)
      throw error
    }
  }

  const loadCommunityStats = async () => {
    try {
      const response = await getCommunityStats()
      if (response.code === 200) {
        communityStats.value = response.data
      }
    } catch (error) {
      console.error('加载社区统计失败:', error)
      throw error
    }
  }

  // 重置状态
  const resetState = () => {
    posts.value = []
    currentCategory.value = 0
    currentSort.value = 'latest'
    searchKeyword.value = ''
    currentPage.value = 1
    hasMore.value = true
    loading.value = false
  }

  const resetUserData = () => {
    userPosts.value = []
    userLikedPosts.value = []
    userCollectedPosts.value = []
    userStats.value = {
      postCount: 0,
      likeCount: 0,
      collectCount: 0,
      followCount: 0,
      followerCount: 0
    }
  }

  return {
    // 状态
    posts,
    categories,
    currentCategory,
    currentSort,
    searchKeyword,
    userPosts,
    userLikedPosts,
    userCollectedPosts,
    userStats,
    communityStats,
    currentPage,
    pageSize,
    hasMore,
    loading,
    
    // 计算属性
    filteredPosts,
    getCategoryById,
    getCategoryName,
    
    // Actions
    loadCategories,
    loadPosts,
    loadMorePosts,
    refreshPosts,
    setCategory,
    setSort,
    setSearchKeyword,
    addPost,
    updatePost,
    removePost,
    togglePostLike,
    togglePostCollect,
    updateCommentCount,
    loadUserPosts,
    loadUserLikedPosts,
    loadUserCollectedPosts,
    loadCommunityStats,
    resetState,
    resetUserData
  }
})

export default useCommunityStore 