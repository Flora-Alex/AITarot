<template>
  <div class="question-container">
    <!-- 星空背景 -->
    <div class="starfield">
      <div v-for="i in 20" :key="i" class="star" :class="`star-${i}`"></div>
    </div>

    <div class="question-card">
      <h1 class="title">塔罗占卜</h1>
      <p class="subtitle">写下你的问题，选好牌阵，读完还可以接着问</p>

      <div ref="inputBox" class="input-section">
        <textarea
          ref="inputEl"
          v-model="userQuestion"
          placeholder="你想问什么？写得具体一点，解读会更贴近你的情况"
          aria-label="你的问题"
          aria-describedby="question-hint"
          maxlength="200"
          class="question-textarea"
        ></textarea>
        <div class="input-footer">
          <span class="char-count">
            {{ question.length }}/200
            <span id="question-hint" class="char-hint" role="status">{{ missingChars > 0 ? `至少 ${MIN_LENGTH} 个字，还差 ${missingChars} 个` : '' }}</span>
          </span>
          <button type="button" @click="handleContinue" class="continue-btn tap tap-main tap-ready" :disabled="missingChars > 0">
            下一步 · 选牌阵
          </button>
        </div>
      </div>

      <div class="inspiration-section">
        <h2 class="inspiration-title">✦ 问题灵感</h2>

        <div class="category-tags">
          <button
            v-for="category in categories"
            :key="category.id"
            type="button"
            class="category-tag tap"
            :aria-pressed="currentCategory === category.id"
            @click="selectCategory(category.id)"
          >
            <svg class="tag-icon" viewBox="0 0 24 24" aria-hidden="true"><path :d="category.icon" /></svg>
            <span class="tag-name">{{ category.name }}</span>
          </button>
        </div>

        <Transition name="swap" mode="out-in">
          <div v-if="currentCategory" :key="currentCategory" class="sub-tags">
            <button
              v-for="subTag in getCurrentSubTags"
              :key="subTag"
              type="button"
              class="sub-tag tap tap-plain"
              :aria-pressed="currentSubTag === subTag"
              @click="currentSubTag = subTag"
            >
              {{ subTag }}
            </button>
          </div>
        </Transition>

        <Transition name="swap" mode="out-in">
          <div v-if="currentCategory" :key="`${currentCategory}-${currentSubTag}`" class="question-list">
            <button
              v-for="(sample, index) in getQuestionList"
              :key="index"
              type="button"
              class="question-item tap"
              :aria-pressed="question === sample"
              @click="fillSample(sample)"
            >
              <span class="question-icon" aria-hidden="true">{{ question === sample ? '✓' : '✧' }}</span>
              <span class="question-text">{{ sample }}</span>
            </button>
          </div>
        </Transition>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '../store/session'

const router = useRouter()
const sessionStore = useSessionStore()
const MIN_LENGTH = 5
// 从选牌阵页退回来时，之前写的还在
const userQuestion = ref(sessionStore.question)
const question = computed(() => userQuestion.value.trim())
const missingChars = computed(() => MIN_LENGTH - question.value.length)
const currentCategory = ref('love')
const currentSubTag = ref('现有关系')

// icon 是 24×24 的线条图
const categories = [
  { id: 'love', name: '爱情类', icon: 'M12 20C7 16.5 4 13.3 4 9.6A4.2 4.2 0 0 1 12 7.6a4.2 4.2 0 0 1 8 2c0 3.7-3 6.9-8 10.4Z' },
  { id: 'career', name: '事业类', icon: 'M4 8.5h16V19H4ZM9 8.5V5.5h6v3M4 13h6.5M13.5 13H20M10.5 11.7h3v2.8h-3Z' },
  { id: 'wealth', name: '财富类', icon: 'M12 4a8 8 0 1 0 0 16a8 8 0 0 0 0-16ZM12 8.4l3.6 3.6-3.6 3.6L8.4 12Z' },
  { id: 'relationships', name: '人际关系类', icon: 'M9 11.2a3 3 0 1 0 0-6a3 3 0 0 0 0 6ZM3.5 19c0-3.2 2.4-5.4 5.5-5.4s5.5 2.2 5.5 5.4M15.6 5.5a3 3 0 0 1 0 5.5M17.3 14c2 .7 3.2 2.6 3.2 5' },
  { id: 'growth', name: '个人成长类', icon: 'M12 20v-9M12 13c0-3.6-2.6-6-7-6c0 4 2.8 6 7 6ZM12 10.5c0-3.4 2.4-5.7 6.5-5.7c0 3.9-2.5 5.7-6.5 5.7Z' },
  { id: 'pastlife', name: '前世今生类', icon: 'M12 12C10.2 9.3 8.6 8 6.8 8a4 4 0 0 0 0 8c1.8 0 3.4-1.3 5.2-4ZM12 12c1.8 2.7 3.4 4 5.2 4a4 4 0 0 0 0-8c-1.8 0-3.4 1.3-5.2 4Z' }
]

const subTags = {
  love: ['现有关系', '未来发展', '单身桃花'],
  career: ['工作状态', '跳槽选择', '事业规划'],
  wealth: ['财运走势', '投资建议', '理财规划'],
  relationships: ['人际互动', '朋友关系', '家庭关系'],
  growth: ['自我认知', '方向指引', '潜能探索'],
  pastlife: ['前世探索', '今生课题', '前世关系']
}

const questionSamples = {
  love: {
    '现有关系': [
      '他/她对我的真实想法是什么？',
      '我们目前的关系走向如何？',
      '我们之间还有爱情吗？',
      '他/她是否还在乎我？'
    ],
    '未来发展': [
      '我们的关系未来会怎样发展？',
      '我们能走到最后吗？',
      '我们之间有没有未来？'
    ],
    '单身桃花': [
      '我的正缘什么时候出现？',
      '近期有桃花吗？',
      '我应该如何吸引真爱？'
    ]
  },
  career: {
    '工作状态': [
      '我当前的工作状态如何？',
      '这份工作适合我吗？',
      '我在这份工作中的前景如何？'
    ],
    '跳槽选择': [
      '我应该换工作吗？',
      '哪个offer更适合我？',
      '现在跳槽时机合适吗？'
    ],
    '事业规划': [
      '我的事业发展会怎样？',
      '我应该如何规划职业发展？',
      '我的事业优势在哪里？'
    ]
  },
  wealth: {
    '财运走势': [
      '近期财运如何？',
      '我近期能赚到钱吗？',
      '财运什么时候会好起来？'
    ],
    '投资建议': [
      '这个投资适合我吗？',
      '我应该如何理财？',
      '近期有意外之财吗？'
    ],
    '理财规划': [
      '我应该如何存钱？',
      '我的财富格局是怎样的？',
      '未来财务状况如何？'
    ]
  },
  relationships: {
    '人际互动': [
      '如何改善我的人际关系？',
      '我身边的人是真心对我吗？',
      '如何避免小人？'
    ],
    '朋友关系': [
      '我和这个朋友的关系会怎样？',
      '这个朋友值得深交吗？'
    ],
    '家庭关系': [
      '家庭关系如何改善？',
      '家人是真心支持我吗？'
    ]
  },
  growth: {
    '自我认知': [
      '我有什么天赋和优势？',
      '我最大的潜能是什么？',
      '我应该如何突破自我？'
    ],
    '方向指引': [
      '我应该选择什么方向？',
      '当下最应该做什么？',
      '我需要做出什么改变？'
    ],
    '潜能探索': [
      '我隐藏的潜能是什么？',
      '我应该如何发挥自己的优势？'
    ]
  },
  pastlife: {
    '前世探索': [
      '我前世是什么样的人？',
      '我前世有什么未了的心愿吗？'
    ],
    '今生课题': [
      '我今生的课题是什么？',
      '我需要学习什么功课？'
    ],
    '前世关系': [
      '我和他前世有什么渊源？',
      '今生相遇的意义是什么？'
    ]
  }
}

const getCurrentSubTags = computed(() => subTags[currentCategory.value] || [])

const getQuestionList = computed(() => {
  if (!currentCategory.value || !currentSubTag.value) return []
  return questionSamples[currentCategory.value]?.[currentSubTag.value] || []
})

function selectCategory(id) {
  currentCategory.value = id
  currentSubTag.value = subTags[id][0]
}

const calm = window.matchMedia('(prefers-reduced-motion: reduce)').matches
const inputBox = ref(null)
const inputEl = ref(null)

// 示例填进输入框：框亮一下，字从下面浮上来
function fillSample(sample) {
  userQuestion.value = sample
  inputBox.value.animate(
    {
      borderColor: ['#e8c97a', 'rgba(212, 168, 83, 0.12)'],
      backgroundColor: ['rgba(92, 74, 42, 0.9)', 'rgba(22, 25, 42, 0.9)']
    },
    { duration: 700, easing: 'ease-out' }
  )
  inputEl.value.animate(
    { opacity: [0, 1], transform: [calm ? 'none' : 'translateY(10px)', 'none'] },
    { duration: 280, easing: 'ease-out' }
  )
}

function handleContinue() {
  if (missingChars.value > 0) return
  sessionStore.setQuestion(question.value)
  router.push('/spread-select')
}
</script>

<style scoped>
.question-container {
  min-height: 100vh;
  padding: 40px 20px;
  display: flex;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

/* 星空背景 */
.starfield {
  position: fixed;
  inset: 0;
  pointer-events: none;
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
.star-3 { top: 20%; left: 45%; animation-delay: 1s; }
.star-4 { top: 30%; left: 70%; animation-delay: 1.5s; width: 1px; height: 1px; }
.star-5 { top: 40%; left: 25%; animation-delay: 2s; }
.star-6 { top: 50%; left: 90%; animation-delay: 0.3s; width: 1px; height: 1px; }
.star-7 { top: 60%; left: 15%; animation-delay: 0.8s; }
.star-8 { top: 70%; left: 55%; animation-delay: 1.3s; width: 1px; height: 1px; }
.star-9 { top: 80%; left: 80%; animation-delay: 1.8s; }
.star-10 { top: 90%; left: 35%; animation-delay: 2.3s; width: 1px; height: 1px; }
.star-11 { top: 15%; left: 60%; animation-delay: 0.6s; }
.star-12 { top: 35%; left: 5%; animation-delay: 1.1s; width: 1px; height: 1px; }
.star-13 { top: 55%; left: 75%; animation-delay: 1.6s; }
.star-14 { top: 75%; left: 40%; animation-delay: 2.1s; width: 1px; height: 1px; }
.star-15 { top: 25%; left: 95%; animation-delay: 0.4s; }
.star-16 { top: 45%; left: 50%; animation-delay: 0.9s; width: 1px; height: 1px; }
.star-17 { top: 65%; left: 30%; animation-delay: 1.4s; }
.star-18 { top: 85%; left: 65%; animation-delay: 1.9s; width: 1px; height: 1px; }
.star-19 { top: 8%; left: 40%; animation-delay: 0.7s; }
.star-20 { top: 95%; left: 20%; animation-delay: 1.2s; width: 1px; height: 1px; }

@keyframes starTwinkle {
  0%, 100% { opacity: 0.15; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.3); }
}

.question-card {
  width: 100%;
  max-width: 1000px;
  position: relative;
  z-index: 1;
}

.title {
  font-family: var(--font-display);
  font-size: 2.8rem;
  font-weight: 700;
  text-align: center;
  margin-bottom: 0.5rem;
  letter-spacing: 0.1em;
  background: linear-gradient(180deg, var(--gold-light) 0%, var(--gold) 50%, var(--gold-dim) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  filter: drop-shadow(0 0 20px rgba(212, 168, 83, 0.1));
}

.subtitle {
  font-family: var(--font-body);
  font-size: 1rem;
  text-align: center;
  color: var(--text-muted);
  letter-spacing: 0.15em;
  margin-bottom: 2.5rem;
}

.input-section {
  background: rgba(22, 25, 42, 0.9);
  border: 1px solid rgba(212, 168, 83, 0.12);
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.input-section:focus-within { border-color: var(--gold-dim); }

/* 输入框自己不画边，选中时亮外面这一圈 */
.input-section:has(.question-textarea:focus) {
  border-color: var(--gold);
  box-shadow: 0 0 0 1px var(--gold);
}

.question-textarea {
  width: 100%;
  min-height: 120px;
  background: transparent;
  border: none;
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 1rem;
  line-height: 1.7;
  resize: none;
  outline: none;
}

.question-textarea::placeholder {
  color: var(--text-muted);
  font-style: italic;
}

.input-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.6rem 1rem;
  margin-top: 1rem;
}

.char-count {
  color: var(--text-muted);
  font-size: 0.8rem;
  font-family: var(--font-sans);
  letter-spacing: 0.05em;
}

.char-hint {
  margin-left: 0.6rem;
  color: var(--gold);
  font-family: var(--font-body);
}

.continue-btn {
  min-height: 44px;
  margin-left: auto;
  padding: 0 1.4rem;
  font-size: 1rem;
  letter-spacing: 0.08em;
}

.inspiration-section {
  background: rgba(22, 25, 42, 0.9);
  border: 1px solid rgba(212, 168, 83, 0.08);
  border-radius: 12px;
  padding: 1.8rem;
}

.inspiration-title {
  font-family: var(--font-display);
  font-size: 1rem;
  color: var(--gold);
  letter-spacing: 0.15em;
  margin-bottom: 1.5rem;
}

.category-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.6rem;
  margin-bottom: 1.2rem;
}

.category-tag {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  padding: 0.45rem 1rem;
  border-radius: 20px;
  font-size: 0.85rem;
}

.tag-icon {
  width: 18px;
  height: 18px;
  fill: none;
  stroke: var(--gold);
  stroke-width: 1.5;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.tag-name {
  font-size: 0.85rem;
}

.sub-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1.2rem;
}

.sub-tag {
  padding: 0.4rem 0.75rem;
  border-radius: 6px;
  font-size: 0.85rem;
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

/* 换分类、换子类：旧的先淡出，新的从下面浮上来 */
.swap-leave-active { transition: opacity 0.1s ease-in; }
.swap-enter-active { transition: opacity 0.22s ease-out, transform 0.22s ease-out; }
.swap-leave-to,
.swap-enter-from { opacity: 0; }
.swap-enter-from { transform: translateY(8px); }

@media (prefers-reduced-motion: reduce) {
  .swap-enter-from { transform: none; }
}

.question-item {
  --tap-press: 0.985;
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.9rem 1.1rem;
  border-radius: 8px;
  text-align: left;
}

.question-icon {
  width: 1em;
  color: var(--gold);
  font-size: 0.9rem;
  text-align: center;
}

.question-text {
  font-size: 0.9rem;
  line-height: 1.6;
}

/* 大屏：右边是灵感，左边的标题和输入对着它上下居中 */
@media (min-width: 1100px) {
  .question-container {
    align-items: center;
    padding: 2.5rem 2rem;
  }

  .question-card {
    max-width: var(--page-w);
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(0, 1.15fr);
    grid-template-rows: 1fr auto auto auto 1fr;
    grid-template-areas:
      '. inspiration'
      'title inspiration'
      'subtitle inspiration'
      'input inspiration'
      '. inspiration';
    column-gap: 2.5rem;
  }

  .title {
    grid-area: title;
    font-size: 3.4rem;
    text-align: left;
  }

  .subtitle {
    grid-area: subtitle;
    margin-bottom: 2rem;
    font-size: 1.1rem;
    letter-spacing: 0.08em;
    text-align: left;
  }

  .input-section {
    grid-area: input;
    margin-bottom: 0;
  }

  /* 平时五行高，写多了跟着长到八行；不认识 field-sizing 的浏览器里，写多了在框里滚 */
  .question-textarea {
    display: block;
    field-sizing: content;
    min-height: calc(1.7em * 5);
    max-height: calc(1.7em * 8);
    font-size: 1.25rem;
  }

  .char-count { font-size: 0.9rem; }

  .continue-btn {
    min-height: 3.2rem;
    padding: 0 1.8rem;
    font-size: 1.1rem;
  }

  .inspiration-section {
    grid-area: inspiration;
    padding: 2rem;
  }

  .inspiration-title { font-size: 1.15rem; }

  .category-tags {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    margin-bottom: 1.6rem;
  }

  .category-tag {
    flex-direction: column;
    justify-content: center;
    gap: 0.4rem;
    min-height: 6rem;
    padding: 0 0.6rem;
    border-radius: 12px;
  }

  .tag-icon {
    width: 1.6rem;
    height: 1.6rem;
  }

  .tag-name { font-size: 1.05rem; }

  .sub-tags { margin-bottom: 1.6rem; }

  .sub-tag {
    min-height: 2.6rem;
    padding: 0 1.1rem;
    font-size: 1rem;
  }

  /* 四句排成两行两列，三句时第三句占一整行，两句时一句一行。
     总是正好两行，不留空位，换分类时高度也不变 */
  .question-list {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    grid-template-rows: repeat(2, 5.6rem);
    gap: 0.6rem;
  }

  .question-item { padding: 0.6rem 1.2rem; }

  .question-item:last-child:nth-child(odd),
  .question-item:first-child:nth-last-child(2),
  .question-item:first-child:nth-last-child(2) + .question-item { grid-column: 1 / -1; }

  .question-text { font-size: 1.05rem; }
}

/* 又宽又矮的窗口，上下少留一点，一屏放得下 */
@media (min-width: 1100px) and (max-height: 800px) {
  .question-container { padding-top: 1.5rem; padding-bottom: 1.5rem; }
}
</style>
