<template>
  <div class="carousel-management-container">
    <el-card class="box-card">
      <h1>轮播图管理</h1>

      <div class="header-actions">
        <el-input
            v-model="searchUrl"
            placeholder="根据URL实时搜索"
            style="width: 200px; margin-right: 10px;"
            clearable
            @clear="resetAndFetch"
          ></el-input>
          <el-input
            v-model="searchtarget"
            placeholder="根据跳转方式实时搜索"
            style="width: 200px; margin-right: 10px;"
            clearable
            @clear="resetAndFetch"
          ></el-input>
          <el-input
            v-model="searchAppId"
            placeholder="根据小程序AppID实时搜索"
            style="width: 200px; margin-right: 10px;"
            clearable
            @clear="resetAndFetch"
          ></el-input>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button type="success" @click="openAddDialog">新增轮播图</el-button>
      </div>

      <el-table 
        :data="paginatedCarousels" 
        style="width: 100%; max-height: 475px; overflow-y: auto" 
        @sort-change="sortTable"
        height="600"
        border>
        <el-table-column prop="_id" label="ID" width="80"></el-table-column>
        <el-table-column label="缩率图" width="120">
          <template #default="scope">
            <el-image
              style="width: 100px; height: 100px"
              :src="scope.row.picurl"
              @click="previewImage(scope.row.picurl)"
              fit="cover"
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="url" label="URL" show-overflow-tooltip></el-table-column>
        <el-table-column prop="sort" label="排序字段" sortable="custom" width="120"></el-table-column>
        <el-table-column prop="target" label="跳转方式" width="120"></el-table-column>
        <el-table-column prop="appid" label="小程序AppID" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createTime" label="创建时间" sortable="custom" width="180"></el-table-column>
        <el-table-column prop="updateTime" label="更新时间" sortable="custom" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteCarousel(scope.row._id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[5,10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="carousels.length"
        background
        style="margin-top: 20px; justify-content: center; display: flex;"
      ></el-pagination>

      <!-- 新增/编辑轮播图弹窗 -->
      <el-dialog
        v-model="dialogVisible"
        :title="isEditMode ? '编辑轮播图' : '新增轮播图'"
        width="600px"
        @close="resetForm"
      >
        <el-form :model="currentCarousel" ref="carouselFormRef" label-width="120px">
        <el-form-item label="缩率图" prop="picurl">
          <image-uploader
            v-model:image-url="currentCarousel.picurl"
            :initial-image-url="currentCarousel.picurl"
            :upload-url="uploadUrl"
          />
        </el-form-item>
              <!-- 添加跳转地址输入框 -->
          <el-form-item label="跳转地址" prop="url">
              <el-input v-model="currentCarousel.url" placeholder="请输入跳转地址"></el-input>
          </el-form-item>
          <el-form-item label="排序字段" prop="sort">
            <el-input-number v-model="currentCarousel.sort" :min="0"></el-input-number>
          </el-form-item>
          <el-form-item label="跳转方式" prop="target">
            <el-select v-model="currentCarousel.target" placeholder="请选择跳转方式">
              <el-option label="内部页面" value="self"></el-option>
              <el-option label="小程序" value="miniprogram"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="小程序AppID" prop="appid" v-if="currentCarousel.target  === 'miniprogram'">
            <el-input v-model="currentCarousel.appid"></el-input>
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
import { getBannerListService,addBannerService,updateBannerService,deleteBannerService } from '@/api/banner.js';
import ImageUploader from '@/components/ImageUploader.vue';
const carousels = ref([]);
const dialogVisible = ref(false);
const isEditMode = ref(false);
const currentCarousel = reactive({
  _id: null,
  picurl: '',
  url: '',
  sort: 0,
  target: 'self',
  appid: '',
  createdTime: '',
  updateTime: ''
});
const carouselFormRef = ref(null);

// 图片上传功能的路径
const uploadUrl = ref('/api/upload')

// 搜索功能
const searchUrl = ref('');
const searchtarget = ref('');
const searchAppId = ref('');

const handleSearch = async () => {
  await fetchCarouselsFromApi();
};

const resetAndFetch = async () => {
  if (!searchUrl.value && !searchtarget.value && !searchAppId.value) {
    await fetchCarouselsFromApi(); // 加载完整数据
  }
};


// 分页功能
const currentPage = ref(1);
const pageSize = ref(10);

const paginatedCarousels = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return carousels.value.slice(start, end);
});

const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1; // 改变每页大小时回到第一页
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
};

// 模拟数据加载
const fetchCarouselsFromApi = async () => {
  try {
    const response = await getBannerListService({
      url: searchUrl.value,
      target: searchtarget.value,
      appid: searchAppId.value
    });
    if (response.data && response.data.list) {
      carousels.value = response.data.list;
    } else {
      ElMessage.error('获取轮播图列表失败');
    }
  } catch (error) {
    ElMessage.error('请求轮播图列表时发生错误');
    console.error('Error fetching carousels:', error);
  }
};

// 打开新增轮播图弹窗
const openAddDialog = () => {
  isEditMode.value = false;
  resetForm();
  dialogVisible.value = true;
};

// 打开编辑轮播图弹窗
const openEditDialog = (carousel) => {
  isEditMode.value = true;
  Object.assign(currentCarousel, carousel);
  dialogVisible.value = true;
};

// 处理缩率图文件选择
const handleThumbnailChange = (file) => {
  const reader = new FileReader();
  reader.onload = (e) => {
    currentCarousel.picurl = e.target.result;
  };
  reader.readAsDataURL(file.raw);
};

// 提交表单（新增或编辑）
const submitForm = () => {
  carouselFormRef.value.validate(async (valid) => {
    if (!valid) {
       ElMessage.error('请检查表单填写！');
       return
    }
      // 构造请求参数（不包含文件）
      const payload = {
        picurl: currentCarousel.picurl, // 使用 ImageUploader 组件的 v-model:image-url
        url: currentCarousel.url,
        sort: currentCarousel.sort,
        target: currentCarousel.target,
        appid: currentCarousel.appid
      };

    if (isEditMode.value) {
      // 编辑轮播图逻辑
      payload._id = currentCarousel._id;
      const res = await updateBannerService(payload);
      ElMessage.success('轮播图更新成功');
    } else {
      // 新增轮播图逻辑
      const res = await addBannerService(payload);
      ElMessage.success('轮播图新增成功');
    }
    await fetchCarouselsFromApi(); // 重新加载数据
    resetForm(); // 重置表单
    dialogVisible.value = false;
  });
};

// 删除轮播图
const deleteCarousel = (_id) => {
  ElMessageBox.confirm('确定要删除该轮播图吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      await deleteBannerService(_id);
      ElMessage.success('轮播图删除成功！');
      carousels.value = carousels.value.filter(carousel => carousel._id !== _id); // 从本地数据中删除
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

// 重置表单
const resetForm = () => {
  Object.assign(currentCarousel, {
    _id: null,
    picurl: '',
    url: '',
    sort: 0,
    target: 'self',
    appid: '',
    createdTime: '',
    createdTime: ''
  });
  if (carouselFormRef.value) {
    carouselFormRef.value.resetFields();
  }
};

const imagePreviewRef = ref(null);

const previewImage = (src) => {
  imagePreviewRef.value.openPreview(src);
};


const sortTable = (column) => {
  const { prop, order } = column;

  // 如果没有指定排序方式，则恢复原始顺序
  if (!order) {
    carousels.value = [...carousels.value.sort((a, b) => a._id - b._id)]; // 按默认顺序恢复
    return;
  }

  // 根据不同字段排序
  carousels.value = [...carousels.value].sort((a, b) => {
    let valueA = a[prop];
    let valueB = b[prop];

    // 处理时间字段的比较
    if (prop === 'createdTime' || prop === 'updateTime') {
      return order === 'ascending'
        ? new Date(valueA) - new Date(valueB)
        : new Date(valueB) - new Date(valueA);
    }

    // 处理数字字段的比较
    if (typeof valueA === 'number' && typeof valueB === 'number') {
      return order === 'ascending' ? valueA - valueB : valueB - valueA;
    }

    // 默认字符串比较
    return order === 'ascending'
      ? valueA.localeCompare(valueB)
      : valueB.localeCompare(valueA);
  });
};

onMounted(async () => {
  await fetchCarouselsFromApi();
});
</script>

<style scoped>
.carousel-management-container {
  padding: 10px;
  height: calc(100vh - 100px); /* 根据实际需求调整高度 */
  overflow-y: auto;
}

.header-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

</style>