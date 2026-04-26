<template>
  <div class="question-container">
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
            <svg viewBox="0 0 24 24" width="24" height="24" fill="white">
              <path d="M4 12l1.41 1.41L11 7.83V20h2V7.83l5.58 5.59L20 12l-8-8-8 8z"/>
            </svg>
          </button>
        </div>
      </div>

      <div class="inspiration-section">
        <h3 class="inspiration-title">💡 问题灵感</h3>
        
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
            <span class="question-icon">✦</span>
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
  background-image: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1200 800"><defs><radialGradient id="g1" cx="30%" cy="20%"><stop offset="0%" stop-color="%239b59b6" stop-opacity="0.3"/><stop offset="100%" stop-color="%231a1a2e" stop-opacity="0"/></radialGradient><radialGradient id="g2" cx="70%" cy="80%"><stop offset="0%" stop-color="%23667eea" stop-opacity="0.3"/><stop offset="100%" stop-color="%231a1a2e" stop-opacity="0"/></radialGradient></defs><rect fill="%231a1a2e" width="1200" height="800"/><circle cx="100" cy="200" r="1.5" fill="white" opacity="0.8"/><circle cx="300" cy="100" r="1" fill="white" opacity="0.6"/><circle cx="500" cy="300" r="1.2" fill="white" opacity="0.7"/><circle cx="800" cy="150" r="1" fill="white" opacity="0.5"/><circle cx="1000" cy="400" r="1.3" fill="white" opacity="0.75"/><circle cx="150" cy="500" r="1.1" fill="white" opacity="0.65"/><circle cx="600" cy="600" r="0.9" fill="white" opacity="0.55"/><circle cx="900" cy="550" r="1.4" fill="white" opacity="0.8"/><circle cx="450" cy="700" r="1" fill="white" opacity="0.6"/><circle cx="1100" cy="250" r="1.2" fill="white" opacity="0.7"/><ellipse fill="url(%23g1)" cx="300" cy="200" rx="300" ry="200"/><ellipse fill="url(%23g2)" cx="900" cy="600" rx="300" ry="200"/></svg>');
  background-size: cover;
  background-position: center;
}

.question-card {
  width: 100%;
  max-width: 1000px;
}

.title {
  font-size: 3rem;
  font-weight: bold;
  text-align: center;
  margin-bottom: 0.5rem;
  background: linear-gradient(45deg, #ff6b9d, #c44dff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.subtitle {
  font-size: 1.3rem;
  text-align: center;
  color: #c44dff;
  margin-bottom: 3rem;
}

.input-section {
  background: rgba(15, 15, 25, 0.95);
  border: 1px solid rgba(156, 81, 182, 0.3);
  border-radius: 16px;
  padding: 1.5rem;
  margin-bottom: 2rem;
}

.question-textarea {
  width: 100%;
  min-height: 120px;
  background: transparent;
  border: none;
  color: white;
  font-size: 1rem;
  resize: none;
  outline: none;
}

.question-textarea::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.input-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 1rem;
}

.char-count {
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.9rem;
  font-weight: 600;
}

.continue-btn {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  border: none;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.continue-btn:hover:not(:disabled) {
  background: #9c51b6;
  transform: translateY(-2px);
}

.continue-btn:disabled {
  cursor: not-allowed;
}

.inspiration-section {
  background: rgba(15, 15, 25, 0.95);
  border: 1px solid rgba(156, 81, 182, 0.3);
  border-radius: 16px;
  padding: 2rem;
}

.inspiration-title {
  font-size: 1.2rem;
  color: white;
  margin-bottom: 1.5rem;
}

.category-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
}

.category-tag {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  padding: 0.5rem 1rem;
  border-radius: 999px;
  background: rgba(74, 20, 140, 0.3);
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid transparent;
}

.category-tag:hover {
  background: rgba(74, 20, 140, 0.5);
}

.category-tag.active {
  background: #4a148c;
  border-color: #9c51b6;
  color: white;
}

.tag-icon {
  font-size: 1rem;
}

.tag-name {
  font-size: 0.85rem;
}

.sub-tags {
  display: flex;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
}

.sub-tag {
  padding: 0.35rem 0.8rem;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.8rem;
  cursor: pointer;
  transition: all 0.3s;
}

.sub-tag:hover {
  background: rgba(255, 255, 255, 0.1);
}

.sub-tag.active {
  background: rgba(74, 20, 140, 0.4);
  color: #ff6b9d;
  font-weight: 600;
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.question-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 1.25rem;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.question-item:hover {
  background: rgba(255, 255, 255, 0.06);
}

.question-icon {
  color: #9c51b6;
  font-size: 1rem;
}

.question-text {
  color: rgba(255, 255, 255, 0.85);
  font-size: 0.95rem;
}
</style>
