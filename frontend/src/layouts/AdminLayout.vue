<template>
  <el-container class="admin-layout">
    <el-aside width="200px">
      <div class="logo">
        <img src="../assets/logo.png" alt="Buffalo Review" />
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="buffalo-menu"
      >
        <el-menu-item index="/admin/cycles">
          <el-icon><Calendar /></el-icon>
          <span>评估周期</span>
        </el-menu-item>
        <el-menu-item index="/admin/questionnaires">
          <el-icon><Document /></el-icon>
          <span>问卷管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/reviewers">
          <el-icon><User /></el-icon>
          <span>评估关系</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header>
        <div class="header-content">
          <span class="welcome-text">欢迎，<span class="username">{{ authStore.username }}</span></span>
          <el-button @click="handleLogout" type="danger" size="small" plain>退出登录</el-button>
        </div>
      </el-header>
      
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar, Document, User } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const activeMenu = computed(() => route.path)

const handleLogout = async () => {
  await authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}

/* Sidebar Styling */
.el-aside {
  background-color: var(--buffalo-black);
  border-right: none;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1); /* Soft shadow for depth */
  z-index: 10;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #ffffff;
  /* Replaced harsh border with subtle gold accent shadow */
  box-shadow: 0 4px 6px -1px rgba(197, 151, 76, 0.2); 
  z-index: 11;
}

.logo img {
  height: 28px;
  width: auto;
  transition: transform 0.3s ease;
}

.logo:hover img {
  transform: scale(1.05); /* Logo hover effect */
}

/* Menu Styling - refined */
.buffalo-menu {
  background-color: var(--buffalo-black);
  border-right: none;
  flex: 1;
  overflow-y: auto;
  padding-top: 10px;
}

:deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.7);
  margin: 4px 0;
  border-left: 3px solid transparent; /* Prepare for active border */
  transition: all 0.3s ease;
}

:deep(.el-menu-item:hover) {
  background-color: var(--buffalo-black-light) !important;
  color: #fff;
  padding-left: 23px; /* Subtle movement */
}

/* Active State High-End Design */
:deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(197, 151, 76, 0.15) 0%, rgba(26, 26, 26, 0) 100%);
  color: var(--buffalo-gold) !important;
  border-left: 3px solid var(--buffalo-gold);
  font-weight: 600;
}

:deep(.el-menu-item.is-active .el-icon) {
  color: var(--buffalo-gold);
}

/* Header Styling */
.el-header {
  height: 60px;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08); /* Minimalist shadow */
  display: flex;
  align-items: center;
  padding: 0 24px;
  z-index: 9;
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-text {
  color: var(--buffalo-grey);
  font-size: 14px;
  font-weight: 500;
}

.username {
  font-weight: 700;
  color: var(--buffalo-black);
  margin-left: 6px;
}

/* Main Content Area */
.el-main {
  background-color: var(--buffalo-bg);
  padding: 24px;
}
</style>
