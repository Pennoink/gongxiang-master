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
              <span class="notification-badge" v-if="unreadCount > 0">{{ unreadCount }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="home">首页</el-dropdown-item>
                <el-dropdown-item command="myReservations">我的预约</el-dropdown-item>
                <el-dropdown-item command="attendance">签到签退</el-dropdown-item>
                <el-dropdown-item command="notificationCenter">消息中心</el-dropdown-item>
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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import useUserStore from '@/store/modules/user'
import { getUnreadCount } from '@/api/notification'

const router = useRouter()
const userStore = useUserStore()
const unreadCount = ref(0)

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
  } else if (command === 'notificationCenter') {
    router.push('/student/notificationCenter')
  } else if (command === 'profile') {
    router.push('/student/profile')
  }
}

function loadUnreadCount() {
  if (!userStore.id) return
  getUnreadCount(userStore.id).then(response => {
    if (response.code === 200) {
      unreadCount.value = response.data || 0
    }
  }).catch(() => {
    unreadCount.value = 0
  })
}

onMounted(() => {
  loadUnreadCount()
  setInterval(loadUnreadCount, 60000)
})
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
  gap: 12px;
}

.username {
  font-size: 14px;
  margin-right: 8px;
}

.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
  position: relative;
}

.notification-badge {
  position: absolute;
  top: -2px;
  right: -6px;
  min-width: 18px;
  height: 18px;
  background-color: #f56c6c;
  color: white;
  font-size: 11px;
  font-weight: bold;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 5px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  border: 2px solid #409eff;
}
.student-main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}
</style>
