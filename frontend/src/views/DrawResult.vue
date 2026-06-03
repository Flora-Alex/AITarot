<template>
  <div class="draw-result">
    <!-- 星空背景 -->
    <div class="starfield">
      <div v-for="i in 20" :key="i" class="star" :class="`star-${i}`"></div>
    </div>

    <!-- 指引页面 -->
    <div v-if="currentStep === 'guide'" class="guide-container">
      <h1 class="spread-title">Flora 塔罗 — <span class="highlight">{{ selectedSpread.id === 'three-card' ? '无牌阵三张' : '爱情十字牌阵' }}</span></h1>

      <div class="guide-list">
        <div v-for="(item, i) in getGuideItems" :key="i" class="guide-item">
          <div class="guide-number">{{ i + 1 }}</div>
          <div class="guide-text">
            <span class="guide-title">{{ item.title }}</span>
            <span class="guide-hint">请专注问题，并保持静心</span>
          </div>
        </div>
      </div>

      <button @click="handleStartDraw" class="action-btn">
        开始抽牌
      </button>
    </div>

    <!-- 洗牌动画 -->
    <div v-else-if="currentStep === 'shuffle'" class="shuffle-animation">
      <div class="shuffle-container">
        <div v-for="i in 12" :key="i" class="shuffle-card">
          ✦
        </div>
      </div>
      <h2 class="shuffle-text">命运正在交织...</h2>
    </div>

    <!-- 结果展示 -->
    <div v-else class="result-container">
      <h1 class="spread-name">{{ selectedSpread.name }}</h1>

      <div class="spread-layout">
        <div v-if="selectedSpread.id === 'three-card'" class="three-card-layout">
          <div v-for="(card, i) in cardsResult" :key="i" class="card-item">
            <div class="card-label">位置 {{ i + 1 }}</div>
            <div class="card-display">
              <span class="card-name">{{ card.nameCn }}</span>
              <span class="card-position" :class="{ reversed: !card.upright }">{{ card.upright ? '正位' : '逆位' }}</span>
            </div>
          </div>
        </div>

        <div v-else class="cross-layout">
          <div class="card-item top">
            <div class="card-label">位置 3</div>
            <div class="card-display" v-if="cardsResult[2]">
              <span class="card-name">{{ cardsResult[2].nameCn }}</span>
              <span class="card-position" :class="{ reversed: !cardsResult[2].upright }">{{ cardsResult[2].upright ? '正位' : '逆位' }}</span>
            </div>
          </div>

          <div class="cross-middle">
            <div class="card-item left">
              <div class="card-label">位置 1</div>
              <div class="card-display" v-if="cardsResult[0]">
                <span class="card-name">{{ cardsResult[0].nameCn }}</span>
                <span class="card-position" :class="{ reversed: !cardsResult[0].upright }">{{ cardsResult[0].upright ? '正位' : '逆位' }}</span>
              </div>
            </div>

            <div class="card-item center">
              <div class="card-label">位置 4</div>
              <div class="card-display" v-if="cardsResult[3]">
                <span class="card-name">{{ cardsResult[3].nameCn }}</span>
                <span class="card-position" :class="{ reversed: !cardsResult[3].upright }">{{ cardsResult[3].upright ? '正位' : '逆位' }}</span>
              </div>
            </div>

            <div class="card-item right">
              <div class="card-label">位置 2</div>
              <div class="card-display" v-if="cardsResult[1]">
                <span class="card-name">{{ cardsResult[1].nameCn }}</span>
                <span class="card-position" :class="{ reversed: !cardsResult[1].upright }">{{ cardsResult[1].upright ? '正位' : '逆位' }}</span>
              </div>
            </div>
          </div>

          <div class="card-item bottom">
            <div class="card-label">位置 5</div>
            <div class="card-display" v-if="cardsResult[4]">
              <span class="card-name">{{ cardsResult[4].nameCn }}</span>
              <span class="card-position" :class="{ reversed: !cardsResult[4].upright }">{{ cardsResult[4].upright ? '正位' : '逆位' }}</span>
            </div>
          </div>
        </div>
      </div>

      <button @click="goToChat" class="action-btn">
        开始解读
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'

const tarotCardsList = [
  { id: 'fool', name: 'Fool', nameCn: '愚者' },
  { id: 'magician', name: 'Magician', nameCn: '魔术师' },
  { id: 'high-priestess', name: 'High Priestess', nameCn: '女祭司' },
  { id: 'empress', name: 'Empress', nameCn: '女皇' },
  { id: 'emperor', name: 'Emperor', nameCn: '皇帝' },
  { id: 'hierophant', name: 'Hierophant', nameCn: '教皇' },
  { id: 'lovers', name: 'Lovers', nameCn: '恋人' },
  { id: 'chariot', name: 'Chariot', nameCn: '战车' },
  { id: 'strength', name: 'Strength', nameCn: '力量' },
  { id: 'hermit', name: 'Hermit', nameCn: '隐士' },
  { id: 'wheel', name: 'Wheel of Fortune', nameCn: '命运之轮' },
  { id: 'justice', name: 'Justice', nameCn: '正义' },
  { id: 'hanged-man', name: 'Hanged Man', nameCn: '倒吊人' },
  { id: 'death', name: 'Death', nameCn: '死神' },
  { id: 'temperance', name: 'Temperance', nameCn: '节制' },
  { id: 'devil', name: 'Devil', nameCn: '恶魔' },
  { id: 'tower', name: 'Tower', nameCn: '塔' },
  { id: 'star', name: 'Star', nameCn: '星星' },
  { id: 'moon', name: 'Moon', nameCn: '月亮' },
  { id: 'sun', name: 'Sun', nameCn: '太阳' },
  { id: 'judgement', name: 'Judgement', nameCn: '审判' },
  { id: 'world', name: 'World', nameCn: '世界' }
]

function shuffleCards(array) {
  const newArray = [...array]
  for (let i = newArray.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [newArray[i], newArray[j]] = [newArray[j], newArray[i]]
  }
  return newArray
}

const router = useRouter()
const sessionStore = useSessionStore()
const currentStep = ref('guide')
const cardsResult = ref([])
const selectedSpread = ref(sessionStore.selectedSpread || { id: 'three-card', name: '三张牌解析法', cardCount: 3 })

const getGuideItems = computed(() => {
  if (selectedSpread.value.id === 'three-card') {
    return [
      { title: '万用牌阵第一张' },
      { title: '万用牌阵第二张' },
      { title: '万用牌阵第三张' }
    ]
  } else {
    return [
      { title: '自己目前的心情及想法' },
      { title: '对方现在的心理及态度' },
      { title: '彼此现在的状况' },
      { title: '目前周遭的环境情况' },
      { title: '彼此关系最后的结果' }
    ]
  }
})

async function handleStartDraw() {
  currentStep.value = 'shuffle'
  await new Promise(resolve => setTimeout(resolve, 2500))

  const shuffled = shuffleCards(tarotCardsList)
  const selected = shuffled.slice(0, selectedSpread.value.cardCount)
  const final = selected.map(card => ({
    ...card,
    upright: Math.random() > 0.5
  }))

  cardsResult.value = final
  sessionStore.setSelectedCards(final)
  currentStep.value = 'result'
}

function goToChat() {
  router.push('/chat')
}
</script>

<style scoped>
.draw-result {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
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

.star-1 { top: 6%; left: 14%; animation-delay: 0s; }
.star-2 { top: 16%; left: 78%; animation-delay: 0.6s; width: 1px; height: 1px; }
.star-3 { top: 26%; left: 42%; animation-delay: 1.2s; }
.star-4 { top: 36%; left: 65%; animation-delay: 0.3s; width: 1px; height: 1px; }
.star-5 { top: 46%; left: 20%; animation-delay: 0.9s; }
.star-6 { top: 56%; left: 85%; animation-delay: 1.5s; width: 1px; height: 1px; }
.star-7 { top: 66%; left: 32%; animation-delay: 0.4s; }
.star-8 { top: 76%; left: 58%; animation-delay: 1s; width: 1px; height: 1px; }
.star-9 { top: 86%; left: 12%; animation-delay: 1.6s; }
.star-10 { top: 92%; left: 72%; animation-delay: 0.7s; width: 1px; height: 1px; }
.star-11 { top: 10%; left: 52%; animation-delay: 1.3s; }
.star-12 { top: 30%; left: 88%; animation-delay: 0.2s; width: 1px; height: 1px; }
.star-13 { top: 50%; left: 8%; animation-delay: 0.8s; }
.star-14 { top: 70%; left: 48%; animation-delay: 1.4s; width: 1px; height: 1px; }
.star-15 { top: 90%; left: 35%; animation-delay: 1.1s; }
.star-16 { top: 20%; left: 92%; animation-delay: 0.5s; width: 1px; height: 1px; }
.star-17 { top: 40%; left: 55%; animation-delay: 1.7s; }
.star-18 { top: 60%; left: 18%; animation-delay: 0.1s; width: 1px; height: 1px; }
.star-19 { top: 80%; left: 82%; animation-delay: 0.9s; }
.star-20 { top: 5%; left: 68%; animation-delay: 1.5s; width: 1px; height: 1px; }

@keyframes starTwinkle {
  0%, 100% { opacity: 0.15; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.3); }
}

/* 通用按钮 */
.action-btn {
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

.action-btn:hover {
  border-color: var(--gold);
  background: rgba(212, 168, 83, 0.08);
  box-shadow: 0 0 25px rgba(212, 168, 83, 0.12);
  transform: translateY(-2px);
}

/* 指引页面 */
.guide-container {
  text-align: center;
  width: 100%;
  max-width: 700px;
  position: relative;
  z-index: 1;
}

.spread-title {
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 600;
  letter-spacing: 0.08em;
  margin-bottom: 2rem;
  color: var(--text-primary);
}

.highlight {
  color: var(--gold);
}

.guide-list {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
  margin-bottom: 2.5rem;
}

.guide-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem 1.2rem;
  background: rgba(22, 25, 42, 0.8);
  border: 1px solid rgba(212, 168, 83, 0.06);
  border-radius: 10px;
  transition: border-color 0.3s;
}

.guide-item:hover {
  border-color: rgba(212, 168, 83, 0.15);
}

.guide-number {
  width: 44px;
  height: 44px;
  background: rgba(212, 168, 83, 0.08);
  border: 1px solid rgba(212, 168, 83, 0.15);
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-family: var(--font-display);
  font-size: 1.2rem;
  font-weight: 600;
  color: var(--gold);
  flex-shrink: 0;
}

.guide-text {
  display: flex;
  flex-direction: column;
  text-align: left;
  gap: 0.2rem;
}

.guide-title {
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 1.05rem;
  font-weight: 500;
}

.guide-hint {
  color: var(--text-muted);
  font-size: 0.8rem;
  font-family: var(--font-body);
}

/* 洗牌动画 */
.shuffle-animation {
  text-align: center;
  position: relative;
  z-index: 1;
}

.shuffle-container {
  position: relative;
  width: 400px;
  height: 300px;
  margin-bottom: 2rem;
  display: flex;
  justify-content: center;
  align-items: center;
}

.shuffle-card {
  position: absolute;
  width: 65px;
  height: 98px;
  background: linear-gradient(145deg, rgba(37, 43, 69, 0.9), rgba(26, 31, 53, 0.95));
  border: 1px solid rgba(212, 168, 83, 0.2);
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 1.3rem;
  color: var(--gold);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
}

.shuffle-card:nth-child(1) { animation: shuffle1 2s ease-in-out infinite; }
.shuffle-card:nth-child(2) { animation: shuffle2 2s ease-in-out infinite 0.1s; }
.shuffle-card:nth-child(3) { animation: shuffle3 2s ease-in-out infinite 0.2s; }
.shuffle-card:nth-child(4) { animation: shuffle4 2s ease-in-out infinite 0.3s; }
.shuffle-card:nth-child(5) { animation: shuffle5 2s ease-in-out infinite 0.4s; }
.shuffle-card:nth-child(6) { animation: shuffle6 2s ease-in-out infinite 0.5s; }
.shuffle-card:nth-child(7) { animation: shuffle7 2s ease-in-out infinite 0.6s; }
.shuffle-card:nth-child(8) { animation: shuffle8 2s ease-in-out infinite 0.7s; }
.shuffle-card:nth-child(9) { animation: shuffle9 2s ease-in-out infinite 0.8s; }
.shuffle-card:nth-child(10) { animation: shuffle10 2s ease-in-out infinite 0.9s; }
.shuffle-card:nth-child(11) { animation: shuffle11 2s ease-in-out infinite 1s; }
.shuffle-card:nth-child(12) { animation: shuffle12 2s ease-in-out infinite 1.1s; }

@keyframes shuffle1 {
  0%, 100% { transform: rotate(-30deg) translate(-80px, -40px); }
  50% { transform: rotate(10deg) translate(60px, -60px); }
}
@keyframes shuffle2 {
  0%, 100% { transform: rotate(-15deg) translate(-40px, -70px); }
  50% { transform: rotate(20deg) translate(30px, -50px); }
}
@keyframes shuffle3 {
  0%, 100% { transform: rotate(0deg) translate(0px, -80px); }
  50% { transform: rotate(-15deg) translate(-20px, -40px); }
}
@keyframes shuffle4 {
  0%, 100% { transform: rotate(15deg) translate(40px, -70px); }
  50% { transform: rotate(-10deg) translate(-60px, -50px); }
}
@keyframes shuffle5 {
  0%, 100% { transform: rotate(30deg) translate(80px, -40px); }
  50% { transform: rotate(0deg) translate(0px, -60px); }
}
@keyframes shuffle6 {
  0%, 100% { transform: rotate(-25deg) translate(-60px, 0px); }
  50% { transform: rotate(25deg) translate(70px, -30px); }
}
@keyframes shuffle7 {
  0%, 100% { transform: rotate(25deg) translate(60px, 0px); }
  50% { transform: rotate(-20deg) translate(-70px, -30px); }
}
@keyframes shuffle8 {
  0%, 100% { transform: rotate(-20deg) translate(-50px, 30px); }
  50% { transform: rotate(15deg) translate(50px, 10px); }
}
@keyframes shuffle9 {
  0%, 100% { transform: rotate(20deg) translate(50px, 30px); }
  50% { transform: rotate(-10deg) translate(-40px, 10px); }
}
@keyframes shuffle10 {
  0%, 100% { transform: rotate(-10deg) translate(-30px, 60px); }
  50% { transform: rotate(5deg) translate(30px, 40px); }
}
@keyframes shuffle11 {
  0%, 100% { transform: rotate(10deg) translate(30px, 60px); }
  50% { transform: rotate(-5deg) translate(-20px, 40px); }
}
@keyframes shuffle12 {
  0%, 100% { transform: rotate(0deg) translate(0px, 80px); }
  50% { transform: rotate(0deg) translate(10px, 50px); }
}

.shuffle-text {
  font-family: var(--font-display);
  color: var(--gold);
  font-size: 1.3rem;
  letter-spacing: 0.2em;
  font-weight: 400;
}

/* 结果展示 */
.result-container {
  text-align: center;
  position: relative;
  z-index: 1;
}

.spread-name {
  font-family: var(--font-display);
  font-size: 1.8rem;
  font-weight: 600;
  letter-spacing: 0.1em;
  margin-bottom: 2rem;
  background: linear-gradient(180deg, var(--gold-light) 0%, var(--gold) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.spread-layout {
  margin-bottom: 2.5rem;
}

.three-card-layout {
  display: flex;
  gap: 2rem;
  justify-content: center;
  flex-wrap: wrap;
}

.cross-layout {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
}

.cross-middle {
  display: flex;
  gap: 1.5rem;
  align-items: center;
}

.card-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.card-label {
  color: var(--text-muted);
  font-size: 0.8rem;
  font-family: var(--font-body);
  letter-spacing: 0.1em;
}

.card-display {
  width: 115px;
  height: 170px;
  background: linear-gradient(145deg, rgba(37, 43, 69, 0.9), rgba(26, 31, 53, 0.95));
  border: 1px solid rgba(212, 168, 83, 0.2);
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 0.8rem;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.card-display:hover {
  border-color: rgba(212, 168, 83, 0.35);
  box-shadow: 0 0 20px rgba(212, 168, 83, 0.08);
}

.card-name {
  color: var(--text-primary);
  font-family: var(--font-body);
  font-weight: 600;
  font-size: 1rem;
  text-align: center;
}

.card-position {
  font-family: var(--font-display);
  font-size: 0.75rem;
  margin-top: 0.5rem;
  letter-spacing: 0.15em;
  color: var(--gold);
}

.card-position.reversed {
  color: var(--accent-purple);
}
</style>
