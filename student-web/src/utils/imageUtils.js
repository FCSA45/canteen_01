/**
 * 图片URL处理工具
 */

// 获取图片服务器配置
const getImageServerConfig = () => {
  // 从环境变量获取配置，如果没有则使用默认值
  const imageBaseUrl = import.meta.env.VITE_IMAGE_BASE_URL || 'http://60.205.136.133:9000'
  const imageBucket = import.meta.env.VITE_IMAGE_BUCKET || 'guet'
  
  return {
    baseUrl: imageBaseUrl,
    bucket: imageBucket
  }
}

/**
 * 转换MinIO图片URL
 * 将内网地址转换为外网可访问地址
 * @param {string} imageUrl - 原始图片URL
 * @returns {string} - 转换后的图片URL
 */
export const transformImageUrl = (imageUrl) => {
  if (!imageUrl || typeof imageUrl !== 'string') {
    return ''
  }
  
  // 如果已经是http/https开头的完整URL
  if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
    const config = getImageServerConfig()
    
    // 检查是否是内网MinIO地址，需要替换
    if (imageUrl.includes('192.168.192.101:9000') || 
        imageUrl.includes('localhost:9000') ||
        imageUrl.includes('127.0.0.1:9000')) {
      
      // 提取路径部分（去掉协议和域名）
      const urlObj = new URL(imageUrl)
      const pathname = urlObj.pathname
      
      // 重新构建URL
      return `${config.baseUrl}${pathname}`
    }
    
    return imageUrl
  }
  
  // 如果是相对路径，构建完整URL
  const config = getImageServerConfig()
  const cleanPath = imageUrl.startsWith('/') ? imageUrl : `/${config.bucket}/${imageUrl}`
  
  return `${config.baseUrl}${cleanPath}`
}

/**
 * 批量转换图片URL
 * @param {Array} items - 包含图片URL的对象数组
 * @param {string|Array} imageFields - 图片字段名或字段名数组
 * @returns {Array} - 转换后的数组
 */
export const transformImageUrls = (items, imageFields = ['image_url', 'imageUrl', 'image']) => {
  if (!Array.isArray(items)) {
    return items
  }
  
  const fields = Array.isArray(imageFields) ? imageFields : [imageFields]
  
  return items.map(item => {
    const transformedItem = { ...item }
    
    fields.forEach(field => {
      if (transformedItem[field]) {
        transformedItem[field] = transformImageUrl(transformedItem[field])
      }
    })
    
    return transformedItem
  })
}

/**
 * 获取默认图片URL
 * @param {string} type - 图片类型 (dish, user, canteen等)
 * @returns {string} - 默认图片URL
 */
export const getDefaultImageUrl = (type = 'dish') => {
  const defaults = {
    dish: '/images/default-dish.jpg',
    user: '/images/default-avatar.jpg',
    canteen: '/images/default-canteen.jpg'
  }
  
  return defaults[type] || defaults.dish
}

/**
 * 处理图片加载错误
 * @param {Event} event - 图片加载错误事件
 * @param {string} type - 图片类型
 */
export const handleImageError = (event, type = 'dish') => {
  const img = event.target
  if (img && !img.dataset.errorHandled) {
    img.dataset.errorHandled = 'true'
    img.src = getDefaultImageUrl(type)
  }
}

export default {
  transformImageUrl,
  transformImageUrls,
  getDefaultImageUrl,
  handleImageError
}

// 测试转换功能
if (import.meta.env.DEV) {
  console.log('图片URL转换工具已加载');
  console.log('测试转换:', transformImageUrl('http://192.168.192.101:9000/guet/admin/dishes/images/444_20250610_184305_9b0e2105.jpeg'));
} 