import { createRouter, createWebHistory } from 'vue-router'
import { isMobile } from '@/utils/device'

const routes = [
  {
    path: '/',
    redirect: '/login',
    meta: { requiresAuth: false, index: 0 }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false, title: '登录', index: 1 }
  },
  {
    path: '/student',
    component: () => import('../views/student/Layout.vue'),
    meta: { requiresAuth: true, role: 'student', title: '学生端', index: 10 },
    children: [
      {
        path: '',
        redirect: 'home'
      },
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('../views/student/DishList/DishList.vue'),
        meta: { title: '首页', keepAlive: true, index: 10 }
      },
      {
        path: 'orders',
        name: 'StudentOrders',
        component: () => import('../views/student/OrderList/OrderList.vue'),
        meta: { title: '订单列表', keepAlive: true, index: 20 }
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('../views/student/UserProfile.vue'),
        meta: { title: '个人中心', index: 30 }
      },
      {
        path: 'transactions',
        name: 'StudentTransactions',
        component: () => import('../views/student/profile-pages/TransactionList.vue'),
        meta: { index: 31 }
      },
      {
        path: 'favorites',
        name: 'StudentFavorites',
        component: () => import('../views/student/profile-pages/FavoriteList.vue'),
        meta: { index: 32 }
      },
      {
        path: 'reviews',
        name: 'StudentReviews',
        component: () => import('../views/student/profile-pages/ReviewList.vue'),
        meta: { index: 33 }
      },
      {
        path: 'feedback-list',
        name: 'StudentFeedbacks',
        component: () => import('../views/student/profile-pages/FeedbackList.vue'),
        meta: { index: 36 }
      },
      {
        path: 'wallet',
        name: 'StudentWallet',
        component: () => import('../views/student/profile-pages/WalletPage.vue'),
        meta: { index: 37 }
      },
      {
        path: 'community',
        name: 'CommunitySquare',
        component: () => import('@/views/student/Community/CommunitySquare.vue'),
        meta: { title: '交流广场', index: 40 }
      },
      {
        path: 'ai-chat',
        name: 'AIChat',
        component: () => import('@/views/student/AIChat/index.vue'),
        meta: { title: 'AI助手', index: 45 }
      },
      {
        path: 'ai-chat-history',
        name: 'AIChatHistory',
        component: () => import('@/views/student/AIChat/ChatHistory.vue'),
        meta: { title: '聊天记录', index: 46 }
      },
      {
        path: 'traffic-monitor',
        name: 'TrafficMonitor',
        component: () => import('@/views/student/components/CanteenTrafficMonitor.vue'),
        meta: { title: '实时客流', index: 47 }
      },
      {
        path: 'dishes/:id',
        name: 'DishDetail',
        component: () => import('../views/student/DishDetail.vue'),
        meta: { index: 16 }
      },
      {
        path: 'order-history',
        name: 'OrderHistory',
        component: () => import('../views/student/OrderHistory.vue'),
        meta: { index: 21 }
      },
      {
        path: 'orders/:id',
        name: 'OrderDetail',
        component: () => import('../views/student/OrderDetail.vue'),
        meta: { index: 22 }
      },
      {
        path: 'cart',
        name: 'StudentCart',
        component: () => import('../views/student/CartPage/index.vue'),
        meta: { index: 25 }
      },
      {
        path: 'points-history',
        name: 'PointsHistory',
        component: () => import('../views/student/profile-pages/PointsHistory.vue'),
        meta: {
          title: '积分记录',
          requiresAuth: true,
          index: 38
        }
      },
      {
        path: 'points-rules',
        component: () => import('../views/student/profile-pages/PointsRules.vue'),
        meta: { index: 39 }
      },
      {
        path: 'points-exchange',
        component: () => import('../views/student/profile-pages/PointsExchange.vue'),
        meta: { index: 40 }
      },
      {
        path: '/student/current-orders/:id',
        name: 'CurrentOrderDetail',
        component: () => import('@/views/student/CurrentOrderDetail.vue'),
        meta: {
          title: '订单详情',
          requiresAuth: true,
          role: 'student',
          index: 23
        }
      },
      {
        path: 'change-password',
        name: 'ChangePassword',
        component: () => import('../views/student/profile-pages/ChangePassword.vue'),
        meta: { index: 41 }
      },
      {
        path: 'bind-phone',
        name: 'BindPhone',
        component: () => import('../views/student/profile-pages/BindPhone.vue'),
        meta: { index: 43 }
      },
      {
        path: 'bind-email',
        name: 'BindEmail',
        component: () => import('../views/student/profile-pages/BindEmail.vue'),
        meta: { title: '绑定邮箱', index: 44 }
      },
      {
        path: 'about-us',
        name: 'AboutUs',
        component: () => import('../views/student/profile-pages/AboutUs.vue'),
        meta: { index: 45 }
      },
      {
        path: 'edit-profile',
        name: 'EditProfile',
        component: () => import('../views/student/profile-pages/EditProfile.vue'),
        meta: { title: '编辑个人信息', index: 46 }
      },
      {
        path: 'submit-feedback',
        name: 'SubmitFeedback',
        component: () => import('../views/student/profile-pages/SubmitFeedback.vue'),
        meta: { title: '提交建议', index: 47 }
      },
      {
        path: 'payment-password',
        name: 'PaymentPasswordSetting',
        component: () => import('../views/student/profile-pages/PaymentPasswordSetting.vue'),
        meta: { title: '支付密码设置', index: 48 }
      },
      {
        path: 'forgot-payment-password',
        name: 'ForgotPaymentPassword',
        component: () => import('../views/student/profile-pages/ForgotPaymentPassword.vue'),
        meta: { title: '忘记支付密码', index: 49 }
      },
      {
        path: 'post/:id',
        name: 'PostDetail',
        component: () => import('@/views/student/Community/PostDetail.vue'),
        meta: { title: '帖子详情', index: 47 }
      },
      
      {
        path: 'create-post',
        name: 'CreatePost',
        component: () => import('@/views/student/Community/CreatePost.vue'),
        meta: { title: '发布帖子', index: 48 }
      },
      
      {
        path: 'edit-post/:id',
        name: 'EditPost',
        component: () => import('@/views/student/Community/EditPost.vue'),
        meta: { title: '编辑帖子', index: 49 }
      },
      
      {
        path: 'community/identity-manager',
        name: 'CommunityIdentityManager',
        component: () => import('@/views/student/community/CommunityIdentityManager.vue'),
        meta: { title: '身份管理', index: 50 }
      },
      
      {
        path: 'community/profile/:profileId/posts',
        name: 'CommunityProfilePosts',
        component: () => import('@/views/student/community/CommunityProfilePosts.vue'),
        meta: { title: '身份发帖', index: 51 }
      },
 
      {
        path: 'dish-list/search',
        name: 'SearchPage',
        component: () => import('../views/student/DishList/pages/SearchPage.vue'),
        meta: { title: '搜索', index: 52 }
      },
      {
        path: 'dish-list/search-results',
        name: 'SearchResults',
        component: () => import('../views/student/DishList/pages/SearchResults.vue'),
        meta: { title: '搜索结果', index: 53 }
      },
      {
        path: 'window/:id',
        name: 'WindowDetail',
        component: () => import('../views/student/DishList/ShopDetail.vue'),
        meta: { title: '窗口详情', index: 54 }
      }
    ]
  },
 
]

const router = createRouter({
  history: createWebHistory('/'),
  routes
})

router.beforeEach((to, from, next) => {
  // 获取登录状态
  const token = localStorage.getItem('token')
  const userInfo = localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')) : null
  const userRole = userInfo?.verifiedInfo?.role

  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - GUET智慧食堂`
  }

  // 处理根路径
  if (to.path === '/') {
    next('/login')
    return
  }

  // 如果访问需要登录的页面但没有登录，重定向到登录页
  if (to.meta.requiresAuth && (!token || !userInfo)) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    return
  }

  // 如果已登录且访问登录页，重定向到对应的首页
  if (to.path === '/login' && token && userInfo) {
    if (userRole === 'student') {
      next('/student/home')
    } else {
      // 处理无效角色
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      next('/login')
    }
    return
  }

  // 检查角色权限
  if (to.meta.role && to.meta.role !== userRole) {
    next('/login')
    return
  }

  // 正常放行
  next()
})

// 路由错误处理
router.onError((error) => {
  console.error('路由错误:', error)
  // 可以在这里添加错误处理逻辑，比如显示错误提示或重定向到错误页面
})

export default router 