import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useSessionStore = defineStore('session', () => {
  const coinResult = ref(null)
  const question = ref('')
  const selectedSpread = ref(null)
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

  const setSelectedCards = (cards) => {
    selectedCards.value = cards
  }

  const addMessage = (message) => {
    messages.value.push(message)
  }

  const clearMessages = () => {
    messages.value = []
  }

  return {
    coinResult,
    question,
    selectedSpread,
    selectedCards,
    messages,
    setCoinResult,
    setQuestion,
    setSelectedSpread,
    setSelectedCards,
    addMessage,
    clearMessages
  }
})
