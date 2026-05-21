<template>
  <el-container class="layout-container">
    <el-aside width="240px" class="sidebar">
      <div class="logo">
        <div class="logo-icon">
          <el-icon :size="28"><School /></el-icon>
        </div>
        <h2>学生管理系统</h2>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="sidebar-menu"
        background-color="transparent"
        text-color="#a0aec0"
        active-text-color="#ffffff"
      >
        <el-menu-item index="/dashboard" v-if="hasPermission(['admin', 'teacher', 'student'])">
          <el-icon><Odometer /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>

        <!-- Student Menu -->
        <el-menu-item index="/enrollment" v-if="hasPermission(['student'])">
          <el-icon><Collection /></el-icon>
          <span>选课管理</span>
        </el-menu-item>
        <el-menu-item index="/student-grades" v-if="hasPermission(['student'])">
          <el-icon><Trophy /></el-icon>
          <span>我的成绩</span>
        </el-menu-item>
        <el-menu-item index="/students" v-if="hasPermission(['admin', 'teacher'])">
          <el-icon><User /></el-icon>
          <span>学生管理</span>
        </el-menu-item>
        <el-menu-item index="/courses" v-if="hasPermission(['admin', 'teacher'])">
          <el-icon><Document /></el-icon>
          <span>课程管理</span>
        </el-menu-item>
        <el-menu-item index="/grades" v-if="hasPermission(['admin', 'teacher'])">
          <el-icon><Trophy /></el-icon>
          <span>成绩管理</span>
        </el-menu-item>
        <el-menu-item index="/attendance" v-if="hasPermission(['admin', 'teacher', 'student'])">
          <el-icon><Calendar /></el-icon>
          <span>考勤管理</span>
        </el-menu-item>
        <el-menu-item index="/reward" v-if="hasPermission(['admin', 'teacher', 'student'])">
          <el-icon><Medal /></el-icon>
          <span>奖励处分</span>
        </el-menu-item>
        <el-menu-item index="/parents" v-if="hasPermission(['admin', 'teacher'])">
          <el-icon><UserFilled /></el-icon>
          <span>家长管理</span>
        </el-menu-item>
        <el-menu-item index="/users" v-if="hasPermission(['admin'])">
          <el-icon><Setting /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/classes" v-if="hasPermission(['admin', 'teacher'])">
          <el-icon><OfficeBuilding /></el-icon>
          <span>班级管理</span>
        </el-menu-item>
        <el-menu-item index="/notifications" v-if="hasPermission(['admin', 'teacher'])">
          <el-icon><Bell /></el-icon>
          <span>通知管理</span>
        </el-menu-item>
        <!-- Parent Menu -->
        <el-menu-item index="/parent-dashboard" v-if="hasPermission(['parent'])">
          <el-icon><Odometer /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/parent-student" v-if="hasPermission(['parent'])">
          <el-icon><User /></el-icon>
          <span>学生信息</span>
        </el-menu-item>
        <el-menu-item index="/parent-grades" v-if="hasPermission(['parent'])">
          <el-icon><Trophy /></el-icon>
          <span>成绩查询</span>
        </el-menu-item>
        <el-menu-item index="/parent-attendance" v-if="hasPermission(['parent'])">
          <el-icon><Calendar /></el-icon>
          <span>考勤记录</span>
        </el-menu-item>
        <el-menu-item index="/parent-rewards" v-if="hasPermission(['parent'])">
          <el-icon><Medal /></el-icon>
          <span>奖励处分</span>
        </el-menu-item>
        <el-menu-item index="/parent-notifications" v-if="hasPermission(['parent'])">
          <el-icon><Bell /></el-icon>
          <span>我的通知</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <div class="welcome-info">
            <el-icon class="welcome-icon"><UserFilled /></el-icon>
            <span class="welcome-text">欢迎，<strong>{{ userStore.username }}</strong></span>
          </div>
        </div>
        <div class="header-right">
          <el-button 
            type="danger" 
            size="default" 
            :icon="SwitchButton"
            @click="handleLogout"
            class="logout-btn"
          >
            退出登录
          </el-button>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { SwitchButton, School, OfficeBuilding, Odometer, User, Trophy, Calendar, Medal, Bell } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const hasPermission = (roles) => {
  return roles.includes(userStore.role)
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    userStore.clearUser()
    router.push('/login')
  } catch {
    // 用户取消
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
  background: #0f172a;
}

.sidebar {
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 50%, #1e293b 100%);
  overflow: hidden;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.3);
  position: relative;
  border-right: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml,<svg width="100" height="100" xmlns="http://www.w3.org/2000/svg"><defs><pattern id="grid" width="20" height="20" patternUnits="userSpaceOnUse"><path d="M 20 0 L 0 0 0 20" fill="none" stroke="rgba(255,255,255,0.03)" stroke-width="1"/></pattern></defs><rect width="100" height="100" fill="url(%23grid)"/></svg>');
  opacity: 0.5;
  pointer-events: none;
}

.logo {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  color: white;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  position: relative;
  z-index: 1;
}

.logo-icon {
  margin-right: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 10px;
  transition: all 0.3s ease;
}

.logo:hover .logo-icon {
  background: rgba(255, 255, 255, 0.25);
  transform: scale(1.05);
}

.logo h2 {
  font-size: 20px;
  margin: 0;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.sidebar-menu {
  border: none;
  height: calc(100vh - 70px);
  padding: 12px 0;
  position: relative;
  z-index: 1;
}

.sidebar-menu :deep(.el-menu-item) {
  margin: 4px 12px;
  border-radius: 10px;
  height: 48px;
  line-height: 48px;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.sidebar-menu :deep(.el-menu-item::before) {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: #f59e0b;
  transform: scaleY(0);
  transition: transform 0.3s ease;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1) !important;
  transform: translateX(4px);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: rgba(255, 255, 255, 0.15) !important;
  color: #ffffff !important;
  font-weight: 600;
}

.sidebar-menu :deep(.el-menu-item.is-active::before) {
  transform: scaleY(1);
}

.sidebar-menu :deep(.el-menu-item .el-icon) {
  margin-right: 12px;
  font-size: 18px;
}

.header {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  height: 70px;
}

.header-left {
  display: flex;
  align-items: center;
}

.welcome-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.welcome-icon {
  color: #f59e0b;
  font-size: 20px;
}

.welcome-text {
  color: #cbd5e1;
  font-size: 15px;
}

.welcome-text strong {
  color: #f1f5f9;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
}

.logout-btn {
  border-radius: 8px;
  padding: 10px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.logout-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

.main-content {
  background: #0f172a;
  padding: 24px;
  min-height: calc(100vh - 70px);
  overflow-y: auto;
}

/* 滚动条样式 */
.main-content::-webkit-scrollbar {
  width: 8px;
}

.main-content::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

.main-content::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 4px;
}

.main-content::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>

