<template>
  <div class="home">
    <!-- 星空背景 -->
    <div class="starfield">
      <div v-for="i in 30" :key="i" class="star" :class="`star-${i}`"></div>
    </div>

    <div class="hero">
      <!-- 装饰纹样 -->
      <div class="ornament-top">
        <svg viewBox="0 0 200 20" width="200" height="20">
          <line x1="0" y1="10" x2="70" y2="10" stroke="currentColor" stroke-width="0.5" opacity="0.4"/>
          <circle cx="80" cy="10" r="2" fill="currentColor" opacity="0.5"/>
          <circle cx="100" cy="10" r="3" fill="currentColor" opacity="0.7"/>
          <circle cx="120" cy="10" r="2" fill="currentColor" opacity="0.5"/>
          <line x1="130" y1="10" x2="200" y2="10" stroke="currentColor" stroke-width="0.5" opacity="0.4"/>
        </svg>
      </div>

      <h1 class="title">Flora</h1>
      <p class="title-sub">AI 塔罗心灵导师</p>

      <div class="ornament-divider">
        <svg viewBox="0 0 160 12" width="160" height="12">
          <path d="M0 6 L60 6" stroke="currentColor" stroke-width="0.5" opacity="0.3"/>
          <path d="M72 1 L80 6 L72 11 L68 6 Z" fill="currentColor" opacity="0.5"/>
          <path d="M88 1 L92 6 L88 11 L80 6 Z" fill="currentColor" opacity="0.5"/>
          <path d="M100 6 L160 6" stroke="currentColor" stroke-width="0.5" opacity="0.3"/>
        </svg>
      </div>

      <p class="subtitle">探索你的内心，获得智慧的指引</p>
      <p class="subtitle-hint">一次神秘的旅程，从你开始...</p>

      <button @click="startDivination" class="start-btn" :disabled="isLoading">
        <span class="btn-glow"></span>
        <span class="btn-text">{{ isLoading ? '准备中...' : '开始占卜' }}</span>
      </button>

      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'
import { createSession } from '../api'

const router = useRouter()
const sessionStore = useSessionStore()
const isLoading = ref(false)
const errorMessage = ref('')

const startDivination = async () => {
  isLoading.value = true
  errorMessage.value = ''

  try {
    const sessionId = await createSession()
    sessionStore.setSessionId(sessionId)
    router.push('/question')
  } catch (error) {
    console.error('启动失败:', error)
    errorMessage.value = '无法连接到服务器，请确认后端已启动'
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
  position: relative;
  overflow: hidden;
}

/* 星空背景 */
.starfield {
  position: fixed;
  inset: 0;
  pointer-events: none;
}

.star {
  position: absolute;
  width: 2px;
  height: 2px;
  background: var(--gold-light);
  border-radius: 50%;
  animation: starTwinkle 3s ease-in-out infinite;
}

.star-1 { top: 8%; left: 15%; animation-delay: 0s; }
.star-2 { top: 15%; left: 80%; animation-delay: 0.7s; width: 1px; height: 1px; }
.star-3 { top: 5%; left: 50%; animation-delay: 1.4s; }
.star-4 { top: 25%; left: 30%; animation-delay: 0.3s; width: 1px; height: 1px; }
.star-5 { top: 20%; left: 65%; animation-delay: 1s; }
.star-6 { top: 35%; left: 10%; animation-delay: 1.7s; width: 1px; height: 1px; }
.star-7 { top: 30%; left: 90%; animation-delay: 0.5s; }
.star-8 { top: 45%; left: 40%; animation-delay: 1.2s; width: 1px; height: 1px; }
.star-9 { top: 40%; left: 75%; animation-delay: 1.9s; }
.star-10 { top: 55%; left: 20%; animation-delay: 0.8s; width: 1px; height: 1px; }
.star-11 { top: 50%; left: 60%; animation-delay: 1.5s; }
.star-12 { top: 65%; left: 85%; animation-delay: 0.2s; width: 1px; height: 1px; }
.star-13 { top: 60%; left: 5%; animation-delay: 0.9s; }
.star-14 { top: 75%; left: 45%; animation-delay: 1.6s; width: 1px; height: 1px; }
.star-15 { top: 70%; left: 70%; animation-delay: 0.4s; }
.star-16 { top: 80%; left: 25%; animation-delay: 1.1s; width: 1px; height: 1px; }
.star-17 { top: 85%; left: 55%; animation-delay: 1.8s; }
.star-18 { top: 90%; left: 15%; animation-delay: 0.6s; width: 1px; height: 1px; }
.star-19 { top: 95%; left: 80%; animation-delay: 1.3s; }
.star-20 { top: 12%; left: 35%; animation-delay: 2s; width: 1px; height: 1px; }
.star-21 { top: 22%; left: 95%; animation-delay: 0.1s; }
.star-22 { top: 38%; left: 55%; animation-delay: 0.8s; width: 1px; height: 1px; }
.star-23 { top: 48%; left: 8%; animation-delay: 1.5s; }
.star-24 { top: 58%; left: 88%; animation-delay: 0.3s; width: 1px; height: 1px; }
.star-25 { top: 68%; left: 35%; animation-delay: 1s; }
.star-26 { top: 78%; left: 65%; animation-delay: 1.7s; width: 1px; height: 1px; }
.star-27 { top: 88%; left: 45%; animation-delay: 0.5s; }
.star-28 { top: 3%; left: 72%; animation-delay: 1.2s; width: 1px; height: 1px; }
.star-29 { top: 33%; left: 50%; animation-delay: 0.9s; }
.star-30 { top: 43%; left: 92%; animation-delay: 1.6s; width: 1px; height: 1px; }

@keyframes starTwinkle {
  0%, 100% { opacity: 0.15; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.3); }
}

.hero {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.3rem;
}

.ornament-top {
  color: var(--gold);
  margin-bottom: 1.5rem;
  opacity: 0.8;
}

.title {
  font-family: var(--font-display);
  font-size: 4.5rem;
  font-weight: 700;
  letter-spacing: 0.15em;
  background: linear-gradient(180deg, var(--gold-light) 0%, var(--gold) 50%, var(--gold-dim) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: none;
  filter: drop-shadow(0 0 30px rgba(212, 168, 83, 0.15));
  line-height: 1.1;
}

.title-sub {
  font-family: var(--font-body);
  font-size: 1rem;
  color: var(--text-muted);
  letter-spacing: 0.35em;
  margin-top: 0.5rem;
}

.ornament-divider {
  color: var(--gold);
  margin: 2rem 0;
  opacity: 0.6;
}

.subtitle {
  font-family: var(--font-body);
  font-size: 1.15rem;
  color: var(--text-secondary);
  letter-spacing: 0.1em;
}

.subtitle-hint {
  font-family: var(--font-body);
  font-size: 0.85rem;
  color: var(--text-muted);
  font-style: italic;
  margin-bottom: 2.5rem;
}

.start-btn {
  position: relative;
  padding: 1.1rem 3.5rem;
  font-family: var(--font-display);
  font-size: 1rem;
  letter-spacing: 0.2em;
  background: transparent;
  border: 1px solid var(--gold-dim);
  border-radius: 0;
  color: var(--gold);
  cursor: pointer;
  transition: all 0.4s;
  overflow: hidden;
}

.start-btn .btn-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(212, 168, 83, 0.08), rgba(212, 168, 83, 0.15));
  opacity: 0;
  transition: opacity 0.4s;
}

.start-btn:hover .btn-glow {
  opacity: 1;
}

.start-btn:hover {
  border-color: var(--gold);
  box-shadow: 0 0 30px rgba(212, 168, 83, 0.15), inset 0 0 30px rgba(212, 168, 83, 0.05);
  transform: translateY(-2px);
}

.start-btn .btn-text {
  position: relative;
  z-index: 1;
}

.start-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
  transform: none;
}

.start-btn:disabled:hover .btn-glow {
  opacity: 0;
}

.error {
  color: var(--accent-rose);
  margin-top: 1.5rem;
  font-size: 0.85rem;
  font-family: var(--font-body);
}
</style>
