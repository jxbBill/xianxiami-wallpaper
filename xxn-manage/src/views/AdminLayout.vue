<template>
  <div class="common-layout">
    <el-container style="height: 98vh;">
      <el-header>
        后台管理系统
        <!-- 用户信息区域 -->
        <div class="user-info">
          <span class="username">{{ username === 'admin' ? '管理员' : username }}</span>
          <el-dropdown placement="bottom" @command="handleDropdownCommand">
            <div class="avatar-wrapper">
              <img :src="avatarUrl" alt="用户头像" class="avatar" />
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-container>
        <el-aside width="200px">
          <el-menu
            :default-active="activeMenu"
            mode="vertical"
            background-color="#ADD8E6"
            text-color="#fff"
            active-text-color="#337542"
          >
          <el-menu-item index="dashboard" @click="navigateTo('dashboard')">数据可视化</el-menu-item>
            <el-menu-item index="users" @click="navigateTo('users')">用户管理</el-menu-item>
            <el-menu-item index="carousels" @click="navigateTo('carousels')">轮播图管理</el-menu-item>
            <el-menu-item index="wallpaper-category" @click="navigateTo('wallpaper-category')">壁纸分类管理</el-menu-item>
            <el-menu-item index="wallpapers" @click="navigateTo('wallpapers')">壁纸管理</el-menu-item>
            <el-menu-item index="news-management" @click="navigateTo('news-management')">新闻资讯管理</el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref,watchEffect  } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useTokenStore } from '@/stores/token.js';
import { getUserInfoService } from '@/api/user.js';
import { useUserInfoStore } from '@/stores/user.js';
import defaultAvatar from '@/assets/default_avator.png';
const router = useRouter();
const route = useRoute();
const activeMenu = ref(route.name);
const tokenStore = useTokenStore();
const userStore = useUserInfoStore();
const navigateTo = (routeName) => {
  activeMenu.value = routeName;
  router.push({ name: routeName });
};

//获取当前的用户
const getUserInfo=async()=>{
    const userInfo = await getUserInfoService();
    // console.log(userInfo);
  //存储到pinia
  userStore.setUserInfo(userInfo.data);
}
//页面加载时获取个人信息
getUserInfo()
const username = ref(userStore.userInfo.username); // 假设用户信息中的用户名字段为 username
const avatarUrl = ref(userStore.userInfo.userPic); // 假设用户信息中的头像 URL 字段为 userPic
watchEffect(() => {
  username.value = userStore.userInfo.username || '后台用户';
  avatarUrl.value = userStore.userInfo.userPic || defaultAvatar; // 默认头像路径
});
// 下拉菜单点击事件
const handleDropdownCommand = (command) => {
  if (command === 'logout') {
    // 清除 token 和用户名
    tokenStore.removeToken()
    // 跳转到登录页
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/admin/profile') // 假设你有一个个人资料页面
  }
}
</script>

<style scoped>
/* 设置容器占满全屏 */
.common-layout {
  height: 100%;
  width: 100%;
  overflow: hidden; /* 新增：隐藏溢出内容 */
}

/* 设置头部和侧边栏为浅蓝色 */
.el-header,
.el-aside {
  /* background-color: #ADD8E6; */
  background-color: #6495ED;
  color: white;
}

.el-header {
  text-align: center;
  height: 80px;
  line-height: 80px;
}

.el-main {
  background-color: #f0f2f5;
  overflow-y: auto; /* 新增：如果内容超出，显示垂直滚动条 */
}

/* 可以进一步自定义 el-menu-item 的样式 */
.el-menu-item {
  transition: background-color 0.3s;
}

.el-menu-item:hover {
  background-color: rgba(255, 255, 255, 0.2);
}
.user-info {
  position: absolute;
  right: 20px;
  top: 0;
  height: 100px;
  display: flex;
  align-items: center;
  cursor: pointer;
  margin-right: 30px;
}

.username {
  margin-right: 15px;
  font-weight: bold;
  color: white;
}

.avatar-wrapper {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  overflow: hidden;
  background-color: white;
  border: 1px solid #ddd;
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
</style>