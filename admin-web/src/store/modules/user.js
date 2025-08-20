// 用户模块状态管理
const state = {
  token: null,
  userInfo: null,
  permissions: [],
  roles: []
}

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token
  },
  SET_USER_INFO(state, userInfo) {
    state.userInfo = userInfo
  },
  SET_PERMISSIONS(state, permissions) {
    state.permissions = permissions
  },
  SET_ROLES(state, roles) {
    state.roles = roles
  },
  CLEAR_USER_DATA(state) {
    state.token = null
    state.userInfo = null
    state.permissions = []
    state.roles = []
  }
}

const actions = {
  // 登录
  login({ commit }, userInfo) {
    return new Promise((resolve, reject) => {
      // 这里应该调用登录API
      // 模拟登录成功
      const token = 'mock-token-' + Date.now()
      commit('SET_TOKEN', token)
      resolve(token)
    })
  },
  
  // 获取用户信息
  getUserInfo({ commit, state }) {
    return new Promise((resolve, reject) => {
      if (!state.token) {
        reject('请先登录')
        return
      }
      
      // 这里应该调用获取用户信息API
      // 模拟用户数据
      const userInfo = {
        id: 1,
        username: 'admin',
        nickname: '管理员',
        avatar: '',
        email: 'admin@example.com'
      }
      
      const roles = ['admin']
      const permissions = ['system:all']
      
      commit('SET_USER_INFO', userInfo)
      commit('SET_ROLES', roles)
      commit('SET_PERMISSIONS', permissions)
      
      resolve({ userInfo, roles, permissions })
    })
  },
  
  // 登出
  logout({ commit }) {
    return new Promise((resolve) => {
      // 这里应该调用登出API
      commit('CLEAR_USER_DATA')
      resolve()
    })
  }
}

const getters = {
  token: state => state.token,
  userInfo: state => state.userInfo,
  username: state => state.userInfo ? state.userInfo.username : '',
  nickname: state => state.userInfo ? state.userInfo.nickname : '',
  avatar: state => state.userInfo ? state.userInfo.avatar : '',
  roles: state => state.roles,
  permissions: state => state.permissions,
  isLoggedIn: state => !!state.token
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
} 