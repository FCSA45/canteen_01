import { ElMessage } from 'element-plus'
import { errorHandler } from '@/utils/errorHandler'
import { getBalance, getPointsHistory } from '@/api/user'
import { getUserInfo, updateUserInfo as updateUserInfoAPI } from '@/api/userInfo'

const state = {
  userInfo: {
    name: '',
    studentId: '',
    avatarUrl: '',
    balance: 0,
    points: 0,
    favorites: 12,
    feedbacks: 0,
    pointsHistory: [],
    phone: '',
    email: '',
    registrationDate: '未知'
  }
}

const getters = {
  userInfo: state => state.userInfo,
  userBalance: state => state.userInfo.balance
}

const mutations = {
  SET_USER_INFO(state, userInfo) {
    state.userInfo = userInfo
  },
  UPDATE_USER_INFO(state, payload) {
    state.userInfo = {
      ...state.userInfo,
      ...payload
    }
  },
  UPDATE_BALANCE(state, balance) {
    state.userInfo.balance = balance
  },
  UPDATE_POINTS(state, points) {
    state.userInfo.points = points
  },
  ADD_POINTS_HISTORY(state, record) {
    state.userInfo.pointsHistory.unshift(record)
  },
  UPDATE_FEEDBACKS_COUNT(state, count) {
    state.userInfo.feedbacks = count
  }
}

const actions = {
  // 更新用户信息
  async updateUserInfo({ commit }, payload) {
    try {
      const response = await updateUserInfoAPI(payload)
      if (response.code === 200) {
        commit('UPDATE_USER_INFO', payload)
        // 同步到本地存储
        localStorage.setItem('userInfo', JSON.stringify({
          ...state.userInfo,
          ...payload
        }))
        return payload
      } else {
        throw new Error(response.message || '更新用户信息失败')
      }
    } catch (error) {
      errorHandler.handle(error)
      throw error
    }
  },

  // 获取用户信息
  async fetchUserInfo({ commit }) {
    try {
      const response = await getUserInfo()
      if (response.code === 200) {
        const userInfo = response.data
        commit('SET_USER_INFO', userInfo)
        // 同步到本地存储
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
        return userInfo
      } else {
        // 如果API失败，尝试从本地存储获取
        const savedInfo = localStorage.getItem('userInfo')
        const userInfo = savedInfo ? JSON.parse(savedInfo) : state.userInfo
        commit('SET_USER_INFO', userInfo)
        return userInfo
      }
    } catch (error) {
      // 如果网络请求失败，尝试从本地存储获取
      const savedInfo = localStorage.getItem('userInfo')
      const userInfo = savedInfo ? JSON.parse(savedInfo) : state.userInfo
      commit('SET_USER_INFO', userInfo)
      console.warn('获取用户信息失败，使用本地缓存:', error)
      return userInfo
    }
  },

  // 更新余额
  async updateBalance({ commit, state }, amount) {
    try {
      const newBalance = state.userInfo.balance + amount
      commit('UPDATE_BALANCE', newBalance)
      // 同步到本地存储
      const userInfo = { ...state.userInfo, balance: newBalance }
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
      return newBalance
    } catch (error) {
      errorHandler.handle(error)
      throw error
    }
  },

  // 积分兑换
  async exchangePoints({ commit, state }, { itemId, points }) {
    try {
      if (state.userInfo.points < points) {
        throw new Error('积分不足')
      }
      
      const newPoints = state.userInfo.points - points
      commit('UPDATE_POINTS', newPoints)
      
      commit('ADD_POINTS_HISTORY', {
        id: Date.now(),
        type: 'exchange',
        points: -points,
        description: '积分兑换',
        createTime: new Date().toISOString()
      })
      
      return true
    } catch (error) {
      errorHandler.handle(error)
      throw error
    }
  },

  // 获取积分历史
  async getPointsHistory({ state }) {
    try {
      const response = await getPointsHistory({ page: 1, size: 50 })
      if (response.code === 200) {
        const data = response.data.list || response.data.records || response.data || []
        return data
      } else {
        // API失败时返回本地缓存或默认数据
        return state.userInfo.pointsHistory || []
      }
    } catch (error) {
      console.warn('获取积分历史失败，返回本地数据:', error)
      return state.userInfo.pointsHistory || []
    }
  },

  // 刷新余额
  async refreshBalance({ commit }) {
    try {
      const response = await getBalance()
      if (response.code === 200) {
        const balance = response.data.balance || 0
        commit('UPDATE_BALANCE', balance)
        return balance
      }
    } catch (error) {
      console.warn('刷新余额失败:', error)
    }
  },

  // 更新反馈数量
  updateFeedbacksCount({ commit }, count) {
    commit('UPDATE_FEEDBACKS_COUNT', count)
  },

  // 退出登录
  async logout({ commit }) {
    try {
      localStorage.removeItem('userInfo')
      localStorage.removeItem('token')
      
      commit('SET_USER_INFO', {
        name: '',
        studentId: '',
        avatar: '',
        balance: 0,
        points: 0,
        favorites: 0,
        feedbacks: 0,
        pointsHistory: [],
        phone: '',
        email: ''
      })
      
      return true
    } catch (error) {
      errorHandler.handle(error)
      throw error
    }
  }
}

export default {
  namespaced: true,
  state,
  getters,
  mutations,
  actions
} 