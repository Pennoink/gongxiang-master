<template>
  <div class="app-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>系统通知</span>
          <el-button type="primary" @click="markAllAsRead">
            全部标记为已读
          </el-button>
        </div>
      </template>
      <div class="notifications-list">
        <el-empty v-if="notifications.length === 0" description="暂无通知"></el-empty>
        <el-timeline v-else>
          <el-timeline-item
            v-for="notification in notifications"
            :key="notification.id"
            :timestamp="formatDate(notification.createdAt)"
            :type="notification.isRead ? 'info' : 'primary'"
          >
            <el-card :class="{ 'unread': !notification.isRead }">
              <div class="notification-header">
                <h3>{{ notification.title }}</h3>
                <span class="notification-type">{{ getNotificationType(notification.type) }}</span>
              </div>
              <div class="notification-content">
                {{ notification.content }}
              </div>
              <div class="notification-actions">
                <el-button
                  v-if="!notification.isRead"
                  type="primary"
                  size="small"
                  @click="markNotificationAsRead(notification.id)"
                >
                  标记为已读
                </el-button>
                <el-button
                  type="danger"
                  size="small"
                  @click="deleteNotification(notification.id)"
                >
                  删除
                </el-button>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import useUserStore from '@/store/modules/user'
import { getNotifications, markAsRead as apiMarkAsRead, deleteNotification as apiDeleteNotification } from '@/api/notification'

const userStore = useUserStore()
const notifications = ref([])

function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleString()
}

function getNotificationType(type) {
  const typeMap = {
    reservation: '预约通知',
    system: '系统通知'
  }
  return typeMap[type] || type
}

function loadNotifications() {
  getNotifications(userStore.id).then(response => {
    const data = response.data || response
    notifications.value = data
  }).catch(() => {
    ElMessage.error('获取通知失败')
  })
}

function markNotificationAsRead(notificationId) {
  apiMarkAsRead(notificationId).then(() => {
    ElMessage.success('标记成功')
    loadNotifications()
  }).catch(() => {
    ElMessage.error('标记失败')
  })
}

function markAllAsRead() {
  notifications.value.forEach(notification => {
    if (!notification.isRead) {
      markNotificationAsRead(notification.id)
    }
  })
  ElMessage.success('全部标记为已读')
  loadNotifications()
}

function deleteNotification(notificationId) {
  apiDeleteNotification(notificationId).then(() => {
    ElMessage.success('删除成功')
    loadNotifications()
  }).catch(() => {
    ElMessage.error('删除失败')
  })
}

onMounted(() => {
  loadNotifications()
})
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notifications-list {
  margin-top: 20px;
}

.unread {
  border-left: 4px solid #409EFF;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.notification-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: bold;
}

.notification-type {
  font-size: 12px;
  color: #909399;
  background-color: #f0f9eb;
  padding: 2px 8px;
  border-radius: 10px;
}

.notification-content {
  margin-bottom: 15px;
  line-height: 1.5;
}

.notification-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>