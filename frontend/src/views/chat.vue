<template>
  <div class="chat">
    <div class="chat-messages" ref="messagesContainer">
      <div
        v-for="(msg, idx) in sessionStore.messages"
        :key="idx"
        class="message"
        :class="[msg.role, msg.sectionType ? `section-${msg.sectionType}` : '']"
      >
        <div v-if="msg.sectionTitle" class="section-header">
          <span class="section-icon">{{ msg.sectionIcon }}</span>
          <span class="section-title">{{ msg.sectionTitle }}</span>
        </div>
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
import { chat, submitTarotReading } from '../api'

const sessionStore = useSessionStore()
const inputMessage = ref('')
const isLoading = ref(false)
const messagesContainer = ref(null)

// 解析 AI 回复，分割成多个部分
const parseResponseToSections = (text) => {
  if (!text) return []

  const sections = []
  // 清理 markdown 符号和 emoji
  text = text.replace(/\*/g, '')
  text = text.replace(/^#{1,6}\s*/gm, '')
  text = text.replace(/^[-—]{3,}\s*$/gm, '')
  text = text.replace(/^\*{3,}\s*$/gm, '')
  text = text.replace(/\n{3,}/g, '\n\n')
  text = text.replace(/[\u{1F300}-\u{1F9FF}\u{2600}-\u{26FF}\u{2700}-\u{27BF}\u{FE00}-\u{FE0F}\u{1F000}-\u{1F02F}\u{1F0A0}-\u{1F0FF}\u{200D}\u{20E3}]/gu, '')

  // 按【标题】分割
  const parts = text.split(/(?=【[^】]+】)/)

  parts.forEach(part => {
    const match = part.match(/^【([^】]+)】(.*)/s)
    if (match) {
      const title = match[1]
      const content = match[2].trim()

      let icon = '💬'
      let type = 'default'

      if (title.includes('开场白')) {
        icon = '🌙'
        type = 'opening'
      } else if (title.includes('牌面解读')) {
        icon = '✨'
        type = 'reading'
      } else if (title.includes('整体分析')) {
        icon = '🌟'
        type = 'analysis'
      } else if (title.includes('指引') || title.includes('建议')) {
        icon = '💫'
        type = 'guidance'
      } else if (title.includes('结束语')) {
        icon = '🙏'
        type = 'closing'
      }

      if (content) {
        sections.push({
          title,
          content,
          icon,
          type
        })
      }
    } else if (part.trim()) {
      // 没有标题的内容（开头问候语）
      sections.push({
        title: null,
        content: part.trim(),
        icon: null,
        type: 'default'
      })
    }
  })

  return sections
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
    const response = await chat(sessionStore.sessionId, message)
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let fullContent = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      const chunk = decoder.decode(value)
      if (chunk) {
        fullContent += chunk
      }
    }

    // 解析内容并分段显示
    const sections = parseResponseToSections(fullContent)

    if (sections.length === 0) {
      sessionStore.addMessage({ role: 'assistant', content: fullContent })
    } else {
      // 逐个添加消息，产生逐条出现的效果
      for (let i = 0; i < sections.length; i++) {
        const section = sections[i]
        await new Promise(resolve => setTimeout(resolve, 300))

        sessionStore.addMessage({
          role: 'assistant',
          content: section.content,
          sectionTitle: section.title,
          sectionIcon: section.icon,
          sectionType: section.type
        })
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
    const requestData = {
      question: sessionStore.question,
      spread: sessionStore.selectedSpread,
      cards: sessionStore.selectedCards
    }
    console.log('提交占卜数据:', JSON.stringify(requestData, null, 2))

    const response = await submitTarotReading(sessionStore.sessionId, requestData)

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let fullContent = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      const chunk = decoder.decode(value)
      if (chunk) {
        fullContent += chunk
      }
    }

    // 解析内容并分段显示
    const sections = parseResponseToSections(fullContent)

    if (sections.length === 0) {
      sessionStore.addMessage({ role: 'assistant', content: fullContent })
    } else {
      // 逐个添加消息，产生逐条出现的效果
      for (let i = 0; i < sections.length; i++) {
        const section = sections[i]
        await new Promise(resolve => setTimeout(resolve, 500))

        sessionStore.addMessage({
          role: 'assistant',
          content: section.content,
          sectionTitle: section.title,
          sectionIcon: section.icon,
          sectionType: section.type
        })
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
  gap: 0.8rem;
}

.message {
  max-width: 85%;
  padding: 1rem 1.2rem;
  border-radius: 16px;
  line-height: 1.7;
  animation: fadeIn 0.4s ease;
}

.message.user {
  align-self: flex-end;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-bottom-right-radius: 4px;
}

.message.assistant {
  align-self: flex-start;
  background: #2a2d3e;
  border-bottom-left-radius: 4px;
}

/* 不同类型消息的样式 */
.message.section-opening {
  background: linear-gradient(135deg, #3d2e1f, #4a3728);
  border-left: 3px solid #f0b27a;
}

.message.section-reading {
  background: linear-gradient(135deg, #2e1f3d, #3d2848);
  border-left: 3px solid #bb8fce;
}

.message.section-analysis {
  background: linear-gradient(135deg, #1f2e3d, #283d4a);
  border-left: 3px solid #85c1e9;
}

.message.section-guidance {
  background: linear-gradient(135deg, #1f3d2e, #284a3d);
  border-left: 3px solid #82e0aa;
}

.message.section-closing {
  background: linear-gradient(135deg, #3d2e1f, #4a3728);
  border-left: 3px solid #f0b27a;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.6rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.section-icon {
  font-size: 1.2rem;
}

.section-title {
  font-weight: 600;
  font-size: 0.95rem;
  color: rgba(255, 255, 255, 0.9);
}

.section-opening .section-title { color: #f0b27a; }
.section-reading .section-title { color: #bb8fce; }
.section-analysis .section-title { color: #85c1e9; }
.section-guidance .section-title { color: #82e0aa; }
.section-closing .section-title { color: #f0b27a; }

.message-content {
  white-space: pre-wrap;
  color: rgba(255, 255, 255, 0.85);
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 0.5rem 0;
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

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(15px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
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
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  border-radius: 25px;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
  font-weight: 500;
}

.chat-input button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.chat-input button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
