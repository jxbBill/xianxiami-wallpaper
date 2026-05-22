import { defineStore } from "pinia";
import { ref } from "vue";

export const useWallpaperclassStore = defineStore('wallpaperClass', () => {
  // 定义状态
  const wallpaperClass = ref({})

  // 定义操作状态的方法
  const setwallpaperClass = (newwallpaperClass) => {
    wallpaperClass.value = newwallpaperClass
  }

  // 定义清空状态的方法
  const clearwallpaperClass = () => {
    wallpaperClass.value = {}
  }

  return {
    wallpaperClass,
    setwallpaperClass,
    clearwallpaperClass
  }

},{
  persist: true
})