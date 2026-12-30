import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { hideBrokenImages } from './brokenImages'
import './styles/tap.css'

// iPhone 上的 Safari 要页面听着触摸，按下去的样式（:active）才会生效
document.addEventListener('touchstart', () => {}, { passive: true })

hideBrokenImages()

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.mount('#app')
