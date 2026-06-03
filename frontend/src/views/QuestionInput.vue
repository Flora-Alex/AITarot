<template>
  <div class="question-container">
    <!-- 星空背景 -->
    <div class="starfield">
      <div v-for="i in 20" :key="i" class="star" :class="`star-${i}`"></div>
    </div>

    <div class="question-card">
      <h1 class="title">塔罗占卜</h1>
      <p class="subtitle">输入您的问题，让塔罗师为您解读命运</p>

      <div class="input-section">
        <textarea
          v-model="userQuestion"
          placeholder="请输入您想要解答的问题..."
          maxlength="200"
          class="question-textarea"
        ></textarea>
        <div class="input-footer">
          <span class="char-count">{{ userQuestion.length }}/200</span>
          <button @click="handleContinue" class="continue-btn" :disabled="userQuestion.length < 5">
            <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M5 12h14M12 5l7 7-7 7"/>
            </svg>
          </button>
        </div>
      </div>

      <div class="inspiration-section">
        <h3 class="inspiration-title">✦ 问题灵感</h3>

        <div class="category-tags">
          <div
            v-for="category in categories"
            :key="category.id"
            class="category-tag"
            :class="{ active: currentCategory === category.id }"
            @click="currentCategory = category.id"
          >
            <span class="tag-icon">{{ category.icon }}</span>
            <span class="tag-name">{{ category.name }}</span>
          </div>
        </div>

        <div v-if="currentCategory" class="sub-tags">
          <div
            v-for="subTag in getCurrentSubTags"
            :key="subTag"
            class="sub-tag"
            :class="{ active: currentSubTag === subTag }"
            @click="currentSubTag = subTag"
          >
            {{ subTag }}
          </div>
        </div>

        <div v-if="currentCategory" class="question-list">
          <div
            v-for="(question, index) in getQuestionList"
            :key="index"
            class="question-item"
            @click="selectQuestion(question)"
          >
            <span class="question-icon">✧</span>
            <span class="question-text">{{ question }}</span>
          </div>
        </div>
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
const userQuestion = ref('')
const currentCategory = ref('love')
const currentSubTag = ref('现有关系')

const categories = [
  { id: 'love', name: '爱情类', icon: '❤️' },
  { id: 'career', name: '事业类', icon: '🏢' },
  { id: 'wealth', name: '财富类', icon: '🎃' },
  { id: 'relationships', name: '人际关系类', icon: '👥' },
  { id: 'growth', name: '个人成长类', icon: '⭐' },
  { id: 'pastlife', name: '前世今生类', icon: '∞' }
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

function selectQuestion(question) {
  userQuestion.value = question
}

function handleContinue() {
  if (userQuestion.value.length < 5) return
  sessionStore.setQuestion(userQuestion.value)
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
  margin-top: 1rem;
}

.char-count {
  color: var(--text-muted);
  font-size: 0.8rem;
  font-family: var(--font-sans);
  letter-spacing: 0.05em;
}

.continue-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: transparent;
  border: 1px solid var(--gold-dim);
  color: var(--gold);
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.continue-btn:hover:not(:disabled) {
  background: rgba(212, 168, 83, 0.1);
  border-color: var(--gold);
  box-shadow: 0 0 15px rgba(212, 168, 83, 0.15);
}

.continue-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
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
  background: rgba(37, 43, 69, 0.6);
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid transparent;
  font-size: 0.85rem;
}

.category-tag:hover {
  background: rgba(37, 43, 69, 0.9);
  border-color: rgba(212, 168, 83, 0.15);
}

.category-tag.active {
  background: rgba(212, 168, 83, 0.1);
  border-color: rgba(212, 168, 83, 0.3);
  color: var(--gold);
}

.tag-icon {
  font-size: 0.9rem;
}

.tag-name {
  font-size: 0.8rem;
  font-family: var(--font-body);
}

.sub-tags {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.2rem;
}

.sub-tag {
  padding: 0.3rem 0.75rem;
  border-radius: 6px;
  color: var(--text-muted);
  font-size: 0.78rem;
  font-family: var(--font-body);
  cursor: pointer;
  transition: all 0.3s;
}

.sub-tag:hover {
  background: rgba(255, 255, 255, 0.04);
  color: var(--text-secondary);
}

.sub-tag.active {
  background: rgba(212, 168, 83, 0.1);
  color: var(--gold);
  font-weight: 600;
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.question-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.9rem 1.1rem;
  background: rgba(255, 255, 255, 0.02);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid transparent;
}

.question-item:hover {
  background: rgba(212, 168, 83, 0.04);
  border-color: rgba(212, 168, 83, 0.08);
}

.question-icon {
  color: var(--gold-dim);
  font-size: 0.9rem;
}

.question-text {
  color: var(--text-primary);
  font-size: 0.9rem;
  font-family: var(--font-body);
  line-height: 1.6;
}
</style>
