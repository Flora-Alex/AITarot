import { createRouter, createWebHistory } from 'vue-router'
import { useSessionStore } from '../store/session'

// 占卜只存在内存里，刷新或直接打开后面的页面时，前几步的东西不在，就回首页
const needQuestion = () => Boolean(useSessionStore().question.trim()) || '/'
const needSpread = () => Boolean(useSessionStore().selectedSpread) || '/'
const needCards = () => useSessionStore().selectedCards.length > 0 || '/'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/question',
    name: 'QuestionInput',
    component: () => import('../views/QuestionInput.vue')
  },
  {
    path: '/spread-select',
    name: 'SpreadSelect',
    beforeEnter: [needQuestion],
    component: () => import('../views/SpreadSelect.vue')
  },
  {
    path: '/draw-result',
    name: 'DrawResult',
    beforeEnter: [needQuestion, needSpread],
    component: () => import('../views/DrawResult.vue')
  },
  {
    path: '/chat',
    name: 'Chat',
    beforeEnter: [needQuestion, needSpread, needCards],
    component: () => import('../views/Chat.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
