import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useSessionStore = defineStore('session', () => {
  const coinResult = ref(null)
  const question = ref('')
  const selectedSpread = ref(null)
  // 二选一牌阵里用户写的两个选择，别的牌阵是空的
  const optionA = ref('')
  const optionB = ref('')
  const selectedCards = ref([])
  const messages = ref([])

  const setCoinResult = (result) => {
    coinResult.value = result
  }

  const setQuestion = (q) => {
    question.value = q
  }

  const setSelectedSpread = (spread) => {
    selectedSpread.value = spread
  }

  const setOptions = (a, b) => {
    optionA.value = a
    optionB.value = b
  }

  const setSelectedCards = (cards) => {
    selectedCards.value = cards
  }

  const clearMessages = () => {
    messages.value = []
  }

  // 从首页重新开始时，把上一次填的、选的都清掉
  const startOver = () => {
    setQuestion('')
    setSelectedSpread(null)
    setOptions('', '')
    setSelectedCards([])
    clearMessages()
  }

  return {
    coinResult,
    question,
    selectedSpread,
    optionA,
    optionB,
    selectedCards,
    messages,
    setCoinResult,
    setQuestion,
    setSelectedSpread,
    setOptions,
    setSelectedCards,
    clearMessages,
    startOver
  }
})
