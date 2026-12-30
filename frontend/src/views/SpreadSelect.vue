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
        class="spread-card"
        :class="{ selected: spread.id === selected.id }"
      >
        <button type="button" class="spread-choice" :aria-pressed="spread.id === selected.id" @click="selected = spread">
          <span class="spread-preview"><SpreadPreview :spread="spread" /></span>
          <span class="spread-heading">
            <span class="spread-name">{{ spread.name }}</span>
            <span class="spread-count">{{ spread.cardCount }} 张</span>
          </span>
          <span class="spread-ask">适合问：{{ spread.subtitle }}</span>
          <span class="spread-description">{{ spread.description }}</span>
        </button>

        <!-- 二选一要先写清两个选择 -->
        <div v-if="spread.options && spread.id === selected.id" class="option-fields">
          <label class="option-field">
            <span class="option-label">选择 A</span>
            <input v-model="optionA" class="option-input" maxlength="30" placeholder="比如：接受外地的工作" />
          </label>
          <label class="option-field">
            <span class="option-label">选择 B</span>
            <input v-model="optionB" class="option-input" maxlength="30" placeholder="比如：留在现在的公司" />
          </label>
          <p class="option-tip">各写一句，最多 30 个字</p>
        </div>
      </div>
    </div>

    <div class="bottom">
      <p class="bottom-text" role="status">{{ ready ? `已选「${selected.name}」` : `先在「${selected.name}」里写下 A 和 B 两个选择` }}</p>
      <button type="submit" class="start-btn" :disabled="!ready">下一步 · 去抽牌</button>
    </div>
  </form>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'
import { spreads, defaultSpread } from '../data/spreads'
import BackLink from '../components/BackLink.vue'
import SpreadPreview from '../components/SpreadPreview.vue'

const router = useRouter()
const sessionStore = useSessionStore()

// 从抽牌页退回来时，还是之前选的牌阵、之前写的 A 和 B
const selected = ref(spreads.find(spread => spread.id === sessionStore.selectedSpread?.id) ?? defaultSpread)
const optionA = ref(sessionStore.optionA)
const optionB = ref(sessionStore.optionB)

const ready = computed(() => !selected.value.options || Boolean(optionA.value.trim() && optionB.value.trim()))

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
  display: flex;
  flex-direction: column;
  min-width: 0;
  border: 1px solid rgba(212, 168, 83, 0.15);
  border-radius: 14px;
  background: rgba(22, 25, 42, 0.9);
  transition: border-color 0.3s, background 0.3s;
}

.spread-card:hover { border-color: var(--gold-dim); }

.spread-card.selected {
  border-color: var(--gold);
  background: #1f2030;
  box-shadow: 0 0 25px rgba(212, 168, 83, 0.12);
}

.spread-choice {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  min-width: 0;
  padding: 1.1rem 0.8rem;
  border: none;
  border-radius: inherit;
  background: transparent;
  color: var(--text-primary);
  font-family: var(--font-body);
  text-align: left;
  cursor: pointer;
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

.selected .spread-name { color: var(--gold-light); }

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

.option-fields {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  padding: 0 0.8rem 1.1rem;
}

.option-field {
  display: flex;
  align-items: center;
  gap: 0.7rem;
}

.option-label {
  flex-shrink: 0;
  font-size: 0.9rem;
  color: var(--gold);
}

.option-input {
  flex: 1;
  min-width: 0;
  padding: 0.55rem 0.7rem;
  border: 1px solid rgba(212, 168, 83, 0.3);
  border-radius: 6px;
  background: var(--midnight);
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 1rem;
}

.option-input::placeholder { color: var(--text-muted); }

.option-input:focus {
  outline: none;
  border-color: var(--gold);
  box-shadow: 0 0 0 1px var(--gold);
}

.option-tip {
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
  background: transparent;
  border: 1px solid var(--gold-dim);
  border-radius: 0;
  color: var(--gold);
  cursor: pointer;
  transition: all 0.4s;
}

.start-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.start-btn:hover:not(:disabled) {
  border-color: var(--gold);
  background: rgba(212, 168, 83, 0.08);
  box-shadow: 0 0 25px rgba(212, 168, 83, 0.12);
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
    /* 矮窗口里牌小一点，一屏放得下 */
    --preview-card: clamp(1.875rem, calc((100vh - 540px) * 0.135), 3.2rem);
    flex: 1;
    max-height: 46rem;
    margin: 0.7rem 0;
    grid-template-columns: repeat(5, minmax(0, 1fr));
  }

  .spread-choice { padding: 1.1rem 1rem; }

  /* 都按三行的牌阵留高度，五个名字才在同一条线上 */
  .spread-preview {
    flex: none;
    height: calc((var(--preview-card) * 1.5 + 1.6875rem) * 3 + 0.6rem);
  }

  .option-fields { padding: 0 1rem 1.1rem; }

  .bottom {
    margin-left: -2rem;
    margin-right: -2rem;
  }

  .bottom-text { font-size: 1rem; }
}

/* 一列不到 250px 时，“选择 A”放到输入框上面，框里的例子才写得下 */
@media (min-width: 1200px) and (max-width: 1399px) {
  /* 三个牌位名字挨得近，两边多让一点 */
  .spread-preview { margin-left: -0.6rem; margin-right: -0.6rem; }

  .option-field {
    flex-direction: column;
    align-items: stretch;
    gap: 0.2rem;
  }
}
</style>
