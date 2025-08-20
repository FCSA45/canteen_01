import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '../router'
import Result from '@/utils/result'
import { useUserStore } from '@/stores/user'

// 创建 axios 实例
const service = axios.create({
  baseURL: '', // 使用相对路径，由Vite代理处理
  timeout: 30000, // 请求超时时间增加到30秒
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

    // 处理请求数据（跳过FormData类型）
    if (config.method === 'post' || config.method === 'put') {
      // 如果是FormData，不进行处理，并删除默认的Content-Type
      if (config.data instanceof FormData) {
        delete config.headers['Content-Type']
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
    
    // Result类使用200表示成功
    if (res.code === 200) {
      return res
    }
    
    // 处理特定错误
    switch(res.code) {
      case 401:  // 未授权
        router.push('/login')
        break
        
      case 403:  // 禁止访问
        ElMessage.error('没有权限访问')
        break
        
      default:
        ElMessage.error(res.message || '操作失败')
    }
    
    return Promise.reject(res)
  },
  error => {
    console.error('请求错误详情:', error.response?.data)
    console.error('完整错误信息:', error)
    
    // 处理超时错误
    if (error.code === 'ECONNABORTED' && error.message.includes('timeout')) {
      // 检查是否是文件上传请求
      const isFileUpload = error.config && (
        error.config.url?.includes('/image') || 
        error.config.headers['Content-Type']?.includes('multipart/form-data')
      )
      
      if (isFileUpload) {
        ElMessage.error('文件上传超时，请检查网络连接或尝试上传小一点的文件')
      } else {
        ElMessage.error('请求超时，请稍后重试')
      }
      return Promise.reject(new Error(isFileUpload ? '文件上传超时' : '请求超时'))
    }
    
    // 处理网络错误
    if (error.message === 'Network Error') {
      ElMessage.error('网络连接失败，请检查您的网络连接')
      return Promise.reject(new Error('网络连接失败'))
    }
    
    if (error.response) {
      const errorData = error.response.data
      switch (error.response.status) {
        case 400:
          ElMessage.error('请求参数错误: ' + (errorData.message || errorData.error || ''))
          break
        case 413:  // 添加对文件过大错误的处理
          ElMessage.error('上传的文件太大，服务器拒绝处理')
          break
        case 500:
          ElMessage.error('服务器错误: ' + (errorData.message || errorData.error || '内部错误'))
          console.error('详细错误:', errorData)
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
  localStorage.removeItem('token')
  localStorage.removeItem('refreshToken')
  localStorage.removeItem('user')
  
  ElMessageBox.confirm(
    '登录已过期，请重新登录',
    '提示',
    {
      confirmButtonText: '重新登录',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    router.push(`/login?redirect=${router.currentRoute.value.fullPath}`)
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
      timeout: 60000, // 文件上传请求超时时间设置为60秒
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

// 导出service实例作为默认导出
export default service

// 同时也导出http对象
export { http } 