<template>
  <div class="spread-select">
    <h1>✨ 选择牌阵</h1>
    
    <div class="spread-container">
      <button class="nav-btn left-btn" @click="prevSpread">
        ‹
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
          <h2>{{ currentSpread.name }}</h2>
          <p class="subtitle">{{ currentSpread.subtitle }}</p>
          <div class="description">
            <p v-for="(p, i) in currentSpread.description" :key="i">{{ p }}</p>
          </div>
        </div>
      </div>
      
      <button class="nav-btn right-btn" @click="nextSpread">
        ›
      </button>
    </div>
    
    <button @click="startDraw" class="start-btn">
      开始抽牌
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
  console.log('选择的牌阵:', currentSpread.value)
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
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.spread-select h1 {
  font-size: 2.5rem;
  margin-bottom: 2rem;
  background: linear-gradient(45deg, #ff9a9e, #fecfef);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.spread-container {
  display: flex;
  align-items: center;
  gap: 2rem;
  margin-bottom: 2rem;
}

.nav-btn {
  width: 50px;
  height: 100px;
  background: linear-gradient(45deg, #667eea, #764ba2);
  border: none;
  border-radius: 10px;
  color: white;
  font-size: 2rem;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
}

.spread-card {
  background: rgba(45, 55, 72, 0.8);
  border-radius: 20px;
  padding: 2rem;
  width: 600px;
  min-height: 500px;
}

.spread-preview {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 250px;
  margin-bottom: 2rem;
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
  width: 80px;
  height: 120px;
  background: linear-gradient(145deg, #553c9a, #667eea);
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  color: white;
  font-weight: bold;
  font-size: 1.2rem;
  border: 2px solid #764ba2;
}

.spread-info {
  text-align: center;
}

.spread-info h2 {
  font-size: 2rem;
  margin-bottom: 0.5rem;
  color: #fff;
}

.spread-info .subtitle {
  color: #aaa;
  margin-bottom: 1.5rem;
  font-style: italic;
}

.description {
  color: #ccc;
  line-height: 1.8;
}

.description p {
  margin-bottom: 0.5rem;
  font-size: 0.95rem;
}

.start-btn {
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

.start-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.6);
}
</style>
