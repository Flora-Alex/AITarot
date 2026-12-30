<template>
  <button type="button" class="back-link" @click="$router.push(to)">
    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
      <path d="M15 18l-6-6 6-6" />
    </svg>
    <slot />
  </button>
</template>

<script setup>
defineProps({
  to: { type: String, required: true }
})
</script>

<style scoped>
.back-link {
  display: inline-flex;
  align-items: center;
  gap: 0.2rem;
  min-height: 40px;
  padding: 0 0.6rem 0 0.2rem;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  font-family: var(--font-body);
  font-size: 0.875rem;
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.3s;
}

.back-link:hover { color: var(--gold); }
</style>
