import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useSessionStore = defineStore('session', () => {
  const sessionId = ref('')
  const coinResult = ref(null)
  const selectedSpread = ref(null)
  const selectedCards = ref([])
  const messages = ref([])

  const setSessionId = (id) => {
    sessionId.value = id
  }

  const setCoinResult = (result) => {
    coinResult.value = result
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
    sessionId,
    coinResult,
    selectedSpread,
    selectedCards,
    messages,
    setSessionId,
    setCoinResult,
    setSelectedSpread,
    setSelectedCards,
    addMessage,
    clearMessages
  }
})
