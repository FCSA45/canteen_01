import request, { http } from '@/utils/request'

// 设置是否使用模拟数据（可以通过环境变量或配置控制）
const USE_MOCK_DATA = false;

// 员工管理模拟数据
const staffMockData = {
  // 员工列表模拟数据
  list: [
    { id: 1, name: '张三', phone: '13800000001', email: 'zhangsan@example.com', department: '餐饮部', role: '厨师', status: 1, create_time: '2023-01-15 09:00:00' },
    { id: 2, name: '李四', phone: '13800000002', email: 'lisi@example.com', department: '餐饮部', role: '服务员', status: 1, create_time: '2023-01-16 10:00:00' },
    { id: 3, name: '王五', phone: '13800000003', email: 'wangwu@example.com', department: '管理部', role: '经理', status: 1, create_time: '2023-01-17 11:00:00' },
    { id: 4, name: '赵六', phone: '13800000004', email: 'zhaoliu@example.com', department: '财务部', role: '会计', status: 1, create_time: '2023-01-18 12:00:00' },
    { id: 5, name: '钱七', phone: '13800000005', email: 'qianqi@example.com', department: '餐饮部', role: '厨师', status: 0, create_time: '2023-01-19 13:00:00' },
    { id: 6, name: '孙八', phone: '13800000006', email: 'sunba@example.com', department: '餐饮部', role: '服务员', status: 1, create_time: '2023-01-20 14:00:00' },
    { id: 7, name: '周九', phone: '13800000007', email: 'zhoujiu@example.com', department: '管理部', role: '主管', status: 1, create_time: '2023-01-21 15:00:00' },
    { id: 8, name: '吴十', phone: '13800000008', email: 'wushi@example.com', department: '餐饮部', role: '服务员', status: 0, create_time: '2023-01-22 16:00:00' },
    { id: 9, name: '郑十一', phone: '13800000009', email: 'zhengshiyi@example.com', department: '餐饮部', role: '厨师', status: 1, create_time: '2023-01-23 17:00:00' },
    { id: 10, name: '王十二', phone: '13800000010', email: 'wangshier@example.com', department: '管理部', role: '经理', status: 1, create_time: '2023-01-24 18:00:00' }
  ],
  
  // 员工角色模拟数据
  roles: [
    { id: 1, name: '厨师', description: '负责菜品制作' },
    { id: 2, name: '服务员', description: '负责前台服务' },
    { id: 3, name: '经理', description: '负责餐厅管理' },
    { id: 4, name: '主管', description: '负责部门管理' },
    { id: 5, name: '会计', description: '负责财务管理' }
  ],
  
  // 员工部门模拟数据
  departments: [
    { id: 1, name: '餐饮部', description: '负责餐饮服务' },
    { id: 2, name: '管理部', description: '负责整体管理' },
    { id: 3, name: '财务部', description: '负责财务管理' },
    { id: 4, name: '采购部', description: '负责食材采购' },
    { id: 5, name: '后勤部', description: '负责后勤保障' }
  ],
  
  // 窗口模拟数据
  windows: [
    { id: 101, name: '特色炒菜', canteen_id: 1, canteen: '中央食堂', location: '一楼', status: 1 },
    { id: 102, name: '面食窗口', canteen_id: 1, canteen: '中央食堂', location: '一楼', status: 1 },
    { id: 103, name: '快餐窗口', canteen_id: 1, canteen: '中央食堂', location: '二楼', status: 1 },
    { id: 201, name: '川湘菜', canteen_id: 2, canteen: '沁园餐厅', location: '一楼', status: 1 },
    { id: 202, name: '粤式炒菜', canteen_id: 2, canteen: '沁园餐厅', location: '一楼', status: 1 },
    { id: 203, name: '东北菜', canteen_id: 2, canteen: '沁园餐厅', location: '二楼', status: 1 },
    { id: 301, name: '清真窗口', canteen_id: 3, canteen: '馨园餐厅', location: '一楼', status: 1 },
    { id: 302, name: '西式快餐', canteen_id: 3, canteen: '馨园餐厅', location: '一楼', status: 1 },
    { id: 303, name: '特色小吃', canteen_id: 3, canteen: '馨园餐厅', location: '二楼', status: 1 }
  ]
};

/**
 * 员工管理相关接口
 */
export const staffAPI = {
  /**
   * 获取员工列表
   * @param {Object} params - 查询参数
   * @param {number} params.page - 页码
   * @param {number} params.limit - 每页数量
   * @param {string} [params.keyword] - 搜索关键词
   * @param {string} [params.email] - 邮箱地址
   * @param {number} [params.gender] - 性别
   * @param {string} [params.windowId] - 窗口ID
   * @param {string} [params.restaurantId] - 餐厅ID
   * @param {string} [params.status] - 状态
   * @returns {Promise}
   */
  getStaffList(params) {
    return http.get('/admin/staff/list', params);
  },

  /**
   * 获取员工详情
   * @param {string|number} id - 员工ID
   * @returns {Promise}
   */
  getStaffDetail(id) {
    return http.get(`/admin/staff/${id}`);
  },

  /**
   * 新增员工
   * @param {Object} data - 员工数据
   * @param {string} data.username - 用户名
   * @param {string} data.password - 密码
   * @param {string} data.realName - 真实姓名
   * @param {string} data.phone - 手机号
   * @param {string} data.email - 邮箱
   * @param {number} data.gender - 性别(1:男 2:女)
   * @param {string} data.idCard - 身份证号
   * @param {number} data.restaurantId - 餐厅ID
   * @param {string} data.hireDate - 入职日期
   * @returns {Promise}
   */
  createStaff(data) {
    return http.post('/admin/staff', data);
  },

  /**
   * 更新员工信息
   * @param {string|number} id - 员工ID
   * @param {Object} data - 员工更新数据
   * @returns {Promise}
   */
  updateStaff(id, data) {
    return http.put(`/admin/staff/${id}`, data);
  },

  /**
   * 删除员工
   * @param {string|number} id - 员工ID
   * @returns {Promise}
   */
  deleteStaff(id) {
    return http.delete(`/admin/staff/${id}`);
  },

  /**
   * 更新员工状态
   * @param {string|number} id - 员工ID
   * @param {number} status - 状态(0:禁用,1:启用)
   * @returns {Promise}
   */
  updateStaffStatus(id, status) {
    return http.put(`/admin/staff/${id}/status`, { status });
  },

  /**
   * 批量删除员工
   * @param {Array} ids - 员工ID数组
   * @returns {Promise}
   */
  batchDeleteStaff(ids) {
    return http.delete('/admin/staff/batch', { ids });
  },

  /**
   * 获取员工角色列表
   * @returns {Promise}
   */
  getStaffRoles() {
    return http.get('/admin/staff/roles');
  },

  /**
   * 获取部门列表
   * @returns {Promise}
   */
  getStaffDepartments() {
    return http.get('/admin/staff/departments');
  },

  /**
   * 分配角色
   * @param {string|number} id - 员工ID
   * @param {Array} roleIds - 角色ID数组
   * @returns {Promise}
   */
  assignRoles(id, roleIds) {
    return http.put(`/admin/staff/${id}/roles`, { roleIds });
  },

  /**
   * 重置密码
   * @param {string|number} id - 员工ID
   * @returns {Promise}
   */
  resetPassword(id) {
    return http.put(`/admin/staff/${id}/reset-password`);
  },

  /**
   * 获取餐厅列表
   * @returns {Promise}
   */
  getRestaurants() {
    return http.get('/admin/staff/restaurants');
  },

  /**
   * 获取窗口列表
   * @param {Object} params - 查询参数
   * @param {number} [params.restaurantId] - 餐厅ID
   * @returns {Promise}
   */
  getWindows(params = {}) {
    return http.get('/admin/staff/windows', params);
  },



  /**
   * 导出员工数据
   * @param {Object} params - 查询参数
   * @returns {Promise}
   */
  export(params) {
    return http.download('/admin/staff/export', params, '员工数据.xlsx');
  },

  /**
   * 下载导入模板
   * @returns {Promise}
   */
  downloadTemplate() {
    return http.download('/admin/staff/template', {}, '员工导入模板.xlsx');
  },

  /**
   * 批量导入员工
   * @param {File} file - Excel文件
   * @param {Function} [onProgress] - 上传进度回调
   * @returns {Promise}
   */
  batchImport(file, onProgress) {
    return http.upload('/admin/staff/import', file, onProgress);
  }
}; 