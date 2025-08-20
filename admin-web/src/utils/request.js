import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '../router'
import Result from '@/utils/result'
import { useUserStore } from '@/stores/user'

// 全局状态，用于存储错误处理UI组件的引用
let globalErrorHandlers = {
  showGlobalError: null
};

// 注册全局错误处理UI组件
export const registerErrorHandlers = (handlers) => {
  if (handlers.showGlobalError) {
    globalErrorHandlers.showGlobalError = handlers.showGlobalError;
  }
};

// 创建一个axios实例
const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://60.205.136.133:8081', // 根据环境变量指向后端服务器地址
  timeout: 10000, // 请求超时时间调整为10秒，避免频繁超时
  withCredentials: true, // 跨域请求时是否需要使用凭证
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 在发送请求之前的处理
    const userStore = useUserStore()
    
    // 如果存在token，将其添加到Authorization请求头
    if (userStore.token) {
      config.headers['Authorization'] = `Bearer ${userStore.token}`
    }
    
    return config
  },
  error => {
    console.error('请求拦截器错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // 对于文件下载等Blob类型响应，直接返回原始response，不进行业务逻辑判断
    if (response.data instanceof Blob) {
      return response
    }
    
    const res = response.data
    
    if (res.code === Result.CODE.SUCCESS) {
      return res
    }
    
    // 处理特定错误
    switch(res.code) {
      case Result.CODE.TOKEN_EXPIRED:
      case Result.CODE.TOKEN_INVALID:
        console.warn('🔑 Token过期或无效，跳转到登录页')
        if (globalErrorHandlers.showGlobalError) {
          globalErrorHandlers.showGlobalError({
            type: 'permission',
            title: '登录已过期',
            message: '您的登录已过期，请重新登录',
            onRetry: () => router.push('/login')
          })
        } else {
          router.push('/login')
        }
        break
        
      case Result.CODE.ADMIN_LOGIN_AUTH:
      case Result.CODE.APP_LOGIN_AUTH:
        console.warn('🚫 权限不足，跳转到登录页')
        if (globalErrorHandlers.showGlobalError) {
          globalErrorHandlers.showGlobalError({
            type: 'permission',
            title: '访问受限',
            message: '您没有权限访问此资源，请登录或联系管理员',
            onRetry: () => router.push('/login')
          })
        } else {
          router.push('/login')
        }
        break
        
      default:
        console.warn('❌ 业务逻辑错误:', res)
        if (globalErrorHandlers.showGlobalError) {
          globalErrorHandlers.showGlobalError({
            type: 'unknown',
            message: res.message || '操作失败'
          })
        } else {
          ElMessage.error(res.message || '操作失败')
        }
    }
    
    return Promise.reject(res)
  },
  error => {
    // 减少错误输出频率，避免console循环
    if (import.meta.env.MODE === 'development' && !error.config?._loggedError) {
      error.config._loggedError = true
      console.group('🚨 API请求错误详情')
      console.error('Error response:', error.response?.data)
      console.error('Error status:', error.response?.status)
      console.error('Request config:', {
        url: error.config?.url,
        method: error.config?.method
      })
      console.groupEnd()
    }
    
    // 网络连接错误 - 完全静默处理，不触发全局错误UI
    if (error.code === 'ERR_NETWORK' || 
        error.code === 'ECONNABORTED' || 
        error.code === 'ECONNREFUSED' || 
        error.message?.includes('Network Error') ||
        error.message?.includes('timeout')) {
      
      // 静默处理网络错误，避免错误循环
      error.isNetworkError = true
      return Promise.reject(error)
    }
    
    if (error.response) {
      const errorData = error.response.data
      const status = error.response.status
      
      // 对500错误进行更详细的日志记录
      if (status === 500) {
        console.group('💥 服务器内部错误 (500)')
        console.error('Error details:', errorData)
        console.error('Request URL:', error.config?.url)
        console.error('Request method:', error.config?.method)
        console.error('Request params:', error.config?.params || error.config?.data)
        console.groupEnd()
        
        // 避免重复显示错误UI
        if (globalErrorHandlers.showGlobalError && !error.config._errorHandled) {
          error.config._errorHandled = true
          globalErrorHandlers.showGlobalError({
            type: 'server',
            title: '服务器错误',
            message: '服务器处理请求失败: ' + (errorData?.message || '内部错误'),
            details: import.meta.env.MODE === 'development' ? errorData : null,
            showErrorDetails: import.meta.env.MODE === 'development'
          })
        } else if (!error.config._errorHandled) {
          error.config._errorHandled = true
          // 优化用户显示的错误信息，提供更具体的提示
          const errorMessage = errorData?.message || '服务器内部错误，请稍后再试'
          ElMessage.error(`服务器处理请求失败: ${errorMessage}`)
        }
      } else {
        // 避免重复显示错误UI
        if (!error.config._errorHandled) {
          error.config._errorHandled = true
          
          switch (status) {
            case 400:
              console.warn('⚠️ 请求参数错误 (400):', errorData)
              if (globalErrorHandlers.showGlobalError) {
                globalErrorHandlers.showGlobalError({
                  type: 'warning',
                  title: '请求参数错误',
                  message: errorData.message || errorData.error || '请求参数有误，请检查输入'
                })
              } else {
                ElMessage.error('请求参数错误: ' + (errorData.message || errorData.error || ''))
              }
              break
              
            case 401:
              console.warn('🔐 未授权访问 (401)')
              if (globalErrorHandlers.showGlobalError) {
                globalErrorHandlers.showGlobalError({
                  type: 'permission',
                  title: '未授权访问',
                  message: '用户未登录或登录已过期，请重新登录',
                  onRetry: () => router.push('/login')
                })
              } else {
                ElMessage.warning('用户未登录或登录已过期，请重新登录')
                router.push('/login')
              }
              break
              
            case 403:
              console.warn('🚫 权限不足 (403)')
              if (globalErrorHandlers.showGlobalError) {
                globalErrorHandlers.showGlobalError({
                  type: 'permission',
                  title: '权限不足',
                  message: '没有权限执行此操作，请联系管理员'
                })
              } else {
                ElMessage.warning('没有权限执行此操作')
              }
              break
              
            case 404:
              console.warn('🔍 资源不存在 (404):', error.config?.url)
              if (globalErrorHandlers.showGlobalError) {
                globalErrorHandlers.showGlobalError({
                  type: 'notFound',
                  title: '资源不存在',
                  message: '请求的资源不存在或已被移除'
                })
              } else {
                ElMessage.warning('请求的资源不存在')
              }
              break
              
            default:
              console.warn(`❓ 其他HTTP错误 (${status}):`, errorData)
              if (globalErrorHandlers.showGlobalError) {
                globalErrorHandlers.showGlobalError({
                  type: 'unknown',
                  message: errorData.message || errorData.error || '请求失败，请稍后重试'
                })
              } else {
                ElMessage.error(errorData.message || errorData.error || '请求失败，请稍后重试')
              }
          }
        }
      }
    } else {
      // 其他未分类的错误
      console.error('🔥 未分类错误:', error.message)
      if (!error.config?._errorHandled) {
        error.config = error.config || {}
        error.config._errorHandled = true
        
        if (globalErrorHandlers.showGlobalError) {
          globalErrorHandlers.showGlobalError({
            type: 'unknown',
            message: '请求失败: ' + (error.message || '未知错误')
          })
        } else {
          ElMessage.error('请求失败: ' + (error.message || '未知错误'))
        }
      }
    }
    
    return Promise.reject(error)
  }
)

// 是否正在刷新token
let isRefreshing = false
// 重试队列
let requests = []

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
  localStorage.removeItem('token')
  localStorage.removeItem('refreshToken')
  localStorage.removeItem('user')
  
  if (globalErrorHandlers.showGlobalError) {
    globalErrorHandlers.showGlobalError({
      type: 'permission',
      title: '登录已过期',
      message: '您的登录已过期，请重新登录',
      onRetry: () => window.location.href = '/login'
    });
  } else {
    ElMessageBox.confirm(
      '登录已过期，请重新登录',
      '提示',
      {
        confirmButtonText: '重新登录',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(() => {
      window.location.href = '/login'
    }).catch(() => {})
  }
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
  
  download(url, params, fileName) {
    return service.get(url, {
      params,
      responseType: 'blob'
    }).then(response => {
      const blob = new Blob([response.data])
      const link = document.createElement('a')
      link.href = URL.createObjectURL(blob)
      link.download = fileName || getFileNameFromResponse(response)
      link.click()
      URL.revokeObjectURL(link.href)
      return response
    })
  }
}

// 默认导出 service 实例，支持直接函数调用
export default service

// 命名导出封装方法，保持向后兼容
export { http }

// 从响应头获取文件名
const getFileNameFromResponse = (response) => {
  const contentDisposition = response.headers['content-disposition']
  if (contentDisposition) {
    const filenameRegex = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/
    const matches = filenameRegex.exec(contentDisposition)
    if (matches != null && matches[1]) {
      return matches[1].replace(/['"]/g, '')
    }
  }
  return 'downloaded-file'
} 