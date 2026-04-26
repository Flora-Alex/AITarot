const BASE_URL = '/api'

export const createSession = async () => {
  const response = await fetch(`${BASE_URL}/tarot/session`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    }
  })
  return await response.text()
}

export const flipCoin = async (sessionId) => {
  const response = await fetch(`${BASE_URL}/tarot/coin-flip`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ sessionId })
  })
  return await response.json()
}

export const selectCards = async (sessionId, cards) => {
  await fetch(`${BASE_URL}/tarot/cards`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ sessionId, cards })
  })
}

export const chat = async (sessionId, message) => {
  const response = await fetch(`${BASE_URL}/tarot/chat`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ sessionId, message })
  })
  return response
}

export const interpretTarot = async (sessionId) => {
  const response = await fetch(`${BASE_URL}/tarot/interpret?sessionId=${sessionId}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    }
  })
  return response
}

export const submitTarotReading = async (sessionId, { question, spread, cards }) => {
  const response = await fetch(`${BASE_URL}/tarot/submit-reading`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ sessionId, question, spread, cards })
  })
  return response
}
