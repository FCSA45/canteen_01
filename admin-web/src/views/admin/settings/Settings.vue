<template>
  <div class="settings-container">
    <div class="settings-grid">
      <!-- 左侧菜单 -->
      <div class="settings-sidebar">
        <div class="sidebar-content">
          <div 
            v-for="tab in tabs" 
            :key="tab.name"
            class="sidebar-tab"
            :class="{ active: activeTab === tab.name }"
            @click="switchTab(tab.name)"
          >
            <div class="tab-icon">
              <el-icon><component :is="tab.icon" /></el-icon>
        </div>
            <div class="tab-info">
              <div class="tab-name">{{ getTabName(tab.name) }}</div>
              <div class="tab-desc">{{ getTabDesc(tab.name) }}</div>
            </div>
            <div class="tab-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧内容区 -->
      <div class="settings-main" v-loading="loading">
        <!-- 基本设置 -->
        <div v-show="activeTab === 'basic'" class="settings-section">
          <div class="section-header">
            <h2 class="section-title">
              <el-icon><Setting /></el-icon>
              基本设置
            </h2>
            <p class="section-desc">配置系统的基本行为与界面选项</p>
            </div>
          
          <el-card class="settings-card">
            <div class="settings-form-header">
              <span class="form-header-title">系统偏好</span>
              <div class="form-header-line"></div>
            </div>
            
            <div class="settings-status" v-if="basicSettings">
              <el-alert 
                :title="`默认页面: ${getPageName(basicSettings.defaultPage)} | 表格密度: ${getDensityName(basicSettings.tableDensity)}`"
                type="info" 
                :closable="false" 
                show-icon
                style="margin-bottom: 20px;"
              />
            </div>
            
            <el-form :model="basicSettings" label-position="top" class="settings-form">
              <el-row :gutter="20">
            
                <el-col :xs="24" :sm="12">
            <el-form-item label="默认页面">
                    <el-select v-model="basicSettings.defaultPage" class="full-width-input">
                <el-option label="首页" value="/admin/home" />
                <el-option label="数据看板" value="/admin/dashboard" />
                <el-option label="菜单管理" value="/admin/menus" />
                <el-option label="订单管理" value="/admin/orders" />
              </el-select>
            </el-form-item>
                </el-col>
            
                <el-col :xs="24" :sm="12">
                  <el-form-item label="导航栏收起方式">
              <el-switch
                v-model="basicSettings.collapseSidebar"
                      inline-prompt
                      active-text="自动"
                      inactive-text="手动"
                      class="custom-switch"
              />
            </el-form-item>
                </el-col>
            
                <el-col :xs="24" :sm="12">
            <el-form-item label="表格密度">
                    <el-radio-group v-model="basicSettings.tableDensity" class="custom-radio-group">
                                        <el-radio-button value="default">默认</el-radio-button>
                  <el-radio-button value="medium">中等</el-radio-button>
                  <el-radio-button value="small">紧凑</el-radio-button>
              </el-radio-group>
            </el-form-item>
                </el-col>
                
                <el-col :xs="24" :sm="12">
                  <el-form-item label="页面过渡动画">
                    <el-switch
                      v-model="basicSettings.enableTransition"
                      inline-prompt
                      active-text="开启"
                      inactive-text="关闭"
                      class="custom-switch"
                    />
            </el-form-item>
                </el-col>
                
                <el-col :xs="24" :sm="12" v-if="basicSettings.enableTransition">
                  <el-form-item label="过渡动画类型">
                    <el-select v-model="basicSettings.transitionType" class="full-width-input">
                      <el-option label="淡入淡出" value="fade" />
                      <el-option label="滑动效果" value="slide" />
                      <el-option label="缩放效果" value="zoom" />
                      <el-option label="浮动效果" value="float" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <div class="form-actions">
                <el-button type="primary" @click="saveBasicSettings">
                  <el-icon><Check /></el-icon>
                  保存设置
                </el-button>
                <el-button @click="applyBasicSettings" type="success" plain>
                  <el-icon><Promotion /></el-icon>
                  应用预览
                </el-button>
                <el-button @click="resetBasicSettings">
                  <el-icon><RefreshRight /></el-icon>
                  重置
                </el-button>
              </div>
          </el-form>
          </el-card>
        </div>
        
        <!-- 个人信息 -->
        <div v-show="activeTab === 'profile'" class="settings-section">
          <div class="section-header">
            <h2 class="section-title">
              <el-icon><User /></el-icon>
              个人信息
            </h2>
            <p class="section-desc">管理您的账户信息与登录凭据</p>
            </div>
          
          <el-row :gutter="20" class="profile-layout">
            <el-col :xs="24" :md="8">
              <el-card class="profile-card">
                <div class="profile-avatar-section">
                  <div class="avatar-container">
                    <el-avatar :size="120" :src="profileSettings.avatar">
                      {{ profileSettings.name?.charAt(0).toUpperCase() || 'U' }}
            </el-avatar>
                    <div class="avatar-edit" @click="triggerFileUpload">
                      <el-icon><Edit /></el-icon>
                    </div>
                  </div>
            <input 
              type="file" 
              accept="image/*" 
              ref="avatarInputRef" 
              style="display: none;" 
              @change="handleAvatarUpload"
            />
                  <div class="profile-name">{{ profileSettings.name || '未设置姓名' }}</div>
                  <div class="profile-nickname" v-if="profileSettings.nickname">昵称: {{ profileSettings.nickname }}</div>
                  <div class="profile-account">账号: {{ userStore.userInfo?.username || '未知' }}</div>
                  <div class="profile-role">管理员</div>
          </div>
          
                <div class="profile-contact">
                  <div class="contact-item" v-if="profileSettings.email">
                    <el-icon><Message /></el-icon>
                    <span>{{ profileSettings.email }}</span>
                  </div>
                  <div class="contact-item" v-if="profileSettings.phone">
                    <el-icon><Phone /></el-icon>
                    <span>{{ profileSettings.phone }}</span>
                  </div>
                </div>
              </el-card>
            </el-col>
            
            <el-col :xs="24" :md="16">
              <el-card class="settings-card">
                <div class="settings-form-header">
                  <span class="form-header-title">基本资料</span>
                  <div class="form-header-line"></div>
                </div>
                
                <el-form :model="profileSettings" label-position="top" class="settings-form">
                  <el-row :gutter="20">
                    <el-col :xs="24" :sm="12">
            <el-form-item label="真实姓名">
                        <el-input v-model="profileSettings.name" placeholder="请输入真实姓名" class="full-width-input" />
            </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="12">
            <el-form-item label="昵称">
                        <el-input v-model="profileSettings.nickname" placeholder="请输入交流昵称（用于平台交流）" class="full-width-input" />
            </el-form-item>
                    </el-col>
                  </el-row>
                  <el-row :gutter="20">
                    <el-col :xs="24" :sm="12">
            <el-form-item label="登录账号">
                        <el-input :value="userStore.userInfo?.username || ''" placeholder="账号信息" class="full-width-input" readonly />
            </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="12">
            <el-form-item label="邮箱">
                        <el-input v-model="profileSettings.email" placeholder="请输入邮箱" class="full-width-input" />
            </el-form-item>
                    </el-col>
                  </el-row>
                  <el-row :gutter="20">
                    <el-col :xs="24" :sm="12">
            <el-form-item label="手机号">
                        <el-input v-model="profileSettings.phone" placeholder="请输入手机号" class="full-width-input" />
            </el-form-item>
                    </el-col>
                  </el-row>
                </el-form>
            
                <div class="settings-form-header" style="margin-top: 24px;">
                  <span class="form-header-title">密码设置</span>
                  <div class="form-header-line"></div>
                </div>
            
                <el-form :model="profileSettings" label-position="top" class="settings-form">
                  <el-row :gutter="20">
                    <el-col :xs="24">
            <el-form-item label="当前密码">
                        <el-input 
                          v-model="profileSettings.currentPassword" 
                          type="password" 
                          placeholder="请输入当前密码" 
                          show-password 
                          class="full-width-input"
                        />
            </el-form-item>
                    </el-col>
            
                    <el-col :xs="24" :sm="12">
            <el-form-item label="新密码">
                        <el-input 
                          v-model="profileSettings.newPassword" 
                          type="password" 
                          placeholder="请输入新密码" 
                          show-password 
                          class="full-width-input"
                        />
            </el-form-item>
                    </el-col>
            
                    <el-col :xs="24" :sm="12">
            <el-form-item label="确认新密码">
                        <el-input 
                          v-model="profileSettings.confirmPassword" 
                          type="password" 
                          placeholder="请再次输入新密码" 
                          show-password 
                          class="full-width-input"
                        />
            </el-form-item>
                    </el-col>
                  </el-row>
                  
                  <div class="form-actions">
                    <el-button type="primary" @click="saveProfileSettings">
                      <el-icon><Check /></el-icon>
                      保存信息
                    </el-button>
                    <el-button @click="resetProfileSettings">
                      <el-icon><RefreshRight /></el-icon>
                      重置
                    </el-button>
                  </div>
          </el-form>
              </el-card>
            </el-col>
          </el-row>
        </div>
        
        <!-- 主题设置 -->
        <div v-show="activeTab === 'theme'" class="settings-section">
          <div class="section-header">
            <h2 class="section-title">
              <el-icon><Brush /></el-icon>
              主题设置
            </h2>
            <p class="section-desc">个性化系统外观与视觉风格</p>
            </div>
          
          <el-card class="settings-card">
            <div class="theme-showcase">
              <div class="theme-preview" :style="previewStyle">
                <div class="preview-header">
                  <div class="preview-logo">
                    <div class="preview-logo-icon"></div>
                    <div class="preview-logo-text"></div>
                </div>
                  <div class="preview-controls">
                    <div class="preview-control"></div>
                    <div class="preview-control"></div>
                    <div class="preview-control"></div>
              </div>
                </div>
                <div class="preview-body">
                  <div class="preview-sidebar"></div>
                  <div class="preview-content">
                    <div class="preview-card"></div>
                    <div class="preview-table">
                      <div class="preview-row" v-for="i in 3" :key="i"></div>
                </div>
                  </div>
                </div>
              </div>
              </div>
              
            <div class="settings-form-header">
              <span class="form-header-title">外观模式</span>
              <div class="form-header-line"></div>
            </div>
            
            <div class="theme-mode-selection">
              <div 
                v-for="mode in modes" 
                :key="mode.value"
                class="mode-item"
                :class="{ active: themeSettings.mode === mode.value }"
                @click="themeSettings.mode = mode.value"
              >
                <div class="mode-icon">
                  <el-icon><component :is="mode.icon" /></el-icon>
                </div>
                <div class="mode-name">{{ mode.label }}</div>
                <div class="mode-check" v-if="themeSettings.mode === mode.value">
                  <el-icon><Check /></el-icon>
              </div>
            </div>
          </div>
          
            <div class="settings-form-header" style="margin-top: 24px;">
              <span class="form-header-title">预设主题</span>
              <div class="form-header-line"></div>
            </div>
            
            <div class="theme-preset-selection">
              <div
                v-for="preset in themePresets"
                :key="preset.name"
                class="preset-item"
                @click="applyThemePreset(preset)"
              >
                <div class="preset-preview">
                  <div class="preset-colors">
                    <div class="preset-primary" :style="{ backgroundColor: preset.primaryColor }"></div>
                    <div class="preset-nav" :style="{ backgroundColor: preset.navBackground }"></div>
                    <div class="preset-content" :style="{ backgroundColor: preset.contentBackground }"></div>
                  </div>
                  <div class="preset-info">
                    <div class="preset-name">{{ preset.name }}</div>
                    <div class="preset-desc">圆角: {{ preset.borderRadius }}px · 阴影: {{ preset.shadowLevel }}</div>
                  </div>
                </div>
              </div>
            </div>

            <div class="settings-form-header" style="margin-top: 24px;">
              <span class="form-header-title">主题色彩</span>
              <div class="form-header-line"></div>
            </div>
          
          <div class="theme-color-selection">
              <div
                v-for="color in themeColors"
                :key="color.value"
                class="color-item"
                :class="{ active: themeSettings.primaryColor === color.value }"
                @click="themeSettings.primaryColor = color.value"
              >
                <div class="color-preview" :style="{ backgroundColor: color.value }"></div>
                <div class="color-name">{{ color.label }}</div>
                <div class="color-check" v-if="themeSettings.primaryColor === color.value">
                  <el-icon><Check /></el-icon>
              </div>
            </div>
          </div>
          
            <div class="settings-form-header" style="margin-top: 24px;">
              <span class="form-header-title">高级定制</span>
              <div class="form-header-line"></div>
            </div>
          
            <el-form :model="themeSettings" label-position="top" class="settings-form">
              <el-row :gutter="20">
                <el-col :xs="24" :sm="12">
            <el-form-item label="导航栏背景色">
                    <el-color-picker 
                      v-model="themeSettings.navBackground" 
                      show-alpha 
                      class="color-picker-block"
                    />
            </el-form-item>
                </el-col>
            
                <el-col :xs="24" :sm="12">
            <el-form-item label="内容区背景色">
                    <el-color-picker 
                      v-model="themeSettings.contentBackground" 
                      show-alpha 
                      class="color-picker-block"
                    />
            </el-form-item>
                </el-col>
            
                <el-col :xs="24" :sm="12">
            <el-form-item label="圆角大小">
                    <div class="slider-with-value">
                      <el-slider 
                        v-model="themeSettings.borderRadius" 
                        :min="0" 
                        :max="20" 
                        class="flex-slider"
                      />
                      <div class="slider-value">{{ themeSettings.borderRadius }}px</div>
                    </div>
            </el-form-item>
                </el-col>
            
                <el-col :xs="24" :sm="12">
            <el-form-item label="阴影效果">
                    <el-select v-model="themeSettings.shadowLevel" class="full-width-input">
                <el-option label="无阴影" value="none" />
                <el-option label="轻微" value="light" />
                <el-option label="中等" value="medium" />
                <el-option label="强烈" value="strong" />
              </el-select>
            </el-form-item>
                </el-col>
              </el-row>
              
              <div class="form-actions">
                <el-button type="primary" @click="saveThemeSettings">
                  <el-icon><Check /></el-icon>
                  应用主题
                </el-button>
                <el-button @click="resetThemeSettings">
                  <el-icon><RefreshRight /></el-icon>
                  恢复默认
                </el-button>
              </div>
          </el-form>
          </el-card>
        </div>
        
        <!-- 通知设置 -->
        <div v-show="activeTab === 'notifications'" class="settings-section">
          <div class="section-header">
            <h2 class="section-title">
              <el-icon><Bell /></el-icon>
              通知设置
            </h2>
            <p class="section-desc">管理消息提醒与订阅偏好</p>
            </div>
          
          <el-card class="settings-card">
            <div class="settings-form-header">
              <span class="form-header-title">系统消息</span>
              <div class="form-header-line"></div>
            </div>
            
            <div class="notification-options">
              <div class="notification-item">
                <div class="notification-info">
                  <div class="notification-title">桌面通知</div>
                  <div class="notification-desc">接收系统重要通知的桌面提醒</div>
                </div>
                <el-switch
                  v-model="notificationSettings.desktopNotification"
                  inline-prompt
                  active-text="开"
                  inactive-text="关"
                  class="custom-switch"
                />
              </div>
              
              <div class="notification-item">
                <div class="notification-info">
                  <div class="notification-title">消息声音</div>
                  <div class="notification-desc">收到通知时播放提示音效</div>
                </div>
                <el-switch
                  v-model="notificationSettings.soundNotification"
                  inline-prompt
                  active-text="开"
                  inactive-text="关"
                  class="custom-switch"
                />
              </div>
            </div>
            
            <div class="settings-form-header" style="margin-top: 24px;">
              <span class="form-header-title">订单通知</span>
              <div class="form-header-line"></div>
            </div>
            
            <div class="notification-options">
              <div class="notification-item">
                <div class="notification-info">
                  <div class="notification-title">新订单提醒</div>
                  <div class="notification-desc">在收到新订单时立即通知您</div>
                </div>
                <el-switch
                  v-model="notificationSettings.newOrderNotification"
                  inline-prompt
                  active-text="开"
                  inactive-text="关"
                  class="custom-switch"
                />
              </div>
              
              <div class="notification-item">
                <div class="notification-info">
                  <div class="notification-title">订单状态变更</div>
                  <div class="notification-desc">订单状态发生变化时通知您</div>
                </div>
                <el-switch
                  v-model="notificationSettings.orderStatusNotification"
                  inline-prompt
                  active-text="开"
                  inactive-text="关"
                  class="custom-switch"
                />
              </div>
            </div>
            
            <div class="settings-form-header" style="margin-top: 24px;">
              <span class="form-header-title">邮件订阅</span>
              <div class="form-header-line"></div>
            </div>
            
            <div class="notification-options">
              <div class="notification-item">
                <div class="notification-info">
                  <div class="notification-title">日报</div>
                  <div class="notification-desc">每日接收运营数据摘要</div>
                </div>
                <el-switch
                  v-model="notificationSettings.dailyReport"
                  inline-prompt
                  active-text="开"
                  inactive-text="关"
                  class="custom-switch"
                />
              </div>
              
              <div class="notification-item">
                <div class="notification-info">
                  <div class="notification-title">周报</div>
                  <div class="notification-desc">每周接收运营数据统计与分析</div>
                </div>
                <el-switch
                  v-model="notificationSettings.weeklyReport"
                  inline-prompt
                  active-text="开"
                  inactive-text="关"
                  class="custom-switch"
                />
              </div>
              
              <div class="notification-item">
                <div class="notification-info">
                  <div class="notification-title">月报</div>
                  <div class="notification-desc">每月接收详细的业务报表</div>
                </div>
                <el-switch
                  v-model="notificationSettings.monthlyReport"
                  inline-prompt
                  active-text="开"
                  inactive-text="关"
                  class="custom-switch"
                />
              </div>
            </div>
            
            <div class="form-actions">
              <el-button type="primary" @click="saveNotificationSettings">
                <el-icon><Check /></el-icon>
                保存设置
              </el-button>
              <el-button @click="resetNotificationSettings">
                <el-icon><RefreshRight /></el-icon>
                恢复默认
              </el-button>
            </div>
          </el-card>
        </div>
        
        <!-- 关于系统 -->
        <div v-show="activeTab === 'about'" class="settings-section">
          <div class="section-header">
            <h2 class="section-title">
              <el-icon><InfoFilled /></el-icon>
              关于系统
            </h2>
            <p class="section-desc">查看系统信息与特性介绍</p>
            </div>
          
          <el-card class="settings-card about-card">
            <div class="about-header">
            <div class="system-logo">
              <img src="@/imgs/logo/logo.png" alt="智慧食堂管理系统" />
              </div>
              <div class="system-info">
                <h2 class="system-name">桂林电子科技大学花江校区智慧食堂管理系统</h2>
                <div class="system-version">版本: v1.0.0</div>
              </div>
            </div>
            
            <div class="about-section">
              <div class="section-label">系统详情</div>
              <el-descriptions border :column="1" class="details-table">
              <el-descriptions-item label="系统版本">1.0.0</el-descriptions-item>
              <el-descriptions-item label="开发团队">桂林电子科技大学花江校区研发团队</el-descriptions-item>
              <el-descriptions-item label="发布日期">2024-05-10</el-descriptions-item>
              <el-descriptions-item label="技术支持">support@campuscanteen.cn</el-descriptions-item>
              <el-descriptions-item label="许可证">商业授权</el-descriptions-item>
            </el-descriptions>
            </div>
            
            <div class="about-section">
              <div class="section-label">系统特点</div>
              <div class="features-grid">
                <div class="feature-item" v-for="(feature, index) in systemFeatures" :key="index">
                  <div class="feature-icon">
                    <el-icon><component :is="feature.icon" /></el-icon>
            </div>
                  <div class="feature-content">
                    <div class="feature-title">{{ feature.title }}</div>
                    <div class="feature-desc">{{ feature.description }}</div>
          </div>
                </div>
              </div>
            </div>
    </el-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, provide, computed, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Setting, 
  User, 
  Brush, 
  Bell, 
  InfoFilled, 
  Upload,
  Check,
  Edit,
  RefreshRight,
  Message,
  Phone,
  ArrowRight,
  Monitor,
  Histogram,
  Connection,
  Promotion,
  ChatLineRound,
  SetUp,
  Menu,
  TrendCharts,
  DataLine,
  Sunny,
  Moon,
  MagicStick
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import useSettingsStore from '@/stores/settings.js'
import { userSettingsAPI } from '@/api/settings'

const props = defineProps({
  tab: {
    type: String,
    default: 'basic'
  }
})

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const settingsStore = useSettingsStore()

// 设置当前活动的标签页
const activeTab = ref(props.tab)
// 加载状态
const loading = ref(false)
// 头像上传输入框引用
const avatarInputRef = ref(null)

// 定义标签选项
const tabs = [
  { 
    name: 'basic', 
    icon: Setting
  },
  { 
    name: 'profile', 
    icon: User
  },
  { 
    name: 'theme', 
    icon: Brush
  },
  { 
    name: 'notifications', 
    icon: Bell
  },
  { 
    name: 'about', 
    icon: InfoFilled
  }
]

// 外观模式选项
const modes = [
  { label: '浅色模式', value: 'light', icon: Sunny },
  { label: '深色模式', value: 'dark', icon: Moon },
  { label: '跟随系统', value: 'auto', icon: Monitor }
]

// 系统特点数据
const systemFeatures = [
  { 
    title: '集成化管理', 
    description: '一体化管理校园食堂各项业务',
    icon: Menu
  },
  { 
    title: '智能排队', 
    description: '优化用餐流程，提高效率',
    icon: Connection
  },
  { 
    title: '库存管理', 
    description: '精确掌控食材库存，减少浪费',
    icon: SetUp
  },
  { 
    title: '多端同步', 
    description: '支持PC端、移动端多平台使用',
    icon: Promotion
  }
]

// 监听URL参数变化
watch(() => route.query.tab, (newTab) => {
  if (newTab && tabs.some(tab => tab.name === newTab)) {
    activeTab.value = newTab
  }
})

// 从URL参数中提取标签页
onMounted(() => {
  const queryTab = route.query.tab
  if (queryTab && tabs.some(tab => tab.name === queryTab.toString())) {
    activeTab.value = queryTab.toString()
  }
  
  // 加载设置数据
  loadAllSettings()
  
  // 添加主题变更事件监听
  window.addEventListener('theme-settings-changed', handleThemeChange)
  
  console.log('组件已挂载，主题设置页面已初始化')
})

// 组件卸载时清理
onUnmounted(() => {
  // 移除事件监听器
  window.removeEventListener('theme-settings-changed', handleThemeChange)
  
  // 清理可能的DOM引用
  avatarInputRef.value = null
  
  console.log('组件已卸载，事件监听器已清理')
})

// 处理主题变更事件
const handleThemeChange = (event) => {
  console.log('接收到主题变更事件:', event.detail)
  // 这里可以添加其他需要的逻辑
}

// 切换标签页
const switchTab = (tabName) => {
  activeTab.value = tabName
  router.push({ 
    path: route.path, 
    query: { ...route.query, tab: tabName } 
  })
}

// 加载所有设置数据
const loadAllSettings = () => {
  loading.value = true
  try {
    console.log('开始加载设置数据...')
    
    // 从 Pinia store 加载设置
    if (settingsStore.basicSettings) {
      Object.assign(basicSettings, settingsStore.basicSettings)
      console.log('已加载基本设置:', JSON.stringify(basicSettings))
    }
    
    if (settingsStore.themeSettings) {
      Object.assign(themeSettings, settingsStore.themeSettings)
      console.log('已加载主题设置:', JSON.stringify(themeSettings))
    }
    
    if (settingsStore.notificationSettings) {
      Object.assign(notificationSettings, settingsStore.notificationSettings)
      console.log('已加载通知设置')
    }
    
    // 应用所有设置 - 调用 store 的方法而不是本地方法
    console.log('正在应用所有设置...')
    settingsStore.applyAllSettings()
    
    // 单独应用基本设置（确保完整性）
    applyBasicSettings()
    console.log('所有设置已应用')
    
    // 初始化个人信息
    initializeProfile()
  } catch (error) {
    console.error('加载设置失败:', error)
    ElMessage.error('加载设置失败，将使用默认设置')
    // 使用默认设置
    applyDefaultSettings()
  } finally {
    loading.value = false
  }
}

// 应用默认设置
const applyDefaultSettings = () => {
  // 重置并应用所有设置
  settingsStore.resetAllSettings()
}

// 初始化个人信息
const initializeProfile = async () => {
  try {
    // 首先尝试从后端获取最新的用户信息
    const response = await userSettingsAPI.getProfile()
    if (response.code === 200) {
      const userInfo = response.data
      console.log('🔍 [DEBUG] API返回的用户信息:', userInfo)
      console.log('🔍 [DEBUG] realName字段值:', userInfo.realName)
      console.log('🔍 [DEBUG] nickname字段值:', userInfo.nickname)
      console.log('🔍 [DEBUG] username字段值:', userInfo.username)
      
      // 如果realName为空或等于username，说明是老用户或注册时没有正确保存真实姓名
      if (!userInfo.realName || userInfo.realName === userInfo.username) {
        console.log('⚠️ [WARNING] realName字段为空或等于username，请用户手动填写真实姓名')
        // 显示提示信息
        ElMessage.warning({
          message: '检测到您的真实姓名信息缺失，请在下方表单中填写您的真实姓名并保存',
          duration: 5000
        })
      }
      
      profileSettings.name = userInfo.realName || '管理员'
      profileSettings.nickname = userInfo.nickname || ''
      profileSettings.phone = userInfo.phone || ''
      profileSettings.email = userInfo.email || ''
      profileSettings.avatar = userInfo.avatar || ''
      
      // 更新本地store
      userStore.setUserInfo({
        ...userStore.userInfo,
        ...userInfo,
        name: profileSettings.name
      })
    } else {
      // 如果API调用失败，使用本地store数据
      fallbackToLocalData()
    }
  } catch (error) {
    console.error('获取个人信息失败:', error)
    // 使用本地store数据作为后备
    fallbackToLocalData()
  }
}

// 使用本地数据作为后备
const fallbackToLocalData = () => {
  if (userStore.userInfo) {
    profileSettings.name = userStore.userInfo.realName || '管理员'
    profileSettings.nickname = userStore.userInfo.nickname || ''
    profileSettings.phone = userStore.userInfo.phone || ''
    profileSettings.email = userStore.userInfo.email || ''
    profileSettings.avatar = userStore.userInfo.avatar || ''
  }
}

// 基本设置
const basicSettings = reactive({
  defaultPage: '/admin/home',
  collapseSidebar: false,
  tableDensity: 'default',
  enableTransition: true,
  transitionType: 'fade'
})

// 个人信息设置
const profileSettings = reactive({
  name: '',
  nickname: '',
  phone: '',
  email: '',
  avatar: '',
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 主题设置
const themeSettings = reactive({
  mode: 'light',
  primaryColor: '#FF9E2C',
  navBackground: '#304156',
  contentBackground: '#f5f7fa',
  borderRadius: 4,
  shadowLevel: 'medium'
})

// 主题颜色选项
const themeColors = [
  { label: '温暖橙', value: '#FF9E2C' },
  { label: '天空蓝', value: '#409EFF' },
  { label: '清新绿', value: '#67C23A' },
  { label: '浪漫紫', value: '#9966CC' },
  { label: '活力红', value: '#F56C6C' },
  { label: '沉稳蓝', value: '#304156' },
  { label: '柠檬黄', value: '#F1C40F' },
  { label: '珊瑚粉', value: '#FF6B9D' },
  { label: '薄荷绿', value: '#26D0CE' },
  { label: '深邃紫', value: '#6C5CE7' },
  { label: '日落橙', value: '#FD79A8' },
  { label: '经典黑', value: '#2D3436' }
]

// 预设主题方案
const themePresets = [
  {
    name: '默认主题',
    primaryColor: '#FF9E2C',
    navBackground: '#304156',
    contentBackground: '#f5f7fa',
    borderRadius: 4,
    shadowLevel: 'medium'
  },
  {
    name: '现代简约',
    primaryColor: '#409EFF',
    navBackground: '#2C3E50',
    contentBackground: '#FAFBFC',
    borderRadius: 8,
    shadowLevel: 'light'
  },
  {
    name: '活力青春',
    primaryColor: '#F56C6C',
    navBackground: '#34495E',
    contentBackground: '#F8F9FA',
    borderRadius: 12,
    shadowLevel: 'strong'
  },
  {
    name: '优雅紫罗兰',
    primaryColor: '#9966CC',
    navBackground: '#2F3349',
    contentBackground: '#F7F6FB',
    borderRadius: 6,
    shadowLevel: 'medium'
  }
]

// 通知设置
const notificationSettings = reactive({
  desktopNotification: true,
  soundNotification: true,
  newOrderNotification: true,
  orderStatusNotification: true,
  dailyReport: false,
  weeklyReport: true,
  monthlyReport: true
})

// 主题预览样式
const previewStyle = computed(() => {
  return {
    '--primary-color': themeSettings.primaryColor,
    '--nav-background': themeSettings.navBackground,
    '--content-background': themeSettings.contentBackground,
    '--border-radius': `${themeSettings.borderRadius}px`,
    '--shadow': getShadowStyle(themeSettings.shadowLevel),
    'background-color': themeSettings.mode === 'dark' ? '#121212' : '#f5f7fa'
  }
})

// 监听主题设置变化，实现实时预览
watch(themeSettings, (newSettings) => {
  // 实时应用主题设置，提供即时预览效果
  // 使用 setThemeSettings 确保触发事件通知其他组件
  settingsStore.setThemeSettings(newSettings)
  console.log('Settings.vue: 主题设置已更新', newSettings)
}, { deep: true })

// 监听基本设置变化，实现实时预览
watch(basicSettings, (newSettings) => {
  console.log('Basic settings changed:', newSettings)
  
  // 语言切换功能已移除，系统固定使用中文
  
  // 实时应用表格密度
  if (newSettings.tableDensity) {
    document.body.setAttribute('data-el-table-size', newSettings.tableDensity)
    
    // 应用表格密度CSS类
    const densityClasses = ['table-density-default', 'table-density-medium', 'table-density-small']
    densityClasses.forEach(cls => document.body.classList.remove(cls))
    document.body.classList.add(`table-density-${newSettings.tableDensity}`)
  }
  
  // 实时应用页面过渡动画
  if (typeof window.__VUE_APP_PAGE_TRANSITION === 'function') {
    const transitionType = newSettings.enableTransition 
      ? (newSettings.transitionType || 'fade') 
      : 'none'
    window.__VUE_APP_PAGE_TRANSITION(transitionType)
  }
  
  // 触发侧边栏变化事件
  if (newSettings.collapseSidebar !== undefined) {
    window.dispatchEvent(new CustomEvent('sidebar-collapse-change', { 
      detail: { collapsed: newSettings.collapseSidebar } 
    }))
  }
}, { deep: true })

// 获取阴影样式
const getShadowStyle = (level) => {
  switch (level) {
    case 'none': return 'none';
    case 'light': return '0 2px 8px rgba(0, 0, 0, 0.05)';
    case 'medium': return '0 4px 16px rgba(0, 0, 0, 0.1)';
    case 'strong': return '0 8px 24px rgba(0, 0, 0, 0.15)';
    default: return '0 4px 16px rgba(0, 0, 0, 0.1)';
  }
}

// 颜色处理工具函数
const hexToRgb = (hex) => {
  hex = hex.replace('#', '');
  if (hex.length === 3) {
    hex = hex.split('').map(h => h + h).join('');
  }
  const r = parseInt(hex.substring(0, 2), 16);
  const g = parseInt(hex.substring(2, 4), 16);
  const b = parseInt(hex.substring(4, 6), 16);
  return `${r}, ${g}, ${b}`;
}

const lightenColor = (color, percent) => {
  const num = parseInt(color.replace('#', ''), 16),
    amt = Math.round(2.55 * percent),
    R = (num >> 16) + amt,
    G = (num >> 8 & 0x00FF) + amt,
    B = (num & 0x0000FF) + amt;
  return '#' + (0x1000000 + (R < 255 ? R < 1 ? 0 : R : 255) * 0x10000 +
    (G < 255 ? G < 1 ? 0 : G : 255) * 0x100 +
    (B < 255 ? B < 1 ? 0 : B : 255))
    .toString(16)
    .slice(1);
}

const darkenColor = (color, percent) => {
  const num = parseInt(color.replace('#', ''), 16),
    amt = Math.round(2.55 * percent),
    R = (num >> 16) - amt,
    G = (num >> 8 & 0x00FF) - amt,
    B = (num & 0x0000FF) - amt;
  return '#' + (0x1000000 + (R > 0 ? R : 0) * 0x10000 +
    (G > 0 ? G : 0) * 0x100 +
    (B > 0 ? B : 0))
    .toString(16)
    .slice(1);
}

// 辅助函数：获取页面名称
const getPageName = (path) => {
  const pageNames = {
    '/admin/home': '首页',
    '/admin/dashboard': '数据看板',
    '/admin/menus': '菜单管理',
    '/admin/orders': '订单管理',
    '/admin/dishes': '菜品管理',
    '/admin/restaurants': '餐厅管理',
    '/admin/inventory': '库存管理',
    '/admin/traffic': '数据监控',
    '/admin/staff': '员工管理'
  }
  return pageNames[path] || '首页'
}

// 辅助函数：获取表格密度名称
const getDensityName = (density) => {
  const densityNames = {
    'default': '默认',
    'medium': '中等',
    'small': '紧凑'
  }
  return densityNames[density] || '默认'
}

// 辅助函数：获取标签页名称
const getTabName = (tabName) => {
  const tabNames = {
    'basic': '基本设置',
    'profile': '个人信息',
    'theme': '主题设置',
    'notifications': '通知设置',
    'about': '关于系统'
  }
  return tabNames[tabName] || '基本设置'
}

// 辅助函数：获取标签页描述
const getTabDesc = (tabName) => {
  const tabDescs = {
    'basic': '配置系统的基本行为与界面选项',
    'profile': '管理您的账户信息与登录凭据',
    'theme': '个性化系统外观与视觉风格',
    'notifications': '管理消息提醒与订阅偏好',
    'about': '查看系统信息与特性介绍'
  }
  return tabDescs[tabName] || '配置系统的基本行为与界面选项'
}

// 应用基本设置
const applyBasicSettings = () => {
  console.log('Applying basic settings:', basicSettings)
  
  // 1. 语言切换功能已移除，系统固定使用中文
  
  // 2. 应用页面过渡动画设置
  if (typeof window.__VUE_APP_PAGE_TRANSITION === 'function') {
    const transitionType = basicSettings.enableTransition 
      ? (basicSettings.transitionType || 'fade') 
      : 'none'
    window.__VUE_APP_PAGE_TRANSITION(transitionType)
  }
  
  // 3. 应用表格密度设置到Element Plus的配置
  document.body.setAttribute('data-el-table-size', basicSettings.tableDensity)
  
  // 4. 应用表格密度CSS类
  const densityClasses = ['table-density-default', 'table-density-medium', 'table-density-small']
  densityClasses.forEach(cls => document.body.classList.remove(cls))
  document.body.classList.add(`table-density-${basicSettings.tableDensity}`)
  
  // 5. 应用页面过渡动画类型
  const transitionType = basicSettings.enableTransition 
    ? (basicSettings.transitionType || 'fade') 
    : 'none'
  document.body.setAttribute('data-page-transition', transitionType)
  
  // 6. 存储默认页面设置到全局
  if (basicSettings.defaultPage) {
    window.__DEFAULT_PAGE = basicSettings.defaultPage
    console.log('Default page set to:', basicSettings.defaultPage)
  }
  
  // 7. 应用导航栏收起状态
  window.dispatchEvent(new CustomEvent('sidebar-collapse-change', { 
    detail: { collapsed: basicSettings.collapseSidebar } 
  }))
  
  console.log('Basic settings applied successfully')
  
  // 显示成功提示
  ElMessage.success('基本设置已应用，效果即时生效')
}

// 保存基本设置
const saveBasicSettings = () => {
  loading.value = true
  try {
    // 保存到 Pinia store（Store会自动应用设置）
    settingsStore.setBasicSettings(basicSettings)
    ElMessage.success('基本设置保存成功')
  } catch (error) {
    console.error('保存基本设置失败:', error)
    ElMessage.error('保存基本设置失败')
  } finally {
    loading.value = false
  }
}

// 重置基本设置
const resetBasicSettings = () => {
  ElMessageBox.confirm('确定要重置所有基本设置吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    loading.value = true
    try {
      // 使用默认值
      Object.assign(basicSettings, {
        defaultPage: '/admin/home',
        collapseSidebar: false,
        tableDensity: 'default',
        enableTransition: true,
        transitionType: 'fade'
      })
      
      // 保存到 Pinia store（Store会自动应用设置）
      settingsStore.setBasicSettings(basicSettings)
      ElMessage.success('基本设置已重置')
    } catch (error) {
      console.error('重置设置失败:', error)
      ElMessage.error('重置设置失败')
    } finally {
      loading.value = false
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 重置所有设置
const resetAllSettings = () => {
  ElMessageBox.confirm('确定要重置所有设置吗？这将恢复默认值', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    loading.value = true
    try {
      // 使用Pinia store的重置方法
      settingsStore.resetAllSettings()
      
      // 重新加载设置
      loadAllSettings()
      
      ElMessage.success('所有设置已重置')
    } catch (error) {
      console.error('重置所有设置失败:', error)
      ElMessage.error('重置所有设置失败')
    } finally {
      loading.value = false
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 保存个人信息
const saveProfileSettings = async () => {
  // 验证新密码
  const hasPasswordChange = profileSettings.newPassword && profileSettings.newPassword.trim() !== ''
  
  if (hasPasswordChange) {
    if (!profileSettings.currentPassword) {
      return ElMessage.error('请输入当前密码')
    }
    
    if (profileSettings.newPassword !== profileSettings.confirmPassword) {
      return ElMessage.error('两次输入的新密码不一致')
    }
    
    if (profileSettings.newPassword.length < 6) {
      return ElMessage.error('新密码长度不能少于6位')
    }
  }
  
  loading.value = true
  
  try {
    // 分别处理个人信息更新和密码修改
    const promises = []
    
    // 1. 更新个人信息（如果有变化）
    const profileData = {
      nickname: profileSettings.nickname,
      realName: profileSettings.name,
      phone: profileSettings.phone,
      email: profileSettings.email
    }
    
    // 检查是否有信息变更
    const hasProfileChange = 
      profileSettings.name !== (userStore.userInfo?.realName || '') ||
      profileSettings.nickname !== (userStore.userInfo?.nickname || '') ||
      profileSettings.phone !== (userStore.userInfo?.phone || '') ||
      profileSettings.email !== (userStore.userInfo?.email || '')
    
    if (hasProfileChange) {
      promises.push(
        userSettingsAPI.updateProfile(profileData).then(response => {
          if (response.code !== 200) {
            throw new Error(response.message || '更新个人信息失败')
          }
          return { type: 'profile', success: true }
        })
      )
    }
    
    // 2. 修改密码（如果需要）
    if (hasPasswordChange) {
      const passwordData = {
        currentPassword: profileSettings.currentPassword,
        newPassword: profileSettings.newPassword,
        confirmPassword: profileSettings.confirmPassword
      }
      
      promises.push(
        userSettingsAPI.changePassword(passwordData).then(response => {
          if (response.code !== 200) {
            throw new Error(response.message || '密码修改失败')
          }
          return { type: 'password', success: true }
        })
      )
    }
    
    // 等待所有操作完成
    if (promises.length > 0) {
      const results = await Promise.all(promises)
      
      // 检查结果
      const profileResult = results.find(r => r.type === 'profile')
      const passwordResult = results.find(r => r.type === 'password')
      
      // 更新本地用户信息
      if (profileResult && profileResult.success) {
        const updatedUserInfo = {
          ...userStore.userInfo,
          realName: profileSettings.name,
          nickname: profileSettings.nickname,
          phone: profileSettings.phone,
          email: profileSettings.email
        }
        userStore.setUserInfo(updatedUserInfo)
      }
      
      // 成功消息
      const messages = []
      if (profileResult) messages.push('个人信息')
      if (passwordResult) messages.push('密码')
      
      ElMessage.success(`${messages.join('、')}更新成功`)
      
      // 清空密码字段
      if (passwordResult) {
        profileSettings.currentPassword = ''
        profileSettings.newPassword = ''
        profileSettings.confirmPassword = ''
      }
    } else {
      ElMessage.info('没有检测到信息变更')
    }
    
  } catch (error) {
    console.error('保存个人信息失败:', error)
    ElMessage.error('保存失败: ' + (error.message || '网络错误'))
  } finally {
    loading.value = false
  }
}

// 重置个人信息表单
const resetProfileSettings = () => {
  // 重新从store加载信息
  if (userStore.userInfo) {
    profileSettings.name = userStore.userInfo.realName || '管理员'
    profileSettings.nickname = userStore.userInfo.nickname || ''
    profileSettings.phone = userStore.userInfo.phone || ''
    profileSettings.email = userStore.userInfo.email || ''
    profileSettings.avatar = userStore.userInfo.avatar || ''
  }
  
  // 清空密码字段
  profileSettings.currentPassword = ''
  profileSettings.newPassword = ''
  profileSettings.confirmPassword = ''
}

// 应用主题设置
const applyThemeSettings = () => {
  // 设置CSS变量
  document.documentElement.style.setProperty('--primary-color', themeSettings.primaryColor)
  document.documentElement.style.setProperty('--primary-light', lightenColor(themeSettings.primaryColor, 20))
  document.documentElement.style.setProperty('--primary-dark', darkenColor(themeSettings.primaryColor, 20))
  document.documentElement.style.setProperty('--nav-background', themeSettings.navBackground)
  document.documentElement.style.setProperty('--content-background', themeSettings.contentBackground)
  document.documentElement.style.setProperty('--border-radius', `${themeSettings.borderRadius}px`)
  
  // 设置hover状态颜色 - 基于主色半透明
  const menuHoverColor = `rgba(${hexToRgb(themeSettings.primaryColor)}, 0.2)`;
  document.documentElement.style.setProperty('--hover-color', menuHoverColor);
  
  // 设置阴影效果
  let shadowValue = '0 2px 12px 0 rgba(0, 0, 0, 0.1)' // 默认值
  switch (themeSettings.shadowLevel) {
    case 'none':
      shadowValue = 'none'
      break
    case 'light':
      shadowValue = '0 2px 8px 0 rgba(0, 0, 0, 0.05)'
      break
    case 'medium':
      shadowValue = '0 4px 16px 0 rgba(0, 0, 0, 0.1)'
      break
    case 'strong':
      shadowValue = '0 8px 24px 0 rgba(0, 0, 0, 0.15)'
      break
  }
  document.documentElement.style.setProperty('--box-shadow', shadowValue)
  
  // 应用深色/浅色模式
  if (themeSettings.mode === 'dark') {
    // 深色模式
    document.documentElement.classList.add('dark-mode')
    document.documentElement.classList.remove('light-mode')
  } else if (themeSettings.mode === 'light') {
    // 浅色模式
    document.documentElement.classList.add('light-mode')
    document.documentElement.classList.remove('dark-mode')
  } else if (themeSettings.mode === 'auto') {
    // 自动模式，根据系统偏好设置
    const prefersDarkMode = window.matchMedia('(prefers-color-scheme: dark)').matches
    if (prefersDarkMode) {
      document.documentElement.classList.add('dark-mode')
      document.documentElement.classList.remove('light-mode')
    } else {
      document.documentElement.classList.add('light-mode')
      document.documentElement.classList.remove('dark-mode')
    }
    
    // 监听系统主题变化
    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', e => {
      if (themeSettings.mode === 'auto') {
        if (e.matches) {
          document.documentElement.classList.add('dark-mode')
          document.documentElement.classList.remove('light-mode')
        } else {
          document.documentElement.classList.add('light-mode')
          document.documentElement.classList.remove('dark-mode')
        }
      }
    })
  }
  
  // 提供给其他组件使用
  provide('themeSettings', themeSettings)
  
  // 触发自定义事件，通知其他组件主题设置已更改
  window.dispatchEvent(new CustomEvent('theme-settings-changed', { 
    detail: themeSettings 
  }))
  
  console.log('主题设置已应用:', themeSettings)
}

// 保存主题设置
const saveThemeSettings = () => {
  loading.value = true
  try {
    console.log('保存前的主题设置:', JSON.stringify(themeSettings))
    
    // 直接调用 store 的方法应用主题设置
    // store 会处理主题变量的应用和持久化
    settingsStore.setThemeSettings(themeSettings)
    
    // 不再调用本地的 applyThemeSettings 方法
    // applyThemeSettings()
    
    console.log('主题设置已保存到 store')
    ElMessage.success('主题设置应用成功')
  } catch (error) {
    console.error('保存主题设置失败:', error)
    ElMessage.error('保存主题设置失败')
  } finally {
    loading.value = false
  }
}

// 应用预设主题
const applyThemePreset = (preset) => {
  loading.value = true
  try {
    // 只更新颜色和样式相关的设置，保持当前的模式设置
    Object.assign(themeSettings, {
      primaryColor: preset.primaryColor,
      navBackground: preset.navBackground,
      contentBackground: preset.contentBackground,
      borderRadius: preset.borderRadius,
      shadowLevel: preset.shadowLevel
    })
    
    // 保存并应用主题设置
    settingsStore.setThemeSettings(themeSettings)
    ElMessage.success(`已应用 ${preset.name} 主题`)
  } catch (error) {
    console.error('应用预设主题失败:', error)
    ElMessage.error('应用预设主题失败')
  } finally {
    loading.value = false
  }
}

// 重置主题设置
const resetThemeSettings = () => {
  ElMessageBox.confirm('确定要重置主题设置吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    loading.value = true
    try {
      // 使用默认值
      Object.assign(themeSettings, {
        mode: 'light',
        primaryColor: '#FF9E2C',
        navBackground: '#304156',
        contentBackground: '#f5f7fa',
        borderRadius: 4,
        shadowLevel: 'medium'
      })
      
      // 保存到 Pinia store（Store会自动应用设置）
      settingsStore.setThemeSettings(themeSettings)
      ElMessage.success('主题设置已重置')
    } catch (error) {
      console.error('重置主题设置失败:', error)
      ElMessage.error('重置主题设置失败')
    } finally {
      loading.value = false
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 应用通知设置
const applyNotificationSettings = () => {
  // 桌面通知权限
  if (notificationSettings.desktopNotification && 'Notification' in window) {
    if (Notification.permission !== 'granted' && Notification.permission !== 'denied') {
      Notification.requestPermission()
    }
  }
  
  // 将设置提供给其他组件使用
  provide('notificationSettings', notificationSettings)
  
  // 触发自定义事件，通知其他组件通知设置已更改
  window.dispatchEvent(new CustomEvent('notification-settings-changed', { 
    detail: notificationSettings 
  }))
}

// 保存通知设置
const saveNotificationSettings = () => {
  loading.value = true
  try {
    // 保存到 Pinia store（Store会自动应用设置）
    settingsStore.setNotificationSettings(notificationSettings)
    ElMessage.success('通知设置保存成功')
  } catch (error) {
    console.error('保存通知设置失败:', error)
    ElMessage.error('保存通知设置失败')
  } finally {
    loading.value = false
  }
}

// 重置通知设置
const resetNotificationSettings = () => {
  ElMessageBox.confirm('确定要重置通知设置吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    loading.value = true
    try {
      // 使用默认值
      Object.assign(notificationSettings, {
        desktopNotification: true,
        soundNotification: true,
        newOrderNotification: true,
        orderStatusNotification: true,
        dailyReport: false,
        weeklyReport: true,
        monthlyReport: true
      })
      
      // 保存到 Pinia store（Store会自动应用设置）
      settingsStore.setNotificationSettings(notificationSettings)
      ElMessage.success('通知设置已重置')
    } catch (error) {
      console.error('重置通知设置失败:', error)
      ElMessage.error('重置通知设置失败')
    } finally {
      loading.value = false
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 触发文件上传
const triggerFileUpload = () => {
  if (avatarInputRef.value) {
    avatarInputRef.value.click()
  }
}

// 处理头像上传
const handleAvatarUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  // 验证文件类型和大小
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isImage) {
    return ElMessage.error('上传头像图片只能是图片格式!')
  }
  if (!isLt2M) {
    return ElMessage.error('上传头像图片大小不能超过 2MB!')
  }
  
  // 先显示本地预览
  const reader = new FileReader()
  reader.onload = (e) => {
    profileSettings.avatar = e.target.result
  }
  reader.readAsDataURL(file)
  
  // 开始上传
  uploadAvatar(file)
}

// 上传头像
const uploadAvatar = async (file) => {
  // 检查组件是否已卸载
  if (!avatarInputRef.value) {
    console.warn('组件已卸载，取消头像上传')
    return
  }
  
  loading.value = true
  let uploadProgress = 0
  
  try {
    // 显示上传进度
    const progressMessage = ElMessage({
      message: '正在上传头像...',
      type: 'info',
      duration: 0,
      showClose: false
    })
    
    const response = await userSettingsAPI.uploadAvatar(file, (progressEvent) => {
      // 检查组件是否已卸载
      if (!avatarInputRef.value) {
        console.warn('组件已卸载，停止上传进度更新')
        return
      }
      uploadProgress = Math.round((progressEvent.loaded * 100) / progressEvent.total)
      progressMessage.message = `正在上传头像... ${uploadProgress}%`
    })
    
    // 关闭进度消息
    progressMessage.close()
    
    // 检查组件是否已卸载
    if (!avatarInputRef.value) {
      console.warn('组件已卸载，取消头像上传结果处理')
      return
    }
    
    if (response.code === 200) {
      // 更新头像URL
      profileSettings.avatar = response.data.url
      
      // 更新用户store中的头像
      if (userStore.userInfo) {
        userStore.setUserInfo({
          ...userStore.userInfo,
          avatar: response.data.url
        })
      }
      
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(response.message || '头像上传失败')
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    // 检查组件是否已卸载
    if (avatarInputRef.value) {
      ElMessage.error('头像上传失败: ' + (error.message || '网络错误'))
    }
  } finally {
    // 检查组件是否已卸载再更新loading状态
    if (avatarInputRef.value) {
      loading.value = false
    }
  }
}


</script>

<style scoped>
/* 布局 */
.settings-container {
  padding: 20px;
  background-color: var(--light-bg);
}

.settings-grid {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 20px;
  max-width: 1280px;
  margin: 0 auto;
}

/* 侧边栏样式 */
.settings-sidebar {
  position: sticky;
  top: 100px;
  align-self: start;
}

.sidebar-content {
  background-color: #fff;
  border-radius: var(--border-radius);
  box-shadow: var(--card-shadow);
  overflow: hidden;
}

.sidebar-tab {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

.sidebar-tab:last-child {
  border-bottom: none;
}

.sidebar-tab:hover {
  background-color: var(--hover-color);
}

.sidebar-tab.active {
  background-color: var(--hover-color);
  border-left: 3px solid var(--primary-color);
}

.sidebar-tab.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background-color: var(--primary-color);
}

.tab-icon {
  font-size: 22px;
  margin-right: 16px;
  color: var(--primary-color);
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.tab-info {
  flex: 1;
}

.tab-name {
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.tab-desc {
  font-size: 12px;
  color: var(--text-muted);
  line-height: 1.4;
}

.tab-arrow {
  color: var(--text-muted);
  font-size: 16px;
  opacity: 0;
  transition: all 0.3s;
  transform: translateX(-10px);
}

.sidebar-tab:hover .tab-arrow,
.sidebar-tab.active .tab-arrow {
  opacity: 1;
  transform: translateX(0);
}

/* 主内容区域 */
.settings-main {
  min-height: 600px;
}

.settings-section {
  margin-bottom: 40px;
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.section-header {
  margin-bottom: 20px;
}

.section-title {
  font-size: 22px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
}

.section-title i {
  font-size: 24px;
  margin-right: 10px;
  color: var(--primary-color);
}

.section-desc {
  color: var(--text-muted);
  margin: 0;
  font-size: 14px;
}

/* 卡片样式 */
.settings-card {
  border-radius: var(--border-radius);
  box-shadow: var(--card-shadow);
  margin-bottom: 24px;
  overflow: hidden;
  transition: all 0.3s;
}

.settings-card:hover {
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}

/* 表单样式 */
.settings-form-header {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.form-header-title {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 16px;
  margin-right: 16px;
  white-space: nowrap;
}

.form-header-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(to right, var(--border-color), transparent);
}

.settings-form {
  margin-bottom: 24px;
}

.full-width-input {
  width: 100%;
}

.form-actions {
  display: flex;
  justify-content: flex-start;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
  gap: 12px;
}

/* 个人资料样式 */
.profile-layout {
  margin-bottom: 20px;
}

.profile-card {
  height: 100%;
}

.profile-avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 20px;
  text-align: center;
  border-bottom: 1px solid var(--border-color);
}

.avatar-container {
  position: relative;
  margin-bottom: 20px;
}

.avatar-edit {
  position: absolute;
  bottom: 0;
  right: 0;
  background: var(--primary-color);
  color: white;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 3px 8px rgba(0, 0, 0, 0.2);
}

.avatar-edit:hover {
  transform: scale(1.1);
}

.profile-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.profile-nickname {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 4px;
  font-style: italic;
}

.profile-account {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
}

.profile-role {
  font-size: 14px;
  color: var(--primary-color);
  padding: 4px 12px;
  background-color: var(--hover-color);
  border-radius: 20px;
  margin-bottom: 16px;
}

.profile-contact {
  padding: 20px;
}

.contact-item {
  display: flex;
  align-items: center;
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.contact-item i {
  margin-right: 10px;
  color: var(--primary-color);
}

/* 自定义表单控件样式 */
.custom-switch {
  --el-switch-on-color: var(--primary-color);
}

.custom-radio-group {
  --el-radio-button-checked-bg-color: var(--primary-color);
  --el-radio-button-checked-border-color: var(--primary-color);
  --el-radio-button-checked-text-color: white;
}

.color-picker-block {
  display: block;
  width: 100%;
}

.slider-with-value {
  display: flex;
  align-items: center;
  gap: 16px;
}

.flex-slider {
  flex: 1;
}

.slider-value {
  font-size: 14px;
  color: var(--text-secondary);
  width: 40px;
  text-align: right;
}

/* 下拉选项样式 */
.select-option {
  display: flex;
  align-items: center;
}

.option-flag {
  margin-right: 8px;
  font-size: 18px;
}

/* 主题设置样式 */
.theme-showcase {
  margin-bottom: 24px;
  width: 100%;
  height: 200px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f0f2f5;
  border-radius: var(--border-radius);
  overflow: hidden;
}

.theme-preview {
  width: 90%;
  height: 80%;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  background-color: white;
  overflow: hidden;
  transition: all 0.3s ease;
}

.preview-header {
  height: 40px;
  background-color: var(--nav-background);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
}

.preview-logo {
  display: flex;
  align-items: center;
}

.preview-logo-icon {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  background-color: var(--primary-color);
  margin-right: 8px;
}

.preview-logo-text {
  width: 80px;
  height: 12px;
  background-color: rgba(255, 255, 255, 0.7);
  border-radius: 2px;
}

.preview-controls {
  display: flex;
  gap: 8px;
}

.preview-control {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.5);
}

.preview-body {
  height: calc(100% - 40px);
  display: flex;
}

.preview-sidebar {
  width: 25%;
  height: 100%;
  background-color: var(--secondary-color);
  opacity: 0.9;
}

.preview-content {
  width: 75%;
  height: 100%;
  background-color: var(--content-background);
  padding: 16px;
}

.preview-card {
  width: 100%;
  height: 30%;
  background-color: white;
  border-radius: var(--border-radius);
  margin-bottom: 16px;
  box-shadow: var(--shadow);
}

.preview-table {
  width: 100%;
  height: 60%;
  background-color: white;
  border-radius: var(--border-radius);
  padding: 8px;
  box-shadow: var(--shadow);
}

.preview-row {
  width: 100%;
  height: 20px;
  margin-bottom: 8px;
  background-color: var(--light-bg);
  border-radius: 4px;
}

.theme-mode-selection {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.mode-item {
  flex: 1;
  background-color: white;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  padding: 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.mode-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.mode-item.active {
  border-color: var(--primary-color);
  background-color: var(--hover-color);
}

.mode-icon {
  font-size: 28px;
  color: var(--primary-color);
  margin-bottom: 8px;
}

.mode-name {
  font-weight: 500;
  color: var(--text-primary);
}

.mode-check {
  position: absolute;
  top: 8px;
  right: 8px;
  color: var(--primary-color);
}

.theme-color-selection {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 24px;
}

.color-item {
  width: calc(16.66% - 14px);
  background-color: white;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  padding: 16px 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  min-width: 100px;
}

.color-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.color-item.active {
  border-color: var(--primary-color);
  background-color: var(--hover-color);
}

.color-preview {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  margin: 0 auto 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transition: all 0.3s;
  border: 3px solid white;
}

.color-item:hover .color-preview {
  transform: scale(1.1);
}

.color-name {
  font-size: 13px;
  color: var(--text-secondary);
}

.color-check {
  position: absolute;
  top: 8px;
  right: 8px;
  color: var(--primary-color);
}

/* 预设主题样式 */
.theme-preset-selection {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.preset-item {
  background-color: white;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.preset-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.preset-item:active {
  transform: translateY(-2px);
}

.preset-preview {
  display: flex;
  align-items: center;
  gap: 12px;
}

.preset-colors {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.preset-primary, .preset-nav, .preset-content {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 2px solid white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.preset-info {
  flex: 1;
}

.preset-name {
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
  font-size: 14px;
}

.preset-desc {
  font-size: 12px;
  color: var(--text-secondary);
  line-height: 1.4;
}

/* 通知设置样式 */
.notification-options {
  margin-bottom: 24px;
}

.notification-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid var(--border-color);
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-info {
  flex: 1;
}

.notification-title {
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.notification-desc {
  font-size: 13px;
  color: var(--text-muted);
}

/* 关于系统样式 */
.about-card {
  padding: 30px;
}

.about-header {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
}

.system-logo {
  flex-shrink: 0;
  margin-right: 24px;
}

.system-logo img {
  width: 80px;
  height: 80px;
  object-fit: contain;
}

.system-info {
  flex: 1;
}

.system-name {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
}

.system-version {
  display: inline-block;
  font-size: 14px;
  color: var(--primary-color);
  background-color: var(--hover-color);
  padding: 4px 12px;
  border-radius: 20px;
}

.about-section {
  margin-bottom: 30px;
}

.section-label {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
  padding-left: 12px;
  border-left: 3px solid var(--primary-color);
}

.details-table {
  margin-bottom: 30px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  padding: 16px;
  background-color: var(--light-bg);
  border-radius: var(--border-radius);
  transition: all 0.3s;
}

.feature-item:hover {
  background-color: var(--hover-color);
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
}

.feature-icon {
  font-size: 24px;
  color: var(--primary-color);
  margin-right: 16px;
  padding: 8px;
  background-color: rgba(255, 158, 44, 0.1);
  border-radius: 8px;
}

.feature-content {
  flex: 1;
}

.feature-title {
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.feature-desc {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.4;
}

/* Element Plus 组件样式覆盖 */
:deep(.el-input__wrapper),
:deep(.el-textarea__wrapper) {
  box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.1) inset;
  transition: all 0.3s;
}

:deep(.el-input__wrapper:hover),
:deep(.el-textarea__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--primary-color) inset;
}

:deep(.el-input__wrapper.is-focus),
:deep(.el-textarea__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--primary-color) inset !important;
}

:deep(.el-button--primary) {
  background-color: var(--primary-color);
  border-color: var(--primary-color);
  transition: all 0.3s ease;
}

:deep(.el-button--primary:hover),
:deep(.el-button--primary:focus) {
  background-color: var(--primary-dark);
  border-color: var(--primary-dark);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 158, 44, 0.3);
}

:deep(.el-slider__bar) {
  background-color: var(--primary-color);
}

:deep(.el-slider__button) {
  border-color: var(--primary-color);
}

:deep(.el-switch.is-checked .el-switch__core) {
  background-color: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
}

:deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background-color: var(--primary-color);
  border-color: var(--primary-color);
  box-shadow: -1px 0 0 0 var(--primary-color);
}

:deep(.el-select-dropdown__item.selected) {
  color: var(--primary-color);
}

/* 响应式调整 */
@media (max-width: 992px) {
  .settings-grid {
    grid-template-columns: 1fr;
  }
  
  .settings-sidebar {
    position: static;
    margin-bottom: 30px;
  }
  
  .sidebar-content {
    border-radius: var(--border-radius);
  }
  
  .sidebar-tab {
    padding: 12px 16px;
  }
  
  .tab-icon {
    font-size: 18px;
    margin-right: 12px;
  }
}

@media (max-width: 768px) {
  .settings-container {
    padding: 10px;
  }
  
  .theme-mode-selection {
    flex-direction: column;
    gap: 10px;
  }
  
  .color-item {
    width: calc(33.33% - 11px);
    min-width: auto;
  }
  
  .feature-item {
    padding: 12px;
  }
  
  .feature-icon {
    font-size: 20px;
    margin-right: 12px;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .form-actions .el-button {
    width: 100%;
  }
}
</style> 