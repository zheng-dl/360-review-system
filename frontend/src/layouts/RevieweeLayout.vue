<template>
  <el-container class="reviewee-layout">
    <el-header>
      <div class="header-content">
        <div class="logo-area">
          <img src="../assets/logo.png" alt="Buffalo Review" class="logo-img" />
          <span class="divider">|</span>
          <span class="page-title">我的评估报告</span>
        </div>
        <div class="user-area">
          <span class="welcome-text">欢迎，<span class="username">{{ authStore.username }}</span></span>
          <el-button @click="handleLogout" type="danger" size="small" plain style="margin-left: 20px">
            退出登录
          </el-button>
        </div>
      </div>
    </el-header>
    
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const handleLogout = async () => {
  await authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.reviewee-layout {
  min-height: 100vh;
}

.el-header {
  background-color: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  border-bottom: 2px solid var(--buffalo-gold);
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo-area {
  display: flex;
  align-items: center;
}

.logo-img {
  height: 32px;
  width: auto;
}

.divider {
  margin: 0 15px;
  color: #ddd;
  font-size: 20px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  color: var(--buffalo-black);
}

.user-area {
  display: flex;
  align-items: center;
}

.welcome-text {
  color: var(--buffalo-grey);
  font-size: 14px;
}

.username {
  font-weight: bold;
  color: var(--buffalo-black);
  margin-left: 5px;
}

.el-main {
  background-color: var(--buffalo-bg);
  padding: 20px;
}
</style>
