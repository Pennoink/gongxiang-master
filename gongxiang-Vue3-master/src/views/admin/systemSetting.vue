<template>
  <div class="system-setting">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>系统设置</span>
        </div>
      </template>
      
      <el-form :model="settings" label-width="150px" v-loading="loading">
        <el-form-item label="预约最小时长（分钟）">
          <el-input-number
            v-model="settings.minReservationDuration"
            :min="15"
            :max="360"
            :step="15"
            style="width: 200px"
          />
          <span class="form-hint">预约的最短时长，单位为分钟</span>
        </el-form-item>
        
        <el-form-item label="预约最大时长（分钟）">
          <el-input-number
            v-model="settings.maxReservationDuration"
            :min="30"
            :max="720"
            :step="30"
            style="width: 200px"
          />
          <span class="form-hint">预约的最长时长，单位为分钟</span>
        </el-form-item>
        
        <el-form-item label="预约开始时间">
          <el-time-select
            v-model="settings.reservationStartTime"
            start="06:00"
            step="00:30"
            end="22:00"
            style="width: 200px"
          />
          <span class="form-hint">每天可开始预约的最早时间</span>
        </el-form-item>
        
        <el-form-item label="预约结束时间">
          <el-time-select
            v-model="settings.reservationEndTime"
            start="06:30"
            step="00:30"
            end="23:00"
            style="width: 200px"
          />
          <span class="form-hint">每天可结束预约的最晚时间</span>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="saveSettings" :loading="saving">保存设置</el-button>
          <el-button @click="loadSettings">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getSystemSettings, updateSystemSettings } from '@/api/systemSetting'

const settings = ref({
  minReservationDuration: 30,
  maxReservationDuration: 360,
  reservationStartTime: '08:00',
  reservationEndTime: '22:00'
})

const loading = ref(false)
const saving = ref(false)

function loadSettings() {
  loading.value = true
  getSystemSettings().then(response => {
    if (response.code === 200) {
      const data = response.data || response
      settings.value = {
        minReservationDuration: data.minReservationDuration || 30,
        maxReservationDuration: data.maxReservationDuration || 360,
        reservationStartTime: data.reservationStartTime || '08:00',
        reservationEndTime: data.reservationEndTime || '22:00'
      }
    }
  }).catch(() => {
    ElMessage.error('获取系统设置失败')
  }).finally(() => {
    loading.value = false
  })
}

function saveSettings() {
  saving.value = true
  updateSystemSettings(settings.value).then(response => {
    if (response.code === 200) {
      ElMessage.success('系统设置更新成功')
    } else {
      ElMessage.error(response.msg || '更新失败')
    }
  }).catch(() => {
    ElMessage.error('更新系统设置失败')
  }).finally(() => {
    saving.value = false
  })
}

onMounted(() => {
  loadSettings()
})
</script>

<style scoped>
.system-setting {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-hint {
  margin-left: 10px;
  font-size: 12px;
  color: #909399;
}
</style>