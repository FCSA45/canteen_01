<template>
  <div class="search-page">
    <!-- 顶部搜索栏 -->
    <div class="search-header">
      <div class="back-button" @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
      </div>
      <div class="search-input-wrapper">
        <el-input
          v-model="searchValue"
          placeholder="搜索菜品名称"
          class="search-input"
          clearable
          autofocus
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 历史搜索记录 -->
    <div class="search-history" v-if="searchHistory.length > 0">
      <div class="history-header">
        <span class="history-title">历史搜索</span>
        <el-button type="text" @click="clearHistory">清空历史记录</el-button>
      </div>
      <div class="history-items">
        <div 
          v-for="(item, index) in searchHistory" 
          :key="index" 
          class="history-item"
          @click="handleHistoryItemClick(item)"
        >
          <div class="item-content">
            <el-icon><Clock /></el-icon>
            <span>{{ item }}</span>
          </div>
          <el-icon class="delete-icon" @click.stop="removeHistoryItem(index)"><Close /></el-icon>
        </div>
      </div>
    </div>

    <!-- 热门搜索 -->
    <div class="hot-search">
      <div class="hot-title">热门搜索</div>
      <div class="hot-tags">
        <el-tag
          v-for="(tag, index) in hotSearchTags"
          :key="index"
          @click="handleTagClick(tag)"
          effect="plain"
          class="hot-tag"
        >
          {{ tag }}
        </el-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ArrowLeft, Search, Clock, Close } from '@element-plus/icons-vue';
import { ElMessageBox } from 'element-plus';

const router = useRouter();
const searchValue = ref('');
const searchHistory = ref([]);

// 示例热门搜索标签
const hotSearchTags = [
  '麻辣香锅', '鱼香肉丝', '宫保鸡丁', '红烧肉', 
  '酸菜鱼', '西红柿炒鸡蛋', '回锅肉', '水煮肉片'
];

// 加载历史搜索记录
onMounted(() => {
  const history = localStorage.getItem('searchHistory');
  if (history) {
    try {
      searchHistory.value = JSON.parse(history);
    } catch (e) {
      console.error('Failed to parse search history:', e);
      searchHistory.value = [];
    }
  }
});

// 保存历史搜索记录
const saveSearchHistory = () => {
  localStorage.setItem('searchHistory', JSON.stringify(searchHistory.value));
};

// 添加搜索记录
const addSearchHistory = (query) => {
  if (!query.trim()) return;
  
  // 如果已存在相同搜索词，先移除
  const index = searchHistory.value.indexOf(query);
  if (index > -1) {
    searchHistory.value.splice(index, 1);
  }
  
  // 添加到开头
  searchHistory.value.unshift(query);
  
  // 限制数量为10个
  if (searchHistory.value.length > 10) {
    searchHistory.value = searchHistory.value.slice(0, 10);
  }
  
  saveSearchHistory();
};

// 移除单条历史记录
const removeHistoryItem = (index) => {
  searchHistory.value.splice(index, 1);
  saveSearchHistory();
};

// 清空历史记录
const clearHistory = () => {
  ElMessageBox.confirm('确定要清空全部历史记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    searchHistory.value = [];
    saveSearchHistory();
  }).catch(() => {});
};

// 处理搜索
const handleSearch = () => {
  if (!searchValue.value.trim()) return;
  
  // 添加到搜索历史
  addSearchHistory(searchValue.value);
  
  // 跳转到搜索结果页
  router.push({
    path: '/student/dish-list/search-results',
    query: { keyword: searchValue.value }
  });
};

// 返回上一页
const goBack = () => {
  router.back();
};

// 点击历史记录项
const handleHistoryItemClick = (item) => {
  searchValue.value = item;
  handleSearch();
};

// 点击热门标签
const handleTagClick = (tag) => {
  searchValue.value = tag;
  handleSearch();
};
</script>

<style scoped>
.search-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 20px;
}

.search-header {
  display: flex;
  align-items: center;
  padding: 10px;
  background-color: #fff;
  position: sticky;
  top: 0;
  z-index: 10;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.back-button {
  padding: 10px;
  cursor: pointer;
  color: #303133;
}

.search-input-wrapper {
  flex: 1;
  margin-right: 10px;
}

.search-input {
  width: 100%;
}

.search-history {
  margin-top: 15px;
  padding: 0 15px 15px;
  background-color: #fff;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.history-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.history-items {
  margin-top: 10px;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.item-content {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #606266;
}

.delete-icon {
  color: #c0c4cc;
  cursor: pointer;
  padding: 5px;
}

.delete-icon:hover {
  color: #409eff;
}

.hot-search {
  margin-top: 15px;
  padding: 15px;
  background-color: #fff;
}

.hot-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 15px;
}

.hot-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.hot-tag {
  cursor: pointer;
  font-size: 14px;
  padding: 8px 12px;
}

.hot-tag:hover {
  color: #409eff;
}
</style> 