<template>
  <div
    ref="deckEl"
    class="deck"
    :class="{ 'more-left': moreLeft, 'more-right': moreRight, dim }"
    role="group"
    aria-label="洗好的牌，牌背朝上"
    @pointermove="onPointerMove"
    @pointerdown="onPointerDown"
    @pointerleave="onPointerLeave"
    @wheel="onWheel"
    @scroll.passive="wake"
    @click="onClick"
    @keydown.left.prevent="moveCursor(-1)"
    @keydown.right.prevent="moveCursor(1)"
    @focusin="onFocusIn"
    @focusout="onFocusOut"
  >
    <div ref="trackEl" class="deck-track">
      <button
        v-for="n in total"
        :key="n"
        type="button"
        class="deck-card"
        :class="{ away: away.has(n - 1) }"
        :data-index="n - 1"
        :tabindex="n - 1 === cursor ? 0 : -1"
        :aria-disabled="away.has(n - 1)"
        :aria-label="away.has(n - 1) ? `第 ${n} 张，已选走` : `第 ${n} 张牌背`"
      ></button>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted } from 'vue'

const props = defineProps({
  total: { type: Number, required: true },
  // 不在这一排里的牌（已选走的、正在飞的），原处显示暗槽
  away: { type: Set, required: true },
  // 牌的高宽比
  ratio: { type: Number, required: true },
  dim: { type: Boolean, default: false }
})
const emit = defineEmits(['pick'])

const MAX_SCALE = 1.6 // 正对着的那张放大到几倍，和样式里的 1.6 一致
const SCALE_REACH = 3 // 放大影响到几个牌距以内
const PUSH_REACH = 4.5 // 让位影响到几个牌距以内，再远的牌不动
const BOTTOM = 20 // 牌底到这一排底边的距离，和样式里的 bottom 一致
const OPEN_TIME = 1100 // 展开成一排用的毫秒数
const EDGE_SPEED = 900 // 鼠标贴着边时每秒滚多少像素

const calm = window.matchMedia('(prefers-reduced-motion: reduce)').matches
// 放大跟着谁走：mouse 跟鼠标，touch 固定在屏幕中间，key 跟键盘选中的牌
const defaultMode = window.matchMedia('(hover: none)').matches ? 'touch' : 'mouse'

const deckEl = ref(null)
const trackEl = ref(null)
const moreLeft = ref(false)
const moreRight = ref(false)
const cursor = ref((props.total - 1) >> 1)

// 下面这些每一帧都在变，直接写到元素上，不经过响应式
let cards = []
let styles = []
let view = 0 // 看得见的宽度
let content = 0 // 整排的宽度
let cardW = 0
let step = 0 // 相邻两张牌的中心距
let first = 0 // 第一张牌的中心
let push = 0 // 让位的强度

let mode = defaultMode
let hovering = false
let pointerX = 0
let lensX = 0 // 放大的中心，相对于看得见的左边
let power = 0 // 放大的程度，0 到 1
let focused = -1
let pressed = -1 // 鼠标按下去时正对着的是第几张
let opened = calm ? 1 : 0
let glide = 0 // 还要滚多远
let scrollPos = 0
let lastWheel = 0
let raf = 0
let lastTime = 0

const clamp = (v, min, max) => Math.min(max, Math.max(min, v))
// 按时间趋近，帧率不同时快慢一样
const approach = (dt, tau) => 1 - Math.exp(-dt / tau)
const maxScroll = () => Math.max(0, content - view)
const homeX = (i) => first + i * step
// 横向位置 x 上正对着的是第几张，按没放大时的位置算
const cardAt = (x) => clamp(Math.round((x - first) / step), 0, props.total - 1)

function measure() {
  const center = content ? (deckEl.value.scrollLeft + view / 2) / content : 0.5
  view = deckEl.value.clientWidth
  cardW = cards[0].offsetWidth / MAX_SCALE
  const pad = cardW * 0.65
  step = clamp(
    (view - pad * 2 - cardW) / (props.total - 1),
    Math.max(44, cardW * 0.5),
    Math.max(44, cardW * 0.72)
  )
  const span = step * (props.total - 1)
  content = Math.max(view, pad * 2 + cardW + span)
  first = (content - span) / 2
  push = calm ? 0 : clamp(cardW / step - 1, 0, 1.6)
  trackEl.value.style.width = `${content}px`
  scrollPos = clamp(center * content - view / 2, 0, maxScroll())
  deckEl.value.scrollLeft = scrollPos
  wake()
}

// 一张牌该画在哪、画多大。只看它没放大时的位置离 lens 多远，
// 所以放大和让位不会反过来影响指着的是哪张。
function pose(x, lens, amount) {
  const d = x - lens
  const s = Math.min(1, Math.abs(d) / (SCALE_REACH * step))
  const p = Math.min(1, Math.abs(d) / (PUSH_REACH * step))
  return {
    x: x + push * d * (1 - p) ** 2 * amount,
    scale: 1 + (calm ? 0 : MAX_SCALE - 1) * (1 - s * s) ** 2 * amount
  }
}

function place() {
  const scroll = deckEl.value.scrollLeft
  const lens = lensX + scroll
  const spread = opened < 0.5 ? 4 * opened ** 3 : 1 - (2 - 2 * opened) ** 3 / 2

  const nowFocused = power > 0.05 ? cardAt(lens) : -1
  if (nowFocused !== focused) {
    cards[focused]?.removeAttribute('data-focused')
    cards[nowFocused]?.setAttribute('data-focused', '')
    focused = nowFocused
  }

  for (let i = 0; i < cards.length; i++) {
    const { x, scale } = pose(content / 2 + (homeX(i) - content / 2) * spread, lens, power)
    // 元素本身按最大的尺寸画，平时缩小，放大时才不会糊
    const transform = `translate3d(${(x - (cardW * MAX_SCALE) / 2).toFixed(2)}px, 0, 0) scale(${(scale / MAX_SCALE).toFixed(4)})`
    // 平时右边压左边；放大的那几张，越大的越在上面
    let z = i
    if (i === focused) z = cards.length + 1000
    else if (scale > 1.001) z = cards.length + Math.round((scale - 1) * 1000)
    if (styles[i].transform !== transform) cards[i].style.transform = styles[i].transform = transform
    if (styles[i].z !== z) cards[i].style.zIndex = styles[i].z = z
  }

  moreLeft.value = scroll > 2
  moreRight.value = scroll < maxScroll() - 2
}

function lensTarget() {
  if (opened < 1) return null
  if (mode === 'touch') return view / 2
  if (mode === 'key') return homeX(cursor.value) - deckEl.value.scrollLeft
  if (!hovering) return null
  const x = pointerX + deckEl.value.scrollLeft
  return x > homeX(0) - cardW && x < homeX(props.total - 1) + cardW ? pointerX : null
}

// 鼠标停在两侧的窄边上时每秒滚多少像素，越靠边越快
function edgeSpeed() {
  if (mode !== 'mouse' || !hovering || opened < 1) return 0
  const zone = Math.min(120, view * 0.15)
  const left = clamp((zone - pointerX) / zone, 0, 1)
  const right = clamp((pointerX - (view - zone)) / zone, 0, 1)
  const speed = (right ** 2 - left ** 2) * EDGE_SPEED
  const scroll = deckEl.value.scrollLeft
  if ((speed < 0 && scroll <= 0) || (speed > 0 && scroll >= maxScroll() - 1)) return 0
  return speed
}

function scrollBy(distance) {
  // 自己记小数，免得每帧不到一像素的移动被取整吃掉
  if (Math.abs(deckEl.value.scrollLeft - scrollPos) > 1) scrollPos = deckEl.value.scrollLeft
  scrollPos = clamp(scrollPos + distance, 0, maxScroll())
  deckEl.value.scrollLeft = scrollPos
}

function frame(now) {
  const dt = clamp(now - lastTime, 1, 50)
  lastTime = now
  let moving = false

  if (opened < 1) {
    opened = Math.min(1, opened + dt / OPEN_TIME)
    moving = true
  }

  if (glide) {
    const move = Math.abs(glide) < 0.5 ? glide : glide * approach(dt, 70)
    glide -= move
    scrollBy(move)
    moving = true
  }

  const speed = edgeSpeed()
  if (speed) {
    // 刚用滚轮滚过就先别自动滚，免得两边较劲
    if (now - lastWheel > 500) scrollBy((speed * dt) / 1000)
    moving = true
  }

  const target = lensTarget()
  if (target !== null) {
    if (power < 0.01 || Math.abs(target - lensX) < 0.3) {
      lensX = target
    } else {
      lensX += (target - lensX) * approach(dt, 50)
      moving = true
    }
  }
  const wanted = target === null ? 0 : 1
  if (Math.abs(wanted - power) < 0.002) {
    power = wanted
  } else {
    power += (wanted - power) * approach(dt, 90)
    moving = true
  }

  place()
  raf = moving ? requestAnimationFrame(frame) : 0
}

function wake() {
  if (raf) return
  lastTime = performance.now()
  raf = requestAnimationFrame(frame)
}

function onPointerMove(e) {
  if (e.pointerType === 'touch') return
  // 用键盘时牌在鼠标底下滑过，也会触发 pointermove，不算动了鼠标
  if (mode === 'key' && !e.movementX && !e.movementY) return
  followMouse(e)
}

function followMouse(e) {
  mode = 'mouse'
  hovering = true
  pointerX = e.clientX - deckEl.value.getBoundingClientRect().left
  wake()
}

function onPointerDown(e) {
  if (e.pointerType === 'touch') {
    mode = 'touch'
    glide = 0
    wake()
    return
  }
  // 放大是慢慢追着鼠标走的，快速移过来马上点时还在半路。
  // 所以按下去就定好是哪张，只看鼠标自己的位置，并让放大立刻对准它
  followMouse(e)
  const x = lensTarget()
  pressed = x === null ? -1 : cardAt(x + deckEl.value.scrollLeft)
  if (x !== null) lensX = x
}

function onPointerLeave() {
  hovering = false
  wake()
}

function onWheel(e) {
  if (e.ctrlKey) return
  lastWheel = performance.now()
  // 横向的手势交给浏览器自己滚
  if (Math.abs(e.deltaX) >= Math.abs(e.deltaY)) return
  const scroll = deckEl.value.scrollLeft
  const distance = e.deltaY * (e.deltaMode === 1 ? 24 : 1)
  // 已经到头了，就让页面自己滚
  if (distance < 0 ? scroll + glide <= 0 : scroll + glide >= maxScroll() - 1) return
  e.preventDefault()
  glide = clamp(glide + distance, -scroll, maxScroll() - scroll)
  wake()
}

function onClick(e) {
  // 同一处连点，只算第一下
  if (opened < 1 || e.detail > 1) return
  // 用鼠标时，选按下去时定好的那张；触屏和键盘，点到哪张就是哪张
  const byMouse = mode === 'mouse' && e.detail > 0
  const index = byMouse ? pressed : Number(e.target.closest('.deck-card')?.dataset.index ?? -1)
  if (index < 0 || props.away.has(index)) return
  emit('pick', index, cards[index].getBoundingClientRect())
}

function moveCursor(direction) {
  let next = cursor.value + direction
  while (props.away.has(next)) next += direction
  if (next < 0 || next >= props.total) return
  cards[next].focus({ preventScroll: true })
  bringIntoView(next)
}

function onFocusIn(e) {
  // 有的浏览器里，能滚动的容器自己也会拿到焦点
  if (!e.target.dataset.index) return
  cursor.value = Number(e.target.dataset.index)
  if (e.target.matches(':focus-visible')) {
    mode = 'key'
    wake()
  }
}

function onFocusOut() {
  if (mode !== 'key') return
  mode = defaultMode
  hovering = false
  wake()
}

// 把第 i 张牌的位置滚到看得见的地方，返回滚完以后这一排滚到了哪
function bringIntoView(i) {
  const scroll = deckEl.value.scrollLeft
  const margin = Math.min(first, view / 2)
  const x = homeX(i) - scroll
  glide = clamp(x - clamp(x, margin, view - margin), -scroll, maxScroll() - scroll)
  wake()
  return scroll + glide
}

// 牌放回去时落在哪：第 i 张原来的位置
function landingRect(i) {
  const scroll = bringIntoView(i)
  const { x, scale } = pose(homeX(i), scroll + view / 2, mode === 'touch' ? 1 : 0)
  const width = cardW * scale
  const height = width * props.ratio
  return {
    left: deckEl.value.getBoundingClientRect().left + x - scroll - width / 2,
    top: trackEl.value.getBoundingClientRect().bottom - BOTTOM - height,
    width,
    height
  }
}

defineExpose({ landingRect })

// 换了牌包，牌的宽度会变，这一排的高度却可能不变，所以要自己重新量
watch(() => props.ratio, measure, { flush: 'post' })

let observer
onMounted(() => {
  cards = [...trackEl.value.children]
  styles = cards.map(() => ({}))
  measure()
  place()
  observer = new ResizeObserver(measure)
  observer.observe(deckEl.value)
})

onUnmounted(() => {
  cancelAnimationFrame(raf)
  observer.disconnect()
})
</script>

<style scoped>
/* 牌的宽度、高宽比、圆角和牌背由外面的 --card-w、--ratio、--card-radius、--back 决定；这一排的高度按放大后的牌留好 */
.deck {
  width: 100%;
  overflow-x: auto;
  overflow-y: hidden;
  overscroll-behavior-x: contain;
  touch-action: manipulation;
  user-select: none;
  -webkit-user-select: none;
  transition: opacity 0.4s;
  --fade-left: 0px;
  --fade-right: 0px;
  -webkit-mask-image: linear-gradient(90deg, transparent, #000 var(--fade-left), #000 calc(100% - var(--fade-right)), transparent);
  mask-image: linear-gradient(90deg, transparent, #000 var(--fade-left), #000 calc(100% - var(--fade-right)), transparent);
}

.deck.more-left { --fade-left: 48px; }
.deck.more-right { --fade-right: 48px; }

.deck.dim { opacity: 0.45; }

.deck::-webkit-scrollbar { height: 4px; }
.deck::-webkit-scrollbar-thumb { background: rgba(212, 168, 83, 0.3); }

.deck-track {
  position: relative;
  height: calc(var(--card-w) * 1.6 * var(--ratio) + 36px);
}

.deck-card {
  position: absolute;
  left: 0;
  bottom: 20px;
  width: calc(var(--card-w) * 1.6);
  height: calc(var(--card-w) * 1.6 * var(--ratio));
  padding: 0;
  border: none;
  border-radius: var(--card-radius);
  background: #1a1f35 var(--back) center / 100% 100%;
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.5);
  cursor: pointer;
  transform-origin: 50% 100%;
  will-change: transform;
  transition: translate var(--tap-spring);
  -webkit-tap-highlight-color: transparent;
}

/* 金色的光单独一层，只改透明度，不用每次重画阴影 */
.deck-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  box-shadow: 0 0 0 2px var(--gold-light), 0 0 26px rgba(212, 168, 83, 0.55);
  opacity: 0;
  transition: opacity 0.2s, background-color 0.12s;
}

.deck-card[data-focused]::after { opacity: 1; }

/* 按下去：牌往下沉一点，暗一点。用鼠标和键盘时是正对着的那张，触屏上是手指按着的那张。
   位置每一帧都在改 transform，所以这里用单独的 translate，两边不打架 */
@media (hover: hover) {
  .deck:not(.dim):active .deck-card[data-focused]:not(.away) {
    translate: 0 9px;
    transition-duration: 70ms;
  }

  .deck:not(.dim):active .deck-card[data-focused]:not(.away)::after { background: rgba(8, 11, 22, 0.35); }
}

@media (hover: none) {
  .deck:not(.dim) .deck-card:active:not(.away) {
    translate: 0 9px;
    transition-duration: 70ms;
  }

  .deck:not(.dim) .deck-card:active:not(.away)::after {
    background: rgba(8, 11, 22, 0.35);
    opacity: 1;
  }
}

.deck-card:focus { outline: none; }

.deck-card:focus-visible::after {
  opacity: 1;
  box-shadow: 0 0 0 4px var(--gold-light), 0 0 26px rgba(212, 168, 83, 0.55);
}

/* 牌选走以后留下的暗槽 */
.deck-card.away {
  background: #0a0d1a;
  box-shadow: inset 0 0 0 2px rgba(212, 168, 83, 0.18);
  cursor: default;
}

.deck-card.away:not(:focus-visible)::after { opacity: 0; }

@media (prefers-reduced-motion: reduce) {
  .deck .deck-card { translate: none !important; }
}
</style>
