<template>
  <div class="wallpaper-category-management-container">
    <el-card class="box-card">
      <h1>壁纸分类管理</h1>

      <div class="header-actions">
        <el-input
          v-model="searchQuery"
          placeholder="根据分类名称搜索"
          style="width: 300px; margin-right: 10px;"
          clearable
          @clear="fetchCategories"
        ></el-input>
        <el-button type="primary" @click="searchCategories">搜索</el-button>
        <el-button type="success" @click="openAddDialog">新增分类</el-button>
      </div>
      <el-table 
        :data="paginatedCategories" 
        style="width: 100%; max-height: 475px; overflow-y: auto"
        @sort-change="sortTable"
        border>
        <el-table-column prop="id" label="ID"></el-table-column>
        <el-table-column label="缩略图">
          <template #default="scope">
            <el-image
              style="width: 100px; height: 100px"
              :src="scope.row.picurl"
              @click="previewImage(scope.row.picurl)"
              fit="cover"
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="分类名称" show-overflow-tooltip></el-table-column>
        <el-table-column prop="isRecommended" label="是否推荐">
          <template #default="scope">
            <el-tag :type="scope.row.isRecommended ? 'success' : 'info'">
              {{ scope.row.isRecommended ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序字段" sortable="custom"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" sortable="custom"></el-table-column>
        <el-table-column prop="updateTime" label="更新时间" sortable="custom"></el-table-column>
        <el-table-column label="操作">
          <template #default="scope">
            <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteCategory(scope.row.id)">删除</el-button>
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
        :total="categories.length"
        background
        style="margin-top: 20px; justify-content: center; display: flex;"
      ></el-pagination>

      <!-- 新增/编辑分类弹窗 -->
      <el-dialog
        v-model="dialogVisible"
        :title="isEditMode ? '编辑壁纸分类' : '新增壁纸分类'"
        width="600px"
        @close="resetForm"
      >
        <el-form :model="currentCategory" ref="categoryFormRef" label-width="120px">
          <el-form-item label="分类名称" prop="name">
            <el-input v-model="currentCategory.name" placeholder="请输入分类名称"></el-input>
          </el-form-item>
          <el-form-item label="缩略图" prop="picurl">
            <image-uploader v-model:image-url="currentCategory.picurl" />
          </el-form-item>
          <el-form-item label="是否推荐" prop="isRecommended">
            <el-switch v-model="currentCategory.isRecommended"></el-switch>
          </el-form-item>
          <el-form-item label="排序字段" prop="sort">
            <el-input-number v-model="currentCategory.sort" :min="0"></el-input-number>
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

  <GlobalImagePreview ref="imagePreviewRef" />
</template>

<script setup>
import GlobalImagePreview from '@/components/GlobalImagePreview.vue';
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {getWallpaperClassListService,addWallpaperClassService,updateWallpaperClassService,deleteWallpaperClassService } from '@/api/wallpaperClass';
import ImageUploader from '@/components/ImageUploader.vue';
import { useWallpaperclassStore } from '@/stores/wallpaperClassify.js';

const wallpaperclassStore = useWallpaperclassStore();
const categories = ref([]);
const dialogVisible = ref(false);
const isEditMode = ref(false);
const currentCategory = reactive({
  id: null,
  name: '',
  picurl: '',
  isRecommended: false,
  sort: 0,
  createTime: '',
  updateTime: ''
});
const categoryFormRef = ref(null);

// 搜索功能
const searchQuery = ref('');
// 根据搜索条件查询壁纸分类
const searchCategories = async () => {
  if (searchQuery.value) {
    const res = await getWallpaperClassListService({
      name: searchQuery.value // 假设接口支持通过 name 参数搜索
    });
    categories.value = res.data.records || [];
  } else {
    fetchCategories(); // 如果搜索框为空，则获取全部数据
  }
};

// 分页功能
const currentPage = ref(1);
const pageSize = ref(10);

const paginatedCategories = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return categories.value.slice(start, end);
});

const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1; // 改变每页大小时回到第一页
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
};

// 模拟数据加载
const fetchCategories = async () => {
    const res = await getWallpaperClassListService();
    categories.value = res.data.records; // 根据实际接口结构调整字段
    wallpaperclassStore.setwallpaperClass(categories.value); // 存储整个分类列表
};

// 排序功能
const sortTable = ({ prop, order }) => {
  if (prop) {
    categories.value.sort((a, b) => {
      const aValue = a[prop];
      const bValue = b[prop];

      if (order === 'ascending') {
        return aValue < bValue ? -1 : 1;
      } else {
        return aValue > bValue ? -1 : 1;
      }
    });
  }
};

// 弹窗操作
const openAddDialog = () => {
  isEditMode.value = false;
  resetForm();
  dialogVisible.value = true;
};

// 编辑对话框
const openEditDialog = (category) => {
  isEditMode.value = true;
  Object.assign(currentCategory, {
    id: category.id,
    name: category.name,
    picurl: category.picurl,
    isRecommended: category.isRecommended === 1, // 将 1/0 转换为 true/false
    sort: category.sort
  });
  dialogVisible.value = true;
};

//新增或修改壁纸分类
const submitForm = async () => {
  try {
    await categoryFormRef.value.validate();

    const payload = { 
        name: currentCategory.name,
        picurl:currentCategory.picurl,
        sort:currentCategory.sort,
        isRecommended: currentCategory.isRecommended,
     };

     wallpaperclassStore.clearwallpaperClass();
    if (isEditMode.value) {
      // 编辑分类
      payload.id = currentCategory.id;
      await updateWallpaperClassService(payload);
      const index = categories.value.findIndex(cat => cat.id === currentCategory.id);
      if (index !== -1) {
        Object.assign(categories.value[index], { ...payload, updateTime: new Date().toLocaleString() });
        ElMessage.success('分类更新成功');
      }
      wallpaperclassStore.setwallpaperClass(categories.value); // 更新分类缓存
    } else {
      // 新增分类
      const res = await addWallpaperClassService(payload);
      await fetchCategories(); // 重新获取分类列表
      ElMessage.success('分类添加成功');
    }

    dialogVisible.value = false;

  } catch (error) {
    ElMessage.error('请填写所有必填项或检查网络请求');
    console.error(error);
  }
};

const deleteCategory = (id) => {
  ElMessageBox.confirm('确定要删除此分类吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    // 调用删除 API
    await deleteWallpaperClassService(id);
    useWallpaperclassStore.clearwallpaperClass(); // 清除分类缓存
    categories.value = categories.value.filter(cat => cat.id !== id);
    wallpaperclassStore.setwallpaperClass(categories.value); // 存储整个分类列表
    ElMessage.success('分类删除成功！');
  }).catch(() => {
    ElMessage.info('已取消删除');
  });
};

// 重置表单
const resetForm = () => {
  if (categoryFormRef.value) {
    categoryFormRef.value.resetFields();
  }
  Object.assign(currentCategory, {
    id: null,
    name: '',
    picurl: '',
    isRecommended: false,
    sort: 0,
    createTime: '',
    updateTime: ''
  });
};


// 图片预览
const imagePreviewRef = ref(null);
const previewImage = (url) => {
  if (imagePreviewRef.value) {
    imagePreviewRef.value.openPreview(url);
  }
};

onMounted(() => {
  fetchCategories();
});
</script>

<style scoped>
.wallpaper-category-management-container {
  padding: 10px;
  height: calc(100vh - 100px); /* 根据实际需求调整高度 */
  overflow-y: auto;
}

.header-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

.picurl-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.picurl-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.picurl-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  text-align: center;
}

.el-table {
  width: 100% !important;
  max-height: 600px;
  overflow-y: auto;
}
</style>