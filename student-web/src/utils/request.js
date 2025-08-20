import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '../router'
import Result from '@/utils/result'
import { useUserStore } from '@/stores/user'

// 创建 axios 实例
const service = axios.create({
  baseURL: import.meta.env.DEV ? '' : (import.meta.env.VITE_STUDENT_API_URL || 'http://60.205.136.133:8080'), // 开发环境使用代理，生产环境使用完整API地址
  timeout: 180000, // 请求超时时间（180秒，与后端Ollama超时时间保持一致）
  withCredentials: false, // 改为 false，除非后端特别配置了允许携带凭证
  headers: {
    'Content-Type': 'application/json;charset=utf-8',
    // 添加跨域请求头
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
    'Access-Control-Allow-Headers': 'Origin, Content-Type, Accept, Authorization'
  }
})

// 是否正在刷新token
let isRefreshing = false
// 重试队列
let requests = []

// 请求拦截器
service.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers['Authorization'] = `Bearer ${userStore.token}`
    }

    // 处理请求数据
    if (config.method === 'post' || config.method === 'put') {
      // 如果是FormData，特殊处理
      if (config.data instanceof FormData) {
        // 删除Content-Type，让浏览器自动设置边界值
        if (config.headers['Content-Type'] === 'multipart/form-data') {
          delete config.headers['Content-Type']
        }
      } else {
        // 移除空值参数
        const data = { ...config.data }
        Object.keys(data).forEach(key => {
          if (data[key] === null || data[key] === undefined || data[key] === '') {
            delete data[key]
          }
        })
        config.data = data
      }
    }

    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 特殊处理AI相关接口 - 直接返回响应数据
    if (response.config.url && response.config.url.includes('/ai/') && response.status === 200) {
      console.log('AI接口特殊处理被触发，请求URL:', response.config.url)
      console.log('AI接口原始响应:', res)
      // 直接返回后端的Result格式，与其他接口保持一致
      return res
    }
    
    if (res.code === Result.CODE.SUCCESS) {
      return res
    }
    
    // 处理特定错误
    switch(res.code) {
      case Result.CODE.TOKEN_EXPIRED:
      case Result.CODE.TOKEN_INVALID:
        router.push('/login')
        break
        
      case Result.CODE.ADMIN_LOGIN_AUTH:
      case Result.CODE.APP_LOGIN_AUTH:
        router.push('/login')
        break
        
      default:
        ElMessage.error(res.message || '操作失败')
    }
    
    return Promise.reject(res)
  },
  error => {
    console.error('请求错误详情:', error.response?.data)
    console.error('完整错误信息:', error)
    
    if (error.response) {
      const errorData = error.response.data
      
      // 检查是否是JWT过期错误（包括500状态码中的JWT过期）
      if (errorData.message && errorData.message.includes('JWT expired')) {
        console.warn('检测到JWT过期，自动跳转登录页面')
        handleLogout()
        return Promise.reject(error)
      }
      
      switch (error.response.status) {
        case 400:
          ElMessage.error('请求参数错误: ' + (errorData.message || errorData.error || ''))
          break
        case 401:
          // 401未授权，通常是token过期或无效
          console.warn('401未授权，可能是token过期')
          handleLogout()
          break
        case 500:
          // 检查500错误中是否包含JWT过期信息
          if (errorData.message && errorData.message.includes('JWT expired')) {
            console.warn('500错误中检测到JWT过期')
            handleLogout()
          } else {
            ElMessage.error('服务器错误: ' + (errorData.message || errorData.error || '内部错误'))
            console.error('详细错误:', errorData)
          }
          break
        default:
          ElMessage.error(errorData.message || errorData.error || '请求失败')
      }
    } else if (error.request) {
      ElMessage.error('网络连接失败，请检查网络设置')
    } else {
      ElMessage.error('请求配置错误')
    }
    return Promise.reject(error)
  }
)

// 处理未授权情况
const handleUnauthorized = async (failedRequest) => {
  if (isRefreshing) {
    // 将请求加入重试队列
    return new Promise(resolve => {
      requests.push(() => {
        resolve(service(failedRequest))
      })
    })
  }

  isRefreshing = true

  try {
    // 尝试刷新 token
    const response = await service.post('/auth/refresh-token', {
      refreshToken: localStorage.getItem('refreshToken')
    })
    
    if (response.code === 200) {
      // 更新 token
      const { token, refreshToken: newRefreshToken } = response.data
      localStorage.setItem('token', token)
      localStorage.setItem('refreshToken', newRefreshToken)

      // 重试队列中的请求
      requests.forEach(callback => callback())
      requests = []

      // 重试失败的请求
      return service(failedRequest)
    } else {
      // token 刷新失败，需要重新登录
      handleLogout()
    }
  } catch (error) {
    handleLogout()
  } finally {
    isRefreshing = false
  }
}

// 处理登出
const handleLogout = () => {
  // 清理本地存储
  localStorage.removeItem('token')
  localStorage.removeItem('refreshToken')
  localStorage.removeItem('user')
  
  // 清理用户状态
  const userStore = useUserStore()
  userStore.clearUserInfo()
  
  // 显示友好的提示并跳转
  ElMessageBox.confirm(
    '登录状态已过期，请重新登录以继续使用',
    '登录过期提示',
    {
      confirmButtonText: '立即登录',
      cancelButtonText: '稍后再说',
      type: 'warning',
      center: true
    }
  ).then(() => {
    // 保存当前页面路径，登录后可以返回
    const currentPath = router.currentRoute.value.fullPath
    router.push(`/login?redirect=${encodeURIComponent(currentPath)}`)
  }).catch(() => {
    // 用户选择稍后再说，也跳转到登录页面
    router.push('/login')
  })
}

// 请求方法封装
const http = {
  get(url, params, config = {}) {
    return service.get(url, { params, ...config })
  },

  post(url, data, config = {}) {
    return service.post(url, data, config)
  },

  put(url, data, config = {}) {
    return service.put(url, data, config)
  },

  delete(url, params, config = {}) {
    return service.delete(url, { params, ...config })
  },

  // 上传文件
  upload(url, file, onUploadProgress) {
    const formData = new FormData()
    formData.append('file', file)

    return service.post(url, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      onUploadProgress
    })
  },

  // 下载文件
  download(url, params, fileName) {
    return service.get(url, {
      params,
      responseType: 'blob'
    }).then(response => {
      const blob = new Blob([response.data])
      const link = document.createElement('a')
      link.href = window.URL.createObjectURL(blob)
      link.download = fileName || getFileNameFromResponse(response)
      link.click()
      window.URL.revokeObjectURL(link.href)
    })
  }
}

// 从响应头获取文件名
const getFileNameFromResponse = (response) => {
  const contentDisposition = response.headers['content-disposition']
  if (contentDisposition) {
    const matches = contentDisposition.match(/filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/)
    if (matches && matches[1]) {
      return decodeURIComponent(matches[1].replace(/['"]/g, ''))
    }
  }
  return 'download'
}

// 导出 service 实例作为默认导出（可以直接作为函数调用）
// 同时也导出 http 对象（提供方法封装）
export { http }
export default service 