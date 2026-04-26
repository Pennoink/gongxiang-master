<template>
  <div class="app-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>扫码签到与签退</span>
        </div>
      </template>
      <div class="attendance-form">
        <el-form :model="form" ref="formRef" label-width="100px">
          <el-form-item label="预约ID" prop="reservationId">
            <el-input v-model="form.reservationId" placeholder="请输入预约ID" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleCheckIn" :disabled="!form.reservationId">签到</el-button>
            <el-button type="warning" @click="handleCheckOut" :disabled="!form.reservationId">签退</el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="qrcode-section" v-if="qrcodeVisible">
          <h3>扫描二维码签到/签退</h3>
          <div class="qrcode-container">
            <img :src="qrcodeUrl" alt="签到二维码" />
          </div>
          <p>请使用手机扫描上方二维码进行签到或签退</p>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { checkIn, checkOut } from '@/api/attendance'

const form = ref({
  reservationId: ''
})

const qrcodeVisible = ref(false)
const qrcodeUrl = ref('')

function handleCheckIn() {
  checkIn(form.value.reservationId).then(response => {
    ElMessage.success('签到成功')
    resetForm()
  }).catch(() => {
    ElMessage.error('签到失败，请检查预约ID是否正确')
  })
}

function handleCheckOut() {
  checkOut(form.value.reservationId).then(response => {
    ElMessage.success('签退成功')
    resetForm()
  }).catch(() => {
    ElMessage.error('签退失败，请检查预约ID是否正确')
  })
}

function resetForm() {
  form.value.reservationId = ''
}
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

.attendance-form {
  margin-top: 20px;
}

.qrcode-section {
  margin-top: 30px;
  padding: 20px;
  border-top: 1px solid #eee;
  text-align: center;
}

.qrcode-container {
  margin: 20px 0;
  display: flex;
  justify-content: center;
}

.qrcode-container img {
  width: 200px;
  height: 200px;
}
</style>
