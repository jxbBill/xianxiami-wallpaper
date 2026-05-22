<!-- GlobalImagePreview.vue -->
<template>
  <el-dialog v-model="dialogVisible" title="图片预览">
    <img :src="previewSrc" class="preview-image" />
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue';

const dialogVisible = ref(false);
const previewSrc = ref('');

const openPreview = (src) => {
  previewSrc.value = src;
  dialogVisible.value = true;
};

defineExpose({ openPreview });
</script>

<style scoped>
.preview-image {
  width: auto;
  height: auto;
  max-width: 100%;
  max-height: 80vh;
  display: block;
  margin: 0 auto;
}
</style>