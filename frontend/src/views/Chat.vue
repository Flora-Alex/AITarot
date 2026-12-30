<template>
  <div class="chat" :class="{ wide }">
    <!-- 星空背景 -->
    <div class="starfield">
      <div v-for="i in 40" :key="i" class="star" :class="`star-${i}`"></div>
    </div>

    <!-- 顶部标题栏 -->
    <header class="chat-header">
      <button type="button" class="restart-btn" @click="restart">
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
          <path d="M19 12H5M12 19l-7-7 7-7"/>
        </svg>
        重新占卜
      </button>
      <div class="header-content">
        <div class="header-ornament"></div>
        <h1 class="header-title">Flora</h1>
        <p class="header-subtitle">塔罗心灵导师</p>
        <div class="header-ornament"></div>
      </div>
    </header>

    <!-- 消息区域。出字时点一下就直接看全文 -->
    <div ref="scroller" class="chat-messages" tabindex="0" aria-label="解读和追问" @scroll="onScroll" @click="stopReveal">
      <!-- 这次占卜的问题和牌。大屏上固定在左边，牌按牌阵的形状摆开；
           窄屏上一直贴在顶上，往下滚时只留一行。它浮在消息上面，收起展开时正文不会跳 -->
      <div class="context-dock">
        <section
          ref="contextEl"
          class="context"
          :class="{ slim: !wide && scrolled && !expanded, large: !wide && !hasReading }"
          aria-label="这次占卜的问题和牌"
        >
          <div v-if="wide" class="context-question">
            <span class="context-label">所问</span>
            <span class="context-text full">{{ sessionStore.question }}</span>
          </div>
          <button v-else type="button" class="context-question" :aria-expanded="expanded" @click="toggleContext">
            <span class="context-label">所问</span>
            <span class="context-text" :class="{ full: expanded }">{{ sessionStore.question }}</span>
            <span class="context-brief" aria-hidden="true">{{ cardsBrief }}</span>
            <svg class="context-arrow" viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
              <path d="M6 9l6 6 6-6"/>
            </svg>
          </button>
          <div class="context-detail">
            <p v-for="(text, name) in options" :key="name" class="context-option">{{ name === 'optionA' ? 'A' : 'B' }}：{{ text }}</p>
            <p class="context-spread">{{ spreadTitle }}</p>
            <div class="context-board" :class="{ 'one-row': rows === 1 }">
              <ul class="context-cards" :style="{ '--count': cards.length, '--cols': cols, '--rows': rows, '--ratio': cardPackStore.current.ratio }">
                <li v-for="card in cards" :key="card.id" class="context-card" :style="{ '--x': card.x, '--y': card.y }">
                  <img
                    v-if="card.face"
                    class="context-face"
                    :class="{ reversed: !card.upright }"
                    :src="card.face"
                    alt=""
                    @error="failedFaces.add(card.face)"
                  />
                  <span class="context-card-text">
                    <span class="context-position">{{ card.position }}</span>
                    <span class="context-name">{{ card.nameCn }} <span class="context-way" :class="{ reversed: !card.upright }">{{ card.upright ? '正位' : '逆位' }}</span></span>
                  </span>
                </li>
              </ul>
            </div>
          </div>
        </section>
      </div>

      <div class="message-list" :class="{ blank: !hasReading }" :style="wide ? null : { paddingTop: `${contextHeight}px` }">
        <div ref="logEl" role="log" aria-label="对话" :aria-busy="Boolean(reveal)">
          <div
            v-for="(item, idx) in shownMessages"
            :key="idx"
            class="message"
            :class="[item.msg.role, item.msg.sectionType ? `section-${item.msg.sectionType}` : '', { typing: item.rest }]"
          >
            <div class="message-body">
              <div v-if="item.msg.role === 'assistant'" class="section-header">
                <svg class="section-icon" viewBox="0 0 24 24" width="20" height="20" aria-hidden="true">
                  <path :d="icons[item.msg.sectionType] ?? icons.flora"/>
                </svg>
                <h2 class="section-title">{{ item.msg.sectionTitle ?? 'Flora' }}</h2>
              </div>
              <!-- 还没显示到的字先透明地占着位置，气泡不会边出字边变高 -->
              <div class="message-content">{{ item.text }}<span v-if="item.rest" class="message-rest">{{ item.rest }}</span></div>
            </div>
          </div>
        </div>

        <!-- 等回复 -->
        <div class="waiting" :class="{ active: isLoading }">
          <!-- 大屏上等首次解读时，右边整块显示星盘和提示 -->
          <svg v-if="wide && !hasReading" class="waiting-wheel" viewBox="0 0 200 200" aria-hidden="true">
            <circle cx="100" cy="100" r="96" />
            <circle cx="100" cy="100" r="82" />
            <path v-for="i in 12" :key="i" d="M100 4v14" :transform="`rotate(${i * 30} 100 100)`" />
            <path v-for="i in 4" :key="`star-${i}`" d="M100 26L108 92L100 100L92 92Z" :transform="`rotate(${i * 90} 100 100)`" />
            <path v-for="i in 4" :key="`ray-${i}`" d="M100 48L105 95L100 100L95 95Z" :transform="`rotate(${i * 90 + 45} 100 100)`" />
          </svg>
          <div class="oracle-orb"></div>
          <div>
            <p role="status">{{ waitingText }}</p>
            <p v-if="waited > 10" class="waiting-time">已经等了 {{ waited }} 秒</p>
          </div>
        </div>

        <!-- 没成功 -->
        <div v-if="failure" class="failure" role="alert">
          <p class="failure-title">{{ hasReading ? '这句追问还没有回答' : '这次没有解读出来' }}</p>
          <p class="failure-text">{{ failure }}</p>
          <p class="failure-hint">{{ hasReading ? '可以再试一次，也可以在下面换个问法。' : '抽到的牌都还在，不用重新抽。' }}</p>
          <button type="button" class="retry-btn" @click="request(); scroller.focus()">再试一次</button>
        </div>

        <!-- 首次解读出来以后，还没追问过时给几句现成的 -->
        <div v-if="showSuggestions" class="suggestions">
          <p class="suggestions-title">可以这样追问</p>
          <button v-for="text in suggestions" :key="text" type="button" class="suggestion" @click="fillSuggestion(text)">{{ text }}</button>
        </div>

        <div ref="tailEl" :style="{ height: `${tailSpace}px` }"></div>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="chat-input">
      <button v-if="reveal" type="button" class="skip-btn" @click="stopReveal(); scroller.focus()">直接看全文</button>
      <div class="input-wrapper">
        <textarea
          ref="inputEl"
          v-model="inputMessage"
          rows="1"
          enterkeyhint="send"
          aria-label="追问 Flora"
          :placeholder="hasReading ? '继续追问 Flora…' : '解读出来后可以追问'"
          @keydown.enter="onEnter"
        ></textarea>
        <button
          type="button"
          class="send-btn"
          aria-label="发送"
          @click="sendMessage"
          :disabled="!canSend"
        >
          <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor" aria-hidden="true">
            <path d="M2.01 21L23 12 2.01 3 2 10l15 2-15 2z"/>
          </svg>
        </button>
      </div>
    </div>

    <dialog ref="restartDialog" class="restart-dialog" aria-labelledby="restart-title">
      <h2 id="restart-title" class="restart-title">要重新占卜吗？</h2>
      <p class="restart-text">重新开始以后，这次的牌、解读和追问都不会保留。</p>
      <div class="restart-actions">
        <button type="button" class="dialog-btn primary" autofocus @click="restartDialog.close()">继续看解读</button>
        <button type="button" class="dialog-btn" @click="router.push('/')">重新占卜</button>
      </div>
    </dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'
import { useCardPackStore } from '../store/cardPack'
import { chat, submitTarotReading } from '../api'

const router = useRouter()
const sessionStore = useSessionStore()
const cardPackStore = useCardPackStore()
const calm = window.matchMedia('(prefers-reduced-motion: reduce)').matches

const hasReading = computed(() => sessionStore.messages.length > 0)

// 窗口够宽时分左右两栏，样式都写在 .wide 下面
const wideQuery = window.matchMedia('(min-width: 1200px)')
const wide = ref(wideQuery.matches)
const updateWide = () => {
  wide.value = wideQuery.matches
  // 变窄以后，顶上那块先按没滚过算，好重新量它的高度
  scrolled.value = false
}

/* ===== 问题和牌 ===== */

const { name: spreadTitle, positions, cols, rows } = sessionStore.selectedSpread
const failedFaces = reactive(new Set()) // 加载失败的牌面图

const cards = computed(() => sessionStore.selectedCards.map((card, i) => {
  const face = cardPackStore.current.faces[card.id]
  const { name, x, y } = positions[i]
  return { ...card, position: name, x, y, face: failedFaces.has(face) ? undefined : face }
}))
const cardsBrief = computed(() => cards.value.map(card => card.nameCn + (card.upright ? '正' : '逆')).join(' · '))

// 二选一的两个选择；别的牌阵没有，是空的
const options = computed(() => {
  const { optionA, optionB } = sessionStore
  return optionA && optionB ? { optionA, optionB } : {}
})

const scroller = ref(null)
const contextEl = ref(null)
const contextHeight = ref(0)
const scrolled = ref(false)
const expanded = ref(!hasReading.value) // 等首次解读时，问题直接显示全文
let expandedAt = 0

const toggleContext = () => {
  expanded.value = !expanded.value
  expandedAt = scroller.value.scrollTop
}

const onScroll = () => {
  const top = scroller.value.scrollTop
  if (!scrolled.value && top > 40) {
    scrolled.value = true
    expanded.value = false
  } else if (top < 8) {
    scrolled.value = false
  } else if (scrolled.value && Math.abs(top - expandedAt) > 24) {
    expanded.value = false
  }
}

// 正文上面留出它没收起时的高度；收起以后不跟着变
const contextObserver = new ResizeObserver(() => {
  if (!wide.value && !scrolled.value) contextHeight.value = contextEl.value.offsetHeight
})

/* ===== 解读和追问 ===== */

const sectionTypes = {
  开场白: 'opening',
  牌面解读: 'reading',
  整体分析: 'analysis',
  指引与建议: 'guidance',
  结束语: 'closing'
}
const sectionTitles = new RegExp(`【(${Object.keys(sectionTypes).join('|')})】`)

// 清理 markdown 符号和 emoji
const cleanText = (text) => text
  .replace(/\*/g, '')
  .replace(/^#{1,6}\s*/gm, '')
  .replace(/^[-—]{3,}\s*$/gm, '')
  .replace(/[\u{1F300}-\u{1F9FF}\u{2600}-\u{26FF}\u{2700}-\u{27BF}\u{FE00}-\u{FE0F}\u{1F000}-\u{1F02F}\u{1F0A0}-\u{1F0FF}\u{200D}\u{20E3}]/gu, '')
  .replace(/\n{3,}/g, '\n\n')
  .trim()

// 首次解读按约定的五个标题分段，别的方括号都是普通文字
const parseReading = (text) => {
  const [opening, ...parts] = text.split(sectionTitles)
  const messages = [{ role: 'assistant', content: opening.trim() }]
  for (let i = 0; i < parts.length; i += 2) {
    messages.push({
      role: 'assistant',
      content: parts[i + 1].trim(),
      sectionTitle: parts[i],
      sectionType: sectionTypes[parts[i]]
    })
  }
  return messages
}

const isLoading = ref(false)
const waited = ref(0) // 已经等了几秒
const failure = ref('')
let controller = null
let waitTimer = null

const waitingText = computed(() => {
  if (!isLoading.value) return ''
  if (hasReading.value) return '正在回答你的追问'
  const count = cards.value.length
  return `Flora 正在解读${count > 1 ? `这 ${count} 张牌` : '这张牌'}，写完会一起给你看`
})

const startWaiting = () => {
  const start = Date.now()
  isLoading.value = true
  waited.value = 0
  waitTimer = setInterval(() => { waited.value = Math.floor((Date.now() - start) / 1000) }, 1000)
}

const stopWaiting = () => {
  isLoading.value = false
  waited.value = 0
  clearInterval(waitTimer)
}

// 还没有解读时要首次解读；有了以后，最后一条就是等着回答的追问。失败后重试也走这里
const request = async () => {
  const messages = sessionStore.messages
  const pending = messages.at(-1)
  const reading = {
    question: sessionStore.question,
    spread: sessionStore.selectedSpread,
    cards: sessionStore.selectedCards,
    ...options.value
  }
  controller = new AbortController()
  const { signal } = controller
  failure.value = ''
  startWaiting()
  if (pending) pinQuestion()

  let text
  try {
    if (pending) {
      // 之前的聊天记录（不含这次的新消息），段落标题拼回正文
      const history = messages.slice(0, -1).map(msg => ({
        role: msg.role,
        content: msg.sectionTitle ? `【${msg.sectionTitle}】${msg.content}` : msg.content
      }))
      text = await chat({ ...reading, history, message: pending.content }, signal)
    } else {
      text = await submitTarotReading(reading, signal)
    }
  } catch (error) {
    // 离开这一页时取消的，不算失败
    if (signal.aborted) return
    failure.value = error.message
    if (!pending) followBottom()
    return
  } finally {
    stopWaiting()
    if (pending) fitTail()
  }
  // 已经离开了：可能重新抽了牌，迟到的回复不能混进去
  if (signal.aborted) return

  const cleaned = cleanText(text)
  const replies = (pending ? [{ role: 'assistant', content: cleaned }] : parseReading(cleaned)).filter(msg => msg.content)
  if (!replies.length) {
    failure.value = '这次没有收到任何内容。'
    return
  }
  // 先把全文存好，动效只管显示，中途离开也不会少字
  const from = messages.length
  messages.push(...replies)
  startReveal(from)
  if (!pending) expanded.value = false
}

/* ===== 出字的动效 ===== */

const logEl = ref(null)
const reveal = ref(null) // 正在出字时是 { from, count }：从第几条开始、一共显示了几个字
let revealFrame = 0

const startReveal = (from) => {
  if (calm) return
  const total = sessionStore.messages.slice(from).reduce((sum, msg) => sum + msg.content.length, 0)
  const duration = Math.min(total * 12, 4000)
  const start = performance.now()
  const step = (now) => {
    const count = Math.floor(total * Math.max(now - start, 0) / duration)
    if (count >= total) {
      reveal.value = null
      return
    }
    reveal.value = { from, count }
    revealFrame = requestAnimationFrame(step)
  }
  step(start)
}

const stopReveal = () => {
  cancelAnimationFrame(revealFrame)
  reveal.value = null
}

const shownMessages = computed(() => {
  const { from, count } = reveal.value ?? { from: Infinity, count: 0 }
  let left = count
  const list = []
  sessionStore.messages.forEach((msg, i) => {
    if (i < from) {
      list.push({ msg, text: msg.content, rest: '' })
    } else if (i === from || left > 0) {
      const shown = Math.max(left, 0)
      list.push({ msg, text: msg.content.slice(0, shown), rest: msg.content.slice(shown) })
      left -= msg.content.length
    }
  })
  return list
})

/* ===== 滚动 ===== */

const isAtBottom = () => {
  const { scrollTop, clientHeight, scrollHeight } = scroller.value
  return scrollHeight - scrollTop - clientHeight < 80
}

const scrollToBottom = async () => {
  await nextTick()
  if (scroller.value) scroller.value.scrollTop = scroller.value.scrollHeight
}

// 追问时，把这句问话放到顶条下面，回答接着从头往下读。
// 下面的内容不够一屏时，在最后留出空来，不然滚不上去
const tailEl = ref(null)
const tailSpace = ref(0)
const fitTail = async () => {
  await nextTick()
  const index = sessionStore.messages.findLastIndex(msg => msg.role === 'user')
  const question = logEl.value?.children[index]
  if (!question) return
  const below = tailEl.value.getBoundingClientRect().top - question.getBoundingClientRect().top
  // 问话停下来的位置离顶上多远，由样式里的 scroll-margin-top 定
  const above = parseFloat(getComputedStyle(question).scrollMarginTop)
  tailSpace.value = Math.max(0, scroller.value.clientHeight - above - below)
  await nextTick()
  return question
}

const pinQuestion = async () => {
  const question = await fitTail()
  question?.scrollIntoView({ block: 'start' })
}

// 往上翻着看的时候不打扰
const followBottom = () => {
  if (isAtBottom()) scrollToBottom()
}

/* ===== 追问 ===== */

const inputEl = ref(null)
const inputMessage = ref('')
const canSend = computed(() => hasReading.value && !isLoading.value && inputMessage.value.trim() !== '')

// 跟着内容长高，最多三行由样式里的 max-height 管
watch(inputMessage, () => {
  inputEl.value.style.height = 'auto'
  inputEl.value.style.height = `${inputEl.value.scrollHeight}px`
}, { flush: 'post' })

const onEnter = (event) => {
  // 输入法选字时的回车不算。Safari 里选完字的那次回车 isComposing 已经是 false，要靠 229 认
  if (event.isComposing || event.keyCode === 229 || event.shiftKey) return
  event.preventDefault()
  sendMessage()
}

const sendMessage = () => {
  if (!canSend.value) return
  stopReveal()
  const messages = sessionStore.messages
  // 上一句没回答成，又换了个问法：用新的替掉它
  if (messages.at(-1).role === 'user') messages.pop()
  messages.push({ role: 'user', content: inputMessage.value.trim() })
  inputMessage.value = ''
  request()
}

const showSuggestions = computed(() =>
  hasReading.value && !reveal.value && sessionStore.messages.every(msg => msg.role === 'assistant'))

const suggestions = computed(() => {
  const last = cards.value.at(-1)
  return [
    `「${last.position}」这张${last.nameCn}${last.upright ? '正位' : '逆位'}，放到我的事情上是什么意思？`,
    '这几天我可以先做哪一件小事？',
    '有哪些是牌看不出来、要我自己去确认的？'
  ]
})

const fillSuggestion = (text) => {
  inputMessage.value = text
  inputEl.value.focus()
}

/* ===== 重新占卜 ===== */

const restartDialog = ref(null)

const restart = () => {
  if (hasReading.value) restartDialog.value.showModal()
  else router.push('/')
}

/* ===== 段落图标 ===== */

const icons = {
  // 月亮
  opening: 'M20 14.2A8.3 8.3 0 1 1 9.8 4a6.6 6.6 0 0 0 10.2 10.2z',
  // 两张牌，上面一张有星
  reading: 'M9 4h9a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H9a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1zM13.5 8.5l1 2.5 2.5 1-2.5 1-1 2.5-1-2.5-2.5-1 2.5-1zM5 6.5v11',
  // 连成线的星
  analysis: 'M3.5 17.5a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0-3 0M8.5 8.5a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0-3 0M13.5 14.5a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0-3 0M17.5 5.5a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0-3 0M5.7 16.2l3.6-6.4M11.1 9.6l2.8 3.8M15.6 13.1l2.8-6.2',
  // 罗盘
  guidance: 'M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0-17 0M15.8 8.2l-2.3 5.3-5.3 2.3 2.3-5.3z',
  // 日出
  closing: 'M3 18.5h18M7 18.5a5 5 0 0 1 10 0M12 5v4.5M4.8 11.3l2 2M19.2 11.3l-2 2',
  // 没有标题的回复用四角星
  flora: 'M12 3.5l2 6.5 6.5 2-6.5 2-2 6.5-2-6.5-6.5-2 6.5-2z'
}

onMounted(() => {
  wideQuery.addEventListener('change', updateWide)
  contextObserver.observe(contextEl.value)
  if (!hasReading.value) {
    request()
  } else if (sessionStore.messages.at(-1).role === 'user') {
    failure.value = '刚才离开了这一页，回答就停下了。'
    scrollToBottom()
  }
})

onUnmounted(() => {
  // 不看了就取消还在等的请求，后端会停掉对应的 AI
  controller?.abort()
  clearInterval(waitTimer)
  cancelAnimationFrame(revealFrame)
  contextObserver.disconnect()
  wideQuery.removeEventListener('change', updateWide)
})
</script>

<style scoped>
.chat {
  display: flex;
  flex-direction: column;
  height: 100vh;
  height: 100dvh;
  max-width: 860px;
  margin: 0 auto;
  position: relative;
  overflow: hidden;
}

button:focus-visible,
.chat-messages:focus-visible {
  outline: 2px solid var(--gold-light);
  outline-offset: 2px;
}

.chat-messages:focus-visible {
  outline-offset: -2px;
}

/* ===== 星空背景 ===== */
.starfield {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.star {
  position: absolute;
  width: 2px;
  height: 2px;
  background: var(--gold-light);
  border-radius: 50%;
  animation: starTwinkle 3s ease-in-out infinite;
}

.star-1 { top: 5%; left: 10%; animation-delay: 0s; }
.star-2 { top: 12%; left: 85%; animation-delay: 0.5s; width: 1px; height: 1px; }
.star-3 { top: 8%; left: 45%; animation-delay: 1s; }
.star-4 { top: 20%; left: 70%; animation-delay: 1.5s; width: 1px; height: 1px; }
.star-5 { top: 15%; left: 25%; animation-delay: 2s; }
.star-6 { top: 25%; left: 90%; animation-delay: 0.3s; width: 1px; height: 1px; }
.star-7 { top: 30%; left: 5%; animation-delay: 0.8s; }
.star-8 { top: 35%; left: 55%; animation-delay: 1.3s; width: 1px; height: 1px; }
.star-9 { top: 40%; left: 80%; animation-delay: 1.8s; }
.star-10 { top: 45%; left: 15%; animation-delay: 2.3s; width: 1px; height: 1px; }
.star-11 { top: 50%; left: 65%; animation-delay: 0.6s; }
.star-12 { top: 55%; left: 35%; animation-delay: 1.1s; width: 1px; height: 1px; }
.star-13 { top: 60%; left: 95%; animation-delay: 1.6s; }
.star-14 { top: 65%; left: 20%; animation-delay: 2.1s; width: 1px; height: 1px; }
.star-15 { top: 70%; left: 50%; animation-delay: 0.4s; }
.star-16 { top: 75%; left: 75%; animation-delay: 0.9s; width: 1px; height: 1px; }
.star-17 { top: 80%; left: 40%; animation-delay: 1.4s; }
.star-18 { top: 85%; left: 10%; animation-delay: 1.9s; width: 1px; height: 1px; }
.star-19 { top: 90%; left: 60%; animation-delay: 2.4s; }
.star-20 { top: 95%; left: 30%; animation-delay: 0.7s; width: 1px; height: 1px; }
.star-21 { top: 3%; left: 55%; animation-delay: 1.2s; }
.star-22 { top: 18%; left: 40%; animation-delay: 1.7s; width: 1px; height: 1px; }
.star-23 { top: 28%; left: 75%; animation-delay: 2.2s; }
.star-24 { top: 38%; left: 12%; animation-delay: 0.2s; width: 1px; height: 1px; }
.star-25 { top: 48%; left: 88%; animation-delay: 0.7s; }
.star-26 { top: 58%; left: 22%; animation-delay: 1.2s; width: 1px; height: 1px; }
.star-27 { top: 68%; left: 68%; animation-delay: 1.7s; }
.star-28 { top: 78%; left: 8%; animation-delay: 2.2s; width: 1px; height: 1px; }
.star-29 { top: 88%; left: 52%; animation-delay: 0.1s; }
.star-30 { top: 92%; left: 78%; animation-delay: 0.6s; width: 1px; height: 1px; }
.star-31 { top: 7%; left: 32%; animation-delay: 1.4s; }
.star-32 { top: 22%; left: 58%; animation-delay: 1.9s; width: 1px; height: 1px; }
.star-33 { top: 42%; left: 92%; animation-delay: 0.3s; }
.star-34 { top: 62%; left: 42%; animation-delay: 0.8s; width: 1px; height: 1px; }
.star-35 { top: 82%; left: 28%; animation-delay: 1.3s; }
.star-36 { top: 16%; left: 62%; animation-delay: 1.8s; width: 1px; height: 1px; }
.star-37 { top: 36%; left: 2%; animation-delay: 2.3s; }
.star-38 { top: 56%; left: 72%; animation-delay: 0.5s; width: 1px; height: 1px; }
.star-39 { top: 76%; left: 48%; animation-delay: 1s; }
.star-40 { top: 96%; left: 18%; animation-delay: 1.5s; width: 1px; height: 1px; }

@keyframes starTwinkle {
  0%, 100% { opacity: 0.2; transform: scale(1); }
  50% { opacity: 0.8; transform: scale(1.3); }
}

/* ===== 顶部标题栏 ===== */
.chat-header {
  position: relative;
  z-index: 10;
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  padding: 0.8rem 1.5rem;
  background: rgba(8, 11, 22, 0.95);
}

.restart-btn {
  justify-self: start;
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  min-height: 40px;
  padding: 0 0.9rem 0 0.7rem;
  border-radius: 20px;
  border: 1px solid var(--midnight-border);
  background: rgba(26, 31, 53, 0.6);
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 0.85rem;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.3s;
}

.restart-btn:hover {
  border-color: var(--gold-dim);
  color: var(--gold);
  background: rgba(212, 168, 83, 0.08);
}

.header-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.2rem;
}

.header-ornament {
  width: 80px;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--gold-dim), transparent);
}

.header-title {
  font-family: var(--font-display);
  font-size: 1.3rem;
  font-weight: 600;
  letter-spacing: 0.15em;
  color: var(--gold);
}

.header-subtitle {
  font-family: var(--font-body);
  font-size: 0.75rem;
  color: var(--text-secondary);
  letter-spacing: 0.25em;
}

/* ===== 消息区域 ===== */
.chat-messages {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  position: relative;
  z-index: 1;
}

.message-list {
  padding: 0 1.5rem 2rem;
}

/* ===== 这次占卜的问题和牌 ===== */
/* 自己不占高度，正文上面的空由 message-list 留 */
.context-dock {
  position: sticky;
  top: 0;
  height: 0;
  z-index: 5;
}

.context {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  padding: 0 1.5rem 0.8rem;
  background: rgba(13, 16, 32, 0.97);
  border-top: 1px solid rgba(212, 168, 83, 0.12);
  border-bottom: 1px solid rgba(212, 168, 83, 0.2);
}

.context.slim {
  padding-bottom: 0;
}

.context.slim .context-detail,
.context:not(.slim) .context-brief {
  display: none;
}

.context-question {
  width: 100%;
  min-height: 40px;
  padding: 0.5rem 0;
  display: flex;
  align-items: baseline;
  gap: 0.6rem;
  border: none;
  background: transparent;
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 0.95rem;
  line-height: 1.6;
  text-align: left;
  cursor: pointer;
}

.context-label {
  flex-shrink: 0;
  font-size: 0.8rem;
  color: var(--gold);
}

.context-text {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.context-text.full {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.context-brief {
  flex-shrink: 0;
  font-size: 0.8rem;
  color: var(--text-secondary);
}

.context-arrow {
  flex-shrink: 0;
  align-self: center;
  color: var(--gold);
  transition: transform 0.3s;
}

.context-question[aria-expanded='true'] .context-arrow {
  transform: rotate(180deg);
}

.context-option {
  font-size: 0.85rem;
  line-height: 1.6;
  overflow-wrap: anywhere;
}

.context-spread {
  margin: 0.1rem 0 0.5rem;
  font-size: 0.8rem;
  color: var(--gold);
}

.context-cards {
  display: grid;
  grid-template-columns: repeat(var(--count), minmax(0, 1fr));
  gap: 0.5rem;
  list-style: none;
}

.context-card {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.context-face {
  --face-w: 30px;
  flex-shrink: 0;
  width: var(--face-w);
  height: calc(var(--face-w) * var(--ratio));
  border-radius: 6.5% / calc(6.5% / var(--ratio));
}

.context-face.reversed {
  transform: rotate(180deg);
}

.context-card-text {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  min-width: 0;
  line-height: 1.4;
}

.context-position {
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.context-name {
  font-size: 0.85rem;
}

.context-way {
  display: inline-block;
  font-size: 0.75rem;
  color: var(--gold-light);
}

.context-way.reversed {
  color: var(--accent-rose);
}

/* 等首次解读时把牌摆大一点 */
.context.large .context-card {
  flex-direction: column;
  align-self: start;
  text-align: center;
}

.context.large .context-face {
  --face-w: clamp(44px, 12vw, 84px);
}

/* ===== 消息基础样式 ===== */
.message {
  display: flex;
  max-width: 88%;
  margin-top: 1.2rem;
  scroll-margin-top: 56px; /* 收成一行的顶条连同下面的空 */
  animation: messageAppear 0.5s ease both;
}

@keyframes messageAppear {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}

.message-content {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 1rem;
  position: relative;
  z-index: 1;
}

/* 用户消息 */
.message.user {
  width: fit-content;
  margin-left: auto;
}

.message.user .message-body {
  background: linear-gradient(135deg, #3b2870 0%, #5a3a8a 50%, #3b2870 100%);
  border: 1px solid rgba(139, 92, 246, 0.25);
  border-radius: 18px 18px 4px 18px;
  padding: 0.8rem 1.2rem;
}

.message.user .message-content {
  line-height: 1.7;
}

/* AI 消息体 */
.message.assistant .message-body {
  background: linear-gradient(135deg,
    rgba(22, 25, 42, 0.95) 0%,
    rgba(26, 31, 53, 0.98) 100%
  );
  border: 1px solid rgba(212, 168, 83, 0.12);
  border-radius: 4px 18px 18px 18px;
  padding: 1rem 1.4rem;
  position: relative;
  overflow: hidden;
}

/* 金色顶部装饰线 */
.message.assistant .message-body::before {
  content: '';
  position: absolute;
  top: 0;
  left: 10%;
  right: 10%;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--gold-dim), transparent);
  opacity: 0.6;
}

/* 微光底色 */
.message.assistant .message-body::after {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 50% 0%, rgba(212, 168, 83, 0.03) 0%, transparent 60%);
  pointer-events: none;
}

.message.assistant .message-content {
  line-height: 1.8;
}

.message-rest {
  opacity: 0;
}

/* ===== 出字中的光晕效果 ===== */
.message.assistant.typing .message-body {
  animation: typingGlow 1.8s ease-in-out infinite;
}

@keyframes typingGlow {
  0%, 100% {
    box-shadow: 0 0 8px rgba(212, 168, 83, 0.05), inset 0 0 8px rgba(212, 168, 83, 0.02);
  }
  50% {
    box-shadow: 0 0 20px rgba(212, 168, 83, 0.12), inset 0 0 15px rgba(212, 168, 83, 0.04);
  }
}

/* ===== 各类型段落样式 ===== */

/* 开场白 / 结束语 — 温暖琥珀 */
.message.section-opening .message-body,
.message.section-closing .message-body {
  background: linear-gradient(135deg,
    rgba(40, 28, 12, 0.95) 0%,
    rgba(50, 35, 18, 0.98) 100%
  );
  border-color: rgba(212, 168, 83, 0.2);
}

.message.section-opening .section-header,
.message.section-closing .section-header {
  border-bottom-color: rgba(212, 168, 83, 0.15);
}

.message.section-opening .section-title,
.message.section-closing .section-title {
  color: var(--gold-light);
}

/* 牌面解读 — 神秘紫 */
.message.section-reading .message-body {
  background: linear-gradient(135deg,
    rgba(30, 18, 50, 0.95) 0%,
    rgba(40, 25, 65, 0.98) 100%
  );
  border-color: rgba(139, 92, 246, 0.2);
}

.message.section-reading .message-body::before {
  background: linear-gradient(90deg, transparent, var(--accent-purple), transparent);
  opacity: 0.4;
}

.message.section-reading .section-header {
  border-bottom-color: rgba(139, 92, 246, 0.15);
}

.message.section-reading .section-title {
  color: #b794f6;
}

/* 整体分析 — 深邃蓝 */
.message.section-analysis .message-body {
  background: linear-gradient(135deg,
    rgba(12, 25, 45, 0.95) 0%,
    rgba(18, 32, 55, 0.98) 100%
  );
  border-color: rgba(96, 165, 250, 0.2);
}

.message.section-analysis .message-body::before {
  background: linear-gradient(90deg, transparent, var(--accent-blue), transparent);
  opacity: 0.4;
}

.message.section-analysis .section-header {
  border-bottom-color: rgba(96, 165, 250, 0.15);
}

.message.section-analysis .section-title {
  color: #93c5fd;
}

/* 指引建议 — 翡翠绿 */
.message.section-guidance .message-body {
  background: linear-gradient(135deg,
    rgba(12, 35, 28, 0.95) 0%,
    rgba(18, 45, 35, 0.98) 100%
  );
  border-color: rgba(52, 211, 153, 0.2);
}

.message.section-guidance .message-body::before {
  background: linear-gradient(90deg, transparent, var(--accent-emerald), transparent);
  opacity: 0.4;
}

.message.section-guidance .section-header {
  border-bottom-color: rgba(52, 211, 153, 0.15);
}

.message.section-guidance .section-title {
  color: #6ee7b7;
}

/* ===== 段落标题 ===== */
.section-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.7rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid rgba(212, 168, 83, 0.08);
  position: relative;
  z-index: 1;
}

.section-icon {
  flex-shrink: 0;
  fill: none;
  stroke: var(--gold);
  stroke-width: 1.4;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.section-title {
  font-family: var(--font-display);
  font-weight: 600;
  font-size: 0.9rem;
  letter-spacing: 0.08em;
  color: var(--gold);
}

/* ===== 等回复 ===== */
.waiting {
  display: none;
  align-items: baseline;
  gap: 0.8rem;
  margin-top: 1.4rem;
  font-size: 0.95rem;
  line-height: 1.7;
}

.waiting.active {
  display: flex;
}

.waiting-time {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.oracle-orb {
  flex-shrink: 0;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--gold);
  animation: orbBreath 1.8s ease-in-out infinite;
}

@keyframes orbBreath {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 12px rgba(212, 168, 83, 0.6), 0 0 24px rgba(212, 168, 83, 0.3);
  }
  50% {
    transform: scale(1.2);
    box-shadow: 0 0 20px rgba(212, 168, 83, 0.8), 0 0 40px rgba(212, 168, 83, 0.4);
  }
}

/* ===== 没成功 ===== */
.failure {
  margin-top: 1.4rem;
  padding: 1rem 1.2rem;
  border: 1px solid rgba(232, 121, 168, 0.4);
  border-radius: 12px;
  background: rgba(45, 20, 34, 0.8);
  line-height: 1.7;
}

.failure-title {
  font-weight: 600;
  color: var(--accent-rose);
}

.failure-text {
  overflow-wrap: anywhere;
}

.failure-hint {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.retry-btn {
  margin-top: 0.8rem;
  min-height: 40px;
  padding: 0 1.5rem;
  border: 1px solid var(--gold-dim);
  border-radius: 20px;
  background: transparent;
  color: var(--gold);
  font-family: var(--font-body);
  font-size: 0.95rem;
  cursor: pointer;
}

.retry-btn:hover {
  border-color: var(--gold);
  background: rgba(212, 168, 83, 0.08);
}

/* ===== 可以这样追问 ===== */
.suggestions {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.6rem;
  margin-top: 1.6rem;
}

.suggestions-title {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.suggestion {
  min-height: 40px;
  padding: 0.5rem 1rem;
  border: 1px solid rgba(212, 168, 83, 0.25);
  border-radius: 12px;
  background: rgba(22, 25, 42, 0.8);
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 0.9rem;
  line-height: 1.5;
  text-align: left;
  cursor: pointer;
  transition: border-color 0.3s;
}

.suggestion:hover {
  border-color: var(--gold);
}

/* ===== 输入区域 ===== */
.chat-input {
  position: relative;
  z-index: 10;
  padding: 0.8rem 1.5rem 1.2rem;
  background: rgba(8, 11, 22, 0.95);
}

.skip-btn {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  margin-bottom: 0.6rem;
  min-height: 36px;
  padding: 0 1.2rem;
  border: 1px solid var(--gold-dim);
  border-radius: 18px;
  background: rgba(13, 16, 32, 0.95);
  color: var(--gold);
  font-family: var(--font-body);
  font-size: 0.85rem;
  white-space: nowrap;
  cursor: pointer;
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 0.75rem;
  background: rgba(22, 25, 42, 0.9);
  border: 1px solid rgba(212, 168, 83, 0.25);
  border-radius: 28px;
  padding: 0.4rem 0.5rem 0.4rem 1.5rem;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.input-wrapper:has(textarea:focus) {
  border-color: var(--gold);
  box-shadow: 0 0 0 1px var(--gold), 0 0 20px rgba(212, 168, 83, 0.12);
}

.input-wrapper textarea {
  flex: 1;
  min-width: 0;
  background: transparent;
  border: none;
  outline: none;
  resize: none;
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 1rem;
  line-height: 1.5;
  padding: 0.625rem 0;
  max-height: calc(4.5em + 1.25rem);
}

.input-wrapper textarea::placeholder {
  color: var(--text-secondary);
}

.send-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--gold-dim), var(--gold));
  border: none;
  color: var(--midnight-deep);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.08);
  box-shadow: 0 0 20px rgba(212, 168, 83, 0.4);
}

.send-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

/* ===== 重新占卜前先问一句 ===== */
.restart-dialog {
  margin: auto;
  width: min(360px, calc(100vw - 2rem));
  padding: 1.4rem;
  border: 1px solid rgba(212, 168, 83, 0.25);
  border-radius: 14px;
  background: var(--midnight);
  color: var(--text-primary);
  text-align: center;
}

.restart-dialog::backdrop {
  background: rgba(4, 6, 14, 0.7);
}

.restart-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: var(--gold);
}

.restart-text {
  margin: 0.6rem 0 1.2rem;
  font-size: 0.95rem;
  line-height: 1.7;
}

.restart-actions {
  display: flex;
  gap: 0.8rem;
}

.dialog-btn {
  flex: 1;
  min-height: 44px;
  border: 1px solid var(--midnight-border);
  border-radius: 22px;
  background: transparent;
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 0.95rem;
  cursor: pointer;
}

.dialog-btn.primary {
  border-color: var(--gold);
  color: var(--gold);
}

.dialog-btn:hover {
  background: rgba(212, 168, 83, 0.08);
}

/* ===== 窄屏 ===== */
@media (max-width: 640px) {
  .chat-header {
    padding: 0.5rem 0.75rem;
  }

  .header-ornament {
    display: none;
  }

  .header-title {
    font-size: 1.1rem;
  }

  .header-subtitle {
    letter-spacing: 0.1em;
  }

  .context {
    padding-left: 0.75rem;
    padding-right: 0.75rem;
  }

  .context-brief {
    display: none;
  }

  .context-card {
    flex-direction: column;
    align-self: start;
    gap: 0.3rem;
    text-align: center;
  }

  .message-list {
    padding: 0 0.75rem 1.5rem;
  }

  .message {
    margin-top: 0.75rem;
  }

  .message.assistant {
    max-width: none;
  }

  .message.assistant .message-body {
    padding: 0.8rem 0.8rem 0.9rem;
  }

  .message.assistant .message-content {
    line-height: 1.7;
  }

  .chat-input {
    padding: 0.6rem 0.75rem 0.8rem;
  }

  .input-wrapper {
    padding-left: 1rem;
  }
}

/* ===== 大屏：左边固定放问题和牌，右边是解读和追问 ===== */
.wide {
  /* 两栏加中间的空一共 88rem；--side 是内容区到窗口边上的距离。
     右栏 43rem 时，正文一行 40 个字 */
  --side: max(2rem, calc((100vw - var(--page-w)) / 2));
  --inner: calc(100vw - var(--side) * 2);
  --gap: 2.5rem;
  --right: min(43rem, var(--inner) * 0.52);
  --left: calc(var(--inner) - var(--gap) - var(--right));
  max-width: none;
}

.wide .chat-header {
  padding-left: var(--side);
  padding-right: var(--side);
}

/* 滚动的是整个窗口宽，鼠标停在左栏或两边的空白上也能滚右边的解读 */
.wide .chat-messages {
  container-type: size;
  display: grid;
  grid-template-columns: var(--left) var(--right);
  column-gap: var(--gap);
  padding-left: var(--side);
}

/* 100cqh 是这块滚动区看得见的高度 */
.wide .context-dock {
  height: 100cqh;
  padding-top: 1rem;
}

.wide .context {
  position: static;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 1.2rem 1.4rem;
  border: 1px solid rgba(212, 168, 83, 0.16);
  border-radius: 14px;
  background: rgba(13, 16, 32, 0.7);
}

.wide .context-question {
  flex-shrink: 0;
  max-height: 25cqh;
  overflow-y: auto;
  padding: 0;
  gap: 0.8rem;
  font-size: 1.2rem;
  cursor: auto;
}

.wide .context-label { font-size: 0.9rem; }

.wide .context-detail {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.wide .context-option { font-size: 0.95rem; }

.wide .context-spread {
  margin: 0.3rem 0 0.8rem;
  font-size: 1rem;
}

.wide .context-board {
  flex: 1;
  min-height: 0;
  container-type: size;
  display: grid;
  place-items: center;
}

/* 牌按牌阵的列和行摆，大小按剩下的地方算。有好几行时字写在牌的右边，牌才大得起来 */
.wide .context-cards {
  --cell-w: calc(100cqw / var(--cols));
  --cell-h: calc(100cqh / var(--rows));
  --face-w: min(var(--cell-w) - 5.1rem, (var(--cell-h) - 0.8rem) / var(--ratio));
  position: relative;
  display: block;
  width: 100%;
  height: 100%;
}

.wide .context-card {
  position: absolute;
  left: calc(var(--cell-w) * var(--x));
  top: calc(var(--cell-h) * var(--y));
  width: var(--cell-w);
  height: var(--cell-h);
  justify-content: center;
  gap: 0.5rem;
}

.wide .context-face {
  --face-w: inherit;
  box-shadow: 0 0.3rem 1rem rgba(0, 0, 0, 0.45);
}

.wide .context-card-text { width: 4.4rem; }
.wide .context-position { font-size: 0.85rem; }
.wide .context-name { font-size: 1rem; }
.wide .context-way { font-size: 0.85rem; }

/* 只有一行时字写在牌下面 */
.wide .one-row .context-cards {
  --face-w: min(18rem, var(--cell-w) - 1rem, (var(--cell-h) - 4rem) / var(--ratio));
}

.wide .one-row .context-card {
  flex-direction: column;
  text-align: center;
}

.wide .one-row .context-card-text { width: auto; }

.wide .message-list {
  min-height: 100cqh;
  padding: 0 0 2rem;
}

/* 还没有解读：等待和没成功的提示放在右栏正中 */
.wide .message-list.blank {
  display: flex;
  flex-direction: column;
  padding: 1rem 0 0;
}

.wide .blank .waiting.active {
  flex: 1;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2rem;
  margin-top: 0;
  border: 1px solid rgba(212, 168, 83, 0.16);
  border-radius: 14px;
  background: radial-gradient(circle at 50% 42%, rgba(212, 168, 83, 0.1), rgba(13, 16, 32, 0.7) 60%);
  font-size: 1.35rem;
  text-align: center;
  position: relative;
}

.waiting-wheel {
  width: min(20rem, 45cqh);
  height: min(20rem, 45cqh);
  fill: rgba(212, 168, 83, 0.06);
  stroke: var(--gold);
  stroke-width: 0.8;
  opacity: 0.75;
  animation: wheelTurn 40s linear infinite;
}

@keyframes wheelTurn {
  to { transform: rotate(360deg); }
}

.wide .blank .oracle-orb { display: none; }
.wide .blank .waiting-time { font-size: 1.05rem; }
.wide .blank .failure { margin: auto 0; }

.wide .message { scroll-margin-top: 1rem; }
.wide .message:first-child { margin-top: 1rem; }
.wide .message.assistant { max-width: none; }
.wide .section-title { font-size: 1rem; }

.wide .chat-input {
  padding-left: calc(var(--side) + var(--left) + var(--gap));
  padding-right: 0;
}

.wide .input-wrapper { width: var(--right); }
.wide .skip-btn { left: calc(var(--side) + var(--left) + var(--gap) + var(--right) / 2); }

@media (prefers-reduced-motion: reduce) {
  .star,
  .message,
  .waiting-wheel,
  .oracle-orb {
    animation: none;
  }
}
</style>
