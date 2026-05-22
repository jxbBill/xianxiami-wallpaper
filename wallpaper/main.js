import App from './App'

// #ifndef VUE3
import Vue from 'vue'
import './uni.promisify.adaptor'
Vue.config.productionTip = false
App.mpType = 'app'
const app = new Vue({
  ...App
})
app.$mount()
// #endif

// #ifdef VUE3
import { createSSRApp } from 'vue'
import { createPinia  } from 'pinia'
import { useAuthStore } from '@/stores/authStore.js' // 引入 store

export function createApp() {
  const app = createSSRApp(App)
    // 创建 Pinia 实例
    const pinia = createPinia ()
    app.use(pinia)
	
  const authStore = useAuthStore()

  let hideTimeout = null

  // 监听进入后台
  uni.onAppHide(() => {
    console.log('小程序进入后台')

    // 设置 30 分钟后清除 token
    hideTimeout = setTimeout(() => {
      authStore.clearToken()
      console.log('token 已清除')
    }, 30 * 60 * 1000) // 30分钟

    // 保存到 store 或 globalData，以便 onAppShow 能访问
    getApp().globalData.hideTimeout = hideTimeout
  })

  // 监听回到前台
  uni.onAppShow(() => {
    console.log('小程序回到前台')

    // 如果存在定时器则清除
    if (getApp().globalData.hideTimeout) {
      clearTimeout(getApp().globalData.hideTimeout)
      getApp().globalData.hideTimeout = null
    }
  })
	
  return {
    app
  }
}
// #endif