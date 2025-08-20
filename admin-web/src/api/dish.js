import request from '@/utils/request'

// 菜品管理相关接口
export const dishAPI = {
  // 获取菜品列表
  getList(params = {}) {
    return request({
      url: '/admin/dishes/list',
      method: 'get',
      params
    })
  },

  // 根据窗口ID获取菜品列表
  getByWindow(windowId) {
    return request({
      url: '/admin/dishes/getByWindow',
      method: 'get',
      params: { windowId }
    })
  },

  // 添加菜品
  add(data) {
    return request({
      url: '/admin/dishes/add',
      method: 'post',
      data
    })
  },

  // 更新菜品信息
  update(id, data) {
    return request({
      url: `/admin/dishes/update/${id}`,
      method: 'put',
      data
    })
  },

  // 删除菜品
  delete(id) {
    return request({
      url: `/admin/dishes/delete/${id}`,
      method: 'delete'
    })
  },

  // 批量删除菜品
  batchDelete(ids) {
    return request({
      url: '/admin/dishes/batchDelete',
      method: 'delete',
      data: { ids }
    })
  },

  // 批量更新菜品状态
  batchUpdateStatus(ids, status) {
    return request({
      url: '/admin/dishes/batchUpdateStatus',
      method: 'put',
      data: { ids, status }
    })
  },

  // 批量更新菜品价格
  batchUpdatePrice(ids, adjustType, adjustValue) {
    return request({
      url: '/admin/dishes/batchUpdatePrice',
      method: 'put',
      data: { ids, adjustType, adjustValue }
    })
  },

  // 获取菜品分类
  getCategories() {
    return request({
      url: '/admin/dishes/categories',
      method: 'get'
    })
  },

  // 更新菜品状态
  updateStatus(id, status) {
    return request({
      url: `/admin/dishes/${id}/status`,
      method: 'put',
      data: { status }
    })
  },

  // 获取窗口下的菜品（兼容性API）
  getWindowDishes(windowId) {
    return request({
      url: `/admin/windows/${windowId}/dishes`,
      method: 'get'
    })
  },

  // 更新菜品排序
  updateSort(id, sort) {
    return request({
      url: `/admin/dishes/${id}/sort`,
      method: 'put',
      data: { sort }
    })
  },

  // 获取菜品统计数据
  getStatistics(params = {}) {
    return request({
      url: '/admin/dishes/statistics',
      method: 'get',
      params
    })
  },

  // 上传菜品图片
  uploadImage(data) {
    return request({
      url: '/admin/dishes/image',
      method: 'post',
      data
    })
  },

  // 导出菜品数据
  export(params = {}) {
    return request({
      url: '/admin/dishes/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 更新菜品库存
  updateStock(dishId, stock, warningThreshold) {
    return request({
      url: `/admin/dishes/updateStock`,
      method: 'put',
      data: { dishId, stock, warning_threshold: warningThreshold }
    })
  },

  // 导入菜品数据（JSON格式）
  import(dishList) {
    return request({
      url: '/admin/dishes/import',
      method: 'post',
      data: dishList
    })
  },

  // 导入菜品数据（Excel文件）
  importExcel(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: '/admin/dishes/import/excel',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 下载Excel导入模板
  downloadTemplate() {
    return request({
      url: '/admin/dishes/template/excel',
      method: 'get',
      responseType: 'blob',
      withCredentials: false // 文件下载不需要凭证
    })
  },

  // 批量分配菜品到窗口
  batchAssign(ids, windowId) {
    return request({
      url: '/admin/dishes/batchAssign',
      method: 'post',
      data: { ids, windowId }
    })
  }
} 