<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <span>后台管理系统登录</span>
        </div>
      </template>
      <el-form :model="loginForm" ref="loginFormRef" label-width="80px">
        <el-form-item label="账号">
          <el-input v-model="loginForm.username" placeholder="请输入账号"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input type="password" v-model="loginForm.password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { userLoginService } from '@/api/user.js';
import { ElMessage } from 'element-plus'
const loginForm = reactive({
  username: 'zhangsan',
  password: '123456'
});

const loginFormRef = ref(null);
const router = useRouter();
import { useTokenStore } from '@/stores/token.js'
const tokenStore = useTokenStore()
const handleLogin = async () => {

  //1.登录请求
    const result = await userLoginService({
      username: loginForm.username,
      password: loginForm.password
    });
    //2.保存token
    tokenStore.setToken(result.data.token);

    //3.跳转页面
    ElMessage.success(result.errMsg ? result.errMsg : '登录成功');
    router.push('/admin/dashboard');
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f0f2f5;
}

.login-card {
  width: 400px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  text-align: center;
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 20px;
}
</style>