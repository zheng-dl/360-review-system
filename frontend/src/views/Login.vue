<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="login-logo">
          <img src="../assets/logo.png" alt="Buffalo Review" />
        </div>
        <h3 class="login-subtitle">360° 环评系统</h3>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" @submit.prevent="handleLogin">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
            :prefix-icon="Lock"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
            style="width: 100%"
            class="login-btn"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      await authStore.login(form)
      ElMessage.success('登录成功')
      
      if (authStore.isAdmin) {
        router.push('/admin')
      } else {
        router.push('/reviewee')
      }
    } catch (error) {
      console.error('Login failed:', error)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: var(--buffalo-black);
  background-image: radial-gradient(#333 1px, transparent 1px);
  background-size: 20px 20px;
}

.login-card {
  width: 420px;
  border: none;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
}

.login-card :deep(.el-card__header) {
  text-align: center;
  background-color: #fff;
  border-bottom: 2px solid var(--buffalo-gold);
  padding-bottom: 0;
}

.login-logo img {
  height: 50px;
  width: auto;
  margin-bottom: 10px;
}

.login-subtitle {
  margin: 0 0 15px 0;
  color: var(--buffalo-grey);
  font-weight: normal;
  font-size: 16px;
}

.login-btn {
  font-weight: bold;
  letter-spacing: 2px;
}
</style>
