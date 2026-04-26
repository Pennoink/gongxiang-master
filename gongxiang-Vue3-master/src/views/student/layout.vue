<template>
  <div class="student-layout">
    <div class="student-header">
      <div class="header-content">
        <h2 class="logo">共享自习室预约系统</h2>
        <div class="user-info" v-if="userStore.name">
          <span class="username">{{ userStore.name }}</span>
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              <el-avatar :size="32" :src="userStore.avatar" />
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="home">首页</el-dropdown-item>
                <el-dropdown-item command="myReservations">我的预约</el-dropdown-item>
                <el-dropdown-item command="attendance">签到签退</el-dropdown-item>
                <el-dropdown-item command="notifications">系统通知</el-dropdown-item>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>
    <div class="student-main">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import useUserStore from '@/store/modules/user'

const router = useRouter()
const userStore = useUserStore()

function handleCommand(command) {
  if (command === 'logout') {
    userStore.logOut().then(() => {
      router.push('/student/login')
    })
  } else if (command === 'myReservations') {
    router.push('/student/myReservations')
  } else if (command === 'home') {
    router.push('/student/home')
  } else if (command === 'attendance') {
    router.push('/student/attendance')
  } else if (command === 'notifications') {
    router.push('/student/notifications')
  } else if (command === 'profile') {
    router.push('/student/profile')
  }
}
</script>

<style scoped>
.student-layout {
  min-height: 100vh;
  background-color: #f5f7fa;
}
.student-header {
  background-color: #409eff;
  color: white;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  max-width: 1200px;
  margin: 0 auto;
}
.logo {
  margin: 0;
  font-size: 20px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}
.username {
  font-size: 14px;
}
.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
}
.student-main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}
</style>
