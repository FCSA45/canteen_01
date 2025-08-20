<template>
  <el-dialog
    v-model="visible"
    title="搜索帖子"
    width="90%"
    :show-close="false"
    class="search-modal"
  >
    <div class="search-container">
      <!-- 搜索输入框 -->
      <div class="search-input-section">
        <el-input
          ref="searchInputRef"
          v-model="searchQuery"
          placeholder="搜索帖子、话题、用户..."
          size="large"
          clearable
          @input="handleSearchInput"
          @keyup.enter="performSearch"
          @clear="clearSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #suffix>
            <el-button 
              v-if="searchQuery.trim()"
              type="primary" 
              size="small"
              @click="performSearch"
            >
              搜索
            </el-button>
          </template>
        </el-input>
      </div>

      <!-- 搜索建议 -->
      <div v-if="showSuggestions && suggestions.length > 0" class="suggestions-section">
        <div class="section-title">搜索建议</div>
        <div class="suggestions-list">
          <div
            v-for="(suggestion, index) in suggestions"
            :key="index"
            class="suggestion-item"
            @click="selectSuggestion(suggestion)"
          >
            <el-icon><Search /></el-icon>
            <span>{{ suggestion }}</span>
          </div>
        </div>
      </div>

      <!-- 热门搜索 -->
      <div v-if="!searchQuery && hotSearches.length > 0" class="hot-searches-section">
        <div class="section-title">
          <el-icon><TrendCharts /></el-icon>
          热门搜索
        </div>
        <div class="hot-searches-list">
          <el-tag
            v-for="(item, index) in hotSearches"
            :key="index"
            :type="getHotTagType(index)"
            class="hot-tag"
            @click="selectHotSearch(item)"
          >
            {{ item }}
          </el-tag>
        </div>
      </div>

      <!-- 搜索历史 -->
      <div v-if="!searchQuery && searchHistory.length > 0" class="history-section">
        <div class="section-header">
          <div class="section-title">
            <el-icon><Clock /></el-icon>
            搜索历史
          </div>
          <el-button 
            text 
            type="danger" 
            size="small"
            @click="clearHistory"
          >
            清空
          </el-button>
        </div>
        <div class="history-list">
          <div
            v-for="(item, index) in searchHistory"
            :key="index"
            class="history-item"
            @click="selectHistory(item)"
          >
            <el-icon><Clock /></el-icon>
            <span>{{ item }}</span>
            <el-icon 
              class="remove-btn"
              @click.stop="removeHistoryItem(index)"
            >
              <Close />
            </el-icon>
          </div>
        </div>
      </div>

      <!-- 搜索结果 -->
      <div v-if="showResults" class="results-section">
        <div class="results-header">
          <div class="section-title">
            搜索结果 ({{ searchResults.length }})
          </div>
          <el-select
            v-model="sortType"
            @change="sortResults"
            size="small"
            class="sort-select"
          >
            <el-option label="相关度" value="relevance" />
            <el-option label="最新" value="latest" />
            <el-option label="热门" value="hot" />
          </el-select>
        </div>

        <div v-if="searchLoading" class="loading-section">
          <el-skeleton :rows="3" animated />
        </div>

  <div v-else-if="searchResults.length > 0" class="results-list">
          <div
            v-for="post in searchResults"
            :key="post.id"
            class="result-item"
            @click="selectPost(post)"
          >
            <div class="result-content">
              <h4 class="result-title" v-html="highlightText(post.title)"></h4>
              <p class="result-excerpt" v-html="highlightText(post.content)"></p>
              <div class="result-meta">
    <span class="author">{{ post.userName || '匿名用户' }}</span>
    <span class="category">{{ post.categoryName || '综合' }}</span>
                <span class="time">{{ formatTime(post.createdAt) }}</span>
                <div class="stats">
                  <span><el-icon><StarFilled /></el-icon>{{ post.likeCount }}</span>
                  <span><el-icon><ChatLineRound /></el-icon>{{ post.commentCount }}</span>
                </div>
              </div>
            </div>
            <div v-if="post.images && post.images.length > 0" class="result-image">
              <img :src="post.images[0]" alt="帖子图片" />
            </div>
          </div>
        </div>

        <div v-else class="empty-results">
          <el-empty description="没有找到相关内容">
            <el-button type="primary" @click="clearSearch">
              重新搜索
            </el-button>
          </el-empty>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeModal">取消</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script>
import { ref, reactive, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Search, 
  TrendCharts, 
  Clock, 
  Close, 
  StarFilled, 
  ChatLineRound 
} from '@element-plus/icons-vue'
import { searchPosts } from '@/api/community'

export default {
  name: 'SearchModal',
  components: {
    Search,
    TrendCharts,
    Clock,
    Close,
    StarFilled,
    ChatLineRound
  },
  props: {
    modelValue: {
      type: Boolean,
      default: false
    }
  },
  emits: ['update:modelValue', 'select-post'],
  setup(props, { emit }) {
    const searchInputRef = ref(null)
    
    const searchQuery = ref('')
    const searchResults = ref([])
    const searchHistory = ref([])
    const suggestions = ref([])
    const hotSearches = ref([
      '美食推荐',
      '食堂评价',
      '校园生活',
      '学习交流',
      '活动公告',
      '建议反馈',
      '二手交易',
      '失物招领'
    ])
    
    const searchLoading = ref(false)
    const sortType = ref('relevance')
    const searchTimer = ref(null)

    // 计算属性
    const visible = computed({
      get: () => props.modelValue,
      set: (value) => emit('update:modelValue', value)
    })

    const showSuggestions = computed(() => {
      return searchQuery.value.trim().length > 0 && 
             suggestions.value.length > 0 && 
             !searchLoading.value
    })

    const showResults = computed(() => {
      return searchQuery.value.trim().length > 0 && 
             (searchResults.value.length > 0 || !searchLoading.value)
    })

    // 从本地存储加载搜索历史
    const loadSearchHistory = () => {
      try {
        const history = localStorage.getItem('community_search_history')
        if (history) {
          searchHistory.value = JSON.parse(history).slice(0, 10) // 最多保留10条
        }
      } catch (error) {
        console.error('加载搜索历史失败:', error)
      }
    }

    // 保存搜索历史
    const saveSearchHistory = (query) => {
      if (!query.trim()) return
      
      const history = [...searchHistory.value]
      const index = history.indexOf(query)
      
      if (index > -1) {
        history.splice(index, 1)
      }
      
      history.unshift(query)
      searchHistory.value = history.slice(0, 10)
      
      try {
        localStorage.setItem('community_search_history', JSON.stringify(searchHistory.value))
      } catch (error) {
        console.error('保存搜索历史失败:', error)
      }
    }

    // 格式化时间
    const formatTime = (time) => {
      if (!time) return ''
      
      const now = new Date()
      const postTime = new Date(time)
      const diff = now.getTime() - postTime.getTime()
      
      const days = Math.floor(diff / (1000 * 60 * 60 * 24))
      
      if (days < 1) return '今天'
      if (days < 7) return `${days}天前`
      
      return postTime.toLocaleDateString()
    }

    // 获取热门标签类型
    const getHotTagType = (index) => {
      if (index < 3) return 'danger'
      if (index < 6) return 'warning'
      return 'info'
    }

    // 高亮搜索关键词
    const highlightText = (text) => {
      if (!searchQuery.value.trim() || !text) return text
      
      const keywords = searchQuery.value.trim().split(/\s+/)
      let highlightedText = text
      
      keywords.forEach(keyword => {
        const regex = new RegExp(`(${keyword})`, 'gi')
        highlightedText = highlightedText.replace(regex, '<mark>$1</mark>')
      })
      
      return highlightedText
    }

    // 处理搜索输入
    const handleSearchInput = (value) => {
      if (searchTimer.value) {
        clearTimeout(searchTimer.value)
      }
      
      if (value.trim().length > 0) {
        // 生成搜索建议
        suggestions.value = hotSearches.value
          .filter(item => item.includes(value.trim()))
          .slice(0, 5)
        
        // 延迟搜索
        searchTimer.value = setTimeout(() => {
          performSearch()
        }, 500)
      } else {
        suggestions.value = []
        searchResults.value = []
      }
    }

    // 执行搜索
    const performSearch = async () => {
      const query = searchQuery.value.trim()
      if (!query) return
      
      searchLoading.value = true
      
      try {
        const params = {
          keyword: query,
          current: 1,
          size: 20,
          orderBy: sortType.value === 'relevance' ? 'latest' : sortType.value
        }
        
        const response = await searchPosts(params)
        
        if (response.code === 200) {
          const records = Array.isArray(response.data?.records) ? response.data.records : []
          // 归一化字段，确保图片数组与时间字段可用
          searchResults.value = records.map((item) => {
            const normalized = { ...item }
            // 处理时间字段
            normalized.createdAt = item.createdAt || item.created_at || item.createdTime || item.created_time || ''
            // 处理作者与分类展示占位
            normalized.userName = item.userName || item.user_name || '匿名用户'
            normalized.categoryName = item.categoryName || item.category_name || '综合'
            // 解析 images
            if (Array.isArray(item.images)) {
              normalized.images = item.images
            } else if (typeof item.images === 'string' && item.images.trim()) {
              try {
                const parsed = JSON.parse(item.images)
                normalized.images = Array.isArray(parsed) ? parsed : (typeof parsed === 'string' ? [parsed] : [])
              } catch (e) {
                // 逗号分隔或单链接兜底
                normalized.images = item.images.includes(',') ? item.images.split(',').map(s => s.trim()).filter(Boolean) : [item.images]
              }
            } else {
              normalized.images = []
            }
            return normalized
          })

          // 保存搜索历史
          saveSearchHistory(query)
          // 清空建议
          suggestions.value = []
        } else {
          ElMessage.error(response.message || '搜索失败')
        }
      } catch (error) {
        console.error('搜索失败:', error)
        ElMessage.error('搜索失败')
      } finally {
        searchLoading.value = false
      }
    }

    // 排序结果
    const sortResults = () => {
      performSearch()
    }

    // 选择搜索建议
    const selectSuggestion = (suggestion) => {
      searchQuery.value = suggestion
      performSearch()
    }

    // 选择热门搜索
    const selectHotSearch = (item) => {
      searchQuery.value = item
      performSearch()
    }

    // 选择搜索历史
    const selectHistory = (item) => {
      searchQuery.value = item
      performSearch()
    }

    // 选择帖子
    const selectPost = (post) => {
      emit('select-post', post)
      closeModal()
    }

    // 清空搜索
    const clearSearch = () => {
      searchQuery.value = ''
      searchResults.value = []
      suggestions.value = []
    }

    // 清空历史
    const clearHistory = () => {
      searchHistory.value = []
      localStorage.removeItem('community_search_history')
    }

    // 移除历史项
    const removeHistoryItem = (index) => {
      searchHistory.value.splice(index, 1)
      try {
        localStorage.setItem('community_search_history', JSON.stringify(searchHistory.value))
      } catch (error) {
        console.error('保存搜索历史失败:', error)
      }
    }

    // 关闭模态框
    const closeModal = () => {
      visible.value = false
      clearSearch()
    }

    // 监听模态框显示状态
    watch(visible, (newValue) => {
      if (newValue) {
        loadSearchHistory()
        nextTick(() => {
          searchInputRef.value?.focus()
        })
      }
    })

    return {
      searchInputRef,
      visible,
      searchQuery,
      searchResults,
      searchHistory,
      suggestions,
      hotSearches,
      searchLoading,
      sortType,
      showSuggestions,
      showResults,
      formatTime,
      getHotTagType,
      highlightText,
      handleSearchInput,
      performSearch,
      sortResults,
      selectSuggestion,
      selectHotSearch,
      selectHistory,
      selectPost,
      clearSearch,
      clearHistory,
      removeHistoryItem,
      closeModal
    }
  }
}
</script>

<style scoped>
.search-modal :deep(.el-dialog__body) {
  padding: 0 20px 20px;
}

.search-container {
  min-height: 400px;
  max-height: 70vh;
  overflow-y: auto;
}

.search-input-section {
  margin-bottom: 20px;
  position: sticky;
  top: 0;
  background: white;
  z-index: 10;
  padding-bottom: 10px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.suggestions-section {
  margin-bottom: 20px;
}

.suggestions-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.suggestion-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.2s;
  color: #666;
}

.suggestion-item:hover {
  background-color: #f5f5f5;
}

.hot-searches-section {
  margin-bottom: 20px;
}

.hot-searches-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.hot-tag {
  cursor: pointer;
  transition: transform 0.2s;
}

.hot-tag:hover {
  transform: scale(1.05);
}

.history-section {
  margin-bottom: 20px;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.2s;
  color: #666;
}

.history-item:hover {
  background-color: #f5f5f5;
}

.remove-btn {
  margin-left: auto;
  color: #999;
  font-size: 14px;
}

.remove-btn:hover {
  color: #f56c6c;
}

.results-section {
  margin-bottom: 20px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.sort-select {
  width: 100px;
}

.loading-section {
  padding: 20px 0;
}

.results-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.result-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  border: 1px solid #eee;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.result-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.result-content {
  flex: 1;
  min-width: 0;
}

.result-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
  line-height: 1.4;
}

.result-title :deep(mark) {
  background-color: #fff3cd;
  color: #856404;
  padding: 0 2px;
}

.result-excerpt {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
  margin: 0 0 8px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.result-excerpt :deep(mark) {
  background-color: #fff3cd;
  color: #856404;
  padding: 0 2px;
}

.result-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #999;
}

.author {
  font-weight: 500;
  color: #666;
}

.category {
  background: #f0f0f0;
  padding: 2px 6px;
  border-radius: 10px;
}

.stats {
  display: flex;
  gap: 8px;
  margin-left: auto;
}

.stats span {
  display: flex;
  align-items: center;
  gap: 2px;
}

.result-image {
  flex-shrink: 0;
  width: 60px;
  height: 60px;
  border-radius: 6px;
  overflow: hidden;
}

.result-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.empty-results {
  padding: 40px 0;
  text-align: center;
}

.dialog-footer {
  text-align: center;
}

@media (max-width: 768px) {
  .search-modal :deep(.el-dialog) {
    width: 95% !important;
    margin: 5vh auto;
  }
  
  .result-item {
    padding: 12px;
  }
  
  .result-meta {
    flex-wrap: wrap;
    gap: 8px;
  }
  
  .stats {
    margin-left: 0;
  }
}
</style> 