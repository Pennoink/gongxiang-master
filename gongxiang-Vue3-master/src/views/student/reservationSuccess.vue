<template>
  <div class="success-container">
    <el-card class="success-card">
      <div class="success-content">
        <div class="success-icon">
          <el-icon color="#67c23a" :size="80"><SuccessFilled /></el-icon>
        </div>
        <h2 class="success-title">预约成功！</h2>
        <el-descriptions :column="1" border class="reservation-info">
          <el-descriptions-item label="自习室">{{ route.query.roomName }}</el-descriptions-item>
          <el-descriptions-item label="座位号">{{ route.query.seatNumber }}</el-descriptions-item>
          <el-descriptions-item label="预约日期">{{ formatDate(route.query.date) }}</el-descriptions-item>
          <el-descriptions-item label="预约时间段">{{ route.query.startTime }} - {{ route.query.endTime }}</el-descriptions-item>
        </el-descriptions>
        <div class="tips">
          <h4>温馨提示：</h4>
          <ul>
            <li>请在预约时间段内到达自习室</li>
            <li>请携带有效证件以便核验</li>
            <li>如需取消预约，请提前取消</li>
            <li>遵守自习室规定，保持安静</li>
          </ul>
        </div>
        <div class="actions">
          <el-button type="primary" @click="goToMyReservations">查看我的预约</el-button>
          <el-button @click="goToHome">返回首页</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleDateString()
}

function goToMyReservations() {
  router.push('/student/myReservations')
}

function goToHome() {
  router.push('/student/home')
}
</script>

<style scoped>
.success-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 200px);
  padding: 20px;
}
.success-card {
  max-width: 600px;
  width: 100%;
}
.success-content {
  text-align: center;
}
.success-icon {
  margin-bottom: 20px;
}
.success-title {
  font-size: 28px;
  color: #67c23a;
  margin-bottom: 30px;
}
.reservation-info {
  text-align: left;
  margin-bottom: 30px;
}
.tips {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  text-align: left;
  margin-bottom: 30px;
}
.tips h4 {
  margin-bottom: 10px;
}
.tips ul {
  margin: 0;
  padding-left: 20px;
}
.tips li {
  line-height: 1.8;
  color: #606266;
}
.actions {
  display: flex;
  justify-content: center;
  gap: 15px;
}
</style>
