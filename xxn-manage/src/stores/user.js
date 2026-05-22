import { defineStore } from "pinia";
import { ref } from "vue";

export const useUserInfoStore = defineStore('userInfo', () => {
  // 定义状态
  const userInfo = ref({})

  // 定义操作状态的方法
  const setUserInfo = (newInfo) => {
    userInfo.value = newInfo
  }

  // 定义清空状态的方法
  const clearUserInfo = () => {
    userInfo.value = {}
  }

  return {
    userInfo,
    setUserInfo,
    clearUserInfo
  }

},{
  persist: true
})