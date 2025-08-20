import request from '@/utils/request'

// 菜单管理API基础路径
const API_BASE = '/api/mobile/menu'

/**
 * Mobile端菜单管理API
 */
export const mobileMenuAPI = {

  // ========== 窗口信息管理 ==========
  
  /**
   * 获取窗口信息
   * @param {number} windowId 窗口ID
   * @returns {Promise} 请求响应
   */
  getWindowInfo(windowId) {
    return request({
      url: `${API_BASE}/window/${windowId}/info`,
      method: 'get'
    })
  },

  // ========== 菜单管理 ==========
  
  /**
   * 获取窗口的所有菜单版本
   * @param {Object} params 查询参数
   * @param {number} params.windowId 窗口ID
   * @param {string} params.date 日期 (可选)
   * @param {string} params.mealType 餐时类型 (可选)
   * @returns {Promise} 请求响应
   */
  getWindowMenus(params) {
    // 确保params对象存在
    const queryParams = params || {};
    
    // 确保windowId参数存在，后端API要求必须有windowId参数
    if (!queryParams.windowId && queryParams.window_id) {
      queryParams.windowId = queryParams.window_id;
    }
    
    // 如果windowId参数不存在，给出明确的错误提示
    if (!queryParams.windowId) {
      console.error('Error: windowId parameter is required for getWindowMenus API call');
      return Promise.reject(new Error('windowId parameter is required'));
    }
    
    return request({
      url: `${API_BASE}/menus`,
      method: 'get',
      params: queryParams
    })
  },

  /**
   * 创建新菜单
   * @param {Object} menuData 菜单数据
   * @returns {Promise} 请求响应
   */
  createMenu(menuData) {
    return request({
      url: `${API_BASE}/menus`,
      method: 'post',
      data: menuData
    })
  },

  /**
   * 更新菜单
   * @param {number} menuId 菜单ID
   * @param {Object} menuData 菜单数据
   * @returns {Promise} 请求响应
   */
  updateMenu(menuId, menuData) {
    return request({
      url: `${API_BASE}/menus/${menuId}`,
      method: 'put',
      data: menuData
    })
  },

  /**
   * 删除菜单
   * @param {number} menuId 菜单ID
   * @returns {Promise} 请求响应
   */
  deleteMenu(menuId) {
    return request({
      url: `${API_BASE}/menus/${menuId}`,
      method: 'delete'
    })
  },

  /**
   * 发布菜单
   * @param {number} menuId 菜单ID
   * @returns {Promise} 请求响应
   */
  publishMenu(menuId) {
    return request({
      url: `${API_BASE}/menus/${menuId}/publish`,
      method: 'post'
    })
  },

  /**
   * 撤销菜单发布
   * @param {number} menuId 菜单ID
   * @returns {Promise} 请求响应
   */
  unpublishMenu(menuId) {
    return request({
      url: `${API_BASE}/menus/${menuId}/unpublish`,
      method: 'post'
    })
  },

  /**
   * 复制菜单
   * @param {number} menuId 源菜单ID
   * @param {Object} newMenuData 新菜单数据
   * @returns {Promise} 请求响应
   */
  duplicateMenu(menuId, newMenuData) {
    return request({
      url: `${API_BASE}/menus/${menuId}/duplicate`,
      method: 'post',
      data: newMenuData
    })
  },

  /**
   * 获取菜单详情
   * @param {number} menuId 菜单ID
   * @returns {Promise} 请求响应
   */
  getMenuDetail(menuId) {
    return request({
      url: `${API_BASE}/menus/${menuId}`,
      method: 'get'
    })
  },

  /**
   * 获取活跃菜单
   * @param {Object} params 查询参数
   * @param {number} params.windowId 窗口ID
   * @param {string} params.date 日期
   * @param {string} params.mealType 餐时类型
   * @returns {Promise} 请求响应
   */
  getActiveMenu(params) {
    return request({
      url: `${API_BASE}/menus/active`,
      method: 'get',
      params
    })
  },

  /**
   * 获取可用菜品列表（用于菜单编辑）
   * @param {number} windowId 窗口ID
   * @returns {Promise} 请求响应
   */
  getAvailableDishes(windowId) {
    return request({
      url: `${API_BASE}/menus/available-dishes`,
      method: 'get',
      params: { windowId }
    })
  },

  /**
   * 更新菜单中的菜品
   * @param {number} menuId 菜单ID
   * @param {Array} dishes 菜品列表
   * @returns {Promise} 请求响应
   */
  updateMenuDishes(menuId, dishes) {
    return request({
      url: `${API_BASE}/menus/${menuId}/dishes`,
      method: 'put',
      data: { dishes }
    })
  },

  /**
   * 获取菜单统计信息
   * @param {number} menuId 菜单ID
   * @returns {Promise} 请求响应
   */
  getMenuStatistics(menuId) {
    return request({
      url: `${API_BASE}/menus/${menuId}/statistics`,
      method: 'get'
    })
  },

  /**
   * 快速发布菜单
   * @param {number} menuId 菜单ID
   * @returns {Promise} 请求响应
   */
  quickPublishMenu(menuId) {
    return request({
      url: `${API_BASE}/menus/${menuId}/quick-publish`,
      method: 'post'
    })
  },

  // ========== 菜品管理 ==========
  
  /**
   * 获取菜品列表
   * @param {Object} params 查询参数
   * @returns {Promise} 请求响应
   */
  getDishes(params = {}) {
    // 确保params对象存在
    const queryParams = { ...params };
    
    // 确保windowId参数格式正确，后端可能需要window_id而不是windowId
    if (queryParams.windowId && !queryParams.window_id) {
      queryParams.window_id = queryParams.windowId;
      delete queryParams.windowId;
    }
    
    return request({
      url: '/api/mobile/dish/dishes',
      method: 'get',
      params: queryParams
    })
  },

  /**
   * 获取窗口的菜品列表
   * @param {number} windowId 窗口ID
   * @param {Object} params 查询参数
   * @returns {Promise} 请求响应
   */
  getWindowDishes(windowId, params = {}) {
    return request({
      url: '/api/mobile/dish/dishes',
      method: 'get',
      params: { window_id: windowId, ...params }
    })
  },

  /**
   * 添加菜品
   * @param {Object} dishData 菜品数据
   * @returns {Promise} 请求响应
   */
  addDish(dishData) {
    return request({
      url: `${API_BASE}/dishes`,
      method: 'post',
      data: dishData
    })
  },

  /**
   * 更新菜品
   * @param {number} dishId 菜品ID
   * @param {Object} dishData 菜品数据
   * @returns {Promise} 请求响应
   */
  updateDish(dishId, dishData) {
    return request({
      url: `${API_BASE}/dishes/${dishId}`,
      method: 'put',
      data: dishData
    })
  },

  /**
   * 删除菜品
   * @param {number} dishId 菜品ID
   * @returns {Promise} 请求响应
   */
  deleteDish(dishId) {
    return request({
      url: `${API_BASE}/dishes/${dishId}`,
      method: 'delete'
    })
  },

  /**
   * 批量删除菜品
   * @param {Array} dishIds 菜品ID列表
   * @returns {Promise} 请求响应
   */
  batchDeleteDishes(dishIds) {
    return request({
      url: `${API_BASE}/dishes/batch-delete`,
      method: 'delete',
      data: { ids: dishIds }
    })
  },

  /**
   * 更新菜品状态
   * @param {number} dishId 菜品ID
   * @param {string} status 状态
   * @returns {Promise} 请求响应
   */
  updateDishStatus(dishId, status) {
    return request({
      url: `${API_BASE}/dishes/${dishId}/status`,
      method: 'put',
      data: { status }
    })
  },

  /**
   * 批量更新菜品状态
   * @param {Array} dishIds 菜品ID列表
   * @param {string} status 状态
   * @returns {Promise} 请求响应
   */
  batchUpdateDishStatus(dishIds, status) {
    return request({
      url: `${API_BASE}/dishes/batch-status`,
      method: 'put',
      data: { ids: dishIds, status }
    })
  },

  /**
   * 上传菜品图片
   * @param {number} dishId 菜品ID
   * @param {File} file 图片文件
   * @returns {Promise} 请求响应
   */
  uploadDishImage(dishId, file) {
    const formData = new FormData()
    formData.append('file', file)
    
    return request({
      url: `${API_BASE}/dishes/${dishId}/image`,
      method: 'post',
      data: formData
      // 不设置Content-Type，让浏览器自动设置正确的boundary
    })
  },

  /**
   * 上传菜品图片（通用）
   * @param {File} file 图片文件
   * @param {string} dishName 菜品名称（可选）
   * @returns {Promise} 请求响应
   */
  uploadImage(file, dishName) {
    const formData = new FormData()
    formData.append('file', file)
    if (dishName) {
      formData.append('dishName', dishName)
    }
    
    return request({
      url: `${API_BASE}/dishes/upload-image`,
      method: 'post',
      data: formData
    })
  },

  /**
   * 删除菜品图片
   * @param {string} imageUrl 图片URL
   * @returns {Promise} 请求响应
   */
  deleteDishImage(imageUrl) {
    return request({
      url: `${API_BASE}/dishes/delete-image`,
      method: 'delete',
      params: { imageUrl }
    })
  },

  /**
   * 批量上传菜品图片
   * @param {File[]} files 图片文件数组
   * @param {string} dishName 菜品名称（可选）
   * @returns {Promise} 请求响应
   */
  uploadMultipleImages(files, dishName) {
    const formData = new FormData()
    files.forEach((file, index) => {
      formData.append('files', file)
    })
    if (dishName) {
      formData.append('dishName', dishName)
    }
    
    return request({
      url: `${API_BASE}/dishes/upload-images`,
      method: 'post',
      data: formData
    })
  },

  /**
   * 获取菜品分类
   * @param {Object|number} windowIdOrParams 窗口ID或参数对象
   * @returns {Promise} 请求响应
   */
  getDishCategories(windowIdOrParams) {
    const params = {};
    
    // 处理不同类型的参数
    if (typeof windowIdOrParams === 'object') {
      // 如果传入的是对象，提取windowId
      if (windowIdOrParams && windowIdOrParams.windowId) {
        params.windowId = windowIdOrParams.windowId;
      }
    } else if (windowIdOrParams) {
      // 如果传入的是直接值（数字），作为windowId
      params.windowId = windowIdOrParams;
    }
    
    return request({
      url: '/api/mobile/dish/categories',
      method: 'get',
      params
    })
  },

  /**
   * 获取菜品统计
   * @param {Object} params 查询参数
   * @returns {Promise} 请求响应
   */
  getDishStatistics(params = {}) {
    return request({
      url: `${API_BASE}/dishes/statistics`,
      method: 'get',
      params
    })
  },

  /**
   * 搜索菜品
   * @param {string} keyword 搜索关键词
   * @param {number} windowId 窗口ID
   * @returns {Promise} 请求响应
   */
  searchDishes(keyword, windowId) {
    return request({
      url: `${API_BASE}/dishes/search`,
      method: 'get',
      params: { keyword, windowId }
    })
  },

  /**
   * 批量导入菜品
   * @param {Array} dishList 菜品列表
   * @returns {Promise} 请求响应
   */
  batchImportDishes(dishList) {
    return request({
      url: `${API_BASE}/dishes/batch-import`,
      method: 'post',
      data: { dishes: dishList }
    })
  },

  /**
   * 导出菜品数据
   * @param {Object} params 查询参数
   * @returns {Promise} 请求响应
   */
  exportDishes(params = {}) {
    return request({
      url: `${API_BASE}/dishes/export`,
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // ========== 菜单模板管理 ==========

  /**
   * 获取菜单模板列表
   * @param {Object} params 查询参数
   * @param {number} params.windowId 窗口ID (可选)
   * @param {string} params.mealType 餐时类型 (可选)
   * @returns {Promise} 请求响应
   */
  getMenuTemplates(params = {}) {
    return request({
      url: `${API_BASE}/templates`,
      method: 'get',
      params
    })
  },

  /**
   * 创建菜单模板
   * @param {Object} templateData 模板数据
   * @returns {Promise} 请求响应
   */
  createMenuTemplate(templateData) {
    return request({
      url: `${API_BASE}/templates`,
      method: 'post',
      data: templateData
    })
  },

  /**
   * 基于模板创建菜单
   * @param {number} templateId 模板ID
   * @param {Object} menuData 菜单数据
   * @returns {Promise} 请求响应
   */
  createMenuFromTemplate(templateId, menuData) {
    return request({
      url: `${API_BASE}/templates/${templateId}/create-menu`,
      method: 'post',
      data: menuData
    })
  },

  /**
   * 保存菜单为模板
   * @param {number} menuId 菜单ID
   * @param {Object} templateData 模板数据
   * @returns {Promise} 请求响应
   */
  saveMenuAsTemplate(menuId, templateData) {
    return request({
      url: `${API_BASE}/menus/${menuId}/save-as-template`,
      method: 'post',
      data: templateData
    })
  }
}

export default mobileMenuAPI 