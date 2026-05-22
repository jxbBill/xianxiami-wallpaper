// utils/auth.js
import { useAuthStore } from '@/stores/authStore.js'

const authStore = useAuthStore()
export function setToken(token) {
  authStore.setToken(token)
}

export function getToken() {
  return authStore.getToken()
}

export function clearToken(){
	return authStore.clearToken()
}