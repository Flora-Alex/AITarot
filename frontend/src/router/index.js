import { createRouter, createWebHistory } from 'vue-router'
import { useSessionStore } from '../store/session'
// 五页的代码一起下载，不等走到那一页才取：抽完牌断了网，也能进解读页，在那里看到提示和重试
import Home from '../views/Home.vue'
import QuestionInput from '../views/QuestionInput.vue'
import SpreadSelect from '../views/SpreadSelect.vue'
import DrawResult from '../views/DrawResult.vue'
import Chat from '../views/Chat.vue'

// 占卜只存在内存里，刷新或直接打开后面的页面时，前几步的东西不在，就回首页
const needQuestion = () => Boolean(useSessionStore().question.trim()) || '/'
const needSpread = () => Boolean(useSessionStore().selectedSpread) || '/'
const needCards = () => useSessionStore().selectedCards.length > 0 || '/'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/question',
    name: 'QuestionInput',
    component: QuestionInput
  },
  {
    path: '/spread-select',
    name: 'SpreadSelect',
    beforeEnter: [needQuestion],
    component: SpreadSelect
  },
  {
    path: '/draw-result',
    name: 'DrawResult',
    beforeEnter: [needQuestion, needSpread],
    component: DrawResult
  },
  {
    path: '/chat',
    name: 'Chat',
    beforeEnter: [needQuestion, needSpread, needCards],
    component: Chat
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
