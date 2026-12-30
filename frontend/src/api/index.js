const BASE_URL = '/api'

export const chat = async ({ question, spread, cards, history, message }) => {
  const response = await fetch(`${BASE_URL}/tarot/chat`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ question, spread, cards, history, message })
  })
  return response
}

export const submitTarotReading = async ({ question, spread, cards }) => {
  const response = await fetch(`${BASE_URL}/tarot/submit-reading`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ question, spread, cards })
  })
  return response
}
