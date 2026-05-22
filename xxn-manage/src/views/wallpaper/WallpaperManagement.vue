<template>
  <div class="wallpaper-management">
    <el-card class="box-card">
    <h1>壁纸管理</h1>

    <!-- 搜索和新增按钮 -->
    <div class="header-actions">
      <el-input
        v-model="searchQuery"
        placeholder="根据分类搜索壁纸"
        clearable
        style="width: 300px; margin-right: 10px;"
      ></el-input>
      <el-button type="primary" @click="fetchWallpapers">搜索</el-button>
      <el-button type="success" @click="openAddDialog">新增壁纸</el-button>
    </div>

    <!-- 壁纸列表 -->
    <el-table :data="filteredWallpapers" style="width: 100%; max-height: 480px; overflow-y: auto" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column label="缩略图" width="120">
        <template #default="scope">
          <img 
            :src="scope.row.smallPicurl" 
            alt="缩略图" 
            style="width: 80px; height: 80px; object-fit: cover; cursor: pointer;" 
            @click="previewImage(scope.row.smallPicurl)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="classname" label="分类名称" width="100"></el-table-column>
      <el-table-column prop="description" label="描述" width="150" show-overflow-tooltip></el-table-column>
      <el-table-column label="标签" width="150" show-overflow-tooltip>
        <template #default="scope">
          <div style="white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">
            {{ scope.row.tabs.join('，') }}
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="score" label="评分" width="80" sortable></el-table-column>
      <el-table-column prop="downloadCount" label="下载数" width="95" sortable></el-table-column>
      <el-table-column prop="nickname" label="发布者昵称" width="120" show-overflow-tooltip></el-table-column>
      <el-table-column prop="createTime" label="发布时间" width="160" sortable></el-table-column>
      <el-table-column prop="updateTime" label="更新时间" width="160" sortable></el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteWallpaper(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 全局图片预览组件 -->
    <GlobalImagePreview ref="imagePreviewRef" />

    <!-- 分页 -->
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[5, 10, 20, 50]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="totalWallpapers"
      background
      style="margin-top: 20px; justify-content: center; display: flex;"
    ></el-pagination>

    <!-- 新增/编辑壁纸对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditMode ? '编辑壁纸' : '新增壁纸'"
      width="500px"
      @close="resetForm"
    >
      <el-form :model="currentWallpaper" :rules="formRules" ref="wallpaperForm" label-width="120px">
        <el-form-item label="壁纸ID" prop="id" v-if="isEditMode">
          <el-input v-model="currentWallpaper.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="缩略图" prop="smallPicurl">
        <ImageUploader
          v-model:image-url="currentWallpaper.smallPicurl"
          :upload-url="uploadUrl"
          ref="imageUploaderRef"
        />
          <el-input v-model="currentWallpaper.smallPicurl" placeholder="或输入图片URL" style="margin-top: 10px;" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="currentWallpaper.description" type="textarea" placeholder="请输入壁纸描述"></el-input>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="currentWallpaper.tabs" multiple placeholder="请选择标签">
            <el-option v-for="tag in availableTags" :key="tag" :label="tag" :value="tag"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分类名称" prop="classname">
          <el-select v-model="currentWallpaper.classname" placeholder="请选择分类">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.name"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="评分" prop="score">
          <el-input-number v-model="currentWallpaper.score" :min="0" :max="5" :precision="1"></el-input-number>
        </el-form-item>
        <el-form-item label="发布者昵称" prop="nickname">
          <el-input v-model="currentWallpaper.nickname"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveWallpaper">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </el-card>
  </div>
</template>

<script setup>
import GlobalImagePreview from '@/components/GlobalImagePreview.vue';
import { ref, onMounted, reactive, computed} from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getWallpaperListService, addWallpaperService, deleteWallpaperService, updateWallpaperService,searchWallpapersWithoutPaginationService } from '@/api/wallpaper.js'
import ImageUploader from '@/components/ImageUploader.vue';
import {useWallpaperclassStore} from '@/stores/wallpaperClassify.js';

const wallpapers = ref([]);
const dialogVisible = ref(false);
const isEditMode = ref(false);
const availableTags = ref(["下雪",  "自然风光",  "中国传统建筑",  "意境美",  "北京天坛",  "北京天坛内景",  "传统图案",  "夜景",  "赛马",  "动物",  "物理化学仪器",  "设备图案",  "卡通图案",  "装B壁纸",  "中国特色建筑",  "八达岭长城",  "景点",  "小猪",  "带耳麦的卡通",  "可爱猪",  "小狮子",  "小兔子",  "可爱卡通图案",  "卡通小兔子",  "图案",  "今日快了壁纸",  "可爱卡通",  "足球运动",  "冲浪",  "滑雪",  "极限运动",  "滑雪插画",  "雪山滑雪",  "可爱小女孩",  "手机壁纸",  "可爱鸭子",  "大白鹅",  "渐变色形状",  "奇特风景",  "大自然美景",  "植物",  "渐变色",  "创意色彩",  "篮球场",  "体育运动",  "天然风景",  "建筑",  "风景",  "粉紫色",  "绿色渐变",  "年轻粉色",  "金色",  "深蓝色",  "紫色",  "哈士奇",  "狗狗",  "萌宠",  "AI美女",  "音乐女神",  "性感女神",  "猫猫",  "可爱萌宠",  "大橘猫",  "白猫",  "可爱猫咪",  "功夫猫",  "性感美女",  "高级感",  "渐变颜色",  "碧海蓝天",  "自然风景",  "风景美景",  "山林",  "猫猫卡通",  "平铺卡通",  "兔兔",  "汉堡",  "Kitty猫",  "表情包",  "性感时尚",  "潮流女生",  "特色建筑",  "中式园林",  "建筑之魅",  "中国美景壁纸",  "李现",  "明星帅哥",  "性感身材",  "足球",  "运动员",  "C罗",  "绿茵场",  "大海",  "沙滩",  "橘猫",  "狸花猫",  "AI绘画",  "性感忧郁",  "御姐范",  "渐变色壁纸",  "杨洋",  "精致帅哥",  "正装美男",  "阳光潇洒",  "酷",  "超级球星",  "夺冠",  "倪妮",  "明星美女",  "佟丽娅",  "国民女神",  "时尚明星",  "性感",  "渐变色彩",  "彩色壁纸",  "赵丽颖",  "明星女神",  "徐艺洋",  "黄子韬女友",  "年轻美丽",  "年轻漂亮",  "周杰伦",  "jay",  "十一月的肖邦",  "牛仔很忙",  "七里香",  "以父之名"]); // 示例标签列表
const currentWallpaper = reactive({
  id: null,
  smallPicurl: '',
  classname: '',
  description: '', // 新增：描述字段
  tabs: [], // 新增：标签字段
  score: 0,
  downloadCount: 0,
  nickname: '',
  createTime: '',
  updateTime: '' // 添加更新时间字段
});
const wallpaperForm = ref(null);

const currentPage = ref(1);
const pageSize = ref(10);
const totalWallpapers = ref(0);

const categories = ref([]); // 新增：用于存储分类列表

// 图片上传功能的路径
const uploadUrl = ref('/api/upload')

// 表单验证规则
const formRules = reactive({
  smallPicurl: [{ required: true, message: '请上传或输入缩略图URL', trigger: 'blur' }],
  classname: [{ required: true, message: '请选择分类名称', trigger: 'change' }],
  nickname: [{ required: true, message: '请输入发布者昵称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入壁纸描述', trigger: 'blur' }],
  score: [
    { required: true, message: '请输入评分', trigger: 'blur' },
    { type: 'number', message: '评分必须为数字值' }
  ]
});
// 分页相关
const handleSizeChange = (val) => {
  pageSize.value = val;
  fetchWallpapers();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  fetchWallpapers();
};
// 搜索相关
const searchQuery = ref('');
const filteredWallpapers = ref([]);

const filterWallpapers = () => {
  if (!searchQuery.value) {
    filteredWallpapers.value = wallpapers.value;
  } else {
    filteredWallpapers.value = wallpapers.value.filter(wallpaper => {
      return wallpaper.classname.includes(searchQuery.value);
    });
  }
};
// 获取壁纸列表
const fetchWallpapers = async () => {
  let result;
  if (searchQuery.value) {
      // 使用无分页接口搜索
       result = await searchWallpapersWithoutPaginationService({
        classname: searchQuery.value
      });
    } else {
      // 没有搜索内容时，继续使用分页接口
        result = await getWallpaperListService({
        pageNum: currentPage.value,
        pageSize: pageSize.value,
      });
    }
    //处理数据
    wallpapers.value = result.data.list || [];
    totalWallpapers.value = result.data.total || 0;
    filteredWallpapers.value = wallpapers.value;
};
const wallpaperClassStore = useWallpaperclassStore() // 实例化 store
// 模拟获取分类列表
const fetchCategories = () => {
// 从 Pinia 中获取分类数据
if (wallpaperClassStore.wallpaperClass && Object.keys(wallpaperClassStore.wallpaperClass).length > 0) {
    categories.value = Object.values(wallpaperClassStore.wallpaperClass)
    console.log('Categories loaded from Pinia:', categories.value)
  } else {
    console.warn('No categories found in Pinia.')
  }
};

// 打开新增对话框
const openAddDialog = () => {
  isEditMode.value = false;
  resetForm();
  dialogVisible.value = true;
};

// 打开编辑对话框
const openEditDialog = (wallpaper) => {
  isEditMode.value = true;
  Object.assign(currentWallpaper, wallpaper); // 确保正确赋值
  dialogVisible.value = true;
};

// 保存壁纸（新增或编辑）
const saveWallpaper = () => {
  wallpaperForm.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.error('请检查表单填写！');
      return false;
    }
    if (isEditMode.value) {
      // 更新壁纸逻辑保持不变
      const response = await updateWallpaperService(currentWallpaper);
      ElMessage.success(response.errMsg||'壁纸更新成功！');
    } else {
      // 新增壁纸逻辑
      const response = await addWallpaperService(currentWallpaper);
      ElMessage.success(response.errMsg||'壁纸新增成功！');
    }
      // 重置表单并关闭对话框
      resetForm();
      dialogVisible.value = false;
      // 刷新壁纸列表
      fetchWallpapers();
  });
};

// 删除壁纸
const deleteWallpaper = (id) => {
  ElMessageBox.confirm('确定要删除这幅壁纸吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      // 调用删除API
      const response = await deleteWallpaperService(id);
      ElMessage.success(response.errMsg || '壁纸删除成功！');
      // 刷新壁纸列表
      fetchWallpapers();      
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

// 重置表单
// 定义 ImageUploader 的 ref
const imageUploaderRef = ref();
const resetForm = () => {
  if (wallpaperForm.value) {
    wallpaperForm.value.resetFields();
  }

    // 清除预览图
  if (imageUploaderRef.value && imageUploaderRef.value.clearPreview) {
    imageUploaderRef.value.clearPreview();
  }

  Object.assign(currentWallpaper, {
    id: null,
    smallPicurl: '',
    classname: '',
    score: 0,
    downloadCount: 0,
    isRecommended: false,
    nickname: '',
    createTime: '',
    updateTime: '' // 添加更新时间字段
  });
};

// 展示缩率图
const imagePreviewRef = ref();
const previewImage = (src) => {
  if (imagePreviewRef.value && imagePreviewRef.value.openPreview) {
    imagePreviewRef.value.openPreview(src);
  } else {
    console.error('GlobalImagePreview is not available or openPreview method is missing.');
  }
};


onMounted(() => {
  fetchWallpapers(); // 获取壁纸列表
  fetchCategories(); // 新增：在组件挂载时获取分类列表
});
</script>

<style scoped>
.wallpaper-management {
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
  border: 2px solid #000;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
  width: 200px;
  height: 200px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 36px;
  color: #8c939d;
  text-align: center;
}

.avatar {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
}
</style>