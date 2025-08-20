import request from '@/utils/request'

// 库存管理相关接口
export const inventoryAPI = {
  // 获取库存列表
  getList(params) {
    return request({
      url: '/admin/inventory',
      method: 'get',
      params
    })
  },

  // 添加物料
  add(data) {
    return request({
      url: '/admin/inventory',
      method: 'post',
      data
    })
  },

  // 更新物料信息
  update(id, data) {
    return request({
      url: `/admin/inventory/${id}`,
      method: 'put',
      data
    })
  },

  // 删除物料
  delete(id) {
    return request({
      url: `/admin/inventory/${id}`,
      method: 'delete'
    })
  },

  // 批量删除物料
  batchDelete(ids) {
    return request({
      url: '/admin/inventory/batch-delete',
      method: 'delete',
      data: ids
    })
  },

  // 出库操作
  stockOut(id, data) {
    return request({
      url: `/admin/inventory/${id}/stock-out`,
      method: 'post',
      data
    })
  },

  // 批量导入
  batchImport(data) {
    return request({
      url: '/admin/inventory/batch-import',
      method: 'post',
      data,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 导出数据
  export(params) {
    return request({
      url: '/admin/inventory/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 获取库存记录
  getRecords(id, params) {
    return request({
      url: `/admin/inventory/${id}/records`,
      method: 'get',
      params
    })
  },

  // 获取库存预警设置
  getAlertSettings() {
    return request({
      url: '/admin/inventory/alert-settings',
      method: 'get'
    })
  },

  // 更新库存预警设置
  updateAlertSettings(data) {
    return request({
      url: '/admin/inventory/alert-settings',
      method: 'put',
      data
    })
  },

  // 添加 restock 方法
  restock(id, data) {
    return request({
      url: `/admin/inventory/${id}/restock`,
      method: 'post',
      data
    })
  },

  // 获取物料类型字典
  getMaterialTypes() {
    return request({
      url: '/admin/inventory/types',
      method: 'get'
    })
  },

  // 获取库存状态字典
  getStatusOptions() {
    return request({
      url: '/admin/inventory/status-options',
      method: 'get'
    })
  },

  // 下载导入模板
  downloadTemplate() {
    return request({
      url: '/admin/inventory/template',
      method: 'get',
      responseType: 'blob'
    })
  },

  // 获取餐厅列表
  getRestaurants() {
    return request({
      url: '/admin/inventory/restaurants',
      method: 'get'
    })
  }
} 