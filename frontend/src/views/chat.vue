<template>
  <div class="chat">
    <!-- 星空背景 -->
    <div class="starfield">
      <div v-for="i in 40" :key="i" class="star" :class="`star-${i}`"></div>
    </div>

    <!-- 顶部标题栏 -->
    <header class="chat-header">
      <button class="back-btn" @click="$router.push('/')">
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M19 12H5M12 19l-7-7 7-7"/>
        </svg>
      </button>
      <div class="header-content">
        <div class="header-ornament"></div>
        <h1 class="header-title">Flora</h1>
        <p class="header-subtitle">塔罗心灵导师</p>
        <div class="header-ornament"></div>
      </div>
      <div class="header-spacer"></div>
    </header>

    <!-- 消息区域 -->
    <div class="chat-messages" ref="messagesContainer">
      <div
        v-for="(msg, idx) in sessionStore.messages"
        :key="idx"
        class="message"
        :class="[msg.role, msg.sectionType ? `section-${msg.sectionType}` : '', msg._typing ? 'typing' : '']"
      >
        <!-- AI 消息头像 -->
        <div v-if="msg.role === 'assistant'" class="message-avatar">
          <div class="avatar-glow"></div>
          <span class="avatar-icon">✦</span>
        </div>

        <div class="message-body">
          <!-- 段落标题 -->
          <div v-if="msg.sectionTitle" class="section-header">
            <span class="section-icon">{{ msg.sectionIcon }}</span>
            <span class="section-title">{{ msg.sectionTitle }}</span>
          </div>
          <!-- 消息内容 -->
          <div class="message-content">{{ msg.content }}</div>
        </div>
      </div>

      <!-- 加载动画 -->
      <div v-if="isLoading" class="message assistant loading-message">
        <div class="message-avatar">
          <div class="avatar-glow active"></div>
          <span class="avatar-icon">✦</span>
        </div>
        <div class="message-body">
          <div class="oracle-typing">
            <div class="oracle-orb"></div>
            <span class="oracle-text">Flora 正在解读命运的线索</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="chat-input">
      <div class="input-wrapper">
        <input
          v-model="inputMessage"
          @keyup.enter="sendMessage"
          placeholder="向 Flora 提出你的困惑..."
          :disabled="isLoading"
        />
        <button
          class="send-btn"
          @click="sendMessage"
          :disabled="!inputMessage.trim() || isLoading"
        >
          <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
            <path d="M2.01 21L23 12 2.01 3 2 10l15 2-15 2z"/>
          </svg>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { useSessionStore } from '../store/session'
import { chat, submitTarotReading } from '../api'

const sessionStore = useSessionStore()
const inputMessage = ref('')
const isLoading = ref(false)
const messagesContainer = ref(null)
const typewriterTimeout = ref(null)

// 逐字打字机效果：将文字逐字填入已存在的消息中
const typewriter = (msgObj, text, speed = 25) => {
  return new Promise((resolve) => {
    let i = 0
    const len = text.length
    const step = () => {
      if (i < len) {
        // 每次追加一小段字符（2~4个），兼顾流畅和性能
        const chunkSize = Math.min(3, len - i)
        msgObj.content = text.slice(0, i + chunkSize)
        i += chunkSize
        scrollToBottom()
        typewriterTimeout.value = setTimeout(step, speed)
      } else {
        msgObj._typing = false
        resolve()
      }
    }
    msgObj._typing = true
    step()
  })
}

// 解析 AI 回复，分割成多个段落
const parseResponseToSections = (text) => {
  if (!text) return []

  // 清理 markdown 符号和 emoji
  text = text.replace(/\*/g, '')
  text = text.replace(/^#{1,6}\s*/gm, '')
  text = text.replace(/^[-—]{3,}\s*$/gm, '')
  text = text.replace(/^\*{3,}\s*$/gm, '')
  text = text.replace(/\n{3,}/g, '\n\n')
  text = text.replace(/[\u{1F300}-\u{1F9FF}\u{2600}-\u{26FF}\u{2700}-\u{27BF}\u{FE00}-\u{FE0F}\u{1F000}-\u{1F02F}\u{1F0A0}-\u{1F0FF}\u{200D}\u{20E3}]/gu, '')

  const sections = []
  const parts = text.split(/(?=【[^】]+】)/)

  parts.forEach(part => {
    const match = part.match(/^【([^】]+)】(.*)/s)
    if (match) {
      const title = match[1]
      const content = match[2].trim()
      let icon = '💬'
      let type = 'default'

      if (title.includes('开场白')) { icon = '🌙'; type = 'opening' }
      else if (title.includes('牌面解读')) { icon = '✨'; type = 'reading' }
      else if (title.includes('整体分析')) { icon = '🌟'; type = 'analysis' }
      else if (title.includes('指引') || title.includes('建议')) { icon = '💫'; type = 'guidance' }
      else if (title.includes('结束语')) { icon = '🙏'; type = 'closing' }

      if (content) {
        sections.push({ title, content, icon, type })
      }
    } else if (part.trim()) {
      sections.push({ title: null, content: part.trim(), icon: null, type: 'default' })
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

  // 记住这次占卜的对话：等回复时如果重新抽了牌，对话会换成新的，迟到的回复不能混进去
  const messages = sessionStore.messages
  // 之前的聊天记录（不含这次的新消息），段落标题拼回正文
  const history = messages.map(msg => ({
    role: msg.role,
    content: msg.sectionTitle ? `【${msg.sectionTitle}】${msg.content}` : msg.content
  }))
  const userMsg = { role: 'user', content: inputMessage.value }
  messages.push(userMsg)
  const message = inputMessage.value
  inputMessage.value = ''
  isLoading.value = true

  try {
    const response = await chat({
      question: sessionStore.question,
      spread: sessionStore.selectedSpread,
      cards: sessionStore.selectedCards,
      history,
      message
    })
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let fullContent = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      const chunk = decoder.decode(value)
      if (chunk) fullContent += chunk
    }

    const sections = parseResponseToSections(fullContent)

    if (sections.length === 0) {
      const msgObj = { role: 'assistant', content: '', _typing: true }
      messages.push(msgObj)
      await typewriter(msgObj, fullContent)
    } else {
      for (let i = 0; i < sections.length; i++) {
        const section = sections[i]
        await new Promise(resolve => setTimeout(resolve, 300))
        const msgObj = {
          role: 'assistant',
          content: '',
          sectionTitle: section.title,
          sectionIcon: section.icon,
          sectionType: section.type,
          _typing: true
        }
        messages.push(msgObj)
        await typewriter(msgObj, section.content)
      }
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    let errorMsg = '发送消息失败。'
    if (error.message) errorMsg += ` (${error.message})`
    messages.push({ role: 'assistant', content: errorMsg, _typing: false })
  } finally {
    isLoading.value = false
  }
}

const submitReading = async () => {
  isLoading.value = true
  // 同上，等解读时如果重新抽了牌，这次的解读就不再显示
  const messages = sessionStore.messages

  try {
    const requestData = {
      question: sessionStore.question,
      spread: sessionStore.selectedSpread,
      cards: sessionStore.selectedCards
    }

    const response = await submitTarotReading(requestData)
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let fullContent = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      const chunk = decoder.decode(value)
      if (chunk) fullContent += chunk
    }

    const sections = parseResponseToSections(fullContent)

    if (sections.length === 0) {
      const msgObj = { role: 'assistant', content: '', _typing: true }
      messages.push(msgObj)
      await typewriter(msgObj, fullContent)
    } else {
      for (let i = 0; i < sections.length; i++) {
        const section = sections[i]
        await new Promise(resolve => setTimeout(resolve, 500))
        const msgObj = {
          role: 'assistant',
          content: '',
          sectionTitle: section.title,
          sectionIcon: section.icon,
          sectionType: section.type,
          _typing: true
        }
        messages.push(msgObj)
        await typewriter(msgObj, section.content)
      }
    }
  } catch (error) {
    console.error('提交塔罗占卜失败:', error)
    let errorMsg = '抱歉，占卜分析暂时出现了问题。'
    if (error.response) {
      errorMsg += ` (错误码: ${error.response.status})`
    } else if (error.request) {
      errorMsg += ' 无法连接到服务器，请检查后端是否启动。'
    } else {
      errorMsg += ` ${error.message}`
    }
    messages.push({ role: 'assistant', content: errorMsg, _typing: false })
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  if (sessionStore.messages.length === 0) {
    submitReading()
  }
})

onUnmounted(() => {
  if (typewriterTimeout.value) clearTimeout(typewriterTimeout.value)
})
</script>

<style scoped>
.chat {
  display: flex;
  flex-direction: column;
  height: 100vh;
  max-width: 860px;
  margin: 0 auto;
  position: relative;
  overflow: hidden;
}

/* ===== 星空背景 ===== */
.starfield {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.star {
  position: absolute;
  width: 2px;
  height: 2px;
  background: var(--gold-light);
  border-radius: 50%;
  animation: starTwinkle 3s ease-in-out infinite;
}

.star-1 { top: 5%; left: 10%; animation-delay: 0s; }
.star-2 { top: 12%; left: 85%; animation-delay: 0.5s; width: 1px; height: 1px; }
.star-3 { top: 8%; left: 45%; animation-delay: 1s; }
.star-4 { top: 20%; left: 70%; animation-delay: 1.5s; width: 1px; height: 1px; }
.star-5 { top: 15%; left: 25%; animation-delay: 2s; }
.star-6 { top: 25%; left: 90%; animation-delay: 0.3s; width: 1px; height: 1px; }
.star-7 { top: 30%; left: 5%; animation-delay: 0.8s; }
.star-8 { top: 35%; left: 55%; animation-delay: 1.3s; width: 1px; height: 1px; }
.star-9 { top: 40%; left: 80%; animation-delay: 1.8s; }
.star-10 { top: 45%; left: 15%; animation-delay: 2.3s; width: 1px; height: 1px; }
.star-11 { top: 50%; left: 65%; animation-delay: 0.6s; }
.star-12 { top: 55%; left: 35%; animation-delay: 1.1s; width: 1px; height: 1px; }
.star-13 { top: 60%; left: 95%; animation-delay: 1.6s; }
.star-14 { top: 65%; left: 20%; animation-delay: 2.1s; width: 1px; height: 1px; }
.star-15 { top: 70%; left: 50%; animation-delay: 0.4s; }
.star-16 { top: 75%; left: 75%; animation-delay: 0.9s; width: 1px; height: 1px; }
.star-17 { top: 80%; left: 40%; animation-delay: 1.4s; }
.star-18 { top: 85%; left: 10%; animation-delay: 1.9s; width: 1px; height: 1px; }
.star-19 { top: 90%; left: 60%; animation-delay: 2.4s; }
.star-20 { top: 95%; left: 30%; animation-delay: 0.7s; width: 1px; height: 1px; }
.star-21 { top: 3%; left: 55%; animation-delay: 1.2s; }
.star-22 { top: 18%; left: 40%; animation-delay: 1.7s; width: 1px; height: 1px; }
.star-23 { top: 28%; left: 75%; animation-delay: 2.2s; }
.star-24 { top: 38%; left: 12%; animation-delay: 0.2s; width: 1px; height: 1px; }
.star-25 { top: 48%; left: 88%; animation-delay: 0.7s; }
.star-26 { top: 58%; left: 22%; animation-delay: 1.2s; width: 1px; height: 1px; }
.star-27 { top: 68%; left: 68%; animation-delay: 1.7s; }
.star-28 { top: 78%; left: 8%; animation-delay: 2.2s; width: 1px; height: 1px; }
.star-29 { top: 88%; left: 52%; animation-delay: 0.1s; }
.star-30 { top: 92%; left: 78%; animation-delay: 0.6s; width: 1px; height: 1px; }
.star-31 { top: 7%; left: 32%; animation-delay: 1.4s; }
.star-32 { top: 22%; left: 58%; animation-delay: 1.9s; width: 1px; height: 1px; }
.star-33 { top: 42%; left: 92%; animation-delay: 0.3s; }
.star-34 { top: 62%; left: 42%; animation-delay: 0.8s; width: 1px; height: 1px; }
.star-35 { top: 82%; left: 28%; animation-delay: 1.3s; }
.star-36 { top: 16%; left: 62%; animation-delay: 1.8s; width: 1px; height: 1px; }
.star-37 { top: 36%; left: 2%; animation-delay: 2.3s; }
.star-38 { top: 56%; left: 72%; animation-delay: 0.5s; width: 1px; height: 1px; }
.star-39 { top: 76%; left: 48%; animation-delay: 1s; }
.star-40 { top: 96%; left: 18%; animation-delay: 1.5s; width: 1px; height: 1px; }

@keyframes starTwinkle {
  0%, 100% { opacity: 0.2; transform: scale(1); }
  50% { opacity: 0.8; transform: scale(1.3); }
}

/* ===== 顶部标题栏 ===== */
.chat-header {
  position: relative;
  z-index: 10;
  display: flex;
  align-items: center;
  padding: 1rem 1.5rem;
  background: linear-gradient(180deg, rgba(8, 11, 22, 0.98) 0%, rgba(8, 11, 22, 0.85) 80%, transparent 100%);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(212, 168, 83, 0.1);
}

.back-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 1px solid var(--midnight-border);
  background: rgba(26, 31, 53, 0.6);
  color: var(--text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  flex-shrink: 0;
}

.back-btn:hover {
  border-color: var(--gold-dim);
  color: var(--gold);
  background: rgba(212, 168, 83, 0.08);
}

.header-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.2rem;
}

.header-ornament {
  width: 80px;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--gold-dim), transparent);
}

.header-title {
  font-family: var(--font-display);
  font-size: 1.3rem;
  font-weight: 600;
  letter-spacing: 0.15em;
  color: var(--gold);
}

.header-subtitle {
  font-family: var(--font-body);
  font-size: 0.7rem;
  color: var(--text-muted);
  letter-spacing: 0.25em;
  text-transform: uppercase;
}

.header-spacer {
  width: 40px;
  flex-shrink: 0;
}

/* ===== 消息区域 ===== */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 1.5rem 1.5rem 2rem;
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
  position: relative;
  z-index: 1;
}

/* ===== 消息基础样式 ===== */
.message {
  display: flex;
  gap: 0.75rem;
  max-width: 88%;
  animation: messageAppear 0.5s ease both;
}

@keyframes messageAppear {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 用户消息 */
.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message.user .message-body {
  background: linear-gradient(135deg, #3b2870 0%, #5a3a8a 50%, #3b2870 100%);
  border: 1px solid rgba(139, 92, 246, 0.25);
  border-radius: 18px 18px 4px 18px;
  padding: 0.9rem 1.3rem;
  position: relative;
  overflow: hidden;
}

.message.user .message-body::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, transparent 40%, rgba(255, 255, 255, 0.03) 50%, transparent 60%);
  background-size: 250% 250%;
  animation: userShimmer 4s ease-in-out infinite;
  pointer-events: none;
}

@keyframes userShimmer {
  0% { background-position: 200% 200%; }
  100% { background-position: -50% -50%; }
}

.message.user .message-content {
  color: var(--text-primary);
  font-size: 0.95rem;
  line-height: 1.7;
  position: relative;
  z-index: 1;
}

/* AI 消息头像 */
.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  position: relative;
  margin-top: 2px;
}

.avatar-glow {
  position: absolute;
  inset: -4px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(212, 168, 83, 0.2) 0%, transparent 70%);
  opacity: 0.5;
  transition: opacity 0.5s;
}

.avatar-glow.active {
  opacity: 1;
  animation: orbPulse 2s ease-in-out infinite;
}

@keyframes orbPulse {
  0%, 100% { transform: scale(1); opacity: 0.6; }
  50% { transform: scale(1.3); opacity: 1; }
}

.avatar-icon {
  font-size: 1.1rem;
  color: var(--gold);
  position: relative;
  z-index: 1;
}

/* AI 消息体 */
.message.assistant .message-body {
  background: linear-gradient(135deg,
    rgba(22, 25, 42, 0.95) 0%,
    rgba(26, 31, 53, 0.98) 100%
  );
  border: 1px solid rgba(212, 168, 83, 0.12);
  border-radius: 4px 18px 18px 18px;
  padding: 1rem 1.4rem;
  position: relative;
  overflow: hidden;
}

/* 金色顶部装饰线 */
.message.assistant .message-body::before {
  content: '';
  position: absolute;
  top: 0;
  left: 10%;
  right: 10%;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--gold-dim), transparent);
  opacity: 0.6;
}

/* 微光底色 */
.message.assistant .message-body::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(ellipse at 50% 0%, rgba(212, 168, 83, 0.03) 0%, transparent 60%);
  pointer-events: none;
}

.message.assistant .message-content {
  white-space: pre-wrap;
  color: var(--text-primary);
  font-size: 0.95rem;
  line-height: 1.85;
  position: relative;
  z-index: 1;
  font-family: var(--font-body);
}

/* ===== 打字中的光晕效果 ===== */
.message.assistant.typing .message-body {
  animation: typingGlow 1.8s ease-in-out infinite;
}

@keyframes typingGlow {
  0%, 100% {
    box-shadow: 0 0 8px rgba(212, 168, 83, 0.05), inset 0 0 8px rgba(212, 168, 83, 0.02);
  }
  50% {
    box-shadow: 0 0 20px rgba(212, 168, 83, 0.12), inset 0 0 15px rgba(212, 168, 83, 0.04);
  }
}

/* ===== 各类型段落样式 ===== */

/* 开场白 / 结束语 — 温暖琥珀 */
.message.section-opening .message-body,
.message.section-closing .message-body {
  background: linear-gradient(135deg,
    rgba(40, 28, 12, 0.95) 0%,
    rgba(50, 35, 18, 0.98) 100%
  );
  border-color: rgba(212, 168, 83, 0.2);
}

.message.section-opening .section-header,
.message.section-closing .section-header {
  border-bottom-color: rgba(212, 168, 83, 0.15);
}

.message.section-opening .section-title,
.message.section-closing .section-title {
  color: var(--gold-light);
}

/* 牌面解读 — 神秘紫 */
.message.section-reading .message-body {
  background: linear-gradient(135deg,
    rgba(30, 18, 50, 0.95) 0%,
    rgba(40, 25, 65, 0.98) 100%
  );
  border-color: rgba(139, 92, 246, 0.2);
}

.message.section-reading .message-body::before {
  background: linear-gradient(90deg, transparent, var(--accent-purple), transparent);
  opacity: 0.4;
}

.message.section-reading .section-header {
  border-bottom-color: rgba(139, 92, 246, 0.15);
}

.message.section-reading .section-title {
  color: #b794f6;
}

/* 整体分析 — 深邃蓝 */
.message.section-analysis .message-body {
  background: linear-gradient(135deg,
    rgba(12, 25, 45, 0.95) 0%,
    rgba(18, 32, 55, 0.98) 100%
  );
  border-color: rgba(96, 165, 250, 0.2);
}

.message.section-analysis .message-body::before {
  background: linear-gradient(90deg, transparent, var(--accent-blue), transparent);
  opacity: 0.4;
}

.message.section-analysis .section-header {
  border-bottom-color: rgba(96, 165, 250, 0.15);
}

.message.section-analysis .section-title {
  color: #93c5fd;
}

/* 指引建议 — 翡翠绿 */
.message.section-guidance .message-body {
  background: linear-gradient(135deg,
    rgba(12, 35, 28, 0.95) 0%,
    rgba(18, 45, 35, 0.98) 100%
  );
  border-color: rgba(52, 211, 153, 0.2);
}

.message.section-guidance .message-body::before {
  background: linear-gradient(90deg, transparent, var(--accent-emerald), transparent);
  opacity: 0.4;
}

.message.section-guidance .section-header {
  border-bottom-color: rgba(52, 211, 153, 0.15);
}

.message.section-guidance .section-title {
  color: #6ee7b7;
}

/* ===== 段落标题 ===== */
.section-header {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  margin-bottom: 0.8rem;
  padding-bottom: 0.6rem;
  border-bottom: 1px solid rgba(212, 168, 83, 0.08);
  position: relative;
  z-index: 1;
}

.section-icon {
  font-size: 1.1rem;
}

.section-title {
  font-family: var(--font-display);
  font-weight: 600;
  font-size: 0.85rem;
  letter-spacing: 0.08em;
  color: var(--gold);
}

/* ===== 加载动画 ===== */
.loading-message {
  opacity: 1 !important;
  animation: none !important;
}

.oracle-typing {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.3rem 0;
}

.oracle-orb {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--gold);
  box-shadow: 0 0 12px rgba(212, 168, 83, 0.6), 0 0 24px rgba(212, 168, 83, 0.3);
  animation: orbBreath 1.8s ease-in-out infinite;
}

@keyframes orbBreath {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 12px rgba(212, 168, 83, 0.6), 0 0 24px rgba(212, 168, 83, 0.3);
  }
  50% {
    transform: scale(1.2);
    box-shadow: 0 0 20px rgba(212, 168, 83, 0.8), 0 0 40px rgba(212, 168, 83, 0.4);
  }
}

.oracle-text {
  font-family: var(--font-body);
  font-size: 0.85rem;
  color: var(--text-muted);
  letter-spacing: 0.05em;
}

/* ===== 输入区域 ===== */
.chat-input {
  position: relative;
  z-index: 10;
  padding: 1rem 1.5rem 1.5rem;
  background: linear-gradient(0deg, rgba(8, 11, 22, 0.98) 0%, rgba(8, 11, 22, 0.85) 80%, transparent 100%);
}

.input-wrapper {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  background: rgba(22, 25, 42, 0.9);
  border: 1px solid rgba(212, 168, 83, 0.12);
  border-radius: 28px;
  padding: 0.4rem 0.5rem 0.4rem 1.5rem;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.input-wrapper:focus-within {
  border-color: rgba(212, 168, 83, 0.3);
  box-shadow: 0 0 20px rgba(212, 168, 83, 0.06);
}

.input-wrapper input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 0.95rem;
  padding: 0.6rem 0;
}

.input-wrapper input::placeholder {
  color: var(--text-muted);
  font-style: italic;
}

.send-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--gold-dim), var(--gold));
  border: none;
  color: var(--midnight-deep);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.08);
  box-shadow: 0 0 20px rgba(212, 168, 83, 0.4);
}

.send-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
  transform: none;
}
</style>
