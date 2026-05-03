<template>
  <div class="admin-layout">
    <div class="admin-sidebar">
      <div class="sidebar-header">
        <h3>自习室管理</h3>
      </div>
      <div class="admin-menu">
        <div 
          v-for="item in menuList" 
          :key="item.path"
          :class="['menu-item', { active: isActive(item.path) }]"
          @click="navigateTo(item.path)"
        >
          <span>{{ item.title }}</span>
        </div>
      </div>
      <div class="sidebar-footer">
        <button class="logout-button" @click="handleLogout">退出登录</button>
      </div>
    </div>
    <div class="admin-main">
      <div class="admin-header">
        <h2>自习室预约管理系统 - 管理后台</h2>
        <div class="user-info">
          <span>欢迎，管理员</span>
        </div>
      </div>
      <div class="admin-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import useUserStore from '@/store/modules/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const menuList = [
  { path: '/admin/dashboard', title: '控制台' },
  { path: '/admin/roomManage', title: '自习室管理' },
  { path: '/admin/seatManage', title: '座位管理' },
  { path: '/admin/userManage', title: '用户管理' },
  { path: '/admin/reservationManage', title: '预约管理' },
  { path: '/admin/ratingManage', title: '评价管理' },
  { path: '/admin/statistics', title: '统计分析' },
  { path: '/admin/sendNotification', title: '发送通知' },
  { path: '/admin/systemSetting', title: '系统设置' }
]

function isActive(path) {
  return route.path === path
}

function navigateTo(path) {
  router.push(path)
}

function handleLogout() {
  userStore.logOut().then(() => {
    router.push('/admin/login')
  })
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
}
.admin-sidebar {
  width: 220px;
  background-color: #304156;
  display: flex;
  flex-direction: column;
}
.sidebar-header {
  padding: 20px;
  color: white;
  text-align: center;
  border-bottom: 1px solid #4a5564;
}
.sidebar-header h3 {
  margin: 0;
}
.admin-menu {
  flex: 1;
}
.menu-item {
  padding: 15px 20px;
  color: white;
  cursor: pointer;
  border-bottom: 1px solid #4a5564;
  transition: all 0.3s;
}
.menu-item:hover {
  background-color: #4a5564;
}
.menu-item.active {
  background-color: #409eff;
}
.sidebar-footer {
  padding: 20px;
  border-top: 1px solid #4a5564;
}
.logout-button {
  width: 100%;
  padding: 8px;
  background-color: #f56c6c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
.admin-main {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.admin-header {
  background-color: white;
  padding: 15px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
}
.admin-header h2 {
  margin: 0;
  font-size: 18px;
}
.admin-content {
  flex: 1;
  padding: 20px;
  background-color: #f5f7fa;
}
</style>