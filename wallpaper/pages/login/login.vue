<template>
  <view class="loginLayout">
    <image class="background" src="/static/images/login-bg.jpg"></image>
    <view class="login-form">
      <button @click="login">微信登录</button>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { apiLogin } from '@/api/apis.js'; 
import { setToken } from '@/utils/auth'; 

const login = async () => {
  try {
    const { code } = await uni.login({ provider: 'weixin' });
    const res = await apiLogin(code);
    const token = res.data.data.token;
    setToken(token); 

    uni.redirectTo({ url: '/pages/index/index' });
  } catch (error) {
    console.error('登录失败:', error);
    uni.showToast({ title: '登录失败，请稍后重试', icon: 'none' });
  }
};
</script>


<style lang="scss" scoped>
.loginLayout {
	display: flex;
	flex-direction: column;
	justify-content: center;
	align-items: center;
	position: relative;
	width: 100%;
	height: 100vh;
	overflow: hidden;
}

.background {
	position: absolute;
	top: 0;
	left: 0;
	width: 100%;
	height: 100%;
	object-fit: cover;
	z-index: -1;
}

.login-form {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	z-index: 1;
}

.login-form button {
	padding: 10px 20px;
	font-size: 16px;
	background-color: #1aad19;
	color: white;
	border: none;
	border-radius: 5px;
	box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.login-form button:hover {
	background-color: darken(#1aad19, 10%);
}
</style>