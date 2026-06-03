<template>
  <div class="spread-select">
    <!-- 星空背景 -->
    <div class="starfield">
      <div v-for="i in 15" :key="i" class="star" :class="`star-${i}`"></div>
    </div>

    <h1 class="page-title">选择牌阵</h1>

    <div class="spread-container">
      <button class="nav-btn" @click="prevSpread">
        <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M15 18l-6-6 6-6"/>
        </svg>
      </button>

      <div class="spread-card">
        <div class="spread-preview">
          <div v-if="currentSpread.id === 'three-card'" class="three-card-spread">
            <div class="card-slot">1</div>
            <div class="card-slot">2</div>
            <div class="card-slot">3</div>
          </div>
          <div v-else class="cross-spread">
            <div class="card-slot top">3</div>
            <div class="cross-middle">
              <div class="card-slot left">1</div>
              <div class="card-slot center">4</div>
              <div class="card-slot right">2</div>
            </div>
            <div class="card-slot bottom">5</div>
          </div>
        </div>

        <div class="spread-info">
          <h2 class="spread-name">{{ currentSpread.name }}</h2>
          <p class="spread-subtitle">{{ currentSpread.subtitle }}</p>
          <div class="spread-divider"></div>
          <div class="description">
            <p v-for="(p, i) in currentSpread.description" :key="i">{{ p }}</p>
          </div>
        </div>
      </div>

      <button class="nav-btn" @click="nextSpread">
        <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M9 18l6-6-6-6"/>
        </svg>
      </button>
    </div>

    <button @click="startDraw" class="start-btn">
      <span class="btn-text">开始抽牌</span>
    </button>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'

const router = useRouter()
const sessionStore = useSessionStore()
const currentIndex = ref(0)

const spreads = [
  {
    id: 'three-card',
    name: '三张牌解析法',
    subtitle: '适合综合分析 & 单事解析',
    description: [
      '通用型解析牌阵，可以自由定义',
      '应用在很多场合，不受约束的解析相关事物',
      '或用来分析独立事情的某个方面'
    ],
    cardCount: 3
  },
  {
    id: 'love-cross',
    name: '爱情大十字',
    subtitle: '解析两性关系 & 爱情状况',
    description: [
      '注重内心情感，主要应用于情侣之间',
      '善于洞悉彼此关系中的情感状况并分析结果',
      '本牌阵布局合理清晰，用于感情心理的解析可以为感情生活中带来帮助',
      '如果你想解决感情问题，不妨试一下这个牌阵'
    ],
    cardCount: 5
  }
]

const currentSpread = ref(spreads[0])

const nextSpread = () => {
  currentIndex.value = (currentIndex.value + 1) % spreads.length
  currentSpread.value = spreads[currentIndex.value]
}

const prevSpread = () => {
  currentIndex.value = (currentIndex.value - 1 + spreads.length) % spreads.length
  currentSpread.value = spreads[currentIndex.value]
}

const startDraw = () => {
  sessionStore.setSelectedSpread(currentSpread.value)
  router.push('/draw-result')
}
</script>

<style scoped>
.spread-select {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 2rem;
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

.star-1 { top: 8%; left: 12%; animation-delay: 0s; }
.star-2 { top: 18%; left: 82%; animation-delay: 0.7s; width: 1px; height: 1px; }
.star-3 { top: 28%; left: 45%; animation-delay: 1.4s; }
.star-4 { top: 38%; left: 68%; animation-delay: 0.3s; width: 1px; height: 1px; }
.star-5 { top: 48%; left: 22%; animation-delay: 1s; }
.star-6 { top: 58%; left: 88%; animation-delay: 1.7s; width: 1px; height: 1px; }
.star-7 { top: 68%; left: 35%; animation-delay: 0.5s; }
.star-8 { top: 78%; left: 72%; animation-delay: 1.2s; width: 1px; height: 1px; }
.star-9 { top: 88%; left: 15%; animation-delay: 1.9s; }
.star-10 { top: 15%; left: 55%; animation-delay: 0.8s; width: 1px; height: 1px; }
.star-11 { top: 35%; left: 92%; animation-delay: 1.5s; }
.star-12 { top: 55%; left: 8%; animation-delay: 0.2s; width: 1px; height: 1px; }
.star-13 { top: 75%; left: 50%; animation-delay: 0.9s; }
.star-14 { top: 92%; left: 78%; animation-delay: 1.6s; width: 1px; height: 1px; }
.star-15 { top: 5%; left: 40%; animation-delay: 1.1s; }

@keyframes starTwinkle {
  0%, 100% { opacity: 0.15; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.3); }
}

.page-title {
  font-family: var(--font-display);
  font-size: 2.2rem;
  font-weight: 600;
  letter-spacing: 0.15em;
  margin-bottom: 2rem;
  background: linear-gradient(180deg, var(--gold-light) 0%, var(--gold) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  position: relative;
  z-index: 1;
}

.spread-container {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  margin-bottom: 2rem;
  position: relative;
  z-index: 1;
}

.nav-btn {
  width: 48px;
  height: 48px;
  background: transparent;
  border: 1px solid var(--midnight-border);
  border-radius: 50%;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-btn:hover {
  border-color: var(--gold-dim);
  color: var(--gold);
  background: rgba(212, 168, 83, 0.06);
}

.spread-card {
  background: rgba(22, 25, 42, 0.9);
  border: 1px solid rgba(212, 168, 83, 0.1);
  border-radius: 16px;
  padding: 2rem;
  width: 600px;
  min-height: 480px;
}

.spread-preview {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 220px;
  margin-bottom: 1.5rem;
}

.three-card-spread {
  display: flex;
  gap: 1.5rem;
}

.cross-spread {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.cross-middle {
  display: flex;
  gap: 1.5rem;
  align-items: center;
}

.card-slot {
  width: 75px;
  height: 110px;
  background: linear-gradient(145deg, rgba(37, 43, 69, 0.8), rgba(26, 31, 53, 0.9));
  border: 1px solid rgba(212, 168, 83, 0.15);
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  color: var(--gold-dim);
  font-family: var(--font-display);
  font-weight: 600;
  font-size: 1.1rem;
  transition: border-color 0.3s;
}

.spread-info {
  text-align: center;
}

.spread-name {
  font-family: var(--font-display);
  font-size: 1.8rem;
  font-weight: 600;
  letter-spacing: 0.1em;
  margin-bottom: 0.4rem;
  color: var(--text-primary);
}

.spread-subtitle {
  color: var(--text-muted);
  font-family: var(--font-body);
  font-size: 0.9rem;
  font-style: italic;
  margin-bottom: 1rem;
}

.spread-divider {
  width: 60px;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--gold-dim), transparent);
  margin: 0 auto 1rem;
}

.description {
  color: var(--text-secondary);
  line-height: 1.8;
}

.description p {
  margin-bottom: 0.4rem;
  font-size: 0.9rem;
  font-family: var(--font-body);
}

.start-btn {
  padding: 1rem 3.5rem;
  font-family: var(--font-display);
  font-size: 1rem;
  letter-spacing: 0.2em;
  background: transparent;
  border: 1px solid var(--gold-dim);
  border-radius: 0;
  color: var(--gold);
  cursor: pointer;
  transition: all 0.4s;
  position: relative;
  z-index: 1;
}

.start-btn:hover {
  border-color: var(--gold);
  background: rgba(212, 168, 83, 0.08);
  box-shadow: 0 0 25px rgba(212, 168, 83, 0.12);
  transform: translateY(-2px);
}

.btn-text {
  position: relative;
  z-index: 1;
}
</style>
