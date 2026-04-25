<template>
  <div class="draw-result">
    <!-- 调试信息 -->
    <div style="position: fixed; top: 10px; right: 10px; background: rgba(0,0,0,0.8); color: white; padding: 10px; border-radius: 5px; z-index: 9999;">
      当前步骤: {{ currentStep }}
    </div>
    
    <!-- 指引页面 -->
    <div v-if="currentStep === 'guide'" class="guide-container">
      <h1 class="spread-title">韦特塔罗-<span class="highlight">{{ selectedSpread.id === 'three-card' ? '无牌阵三张' : '爱情十字牌阵' }}</span></h1>
      
      <div class="guide-list">
        <div v-for="(item, i) in getGuideItems" :key="i" class="guide-item">
          <div class="guide-number">{{ i + 1 }}</div>
          <div class="guide-text">
            <span class="guide-title">{{ item.title }}</span>
            <span class="guide-hint">请专注问题，并保持静心</span>
          </div>
        </div>
      </div>
      
      <button @click="handleStartDraw" class="start-draw-btn">
        开始抽牌
      </button>
    </div>
    
    <!-- 洗牌动画 -->
    <div v-else-if="currentStep === 'shuffle'" class="shuffle-animation">
      <div class="shuffle-container">
        <div v-for="i in 12" :key="i" class="shuffle-card">
          ✨
        </div>
      </div>
      <h2>抽牌中...</h2>
    </div>
    
    <!-- 结果展示 -->
    <div v-else class="result-container">
      <h1 class="spread-name">{{ selectedSpread.name }}</h1>
      
      <div class="spread-layout">
        <div v-if="selectedSpread.id === 'three-card'" class="three-card-layout">
          <div v-for="(card, i) in cardsResult" :key="i" class="card-item">
            <div class="card-number">位置 {{ i + 1 }}</div>
            <div class="card-display">
              <span class="card-name">{{ card.nameCn }}</span>
              <span class="card-position">{{ card.upright ? '正位' : '逆位' }}</span>
            </div>
          </div>
        </div>
        
        <div v-else class="cross-layout">
          <div class="card-item top">
            <div class="card-number">位置 3</div>
            <div class="card-display" v-if="cardsResult[2]">
              <span class="card-name">{{ cardsResult[2].nameCn }}</span>
              <span class="card-position">{{ cardsResult[2].upright ? '正位' : '逆位' }}</span>
            </div>
          </div>
          
          <div class="cross-middle">
            <div class="card-item left">
              <div class="card-number">位置 1</div>
              <div class="card-display" v-if="cardsResult[0]">
                <span class="card-name">{{ cardsResult[0].nameCn }}</span>
                <span class="card-position">{{ cardsResult[0].upright ? '正位' : '逆位' }}</span>
              </div>
            </div>
            
            <div class="card-item center">
              <div class="card-number">位置 4</div>
              <div class="card-display" v-if="cardsResult[3]">
                <span class="card-name">{{ cardsResult[3].nameCn }}</span>
                <span class="card-position">{{ cardsResult[3].upright ? '正位' : '逆位' }}</span>
              </div>
            </div>
            
            <div class="card-item right">
              <div class="card-number">位置 2</div>
              <div class="card-display" v-if="cardsResult[1]">
                <span class="card-name">{{ cardsResult[1].nameCn }}</span>
                <span class="card-position">{{ cardsResult[1].upright ? '正位' : '逆位' }}</span>
              </div>
            </div>
          </div>
          
          <div class="card-item bottom">
            <div class="card-number">位置 5</div>
            <div class="card-display" v-if="cardsResult[4]">
              <span class="card-name">{{ cardsResult[4].nameCn }}</span>
              <span class="card-position">{{ cardsResult[4].upright ? '正位' : '逆位' }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <button @click="goToChat" class="continue-btn">
        开始解读
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'

// 塔罗牌数据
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

// 工具函数 - 洗牌
function shuffleCards(array) {
  const newArray = [...array]
  for (let i = newArray.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [newArray[i], newArray[j]] = [newArray[j], newArray[i]]
  }
  return newArray
}

// 状态
const router = useRouter()
const sessionStore = useSessionStore()
const currentStep = ref('guide')
const cardsResult = ref([])
const selectedSpread = ref(sessionStore.selectedSpread || { id: 'three-card', name: '三张牌解析法', cardCount: 3 })

// 计算属性 - 获取指引内容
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

// 处理开始抽牌
async function handleStartDraw() {
  console.log('开始抽牌动画')
  currentStep.value = 'shuffle'
  
  await new Promise(resolve => setTimeout(resolve, 2500))
  
  console.log('洗牌完成，开始抽牌')
  const shuffled = shuffleCards(tarotCardsList)
  const selected = shuffled.slice(0, selectedSpread.value.cardCount)
  const final = selected.map(card => ({
    ...card,
    upright: Math.random() > 0.5
  }))
  
  console.log('抽牌结果:', final)
  cardsResult.value = final
  sessionStore.setSelectedCards(final)
  
  console.log('跳转到结果页面')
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
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

/* 指引页面样式 */
.guide-container {
  text-align: center;
  width: 100%;
  max-width: 800px;
}

.spread-title {
  font-size: 2.5rem;
  margin-bottom: 1rem;
  color: #fff;
}

.highlight {
  color: #ff6b6b;
}

.guide-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 2rem;
}

.guide-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: rgba(45, 55, 72, 0.5);
  border-radius: 10px;
}

.guide-number {
  width: 50px;
  height: 50px;
  background: #6b7280;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 1.5rem;
  font-weight: bold;
  color: white;
  flex-shrink: 0;
}

.guide-text {
  display: flex;
  flex-direction: column;
  text-align: left;
  gap: 0.25rem;
}

.guide-title {
  color: #fff;
  font-size: 1.2rem;
  font-weight: 500;
}

.guide-hint {
  color: #9ca3af;
  font-size: 1rem;
}

.start-draw-btn {
  padding: 1rem 3rem;
  font-size: 1.2rem;
  background: linear-gradient(45deg, #667eea, #764ba2);
  border: none;
  border-radius: 50px;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
}

.start-draw-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.6);
}

/* 洗牌动画样式 */
.shuffle-animation {
  text-align: center;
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
  width: 70px;
  height: 105px;
  background: linear-gradient(145deg, #553c9a, #667eea);
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 1.5rem;
  color: white;
  box-shadow: 0 2px 10px rgba(0,0,0,0.3);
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

.shuffle-animation h2 {
  color: #fff;
  font-size: 1.5rem;
}

/* 结果展示样式 */
.result-container {
  text-align: center;
}

.spread-name {
  font-size: 2rem;
  margin-bottom: 2rem;
  background: linear-gradient(45deg, #ff9a9e, #fecfef);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.spread-layout {
  margin-bottom: 2rem;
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

.card-number {
  color: #aaa;
  font-size: 0.9rem;
}

.card-display {
  width: 120px;
  height: 180px;
  background: linear-gradient(145deg, #553c9a, #667eea);
  border-radius: 10px;
  border: 2px solid #764ba2;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 0.5rem;
}

.card-name {
  color: white;
  font-weight: bold;
  font-size: 1rem;
  text-align: center;
}

.card-position {
  color: #ffd700;
  font-size: 0.85rem;
  margin-top: 0.5rem;
}

.continue-btn {
  padding: 1rem 3rem;
  font-size: 1.2rem;
  background: linear-gradient(45deg, #667eea, #764ba2);
  border: none;
  border-radius: 50px;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
}

.continue-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.6);
}
</style>
