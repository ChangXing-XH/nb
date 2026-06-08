import { createApp } from 'vue'
import './style.css'
import './styles/boss-theme.css'
import App from './App.vue'

// Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

// Router
import router from './router'

// Pinia
import pinia from './stores'

const app = createApp(App)

// 配置Element Plus主题色为Boss直聘橙色
app.use(ElementPlus, {
  locale: zhCn,
  size: 'default'
})

app.use(router)
app.use(pinia)

app.mount('#app')
