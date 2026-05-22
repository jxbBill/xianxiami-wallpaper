<template>
  <div class="user-management-container">

    
     <el-card class="box-card">
      <h1>用户管理</h1>

      <!-- 搜索框和按钮组 -->
      <div class="header-actions">
        <el-input
          v-model="searchId"
          placeholder="请输入用户ID"
          style="width: 150px; margin-right: 10px;"
          clearable
        />
        <el-input
          v-model="searchQuery"
          placeholder="按用户名搜索"
          style="width: 150px; margin-right: 10px;"
          clearable
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button type="success" @click="openAddDialog">新增用户</el-button>
      </div>


      <el-table 
      :data="paginatedUsers" 
      style="width: 100%; max-height: 480px; overflow-y: auto" 
      border>
        <el-table-column prop="id" label="ID" show-overflow-tooltip></el-table-column>
        <el-table-column prop="username" label="用户名称" show-overflow-tooltip></el-table-column>      
        <el-table-column label="头像" show-overflow-tooltip>
          <template #default="scope">
            <el-avatar :src="scope.row.avatar"></el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="用户状态" show-overflow-tooltip>
          <template #default="scope">
            <el-tag :type="scope.row.status ? 'success' : 'danger'">
              {{ scope.row.status ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isAdmin" label="管理员状态" show-overflow-tooltip>
          <template #default="scope">
            <el-tag :type="scope.row.isAdmin  ? 'success' : 'info'">
              {{ scope.row.isAdmin ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdBy" label="创建者ID" show-overflow-tooltip>
          <template #default="scope">
            <span v-if="scope.row.createdBy"> {{ scope.row.createdBy }}</span>
            <span v-else>系统</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" show-overflow-tooltip></el-table-column>
        <el-table-column prop="updateTime" label="更新时间" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" show-overflow-tooltip>
          <template #default="scope">
            <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteUser(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[5, 10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        background
        style="margin-top: 20px; justify-content: center; display: flex;"
      ></el-pagination>

      <!-- 新增/编辑用户弹窗 -->
      <el-dialog
        v-model="dialogVisible"
        :title="isEditMode ? '编辑用户' : '新增用户'"
        width="500px"
        @close="resetForm"
      >
        <el-form :model="currentUser" ref="userFormRef" label-width="80px">
          <el-form-item label="用户名称" prop="username" :rules="[{ required: true, message: '请输入用户名称', trigger: 'blur' }]" >
            <el-input v-model="currentUser.username" :disabled="isEditMode"></el-input>
          </el-form-item>
          <el-form-item label="用户状态" prop="status" v-if="isEditMode">
            <el-switch
              v-model="currentUser.status"
              :active-value="true"
              :inactive-value="false"
              active-text="启用"
              inactive-text="禁用"
            ></el-switch>
          </el-form-item>
          <el-form-item label="管理员" prop="isAdmin">
            <el-switch
              v-model="currentUser.isAdmin"
              :active-value="true"
              :inactive-value="false"
              active-text="是"
              inactive-text="否"
            ></el-switch>
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" @click="submitForm">确定</el-button>
          </span>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted,computed,watch  } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getUserListService,addAdministratorService,updateAdministratorService,deleteAdministratorService } from '@/api/user.js' 
const users = ref([]);
const dialogVisible = ref(false);
const isEditMode = ref(false);

const currentUser = reactive({
  id: null,
  username: '',
  password: '',
  avatar: '',
  status: true, // 默认启用
  isAdmin:false, // // 默认非管理员，0为否，1为是
  createdBy: null, // 新增字段：记录创建者ID
  createTime: '',
});
const userFormRef = ref(null);

// 搜索功能
const searchQuery = ref(''); // 用户名搜索
const searchId = ref('') // ID搜索

// 监听 searchId 或 searchQuery 变化，当为空时自动搜索
watch(
  () => [searchId.value, searchQuery.value],
  ([newId, newQuery]) => {
    if (newId === '' && newQuery === '') {
      handleSearch();
    }
  }
);

// 分页功能
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0)

const paginatedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return users.value.slice(start, end);
});

const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1; // 改变每页大小时回到第一页
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
};

const handleSearch = async () => {
  currentPage.value = 1; // 重置到第一页

  // 调用 fetchUsers 方法来触发后端搜索
  await fetchUsers();
};

// 数据加载
const fetchUsers = async () => {
  const res = await getUserListService({
    id: searchId.value,
    username: searchQuery.value,
    pageNum: currentPage.value,
    pageSize: pageSize.value
  });
  
  if (res.errCode === 0) {
    users.value = res.data.list;
    total.value = res.data.total;
  } else {
    ElMessage.error('获取用户列表失败');
  }
};

// 打开新增用户弹窗
const openAddDialog = () => {
  isEditMode.value = false;
  resetForm();
  dialogVisible.value = true;
};
const originalUser = ref(null); // 用于存储原始用户数据
// 打开编辑用户弹窗
const openEditDialog = (user) => {
  isEditMode.value = true;
  Object.assign(currentUser, user);
  originalUser.value = JSON.parse(JSON.stringify(user)); // 保存原始数据
  dialogVisible.value = true;
};
const hasChanges = () => {
  return JSON.stringify(originalUser.value) !== JSON.stringify(currentUser);
};
// 提交表单（新增或编辑）
const submitForm = () => {
  userFormRef.value.validate(async (valid) => {
    // 表单验证成功
    if (valid) {
      let res;
      // 编辑用户模式
      if (isEditMode.value) {
        if (!hasChanges()) { 
          return ElMessage.warning('没有修改！');
        }
        // 编辑用户逻辑
        const submitData = {
          id: currentUser.id,
          status: currentUser.status,
          isAdmin: currentUser.isAdmin
        };
         res=await updateAdministratorService(submitData)

      } else {
        // 新增用户逻辑
        const submitData = {
          username: currentUser.username,
          isAdmin: currentUser.isAdmin
        };
         res = await addAdministratorService(submitData);

      }
      // 只需处理业务逻辑成功的情况，其他错误由拦截器统一处理
        ElMessage.success(res.errMsg || (isEditMode.value ? '用户编辑成功！' : '用户新增成功！'));
        fetchUsers(); // 刷新用户列表
      dialogVisible.value = false;
    } else {
      ElMessage.error('请检查表单填写！');
      return false;
    }
  });
};

// 删除用户
const deleteUser = (id) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      const res=await deleteAdministratorService(id);
      ElMessage.success(res.errMsg || '用户删除成功！');
      fetchUsers(); // 刷新用户列表
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

// 重置表单
const resetForm = () => {
  currentUser.id = null;
  currentUser.username = '';
  currentUser.status = 1;
  currentUser.isAdmin = 0;
  currentUser.createTime = '';
  currentUser.updateTime = '';
  if (userFormRef.value) {
    userFormRef.value.resetFields();
  }
};

onMounted(() => {
  fetchUsers();
});
</script>

<style scoped>


.user-management-container {
  padding: 10px;
  height: calc(100vh - 100px); /* 根据实际需求调整高度 */
  overflow-y: auto;
}
.el-table {
  table-layout: auto;
}

.header-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

.avatar-uploader .el-upload {
  border: 2px solid #000; /* 增加边框宽度，使其更明显 */
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
  width: 200px; /* 增加宽度 */
  height: 200px; /* 增加高度，保持正方形 */
  display: flex; /* 使用flex布局 */
  justify-content: center; /* 水平居中 */
  align-items: center; /* 垂直居中 */
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 36px; /* 增加加号图标的尺寸 */
  color: #8c939d;
}

.avatar {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover; /* 确保图片填充整个区域 */
}
</style>