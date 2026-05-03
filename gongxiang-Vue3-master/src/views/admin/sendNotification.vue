<template>
  <div class="app-container">
    <div class="page-header">
      <h2>发送系统通知</h2>
    </div>

    <div class="notification-form">
      <el-card>
        <div class="send-type">
          <el-radio-group v-model="sendType" class="send-type-group">
            <el-radio label="all">发送给所有用户</el-radio>
            <el-radio label="selected">发送给指定用户</el-radio>
          </el-radio-group>
        </div>

        <el-form :model="form" label-width="80px" class="notification-form">
          <el-form-item label="通知标题" prop="title">
            <el-input 
              v-model="form.title" 
              placeholder="请输入通知标题"
              maxlength="50"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="通知内容" prop="content">
            <el-input 
              v-model="form.content" 
              type="textarea"
              placeholder="请输入通知内容"
              :rows="6"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item v-if="sendType === 'selected'" label="选择用户">
            <div class="user-select-container">
              <el-input 
                v-model="searchKeyword" 
                placeholder="搜索用户名"
                class="user-search-input"
              />
              <el-select 
                v-model="selectedUsers" 
                multiple 
                placeholder="请选择用户"
                class="user-select"
                :filterable="false"
              >
                <el-option 
                  v-for="user in filteredUsers" 
                  :key="user.id" 
                  :label="user.name + ' (' + user.email + ')'" 
                  :value="user.id" 
                />
              </el-select>
              <div class="selected-count">
                已选择 {{ selectedUsers.length }} 个用户
              </div>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="sendNotification" :loading="loading">
              发送通知
            </el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { sendNotificationToAll, sendNotificationToUsers } from '@/api/notification'
import { getUsers } from '@/api/user'

const sendType = ref('all')
const loading = ref(false)
const searchKeyword = ref('')
const selectedUsers = ref([])
const users = ref([])

const form = ref({
  title: '',
  content: ''
})

const filteredUsers = computed(() => {
  if (!searchKeyword.value) {
    return users.value
  }
  const keyword = searchKeyword.value.toLowerCase()
  return users.value.filter(user => 
    user.name.toLowerCase().includes(keyword) || 
    user.email.toLowerCase().includes(keyword)
  )
})

function loadUsers() {
  getUsers().then(response => {
    if (response.code === 200) {
      users.value = response.data || []
    }
  }).catch(() => {
    ElMessage.error('获取用户列表失败')
  })
}

function sendNotification() {
  if (!form.value.title.trim()) {
    ElMessage.warning('请输入通知标题')
    return
  }
  if (!form.value.content.trim()) {
    ElMessage.warning('请输入通知内容')
    return
  }

  if (sendType.value === 'selected' && selectedUsers.value.length === 0) {
    ElMessage.warning('请选择至少一个用户')
    return
  }

  loading.value = true
  
  if (sendType.value === 'all') {
    sendNotificationToAll(form.value).then(response => {
      if (response.code === 200) {
        ElMessage.success(`通知已发送给 ${response.data} 个用户`)
        resetForm()
      } else {
        ElMessage.error(response.msg || '发送失败')
      }
      loading.value = false
    }).catch(error => {
      ElMessage.error(error.msg || '发送失败')
      loading.value = false
    })
  } else {
    sendNotificationToUsers({
      title: form.value.title,
      content: form.value.content,
      userIds: selectedUsers.value
    }).then(response => {
      if (response.code === 200) {
        ElMessage.success(`通知已发送给 ${response.data} 个用户`)
        resetForm()
      } else {
        ElMessage.error(response.msg || '发送失败')
      }
      loading.value = false
    }).catch(error => {
      ElMessage.error(error.msg || '发送失败')
      loading.value = false
    })
  }
}

function resetForm() {
  form.value = {
    title: '',
    content: ''
  }
  selectedUsers.value = []
  searchKeyword.value = ''
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
}

.notification-form {
  max-width: 600px;
}

.send-type {
  margin-bottom: 20px;
}

.send-type-group {
  display: flex;
  gap: 30px;
}

.send-type-group .el-radio {
  font-size: 14px;
}

.user-select-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.user-search-input {
  width: 100%;
}

.user-select {
  width: 100%;
}

.selected-count {
  font-size: 13px;
  color: #606266;
  text-align: right;
}

.el-textarea {
  resize: none;
}
</style>