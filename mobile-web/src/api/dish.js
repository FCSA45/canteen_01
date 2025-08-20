import request from '@/utils/request'

export const dishAPI = {
  // 获取菜品列表
  getDishes(params) {
    // 确保params对象存在
    const queryParams = params || {};
    
    // 确保window_id参数存在，后端API要求必须有window_id参数
    if (!queryParams.window_id && queryParams.windowId) {
      queryParams.window_id = queryParams.windowId;
    }
    
    // 确保window_id参数存在
    if (!queryParams.window_id) {
      console.error('Error: window_id parameter is required for getDishes API call');
      return Promise.reject(new Error('window_id parameter is required'));
    }
    
    return request({
      url: '/api/mobile/dish/dishes',
      method: 'get',
      params: queryParams
    })
  },

  // 创建菜品
  createDish(data) {
    return request({
      url: '/api/mobile/dish/dishes',
      method: 'post',
      data
    })
  },

  // 更新菜品
  updateDish(id, data) {
    return request({
      url: `/api/mobile/dish/dishes/${id}`,
      method: 'put',
      data
    })
  },

  // 删除菜品
  deleteDish(id) {
    return request({
      url: `/api/mobile/dish/dishes/${id}`,
      method: 'delete'
    })
  },

  // 更新菜品状态
  updateDishStatus(id, isAvailable) {
    return request({
      url: `/api/mobile/dish/dishes/${id}/status`,
      method: 'put',
      data: { is_available: isAvailable }
    })
  },

  // 获取菜品统计
  getDishStats(id) {
    return request({
      url: `/api/mobile/dish/dishes/${id}/stats`,
      method: 'get'
    })
  },

  // 获取菜品分类
  getCategories(windowId) {
    const params = {}
    if (windowId) {
      // 后端API需要windowId参数
      params.windowId = windowId
    } else {
      console.error('Error: windowId parameter is required for getCategories API call')
      return Promise.reject(new Error('windowId parameter is required'));
    }
    return request({
      url: '/api/mobile/dish/categories',
      method: 'get',
      params
    })
  },

  // 批量更新菜品
  batchUpdateDishes(dishes) {
    return request({
      url: '/api/mobile/dish/dishes/batch-update',
      method: 'put',
      data: { dishes }
    })
  },

  // 批量删除菜品
  batchDeleteDishes(dishIds) {
    return request({
      url: '/api/mobile/dish/dishes/batch-delete',
      method: 'delete',
      data: { dish_ids: dishIds }
    })
  },

  // 上传菜品图片
  uploadDishImage(dishId, formData) {
    return request({
      url: `/api/mobile/dish/upload-image`,
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
} 