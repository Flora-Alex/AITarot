<template>
  <div class="chat">
    <div class="chat-messages" ref="messagesContainer">
      <div
        v-for="(msg, idx) in sessionStore.messages"
        :key="idx"
        class="message"
        :class="msg.role"
      >
        <div class="message-content">{{ msg.content }}</div>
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
import { chat } from '../api'

const sessionStore = useSessionStore()
const inputMessage = ref('')
const isLoading = ref(false)
const messagesContainer = ref(null)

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
    const reader = response.data.getReader()
    const decoder = new TextDecoder()
    
    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      const chunk = decoder.decode(value)
      aiMsg.content += chunk
      sessionStore.messages = [...sessionStore.messages]
    }
  } catch (error) {
    console.error('发送消息失败:', error)
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  if (sessionStore.messages.length === 0) {
    sessionStore.addMessage({
      role: 'assistant',
      content: '你好，我是你的塔罗师。请告诉我你想占卜的问题...'
    })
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
