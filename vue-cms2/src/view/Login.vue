<template>
  <div class="login-container">
    <el-card class="login-form">
      <h2 class="title">CMS 管理系统</h2>
      <el-form
          ref="loginFormRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @submit.prevent="handleSubmit"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名"/>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              show-password
          />
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              native-type="submit"
              style="width: 100%"
              :loading="loading"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import {ref} from 'vue'
import type {FormInstance} from 'element-plus'
import {ElMessage} from 'element-plus'
import {login} from "@/http/login.ts";
import router, {registerDynamicRoutes, resetDynamicRoutes} from '@/router/index'
import {useUserStore} from "@/stores/user.ts";

// 如果需要路由跳转，可引入 useRouter
// import { useRouter } from 'vue-router'

const form = ref({
  username: '',
  password: ''
})

const rules = {
  username: [
    {required: true, message: '请输入用户名', trigger: 'blur'}
  ],
  password: [
    {required: true, message: '请输入密码', trigger: 'blur'},
    {min: 6, message: '密码不能少于6位', trigger: 'blur'}
  ]
}

const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const handleSubmit = () => {
  loginFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        // 登录请求
        const data: any = await login(form.value)
        if (data.code === 200 && data.data) {
          const userStore = useUserStore()
          resetDynamicRoutes()
          userStore.setToken(data.data.token)
          userStore.setUserInfo(data.data)
          registerDynamicRoutes(data.data.menuTree || [])
          router.push('/dashboard/welcome')
        }
      } catch (error: any) {
        const message = error?.response?.data?.message || error?.message || '登录失败，请检查用户名或密码'
        ElMessage.error(message)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>


<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f7fa;
}

.login-form {
  width: 400px;
  padding: 30px;
  border-radius: 10px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}
</style>
