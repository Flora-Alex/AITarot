import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import './styles/tap.css'

// iPhone 上的 Safari 要页面听着触摸，按下去的样式（:active）才会生效
document.addEventListener('touchstart', () => {}, { passive: true })

// 图加载失败就藏起来，不露出裂图；换成别的图、加载好了再显示
for (const type of ['error', 'load']) {
  document.addEventListener(type, ({ target }) => {
    if (target.tagName === 'IMG') target.hidden = type === 'error'
  }, true)
}

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.mount('#app')
