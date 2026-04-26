<template>
  <div class="chat">
    <div class="chat-messages" ref="messagesContainer">
      <div
        v-for="(msg, idx) in sessionStore.messages"
        :key="idx"
        class="message"
        :class="msg.role"
      >
        <div class="message-content">{{ msg.role === 'assistant' ? formatText(msg.content) : msg.content }}</div>
      </div>
      
      <div v-if="isLoading" class="message assistant typing">
        <div class="typing-indicator">
          <span></span>
          <span></span>
          <span></span>
        </div>
      </div>
    </div>
    
    <div class="chat-input">
      <input
        v-model="inputMessage"
        @keyup.enter="sendMessage"
        placeholder="请告诉我你的问题..."
        :disabled="isLoading"
      />
      <button 
        @click="sendMessage" 
        :disabled="!inputMessage.trim() || isLoading"
      >
        发送
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, nextTick, onMounted } from 'vue'
import { useSessionStore } from '../store/session'
import { chat, submitTarotReading } from '../api'

const sessionStore = useSessionStore()
const inputMessage = ref('')
const isLoading = ref(false)
const messagesContainer = ref(null)

const formatText = (text) => {
  if (!text) return ''
  let formatted = text
  // 清理所有的 * 符号
  formatted = formatted.replace(/\*/g, '')
  // 在【...】标题前加两个换行
  formatted = formatted.replace(/(?<!\n)【/g, '\n\n【')
  // 每个标题后加两个换行
  formatted = formatted.replace(/(【.+?】)/g, '$1\n\n')
  // 清理开头的多余换行
  formatted = formatted.replace(/^\n+/, '')
  // 合并多个换行，最多保持两个
  formatted = formatted.replace(/\n{3,}/g, '\n\n')
  return formatted
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

watch(() => sessionStore.messages, scrollToBottom, { deep: true })

const sendMessage = async () => {
  if (!inputMessage.value.trim() || isLoading.value) return
  
  const userMsg = { role: 'user', content: inputMessage.value }
  sessionStore.addMessage(userMsg)
  const message = inputMessage.value
  inputMessage.value = ''
  isLoading.value = true
  
  try {
    const aiMsg = { role: 'assistant', content: '' }
    sessionStore.addMessage(aiMsg)
    
    const response = await chat(sessionStore.sessionId, message)
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    
    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      const chunk = decoder.decode(value)
      if (chunk) {
        aiMsg.content += chunk
        sessionStore.messages = [...sessionStore.messages]
      }
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    let errorMsg = '发送消息失败。'
    
    if (error.message) {
      errorMsg += ` (${error.message})`
    }
    
    sessionStore.addMessage({
      role: 'assistant',
      content: errorMsg
    })
  } finally {
    isLoading.value = false
  }
}

const submitReading = async () => {
  isLoading.value = true
  
  try {
    const aiMsg = { role: 'assistant', content: '' }
    sessionStore.addMessage(aiMsg)
    
    const response = await submitTarotReading(sessionStore.sessionId, {
      question: sessionStore.question,
      spread: sessionStore.selectedSpread,
      cards: sessionStore.selectedCards
    })
    
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    
    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      const chunk = decoder.decode(value)
      if (chunk) {
        aiMsg.content += chunk
        sessionStore.messages = [...sessionStore.messages]
      }
    }
  } catch (error) {
    console.error('提交塔罗占卜失败:', error)
    let errorMsg = '抱歉，占卜分析暂时出现了问题。'
    
    if (error.response) {
      console.error('HTTP状态码:', error.response.status)
      console.error('响应数据:', error.response.data)
      errorMsg += ` (错误码: ${error.response.status})`
    } else if (error.request) {
      errorMsg += ' 无法连接到服务器，请检查后端是否启动。'
    } else {
      errorMsg += ` ${error.message}`
    }
    
    sessionStore.addMessage({
      role: 'assistant',
      content: errorMsg
    })
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  if (sessionStore.messages.length === 0) {
    submitReading()
  }
})
</script>

<style scoped>
.chat {
  display: flex;
  flex-direction: column;
  height: 100vh;
  max-width: 800px;
  margin: 0 auto;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 2rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.message {
  max-width: 80%;
  padding: 1rem 1.5rem;
  border-radius: 18px;
  line-height: 1.6;
  animation: fadeIn 0.3s ease;
}

.message-content {
  white-space: pre-wrap;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  align-self: flex-end;
  background: linear-gradient(45deg, #667eea, #764ba2);
  border-bottom-right-radius: 4px;
}

.message.assistant {
  align-self: flex-start;
  background: #2d3748;
  border-bottom-left-radius: 4px;
}

.typing-indicator {
  display: flex;
  gap: 4px;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background: #888;
  border-radius: 50%;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-5px);
    opacity: 1;
  }
}

.chat-input {
  display: flex;
  gap: 1rem;
  padding: 1.5rem;
  background: rgba(0, 0, 0, 0.3);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.chat-input input {
  flex: 1;
  padding: 1rem 1.5rem;
  border: none;
  border-radius: 25px;
  background: #2d3748;
  color: white;
  font-size: 1rem;
}

.chat-input button {
  padding: 1rem 2rem;
  background: linear-gradient(45deg, #667eea, #764ba2);
  border: none;
  border-radius: 25px;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
}

.chat-input button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
