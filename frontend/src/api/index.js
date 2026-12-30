const BASE_URL = '/api'

// AI 出错时后端已经开始回复，状态码改不了，只在末尾写一句“(连接AI服务时出现问题…)”这样的说明
const AI_FAILURE = /[(（]([^()（）]*AI\s*服务[^()（）]*)[)）]\s*$/

// 请求没成功时给用户看的话：后端写了中文说明就用它的，没有就按状态码说
const explain = async (response) => {
  let text = (await response.text().catch(() => '')).trim()
  try {
    const data = JSON.parse(text)
    text = String(data.message || data.detail || '')
  } catch {
    // 不是 JSON，就当是一句话
  }
  if (/[\u4e00-\u9fff]/.test(text) && !text.startsWith('<')) return text
  return response.status < 500
    ? `这次的请求没有被接受（错误码 ${response.status}）。`
    : `解读服务暂时没有回应（错误码 ${response.status}），请过一会儿再试。`
}

// 发请求并收完回复，返回全文。除了中途取消，抛出的错误都可以直接把 message 给用户看
const post = async (path, body, signal) => {
  let response
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(body),
      signal
    })
  } catch (error) {
    if (signal.aborted) throw error
    throw new Error('连不上服务器，请检查网络后再试。')
  }
  if (!response.ok) throw new Error(await explain(response))

  let text = ''
  try {
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      // 一个汉字可能分在前后两块里，stream 会把半个字留到下一块再拼
      text += decoder.decode(value, { stream: true })
    }
    text += decoder.decode()
  } catch (error) {
    if (signal.aborted) throw error
    throw new Error('回复收到一半，连接断开了。')
  }

  const failure = text.match(AI_FAILURE)
  if (failure) throw new Error(failure[1])
  return text
}

// optionA、optionB 只有二选一的牌阵才有，没有时是 undefined，不会出现在请求里
export const chat = ({ question, spread, cards, optionA, optionB, history, message }, signal) =>
  post('/tarot/chat', { question, spread, cards, optionA, optionB, history, message }, signal)

export const submitTarotReading = ({ question, spread, cards, optionA, optionB }, signal) =>
  post('/tarot/submit-reading', { question, spread, cards, optionA, optionB }, signal)
