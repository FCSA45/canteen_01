import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: (() => {
      try {
        const userStr = localStorage.getItem('user')
        return userStr ? JSON.parse(userStr) : null
      } catch (error) {
        console.error('解析用户信息失败:', error)
        return null
      }
    })()
  }),

  getters: {
    isLoggedIn: (state) => !!state.token && !!state.userInfo,
    userId: (state) => state.userInfo?.id || state.userInfo?.studentId || null,
    username: (state) => state.userInfo?.studentId || state.userInfo?.email || ''
  },

  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },

    setUserInfo(userInfo) {
      this.userInfo = userInfo
      localStorage.setItem('user', JSON.stringify(userInfo))
    },

    clearUserInfo() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      localStorage.removeItem('userInfo') // 清理可能存在的旧键名
    },

    // 初始化用户信息（从localStorage恢复）
    initUserInfo() {
      try {
        const token = localStorage.getItem('token')
        const userStr = localStorage.getItem('user')
        
        if (token) {
          this.token = token
        }
        
        if (userStr) {
          this.userInfo = JSON.parse(userStr)
        }
        
        console.log('用户信息初始化完成:', {
          hasToken: !!this.token,
          hasUserInfo: !!this.userInfo,
          userId: this.userId,
          username: this.username
        })
      } catch (error) {
        console.error('初始化用户信息失败:', error)
        this.clearUserInfo()
      }
    }
  }
}) 