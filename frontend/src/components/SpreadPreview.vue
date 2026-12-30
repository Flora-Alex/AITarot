<template>
  <!-- 牌阵摆法的缩小图：每个位置写着第几张和代表什么 -->
  <span class="preview" :style="{ '--cols': spread.cols, '--rows': spread.rows }">
    <span
      v-for="(position, i) in spread.positions"
      :key="i"
      class="preview-slot"
      :style="{ '--x': position.x, '--y': position.y }"
    >
      <span class="preview-card">{{ i + 1 }}</span>
      <span class="preview-name">{{ position.name }}</span>
    </span>
  </span>
</template>

<script setup>
defineProps({
  spread: { type: Object, required: true }
})
</script>

<style scoped>
/* 牌的宽度可以由外面的 --preview-card 决定 */
.preview {
  --card: var(--preview-card, 1.875rem);
  --row-h: calc(var(--card) * 1.5 + 1.6875rem);
  position: relative;
  display: block;
  width: min(100%, calc(var(--cols) * max(6.5rem, var(--card) * 1.6)));
  height: calc(var(--rows) * var(--row-h));
  margin: 0 auto;
}

.preview-slot {
  position: absolute;
  left: calc(100% / var(--cols) * var(--x));
  top: calc(var(--row-h) * var(--y));
  width: calc(100% / var(--cols));
  display: flex;
  flex-direction: column;
  align-items: center;
}

.preview-card {
  width: var(--card);
  height: calc(var(--card) * 1.5);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(212, 168, 83, 0.4);
  border-radius: 4px;
  background: linear-gradient(145deg, #252b45, #1a1f35);
  color: var(--gold);
  font-family: var(--font-display);
  font-size: max(0.9rem, var(--card) * 0.3);
}

.preview-name {
  height: 1.375rem;
  line-height: 1.375rem;
  font-size: 0.8rem;
  white-space: nowrap;
  color: var(--text-secondary);
}
</style>
