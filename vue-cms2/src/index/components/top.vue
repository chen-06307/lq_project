<script setup lang="ts">
import {computed} from 'vue'
import {useUserStore} from '@/stores/user.ts'
import {resetDynamicRoutes} from '@/router'

const userStore = useUserStore()
const username = computed(() => userStore.userInfo?.username || '未知用户')

const handleLogout = () => {
  userStore.logout()
  resetDynamicRoutes()
  window.location.href = '/admin/login'
}
</script>

<template>
  <div class="top">
    <span class="username">{{ username }}</span>
    <el-button type="danger" size="small" @click="handleLogout">退出登录</el-button>
  </div>
</template>

<style scoped>
.top {
  width: 100%;
  min-height: 64px;
  flex-shrink: 0;
  box-sizing: border-box;
  border-bottom: 1px solid #e5e6eb;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 0 20px;
  gap: 12px;
}

.username {
  color: #333;
  font-size: 14px;
}
</style>
