<template>
  <div class="canteen-traffic-container" ref="containerRef">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-mask">
      <el-icon class="loading-icon"><Loading /></el-icon>
      <span class="loading-text">正在加载数据...</span>
    </div>

    <!-- 主要内容 -->
    <div v-else class="content-wrapper">
      <!-- 头部区域 -->
      <div class="header-section">
        <div class="header-left">
          <el-button 
            class="back-button" 
            :icon="Back" 
            @click="goBack"
            text
            size="large"
          >返回</el-button>
        </div>
        <div class="header-center">
          <h1 class="page-title">食堂人流监控</h1>
        </div>
        <div class="header-right">
          <div class="update-info">
            <span>更新于: {{ formatTime(lastUpdateTime) }}</span>
            <el-button 
              class="refresh-button" 
              :icon="RefreshRight" 
              @click="refreshData" 
              :loading="refreshing"
              text
              circle
            />
          </div>
        </div>
      </div>

      <!-- 筛选区域 -->
      <div class="filter-section">
        <div class="filter-item">
          <span class="filter-label">时间范围:</span>
          <el-radio-group v-model="selectedTimeRange" @change="handleTimeRangeChange" size="small">
            <el-radio-button 
              v-for="option in timeRangeOptions" 
              :key="option.value" 
              :value="option.value"
            >{{ option.label }}</el-radio-button>
          </el-radio-group>
        </div>
        <div class="filter-item">
          <span class="filter-label">选择食堂:</span>
          <el-select 
            v-model="selectedCanteen" 
            @change="handleCanteenChange"
            placeholder="选择食堂" 
            size="small"
          >
            <el-option
              v-for="option in canteenOptions"
              :key="option.id"
              :label="option.name"
              :value="option.id"
            />
          </el-select>
        </div>
      </div>

      <!-- 用餐状态提示 -->
      <div class="meal-status-section">
        <el-tag 
          :type="getMealStatus().isActive ? getMealStatus().type : 'info'" 
          effect="plain"
          size="large"
        >
          <el-icon><Clock /></el-icon>
          <span>{{ getMealStatus().text }}</span>
        </el-tag>
        <span class="current-time">当前时间: {{ getCurrentTime() }}</span>
      </div>

      <!-- 食堂列表 -->
      <div class="canteen-list">
        <template v-if="selectedCanteen === 'all'">
          <div 
            v-for="canteen in canteenData" 
            :key="canteen.id" 
            class="canteen-card"
            @click="selectedCanteen = canteen.id"
          >
            <div class="canteen-card-header">
              <h3 class="canteen-name">{{ getCanteenName(canteen.id) }}</h3>
              <el-tag 
                :type="getTrafficLevelType(canteen.traffic)" 
                size="small"
                effect="plain"
              >
                {{ getTrafficLevelText(canteen.traffic) }}
              </el-tag>
            </div>
            <div class="canteen-card-content">
              <div class="canteen-info-row">
                <el-icon><User /></el-icon>
                <span>当前人数: <strong>{{ canteen.traffic }}</strong> 人</span>
              </div>
              <div class="canteen-info-row">
                <el-icon><Timer /></el-icon>
                <span>等待时间: <strong>{{ canteen.waitTime }}</strong> 分钟</span>
              </div>
              <div class="canteen-info-row">
                <el-icon><Location /></el-icon>
                <span>位置: {{ canteen.location }}</span>
              </div>
            </div>
            <div class="canteen-card-footer">
              <span class="view-detail">点击查看详情 <el-icon><ArrowRight /></el-icon></span>
            </div>
          </div>
        </template>

        <!-- 单个食堂详情 -->
        <template v-else>
          <div class="single-canteen-detail">
            <div class="detail-header">
              <h2>{{ getCanteenName(selectedCanteen) }}</h2>
              <div class="canteen-overview">
                <div class="canteen-info-item">
                  <div class="info-label">当前人数</div>
                  <div class="info-value">
                    {{ getSelectedCanteenInfo()?.traffic || 0 }}
                    <span class="info-unit">人</span>
                  </div>
                </div>
                <div class="canteen-info-item">
                  <div class="info-label">等待时间</div>
                  <div class="info-value">
                    {{ getSelectedCanteenInfo()?.waitTime || 0 }}
                    <span class="info-unit">分钟</span>
                  </div>
                </div>
                <div class="canteen-info-item">
                  <div class="info-label">繁忙程度</div>
                  <div class="info-value">
                    <el-tag 
                      :type="getTrafficLevelType(getSelectedCanteenInfo()?.traffic || 0)" 
                      effect="plain"
                    >
                      {{ getTrafficLevelText(getSelectedCanteenInfo()?.traffic || 0) }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </div>

            <!-- 窗口列表 -->
            <h3 class="section-title">窗口情况</h3>
            <div class="window-list">
              <div 
                v-for="window in getWindowsForCanteen(selectedCanteen)" 
                :key="window.id" 
                class="window-card"
              >
                <div class="window-card-header">
                  <span class="window-name">{{ window.name }}</span>
                  <el-tag 
                    :type="getTrafficLevelType(window.traffic)" 
                    size="small"
                    effect="plain"
                  >
                    {{ getTrafficLevelText(window.traffic) }}
                  </el-tag>
                </div>
                <div class="window-card-content">
                  <div class="window-info-row">
                    <el-icon><User /></el-icon>
                    <span>当前人数: <strong>{{ window.traffic }}</strong> 人</span>
                  </div>
                  <div class="window-info-row">
                    <el-icon><Timer /></el-icon>
                    <span>等待时间: <strong>{{ window.waitTime }}</strong> 分钟</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </template>
      </div>

      <!-- 添加滚动到顶部按钮 -->
      <div v-if="showScrollTop" class="scroll-top-button" @click="scrollToTop">
        <el-icon><ArrowUp /></el-icon>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { 
  Back, RefreshRight, ArrowUp, ArrowDown, 
  Clock, Dish, Location, TrendCharts, 
  WarningFilled, CircleCheckFilled, Timer, User, Loading 
} from '@element-plus/icons-vue';
import { getCanteenList } from '@/api/canteen';
import { getWindowList } from '@/api/window';

const router = useRouter();

// 状态变量
const loading = ref(true);
const refreshing = ref(false);
const lastUpdateTime = ref(new Date());
const selectedTimeRange = ref('today');
const selectedCanteen = ref('all');

let updateTimer = null;

// 添加滚动相关的变量
const showScrollTop = ref(false);
const scrollThreshold = 300;
const containerRef = ref(null);

// 时间范围选项
const timeRangeOptions = [
  { label: '今日', value: 'today' },
  { label: '本周', value: 'week' },
  { label: '本月', value: 'month' }
];

// 食堂选项和数据
const canteenOptions = ref([
  { id: 'all', name: '所有食堂' }
]);
const canteenData = ref([]);
const windowsData = ref([]);

// 获取食堂列表
const fetchCanteenList = async () => {
  try {
    const response = await getCanteenList({ 
      page: 1, 
      size: 50,
      status: 'active'
    });
    
    if (response.code === 200) {
      const canteens = response.data.list || response.data.records || response.data || [];
      
      // 更新选项
      canteenOptions.value = [
        { id: 'all', name: '所有食堂' },
        ...canteens.map(c => ({ id: c.id, name: c.name }))
      ];
      
      // 更新数据
      canteenData.value = canteens.map(canteen => ({
        id: canteen.id,
        name: canteen.name,
        traffic: canteen.currentTraffic || Math.floor(Math.random() * 300) + 50,
        waitTime: canteen.averageWaitTime || Math.floor(Math.random() * 10) + 2,
        location: canteen.location || '未知位置',
        status: canteen.status || 'open',
        floors: canteen.floors || 1,
        windowCount: canteen.windowCount || 0
      }));
    }
  } catch (error) {
    console.error('获取食堂列表失败:', error);
    ElMessage.error('获取食堂列表失败');
  }
};

// 获取窗口数据
const fetchWindowsData = async () => {
  try {
    const response = await getWindowList({
      page: 1,
      size: 200,
      status: 'active'
    });
    
    if (response.code === 200) {
      const windows = response.data.list || response.data.records || response.data || [];
      
      windowsData.value = windows.map(window => ({
        id: window.id,
        canteenId: window.canteenId,
        name: window.name,
        traffic: window.currentTraffic || Math.floor(Math.random() * 50) + 5,
        waitTime: window.averageWaitTime || Math.floor(Math.random() * 15) + 1,
        status: window.status || 'open',
        floor: window.floor || 1
      }));
    }
  } catch (error) {
    console.error('获取窗口数据失败:', error);
    ElMessage.error('获取窗口数据失败');
  }
};

// 获取当前时间
const getCurrentTime = () => {
  const now = new Date();
  const hours = now.getHours().toString().padStart(2, '0');
  const minutes = now.getMinutes().toString().padStart(2, '0');
  return `${hours}:${minutes}`;
};

// 获取当前用餐状态
const getMealStatus = () => {
  const now = new Date();
  const hours = now.getHours();
  
  if (hours >= 7 && hours < 9) {
    return { text: '早餐时段', isActive: true, type: 'warning' };
  } else if (hours >= 11 && hours < 14) {
    return { text: '午餐时段', isActive: true, type: 'danger' };
  } else if (hours >= 17 && hours < 20) {
    return { text: '晚餐时段', isActive: true, type: 'warning' };
  } else {
    return { text: '非用餐时段', isActive: false, type: 'info' };
  }
};

// 格式化时间
const formatTime = (time) => {
  return time.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit', 
    hour12: false 
  });
};

// 获取客流量等级文本
const getTrafficLevelText = (traffic) => {
  if (traffic < 20) return '空闲';
  if (traffic < 50) return '适中';
  if (traffic < 100) return '较忙';
  if (traffic < 200) return '拥挤';
  return '非常拥挤';
};

// 获取客流量等级类型（用于Element UI标签）
const getTrafficLevelType = (traffic) => {
  if (traffic < 20) return 'success';
  if (traffic < 50) return 'info';
  if (traffic < 100) return 'warning';
  if (traffic < 200) return 'danger';
  return 'danger';
};

// 获取客流量等级类名（用于CSS样式）
const getTrafficLevelClass = (traffic) => {
  if (traffic < 20) return 'level-low';
  if (traffic < 50) return 'level-medium';
  if (traffic < 100) return 'level-high';
  if (traffic < 200) return 'level-veryhigh';
  return 'level-extreme';
};

// 获取食堂名称
const getCanteenName = (canteenId) => {
  const canteen = canteenOptions.value.find(item => item.id === canteenId);
  return canteen ? canteen.name : '';
};

// 获取选中食堂的信息
const getSelectedCanteenInfo = () => {
  if (selectedCanteen.value === 'all') return null;
  return canteenData.value.find(item => item.id === selectedCanteen.value);
};

// 获取特定食堂的窗口数据
const getWindowsForCanteen = (canteenId) => {
  if (canteenId === 'all') return [];
  return windowsData.value.filter(window => window.canteenId === canteenId);
};

// 获取食堂的热门窗口（按客流量排序取前3个）
const getPopularWindowsForCanteen = (canteenId) => {
  const windows = getWindowsForCanteen(canteenId);
  return [...windows].sort((a, b) => b.traffic - a.traffic).slice(0, 3);
};

// 返回上一页
const goBack = () => {
  router.go(-1);
};

// 刷新数据
const refreshData = async () => {
  if (refreshing.value) return;
  
  refreshing.value = true;
  
  try {
    // 这里模拟数据刷新
    await new Promise(resolve => setTimeout(resolve, 800));
    
    // 更新食堂数据（实际中应该通过API获取）
    canteenData.value.forEach(canteen => {
      canteen.traffic = Math.floor(Math.random() * 300) + 50;
      canteen.waitTime = Math.floor(canteen.traffic / 30) + 1;
    });
    
    // 更新窗口数据
    windowsData.value.forEach(window => {
      window.traffic = Math.floor(Math.random() * 50) + 5;
      window.waitTime = Math.floor(window.traffic / 5) + 1;
    });
    
    lastUpdateTime.value = new Date();
    ElMessage({
      message: '数据已更新',
      type: 'success',
      duration: 2000
    });
  } catch (error) {
    console.error('更新数据失败:', error);
    ElMessage.error('更新数据失败');
  } finally {
    refreshing.value = false;
  }
};

// 处理时间范围变化
const handleTimeRangeChange = () => {
  // 不需要重新初始化图表，因为图表是根据时间范围动态生成的
};

// 处理食堂选择变化
const handleCanteenChange = () => {
  // 不需要重新初始化图表，因为图表是根据食堂选择动态生成的
};

// 设置定时更新数据
const setupAutoUpdate = () => {
  // 每3分钟自动刷新一次数据
  updateTimer = setInterval(() => {
    refreshData();
  }, 3 * 60 * 1000);
};

// 生命周期钩子
onMounted(async () => {
  try {
    // 并行获取数据
    await Promise.all([
      fetchCanteenList(),
      fetchWindowsData()
    ]);
  } catch (error) {
    console.error('初始化数据加载失败:', error);
  } finally {
    loading.value = false;
  }
  
  nextTick(() => {
    // 设置定时数据更新
    setupAutoUpdate();
    
    // 添加滚动监听
    setupScrollListener();
  });
});

onUnmounted(() => {
  // 清理定时器资源
  if (updateTimer) {
    clearInterval(updateTimer);
    updateTimer = null;
  }
  
  // 移除滚动监听
  removeScrollListener();
});

// 设置滚动监听
const setupScrollListener = () => {
  window.addEventListener('scroll', handleScroll);
};

// 移除滚动监听
const removeScrollListener = () => {
  window.removeEventListener('scroll', handleScroll);
};

// 处理滚动事件
const handleScroll = () => {
  showScrollTop.value = window.scrollY > scrollThreshold;
};

// 滚动到顶部
const scrollToTop = () => {
  window.scrollTo({
    top: 0,
    behavior: 'smooth'
  });
};
</script>

<style scoped>
/* 全局样式和容器 */
.canteen-traffic-container {
  padding: 16px;
  max-width: 1200px;
  margin: 0 auto;
  font-family: "PingFang SC", "Helvetica Neue", Arial, sans-serif;
  color: #546E7A;
  background: linear-gradient(135deg, #f8faff, #eef2ff);
  background-attachment: fixed;
  min-height: 100vh;
  position: relative;
}

/* 添加装饰纹理 */
.canteen-traffic-container::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: radial-gradient(circle at 50% 10%, rgba(63, 81, 181, 0.03) 0%, transparent 50%),
                    radial-gradient(circle at 80% 40%, rgba(0, 188, 212, 0.02) 0%, transparent 40%);
  pointer-events: none;
  z-index: -1;
}

.content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 加载状态 */
.loading-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.9);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.loading-icon {
  font-size: 40px;
  color: #3F51B5;
  animation: pulseRotate 1.8s ease infinite;
  filter: drop-shadow(0 0 8px rgba(63, 81, 181, 0.3));
}

.loading-text {
  margin-top: 16px;
  font-size: 16px;
  color: #455A64;
  font-weight: 500;
  letter-spacing: 0.5px;
}

@keyframes pulseRotate {
  0% {
    transform: rotate(0deg) scale(1);
  }
  50% {
    transform: rotate(180deg) scale(1.1);
  }
  100% {
    transform: rotate(360deg) scale(1);
  }
}

/* 头部区域 */
.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid rgba(63, 81, 181, 0.1);
  margin-bottom: 8px;
}

.header-left, .header-right {
  flex: 1;
}

.header-center {
  flex: 2;
  text-align: center;
}

.page-title {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: #263238;
  text-shadow: 0 1px 2px rgba(63, 81, 181, 0.1);
  position: relative;
  display: inline-block;
}

.page-title::after {
  content: '';
  position: absolute;
  left: 25%;
  right: 25%;
  bottom: -5px;
  height: 3px;
  background: linear-gradient(90deg, transparent, #3F51B5, #00BCD4, transparent);
  border-radius: 4px;
}

.update-info {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  font-size: 14px;
  color: #78909C;
}

.back-button {
  font-size: 14px;
  color: #3F51B5;
  transition: all 0.3s;
}

.back-button:hover {
  color: #00BCD4;
  transform: translateX(-2px);
}

.refresh-button {
  margin-left: 8px;
  color: #3F51B5;
  transition: all 0.3s;
}

.refresh-button:hover {
  color: #00BCD4;
  transform: rotate(30deg);
}

/* 筛选区域 */
.filter-section {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-top: 8px;
  padding: 16px 20px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 6px 16px rgba(63, 81, 181, 0.08);
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(63, 81, 181, 0.05);
}

.filter-section::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, #3F51B5, #00BCD4);
  border-radius: 4px 4px 0 0;
}

.filter-item {
  display: flex;
  align-items: center;
}

.filter-label {
  margin-right: 8px;
  font-size: 14px;
  color: #455A64;
  font-weight: 500;
}

/* 用餐状态提示 */
.meal-status-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 6px 16px rgba(63, 81, 181, 0.08);
  border: 1px solid rgba(63, 81, 181, 0.05);
}

.current-time {
  font-size: 14px;
  color: #455A64;
  font-weight: 500;
  display: flex;
  align-items: center;
}

.current-time::before {
  content: '⏱️';
  margin-right: 6px;
  font-size: 16px;
}

/* 食堂列表 */
.canteen-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 12px;
}

.canteen-card {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(63, 81, 181, 0.08);
  padding: 20px;
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid rgba(63, 81, 181, 0.05);
  position: relative;
  overflow: hidden;
}

.canteen-card::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 0;
  background: linear-gradient(to bottom, rgba(63, 81, 181, 0.03), transparent);
  transition: height 0.3s ease;
  pointer-events: none;
}

.canteen-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 28px rgba(63, 81, 181, 0.15);
  border-color: rgba(63, 81, 181, 0.1);
}

.canteen-card:hover::after {
  height: 100%;
}

.canteen-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  position: relative;
}

.canteen-name {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #263238;
  position: relative;
  padding-bottom: 6px;
  display: inline-block;
}

.canteen-name::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 40px;
  height: 2px;
  background: linear-gradient(90deg, #3F51B5, #00BCD4);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.canteen-card:hover .canteen-name::after {
  width: 100%;
}

.canteen-card-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.canteen-info-row {
  display: flex;
  align-items: center;
  font-size: 15px;
  color: #546E7A;
  transition: transform 0.2s ease;
}

.canteen-info-row:hover {
  transform: translateX(5px);
}

.canteen-info-row .el-icon {
  margin-right: 10px;
  color: #3F51B5;
  font-size: 18px;
  transition: all 0.2s;
}

.canteen-info-row:hover .el-icon {
  color: #00BCD4;
  transform: scale(1.1);
}

.canteen-info-row strong {
  color: #FF9800;
  font-weight: 600;
  margin: 0 4px;
}

.canteen-card-footer {
  display: flex;
  justify-content: flex-end;
  color: #3F51B5;
  font-size: 14px;
  font-weight: 500;
  margin-top: 6px;
}

/* 视图详情按钮 */
.view-detail {
  display: flex;
  align-items: center;
  transition: all 0.3s;
  position: relative;
  font-size: 14px;
}

.view-detail::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 1px;
  background-color: #3F51B5;
  transition: width 0.2s ease;
}

.view-detail:hover {
  color: #00BCD4;
}

.view-detail:hover::after {
  width: 100%;
  background-color: #00BCD4;
}

.view-detail .el-icon {
  margin-left: 6px;
  transition: transform 0.2s ease;
}

.view-detail:hover .el-icon {
  transform: translateX(4px);
}

/* 单个食堂详情 */
.single-canteen-detail {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(63, 81, 181, 0.08);
  padding: 24px;
  border: 1px solid rgba(63, 81, 181, 0.05);
  animation: fadeIn 0.5s ease;
}

.detail-header {
  margin-bottom: 24px;
}

.detail-header h2 {
  margin: 0 0 20px 0;
  font-size: 24px;
  color: #263238;
  font-weight: 600;
  position: relative;
  display: inline-block;
  padding-bottom: 8px;
}

.detail-header h2::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, #3F51B5, #00BCD4);
  border-radius: 4px;
}

.canteen-overview {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  padding: 20px;
  background: linear-gradient(135deg, #f6f9ff, #edf5ff);
  border-radius: 12px;
  border: 1px solid rgba(63, 81, 181, 0.08);
}

.canteen-info-item {
  flex: 1;
  min-width: 140px;
  text-align: center;
  padding: 16px;
  background-color: rgba(255, 255, 255, 0.8);
  border-radius: 10px;
  box-shadow: 0 4px 12px rgba(63, 81, 181, 0.05);
  transition: all 0.3s;
}

.canteen-info-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(63, 81, 181, 0.1);
}

.info-label {
  font-size: 14px;
  color: #546E7A;
  margin-bottom: 10px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 26px;
  font-weight: 700;
  background: linear-gradient(45deg, #3F51B5, #00BCD4);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.info-unit {
  font-size: 15px;
  color: #78909C;
  margin-left: 4px;
  font-weight: 400;
}

.section-title {
  margin: 24px 0 16px 0;
  font-size: 18px;
  color: #263238;
  font-weight: 600;
  position: relative;
  display: inline-block;
  padding-left: 14px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 18px;
  background: linear-gradient(to bottom, #3F51B5, #00BCD4);
  border-radius: 4px;
}

/* 窗口列表 */
.window-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}

.window-card {
  background: linear-gradient(135deg, #fff, #f9fbff);
  border-radius: 10px;
  padding: 16px;
  transition: all 0.3s ease;
  border: 1px solid rgba(63, 81, 181, 0.05);
  box-shadow: 0 4px 12px rgba(63, 81, 181, 0.05);
}

.window-card:hover {
  background: linear-gradient(135deg, #f0f4ff, #e6f4ff);
  border-color: rgba(0, 188, 212, 0.1);
  transform: translateY(-3px);
  box-shadow: 0 8px 16px rgba(63, 81, 181, 0.1);
}

.window-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  border-bottom: 1px dashed rgba(63, 81, 181, 0.1);
  padding-bottom: 8px;
}

.window-name {
  font-size: 16px;
  font-weight: 600;
  color: #263238;
}

.window-card-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.window-info-row {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #546E7A;
}

.window-info-row .el-icon {
  margin-right: 8px;
  color: #00BCD4;
}

.window-info-row strong {
  color: #FF9800;
  font-weight: 600;
  margin: 0 4px;
}

/* 响应式适配 */
@media screen and (max-width: 768px) {
  .canteen-traffic-container {
    padding: 12px 14px;
    overflow-x: hidden;
    scroll-behavior: smooth;
    overscroll-behavior: contain;
  }
  
  /* 移动端滚动优化 */
  .content-wrapper {
    -webkit-overflow-scrolling: touch;
    scroll-padding-top: 20px;
    gap: 12px;
  }
  
  /* 触摸反馈效果 */
  .canteen-card:active,
  .window-card:active,
  .canteen-info-item:active,
  :deep(.el-button:active) {
    transform: scale(0.97);
    transition: transform 0.1s ease-out;
  }
  
  /* 移动端信息展示优化 */
  .update-info {
    font-size: 13px;
    opacity: 0.95;
  }
  
  /* 添加加载中状态的移动端优化 */
  .loading-mask {
    background-color: rgba(255, 255, 255, 0.95);
  }
  
  .loading-text {
    margin-top: 12px;
    font-size: 15px;
  }
  
  /* 信息卡片内强化重要数据高亮 */
  .canteen-info-row strong,
  .window-info-row strong {
    color: #FF9800;
    font-size: 110%;
    font-weight: 700;
  }
}

@media screen and (max-width: 480px) {
  /* 手机尺寸特有的优化 */
  
  /* 添加滑动引导 */
  .canteen-list,
  .window-list {
    position: relative;
    -webkit-overflow-scrolling: touch;
  }
  
  /* 滚动到顶部按钮 - 条件性显示 */
  .scroll-top-button {
    position: fixed;
    bottom: 20px;
    right: 20px;
    width: 44px;
    height: 44px;
    border-radius: 50%;
    background: linear-gradient(135deg, #3F51B5, #00BCD4);
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 4px 12px rgba(63, 81, 181, 0.3);
    transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
    opacity: 0.9;
    z-index: 99;
    cursor: pointer;
    animation: fadeInUp 0.5s ease;
  }
  
  .scroll-top-button:hover {
    transform: translateY(-3px);
    opacity: 1;
    box-shadow: 0 6px 16px rgba(63, 81, 181, 0.4);
  }
  
  .scroll-top-button:active {
    transform: scale(0.92);
  }
  
  .scroll-top-button :deep(.el-icon) {
    font-size: 18px;
    animation: floatUpDown 1.5s ease-in-out infinite;
  }
  
  @keyframes fadeInUp {
    from {
      opacity: 0;
      transform: translateY(20px);
    }
    to {
      opacity: 0.9;
      transform: translateY(0);
    }
  }
  
  @keyframes floatUpDown {
    0%, 100% {
      transform: translateY(0);
    }
    50% {
      transform: translateY(-3px);
    }
  }
  
  /* 轻量级卡片设计 */
  .canteen-card,
  .window-card, 
  .single-canteen-detail,
  .filter-section,
  .meal-status-section {
    box-shadow: 0 3px 10px rgba(63, 81, 181, 0.05);
  }
}

/* 移动端暗模式支持 */
@media (prefers-color-scheme: dark) and (max-width: 768px) {
  .canteen-traffic-container {
    background: linear-gradient(135deg, #121212, #1e1e1e);
    color: rgba(255, 255, 255, 0.87);
  }
  
  .filter-section,
  .meal-status-section,
  .canteen-card,
  .window-card,
  .single-canteen-detail {
    background-color: rgba(255, 255, 255, 0.03);
    border-color: rgba(255, 255, 255, 0.05);
  }
  
  .page-title {
    color: rgba(255, 255, 255, 0.9);
  }
  
  .canteen-name, 
  .window-name,
  .detail-header h2,
  .section-title {
    color: rgba(255, 255, 255, 0.87);
  }
  
  .filter-label,
  .canteen-info-row,
  .window-info-row,
  .current-time,
  .update-info {
    color: rgba(255, 255, 255, 0.7);
  }
  
  .info-label {
    color: rgba(255, 255, 255, 0.6);
  }
  
  .canteen-card:active,
  .window-card:active {
    background-color: rgba(255, 255, 255, 0.05);
  }
  
  .canteen-overview {
    background: linear-gradient(135deg, rgba(255, 255, 255, 0.03), rgba(255, 255, 255, 0.01));
  }
  
  .canteen-info-item {
    background-color: rgba(255, 255, 255, 0.02);
  }
  
  /* 暗模式下的滚动到顶部按钮 */
  .scroll-top-button {
    background: linear-gradient(135deg, #303F9F, #006064);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  }
  
  .scroll-top-button:hover {
    background: linear-gradient(135deg, #3949AB, #00838F);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.4);
  }
}

/* 客流量等级样式 */
.level-low {
  background: linear-gradient(45deg, #4CAF50, #8BC34A);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.level-medium {
  background: linear-gradient(45deg, #03A9F4, #4FC3F7);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.level-high {
  background: linear-gradient(45deg, #FFC107, #FFE082);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.level-veryhigh {
  background: linear-gradient(45deg, #FF9800, #FFCC80);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.level-extreme {
  background: linear-gradient(45deg, #F44336, #FF8A80);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
</style>
