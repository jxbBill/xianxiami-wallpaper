<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>

      <div class="profile-content">
        <el-form ref="form" :model="userInfo" label-width="120px">
          <el-form-item label="用户ID">
            <el-input v-model="userInfo.id" disabled></el-input>
          </el-form-item>
          
          <el-form-item label="用户名" prop="username">
            <el-input v-model="userInfo.username" :disabled="!isEditing"></el-input>
          </el-form-item>
          
          <el-form-item label="密码" prop="password">
            <el-input v-model="userInfo.password" type="password" show-password :disabled="!isEditing"></el-input>
          </el-form-item>
          
          <el-form-item label="头像">
            <!-- 根据 isEditing 状态显示不同的内容 -->
            <template v-if="!isEditing">
              <!-- 显示当前用户的头像 -->
              <el-image 
                v-if="userInfo.avatar"
                :src="userInfo.avatar"
                fit="cover"
                class="avatar-preview"
              ></el-image>
              <div v-else class="avatar-placeholder">暂无头像</div>
            </template>
            <template v-else>
              <!-- 显示图像上传组件 -->
              <ImageUploader 
                v-model:imageUrl="userInfo.avatar" 
                :upload-url="uploadUrl"
                :initial-image-url="userInfo.avatar" 
              />
            </template>
          </el-form-item>
          
          <el-form-item label="用户状态">
            <el-tag :type="userInfo.status ? 'success' : 'danger'">
              {{ userInfo.status ? '启用' : '禁用' }}
            </el-tag>
          </el-form-item>
          
          <el-form-item label="管理员权限">
            <el-tag :type="userInfo.isAdmin ? 'success' : 'info'">
              {{ userInfo.isAdmin ? '是' : '否' }}
            </el-tag>
          </el-form-item>
          
          <el-form-item>
            <div class="button-group">
              <el-button @click="toggleEdit">{{ isEditing ? '取消' : '编辑' }}</el-button>
              <el-button type="primary" @click="saveProfile" v-if="isEditing">保存</el-button>
            </div>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserInfoStore } from '@/stores/user.js'
import { ElMessage } from 'element-plus'
import { updateUserInfoService, getUserInfoService } from '@/api/user.js'
import ImageUploader from '@/components/ImageUploader.vue' // 引入 ImageUploader 组件
import defaultAvatar from '@/assets/default_avator.png';

const userInfoStore = useUserInfoStore()

// 用户信息
const userInfo = reactive({
  id: '',
  username: '',
  password: '',
  avatar: '', // 确保有这个属性
  status: 0,
  isAdmin: 0
})

// 编辑状态
const isEditing = ref(false)

// 上传 URL
const uploadUrl = ref('/api/upload')

// 初始化用户信息
const initUserInfo = () => {
  const currentUser = userInfoStore.userInfo
  if (currentUser) {
    userInfo.id = currentUser.id
    userInfo.username = currentUser.username
    userInfo.password = currentUser.password || '123456'
    userInfo.avatar = currentUser.userPic || defaultAvatar // 默认头像路径
    userInfo.status = currentUser.isActive ? 1:0
    userInfo.isAdmin = currentUser.isAdministrator ? 1:0
  }
}

// 切换编辑状态
const toggleEdit = () => {
  if (!isEditing.value) {
    // 进入编辑模式
    isEditing.value = true
  } else {
    // 取消编辑，恢复原始数据
    isEditing.value = false
    initUserInfo()
  }
}

// 保存修改
const saveProfile = async () => {
  if (isEditing.value) {
    try {
      const payload = {
        id: userInfo.id,
        username: userInfo.username,
        password: userInfo.password,
        avatar: userInfo.avatar, // 提交 avatar 字段
        status: userInfo.status,
        isAdmin: userInfo.isAdmin
      };

      const res = await updateUserInfoService(payload);

      // ① 获取最新用户信息
      const newUserInfo = await getUserInfoService();

      // ② 更新 Pinia Store
      userInfoStore.setUserInfo(newUserInfo.data);

      // ③ 重新初始化页面数据（触发响应式更新）
      initUserInfo();

      ElMessage.success(res.errMsg || '用户信息保存成功！');
      isEditing.value = false;
    } catch (error) {
      ElMessage.error('保存失败，请重试');
      console.error('保存用户信息出错:', error);
    }
  }
};

onMounted(() => {
  initUserInfo()
})
</script>

<style scoped>
body, html {
  margin: 0;
  padding: 0;
  overflow-x: hidden; /* 禁用水平滚动 */
  overflow-y: auto; /* 允许垂直滚动 */
  width: 100%; /* 宽度适应屏幕 */
}

.profile-container {
  padding: 20px;
  max-width: 800px; /* 固定宽度 */
  margin: 0 auto;
  overflow-y: auto; /* 允许垂直滚动 */
  box-sizing: border-box; /* 包含内边距和边框在内 */
}

.profile-card {
  width: 100%; /* 宽度适应父容器 */
  margin-bottom: 20px;
  overflow-y: auto; /* 允许垂直滚动 */
  box-sizing: border-box; /* 包含内边距和边框在内 */
}

.profile-content {
  padding: 30px 20px; /* 上下为30px，左右为20px */
  max-height: 600px;
  overflow-y: auto;
  box-sizing: border-box;
}

.profile-content img {
  max-width: 100%; /* 图片宽度不超过容器 */
  height: auto; /* 保持图片比例 */
}

.el-form-item {
  width: 100%; /* 表单项宽度适应容器 */
}

.el-input, .el-select {
  width: 100%; /* 输入框和选择框宽度适应容器 */
}

.card-header {
  text-align: center;
  font-size: 20px;
  font-weight: bold;
}

.button-group {
  display: flex;
  gap: 15px;
}

.el-image.avatar-preview {
  width: 100px;
  height: 100px;
  max-width: 100px;
  max-height: 100px;
  object-fit: cover; /* 或者 object-fit: contain */
}

.avatar-placeholder {
  width: 100px;
  height: 100px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  font-size: 14px;
}
</style>