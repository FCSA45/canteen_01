<template>
  <div class="not-found-container">
    <!-- 背景装饰 -->
    <div class="background-decoration">
      <div class="floating-shape shape-1"></div>
      <div class="floating-shape shape-2"></div>
      <div class="floating-shape shape-3"></div>
    </div>
    
    <!-- 主要内容 -->
    <div class="not-found-content">
      <!-- 插图区域 -->
      <div class="illustration-section">
        <div class="error-illustration">
          <div class="robot-container">
            <div class="robot-head">
              <div class="robot-eyes">
                <div class="eye eye-left"></div>
                <div class="eye eye-right"></div>
              </div>
              <div class="robot-mouth"></div>
            </div>
            <div class="robot-body">
              <div class="chest-panel"></div>
            </div>
          </div>
          <div class="error-number">404</div>
        </div>
      </div>
      
      <!-- 错误信息 -->
      <div class="error-info">
        <h1 class="error-title">哎呀！页面走丢了</h1>
        <p class="error-description">
          您访问的页面可能已被删除、重命名或暂时不可用。<br>
          别担心，我们来帮您找到正确的路径！
        </p>
      </div>
      
      <!-- 搜索功能 -->
      <div class="search-section">
        <div class="search-container">
          <el-input
            v-model="searchQuery"
            placeholder="搜索您要找的内容..."
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #suffix>
              <el-button 
                type="primary" 
                @click="handleSearch"
                :loading="searching"
                class="search-btn"
              >
                搜索
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
      
      <!-- 快捷链接 -->
      <div class="quick-links">
        <h3 class="links-title">您可能想要访问：</h3>
        <div class="links-grid">
          <div 
            v-for="link in quickLinks" 
            :key="link.path"
            class="link-card"
            @click="navigateTo(link.path)"
          >
            <div class="link-icon">
              <el-icon><component :is="link.icon" /></el-icon>
            </div>
            <div class="link-info">
              <div class="link-name">{{ link.name }}</div>
              <div class="link-desc">{{ link.description }}</div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button type="primary" size="large" @click="goHome" class="primary-btn">
          <el-icon><HomeFilled /></el-icon>
          返回首页
        </el-button>
        <el-button size="large" @click="goBack" class="secondary-btn">
          <el-icon><Back /></el-icon>
          返回上一页
        </el-button>
        <el-button size="large" @click="reportError" class="report-btn">
          <el-icon><Warning /></el-icon>
          报告问题
        </el-button>
      </div>
      
      <!-- 自动跳转提示 -->
      <div class="auto-redirect" v-if="showAutoRedirect">
        <el-alert
          :title="`${autoRedirectTime}秒后自动返回首页`"
          type="info"
          :closable="false"
          show-icon
        >
          <template #default>
            <el-button type="text" @click="cancelAutoRedirect">取消自动跳转</el-button>
          </template>
        </el-alert>
      </div>
    </div>
    
    <!-- 错误报告对话框 -->
    <el-dialog
      v-model="showReportDialog"
      title="报告问题"
      width="500px"
      :before-close="handleCloseReport"
    >
      <el-form :model="errorReport" label-width="80px">
        <el-form-item label="错误描述">
          <el-input
            v-model="errorReport.description"
            type="textarea"
            :rows="4"
            placeholder="请描述您遇到的问题..."
          />
        </el-form-item>
        <el-form-item label="您的邮箱">
          <el-input
            v-model="errorReport.email"
            placeholder="可选，用于反馈处理结果"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReportDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReport" :loading="submittingReport">
          提交报告
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Search, 
  HomeFilled, 
  Back, 
  Warning,
  DataBoard,
  Menu,
  ShoppingCart,
  Goods,
  User,
  Setting
} from '@element-plus/icons-vue'

const router = useRouter()

// 响应式数据
const searchQuery = ref('')
const searching = ref(false)
const showAutoRedirect = ref(true)
const autoRedirectTime = ref(10)
const showReportDialog = ref(false)
const submittingReport = ref(false)

// 错误报告表单
const errorReport = ref({
  description: '',
  email: ''
})

// 快捷链接数据
const quickLinks = ref([
  {
    name: '数据看板',
    description: '查看系统概览',
    path: '/admin/dashboard',
    icon: DataBoard
  },
  {
    name: '菜单管理',
    description: '管理餐厅菜单',
    path: '/admin/menus',
    icon: Menu
  },
  {
    name: '订单管理',
    description: '处理订单信息',
    path: '/admin/orders',
    icon: ShoppingCart
  },
  {
    name: '菜品管理',
    description: '管理菜品信息',
    path: '/admin/dishes',
    icon: Goods
  },
  {
    name: '员工管理',
    description: '管理员工信息',
    path: '/admin/staff',
    icon: User
  },
  {
    name: '系统设置',
    description: '配置系统参数',
    path: '/admin/settings',
    icon: Setting
  }
])

// 自动跳转定时器
let autoRedirectTimer = null

// 页面方法
const goHome = () => {
  router.push('/admin/home')
}

const goBack = () => {
  router.back()
}

const navigateTo = (path) => {
  router.push(path)
}

const handleSearch = () => {
  if (!searchQuery.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  
  searching.value = true
  
  // 模拟搜索过程
  setTimeout(() => {
    searching.value = false
    ElMessage.info(`搜索功能开发中，关键词：${searchQuery.value}`)
    // 这里可以实现真实的搜索功能
  }, 1000)
}

const reportError = () => {
  showReportDialog.value = true
}

const handleCloseReport = () => {
  showReportDialog.value = false
  errorReport.value = {
    description: '',
    email: ''
  }
}

const submitReport = () => {
  if (!errorReport.value.description.trim()) {
    ElMessage.warning('请描述您遇到的问题')
    return
  }
  
  submittingReport.value = true
  
  // 模拟提交过程
  setTimeout(() => {
    submittingReport.value = false
    showReportDialog.value = false
    ElMessage.success('问题报告已提交，我们会尽快处理')
    errorReport.value = {
      description: '',
      email: ''
    }
  }, 1500)
}

const cancelAutoRedirect = () => {
  showAutoRedirect.value = false
  if (autoRedirectTimer) {
    clearInterval(autoRedirectTimer)
  }
}

const startAutoRedirect = () => {
  autoRedirectTimer = setInterval(() => {
    autoRedirectTime.value--
    if (autoRedirectTime.value <= 0) {
      clearInterval(autoRedirectTimer)
      goHome()
    }
  }, 1000)
}

// 生命周期
onMounted(() => {
  // 延迟启动自动跳转
  setTimeout(() => {
    if (showAutoRedirect.value) {
      startAutoRedirect()
    }
  }, 3000)
})

onUnmounted(() => {
  if (autoRedirectTimer) {
    clearInterval(autoRedirectTimer)
  }
})
</script>

<style scoped>
.not-found-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.background-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.floating-shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.1;
  animation: float 6s ease-in-out infinite;
}

.shape-1 {
  width: 100px;
  height: 100px;
  background: white;
  top: 10%;
  left: 10%;
  animation-delay: 0s;
}

.shape-2 {
  width: 150px;
  height: 150px;
  background: #FF9E2C;
  top: 20%;
  right: 15%;
  animation-delay: 2s;
}

.shape-3 {
  width: 80px;
  height: 80px;
  background: white;
  bottom: 15%;
  left: 20%;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% { transform: translateY(0px) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(180deg); }
}

/* 主内容 */
.not-found-content {
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  max-width: 800px;
  width: 100%;
  text-align: center;
  position: relative;
  z-index: 1;
}

/* 插图区域 */
.illustration-section {
  margin-bottom: 30px;
}

.error-illustration {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 30px;
  margin-bottom: 20px;
}

.robot-container {
  animation: robotMove 3s ease-in-out infinite;
}

.robot-head {
  width: 80px;
  height: 80px;
  background: #667eea;
  border-radius: 20px;
  position: relative;
  margin-bottom: 10px;
}

.robot-eyes {
  display: flex;
  justify-content: space-between;
  padding: 20px 15px;
}

.eye {
  width: 12px;
  height: 12px;
  background: white;
  border-radius: 50%;
  animation: blink 4s infinite;
}

.robot-mouth {
  position: absolute;
  bottom: 15px;
  left: 50%;
  transform: translateX(-50%);
  width: 30px;
  height: 6px;
  background: white;
  border-radius: 3px;
}

.robot-body {
  width: 60px;
  height: 40px;
  background: #764ba2;
  border-radius: 10px;
  margin: 0 auto;
  position: relative;
}

.chest-panel {
  position: absolute;
  top: 8px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 20px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 4px;
}

@keyframes robotMove {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
}

@keyframes blink {
  0%, 90%, 100% { transform: scaleY(1); }
  95% { transform: scaleY(0.1); }
}

.error-number {
  font-size: 120px;
  font-weight: bold;
  color: #667eea;
  text-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  animation: numberGlow 2s ease-in-out infinite;
}

@keyframes numberGlow {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

/* 错误信息 */
.error-info {
  margin-bottom: 30px;
}

.error-title {
  font-size: 32px;
  color: #333;
  margin-bottom: 15px;
  font-weight: 600;
}

.error-description {
  font-size: 16px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 0;
}

/* 搜索区域 */
.search-section {
  margin-bottom: 40px;
}

.search-container {
  max-width: 500px;
  margin: 0 auto;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 25px;
  padding-right: 0;
}

.search-btn {
  border-radius: 0 25px 25px 0;
  border-left: none;
}

/* 快捷链接 */
.quick-links {
  margin-bottom: 40px;
}

.links-title {
  font-size: 18px;
  color: #333;
  margin-bottom: 20px;
  font-weight: 500;
}

.links-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
  margin-bottom: 20px;
}

.link-card {
  display: flex;
  align-items: center;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.link-card:hover {
  background: #e3f2fd;
  border-color: #667eea;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
}

.link-icon {
  font-size: 24px;
  color: #667eea;
  margin-right: 12px;
}

.link-info {
  text-align: left;
}

.link-name {
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.link-desc {
  font-size: 12px;
  color: #666;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-bottom: 30px;
  flex-wrap: wrap;
}

.primary-btn {
  border-radius: 25px;
  padding: 12px 30px;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.secondary-btn, .report-btn {
  border-radius: 25px;
  padding: 12px 30px;
  font-weight: 500;
}

.report-btn {
  color: #E6A23C;
  border-color: #E6A23C;
}

.report-btn:hover {
  background-color: #E6A23C;
  color: white;
}

/* 自动跳转提示 */
.auto-redirect {
  margin-top: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .not-found-content {
    padding: 30px 20px;
    margin: 10px;
  }
  
  .error-illustration {
    flex-direction: column;
    gap: 20px;
  }
  
  .error-number {
    font-size: 80px;
  }
  
  .error-title {
    font-size: 24px;
  }
  
  .links-grid {
    grid-template-columns: 1fr;
  }
  
  .action-buttons {
    flex-direction: column;
    align-items: center;
  }
  
  .action-buttons .el-button {
    width: 200px;
  }
}

@media (max-width: 480px) {
  .robot-head {
    width: 60px;
    height: 60px;
  }
  
  .robot-body {
    width: 45px;
    height: 30px;
  }
  
  .error-number {
    font-size: 60px;
  }
  
  .error-title {
    font-size: 20px;
  }
  
  .link-card {
    padding: 12px;
  }
}
</style> 