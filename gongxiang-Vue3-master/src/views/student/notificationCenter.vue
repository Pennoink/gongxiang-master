<template>
  <div class="app-container">
    <div class="page-header">
      <h2>消息中心</h2>
      <div class="header-actions">
        <el-button type="primary" icon="Refresh" @click="loadNotifications">刷新</el-button>
        <el-button icon="Trash" @click="clearAllRead">清空已读</el-button>
      </div>
    </div>

    <div class="notification-tabs">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all">
          <div class="notification-list">
            <el-card 
              v-for="notification in allNotifications" 
              :key="notification.id"
              class="notification-card"
              :class="{ 'unread': !notification.read }"
              @click="markAsRead(notification)"
            >
              <div class="notification-header">
                <span class="notification-title">{{ notification.title }}</span>
                <span class="notification-type" :class="notification.type">
                  {{ getTypeLabel(notification.type) }}
                </span>
              </div>
              <div class="notification-content">{{ notification.content }}</div>
              <div class="notification-footer">
                <span class="notification-time">{{ formatTime(notification.createdAt) }}</span>
                <span class="notification-status" v-if="notification.read">已读</span>
                <span class="notification-status unread" v-else>未读</span>
              </div>
            </el-card>
            <div v-if="allNotifications.length === 0" class="empty-state">
              <el-icon name="Bell" class="empty-icon" />
              <p>暂无消息通知</p>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="未读" name="unread">
          <div class="notification-list">
            <el-card 
              v-for="notification in unreadNotifications" 
              :key="notification.id"
              class="notification-card unread"
              @click="markAsRead(notification)"
            >
              <div class="notification-header">
                <span class="notification-title">{{ notification.title }}</span>
                <span class="notification-type" :class="notification.type">
                  {{ getTypeLabel(notification.type) }}
                </span>
              </div>
              <div class="notification-content">{{ notification.content }}</div>
              <div class="notification-footer">
                <span class="notification-time">{{ formatTime(notification.createdAt) }}</span>
                <span class="notification-status unread">未读</span>
              </div>
            </el-card>
            <div v-if="unreadNotifications.length === 0" class="empty-state">
              <el-icon name="Bell" class="empty-icon" />
              <p>暂无未读消息</p>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="预约提醒" name="reservation">
          <div class="notification-list">
            <el-card 
              v-for="notification in reservationNotifications" 
              :key="notification.id"
              class="notification-card"
              :class="{ 'unread': !notification.read }"
              @click="markAsRead(notification)"
            >
              <div class="notification-header">
                <span class="notification-title">{{ notification.title }}</span>
                <span class="notification-type reservation">预约相关</span>
              </div>
              <div class="notification-content">{{ notification.content }}</div>
              <div class="notification-footer">
                <span class="notification-time">{{ formatTime(notification.createdAt) }}</span>
                <span class="notification-status" v-if="notification.read">已读</span>
                <span class="notification-status unread" v-else>未读</span>
              </div>
            </el-card>
            <div v-if="reservationNotifications.length === 0" class="empty-state">
              <el-icon name="Calendar" class="empty-icon" />
              <p>暂无预约相关消息</p>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="系统通知" name="system">
          <div class="notification-list">
            <el-card 
              v-for="notification in systemNotifications" 
              :key="notification.id"
              class="notification-card"
              :class="{ 'unread': !notification.read }"
              @click="markAsRead(notification)"
            >
              <div class="notification-header">
                <span class="notification-title">{{ notification.title }}</span>
                <span class="notification-type system">系统通知</span>
              </div>
              <div class="notification-content">{{ notification.content }}</div>
              <div class="notification-footer">
                <span class="notification-time">{{ formatTime(notification.createdAt) }}</span>
                <span class="notification-status" v-if="notification.read">已读</span>
                <span class="notification-status unread" v-else>未读</span>
              </div>
            </el-card>
            <div v-if="systemNotifications.length === 0" class="empty-state">
              <el-icon name="Settings" class="empty-icon" />
              <p>暂无系统通知</p>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getNotifications, markNotificationAsRead, deleteNotification } from '@/api/notification'
import useUserStore from '@/store/modules/user'

const userStore = useUserStore()
const loading = ref(false)
const activeTab = ref('all')
const notifications = ref([])

const allNotifications = computed(() => notifications.value)

const unreadNotifications = computed(() => 
  notifications.value.filter(n => !n.read)
)

const reservationNotifications = computed(() => 
  notifications.value.filter(n => n.type === 'reservation' || n.type === 'reminder')
)

const systemNotifications = computed(() => 
  notifications.value.filter(n => n.type === 'system' || n.type === 'activity')
)

function loadNotifications() {
  if (!userStore.id) {
    ElMessage.error('用户信息获取失败')
    return
  }
  loading.value = true
  getNotifications(userStore.id).then(response => {
    if (response.code === 200) {
      notifications.value = response.data || []
    }
    loading.value = false
  }).catch(error => {
    ElMessage.error(error.msg || '获取通知失败')
    loading.value = false
  })
}

function markAsRead(notification) {
  if (!notification.read) {
    markNotificationAsRead(notification.id).then(response => {
      if (response.code === 200) {
        notification.read = true
      }
    })
  }
}

function clearAllRead() {
  const readNotifications = notifications.value.filter(n => n.read)
  if (readNotifications.length === 0) {
    ElMessage.info('没有已读消息可删除')
    return
  }
  
  ElMessage.confirm('确定要删除所有已读消息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    let deletedCount = 0
    readNotifications.forEach(n => {
      deleteNotification(n.id).then(() => {
        deletedCount++
        if (deletedCount === readNotifications.length) {
          loadNotifications()
          ElMessage.success('已删除所有已读消息')
        }
      })
    })
  })
}

function handleTabChange() {
}

function getTypeLabel(type) {
  const typeMap = {
    'reservation': '预约相关',
    'reminder': '提醒通知',
    'system': '系统通知',
    'activity': '活动通知'
  }
  return typeMap[type] || '其他'
}

function formatTime(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  
  if (diff < 60000) {
    return '刚刚'
  } else if (diff < 3600000) {
    return `${Math.floor(diff / 60000)}分钟前`
  } else if (diff < 86400000) {
    return `${Math.floor(diff / 3600000)}小时前`
  } else {
    return date.toLocaleDateString('zh-CN')
  }
}

onMounted(() => {
  loadNotifications()
})
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.notification-tabs {
  height: calc(100vh - 150px);
}

.notification-list {
  max-height: calc(100vh - 220px);
  overflow-y: auto;
  padding-right: 10px;
}

.notification-card {
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 4px solid transparent;
}

.notification-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.notification-card.unread {
  border-left-color: #409EFF;
  background: #f8fafc;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.notification-title {
  font-weight: bold;
  font-size: 15px;
  color: #303133;
}

.notification-type {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
}

.notification-type.reservation {
  background: #e6f7ff;
  color: #1890ff;
}

.notification-type.reminder {
  background: #fff7e6;
  color: #fa8c16;
}

.notification-type.system {
  background: #f6ffed;
  color: #52c41a;
}

.notification-type.activity {
  background: #f9f0ff;
  color: #722ed1;
}

.notification-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 10px;
}

.notification-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
}

.notification-status {
  padding: 2px 6px;
  border-radius: 4px;
  background: #e8f5e9;
  color: #4caf50;
}

.notification-status.unread {
  background: #ffebee;
  color: #f44336;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #909399;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  margin: 0;
  font-size: 14px;
}
</style>