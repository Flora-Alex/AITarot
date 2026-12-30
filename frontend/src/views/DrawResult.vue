<template>
  <div class="draw-result" :style="packStyle">
    <!-- 星空背景 -->
    <div class="starfield">
      <div v-for="i in 20" :key="i" class="star" :class="`star-${i}`"></div>
    </div>

    <!-- 指引页面 -->
    <div v-if="currentStep === 'guide'" class="guide-container">
      <BackLink to="/spread-select" class="guide-back">换牌阵</BackLink>
      <h1 class="spread-title">{{ spread.name }}</h1>
      <p class="guide-tip">专注你的问题，保持静心，{{ positions.length > 1 ? `依次为这 ${positions.length} 个位置选牌` : '选出一张牌' }}</p>
      <dl v-if="spread.options" class="guide-options">
        <template v-for="(text, key) in optionTexts" :key="key">
          <dt>{{ key }}</dt>
          <dd>{{ text }}</dd>
        </template>
      </dl>

      <div class="guide-list">
        <div v-for="(position, i) in positions" :key="i" class="guide-item">
          <div class="guide-number">{{ i + 1 }}</div>
          <div class="guide-text">
            <span class="guide-title">{{ position.name }}</span>
            <span class="guide-hint">{{ position.hint }}</span>
          </div>
        </div>
      </div>

      <!-- 只在大屏上显示 -->
      <div class="guide-preview" :style="{ '--rows': spread.rows }" aria-hidden="true"><SpreadPreview :spread="spread" /></div>

      <div class="guide-actions">
        <CardPackPicker class="guide-pack" />

        <button @click="handleShuffle" class="action-btn">
          开始洗牌
        </button>
      </div>
    </div>

    <!-- 洗牌动画 -->
    <div v-else-if="currentStep === 'shuffle'" class="shuffle-animation">
      <div class="shuffle-container">
        <div v-for="i in 12" :key="i" class="shuffle-card"></div>
      </div>
      <h2 class="shuffle-text">命运正在交织...</h2>
    </div>

    <!-- 挑牌和结果共用一个牌阵：先扣着放进牌位，确认后原地翻开 -->
    <div v-else class="table" :class="currentStep">
      <BackLink v-if="currentStep === 'pick'" to="/spread-select" class="table-back">换牌阵</BackLink>
      <CardPackPicker class="table-pack" compact />
      <h1 v-if="currentStep === 'result'" class="spread-name">{{ spread.name }}</h1>
      <div v-else ref="statusEl" class="pick-status" role="status">
        <p class="pick-count">已选 {{ pickedCount }}/{{ positions.length }}<template v-if="nextSlot >= 0">，还差 {{ positions.length - pickedCount }} 张</template></p>
        <p class="pick-next">
          <template v-if="nextSlot >= 0">{{ positions.length > 1 ? '下一张' : '这张牌' }}代表「{{ positions[nextSlot].name }}」</template>
          <template v-else>想换的话，点已选的牌放回去</template>
        </p>
      </div>

      <div ref="boardEl" class="board" :style="{ '--cols': spread.cols, '--rows': spread.rows }">
        <div
          v-for="(position, slot) in positions"
          :key="slot"
          class="slot"
          :class="{ next: slot === nextSlot }"
          :style="{ '--x': position.x, '--y': position.y, '--order': slot }"
        >
          <div class="slot-frame">
            <span v-if="picked[slot] === null" class="slot-number">{{ slot + 1 }}</span>
            <div v-else class="slot-card" :class="{ flying: flying.has(picked[slot]) }">
              <div class="card-face card-back"></div>
              <div v-if="currentStep === 'result'" class="card-face card-front">
                <span class="card-name">{{ cardsResult[slot].nameCn }}</span>
                <span class="card-position" :class="{ reversed: !cardsResult[slot].upright }">{{ cardsResult[slot].upright ? '正位' : '逆位' }}</span>
                <!-- 牌面图盖在文字上面；没有图或加载失败时，露出来的就是文字牌面 -->
                <img
                  v-if="faceOf(cardsResult[slot])"
                  :key="faceOf(cardsResult[slot])"
                  class="card-image"
                  :class="{ reversed: !cardsResult[slot].upright }"
                  :src="faceOf(cardsResult[slot])"
                  alt=""
                  @error="failedFaces.add(faceOf(cardsResult[slot]))"
                />
              </div>
            </div>
            <button
              v-if="currentStep === 'pick' && picked[slot] !== null"
              type="button"
              class="slot-undo"
              :aria-label="`把「${position.name}」这张放回去`"
              @click="putBack(slot)"
            ><span class="slot-undo-mark">×</span></button>
          </div>
          <div class="slot-label">{{ position.name }}</div>
          <div
            v-if="currentStep === 'result' && faceOf(cardsResult[slot])"
            class="slot-caption"
            :class="{ reversed: !cardsResult[slot].upright }"
            aria-hidden="true"
          >{{ captionOf(cardsResult[slot]) }}</div>
        </div>

        <!-- 二选一：用户写的两个选择，放在牌阵空着的两角 -->
        <div
          v-for="(place, key) in spread.options"
          :key="key"
          class="option-note"
          :style="{ '--x': place.x, '--y': place.y }"
          :title="optionTexts[key]"
        ><span class="option-key">{{ key }}</span>{{ optionTexts[key] }}</div>
      </div>

      <CardDeck
        v-if="currentStep === 'pick'"
        ref="deckRef"
        :total="deck.length"
        :away="away"
        :ratio="pack.ratio"
        :dim="nextSlot < 0"
        @pick="pickCard"
      />

      <button v-if="currentStep === 'pick'" @click="reveal" class="action-btn" :disabled="nextSlot >= 0 || flying.size > 0">
        {{ positions.length > 1 ? `揭开这 ${positions.length} 张牌` : '揭开这张牌' }}
      </button>
      <button v-else @click="goToChat" class="action-btn">
        开始解读
      </button>
    </div>

    <!-- 正在飞的牌 -->
    <div ref="flightLayer" class="flight-layer"></div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'
import { useCardPackStore } from '../store/cardPack'
import { defaultSpread } from '../data/spreads'
import { tarotCardsList } from '../data/tarotCards'
import BackLink from '../components/BackLink.vue'
import CardDeck from '../components/CardDeck.vue'
import CardPackPicker from '../components/CardPackPicker.vue'
import SpreadPreview from '../components/SpreadPreview.vue'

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
const spread = sessionStore.selectedSpread ?? defaultSpread
const { positions } = spread
const optionTexts = { A: sessionStore.optionA, B: sessionStore.optionB }

// 牌背和牌的高宽比跟着选中的牌包走，样式里到处用
const cardPackStore = useCardPackStore()
const pack = computed(() => cardPackStore.current)
const packStyle = computed(() => ({
  '--back': `url(${JSON.stringify(pack.value.back)})`,
  '--ratio': pack.value.ratio
}))
const failedFaces = reactive(new Set()) // 加载失败的牌面图

const faceOf = (card) => {
  const url = pack.value.faces[card.id]
  return failedFaces.has(url) ? undefined : url
}

// 写在牌面图旁边的字。图里带牌名的不重复写；逆位时图里的牌名倒过来了，还是要写
const captionOf = (card) => {
  if (!card.upright) return `${card.nameCn} · 逆位`
  return pack.value.titled ? '正位' : `${card.nameCn} · 正位`
}

const deck = ref([]) // 洗好的牌，顺序和正逆位在挑之前就定了
const picked = ref(positions.map(() => null)) // 每个牌位放了 deck 里的第几张
const flying = reactive(new Set()) // 正在飞的是 deck 里的第几张
const cardsResult = ref([])

const nextSlot = computed(() => picked.value.indexOf(null))
const pickedCount = computed(() => picked.value.filter(i => i !== null).length)
const away = computed(() => new Set([...picked.value.filter(i => i !== null), ...flying]))

const statusEl = ref(null)
const boardEl = ref(null)
const deckRef = ref(null)
const flightLayer = ref(null)

const calm = window.matchMedia('(prefers-reduced-motion: reduce)').matches

async function handleShuffle() {
  currentStep.value = 'shuffle'
  await new Promise(resolve => setTimeout(resolve, 2000))

  deck.value = shuffleCards(tarotCardsList).map(card => ({
    ...card,
    upright: Math.random() > 0.5
  }))
  currentStep.value = 'pick'
}

const slotRect = (slot) => boardEl.value.children[slot].querySelector('.slot-frame').getBoundingClientRect()

function pickCard(index, from) {
  const slot = nextSlot.value
  if (slot < 0) {
    // 已经挑够了，晃一下上面的提示
    statusEl.value.animate(
      { transform: ['none', 'translateX(-6px)', 'translateX(6px)', 'translateX(-3px)', 'none'] },
      { duration: calm ? 0 : 320 }
    )
    return
  }
  picked.value[slot] = index
  fly(index, from, slotRect(slot))
}

function putBack(slot) {
  const index = picked.value[slot]
  picked.value[slot] = null
  fly(index, slotRect(slot), deckRef.value.landingRect(index))
}

const flights = new Map()

// 让一张牌背从 from 飞到 to，飞的时候两头都不显示这张牌
function fly(index, from, to) {
  if (calm) return
  // 还没飞到又被叫回去，就从现在的位置折返
  const previous = flights.get(index)
  if (previous) {
    from = previous.getBoundingClientRect()
    previous.remove()
  }
  const el = document.createElement('div')
  el.className = 'flying-card'
  Object.assign(el.style, {
    left: `${to.left}px`,
    top: `${to.top}px`,
    width: `${to.width}px`,
    height: `${to.height}px`
  })
  flightLayer.value.append(el)
  flights.set(index, el)
  flying.add(index)

  const start = `translate(${from.left - to.left}px, ${from.top - to.top}px) scale(${from.width / to.width})`
  el.animate({ transform: [start, 'none'] }, { duration: 520, easing: 'cubic-bezier(0.3, 0.7, 0.2, 1)' }).onfinish = () => {
    if (flights.get(index) !== el) return
    el.remove()
    flights.delete(index)
    flying.delete(index)
  }
}

async function reveal() {
  const final = picked.value.map(index => deck.value[index])
  cardsResult.value = final
  sessionStore.setSelectedCards(final)
  // 换了一组牌，上一组的对话就作废，解读页会重新请求
  sessionStore.clearMessages()

  const before = boardEl.value.getBoundingClientRect()
  currentStep.value = 'result'
  await nextTick()
  if (calm) return
  // 牌阵从挑牌时的大小和位置，平滑地变成结果的大小和位置
  const after = boardEl.value.getBoundingClientRect()
  const dx = before.left + before.width / 2 - (after.left + after.width / 2)
  boardEl.value.animate(
    { transform: [`translate(${dx}px, ${before.top - after.top}px) scale(${before.width / after.width})`, 'none'] },
    { duration: 600, easing: 'cubic-bezier(0.3, 0.7, 0.2, 1)' }
  )
}

function goToChat() {
  router.push('/chat')
}
</script>

<style scoped>
.draw-result {
  --card-w: clamp(96px / var(--ratio), min(7.5vw, 17.25vh / var(--ratio)), 104px);
  --card-radius: 6.5% / calc(6.5% / var(--ratio));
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

.action-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.action-btn:hover:not(:disabled) {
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
  /* 只在空格和标点后面换行，不把一个词拆开 */
  word-break: keep-all;
  text-wrap: balance;
  margin-bottom: 0.8rem;
  color: var(--gold);
}

.guide-back { display: flex; }

.guide-options {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 0.4rem 0.8rem;
  width: fit-content;
  max-width: 100%;
  margin: -1rem auto 1.5rem;
  font-size: 0.95rem;
  text-align: left;
  overflow-wrap: anywhere;
}

.guide-options dt {
  color: var(--gold);
  font-weight: 600;
}

.guide-tip {
  color: var(--text-secondary);
  font-size: 0.9rem;
  margin-bottom: 2rem;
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

.guide-preview { display: none; }

.guide-pack { margin-bottom: 2rem; }

.table-pack {
  position: absolute;
  top: 0;
  right: 0;
  z-index: 2;
}

.pick .table-pack { right: 1rem; }

.table-back {
  position: absolute;
  top: 0;
  left: 0.5rem;
  z-index: 2;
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
  max-width: 100%;
  height: 300px;
  margin-bottom: 2rem;
  display: flex;
  justify-content: center;
  align-items: center;
}

.shuffle-card {
  position: absolute;
  width: 65px;
  height: calc(65px * var(--ratio));
  background: var(--back) center / 100% 100%;
  border-radius: var(--card-radius);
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

/* 挑牌和结果 */
.table {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  z-index: 1;
}

.table.pick {
  gap: 12px;
  /* 这一排牌要占满整个宽度，抵掉页面的内边距 */
  width: calc(100% + 4rem);
  margin: -1rem -2rem;
}

.pick-status {
  text-align: center;
}

.pick-count {
  font-size: 1.2rem;
  font-weight: 600;
  letter-spacing: 0.08em;
  color: var(--gold);
}

.pick-next {
  margin-top: 0.2rem;
  font-size: 0.9rem;
  color: var(--text-secondary);
}

.spread-name {
  /* 两边让出右上角换牌面的按钮 */
  padding: 0 2.8rem;
  text-align: center;
  font-family: var(--font-display);
  font-size: 1.8rem;
  font-weight: 600;
  letter-spacing: 0.1em;
  word-break: keep-all;
  text-wrap: balance;
  margin-bottom: 2rem;
  background: linear-gradient(180deg, var(--gold-light) 0%, var(--gold) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

@media (max-width: 480px) {
  .spread-title { font-size: 1.6rem; }
  .spread-name { font-size: 1.35rem; }
}

/* 牌阵：每个牌位按自己的 --x、--y 摆，大小按列数、行数和窗口算 */
.board {
  --max-cell-w: calc((100vw - 2rem) / var(--cols));
  --slot-h: calc(var(--slot-w) * var(--ratio));
  --cell-w: min(var(--max-cell-w), max(var(--slot-w) + 1rem, 92px));
  --cell-h: calc(var(--slot-h) + 1.75rem);
  position: relative;
  flex-shrink: 0;
  width: calc(var(--cell-w) * var(--cols));
  height: calc(var(--cell-h) * var(--rows));
  transform-origin: 50% 0;
}

/* 挑牌时还要给下面那一排留地方：放大 1.6 倍的牌高，加上文字、按钮和间距 */
.pick .board {
  --slot-w: min(
    92px,
    var(--max-cell-w) - 12px,
    max(60px, (100vh - var(--card-w) * 1.6 * var(--ratio) - 220px) / var(--rows) - 28px) / var(--ratio)
  );
}

.result .board {
  --cell-h: calc(var(--slot-h) + 3.125rem);
  --slot-w: min(
    190px,
    var(--max-cell-w) - 12px,
    max(115px, ((100vh - 230px) / var(--rows) - 50px) / var(--ratio))
  );
  margin-bottom: 2rem;
}

.slot {
  position: absolute;
  left: calc(var(--cell-w) * var(--x));
  top: calc(var(--cell-h) * var(--y));
  width: var(--cell-w);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.slot-frame {
  position: relative;
  width: var(--slot-w);
  height: var(--slot-h);
  border-radius: var(--card-radius);
  box-shadow: inset 0 0 0 1px rgba(212, 168, 83, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  perspective: 800px;
  transition: box-shadow 0.4s;
}

.slot.next .slot-frame {
  box-shadow: inset 0 0 0 1px var(--gold), 0 0 18px rgba(212, 168, 83, 0.25);
}

.slot-number {
  font-family: var(--font-display);
  font-size: 1.1rem;
  color: var(--gold-dim);
}

.slot.next .slot-number { color: var(--gold-light); }

.slot-label {
  height: 1.375rem;
  line-height: 1.375rem;
  font-size: 0.8rem;
  white-space: nowrap;
  color: var(--text-secondary);
}

.option-note {
  position: absolute;
  left: calc(var(--cell-w) * var(--x));
  top: calc(var(--cell-h) * var(--y));
  width: var(--cell-w);
  max-height: 5.4em;
  overflow: hidden;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 4;
  font-size: 0.8rem;
  line-height: 1.35;
  color: var(--text-secondary);
  overflow-wrap: anywhere;
}

.option-key {
  margin-right: 0.35em;
  color: var(--gold);
  font-weight: 600;
}

.slot.next .slot-label { color: var(--gold-light); }

.slot-caption {
  height: 1.375rem;
  line-height: 1.375rem;
  font-size: 0.8rem;
  white-space: nowrap;
  color: var(--gold);
  /* 等这张牌翻过来再出现 */
  animation: captionIn 0.4s ease calc(1.3s + var(--order) * 0.35s) both;
}

.slot-caption.reversed { color: #a98bfa; }

@keyframes captionIn {
  from { opacity: 0; }
}

.slot-undo {
  position: absolute;
  inset: 0;
  border: none;
  border-radius: inherit;
  background: transparent;
  cursor: pointer;
  -webkit-tap-highlight-color: transparent;
}

.slot-undo:hover,
.slot-undo:focus-visible {
  outline: none;
  box-shadow: 0 0 0 2px var(--gold-light);
}

.slot-undo-mark {
  position: absolute;
  top: -7px;
  right: -7px;
  width: 20px;
  height: 20px;
  line-height: 18px;
  border-radius: 50%;
  border: 1px solid var(--gold-dim);
  background: var(--midnight);
  color: var(--gold-light);
  font-size: 0.85rem;
}

.slot-card {
  position: absolute;
  inset: 0;
  transform-style: preserve-3d;
}

.slot-card.flying { visibility: hidden; }

/* 按牌位的顺序一张一张翻开 */
.result .slot-card {
  animation: flipOver 0.8s cubic-bezier(0.4, 0, 0.2, 1) calc(0.7s + var(--order) * 0.35s) both;
}

@keyframes flipOver {
  from { transform: rotateY(0deg); }
  to { transform: rotateY(180deg); }
}

.card-face {
  position: absolute;
  inset: 0;
  -webkit-backface-visibility: hidden;
  backface-visibility: hidden;
}

.card-back,
.flight-layer :deep(.flying-card) {
  border-radius: var(--card-radius);
  background: var(--back) center / 100% 100%;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.4);
}

.card-front {
  transform: rotateY(180deg);
  background: linear-gradient(145deg, #252b45, #1a1f35);
  border: 1px solid rgba(212, 168, 83, 0.35);
  border-radius: var(--card-radius);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 0.5rem;
}

.card-image {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.card-image.reversed { transform: rotate(180deg); }

.flight-layer {
  position: fixed;
  inset: 0;
  z-index: 10;
  pointer-events: none;
}

.flight-layer :deep(.flying-card) {
  position: absolute;
  transform-origin: 0 0;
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
  font-size: 0.8rem;
  margin-top: 0.5rem;
  letter-spacing: 0.15em;
  color: var(--gold);
}

.card-position.reversed {
  color: #a98bfa;
}

/* 大屏 */
@media (min-width: 1100px) {
  .draw-result {
    --card-w: clamp(96px / var(--ratio), min(7.5vw, 17.25vh / var(--ratio)), 8rem);
    /* 内容区到窗口边上的距离 */
    --side: max(2rem, calc((100vw - var(--page-w)) / 2));
  }

  /* 指引：左边是标题、牌阵的样子和按钮，右边是每个牌位 */
  .guide-container {
    max-width: var(--page-w);
    display: grid;
    grid-template-columns: minmax(0, 1.1fr) minmax(0, 1fr);
    grid-template-rows: auto auto auto auto 1fr auto;
    grid-template-areas:
      'back back'
      'title list'
      'tip list'
      'options list'
      'preview list'
      'actions list';
    column-gap: 4rem;
  }

  .guide-back {
    grid-area: back;
    justify-self: start;
  }

  .spread-title {
    grid-area: title;
    font-size: 2.4rem;
  }

  .guide-tip {
    grid-area: tip;
    margin-bottom: 1.2rem;
    font-size: 1rem;
  }

  .guide-options {
    grid-area: options;
    margin: 0 auto 1.2rem;
  }

  .guide-preview {
    /* 三行的牌阵每张 3.6rem，一行的最大到 8rem */
    --preview-card: min(8rem, calc(10.8rem / var(--rows)));
    grid-area: preview;
    align-self: center;
    display: block;
  }

  .guide-actions {
    grid-area: actions;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 1.5rem;
    margin-top: 1.5rem;
  }

  .guide-pack { margin-bottom: 0; }

  .guide-list {
    grid-area: list;
    align-self: center;
    margin-bottom: 0;
  }

  .guide-number {
    width: 3rem;
    height: 3rem;
  }

  .guide-title { font-size: 1.15rem; }
  .guide-hint { font-size: 0.95rem; }

  .shuffle-container {
    scale: 1.7;
    margin: 7rem 0 9rem;
  }

  .shuffle-text { font-size: 1.6rem; }

  /* 挑牌和结果：牌阵在中间，文字在它左边，按钮在它右边，省下的高度都给牌 */
  .table {
    display: grid;
    grid-template-columns: minmax(0, 1fr) auto minmax(0, 1fr);
    column-gap: 3rem;
    align-items: center;
    /* 抵掉页面的内边距，占满整个窗口宽 */
    width: calc(100% + 4rem);
    margin: 0 -2rem;
    min-height: calc(100vh - 4rem);
  }

  .table.pick {
    min-height: calc(100vh - 2rem);
    grid-template-rows: 1fr auto;
    row-gap: 12px;
    column-gap: 3rem;
  }

  .pick-status,
  .spread-name {
    grid-area: 1 / 1;
    justify-self: end;
    text-align: right;
  }

  .board { grid-area: 1 / 2; }

  .table .action-btn {
    grid-area: 1 / 3;
    justify-self: start;
    padding: 1.1rem 2rem;
    font-size: 1.1rem;
    white-space: nowrap;
  }

  .table .deck { grid-area: 2 / 1 / auto / -1; }

  .pick-count { font-size: 1.4rem; }

  .pick-next {
    margin-top: 0.4rem;
    font-size: 1.1rem;
  }

  .spread-name {
    margin-bottom: 0;
    padding: 0;
    font-size: 2rem;
  }

  .table-pack,
  .pick .table-pack { right: var(--side); }
  .table-back { left: var(--side); }

  /* 左右两边各留 20rem 给文字和按钮 */
  .board {
    --max-cell-w: calc((min(100vw, 96rem) - 40rem) / var(--cols));
    --cell-w: min(var(--max-cell-w), var(--slot-w) + 4rem);
  }

  .pick .board {
    --slot-w: min(
      12rem,
      var(--max-cell-w) - 1rem,
      ((100vh - var(--card-w) * 1.6 * var(--ratio) - 48px - 3rem) / var(--rows) - 1.75rem) / var(--ratio)
    );
  }

  .result .board {
    --slot-w: min(18rem, var(--max-cell-w) - 1rem, ((100vh - 5rem) / var(--rows) - 3.125rem) / var(--ratio));
    margin-bottom: 0;
  }

  .slot-label,
  .slot-caption { font-size: 0.9rem; }
}

/* 系统设了“减少动态效果” */
@media (prefers-reduced-motion: reduce) {
  .shuffle-card,
  .result .slot-card,
  .slot-caption {
    animation-duration: 0.01s !important;
    animation-delay: 0s !important;
    animation-iteration-count: 1 !important;
  }
}
</style>
