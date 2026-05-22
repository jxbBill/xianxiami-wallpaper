<template>
  <el-upload
    class="image-uploader"
    :action="uploadUrl"
    :http-request="customUpload"
    :show-file-list="false"
    :auto-upload="true"
    :before-upload="beforeUpload"
    :on-error="handleError"
  >
    <img v-if="previewUrl || imageUrl" :src="previewUrl || imageUrl" class="avatar" />
    <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
  </el-upload>
</template>

<script setup>
import { ref, defineProps, defineEmits, computed, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { uploadFileService } from '@/api/uploadFile';

const emit = defineEmits(['update:imageUrl']);

// 新增：用于本地预览的 URL
const previewUrl = ref('');

// 支持的 props
const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  uploadUrl: {
    type: String,
    default: '/upload'
  },
  accept: {
    type: String,
    default: 'image/*'
  },
  maxSize: {
    type: Number,
    default: 5 * 1024 * 1024 // 默认最大 5MB
  },
  initialImageUrl: {  // 新增：初始头像 URL
    type: String,
    default: ''
  }
});
// 初始化 previewUrl
previewUrl.value = props.initialImageUrl;

// 监听 initialImageUrl 变化并同步到 previewUrl
watch(
  () => props.initialImageUrl,
  (newVal) => {
    previewUrl.value = newVal;
  },
  { immediate: true }
);

const imageUrl = computed(() => props.modelValue);

// 监听 modelValue 变化并同步到 previewUrl
watch(
  () => props.modelValue,
  (newVal) => {
    previewUrl.value = newVal;
  },
  { immediate: true }
);

// 上传前校验
const beforeUpload = (file) => {
  const fileName = file.name.toLowerCase();
  const isValidType = /\.(jpe?g|png|gif|webp)$/i.test(fileName);

  if (!isValidType) {
    ElMessage.error('只能上传图片文件');
    return false;
  }

  if (file.size > props.maxSize) {
    ElMessage.error('图片大小不能超过 5MB');
    return false;
  }

  // 设置本地预览
  const reader = new FileReader();
  reader.onload = (e) => {
    previewUrl.value = e.target.result;
  };
  reader.readAsDataURL(file);

  return true;
};

// 自定义上传逻辑（使用 fetch）
const customUpload = async (file) => {
  const formData = new FormData();
  formData.append('file', file.file);

  try {
    const res = await uploadFileService(formData);
    emit('update:imageUrl', res.data.url);
    ElMessage.success('图像上传成功');
  } catch (error) {
    console.error('上传失败:', error);
    ElMessage.error('图像上传失败，请重试');
  }
};

// 错误处理
const handleError = () => {
  ElMessage.error('图片上传出错');
};

// 清除预览图
const clearPreview = () => {
  previewUrl.value = '';
};

// 暴露方法给父组件调用
defineExpose({ clearPreview });
</script>

<style scoped>
.image-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 200px;
  height: 200px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.image-uploader .el-upload:hover {
  border-color: #409EFF;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  max-width: 150px; /* 设置最大宽度 */
  max-height: 150px; /* 设置最大高度 */
}
</style>