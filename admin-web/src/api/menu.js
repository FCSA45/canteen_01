import request from '@/utils/request'

// 菜单管理相关接口
export const menuAPI = {
  // 获取菜单列表
  getList(params) {
    return request({
      url: '/admin/menus',
      method: 'get',
      params
    })
  },

  // 获取指定日期的菜单
  getByDate(date, params) {
    return request({
      url: `/admin/menus/getByDate`,
      method: 'get',
      params: { date, ...params }
    })
  },

  // 创建/更新菜单
  saveMenu(data) {
    return request({
      url: '/admin/menus',
      method: 'post',
      data
    })
  },

  // 获取窗口菜品列表
  getWindowDishes(windowId, params) {
    return request({
      url: `/admin/menus/windows/${windowId}/dishes`,
      method: 'get',
      params
    })
  },

  // 更新窗口菜单
  updateWindowMenu(windowId, data) {
    return request({
      url: `/admin/menus/updateWindowMenu/${windowId}`,
      method: 'post',
      data
    })
  },

  // 发布菜单
  publishMenu(date) {
    return request({
      url: `/admin/menus/publishMenu`,
      method: 'put',
      params: { date }
    })
  },

  // 取消发布菜单
  unpublishMenu(date) {
    return request({
      url: `/admin/menus/unpublishMenu`,
      method: 'put',
      params: { date }
    })
  },

  // 复制菜单 - 修正参数，支持窗口间复制
  copyMenu(sourceWindowId, targetWindowIds, options = {}) {
    return request({
      url: '/admin/menus/copyWindowMenu',
      method: 'post',
      data: {
        sourceWindowId,
        targetWindowIds,
        ...options
      }
    })
  },

  // 复制日期菜单
  copyDateMenu(sourceDate, targetDate) {
    return request({
      url: '/admin/menus/copyMenu',
      method: 'post',
      params: {
        sourceDate,
        targetDate
      }
    })
  },

  // 获取窗口的菜单列表（简化版，最多返回2个）
  getWindowMenus(windowId, date, mealType) {
    return request({
      url: `/admin/menus/window/${windowId}`,
      method: 'get',
      params: { date, meal_type: mealType }
    })
  },

  // 创建新菜单（简化版）
  createMenu(data) {
    return request({
      url: '/admin/menus/create',
      method: 'post',
      data
    })
  },

  // 更新菜单
  updateMenu(menuId, data) {
    return request({
      url: `/admin/menus/${menuId}`,
      method: 'put',
      data
    })
  },

  // 删除菜单
  deleteMenu(menuId) {
    return request({
      url: `/admin/menus/${menuId}`,
      method: 'delete'
    })
  },

  // 激活菜单（上架）
  activateMenu(menuId) {
    return request({
      url: `/admin/menus/${menuId}/activate`,
      method: 'put'
    })
  },

  // 停用菜单（下架）
  deactivateMenu(menuId) {
    return request({
      url: `/admin/menus/${menuId}/deactivate`,
      method: 'put'
    })
  },

  // 简化的菜单切换功能 - 替换复杂的版本激活
  switchActiveMenu(menuId) {
    return request({
      url: `/admin/menus/${menuId}/switch-active`,
      method: 'put'
    })
  },

  // 互换当前与备用菜单（前端适配：实质激活备用菜单即可达到互换效果）
  // 参数示例：{ activeMenuId, standbyMenuId }
  swapMenus({ activeMenuId, standbyMenuId }) {
    // 后端已有切换为激活的接口：激活 standbyMenuId 即可
    return request({
      url: `/admin/menus/${standbyMenuId}/switch-active`,
      method: 'put'
    })
  },

  // 添加菜品到指定菜单
  addDishToMenu(menuId, dishData) {
    return request({
  url: `/admin/menu-dishes/menu/${menuId}/dish`,
  method: 'post',
  data: dishData
    })
  },

  // 从菜单移除菜品
  removeDishFromMenu(menuId, dishId) {
    return request({
  url: `/admin/menu-dishes/menu/${menuId}/dish/${dishId}`,
  method: 'delete'
    })
  },

  // 更新菜单中的菜品
  updateMenuDish(menuId, dishId, dishData) {
    return request({
  url: `/admin/menu-dishes/menu/${menuId}/dish/${dishId}`,
  method: 'put',
  data: dishData
    })
  },

  // 批量添加菜品到菜单
  batchAddDishesToMenu(menuId, dishes) {
    return request({
  url: `/admin/menu-dishes/menu/${menuId}/dishes/batch`,
  method: 'post',
  data: { dishes }
    })
  },

  // 批量发布菜单
  batchPublish(data) {
    return request({
      url: '/admin/menus/batch-publish',
      method: 'post',
      data
    })
  },

  // 批量取消发布菜单
  batchUnpublish(data) {
    return request({
      url: '/admin/menus/batch-unpublish',
      method: 'post',
      data
    })
  },

  // 获取窗口列表
  getWindows(params) {
    return request({
      url: '/admin/menus/getWindows',
      method: 'get',
      params
    })
  },

  // 获取菜品列表
  getDishes(params) {
    return request({
      url: '/admin/menus/getDishes',
      method: 'get',
      params
    })
  },

  // 更新菜品库存
  updateStock(dishId, stock) {
    return request({
      url: `/admin/menus/updateStock/${dishId}`,
      method: 'put',
      data: { stock }
    })
  },

  // 导出菜单
  exportMenu(date, params) {
    return request({
      url: '/admin/menus/exportMenu',
      method: 'get',
      params: { date, ...params },
      responseType: 'blob'
    })
  },

  // 获取高峰时段
  getPeakHours() {
    return request({
      url: '/admin/menus/getPeakHours',
      method: 'get'
    })
  },

  // 更新高峰时段
  updatePeakHours(data) {
    return request({
      url: '/admin/menus/updatePeakHours',
      method: 'post',
      data
    })
  },

  // 获取餐厅列表
  getCanteens() {
    return request({
      url: '/admin/menus/getCanteens',
      method: 'get'
    })
  },

  // 获取餐厅详情
  getCanteenDetail(id) {
    return request({
      url: `/admin/menus/getCanteenDetail/${id}`,
      method: 'get'
    })
  },

  // 获取窗口详情
  getWindowDetail(id) {
    return request({
      url: `/admin/menus/getWindowDetail/${id}`,
      method: 'get'
    })
  },

  // 添加菜品到窗口
  addDishToWindow(data) {
    return request({
      url: '/admin/menus/addDishToWindow',
      method: 'post',
      data
    })
  },

  // 更新菜品信息
  updateDish(dishId, data) {
    return request({
      url: `/admin/menus/updateDish/${dishId}`,
      method: 'put',
      data
    })
  },

  // 更新菜品状态
  updateDishStatus(dishId, data) {
    return request({
      url: `/admin/menus/updateDishStatus/${dishId}`,
      method: 'put',
      data
    })
  },

  // 从窗口移除菜品
  removeDishFromWindow(dishId) {
    return request({
      url: `/admin/menus/removeDishFromWindow/${dishId}`,
      method: 'delete'
    })
  },

  // 保存当前窗口的菜单集合（用于“保存”按钮）
  // data: { date, menus }
  saveWindowMenu(windowId, data) {
    return request({
      url: `/admin/menus/updateWindowMenu/${windowId}`,
      method: 'post',
      data
    })
  },

  // 从模板创建菜单（简化版）
  createMenuFromTemplate(data) {
    return request({
      url: '/admin/menus/createFromTemplate',
      method: 'post',
      data
    })
  },

  // 获取菜单历史（用于复制菜单功能）
  getMenuHistory(params) {
    return request({
      url: '/admin/menus/history',
      method: 'get',
      params
    })
  },

  // ============ 以下为已废弃的版本管理相关API ============
  // 注意：这些接口已被标记为废弃，建议使用上述简化的接口
  
  /*
  // 废弃 - 获取菜单版本列表
  getMenuVersions(windowId, date) {
    return request({
      url: `/admin/menus/versions/${windowId}`,
      method: 'get',
      params: { date }
    })
  },

  // 废弃 - 创建菜单版本
  createMenuVersion(data) {
    return request({
      url: '/admin/menus/versions/create',
      method: 'post',
      data
    })
  },

  // 废弃 - 创建版本分支
  createVersionBranch(data) {
    return request({
      url: '/admin/menus/versions/branch',
      method: 'post',
      data
    })
  },

  // 废弃 - 复制版本
  duplicateVersion(versionId) {
    return request({
      url: `/admin/menus/versions/${versionId}/duplicate`,
      method: 'post'
    })
  },

  // 废弃 - 删除版本
  deleteVersion(versionId) {
    return request({
      url: `/admin/menus/versions/${versionId}`,
      method: 'delete'
    })
  },

  // 废弃 - 激活版本
  activateVersion(versionId) {
    return request({
      url: `/admin/menus/versions/${versionId}/activate`,
      method: 'put'
    })
  },

  // 废弃 - 比较版本
  compareVersions(versionId1, versionId2) {
    return request({
      url: '/admin/menus/versions/compare',
      method: 'get',
      params: {
        version1: versionId1,
        version2: versionId2
      }
    })
  },

  // 废弃 - 获取菜单模板
  getTemplates() {
    return request({
      url: '/admin/menus/templates',
      method: 'get'
    })
  },

  // 废弃 - 保存菜单模板
  saveTemplate(data) {
    return request({
      url: '/admin/menus/templates',
      method: 'post',
      data
    })
  },

  // 废弃 - 获取菜单模板（新方法名）
  getMenuTemplates() {
    return request({
      url: '/admin/menu-templates',
      method: 'get'
    })
  },

  // 废弃 - 创建模板
  createTemplate(data) {
    return request({
      url: '/admin/menus/templates/create',
      method: 'post',
      data
    })
  },

  // 废弃 - 更新模板
  updateTemplate(templateId, data) {
    return request({
      url: `/admin/menus/templates/${templateId}`,
      method: 'put',
      data
    })
  },

  // 废弃 - 删除模板
  deleteTemplate(templateId) {
    return request({
      url: `/admin/menus/templates/${templateId}`,
      method: 'delete'
    })
  },

  // 废弃 - 复制模板
  duplicateTemplate(templateId) {
    return request({
      url: `/admin/menus/templates/${templateId}/duplicate`,
      method: 'post'
    })
  },

  // 废弃 - 导出模板
  exportTemplate(templateId) {
    return request({
      url: `/admin/menus/templates/${templateId}/export`,
      method: 'get',
      responseType: 'blob'
    })
  },

  // 废弃 - 导入模板
  importTemplate(data) {
    return request({
      url: '/admin/menus/templates/import',
      method: 'post',
      data
    })
  },

  // 废弃 - 应用模板
  applyTemplate(data) {
    return request({
      url: '/admin/menus/templates/apply',
      method: 'post',
      data
    })
  },

  // 废弃 - 获取模板菜品
  getTemplateDishes(templateId) {
    return request({
      url: `/admin/menus/templates/${templateId}/dishes`,
      method: 'get'
    })
  },

  // 废弃 - 批量导出模板
  batchExportTemplates(templateIds) {
    return request({
      url: '/admin/menus/templates/batch-export',
      method: 'post',
      data: { templateIds },
      responseType: 'blob'
    })
  },

  // 废弃 - 批量删除模板
  batchDeleteTemplates(templateIds) {
    return request({
      url: '/admin/menus/templates/batch-delete',
      method: 'post',
      data: { templateIds }
    })
  }
  */

  // ============ 保留的高级功能（可选） ============
  
  // 智能推荐
  getSmartRecommendations(data) {
    return request({
      url: '/admin/menus/smart-recommendations',
      method: 'post',
      data
    })
  },

  // 营养分析
  analyzeNutrition(dishes) {
    return request({
      url: '/admin/menus/analyze-nutrition',
      method: 'post',
      data: { dishes }
    })
  },

  // 价格分析
  analyzePricing(dishes) {
    return request({
      url: '/admin/menus/analyze-pricing',
      method: 'post',
      data: { dishes }
    })
  },

  // 智能分类
  smartCategorization(data) {
    return request({
      url: '/admin/menus/smart-categorization',
      method: 'post',
      data
    })
  },

  // 营养建议
  getNutritionSuggestions(dishes) {
    return request({
      url: '/admin/menus/nutrition-suggestions',
      method: 'post',
      data: { dishes }
    })
  },

  // 价格建议
  getPricingSuggestions(dishes) {
    return request({
      url: '/admin/menus/pricing-suggestions',
      method: 'post',
      data: { dishes }
    })
  },

  // 生成预览链接
  generatePreviewLink(menuId, options = {}) {
    return request({
      url: `/admin/menus/${menuId}/preview-link`,
      method: 'post',
      data: options
    })
  },

  // 获取预览数据
  getPreviewData(menuId) {
    return request({
      url: `/admin/menus/${menuId}/preview`,
      method: 'get'
    })
  },

  // 导出预览
  exportPreview(menuId, format = 'pdf') {
    return request({
      url: `/admin/menus/${menuId}/export-preview`,
      method: 'get',
      params: { format },
      responseType: 'blob'
    })
  },

  // 菜单统计
  getMenuStatistics(params) {
    return request({
      url: '/admin/menus/statistics',
      method: 'get',
      params
    })
  },

  // 菜品流行度
  getDishPopularity(params) {
    return request({
      url: '/admin/menus/dish-popularity',
      method: 'get',
      params
    })
  },

  // 营养报告
  getNutritionReport(params) {
    return request({
      url: '/admin/menus/nutrition-report',
      method: 'get',
      params
    })
  },

  // 价格报告
  getPricingReport(params) {
    return request({
      url: '/admin/menus/pricing-report',
      method: 'get',
      params
    })
  }
} 