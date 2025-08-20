import http from '@/utils/request'

/**
 * 发送消息到 AI 助手（支持会话管理）
 * @param {Object} data - 包含消息历史记录和会话信息的对象
 * @param {Array} data.messages - 消息历史记录
 * @param {Long} data.sessionId - 会话ID（可选）
 * @param {Boolean} data.createNewSession - 是否强制创建新会话
 * @param {String} data.sessionTitle - 会话标题（可选）
 * @returns {Promise} - API 响应
 */
export function sendChatMessage(data) {
  return http.post('/student/ai/chat', {
    sessionId: data.sessionId,
    messages: data.messages.map(msg => ({
      role: msg.role,
      content: msg.content
    })),
    createNewSession: data.createNewSession || false,
    sessionTitle: data.sessionTitle
  })
}

/**
 * 流式聊天接口 - 使用Server-Sent Events
 * @param {Object} data - 聊天请求数据
 * @param {Function} onMessage - 消息接收回调
 * @param {Function} onError - 错误处理回调
 * @param {Function} onComplete - 完成回调
 * @returns {EventSource} EventSource实例，可用于关闭连接
 */
export function sendChatMessageStream(data, onMessage, onError, onComplete) {
  const token = localStorage.getItem('token')
  const url = new URL('/student/ai/chat/stream', window.location.origin)
  
  // 创建EventSource连接
  const eventSource = new EventSource(url.toString())
  
  // 先发送POST请求
  const requestPromise = fetch(url.toString(), {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
      'Accept': 'text/event-stream',
      'Cache-Control': 'no-cache'
    },
    body: JSON.stringify({
      sessionId: data.sessionId,
      messages: data.messages.map(msg => ({
        role: msg.role,
        content: msg.content
      })),
      createNewSession: data.createNewSession || false,
      sessionTitle: data.sessionTitle
    })
  })
  
  requestPromise.then(response => {
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`)
    }
    
    // 处理流式响应
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    
    function readStream() {
      return reader.read().then(({ done, value }) => {
        if (done) {
          if (onComplete) onComplete()
          return
        }
        
        const chunk = decoder.decode(value, { stream: true })
        const lines = chunk.split('\n')
        
        for (const line of lines) {
          if (line.startsWith('data:')) {
            try {
              // 移除 "data:" 前缀，并处理可能存在的空格
              let jsonStr = line.substring(5) // 移除 "data:" 前缀
              if (jsonStr.startsWith(' ')) {
                jsonStr = jsonStr.substring(1) // 移除可能存在的空格
              }
              
              if (jsonStr && jsonStr !== '[DONE]') {
                const eventData = JSON.parse(jsonStr)
                if (onMessage) onMessage(eventData)
              }
            } catch (error) {
              console.warn('解析流式数据失败:', line, error)
            }
          }
        }
        
        return readStream()
      })
    }
    
    return readStream()
  }).catch(error => {
    console.error('流式请求失败:', error)
    if (onError) onError(error)
  })
  
  return eventSource
}

/**
 * 流式聊天接口（简化版）- 直接返回Promise处理流
 * @param {Object} data - 聊天请求数据
 * @returns {Promise<AsyncGenerator>} 返回异步生成器
 */
export async function* streamChatMessage(data) {
  const token = localStorage.getItem('token')
  const url = new URL('/student/ai/chat/stream', window.location.origin)
  
  console.log('发起流式请求到:', url.toString())
  console.log('请求数据:', data)
  
  const response = await fetch(url.toString(), {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
      'Accept': 'text/event-stream'
    },
    body: JSON.stringify({
      sessionId: data.sessionId,
      messages: data.messages.map(msg => ({
        role: msg.role,
        content: msg.content
      })),
      createNewSession: data.createNewSession || false,
      sessionTitle: data.sessionTitle
    })
  })
  
  if (!response.ok) {
    throw new Error(`HTTP ${response.status}: ${response.statusText}`)
  }
  
  console.log('流式响应状态:', response.status, response.statusText)
  
  const reader = response.body.getReader()
  const decoder = new TextDecoder()
  let buffer = ''
  let eventIndex = 0
  
  try {
    while (true) {
      const { done, value } = await reader.read()
      if (done) {
        console.log('流式读取完成，最后的buffer:', buffer)
        break
      }
      
      buffer += decoder.decode(value, { stream: true })
      
      // 按行分割处理SSE数据
      const lines = buffer.split('\n')
      buffer = lines.pop() || '' // 保留最后一个不完整的行
      
      for (const line of lines) {
        const trimmedLine = line.trim()
        
        // 处理SSE格式：data:{"...} 或 data: {...}
        if (trimmedLine.startsWith('data:')) {
          try {
            // 移除 "data:" 前缀，并处理可能存在的空格
            let jsonStr = trimmedLine.substring(5) // 移除 "data:" 前缀
            if (jsonStr.startsWith(' ')) {
              jsonStr = jsonStr.substring(1) // 移除可能存在的空格
            }
            
            if (jsonStr && jsonStr !== '[DONE]') {
              const eventData = JSON.parse(jsonStr)
              eventIndex++
              console.log(`解析到事件 #${eventIndex}:`, eventData)
              yield eventData
            }
          } catch (error) {
            console.warn('解析流式数据失败:', trimmedLine, error)
          }
        }
        // 处理SSE事件结束标记
        else if (trimmedLine === '' || trimmedLine.startsWith('event:') || trimmedLine.startsWith('id:')) {
          // 跳过空行和事件元数据
          continue
        }
        // 记录其他非空行
        else if (trimmedLine.length > 0) {
          console.log('SSE其他行:', trimmedLine)
        }
      }
    }
  } finally {
    reader.releaseLock()
    console.log('流式读取器已释放')
  }
}

/**
 * 获取用户的会话列表
 * @returns {Promise} - API 响应
 */
export function getUserSessions() {
  return http.get('/student/ai/sessions')
}

/**
 * 获取指定会话的详细信息和消息历史
 * @param {Long} sessionId - 会话ID
 * @returns {Promise} - API 响应
 */
export function getSessionDetail(sessionId) {
  return http.get(`/student/ai/sessions/${sessionId}`)
}

/**
 * 创建新会话
 * @param {Object} data - 会话信息
 * @param {String} data.title - 会话标题
 * @param {String} data.summary - 会话摘要（可选）
 * @returns {Promise} - API 响应
 */
export function createSession(data) {
  return http.post('/student/ai/sessions', {
    action: 'create',
    title: data.title,
    summary: data.summary
  })
}

/**
 * 更新会话标题
 * @param {Long} sessionId - 会话ID
 * @param {String} title - 新标题
 * @returns {Promise} - API 响应
 */
export function updateSessionTitle(sessionId, title) {
  return http.post('/student/ai/sessions', {
    action: 'update',
    sessionId: sessionId,
    title: title
  })
}

/**
 * 删除会话
 * @param {Long} sessionId - 会话ID
 * @returns {Promise} - API 响应
 */
export function deleteSession(sessionId) {
  return http.delete(`/student/ai/sessions/${sessionId}`)
}

/**
 * 归档会话
 * @param {Long} sessionId - 会话ID
 * @returns {Promise} - API 响应
 */
export function archiveSession(sessionId) {
  return http.post('/student/ai/sessions', {
    action: 'archive',
    sessionId: sessionId
  })
}

/**
 * 上传文件到AI 助手
 * @param {FormData} formData - 包含文件的表单数据
 * @returns {Promise} - API 响应
 */
export function uploadFile(formData) {
  return http.upload('/student/ai/upload', formData)
}
