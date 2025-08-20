/**
 * 菜品列表相关工具函数
 */

// 口味选项
export const tasteOptions = [
  { label: '麻辣', value: 'spicy' },
  { label: '清淡', value: 'light' },
  { label: '酸甜', value: 'sweet' },
  { label: '咸鲜', value: 'savory' }
]

// 获取口味标签文本
export const getTasteLabel = (taste) => {
  const tasteMap = {
    'spicy': '麻辣',
    'light': '清淡',
    'sweet': '甜味',
    'savory': '咸鲜'
  }
  return tasteMap[taste] || taste
}

// 获取口味标签类型
export const getTasteTagType = (taste) => {
  const typeMap = {
    'spicy': 'danger',
    'light': 'info',
    'sweet': 'warning',
    'savory': 'success'
  }
  return typeMap[taste] || 'info'
}

// 获取分类标签类型
export const getCategoryType = (category) => {
  const typeMap = {
    '川菜': 'danger',    // 红色
    '本帮菜': 'warning', // 黄色
    '粤菜': 'success',   // 绿色
    '面食': 'primary',   // 蓝色
    '素菜': 'info',      // 灰色
    '饮品': 'info'      // 默认使用 info 类型
  }
  return typeMap[category] || 'info' // 如果没有匹配的类型，返回 info
}

// 防抖函数
export const debounce = (fn, delay) => {
  let timer = null
  return function (...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => fn.apply(this, args), delay)
  }
}

// 保存当前状态
export const saveCurrentState = (state) => {
  localStorage.setItem('dishListState', JSON.stringify(state))
} 