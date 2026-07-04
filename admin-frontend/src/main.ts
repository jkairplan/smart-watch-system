import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import router from './router'
import App from './App.vue'
import './styles/main.css'

const app = createApp(App)
app.use(ElementPlus, { locale: zhCn })
app.use(router)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// Auth interceptor for fetch
const __fetch = window.fetch.bind(window)
window.fetch = function(input: RequestInfo | URL, init?: RequestInit) {
  const token = sessionStorage.getItem('token')
  if (token) {
    const headers = new Headers(init?.headers)
    headers.set('Authorization', 'Bearer ' + token)
    init = { ...init, headers }
  }
  return __fetch(input, init)
}

app.mount('#app')
