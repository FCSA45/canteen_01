<template>
  <div class="ai-assistant">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button class="back-button" @click="goBack" text>
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
      </div>
      <div class="header-title">新对话</div>
      <div class="header-right">
        <el-button class="action-button" @click="clearConversation" text>
          <el-icon><Plus /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 对话内容区域 -->
    <div class="conversation-container" ref="conversationRef">
      <!-- 欢迎消息 -->
      <div class="empty-state" v-if="chatMessages.length === 0">
        <div class="logo-container">
          <img src="https://via.placeholder.com/80x80/4461FD/FFFFFF?text=AI" alt="AI Logo" class="logo" />
        </div>
        <div class="welcome-title">嗨！我是 AI菜品助手</div>
        <div class="welcome-desc">我可以帮你分析销售数据，推荐适合的菜品，或回答你关于菜单规划的问题。</div>
      </div>

      <!-- 对话消息 -->
      <div 
        v-for="(message, index) in chatMessages" 
        :key="index" 
        :class="['message-container', message.role]"
      >
        <div class="message-avatar" v-if="message.role === 'assistant'">
          <img src="https://via.placeholder.com/40x40/4461FD/FFFFFF?text=AI" alt="AI Avatar" />
        </div>
        <div class="message-content">{{ message.content }}</div>
        <div class="message-avatar" v-if="message.role === 'user'">
          <img src="https://via.placeholder.com/40x40/666666/FFFFFF?text=Me" alt="User Avatar" />
        </div>
      </div>

      <!-- 加载状态 -->
      <div class="message-container assistant" v-if="isAiResponding">
        <div class="message-avatar">
          <img src="https://via.placeholder.com/40x40/4461FD/FFFFFF?text=AI" alt="AI Avatar" />
        </div>
        <div class="message-content typing">
          <div class="typing-indicator">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷提问 -->
    <div class="quick-questions" v-if="chatMessages.length === 0">
      <div class="question-chips">
        <div class="question-chip" v-for="(question, index) in suggestedQuestions" :key="index" @click="askSuggestedQuestion(question)">
          {{ question }}
        </div>
      </div>
    </div>


    <!-- 底部输入区域 -->
    <div class="input-container">
      <div class="input-wrapper">
        <el-input
          v-model="userInput"
          placeholder="给 AI菜品助手 发送消息"
          @keyup.enter="sendMessage"
          :disabled="isAiResponding"
          class="message-input"
        />
        <el-button 
          class="send-button" 
          @click="sendMessage" 
          :disabled="!userInput.trim() || isAiResponding"
          :icon="isAiResponding ? 'Loading' : 'Position'"
          circle>
        </el-button>
      </div>
      
      <!-- 底部工具栏 -->
      <div class="toolbar">
        <div class="tool-button">
          <el-icon><Operation /></el-icon>
          <span>深度思考 (R1)</span>
        </div>
        <div class="tool-button">
          <el-icon><Search /></el-icon>
          <span>联网搜索</span>
        </div>
        <div class="tool-button">
          <el-icon><Plus /></el-icon>
        </div>
        <div class="tool-button">
          <el-icon><Top /></el-icon>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import { format } from 'date-fns'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { ArrowLeft, ChatDotRound, Position, Loading, Operation, Search, Plus, Top, Back } from '@element-plus/icons-vue'

// 路由
const router = useRouter()

// 状态变量
const userInput = ref('')
const isAiResponding = ref(false)
const chatMessages = ref([])
const conversationRef = ref(null)

// 建议问题
const suggestedQuestions = [
  '如何提高菜品的利润率？',
  '推荐热门菜品',
  '客流高峰期调整菜单',
  '季节性菜品搭配'
]

// 返回上一页
const goBack = () => {
  router.back()
}

// 清除对话 - 作为新对话按钮
const clearConversation = () => {
  if (chatMessages.value.length === 0) return
  
  ElMessageBox.confirm(
    '是否开始新的对话？当前对话内容将被清除。',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    chatMessages.value = []
  }).catch(() => {
    // 用户取消操作
  })
}

// 发送消息
const sendMessage = async () => {
  if (!userInput.value.trim() || isAiResponding.value) return
  
  // 添加用户消息
  chatMessages.value.push({
    role: 'user',
    content: userInput.value,
    time: format(new Date(), 'HH:mm')
  })
  
  // 清空输入框
  const question = userInput.value
  userInput.value = ''
  
  // 滚动到底部
  scrollToBottom()
  
  // 模拟AI响应
  isAiResponding.value = true
  
  // 模拟API调用延迟
  setTimeout(() => {
    // 这里应该是实际的API调用，获取AI回答
    let response = ''
    
    if (question.includes('推荐') || question.includes('热门')) {
      response = '根据您的销售数据分析，我建议您考虑增加麻辣类菜品的供应量，同时可以推出一些季节性特色菜品来吸引顾客。近期表现较好的菜品包括：\n\n1. 麻辣香锅 - 上周销量前三，客单价高\n2. 黄焖鸡米饭 - 常年热销品，利润稳定\n3. 水煮肉片 - 麻辣类菜品中销量最高\n\n您还可以考虑推出套餐组合来提高客单价。'
    } else if (question.includes('成本') || question.includes('利润')) {
      response = '要提高菜品利润率，您可以考虑以下策略：\n\n1. 优化食材采购渠道，降低原料成本\n2. 推出高利润率的特色菜品\n3. 合理定价，针对热门菜品适当提价\n4. 减少食材浪费，提高利用率\n5. 开发多种用途的通用食材，降低库存成本\n6. 分析菜品受欢迎程度与成本的关系，优化菜单结构'
    } else if (question.includes('客流') || question.includes('高峰')) {
      response = '根据历史数据，您的店铺在周三和周五的客流量较高。针对高峰期菜单调整建议：\n\n1. 增加快速出餐的菜品比例\n2. 准备更多预制食材，提高出餐速度\n3. 设计流水线式制作流程的菜品\n4. 高峰期可适当精简菜单，集中资源在热门菜品\n5. 增加套餐选项，简化点餐流程\n6. 确保热门菜品有充足的准备\n\n同时，可以在客流较少的时段推出特价活动来吸引顾客。'
    } else if (question.includes('季节')) {
      response = '针对不同季节调整菜品组合的建议：\n\n夏季：\n1. 增加凉菜、冷饮和水果类甜点\n2. 推出清爽开胃的酸辣类菜品\n3. 提供更多冰镇饮品选择\n\n冬季：\n1. 增加火锅、炖菜等暖身食品\n2. 推出热饮和温补类食品\n3. 开发应季食材的特色菜品\n\n春秋季：\n1. 融合当季新鲜蔬菜水果\n2. 推出时令特色菜品\n3. 根据气温变化灵活调整冷热菜比例\n\n始终关注应季食材价格，合理调整菜单以控制成本并保持新鲜度。'
    } else {
      response = '感谢您的问题。基于您的销售数据和市场趋势，我建议您可以尝试推出一些创新菜品来吸引顾客，同时保持您的招牌菜品供应稳定。\n\n我们分析发现，融合当地口味与新颖烹饪方式的菜品往往能获得更高的顾客满意度。如果您有更具体的问题，请随时向我咨询。'
    }
    
    // 添加AI回复
    chatMessages.value.push({
      role: 'assistant',
      content: response,
      time: format(new Date(), 'HH:mm')
    })
    
    // 滚动到底部
    scrollToBottom()
    
    isAiResponding.value = false
  }, 1500)
}

// 询问建议问题
const askSuggestedQuestion = (question) => {
  userInput.value = question
  sendMessage()
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (conversationRef.value) {
      conversationRef.value.scrollTop = conversationRef.value.scrollHeight
    }
  })
}

// 监听消息变化自动滚动
watch(chatMessages, () => {
  scrollToBottom()
}, { deep: true })

// 页面加载时滚动到底部
onMounted(() => {
  scrollToBottom()
})

// 返回菜品分析
const returnToMenuAssistant = () => {
  router.push('/m/admin/menu-assistant')
}
</script>

<style scoped>
.ai-assistant {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #fff;
  position: relative;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  position: sticky;
  top: 0;
  background-color: #fff;
  z-index: 100;
}

.header-left, .header-right {
  width: 40px;
  display: flex;
  justify-content: center;
}

.header-title {
  font-size: 16px;
  font-weight: 500;
  color: #000;
  flex: 1;
  text-align: center;
}

.back-button, .action-button {
  color: #000;
  font-size: 18px;
}

/* 对话内容区域 */
.conversation-container {
  flex: 1;
  overflow-y: auto;
  padding: 16px 0;
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding-bottom: 210px; /* 增加底部空间，为返回按钮腾出位置 */
}

/* 空状态/欢迎消息 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  margin-top: 80px;
}

.logo-container {
  margin-bottom: 20px;
}

.logo {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
}

.welcome-title {
  font-size: 22px;
  font-weight: bold;
  color: #000;
  margin-bottom: 12px;
}

.welcome-desc {
  font-size: 15px;
  color: #666;
  text-align: center;
  max-width: 320px;
  line-height: 1.6;
}

/* 消息容器 */
.message-container {
  display: flex;
  padding: 0 16px;
  margin-bottom: 8px;
  align-items: flex-start;
}

.message-container.user {
  flex-direction: row-reverse;
}

/* 消息头像 */
.message-avatar {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  border-radius: 50%;
  overflow: hidden;
  margin: 0 8px;
}

.message-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 消息内容 */
.message-content {
  max-width: 85%;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 15px;
  line-height: 1.6;
  white-space: pre-line;
}

.user .message-content {
  background-color: #4461FD;
  color: #fff;
  border-radius: 8px 0 8px 8px;
}

.assistant .message-content {
  background-color: #f2f3f5;
  color: #333;
  border-radius: 0 8px 8px 8px;
}

/* 正在输入动画 */
.typing-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 24px;
  gap: 5px;
}

.typing-indicator span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background-color: #999;
  display: inline-block;
  animation: bounce 1.4s infinite ease-in-out both;
}

.typing-indicator span:nth-child(1) {
  animation-delay: -0.32s;
}

.typing-indicator span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

/* 快捷提问 */
.quick-questions {
  padding: 0 16px;
  margin-top: 20px;
}

.question-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.question-chip {
  background-color: #f5f5f5;
  border-radius: 18px;
  padding: 8px 16px;
  font-size: 13px;
  color: #333;
  cursor: pointer;
}

.question-chip:hover {
  background-color: #e8e8e8;
}

/* 输入区域 */
.input-container {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  padding-bottom: env(safe-area-inset-bottom, 0);
}

.input-wrapper {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-top: 1px solid #f0f0f0;
}

.message-input {
  flex: 1;
}

.message-input :deep(.el-input__wrapper) {
  background-color: #f5f5f5;
  border-radius: 20px;
  padding: 8px 16px;
  box-shadow: none !important;
}

.message-input :deep(.el-input__inner) {
  height: 36px;
  font-size: 15px;
}

.send-button {
  margin-left: 8px;
  background-color: #4461FD;
  color: #fff;
  border: none;
  height: 36px;
  width: 36px;
}

.send-button:hover:not(:disabled) {
  background-color: #3450e0;
}

.send-button:disabled {
  background-color: #d0d0d0;
}

/* 底部工具栏 */
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 12px 16px 20px;
  border-top: 1px solid #f0f0f0;
}

.tool-button {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  color: #666;
  font-size: 12px;
}

.tool-button .el-icon {
  font-size: 20px;
  margin-bottom: 2px;
}

/* 响应式设计 */
@media (max-width: 375px) {
  .welcome-desc {
    font-size: 14px;
    max-width: 280px;
  }
  
  .message-content {
    max-width: 80%;
    font-size: 14px;
  }
  
  .toolbar {
    padding-bottom: 16px;
  }
}

/* 返回按钮 */
.return-button-container {
  position: fixed;
  bottom: 134px; /* 位于输入框上方 */
  left: 0;
  right: 0;
  padding: 0 16px 12px;
  z-index: 99;
}

.return-button {
  background-color: #4461FD;
  color: #fff;
  border: none;
  padding: 12px 16px;
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 15px;
  width: 100%;
  box-shadow: 0 2px 12px rgba(68, 97, 253, 0.3);
  font-weight: 500;
}

.return-button:hover {
  background-color: #3450e0;
}
</style> 