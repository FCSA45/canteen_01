import request from '@/utils/request'

// 餐厅相关接口
export const restaurantAPI = {
  // 获取餐厅下的楼层列表
  getFloors(restaurantId) {
    if (!restaurantId) {
      return Promise.reject(new Error('餐厅ID不能为空'));
    }
    
    // 实际API调用
    return request.get(`/admin/restaurants/${restaurantId}/floors`)
      .catch(error => {
        console.error('获取楼层数据失败:', error);
        throw new Error('获取楼层数据失败: ' + (error.message || '服务器错误'));
      });
  },

  // 创建新楼层
  createFloor(restaurantId, floorData) {
    return request.post(`/admin/restaurants/${restaurantId}/floors`, floorData)
  },

  // 更新楼层信息
  updateFloor(restaurantId, floorId, floorData) {
    return request.put(`/admin/restaurants/${restaurantId}/floors/${floorId}`, floorData)
  },

  // 删除楼层
  deleteFloor(restaurantId, floorId) {
    return request.delete(`/admin/restaurants/${restaurantId}/floors/${floorId}`)
  },

  // 获取餐厅已使用的楼层级别列表
  getUsedLevels(restaurantId) {
    if (!restaurantId) {
      return Promise.reject(new Error('餐厅ID不能为空'));
    }
    
    return request.get(`/admin/restaurants/${restaurantId}/floors/used-levels`)
      .catch(error => {
        console.error('获取已用楼层级别失败:', error);
        throw new Error('获取已用楼层级别失败: ' + (error.message || '服务器错误'));
      });
  },

  // 切换楼层状态
  toggleFloorStatus(restaurantId, floorId, status) {
    return request.patch(`/admin/restaurants/${restaurantId}/floors/${floorId}/status`, { status })
  },

  // 获取餐厅下的窗口列表
  getWindows(restaurantId) {
    return request.get(`/admin/restaurants/${restaurantId}/windows`)
  },

  // 创建窗口
  createWindow(restaurantId, windowData) {
    return request.post(`/admin/restaurants/${restaurantId}/windows`, windowData)
  },

  // 更新窗口信息
  updateWindow(restaurantId, windowId, windowData) {
    return request.put(`/admin/restaurants/${restaurantId}/windows/${windowId}`, windowData)
  },

  // 删除窗口
  deleteWindow(restaurantId, windowId) {
    return request.delete(`/admin/restaurants/${restaurantId}/windows/${windowId}`)
  },

  // 切换窗口状态
  toggleWindowStatus(restaurantId, windowId, status) {
    return request.patch(`/admin/restaurants/${restaurantId}/windows/${windowId}/status`, { status })
  },

  // 获取餐厅列表
  getRestaurants() {
    return request.get('/admin/restaurants')
  },

  // 获取餐厅列表（别名方法，兼容前端调用）
  getRestaurantList() {
    return this.getRestaurants()
  },

  // 获取所有楼层列表
  getFloorList() {
    return request.get('/admin/floors')
  },

  // 获取餐厅详情
  getRestaurantById(id) {
    return request.get(`/admin/restaurants/${id}`)
  },

  // 创建餐厅
  createRestaurant(restaurantData) {
    return request.post('/admin/restaurants', restaurantData)
  },

  // 更新餐厅
  updateRestaurant(id, restaurantData) {
    return request.put(`/admin/restaurants/${id}`, restaurantData)
  },

  // 删除餐厅
  deleteRestaurant(id) {
    return request.delete(`/admin/restaurants/${id}`)
  },

  // 更新餐厅状态
  updateRestaurantStatus(id, status) {
    return request.put(`/admin/restaurants/${id}/status`, { status })
  },

  // 导出餐厅数据
  exportRestaurantData(id) {
    return request.get(`/admin/restaurants/${id}/export`, null, { responseType: 'blob' })
  },

  // ==================== 员工管理相关API ====================
  
  // 获取餐厅所有员工
  getRestaurantStaff(restaurantId) {
    return request.get(`/admin/restaurants/${restaurantId}/staff`)
  },

  // 获取窗口分配的员工
  getWindowStaff(restaurantId, windowId) {
    return request.get(`/admin/restaurants/${restaurantId}/windows/${windowId}/staff`)
  },

  // 获取未分配窗口的员工
  getUnassignedStaff(restaurantId) {
    return request.get(`/admin/restaurants/${restaurantId}/staff/unassigned`)
  },

  // 将员工分配到窗口
  assignStaffToWindow(restaurantId, windowId, staffId) {
    return request.post(`/admin/restaurants/${restaurantId}/windows/${windowId}/staff/${staffId}`)
  },

  // 取消员工的窗口分配
  unassignStaffFromWindow(restaurantId, windowId, staffId) {
    return request.delete(`/admin/restaurants/${restaurantId}/windows/${windowId}/staff/${staffId}`)
  },

  // 创建员工
  createStaff(restaurantId, staffData) {
    return request.post(`/admin/restaurants/${restaurantId}/staff`, staffData)
  },

  // 更新员工信息
  updateStaff(restaurantId, staffId, staffData) {
    return request.put(`/admin/restaurants/${restaurantId}/staff/${staffId}`, staffData)
  },

  // 删除员工
  deleteStaff(restaurantId, staffId) {
    return request.delete(`/admin/restaurants/${restaurantId}/staff/${staffId}`)
  },

  // ==================== 图片上传相关API ====================
  
  // 上传餐厅图片
  uploadImage(file, restaurantName) {
    const formData = new FormData()
    formData.append('file', file)
    if (restaurantName) {
      formData.append('restaurantName', restaurantName)
    }
    return request({
      url: '/admin/upload/restaurant/image',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 删除餐厅图片
  deleteImage(imageUrl) {
    return request({
      url: `/admin/upload/image?url=${encodeURIComponent(imageUrl)}`,
      method: 'delete'
    })
  },

  // 上传窗口图片
  uploadWindowImage(file, type = 'window') {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('type', type)
    return request({
      url: '/admin/upload/image',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
} 