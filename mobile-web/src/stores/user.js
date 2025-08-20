import { defineStore } from 'pinia'
import { getCurrentUser, logout } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo')) || null
  }),

  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },

    setUserInfo(userInfo) {
      this.userInfo = userInfo
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    },

    clearUserInfo() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },

    // 初始化用户信息
    async initUserInfo() {
      try {
        // 1. 检查localStorage中是否有token
        const savedToken = localStorage.getItem('token')
        const savedUserInfo = localStorage.getItem('userInfo')
        
        // 如果没有token，无法初始化
        if (!savedToken) {
          console.log('未找到保存的token，需要重新登录')
          this.clearUserInfo()
          return false
        }
        
        // 2. 设置token到state中
        this.token = savedToken
        
        // 3. 验证token并获取最新用户信息
        const isValid = await this.verifyToken()
        if (!isValid) {
          console.log('Token验证失败，需要重新登录')
          this.clearUserInfo()
          this.redirectToLogin()
          return false
        }
        
        // 4. 如果有保存的用户信息且token有效，先使用保存的信息（提升体验）
        if (savedUserInfo) {
          try {
            const cachedUserInfo = JSON.parse(savedUserInfo)
            this.userInfo = cachedUserInfo
            console.log('已加载缓存的用户信息，正在验证最新信息...')
          } catch (error) {
            console.error('解析缓存用户信息失败:', error)
          }
        }
        
        // 5. 获取最新用户信息
        await this.refreshUserInfo()
        
        // 6. 验证用户是否有窗口权限
        if (!this.userInfo?.windowId) {
          console.warn('用户未分配窗口，无法使用窗口管理功能')
          // 这里不返回false，因为用户信息是有效的，只是没有窗口权限
        }
        
        console.log('用户信息初始化成功:', {
          username: this.userInfo?.username,
          windowId: this.userInfo?.windowId,
          role: this.userInfo?.role
        })
        
        return true
      } catch (error) {
        console.error('初始化用户信息失败:', error)
        this.clearUserInfo()
        this.redirectToLogin()
        return false
      }
    },

    // 验证token有效性
    async verifyToken() {
      try {
        if (!this.token) {
          return false
        }
        
        // 调用后端验证token
        const response = await getCurrentUser()
        
        if (response && response.code === 200) {
          return true
        } else {
          console.warn('Token验证失败:', response?.message || '未知错误')
          return false
        }
      } catch (error) {
        console.error('Token验证异常:', error)
        // 如果是401错误，说明token无效
        if (error.response?.status === 401) {
          return false
        }
        // 其他错误可能是网络问题，暂时认为token有效
        console.warn('Token验证遇到网络错误，暂时跳过验证')
        return true
      }
    },

    // 刷新用户信息
    async refreshUserInfo() {
      try {
        if (!this.token) {
          throw new Error('没有有效的token')
        }
        
        const response = await getCurrentUser()
        
        if (response && response.code === 200) {
          const userInfo = response.data
          
          // 确保必要字段存在
          const formattedUserInfo = {
            id: userInfo.id,
            staffId: userInfo.staffId,
            username: userInfo.username || userInfo.realName || '未知用户',
            realName: userInfo.realName,
            nickname: userInfo.nickname,
            avatar: userInfo.avatar,
            phone: userInfo.phone,
            windowId: userInfo.windowId,
            windowName: userInfo.windowName || `窗口${userInfo.windowId || ''}`,
            restaurantId: userInfo.restaurantId,
            restaurantName: userInfo.restaurantName || '未知餐厅',
            canteenId: userInfo.restaurantId, // 兼容字段
            canteenName: userInfo.restaurantName || '未知餐厅', // 兼容字段
            role: userInfo.role || 'window_staff',
            permissions: this.generatePermissions(userInfo.role)
          }
          
          this.setUserInfo(formattedUserInfo)
          console.log('用户信息刷新成功')
          return formattedUserInfo
        } else {
          throw new Error(response?.message || '获取用户信息失败')
        }
      } catch (error) {
        console.error('刷新用户信息失败:', error)
        
        // 如果是401错误，说明token已失效
        if (error.response?.status === 401) {
          this.clearUserInfo()
          this.redirectToLogin()
        }
        
        throw error
      }
    },

    // 根据角色生成权限列表
    generatePermissions(role) {
      const permissions = ['order:view'] // 基础权限
      
      switch (role) {
        case 'window_staff':
        case 'window_admin':
          permissions.push('order:manage', 'order:accept', 'order:complete')
          break
        case 'restaurant_manager':
          permissions.push('order:manage', 'order:accept', 'order:complete', 'order:refund', 'stats:view')
          break
        case 'admin':
          permissions.push('order:manage', 'order:accept', 'order:complete', 'order:refund', 'stats:view', 'user:manage')
          break
        default:
          break
      }
      
      return permissions
    },

    // 登出
    async logout() {
      try {
        // 调用后端登出接口
        await logout()
      } catch (error) {
        console.error('调用登出接口失败:', error)
        // 即使后端失败，也要清除本地数据
      } finally {
        // 清除本地用户信息
        this.clearUserInfo()
        // 重定向到登录页
        this.redirectToLogin()
      }
    },

    // 重定向到登录页
    redirectToLogin() {
      // 检查当前路由是否已经是登录页，避免重复跳转
      if (router.currentRoute.value.path !== '/login') {
        console.log('重定向到登录页面')
        router.push('/login')
      }
    },

    // 检查用户权限
    hasPermission(permission) {
      if (!this.userInfo?.permissions) {
        return false
      }
      return this.userInfo.permissions.includes(permission)
    },

    // 检查用户是否有窗口权限
    hasWindowAccess() {
      return Boolean(this.userInfo?.windowId)
    }
  }
})