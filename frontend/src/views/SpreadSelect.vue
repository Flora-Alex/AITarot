<template>
  <form class="spread-select" @submit.prevent="startDraw">
    <!-- 星空背景 -->
    <div class="starfield">
      <div v-for="i in 15" :key="i" class="star" :class="`star-${i}`"></div>
    </div>

    <div class="top">
      <BackLink to="/question" @click="save">改问题</BackLink>
      <h1 class="page-title">选择牌阵</h1>
      <p v-if="sessionStore.question" class="asked">你的问题：{{ sessionStore.question }}</p>
    </div>

    <div class="spread-list">
      <div
        v-for="spread in spreads"
        :key="spread.id"
        class="spread-card tap-box"
      >
        <button type="button" class="spread-choice tap-target" :aria-pressed="spread.id === selected.id" @click="selected = spread">
          <span class="spread-preview" :style="{ '--grow': growOf(spread) }"><SpreadPreview :spread="spread" /></span>
          <span class="spread-heading">
            <span class="spread-name">{{ spread.name }}</span>
            <span class="spread-count">{{ spread.cardCount }} 张</span>
          </span>
          <span class="spread-ask">适合问：{{ spread.subtitle }}</span>
          <span class="spread-description">{{ spread.description }}</span>
        </button>

        <!-- 二选一要先写清两个选择。大屏上放在底下那一栏里 -->
        <div v-if="!wide && spread.options && spread.id === selected.id" ref="optionsEl" class="card-options">
          <OptionFields v-model:a="optionA" v-model:b="optionB" />
          <p class="option-tip">各写一句，最多 30 个字</p>
        </div>
      </div>
    </div>

    <div ref="bottomEl" class="bottom">
      <p class="bottom-text" role="status">{{ ready ? `已选「${selected.name}」` : `先在「${selected.name}」里写下 A 和 B 两个选择` }}</p>
      <OptionFields v-if="wide && selected.options" v-model:a="optionA" v-model:b="optionB" class="bottom-options" />
      <button type="submit" class="start-btn tap tap-main tap-ready" :disabled="!ready">下一步 · 去抽牌</button>
    </div>
  </form>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'
import { spreads, defaultSpread } from '../data/spreads'
import { useWide } from '../composables/useWide'
import BackLink from '../components/BackLink.vue'
import OptionFields from '../components/OptionFields.vue'
import SpreadPreview from '../components/SpreadPreview.vue'

const router = useRouter()
const sessionStore = useSessionStore()

// 从抽牌页退回来时，还是之前选的牌阵、之前写的 A 和 B
const selected = ref(spreads.find(spread => spread.id === sessionStore.selectedSpread?.id) ?? defaultSpread)
const optionA = ref(sessionStore.optionA)
const optionB = ref(sessionStore.optionB)

const ready = computed(() => !selected.value.options || Boolean(optionA.value.trim() && optionB.value.trim()))

// 大屏上预览里的牌画多大，是五张牌阵的几倍
const growOf = ({ rows, cols }) => rows > 1 ? 1 : cols > 1 ? 1.2 : 2.2

const wide = useWide()
const optionsEl = ref(null) // 在 v-for 里，是数组
const bottomEl = ref(null)
const calm = window.matchMedia('(prefers-reduced-motion: reduce)').matches

// 选了二选一，卡片里多出两个输入框：滚到两个都看得见，不被底下那一栏挡住
watch(selected, () => {
  const el = optionsEl.value?.[0]
  if (!el) return
  el.style.scrollMarginBottom = `${bottomEl.value.offsetHeight}px`
  el.scrollIntoView({ block: 'nearest', behavior: calm ? 'auto' : 'smooth' })
}, { flush: 'post' })

const save = () => {
  sessionStore.setSelectedSpread(selected.value)
  // 别的牌阵不带 A 和 B
  const { options } = selected.value
  sessionStore.setOptions(options ? optionA.value.trim() : '', options ? optionB.value.trim() : '')
}

const startDraw = () => {
  if (!ready.value) return
  save()
  router.push('/draw-result')
}
</script>

<style scoped>
.spread-select {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 1.5rem 1rem 0;
  position: relative;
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

.top {
  width: 100%;
  max-width: 1060px;
  position: relative;
  z-index: 1;
  text-align: center;
}

.top .back-link {
  display: flex;
}

.page-title {
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 600;
  letter-spacing: 0.15em;
  background: linear-gradient(180deg, var(--gold-light) 0%, var(--gold) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.asked {
  margin-top: 0.5rem;
  font-size: 0.9rem;
  line-height: 1.6;
  color: var(--text-secondary);
  overflow-wrap: anywhere;
}

.spread-list {
  width: 100%;
  max-width: 1060px;
  margin: 1.5rem 0;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(min(100%, 320px), 1fr));
  gap: 1rem;
  position: relative;
  z-index: 1;
}

.spread-card {
  --tap-press: 0.985;
  display: flex;
  flex-direction: column;
  min-width: 0;
  border-radius: 14px;
}

.spread-choice {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  min-width: 0;
  padding: 1.1rem 0.8rem;
  border-radius: inherit;
  text-align: left;
}

.spread-preview {
  flex: 1;
  display: flex;
  align-items: center;
  margin-bottom: 0.6rem;
}

.spread-heading {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 0.6rem;
}

.spread-name {
  font-size: 1.1rem;
  font-weight: 600;
}

.spread-count {
  flex-shrink: 0;
  font-size: 0.875rem;
  color: var(--gold);
}

.spread-ask {
  font-size: 0.9rem;
  color: var(--text-primary);
}

.spread-description {
  font-size: 0.85rem;
  line-height: 1.7;
  color: var(--text-secondary);
}

.card-options { padding: 0 0.8rem 1.1rem; }

.option-tip {
  margin-top: 0.6rem;
  font-size: 0.8rem;
  color: var(--text-muted);
}

/* 一直贴在底部，选完不用滚到最下面 */
.bottom {
  position: sticky;
  bottom: 0;
  z-index: 2;
  align-self: stretch;
  margin: auto -1rem 0;
  padding: 0.8rem 1rem;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 0.6rem 1.5rem;
  background: rgba(8, 11, 22, 0.94);
  border-top: 1px solid rgba(212, 168, 83, 0.2);
}

.bottom-text {
  font-size: 0.9rem;
  color: var(--text-secondary);
}

.start-btn {
  padding: 0.8rem 2rem;
  font-family: var(--font-display);
  font-size: 1rem;
  letter-spacing: 0.15em;
}

/* 大屏：五个牌阵排成一行，一眼看全 */
@media (min-width: 1200px) {
  .spread-select {
    padding-left: 2rem;
    padding-right: 2rem;
  }

  .top,
  .spread-list { max-width: var(--page-w); }

  .page-title { font-size: 2.4rem; }
  .asked { font-size: 1rem; }

  .spread-list {
    /* 五张牌阵里一张牌的宽度。矮窗口里小一点，一屏放得下 */
    --unit: clamp(1.875rem, calc((100vh - 540px) * 0.17), min(4rem, 4.2vw));
    margin: auto 0;
    padding: 0.7rem 0;
    grid-template-columns: repeat(5, minmax(0, 1fr));
  }

  .spread-choice { padding: 1rem 1rem 1.1rem; }

  /* 五个一样大的框，牌阵摆在正中，名字也就在同一条线上。
     高度按三行的牌阵算，只有一行的，牌画大一点 */
  .spread-preview {
    --preview-card: calc(var(--unit) * var(--grow));
    flex: none;
    height: calc((var(--unit) * 1.5 + 1.6875rem) * 3 + 1.2rem);
    margin: 0 -0.6rem 0.8rem;
    border: 1px solid rgba(212, 168, 83, 0.12);
    border-radius: 10px;
    background: radial-gradient(circle at 50% 45%, rgba(212, 168, 83, 0.07), rgba(8, 11, 22, 0.55) 75%);
  }

  .spread-name {
    font-size: 1.15rem;
    /* 只在空格和标点后面换行，不把一个词拆开 */
    word-break: keep-all;
    text-wrap: balance;
  }

  .spread-description { font-size: 0.9rem; }

  .bottom { margin: 0 -2rem; }

  .bottom-text { font-size: 1rem; }

  .bottom-options {
    flex-direction: row;
    gap: 1.2rem;
    animation: optionsIn 0.3s ease-out;
  }

  .bottom-options :deep(.option-input) {
    flex: none;
    width: 13rem;
  }
}

@media (min-width: 1200px) and (max-height: 800px) {
  .spread-list { padding: 0.4rem 0; }
  .spread-description { font-size: 0.85rem; }
}

@keyframes optionsIn {
  from { opacity: 0; transform: translateY(8px); }
}

@media (prefers-reduced-motion: reduce) {
  .bottom-options { animation: none; }
}
</style>
