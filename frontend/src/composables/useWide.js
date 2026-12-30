import { ref, onUnmounted } from 'vue'

// 窗口够不够宽，能不能用大屏的版式。1200px 和各页样式里的一致
export function useWide() {
  const query = window.matchMedia('(min-width: 1200px)')
  const wide = ref(query.matches)
  const update = () => { wide.value = query.matches }
  query.addEventListener('change', update)
  onUnmounted(() => query.removeEventListener('change', update))
  return wide
}
