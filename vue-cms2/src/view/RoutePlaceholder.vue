<script setup lang="ts">
defineProps<{
  title: string
}>()
</script>

<template>
  <div class="route-placeholder">
    <el-empty :description="`${title}页面开发中`"/>
  </div>
</template>

<style scoped>
.route-placeholder {
  align-items: center;
  display: flex;
  min-height: 360px;
  justify-content: center;
}
</style>
