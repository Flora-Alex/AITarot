<template>
  <div class="cards-select">
    <h2>🃏 请选择牌卡</h2>
    <p class="subtitle" v-if="currentSpread">
      {{ currentSpread.name }} - 请选择 {{ currentSpread.cardCount }} 张你最有感觉的牌
    </p>
    
    <div class="cards-grid">
      <div
        v-for="(card, index) in tarotCards"
        :key="index"
        class="card"
        :class="{ selected: selectedCards.includes(index) }"
        @click="toggleCard(index)"
      >
        <div class="card-inner">
          <div class="card-front">
            <span class="symbol">✨</span>
            <span class="card-number">{{ index + 1 }}</span>
          </div>
          <div class="card-back">
            <span class="card-name">{{ card.nameCn }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <button
      v-if="selectedCards.length === requiredCardCount"
      @click="confirmSelection"
      class="confirm-btn"
    >
      确认选择 → 开始对话
    </button>
    
    <p v-if="selectedCards.length > 0" class="selection-info">
      已选择 {{ selectedCards.length }}/{{ requiredCardCount }} 张
    </p>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'
import { selectCards } from '../api'

const router = useRouter()
const sessionStore = useSessionStore()
const selectedCards = ref([])

const tarotCards = ref([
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
  { id: 'justice', name: 'Justice', nameCn: '正义' }
])

const currentSpread = computed(() => sessionStore.selectedSpread)
const requiredCardCount = computed(() => currentSpread.value ? currentSpread.value.cardCount : 3)

const toggleCard = (index) => {
  const idx = selectedCards.value.indexOf(index)
  if (idx > -1) {
    selectedCards.value.splice(idx, 1)
  } else if (selectedCards.value.length < requiredCardCount.value) {
    selectedCards.value.push(index)
  }
}

const confirmSelection = async () => {
  const cards = selectedCards.value.map(idx => ({
    ...tarotCards.value[idx],
    upright: Math.random() > 0.5
  }))
  sessionStore.setSelectedCards(cards)
  await selectCards(sessionStore.sessionId, cards)
  router.push('/chat')
}
</script>

<style scoped>
.cards-select {
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
}

.cards-select h2 {
  font-size: 2rem;
  margin-bottom: 0.5rem;
}

.subtitle {
  color: #aaa;
  margin-bottom: 2rem;
}

.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.card {
  aspect-ratio: 2/3;
  perspective: 1000px;
  cursor: pointer;
}

.card-inner {
  position: relative;
  width: 100%;
  height: 100%;
  transition: transform 0.6s;
  transform-style: preserve-3d;
}

.card:hover .card-inner {
  transform: translateY(-10px);
}

.card.selected .card-inner {
  transform: rotateY(180deg);
}

.card-front,
.card-back {
  position: absolute;
  width: 100%;
  height: 100%;
  backface-visibility: hidden;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  border: 2px solid;
}

.card-front {
  background: linear-gradient(145deg, #2d3748, #1a202c);
  border-color: #4a5568;
}

.symbol {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
}

.card-number {
  font-size: 0.9rem;
  color: #888;
}

.card-back {
  background: linear-gradient(145deg, #553c9a, #667eea);
  border-color: #764ba2;
  transform: rotateY(180deg);
}

.card-name {
  font-size: 1rem;
  font-weight: bold;
  padding: 0.5rem;
}

.confirm-btn {
  display: block;
  margin: 0 auto 1rem;
  padding: 1rem 2.5rem;
  font-size: 1.1rem;
  background: linear-gradient(45deg, #667eea, #764ba2);
  border: none;
  border-radius: 25px;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
}

.confirm-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
}

.selection-info {
  color: #aaa;
  margin-top: 0.5rem;
}
</style>
