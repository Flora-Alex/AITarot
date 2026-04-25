import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/spread-select',
    name: 'SpreadSelect',
    component: () => import('../views/SpreadSelect.vue')
  },
  {
    path: '/draw-result',
    name: 'DrawResult',
    component: () => import('../views/DrawResult.vue')
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('../views/Chat.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
