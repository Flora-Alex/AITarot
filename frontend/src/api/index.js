import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

export const createSession = async () => {
  const response = await api.post('/tarot/session')
  return response.data
}

export const flipCoin = async (sessionId) => {
  const response = await api.post('/tarot/coin-flip', { sessionId })
  return response.data
}

export const selectCards = async (sessionId, cards) => {
  await api.post('/tarot/cards', { sessionId, cards })
}

export const chat = async (sessionId, message) => {
  const response = await api.post('/tarot/chat', { sessionId, message }, {
    responseType: 'stream'
  })
  return response
}

export const interpretTarot = async (sessionId) => {
  const response = await api.post('/tarot/interpret', null, {
    params: { sessionId },
    responseType: 'stream'
  })
  return response
}

export const submitTarotReading = async (sessionId, { question, spread, cards }) => {
  const response = await api.post('/tarot/submit-reading', {
    sessionId, question, spread, cards }, {
    responseType: 'stream'
  })
  return response
}

export default api
