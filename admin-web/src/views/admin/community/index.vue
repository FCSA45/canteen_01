<template>
  <div class="community-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">社区管理</h1>
      <p class="page-description">管理学生交流广场的内容、用户和互动</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon post-icon">
                <el-icon><Document /></el-icon>
              </div>
              <div class="stat-info">
                <h3 class="stat-number">{{ stats.totalPosts || 0 }}</h3>
                <p class="stat-label">总帖子数</p>
              </div>
            </div>
            <div class="stat-footer">
              <span class="stat-trend" :class="{ 'positive': stats.postsGrowth > 0 }">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.postsGrowth > 0 ? '+' : '' }}{{ stats.postsGrowth || 0 }}%
              </span>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon comment-icon">
                <el-icon><ChatDotRound /></el-icon>
              </div>
              <div class="stat-info">
                <h3 class="stat-number">{{ stats.totalComments || 0 }}</h3>
                <p class="stat-label">总评论数</p>
              </div>
            </div>
            <div class="stat-footer">
              <span class="stat-trend" :class="{ 'positive': stats.commentsGrowth > 0 }">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.commentsGrowth > 0 ? '+' : '' }}{{ stats.commentsGrowth || 0 }}%
              </span>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon report-icon">
                <el-icon><WarningFilled /></el-icon>
              </div>
              <div class="stat-info">
                <h3 class="stat-number">{{ stats.pendingReports || 0 }}</h3>
                <p class="stat-label">待处理举报</p>
              </div>
            </div>
            <div class="stat-footer">
              <span class="stat-trend urgent" v-if="stats.pendingReports > 0">
                <el-icon><Warning /></el-icon>
                需要处理
              </span>
              <span class="stat-trend normal" v-else>
                <el-icon><CircleCheck /></el-icon>
                全部处理完成
              </span>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon audit-icon">
                <el-icon><Operation /></el-icon>
              </div>
              <div class="stat-info">
                <h3 class="stat-number">{{ stats.pendingAudits || 0 }}</h3>
                <p class="stat-label">待审核内容</p>
              </div>
            </div>
            <div class="stat-footer">
              <span class="stat-trend urgent" v-if="stats.pendingAudits > 0">
                <el-icon><Warning /></el-icon>
                需要审核
              </span>
              <span class="stat-trend normal" v-else>
                <el-icon><CircleCheck /></el-icon>
                全部审核完成
              </span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 快速操作 -->
    <div class="quick-actions">
      <h2 class="section-title">快速操作</h2>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8">
          <el-card class="action-card" shadow="hover" @click="goToPostManagement">
            <div class="action-content">
              <div class="action-icon">
                <el-icon><Document /></el-icon>
              </div>
              <h3 class="action-title">帖子管理</h3>
              <p class="action-description">管理、审核和统计社区帖子</p>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="8">
          <el-card class="action-card" shadow="hover" @click="goToCommentManagement">
            <div class="action-content">
              <div class="action-icon">
                <el-icon><ChatDotRound /></el-icon>
              </div>
              <h3 class="action-title">评论管理</h3>
              <p class="action-description">管理和审核用户评论</p>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="8">
          <el-card class="action-card" shadow="hover" @click="goToReportManagement">
            <div class="action-content">
              <div class="action-icon">
                <el-icon><WarningFilled /></el-icon>
              </div>
              <h3 class="action-title">举报管理</h3>
              <p class="action-description">处理用户举报和投诉</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 待处理事项 -->
    <div class="pending-tasks" v-if="pendingTasks.length > 0">
      <h2 class="section-title">待处理事项</h2>
      <el-card shadow="hover">
        <el-table :data="pendingTasks" style="width: 100%">
          <el-table-column prop="type" label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getTaskTypeColor(row.type)">{{ getTaskTypeName(row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="标题" show-overflow-tooltip />
          <el-table-column prop="submitter" label="提交者" width="120" />
          <el-table-column prop="createdAt" label="创建时间" width="160" />
          <el-table-column prop="urgency" label="紧急程度" width="100">
            <template #default="{ row }">
              <el-tag :type="getUrgencyColor(row.urgency)">{{ row.urgency }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="handleTask(row)">
                处理
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Document, 
  ChatDotRound, 
  WarningFilled, 
  Operation, 
  TrendCharts, 
  Warning, 
  CircleCheck 
} from '@element-plus/icons-vue'
import { communityAPI } from '@/api'

const router = useRouter()

// 数据定义
const stats = ref({
  totalPosts: 0,
  totalComments: 0,
  pendingReports: 0,
  pendingAudits: 0,
  postsGrowth: 0,
  commentsGrowth: 0
})

const pendingTasks = ref([])
const loading = ref(false)

// 获取统计数据
const fetchStats = async () => {
  try {
    loading.value = true
    console.log('🔄 开始获取社区统计数据...')
    
    const response = await communityAPI.getCommunityStats()
    console.log('📡 API响应完整数据:', response)
    console.log('📦 response.code:', response.code)
    console.log('📦 response.data:', response.data)
    
    if (response && response.code === 200) {
      console.log('✅ 响应代码正确，开始解析数据')
      console.log('📊 response.data:', response.data)
      
      const newStats = {
        totalPosts: response.data.postStats?.total || 0,
        totalComments: response.data.commentStats?.total || 0,
        pendingReports: response.data.reportStats?.pending || 0,
        pendingAudits: (response.data.postStats?.pending || 0) + (response.data.commentStats?.pending || 0),
        postsGrowth: Math.floor(Math.random() * 20) - 5, // 模拟增长数据
        commentsGrowth: Math.floor(Math.random() * 15) - 3
      }
      
      console.log('📈 解析后的统计数据:', newStats)
      stats.value = newStats
      console.log('💾 已更新stats.value:', stats.value)

      // 构建待处理任务列表
      buildPendingTasks()
    } else {
      console.log('❌ 响应代码不正确或response不存在:', response?.code)
    }
  } catch (error) {
    console.error('❌ 获取统计数据失败:', error)
    console.error('📋 错误详情:', error.response || error.message)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
    console.log('🏁 fetchStats执行完成')
  }
}

// 构建待处理任务列表
const buildPendingTasks = () => {
  const tasks = []
  
  if (stats.value.pendingReports > 0) {
    tasks.push({
      type: 'report',
      title: `有 ${stats.value.pendingReports} 个举报待处理`,
      submitter: '系统',
      createdAt: '今天',
      urgency: '高'
    })
  }
  
  if (stats.value.pendingAudits > 0) {
    tasks.push({
      type: 'audit',
      title: `有 ${stats.value.pendingAudits} 个内容待审核`,
      submitter: '系统',
      createdAt: '今天',
      urgency: '中'
    })
  }
  
  pendingTasks.value = tasks
}

// 导航方法
const goToPostManagement = () => {
  router.push('/admin/community/posts')
}

const goToCommentManagement = () => {
  router.push('/admin/community/comments')
}

const goToReportManagement = () => {
  router.push('/admin/community/reports')
}

// 处理待办任务
const handleTask = (task) => {
  if (task.type === 'report') {
    goToReportManagement()
  } else if (task.type === 'audit') {
    goToPostManagement()
  }
}

// 工具方法
const getTaskTypeColor = (type) => {
  return type === 'report' ? 'danger' : 'warning'
}

const getTaskTypeName = (type) => {
  return type === 'report' ? '举报' : '审核'
}

const getUrgencyColor = (urgency) => {
  const colors = { '高': 'danger', '中': 'warning', '低': 'info' }
  return colors[urgency] || 'info'
}

// 生命周期
onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.community-management {
  padding: 20px;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-title {
  font-size: 2.5rem;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 10px;
}

.page-description {
  font-size: 1.1rem;
  color: #7f8c8d;
  margin: 0;
}

.section-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 20px;
  border-left: 4px solid #409eff;
  padding-left: 15px;
}

/* 统计卡片样式 */
.stats-cards {
  margin-bottom: 40px;
}

.stats-card {
  border: none;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.stats-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
  color: white;
}

.post-icon {
  background: linear-gradient(45deg, #667eea 0%, #764ba2 100%);
}

.comment-icon {
  background: linear-gradient(45deg, #f093fb 0%, #f5576c 100%);
}

.report-icon {
  background: linear-gradient(45deg, #ffecd2 0%, #fcb69f 100%);
  color: #e67e22;
}

.audit-icon {
  background: linear-gradient(45deg, #a8edea 0%, #fed6e3 100%);
  color: #2c3e50;
}

.stat-info h3 {
  font-size: 2rem;
  font-weight: bold;
  color: #2c3e50;
  margin: 0;
}

.stat-info p {
  color: #7f8c8d;
  margin: 5px 0 0 0;
  font-size: 0.9rem;
}

.stat-footer {
  text-align: center;
}

.stat-trend {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 0.85rem;
  font-weight: 500;
}

.stat-trend.positive {
  color: #27ae60;
}

.stat-trend.urgent {
  color: #e74c3c;
}

.stat-trend.normal {
  color: #27ae60;
}

/* 快速操作样式 */
.quick-actions {
  margin-bottom: 40px;
}

.action-card {
  cursor: pointer;
  border: none;
  border-radius: 12px;
  transition: all 0.3s ease;
  height: 200px;
}

.action-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.action-content {
  text-align: center;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.action-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(45deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 15px;
  font-size: 32px;
  color: white;
}

.action-title {
  font-size: 1.3rem;
  font-weight: 600;
  color: #2c3e50;
  margin: 10px 0;
}

.action-description {
  color: #7f8c8d;
  font-size: 0.9rem;
  margin: 0;
}

/* 待处理事项样式 */
.pending-tasks {
  margin-bottom: 40px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .community-management {
    padding: 15px;
  }
  
  .page-title {
    font-size: 2rem;
  }
  
  .stats-card {
    margin-bottom: 15px;
  }
  
  .action-card {
    height: 150px;
    margin-bottom: 15px;
  }
  
  .action-icon {
    width: 60px;
    height: 60px;
    font-size: 24px;
  }
}
</style> 