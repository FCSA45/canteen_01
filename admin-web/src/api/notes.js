import request from '@/utils/request'

// 便签相关接口
export const notesAPI = {
  // 获取便签列表
  getNoteList(userType = 'admin') {
    return request({
      url: '/admin/notes/list',
      method: 'get',
      params: { userType }
    })
  },

  // 获取置顶便签
  getPinnedNotes(userType = 'admin') {
    return request({
      url: '/admin/notes/pinned',
      method: 'get',
      params: { userType }
    })
  },

  // 按分类获取便签
  getNotesByCategory(category, userType = 'admin') {
    return request({
      url: `/admin/notes/category/${category}`,
      method: 'get',
      params: { userType }
    })
  },

  // 获取便签详情
  getNoteDetail(id) {
    return request({
      url: `/admin/notes/${id}`,
      method: 'get'
    })
  },

  // 创建便签
  createNote(noteData, userType = 'admin') {
    return request({
      url: '/admin/notes',
      method: 'post',
      data: noteData,
      params: { userType }
    })
  },

  // 更新便签
  updateNote(id, noteData) {
    return request({
      url: `/admin/notes/${id}`,
      method: 'put',
      data: noteData
    })
  },

  // 删除便签
  deleteNote(id) {
    return request({
      url: `/admin/notes/${id}`,
      method: 'delete'
    })
  },

  // 批量删除便签
  batchDeleteNotes(ids) {
    return request({
      url: '/admin/notes/batch',
      method: 'delete',
      data: ids
    })
  },

  // 切换置顶状态
  togglePin(id, isPinned) {
    return request({
      url: `/admin/notes/${id}/pin`,
      method: 'put',
      params: { isPinned }
    })
  },

  // 更新便签状态
  updateStatus(id, status) {
    return request({
      url: `/admin/notes/${id}/status`,
      method: 'put',
      params: { status }
    })
  },

  // 获取所有便签（包括隐藏的已完成便签）
  getAllNotes(userType = 'admin') {
    return request({
      url: '/admin/notes/all',
      method: 'get',
      params: { userType }
    })
  },

  // 标记便签为已完成
  markCompleted(id) {
    return request({
      url: `/admin/notes/${id}/complete`,
      method: 'put'
    })
  },

  // 标记便签为活跃状态
  markActive(id) {
    return request({
      url: `/admin/notes/${id}/activate`,
      method: 'put'
    })
  }
} 