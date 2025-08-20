// Restaurant module for state management
const state = {
  restaurants: [], // 清空模拟数据，将从API获取真实数据
  
  // 餐厅楼层数据，key为餐厅ID
  floorsByRestaurant: {
    1: [ // 中央食堂
      {
        id: 101,
        name: '一楼',
        level: 1,
        capacity: 300,
        status: 'open',
        windowCount: 8,
        description: '一楼分为左边右边'
      },
      {
        id: 102,
        name: '二楼',
        level: 2,
        capacity: 250,
        status: 'open',
        windowCount: 10,
        description: '二楼分为左边右边，还有一个教工食堂'
      }
    ],
    2: [ // 沁园餐厅
      {
        id: 201,
        name: '一楼',
        level: 1,
        capacity: 180,
        status: 'open',
        windowCount: 6,
        description: ''
      },
      {
        id: 202,
        name: '二楼',
        level: 2,
        capacity: 120,
        status: 'open',
        type: 'teacher',
        windowCount: 4,
        description: '教工食堂'
      }
    ],
    3: [ // 馨园餐厅
      {
        id: 301,
        name: '一楼',
        level: 1,
        capacity: 220,
        status: 'open',
        windowCount: 7,
        description: '提供多种特色餐饮'
      }
    ],
    4: [ // A区餐饮服务点
      {
        id: 401,
        name: 'A区餐厅',
        level: 1,
        capacity: 100,
        status: 'open',
        windowCount: 6,
        description: '一个小餐饮服务点'
      }
    ],
    5: [ // 仲园餐厅
      {
        id: 501,
        name: '一楼',
        level: 1,
        capacity: 200,
        status: 'open',
        windowCount: 5,
        description: '相关描述'
      },
      {
        id: 502,
        name: '二楼',
        level: 2,
        capacity: 180,
        status: 'open',
        windowCount: 5,
        description: '相关描述'
      }
    ],
    6: [ // F区餐饮服务点
      {
        id: 601,
        name: 'F区餐厅',
        level: 1,
        capacity: 90,
        status: 'open',
        windowCount: 5,
        description: '小型餐饮服务点'
      }
    ],
    7: [ // 雅园餐厅
      {
        id: 701,
        name: '一楼',
        level: 1,
        capacity: 250,
        status: 'open',
        windowCount: 6,
        description: '环境优雅，提供多种美食'
      },
      {
        id: 702,
        name: '二楼',
        level: 2,
        capacity: 200,
        status: 'open',
        windowCount: 6,
        description: '环境优雅，提供多种美食'
      }
    ]
  },
  
  // 餐厅窗口数据，key为餐厅ID
  windowsByRestaurant: {
    1: [ // 中央食堂
      {
        id: 101,
        name: '品味炒饭',
        floorId: 101,
        location: 'left',
        type: 'staple',
        status: 'open',
        isPopular: true,
        openTime: '10:00',
        closeTime: '20:00',
        dishCount: 12,
        description: '专注各类炒饭，提供多种口味选择。'
      },
      {
        id: 102,
        name: '面点世家',
        floorId: 101,
        location: 'right',
        type: 'noodle',
        status: 'open',
        isPopular: false,
        openTime: '07:00',
        closeTime: '20:00',
        dishCount: 15,
        description: '提供各种面食和小点心。'
      },
      {
        id: 103,
        name: '家乡小炒',
        floorId: 101,
        location: 'right',
        type: 'stir_fry',
        status: 'closed',
        isPopular: false,
        openTime: '10:30',
        closeTime: '20:30',
        dishCount: 20,
        description: '提供各地特色小炒菜品。'
      },
      {
        id: 104,
        name: '清真牛羊',
        floorId: 102,
        location: 'left',
        type: 'specialty',
        status: 'open',
        isPopular: true,
        openTime: '10:00',
        closeTime: '21:00',
        dishCount: 10,
        description: '清真认证，专注牛羊肉类菜品。'
      },
      {
        id: 105,
        name: '饮品站',
        floorId: 102,
        location: 'right',
        type: 'beverage',
        status: 'open',
        isPopular: false,
        openTime: '08:00',
        closeTime: '21:30',
        dishCount: 8,
        description: '各种饮品，奶茶和果汁。'
      }
    ],
    // 其他餐厅窗口数据...
    2: [],
    3: [],
    4: [],
    5: [],
    6: [],
    7: []
  },
  
  currentRestaurantId: null
}

const mutations = {
  // 设置当前餐厅ID
  SET_CURRENT_RESTAURANT_ID(state, restaurantId) {
    state.currentRestaurantId = restaurantId
  },
  
  // 更新餐厅信息
  UPDATE_RESTAURANT(state, restaurant) {
    const index = state.restaurants.findIndex(r => r.id === restaurant.id)
    if (index !== -1) {
      state.restaurants.splice(index, 1, restaurant)
    }
  },
  
  // 添加餐厅
  ADD_RESTAURANT(state, restaurant) {
    state.restaurants.push(restaurant)
  },
  
  // 删除餐厅
  DELETE_RESTAURANT(state, restaurantId) {
    const index = state.restaurants.findIndex(r => r.id === restaurantId)
    if (index !== -1) {
      state.restaurants.splice(index, 1)
    }
    // 同时删除相关的楼层和窗口数据
    delete state.floorsByRestaurant[restaurantId]
    delete state.windowsByRestaurant[restaurantId]
  },
  
  // 添加楼层
  ADD_FLOOR(state, { restaurantId, floor }) {
    if (!state.floorsByRestaurant[restaurantId]) {
      state.floorsByRestaurant[restaurantId] = []
    }
    state.floorsByRestaurant[restaurantId].push(floor)
    
    // 更新餐厅楼层数量
    const restaurant = state.restaurants.find(r => r.id === restaurantId)
    if (restaurant) {
      restaurant.floors = state.floorsByRestaurant[restaurantId].length
    }
  },
  
  // 更新楼层信息
  UPDATE_FLOOR(state, { restaurantId, floor }) {
    if (!state.floorsByRestaurant[restaurantId]) return
    
    const index = state.floorsByRestaurant[restaurantId].findIndex(f => f.id === floor.id)
    if (index !== -1) {
      state.floorsByRestaurant[restaurantId].splice(index, 1, floor)
    }
  },
  
  // 删除楼层
  DELETE_FLOOR(state, { restaurantId, floorId }) {
    if (!state.floorsByRestaurant[restaurantId]) return
    
    const index = state.floorsByRestaurant[restaurantId].findIndex(f => f.id === floorId)
    if (index !== -1) {
      state.floorsByRestaurant[restaurantId].splice(index, 1)
      
      // 更新餐厅楼层数量
      const restaurant = state.restaurants.find(r => r.id === restaurantId)
      if (restaurant) {
        restaurant.floors = state.floorsByRestaurant[restaurantId].length
      }
    }
  },
  
  // 添加窗口
  ADD_WINDOW(state, { restaurantId, window }) {
    if (!state.windowsByRestaurant[restaurantId]) {
      state.windowsByRestaurant[restaurantId] = []
    }
    state.windowsByRestaurant[restaurantId].push(window)
    
    // 更新餐厅窗口数量
    const restaurant = state.restaurants.find(r => r.id === restaurantId)
    if (restaurant) {
      restaurant.windows = state.windowsByRestaurant[restaurantId].length
    }
    
    // 更新楼层窗口数量
    if (state.floorsByRestaurant[restaurantId]) {
      const floor = state.floorsByRestaurant[restaurantId].find(f => f.id === window.floorId)
      if (floor) {
        floor.windowCount = (floor.windowCount || 0) + 1
      }
    }
  },
  
  // 更新窗口信息
  UPDATE_WINDOW(state, { restaurantId, window }) {
    if (!state.windowsByRestaurant[restaurantId]) return
    
    const index = state.windowsByRestaurant[restaurantId].findIndex(w => w.id === window.id)
    if (index !== -1) {
      // 检查窗口是否更换了楼层
      const oldFloorId = state.windowsByRestaurant[restaurantId][index].floorId
      const newFloorId = window.floorId
      
      // 更新窗口信息
      state.windowsByRestaurant[restaurantId].splice(index, 1, window)
      
      // 如果窗口更换了楼层，需要更新两个楼层的窗口数量
      if (oldFloorId !== newFloorId && state.floorsByRestaurant[restaurantId]) {
        // 减少原楼层的窗口数量
        const oldFloor = state.floorsByRestaurant[restaurantId].find(f => f.id === oldFloorId)
        if (oldFloor && oldFloor.windowCount > 0) {
          oldFloor.windowCount--
        }
        
        // 增加新楼层的窗口数量
        const newFloor = state.floorsByRestaurant[restaurantId].find(f => f.id === newFloorId)
        if (newFloor) {
          newFloor.windowCount = (newFloor.windowCount || 0) + 1
        }
      }
    }
  },
  
  // 删除窗口
  DELETE_WINDOW(state, { restaurantId, windowId }) {
    if (!state.windowsByRestaurant[restaurantId]) return
    
    const windowIndex = state.windowsByRestaurant[restaurantId].findIndex(w => w.id === windowId)
    if (windowIndex !== -1) {
      // 获取窗口所在的楼层ID
      const floorId = state.windowsByRestaurant[restaurantId][windowIndex].floorId
      
      // 删除窗口
      state.windowsByRestaurant[restaurantId].splice(windowIndex, 1)
      
      // 更新餐厅窗口数量
      const restaurant = state.restaurants.find(r => r.id === restaurantId)
      if (restaurant) {
        restaurant.windows = state.windowsByRestaurant[restaurantId].length
      }
      
      // 更新楼层窗口数量
      if (state.floorsByRestaurant[restaurantId]) {
        const floor = state.floorsByRestaurant[restaurantId].find(f => f.id === floorId)
        if (floor && floor.windowCount > 0) {
          floor.windowCount--
        }
      }
    }
  },
  
  // Toggle window status (open/closed)
  TOGGLE_WINDOW_STATUS(state, { restaurantId, windowId, status }) {
    const windowIndex = state.windowsByRestaurant[restaurantId]?.findIndex(
      window => window.id === windowId
    );
    
    if (windowIndex !== -1 && state.windowsByRestaurant[restaurantId]) {
      state.windowsByRestaurant[restaurantId][windowIndex].status = status;
    }
  }
}

const actions = {
  // 获取餐厅列表
  fetchRestaurants({ commit }) {
    return new Promise((resolve) => {
      // 实际应用中应该调用API
      // axios.get('/api/admin/restaurants')
      //   .then(response => {
      //     commit('SET_RESTAURANTS', response.data)
      //     resolve(response.data)
      //   })
      
      // 这里直接使用状态中的默认数据
      resolve(state.restaurants)
    })
  },
  
  // 保存餐厅信息
  saveRestaurant({ commit }, restaurant) {
    return new Promise((resolve) => {
      // 实际应用中应该调用API
      // 如果有ID则更新，否则添加
      if (restaurant.id) {
        // axios.put(`/api/admin/restaurants/${restaurant.id}`, restaurant)
        //   .then(response => {
        //     commit('UPDATE_RESTAURANT', response.data)
        //     resolve(response.data)
        //   })
        
        commit('UPDATE_RESTAURANT', restaurant)
      } else {
        // axios.post('/api/admin/restaurants', restaurant)
        //   .then(response => {
        //     commit('ADD_RESTAURANT', response.data)
        //     resolve(response.data)
        //   })
        
        // 模拟生成ID
        const newRestaurant = {
          ...restaurant,
          id: Date.now(),
          windows: 0,
          areas: 0
        }
        commit('ADD_RESTAURANT', newRestaurant)
        
        // 初始化该餐厅的楼层和窗口数据结构
        commit('SET_CURRENT_RESTAURANT_ID', newRestaurant.id)
        if (!state.floorsByRestaurant[newRestaurant.id]) {
          state.floorsByRestaurant[newRestaurant.id] = []
        }
        if (!state.windowsByRestaurant[newRestaurant.id]) {
          state.windowsByRestaurant[newRestaurant.id] = []
        }
        
        resolve(newRestaurant)
      }
    })
  },
  
  // 删除餐厅
  deleteRestaurant({ commit }, restaurantId) {
    return new Promise((resolve) => {
      // 实际应用中应该调用API
      // axios.delete(`/api/admin/restaurants/${restaurantId}`)
      //   .then(() => {
      //     commit('DELETE_RESTAURANT', restaurantId)
      //     resolve()
      //   })
      
      commit('DELETE_RESTAURANT', restaurantId)
      resolve()
    })
  },
  
  // 设置当前餐厅
  setCurrentRestaurant({ commit }, restaurantId) {
    commit('SET_CURRENT_RESTAURANT_ID', restaurantId)
  },
  
  // 获取餐厅楼层
  fetchFloors({ state, commit }, restaurantId) {
    return new Promise((resolve) => {
      // 实际应用中应该调用API
      // axios.get(`/api/admin/restaurants/${restaurantId}/floors`)
      //   .then(response => {
      //     // 设置floors，更新状态
      //     resolve(response.data)
      //   })
      
      // 直接返回本地数据
      const floors = state.floorsByRestaurant[restaurantId] || []
      resolve(floors)
    })
  },
  
  // 保存楼层信息
  saveFloor({ commit, state }, { restaurantId, floor }) {
    return new Promise((resolve) => {
      // 实际应用中应该调用API
      if (floor.id) {
        // axios.put(`/api/admin/restaurants/${restaurantId}/floors/${floor.id}`, floor)
        //   .then(response => {
        //     commit('UPDATE_FLOOR', { restaurantId, floor: response.data })
        //     resolve(response.data)
        //   })
        
        commit('UPDATE_FLOOR', { restaurantId, floor })
        resolve(floor)
      } else {
        // axios.post(`/api/admin/restaurants/${restaurantId}/floors`, floor)
        //   .then(response => {
        //     commit('ADD_FLOOR', { restaurantId, floor: response.data })
        //     resolve(response.data)
        //   })
        
        // 生成新的楼层ID
        const newFloor = {
          ...floor,
          id: Date.now(),
          windowCount: 0
        }
        commit('ADD_FLOOR', { restaurantId, floor: newFloor })
        resolve(newFloor)
      }
    })
  },
  
  // 删除楼层
  deleteFloor({ commit }, { restaurantId, floorId }) {
    return new Promise((resolve) => {
      // 实际应用中应该调用API
      // axios.delete(`/api/admin/restaurants/${restaurantId}/floors/${floorId}`)
      //   .then(() => {
      //     commit('DELETE_FLOOR', { restaurantId, floorId })
      //     resolve()
      //   })
      
      commit('DELETE_FLOOR', { restaurantId, floorId })
      resolve()
    })
  },
  
  // 获取餐厅窗口
  fetchWindows({ state, commit }, restaurantId) {
    return new Promise((resolve) => {
      // 实际应用中应该调用API
      // axios.get(`/api/admin/restaurants/${restaurantId}/windows`)
      //   .then(response => {
      //     resolve(response.data)
      //   })
      
      // 直接返回本地数据
      const windows = state.windowsByRestaurant[restaurantId] || []
      resolve(windows)
    })
  },
  
  // 保存窗口信息
  saveWindow({ commit, state }, { restaurantId, window }) {
    return new Promise((resolve) => {
      // 实际应用中应该调用API
      if (window.id) {
        // axios.put(`/api/admin/restaurants/${restaurantId}/windows/${window.id}`, window)
        //   .then(response => {
        //     commit('UPDATE_WINDOW', { restaurantId, window: response.data })
        //     resolve(response.data)
        //   })
        
        commit('UPDATE_WINDOW', { restaurantId, window })
        resolve(window)
      } else {
        // axios.post(`/api/admin/restaurants/${restaurantId}/windows`, window)
        //   .then(response => {
        //     commit('ADD_WINDOW', { restaurantId, window: response.data })
        //     resolve(response.data)
        //   })
        
        // 生成新的窗口ID
        const newWindow = {
          ...window,
          id: Date.now(),
          dishCount: 0
        }
        commit('ADD_WINDOW', { restaurantId, window: newWindow })
        resolve(newWindow)
      }
    })
  },
  
  // 删除窗口
  deleteWindow({ commit }, { restaurantId, windowId }) {
    return new Promise((resolve) => {
      // 实际应用中应该调用API
      // axios.delete(`/api/admin/restaurants/${restaurantId}/windows/${windowId}`)
      //   .then(() => {
      //     commit('DELETE_WINDOW', { restaurantId, windowId })
      //     resolve()
      //   })
      
      commit('DELETE_WINDOW', { restaurantId, windowId })
      resolve()
    })
  },
  
  // Toggle window status
  async toggleWindowStatus({ commit }, { restaurantId, windowId, status }) {
    try {
      // API call would go here
      // await api.patch(`/restaurants/${restaurantId}/windows/${windowId}/status`, { status });
      
      commit('TOGGLE_WINDOW_STATUS', { restaurantId, windowId, status });
      return Promise.resolve(status);
    } catch (error) {
      return Promise.reject(error);
    }
  },
  
  // 切换楼层状态
  toggleFloorStatus({ commit, state }, { restaurantId, floorId, status }) {
    return new Promise((resolve) => {
      // 实际应用中应该调用API
      // axios.patch(`/api/admin/restaurants/${restaurantId}/floors/${floorId}/status`, { status })
      //   .then(response => {
      //     commit('UPDATE_FLOOR', { restaurantId, floor: response.data })
      //     resolve(response.data)
      //   })
      
      // 在本地更新楼层状态
      const floors = state.floorsByRestaurant[restaurantId] || []
      const floor = floors.find(f => f.id === floorId)
      
      if (floor) {
        const updatedFloor = { ...floor, status }
        commit('UPDATE_FLOOR', { restaurantId, floor: updatedFloor })
        resolve(updatedFloor)
      } else {
        resolve(null)
      }
    })
  }
}

const getters = {
  // 获取所有餐厅
  allRestaurants: state => state.restaurants,
  
  // 获取当前餐厅ID
  currentRestaurantId: state => state.currentRestaurantId,
  
  // 获取当前餐厅信息
  currentRestaurant: state => {
    if (!state.currentRestaurantId) return null
    return state.restaurants.find(r => r.id === state.currentRestaurantId) || null
  },
  
  // 获取指定餐厅的所有楼层
  floorsByRestaurantId: state => restaurantId => {
    return state.floorsByRestaurant[restaurantId] || []
  },
  
  // 获取指定餐厅的所有窗口
  windowsByRestaurantId: state => restaurantId => {
    return state.windowsByRestaurant[restaurantId] || []
  },
  
  // 获取指定楼层的所有窗口
  windowsByFloorId: state => (restaurantId, floorId) => {
    const windows = state.windowsByRestaurant[restaurantId] || []
    return windows.filter(w => w.floorId === floorId)
  },
  
  // 获取餐厅数量
  restaurantCount: state => state.restaurants.length,
  
  // 获取所有餐厅的窗口总数
  totalWindows: state => {
    return state.restaurants.reduce((sum, restaurant) => sum + restaurant.windows, 0)
  },
  
  // 获取所有餐厅的楼层总数
  totalFloors: state => {
    return state.restaurants.reduce((sum, restaurant) => sum + restaurant.floors, 0)
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
} 