<template>
  <div class="points-history">
    <!-- 顶部导航栏 -->
    <div class="page-header">
      <el-button class="back-btn" link @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="page-title">积分记录</h2>
    </div>

    <!-- 积分概览卡片 -->
    <div class="points-overview-card">
      <div class="card-background"></div>
      <div class="overview-content">
        <div class="points-total">
          <div class="label">当前积分</div>
          <div class="value">{{ userInfo.points }}</div>
          <div class="points-tips">
            <el-icon><Trophy /></el-icon>
            <span>距离下一等级还需 {{ getNextLevelPoints }} 分</span>
          </div>
        </div>
        <div class="level-divider"></div>
        <div class="member-level">
          <div class="label">会员等级</div>
          <div class="value">{{ getMemberLevel }}</div>
          <div class="level-discount-badge">订单享{{ getMemberDiscount }}折</div>
        </div>
      </div>
      <div class="level-progress-container">
        <div class="level-progress">
          <div class="progress-title">等级进度</div>
          <el-progress 
            :percentage="getLevelProgress" 
            :format="formatProgress"
            :stroke-width="10"
            :show-text="false"
            :color="progressColor"
          />
          <div class="progress-labels">
            <span>{{ getCurrentLevelRange }}</span>
            <span>{{ getNextLevelRange }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 积分记录列表 -->
    <div class="history-card">
      <div class="card-header">
        <div class="filter-label">筛选记录</div>
        <el-radio-group v-model="filter" size="small">
          <el-radio-button :value="'all'">全部</el-radio-button>
          <el-radio-button :value="'earn'">获取</el-radio-button>
          <el-radio-button :value="'exchange'">兑换</el-radio-button>
        </el-radio-group>
      </div>
      
      <div class="timeline-wrapper">
        <el-timeline>
          <el-timeline-item
            v-for="record in filteredHistory"
            :key="record.id"
            :type="record.type === 'earn' ? 'success' : 'warning'"
            :timestamp="formatTime(record.createTime)"
            :hollow="true"
            :size="record.type === 'earn' ? 'large' : 'normal'"
          >
            <div class="history-item" :class="record.type">
              <div class="history-content">
                <div class="description">{{ record.description }}</div>
                <div class="points" :class="record.type">
                  {{ record.type === 'earn' ? '+' : '-' }}{{ Math.abs(record.points) }}
                </div>
              </div>
              <div class="item-type-label">{{ record.type === 'earn' ? '积分获取' : '积分消费' }}</div>
            </div>
          </el-timeline-item>
        </el-timeline>

        <div v-if="filteredHistory.length === 0" class="empty-state">
          <el-icon><InfoFilled /></el-icon>
          <span>暂无积分记录</span>
        </div>
        
        <div v-if="loading" class="loading-state">
          <el-skeleton :rows="3" animated />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import dayjs from 'dayjs'
import { ArrowLeft, Trophy, InfoFilled } from '@element-plus/icons-vue'

export default {
  name: 'PointsHistory',
  components: {
    ArrowLeft,
    Trophy,
    InfoFilled
  },
  
  setup() {
    const store = useStore()
    const userInfo = computed(() => store.getters['user/userInfo'])
    const pointsHistory = ref([])
    const filter = ref('all')
    const loading = ref(false)
    
    // 获取会员等级
    const getMemberLevel = computed(() => {
      const points = userInfo.value.points
      if (points >= 1000) return '钻石会员'
      if (points >= 501) return '黄金会员'
      if (points >= 101) return '白银会员'
      return '普通会员'
    })
    
    // 获取会员折扣
    const getMemberDiscount = computed(() => {
      const points = userInfo.value.points
      if (points >= 1000) return '85'
      if (points >= 501) return '90'
      if (points >= 101) return '95'
      return '100'
    })
    
    // 获取等级进度
    const getLevelProgress = computed(() => {
      const points = userInfo.value.points
      if (points >= 1000) return 100
      if (points >= 501) return Math.floor((points - 501) / 5)
      if (points >= 101) return Math.floor((points - 101) / 4)
      return Math.floor(points)
    })
    
    // 获取下一等级所需积分
    const getNextLevelPoints = computed(() => {
      const points = userInfo.value.points
      if (points >= 1000) return 0
      if (points >= 501) return 1000 - points
      if (points >= 101) return 501 - points
      return 101 - points
    })
    
    // 获取当前等级范围
    const getCurrentLevelRange = computed(() => {
      const points = userInfo.value.points
      if (points >= 1000) return '1000+'
      if (points >= 501) return '501-1000'
      if (points >= 101) return '101-500'
      return '0-100'
    })
    
    // 获取下一等级范围
    const getNextLevelRange = computed(() => {
      const points = userInfo.value.points
      if (points >= 1000) return ''
      if (points >= 501) return '1000+'
      if (points >= 101) return '501-1000'
      return '101-500'
    })
    
    // 获取进度条颜色
    const progressColor = computed(() => {
      const points = userInfo.value.points
      if (points >= 1000) return '#6f42c1'  // 钻石 - 紫色
      if (points >= 501) return '#ffc107'   // 黄金 - 金色
      if (points >= 101) return '#adb5bd'   // 白银 - 银色
      return '#17a2b8'                      // 普通 - 蓝色
    })
    
    const formatProgress = (percentage) => {
      return `${percentage}%`
    }
    
    // 过滤积分记录
    const filteredHistory = computed(() => {
      if (filter.value === 'all') return pointsHistory.value
      return pointsHistory.value.filter(record => record.type === filter.value)
    })
    
    // 格式化时间
    const formatTime = (time) => {
      return dayjs(time).format('YYYY-MM-DD HH:mm')
    }
    
    // 获取积分历史记录
    const loadPointsHistory = async () => {
      try {
        loading.value = true
        const history = await store.dispatch('user/getPointsHistory')
        pointsHistory.value = history
      } catch (error) {
        console.error('获取积分历史失败:', error)
      } finally {
        loading.value = false
      }
    }
    
    onMounted(() => {
      loadPointsHistory()
    })
    
    return {
      userInfo,
      filter,
      filteredHistory,
      getMemberLevel,
      getMemberDiscount,
      getLevelProgress,
      getNextLevelPoints,
      getCurrentLevelRange,
      getNextLevelRange,
      progressColor,
      formatProgress,
      formatTime,
      loading
    }
  }
}
</script>

<style scoped>
.points-history {
  padding: 8px;
  max-width: 650px;
  margin: 0 auto;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  align-items: center;
  padding: 8px 0;
  background: white;
  border-radius: 8px;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.back-btn {
  padding: 6px 12px;
  font-size: 14px;
  color: #606266;
}

.page-title {
  flex: 1;
  text-align: center;
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.points-overview-card {
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 12px;
  position: relative;
  overflow: hidden;
  background: #fff;
  transition: transform 0.3s, box-shadow 0.3s;
}

.points-overview-card:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.card-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: linear-gradient(135deg, var(--el-color-primary-light-7), var(--el-color-primary-light-3));
  border-radius: 10px 10px 0 0;
  opacity: 0.15;
  z-index: 0;
}

.overview-content {
  display: flex;
  padding: 16px 12px;
  position: relative;
  z-index: 1;
}

.points-total, .member-level {
  text-align: center;
  flex: 1;
}

.level-divider {
  width: 1px;
  background: linear-gradient(to bottom, transparent, #e0e0e0, transparent);
  margin: 8px 12px;
}

.label {
  font-size: 12px;
  color: #606266;
  margin-bottom: 6px;
  font-weight: 500;
}

.value {
  font-size: 24px;
  font-weight: 700;
  color: var(--el-color-primary);
  margin-bottom: 8px;
  line-height: 1;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.points-tips {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  color: #606266;
  gap: 4px;
  background: rgba(var(--el-color-primary-rgb), 0.1);
  padding: 3px 8px;
  border-radius: 12px;
  display: inline-flex;
  margin-top: 4px;
}

.points-tips .el-icon {
  color: #ffc107;
  font-size: 10px;
}

.level-discount-badge {
  font-size: 10px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #67c23a, #4caf50);
  padding: 2px 6px;
  border-radius: 10px;
  display: inline-block;
  box-shadow: 0 2px 6px rgba(103, 194, 58, 0.25);
}

.level-progress-container {
  padding: 0 12px 16px;
  position: relative;
  z-index: 1;
}

.level-progress {
  background: rgba(var(--el-color-primary-rgb), 0.05);
  padding: 12px;
  border-radius: 8px;
}

.progress-title {
  font-size: 12px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
}

:deep(.el-progress-bar__outer) {
  border-radius: 4px;
  background: rgba(0, 0, 0, 0.04);
  height: 8px;
}

:deep(.el-progress-bar__inner) {
  border-radius: 4px;
  transition: width 0.8s ease-in-out;
}

.progress-labels {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: #909399;
  margin-top: 6px;
}

.history-card {
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  background: #fff;
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
}

.filter-label {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

:deep(.el-radio-group) {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
}

:deep(.el-radio-button) {
  overflow: hidden;
}

:deep(.el-radio-button__inner) {
  padding: 6px 12px;
  font-size: 11px;
  border: none;
  transition: all 0.3s;
}

:deep(.el-radio-button__orig-radio:checked + .el-radio-button__inner) {
  box-shadow: none;
  font-weight: 600;
}

.timeline-wrapper {
  padding: 12px;
}

:deep(.el-timeline) {
  padding-left: 0;
}

:deep(.el-timeline-item) {
  padding-bottom: 12px;
}

:deep(.el-timeline-item__node) {
  width: 10px;
  height: 10px;
  left: 8px;
}

:deep(.el-timeline-item__node--large) {
  width: 12px;
  height: 12px;
  left: 7px;
}

:deep(.el-timeline-item__wrapper) {
  padding-left: 24px;
}

:deep(.el-timeline-item__timestamp) {
  font-size: 10px;
  color: #909399;
  margin-bottom: 4px;
}

.history-item {
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  padding: 10px;
  transition: all 0.3s;
  position: relative;
}

.history-item:hover {
  border-color: var(--el-color-primary-light-5);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.history-item.earn {
  border-left: 3px solid #67c23a;
}

.history-item.exchange {
  border-left: 3px solid #e6a23c;
}

.history-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.description {
  font-size: 13px;
  color: #303133;
  font-weight: 500;
  flex: 1;
}

.points {
  font-size: 16px;
  font-weight: 600;
  margin-left: 8px;
}

.points.earn {
  color: #67c23a;
}

.points.exchange {
  color: #e6a23c;
}

.item-type-label {
  font-size: 10px;
  color: #909399;
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 8px;
  display: inline-block;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-state .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
  opacity: 0.5;
}

.loading-state {
  padding: 16px;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .points-history {
    padding: 6px;
  }

  .page-header {
    padding: 6px 8px;
    margin-bottom: 6px;
  }

  .page-title {
    font-size: 15px;
  }

  .points-overview-card {
    margin-bottom: 10px;
  }

  .card-background {
    height: 50px;
  }

  .overview-content {
    padding: 14px 10px;
  }

  .level-divider {
    margin: 6px 10px;
  }

  .label {
    font-size: 11px;
    margin-bottom: 5px;
  }

  .value {
    font-size: 20px;
    margin-bottom: 6px;
  }

  .points-tips {
    font-size: 9px;
    gap: 3px;
    padding: 2px 6px;
    border-radius: 10px;
    margin-top: 3px;
  }

  .points-tips .el-icon {
    font-size: 9px;
  }

  .level-discount-badge {
    font-size: 9px;
    padding: 1px 5px;
    border-radius: 8px;
  }

  .level-progress-container {
    padding: 0 10px 14px;
  }

  .level-progress {
    padding: 10px;
  }

  .progress-title {
    font-size: 11px;
    margin-bottom: 6px;
  }

  :deep(.el-progress-bar__outer) {
    height: 6px;
  }

  .progress-labels {
    font-size: 9px;
    margin-top: 5px;
  }

  .card-header {
    padding: 10px;
  }

  .filter-label {
    font-size: 12px;
  }

  :deep(.el-radio-button__inner) {
    padding: 5px 10px;
    font-size: 10px;
  }

  .timeline-wrapper {
    padding: 10px;
  }

  :deep(.el-timeline-item) {
    padding-bottom: 10px;
  }

  :deep(.el-timeline-item__node) {
    width: 8px;
    height: 8px;
    left: 6px;
  }

  :deep(.el-timeline-item__node--large) {
    width: 10px;
    height: 10px;
    left: 5px;
  }

  :deep(.el-timeline-item__wrapper) {
    padding-left: 20px;
  }

  :deep(.el-timeline-item__timestamp) {
    font-size: 9px;
    margin-bottom: 3px;
  }

  .history-item {
    padding: 8px;
  }

  .history-content {
    margin-bottom: 5px;
  }

  .description {
    font-size: 12px;
  }

  .points {
    font-size: 14px;
  }

  .item-type-label {
    font-size: 9px;
    padding: 1px 5px;
    border-radius: 6px;
  }

  .empty-state {
    padding: 30px 15px;
  }

  .empty-state .el-icon {
    font-size: 40px;
    margin-bottom: 10px;
  }

  .loading-state {
    padding: 12px;
  }
}

@media (max-width: 480px) {
  .points-history {
    padding: 4px;
  }

  .page-header {
    padding: 4px 6px;
  }

  .page-title {
    font-size: 14px;
  }

  .points-overview-card {
    margin-bottom: 8px;
  }

  .card-background {
    height: 40px;
  }

  .overview-content {
    flex-direction: column;
    padding: 12px 8px;
    gap: 8px;
  }

  .level-divider {
    display: none;
  }

  .points-total, .member-level {
    text-align: center;
  }

  .label {
    font-size: 10px;
    margin-bottom: 4px;
  }

  .value {
    font-size: 18px;
    margin-bottom: 5px;
  }

  .points-tips {
    font-size: 8px;
    gap: 2px;
    padding: 1px 5px;
    border-radius: 8px;
    margin-top: 2px;
  }

  .points-tips .el-icon {
    font-size: 8px;
  }

  .level-discount-badge {
    font-size: 8px;
    padding: 1px 4px;
    border-radius: 6px;
  }

  .level-progress-container {
    padding: 0 8px 12px;
  }

  .level-progress {
    padding: 8px;
  }

  .progress-title {
    font-size: 10px;
    margin-bottom: 5px;
  }

  :deep(.el-progress-bar__outer) {
    height: 5px;
  }

  .progress-labels {
    font-size: 8px;
    margin-top: 4px;
  }

  .card-header {
    padding: 8px;
    flex-direction: column;
    gap: 8px;
    align-items: flex-start;
  }

  .filter-label {
    font-size: 11px;
  }

  :deep(.el-radio-button__inner) {
    padding: 4px 8px;
    font-size: 9px;
  }

  .timeline-wrapper {
    padding: 8px;
  }

  :deep(.el-timeline-item) {
    padding-bottom: 8px;
  }

  :deep(.el-timeline-item__node) {
    width: 6px;
    height: 6px;
    left: 4px;
  }

  :deep(.el-timeline-item__node--large) {
    width: 8px;
    height: 8px;
    left: 3px;
  }

  :deep(.el-timeline-item__wrapper) {
    padding-left: 16px;
  }

  :deep(.el-timeline-item__timestamp) {
    font-size: 8px;
    margin-bottom: 2px;
  }

  .history-item {
    padding: 6px;
  }

  .history-content {
    margin-bottom: 4px;
  }

  .description {
    font-size: 11px;
  }

  .points {
    font-size: 12px;
  }

  .item-type-label {
    font-size: 8px;
    padding: 1px 4px;
    border-radius: 4px;
  }

  .empty-state {
    padding: 20px 10px;
  }

  .empty-state .el-icon {
    font-size: 32px;
    margin-bottom: 8px;
  }

  .loading-state {
    padding: 8px;
  }
}
</style> 