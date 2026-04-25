<template>
  <div class="home">
    <div class="hero">
      <h1>✨ AI 塔罗牌</h1>
      <p>探索你的内心，获得智慧的指引</p>
      <p class="subtitle">一次神秘的旅程，从你开始...</p>
      <button @click="startDivination" class="start-btn" :disabled="isLoading">
        {{ isLoading ? '准备中...' : '开始占卜' }}
      </button>
      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'

const router = useRouter()
const sessionStore = useSessionStore()
const isLoading = ref(false)
const errorMessage = ref('')

const startDivination = async () => {
  console.log('开始占卜按钮被点击')
  isLoading.value = true
  errorMessage.value = ''
  
  try {
    // 先不依赖后端API，直接创建一个假的sessionId
    const sessionId = 'session-' + Date.now()
    console.log('生成的sessionId:', sessionId)
    sessionStore.setSessionId(sessionId)
    console.log('准备跳转到 /spread-select')
    router.push('/spread-select')
  } catch (error) {
    console.error('启动失败:', error)
    errorMessage.value = '启动失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.home {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  text-align: center;
}

.hero h1 {
  font-size: 3.5rem;
  margin-bottom: 1rem;
  background: linear-gradient(45deg, #ff9a9e, #fecfef, #fecfef);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 0 40px rgba(255, 154, 158, 0.3);
}

.hero p {
  font-size: 1.3rem;
  color: #aaa;
  margin-bottom: 0.5rem;
}

.subtitle {
  font-size: 1rem !important;
  color: #888 !important;
  margin-bottom: 2rem !important;
  font-style: italic;
}

.start-btn {
  padding: 1.2rem 3rem;
  font-size: 1.2rem;
  background: linear-gradient(45deg, #667eea, #764ba2);
  border: none;
  border-radius: 50px;
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
}

.start-btn:hover {
  transform: scale(1.05) translateY(-2px);
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.6);
}

.start-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.error {
  color: #ff6b6b;
  margin-top: 1rem;
  font-size: 0.9rem;
}
</style>
