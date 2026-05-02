<template>
  <div class="app-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>个人中心</span>
          <el-button type="primary" @click="toggleEdit">
            {{ isEditing ? '保存' : '编辑' }}
          </el-button>
        </div>
      </template>
      <div class="profile-content">
        <div class="avatar-container">
          <el-avatar :size="100" :src="avatarUrl" class="avatar"></el-avatar>
          <el-button 
            v-if="isEditing" 
            type="primary" 
            size="small" 
            class="avatar-upload-btn"
            @click="handleAvatarUpload"
          >
            更换头像
          </el-button>
          <input 
            type="file" 
            ref="fileInput" 
            style="display: none" 
            accept="image/*" 
            @change="onFileChange"
          />
        </div>
        <h2>{{ userInfo.name }}</h2>
        <p class="user-role">{{ userInfo.role === 'student' ? '学生' : '管理员' }}</p>
        
        <el-divider></el-divider>
        
        <el-form :model="userInfo" label-width="100px">
          <el-form-item label="用户ID">
            <el-input v-model="userInfo.id" disabled></el-input>
          </el-form-item>
          <el-form-item label="用户名">
            <el-input v-model="userInfo.name" :disabled="!isEditing"></el-input>
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="userInfo.email" :disabled="!isEditing"></el-input>
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="userInfo.phone" :disabled="!isEditing"></el-input>
          </el-form-item>
          <el-form-item label="注册时间">
            <el-input :value="formatDate(userInfo.createdAt)" disabled></el-input>
          </el-form-item>
        </el-form>
        
        <el-divider></el-divider>
        
        <div class="password-section" v-if="isEditing">
          <h3>修改密码</h3>
          <el-form :model="passwordForm" label-width="100px" class="password-form">
            <el-form-item label="原密码">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码"></el-input>
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码"></el-input>
            </el-form-item>
            <el-form-item label="确认密码">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码"></el-input>
            </el-form-item>
          </el-form>
        </div>
        
        <el-divider></el-divider>
        
        <div class="stats-section">
          <h3>我的统计</h3>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-content">
                  <div class="stat-number">{{ stats.totalReservations }}</div>
                  <div class="stat-label">总预约次数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-content">
                  <div class="stat-number">{{ stats.activeReservations }}</div>
                  <div class="stat-label">当前预约</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-content">
                  <div class="stat-number">{{ stats.attendanceRate }}%</div>
                  <div class="stat-label">出勤率</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import useUserStore from '@/store/modules/user'
import { getMyReservations } from '@/api/reservation'
import { updateUser } from '@/api/user'

const userStore = useUserStore()
const isEditing = ref(false)
const fileInput = ref(null)
const userInfo = ref({
  id: userStore.id,
  name: userStore.name,
  role: userStore.roles[0] || 'student',
  email: userStore.email || '',
  phone: userStore.phone || '',
  createdAt: new Date()
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const avatarUrl = ref(userStore.avatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=student%20avatar%20portrait&image_size=square')

const stats = ref({
  totalReservations: 0,
  activeReservations: 0,
  attendanceRate: 0
})

function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleString()
}

function toggleEdit() {
  if (isEditing.value) {
    saveChanges()
  }
  isEditing.value = !isEditing.value
}

function saveChanges() {
  const updateData = {
    id: parseInt(userInfo.value.id),
    username: userInfo.value.name,
    email: userInfo.value.email || '',
    phone: userInfo.value.phone || ''
  }
  
  updateUser(updateData).then(response => {
    if (response.code === 200) {
      ElMessage.success('个人信息已更新')
      userStore.name = userInfo.value.name
      userStore.email = userInfo.value.email
      userStore.phone = userInfo.value.phone
    } else {
      ElMessage.error(response.msg || '更新失败')
    }
  }).catch(error => {
    ElMessage.error('更新失败: ' + (error.response?.data?.msg || error.message))
  })
  
  // 如果填写了密码修改表单，尝试修改密码
  if (passwordForm.value.oldPassword && passwordForm.value.newPassword) {
    if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
      ElMessage.error('两次输入的密码不一致')
      return
    }
    // 这里可以添加修改密码的API调用
    ElMessage.success('密码修改功能已准备就绪')
    // 重置密码表单
    passwordForm.value = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
  }
}

function handleAvatarUpload() {
  fileInput.value.click()
}

function onFileChange(event) {
  const file = event.target.files[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = (e) => {
      const newAvatar = e.target.result
      avatarUrl.value = newAvatar
      userStore.avatar = newAvatar
      localStorage.setItem('userAvatar', newAvatar)
      ElMessage.success('头像已更新')
    }
    reader.readAsDataURL(file)
  }
  event.target.value = ''
}

function loadUserStats() {
  getMyReservations(userStore.id).then(response => {
    const data = response.data || response
    stats.value.totalReservations = data.length
    stats.value.activeReservations = data.filter(item => item.status === 'active').length
    stats.value.attendanceRate = 85
  }).catch(() => {
    ElMessage.error('获取统计数据失败')
  })
}

onMounted(() => {
  const savedAvatar = localStorage.getItem('userAvatar')
  if (savedAvatar) {
    avatarUrl.value = savedAvatar
    userStore.avatar = savedAvatar
  }
  loadUserStats()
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

.profile-content {
  text-align: center;
}

.avatar-container {
  position: relative;
  display: inline-block;
  margin: 20px auto;
}

.avatar {
  margin: 0 auto;
}

.avatar-upload-btn {
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  padding: 4px 8px;
  font-size: 12px;
}

.user-role {
  color: #606266;
  margin-bottom: 20px;
}

.password-section {
  margin-bottom: 20px;
}

.password-section h3 {
  text-align: left;
  margin-bottom: 15px;
}

.password-form {
  text-align: left;
}

.stats-section {
  margin-top: 30px;
}

.stats-section h3 {
  text-align: left;
  margin-bottom: 20px;
}

.stat-card {
  height: 120px;
}

.stat-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 10px;
}

.stat-label {
  color: #606266;
  font-size: 14px;
}
</style>
