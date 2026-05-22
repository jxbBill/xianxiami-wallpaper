<template>
  <div class="news-management">
    <el-card class="box-card">
    <h1>资讯管理</h1>

    <!-- 搜索和新增按钮 -->
    <div class="header-controls">
      <el-input
        v-model="searchTitle"
        placeholder="搜索资讯标题"
        clearable
        style="width: 200px; margin-right: 10px;"
      ></el-input>
      <el-input
        v-model="searchAuthor"
        placeholder="搜索发布人"
        clearable
        style="width: 200px; margin-right: 10px;"
      ></el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button type="success" @click="addNews">新增资讯</el-button>
    </div>

    <!-- 资讯列表 -->
    <el-table 
    :data="paginatedNews" 
    style="width: 100%; max-height: 480px; overflow-y: auto" border stripe @sort-change="handleSortChange">
      <el-table-column prop="id" label="ID" width="100"></el-table-column>
      <el-table-column prop="title" label="资讯标题" width="180"></el-table-column>
      <el-table-column prop="author" label="发布人" width="110"></el-table-column>
      <el-table-column prop="isRecommended" label="是否推荐" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.isRecommended ? 'success' : 'info'">
            {{ scope.row.isRecommended ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <!-- 修改为资讯状态 -->
      <el-table-column prop="articleStatus" label="资讯状态" width="90">
         <template #default="scope">
          <el-tag :type="scope.row.articleStatus === 'published' ? 'success' : 'warning'">
            {{ scope.row.articleStatus === 'published' ? '发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="阅读次数" width="150" sortable="custom"></el-table-column>
      <!-- 新增资讯内容列 -->
      <el-table-column prop="content" label="资讯内容" min-width="200" show-overflow-tooltip></el-table-column>
      <!-- 重新添加发布时间列，改为发布时间 -->
      <el-table-column prop="publishDate" label="发布时间" width="180" sortable="custom">
        <template #default="scope">
          {{ scope.row.publishDate ? new Date(scope.row.publishDate).toLocaleString() : 'N/A' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="170">
        <template #default="scope">
          <el-button size="small" @click="editNews(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteNews(scope.row.id)">删除</el-button>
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
      :total="total"
      background
      style="margin-top: 20px; justify-content: center; display: flex;"
    ></el-pagination>

    <!-- 新增/编辑资讯抽屉 -->
    <el-drawer
      v-model="dialogVisible"
      :title="isEditMode ? '编辑资讯' : '新增资讯'"
      size="50%" 
      direction="rtl"
      @close="resetForm"
    >
      <el-form
        :model="currentNews"
        :rules="formRules"
        ref="newsFormRef"
        label-width="120px"
      >
        <el-form-item label="资讯标题" prop="title">
          <el-input v-model="currentNews.title"></el-input>
        </el-form-item>
        <el-form-item label="是否推荐" prop="isRecommended">
          <el-switch v-model="currentNews.isRecommended"></el-switch>
        </el-form-item>

        <el-form-item label="资讯内容" prop="content">
          <div style="border: 1px solid #ccc; min-height: 400px; width: 100%;">
            <QuillEditor theme="snow" toolbar="full" v-model:content="currentNews.content" contentType="html" style="height: 400px;"></QuillEditor>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <!-- 修改按钮为草稿和发布 -->
          <el-button @click="saveNews('draft')">保存草稿</el-button>
          <el-button type="primary" @click="saveNews('published')">发布</el-button>
        </span>
      </template>
    </el-drawer>
  </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive, watch  } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { QuillEditor } from '@vueup/vue-quill';
import {getNoticeListService,addNoticeService,updateNoticeService,deleteNoticeService,searchNoticesWithoutPaginationService} from '@/api/notice';
import '@vueup/vue-quill/dist/vue-quill.snow.css';


// 分页功能
const currentPage = ref(1);
const pageSize = ref(10);

const paginatedNews = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return news.value.slice(start, end);
});

const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1; // 改变每页大小时回到第一页
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
};

// 排序功能
const handleSortChange = ({ prop, order }) => {
  if (prop === 'publishDate' || prop === 'viewCount') {
    news.value.sort((a, b) => {
      let aValue = a[prop];
      let bValue = b[prop];

      // 对于时间，确保是数字进行比较
      if (prop === 'publishDate') {
        aValue = new Date(aValue).getTime();
        bValue = new Date(bValue).getTime();
      }

      if (order === 'ascending') {
        return aValue - bValue;
      } else if (order === 'descending') {
        return bValue - aValue;
      } else {
        return 0; // 不排序
      }
    });
  }
};

// 对话框和表单
const dialogVisible = ref(false);
const isEditMode = ref(false);
const currentNews = ref({
  id: null,
  title: '',
  author: '',
  isRecommended: false,
  articleStatus: 'draft', // 新增时默认为草稿
  content: '', // 清空富文本内容
  viewCount: 0,
  publishDate: null, // 清空发布时间
});
const newsFormRef = ref(null);

const formRules = reactive({
  title: [{ required: true, message: '请输入资讯标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入资讯内容', trigger: 'blur' }],
});

const resetForm = () => {
  if (newsFormRef.value) {
    newsFormRef.value.resetFields();
  }
  currentNews.value = {
    id: null,
    title: '',
    author: '',
    isRecommended: false,
    articleStatus: 'draft', // 重置时默认为草稿
    content: '', // 清空富文本内容
    viewCount: 0,
    publishDate: null, // 清空发布时间
  };
};
const searchTitle = ref(''); // 搜索资讯标题
const searchAuthor = ref(''); // 搜索发布人
// 搜索功能
const handleSearch = () => {
  currentPage.value = 1; // 回到第一页
  fetchNews(); // 发送请求获取数据
};
watch(
  () => [searchTitle.value, searchAuthor.value],
  ([newTitle, newAuthor]) => {
    if (!newTitle && !newAuthor) {
      fetchNews(); // 当两个搜索框都为空时重新加载数据
    }
  }
);

// 修改 news 数据源
const news = ref([]); // 存储从接口获取的资讯数据
const total = ref(0); // 新增：存储总条目数
// 获取资讯数据
const fetchNews = async () => {
  let res;
  if(searchTitle.value || searchAuthor.value){
    const params = {
      title: searchTitle.value,
      author: searchAuthor.value,
    };
    res= await searchNoticesWithoutPaginationService(params);
  }else{
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
    };
    res = await getNoticeListService(params);
  }
    news.value = res.data.list.map(item => ({
      ...item,
      articleStatus: item.articleStatus === 1 ? 'published' : 'draft'
    }));// 将接口返回的数据赋值给 news
    total.value = res.data.total||0; // 设置总条目数用于分页
};

const addNews = () => {
  isEditMode.value = false;
  resetForm(); // 确保表单内容为空
  dialogVisible.value = true;
};

const editNews = async (row) => {
  isEditMode.value = true;
  // 深度拷贝，避免直接修改表格数据，并确保content是字符串
  currentNews.value = {
    ...row,
    content: row.content || '',
    articleStatus: row.articleStatus === 1 ? 'published' : 'draft'
  };
  dialogVisible.value = true;
};

// 修改 saveNews 函数以接收状态参数
const saveNews = async (articleStatus) => {
  newsFormRef.value.validate(async (valid) => {
    if (!valid) {     
      ElMessage.error('请检查表单填写！');
      return false;
    }
    let res;
    currentNews.value.articleStatus = articleStatus; // 设置状态为草稿或发布
    if (isEditMode.value) {
      // 编辑模式：调用 updateNoticeService
      res = await updateNoticeService(currentNews.value);
      ElMessage.success(res.errMsg||'资讯更新成功！');
    } else {
      // 新增模式：调用 addNoticeService
      res = await addNoticeService(currentNews.value);        
      ElMessage.success(res.errMsg|| '资讯添加成功！');        
    }
    dialogVisible.value = false;
    fetchNews(); // 刷新列表
  });
};

const deleteNews = (id) => {
  ElMessageBox.confirm('确定要删除这条资讯吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
          // 调用删除接口
     const res = await deleteNoticeService(id);
      ElMessage.success(res.errMsg||'删除成功！');
      fetchNews(); // 重新加载数据以更新分页和搜索结果
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

onMounted(() => {
  fetchNews();
});
</script>

<style scoped>
.news-management {
  padding: 10px;
  height: calc(100vh - 100px); /* 根据实际需求调整高度 */
  overflow-y: auto;
}

.header-controls {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

.el-pagination {
  justify-content: flex-end;
}

/* 可以根据需要调整表格和对话框的样式 */
/* 例如，让表格宽度自适应 */
.el-table {
  width: 100% !important;
}
</style>