<template>
  <!-- 二选一的两个选择 -->
  <div class="option-fields">
    <label class="option-field">
      <span class="option-label">选择 A</span>
      <input v-model="optionA" class="option-input" maxlength="30" placeholder="比如：接受外地的工作" />
    </label>
    <label class="option-field">
      <span class="option-label">选择 B</span>
      <input v-model="optionB" class="option-input" maxlength="30" placeholder="比如：留在现在的公司" />
    </label>
  </div>
</template>

<script setup>
const optionA = defineModel('a', { type: String, required: true })
const optionB = defineModel('b', { type: String, required: true })
</script>

<style scoped>
.option-fields {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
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
</style>
