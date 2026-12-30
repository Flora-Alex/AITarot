<template>
  <div class="pack-picker">
    <button
      type="button"
      class="pack-trigger"
      :class="{ compact }"
      aria-haspopup="dialog"
      :aria-label="`换牌面，现在是${store.current.name}`"
      @click="show"
    >
      <img class="pack-trigger-back" :src="store.current.back" alt="" />
      <span class="pack-trigger-text">牌面 · {{ store.current.name }}</span>
    </button>

    <dialog ref="dialogEl" class="pack-dialog" aria-label="选择牌面" @click.self="dialogEl.close()" @close="opened = false">
      <!-- 打开以后才放图，免得没打开就先下载 -->
      <div v-if="opened" class="pack-panel">
        <h2 class="pack-heading">选一套喜欢的牌</h2>
        <p class="pack-tip">选了马上换上，下次打开还是这一套</p>

        <div class="pack-list">
          <button
            v-for="pack in store.packs"
            :key="pack.id"
            type="button"
            class="pack-option"
            :class="{ current: pack.id === store.current.id }"
            :aria-pressed="pack.id === store.current.id"
            @click="store.select(pack.id)"
          >
            <span class="pack-samples" :style="{ '--ratio': pack.ratio }">
              <img class="pack-sample" :src="pack.back" alt="" />
              <template v-for="card in sampleCards" :key="card.id">
                <img v-if="pack.faces[card.id]" class="pack-sample" :src="pack.faces[card.id]" alt="" />
                <span v-else class="pack-sample pack-sample-text" aria-hidden="true">{{ card.nameCn }}</span>
              </template>
            </span>
            <span class="pack-name">{{ pack.name }}<span v-if="pack.id === store.current.id" class="pack-current">正在用</span></span>
            <span class="pack-intro">{{ pack.intro }}</span>
            <span v-if="pack.missing" class="pack-missing">还有 {{ pack.missing }} 张没画好，先用文字代替</span>
          </button>
        </div>

        <button type="button" class="pack-done" @click="dialogEl.close()">完成</button>
      </div>
    </dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useCardPackStore } from '../store/cardPack'
import { tarotCardsList } from '../data/tarotCards'

defineProps({
  // 放在角落里：窄屏只显示牌背，不显示字
  compact: { type: Boolean, default: false }
})

const store = useCardPackStore()
const sampleCards = ['fool', 'moon', 'death'].map(id => tarotCardsList.find(card => card.id === id))

const dialogEl = ref(null)
const opened = ref(false)

function show() {
  opened.value = true
  dialogEl.value.showModal()
}
</script>

<style scoped>
.pack-trigger {
  display: inline-flex;
  align-items: center;
  gap: 0.6rem;
  padding: 0.35rem 0.9rem 0.35rem 0.5rem;
  border: 1px solid rgba(212, 168, 83, 0.25);
  border-radius: 8px;
  background: rgba(22, 25, 42, 0.8);
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 0.85rem;
  cursor: pointer;
  transition: border-color 0.3s;
}

.pack-trigger:hover { border-color: var(--gold); }

.pack-trigger-back {
  width: 22px;
  height: calc(22px * var(--ratio));
  border-radius: 2px;
}

@media (max-width: 860px) {
  .pack-trigger.compact { padding: 0.3rem 0.45rem; }
  .pack-trigger.compact .pack-trigger-text { display: none; }
}

.pack-dialog {
  margin: auto;
  width: min(760px, calc(100vw - 2rem));
  max-width: none;
  max-height: none;
  overflow: hidden;
  border: 1px solid rgba(212, 168, 83, 0.25);
  border-radius: 14px;
  background: var(--midnight);
  color: var(--text-primary);
  text-align: center;
}

.pack-dialog::backdrop { background: rgba(4, 6, 14, 0.7); }

.pack-panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  max-height: calc(100vh - 2rem);
  padding: 1.2rem 1rem 1rem;
}

.pack-heading {
  font-size: 1.2rem;
  font-weight: 600;
  letter-spacing: 0.1em;
  color: var(--gold);
}

.pack-tip {
  margin: 0.3rem 0 1rem;
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.pack-list {
  width: 100%;
  min-height: 0;
  overflow-y: auto;
  overscroll-behavior: contain;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(min(100%, 300px), 1fr));
  gap: 0.8rem;
}

.pack-option {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.25rem;
  padding: 0.6rem;
  border: 1px solid rgba(212, 168, 83, 0.12);
  border-radius: 10px;
  background: rgba(26, 31, 53, 0.6);
  color: inherit;
  font-family: var(--font-body);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.3s, background 0.3s;
}

.pack-option:hover { border-color: var(--gold-dim); }

.pack-option.current {
  border-color: var(--gold);
  background: rgba(212, 168, 83, 0.08);
}

.pack-samples {
  display: flex;
  gap: 4px;
  margin-bottom: 0.4rem;
}

.pack-sample {
  --sample-h: 96px;
  height: var(--sample-h);
  width: calc(var(--sample-h) / var(--ratio));
  border-radius: 6.5% / calc(6.5% / var(--ratio));
}

.pack-sample-text {
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(212, 168, 83, 0.35);
  background: linear-gradient(145deg, #252b45, #1a1f35);
  font-size: 0.8rem;
}

.pack-name {
  font-size: 1rem;
  font-weight: 600;
}

.pack-current {
  margin-left: 0.6rem;
  font-size: 0.8rem;
  font-weight: 400;
  color: var(--gold);
}

.pack-intro {
  font-size: 0.8rem;
  color: var(--text-secondary);
}

.pack-missing {
  font-size: 0.8rem;
  color: var(--gold-dim);
}

.pack-done {
  margin-top: 1rem;
  padding: 0.6rem 2.5rem;
  border: 1px solid var(--gold-dim);
  background: transparent;
  color: var(--gold);
  font-family: var(--font-body);
  font-size: 0.95rem;
  letter-spacing: 0.2em;
  cursor: pointer;
}

.pack-done:hover { border-color: var(--gold); }

/* 大屏：六套牌排成三列两行 */
@media (min-width: 1100px) {
  .pack-dialog { width: min(66rem, calc(100vw - 4rem)); }
  .pack-panel { padding: 1.6rem 1.4rem 1.4rem; }
  .pack-list { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .pack-sample { --sample-h: 6.5rem; }
}
</style>
