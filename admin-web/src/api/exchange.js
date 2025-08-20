import { http } from '@/utils/request'

/**
 * 积分兑换管理相关接口
 */
export const exchangeAPI = {
  /**
   * 上传单张图片（MinIO）
   * @param {File} file - 图片文件
   * @param {string} type - 业务类型，默认 exchange
   */
  uploadImage(file, type = 'exchange') {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('type', type)
    return http.post('/admin/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  /**
   * 批量上传图片
   * @param {File[]} files - 图片文件数组
   * @param {string} type - 业务类型
   */
  uploadImages(files = [], type = 'exchange') {
    const formData = new FormData()
    files.forEach(f => formData.append('files', f))
    formData.append('type', type)
    return http.post('/admin/upload/images', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  /**
   * 验证兑换码
   * @param {string} exchangeCode - 兑换码
   * @param {string} claimLocation - 领取地点
   * @returns {Promise}
   */
  verifyExchangeCode(exchangeCode, claimLocation = '食堂服务台') {
    return http.post('/api/admin/points/exchange/verify', null, {
      params: { exchangeCode, claimLocation }
    })
  },

  /**
   * 查询兑换码信息
   * @param {string} exchangeCode - 兑换码
   * @returns {Promise}
   */
  getExchangeCodeInfo(exchangeCode) {
    return http.get(`/api/admin/points/exchange/code/info/${exchangeCode}`)
  },

  /**
   * 获取兑换记录列表
   * @param {Object} params - 查询参数
   * @param {string} [params.status] - 状态筛选
   * @param {string} [params.category] - 物品分类
   * @param {string} [params.username] - 用户名搜索
   * @param {string} [params.startDate] - 开始日期
   * @param {string} [params.endDate] - 结束日期
   * @param {number} [params.page] - 页码
   * @param {number} [params.size] - 每页大小
   * @returns {Promise}
   */
  getExchangeRecords(params) {
    return http.get('/api/admin/points/exchange/records', params)
  },

  /**
   * 获取兑换物品管理列表
   * @param {Object} params - 查询参数
   * @param {string} [params.category] - 分类筛选
   * @param {string} [params.status] - 状态筛选
   * @param {string} [params.orderBy] - 排序方式
   * @param {number} [params.page] - 页码
   * @param {number} [params.size] - 每页大小
   * @returns {Promise}
   */
  getExchangeItems(params) {
    return http.get('/api/admin/points/exchange/items', params)
  },

  /**
   * 添加兑换物品
   * @param {Object} itemData - 物品数据
   * @param {string} itemData.name - 物品名称
   * @param {string} itemData.category - 物品分类
   * @param {number} itemData.pointsRequired - 所需积分
   * @param {number} [itemData.originalPrice] - 市场价格
   * @param {string} [itemData.description] - 物品描述
   * @param {number} [itemData.stock] - 库存数量
   * @param {string} [itemData.brand] - 品牌
   * @param {Object} [itemData.specifications] - 规格参数
   * @param {number} [itemData.weight] - 重量
   * @param {Array} [itemData.tags] - 标签
   * @param {boolean} [itemData.isFeatured] - 是否精选
   * @param {boolean} [itemData.isNew] - 是否新品
   * @param {boolean} [itemData.isHot] - 是否热门
   * @param {number} [itemData.sort] - 排序
   * @param {string} [itemData.status] - 状态
   * @param {number} [itemData.validDays] - 兑换码有效天数
   * @param {string} [itemData.exchangeLocation] - 兑换地点
   * @param {string} [itemData.remark] - 备注
   * @returns {Promise}
   */
  addExchangeItem(itemData) {
    return http.post('/api/admin/points/exchange/items', itemData)
  },

  /**
   * 更新兑换物品
   * @param {number} itemId - 物品ID
   * @param {Object} itemData - 物品数据
   * @returns {Promise}
   */
  updateExchangeItem(itemId, itemData) {
    return http.put(`/api/admin/points/exchange/items/${itemId}`, itemData)
  },

  /**
   * 更新物品状态
   * @param {number} itemId - 物品ID
   * @param {string} status - 状态 (active/inactive/sold_out)
   * @returns {Promise}
   */
  updateItemStatus(itemId, status) {
    return http.put(`/api/admin/points/exchange/items/${itemId}/status`, null, {
      params: { status }
    })
  },

  /**
   * 更新物品库存
   * @param {number} itemId - 物品ID
   * @param {number} stock - 库存数量
   * @param {string} operation - 操作类型 (set/add/subtract)
   * @returns {Promise}
   */
  updateItemStock(itemId, stock, operation = 'set') {
    return http.put(`/api/admin/points/exchange/items/${itemId}/stock`, null, {
      params: { stock, operation }
    })
  },

  /**
   * 删除兑换物品（有历史记录则自动改为下架）
   * @param {number} itemId - 物品ID
   */
  deleteExchangeItem(itemId) {
    return http.delete(`/api/admin/points/exchange/items/${itemId}`)
  },

  /**
   * 获取兑换统计概览
   * @param {number} days - 统计天数
   * @returns {Promise}
   */
  getStatisticsOverview(days = 7) {
    return http.get('/api/admin/points/exchange/statistics/overview', { days })
  },

  /**
   * 获取物品统计
   * @param {Object} params - 查询参数
   * @param {number} [params.days] - 统计天数
   * @param {string} [params.orderBy] - 排序方式
   * @param {number} [params.limit] - 限制数量
   * @returns {Promise}
   */
  getItemStatistics(params) {
    return http.get('/api/admin/points/exchange/statistics/items', params)
  },

  // ====== 兑换地点管理相关接口 ======

  /**
   * 分页查询兑换地点列表
   * @param {Object} params - 查询参数
   * @param {string} [params.name] - 地点名称
   * @param {string} [params.locationType] - 地点类型
   * @param {string} [params.status] - 状态
   * @param {number} [params.canteenId] - 关联食堂ID
   * @param {number} [params.page] - 页码
   * @param {number} [params.size] - 每页大小
   * @returns {Promise}
   */
  getExchangeLocations(params) {
    return http.get('/api/admin/exchange/locations', params)
  },

  /**
   * 根据ID查询兑换地点详情
   * @param {number} locationId - 地点ID
   * @returns {Promise}
   */
  getExchangeLocationById(locationId) {
    return http.get(`/api/admin/exchange/locations/${locationId}`)
  },

  /**
   * 添加兑换地点
   * @param {Object} locationData - 地点数据
   * @param {string} locationData.name - 地点名称
   * @param {string} locationData.code - 地点编码
   * @param {string} [locationData.address] - 详细地址
   * @param {string} [locationData.contactPerson] - 联系人
   * @param {string} [locationData.contactPhone] - 联系电话
   * @param {string} [locationData.workingHours] - 工作时间
   * @param {string} [locationData.locationType] - 地点类型
   * @param {number} [locationData.canteenId] - 关联食堂ID
   * @param {number} [locationData.capacity] - 日处理能力
   * @param {number} [locationData.longitude] - 经度
   * @param {number} [locationData.latitude] - 纬度
   * @param {string} [locationData.description] - 地点描述
   * @param {string} [locationData.notice] - 领取须知
   * @param {number} [locationData.sort] - 排序权重
   * @param {string} [locationData.status] - 状态
   * @returns {Promise}
   */
  addExchangeLocation(locationData) {
    return http.post('/api/admin/exchange/locations', locationData)
  },

  /**
   * 更新兑换地点
   * @param {number} locationId - 地点ID
   * @param {Object} locationData - 地点数据
   * @returns {Promise}
   */
  updateExchangeLocation(locationId, locationData) {
    return http.put(`/api/admin/exchange/locations/${locationId}`, locationData)
  },

  /**
   * 删除兑换地点
   * @param {number} locationId - 地点ID
   * @returns {Promise}
   */
  deleteExchangeLocation(locationId) {
    return http.delete(`/api/admin/exchange/locations/${locationId}`)
  },

  /**
   * 批量删除兑换地点
   * @param {Array<number>} locationIds - 地点ID列表
   * @returns {Promise}
   */
  batchDeleteExchangeLocations(locationIds) {
    return http.delete('/api/admin/exchange/locations/batch', {
      data: locationIds
    })
  },

  /**
   * 更新地点状态
   * @param {number} locationId - 地点ID
   * @param {string} status - 新状态
   * @returns {Promise}
   */
  updateLocationStatus(locationId, status) {
    return http.put(`/api/admin/exchange/locations/${locationId}/status`, null, {
      params: { status }
    })
  },

  /**
   * 查询所有可用的地点（用于选择列表）
   * @returns {Promise}
   */
  getActiveExchangeLocations() {
    return http.get('/api/admin/exchange/locations/active')
  },

  /**
   * 根据地点类型查询地点列表
   * @param {string} locationType - 地点类型
   * @returns {Promise}
   */
  getLocationsByType(locationType) {
    return http.get(`/api/admin/exchange/locations/type/${locationType}`)
  },

  /**
   * 为物品设置兑换地点
   * @param {number} itemId - 物品ID
   * @param {Array<number>} locationIds - 地点ID列表
   * @param {number} [defaultLocationId] - 默认地点ID
   * @returns {Promise}
   */
  setItemLocations(itemId, locationIds, defaultLocationId) {
    const params = { locationIds: locationIds.join(',') }
    if (defaultLocationId) {
      params.defaultLocationId = defaultLocationId
    }
    return http.post(`/api/admin/exchange/locations/item/${itemId}`, null, {
      params
    })
  },

  /**
   * 根据物品ID查询可用的兑换地点列表
   * @param {number} itemId - 物品ID
   * @returns {Promise}
   */
  getLocationsByItemId(itemId) {
    return http.get(`/api/admin/exchange/locations/item/${itemId}`)
  },

  /**
   * 校验地点编码是否唯一
   * @param {string} code - 地点编码
   * @param {number} [excludeId] - 排除的地点ID
   * @returns {Promise}
   */
  checkLocationCodeUnique(code, excludeId) {
    const params = { code }
    if (excludeId) {
      params.excludeId = excludeId
    }
    return http.get('/api/admin/exchange/locations/check-code', { params })
  }
}

// 导出API
export default exchangeAPI 