import { defineStore } from "pinia";
import { ref } from "vue";

export const useTokenStore=defineStore('token',()=>{
  //定义状态
  const token=ref('')

  //定义操作状态的方法
  //设置token
  const setToken=(newToken)=>{
    token.value=newToken
  }
  //移除token
  const removeToken=()=>{
    token.value=''
  }
  //返回状态和操作状态的方法
  return{
    token,
    setToken,
    removeToken
  }},
  //参数持久化
  {
    persist: true
  }
)