<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ roomCount }}</div>
            <div class="stat-label">自习室数量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ seatCount }}</div>
            <div class="stat-label">座位数量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ userCount }}</div>
            <div class="stat-label">用户数量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ reservationCount }}</div>
            <div class="stat-label">预约数量</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>欢迎使用共享自习室预约与管理系统</span>
            </div>
          </template>
          <p>请使用左侧菜单进行管理操作</p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listStudyRoom } from '@/api/studyRoom'
import { listSeat } from '@/api/seat'
import { listUser } from '@/api/user'
import { listReservation } from '@/api/reservation'

const roomCount = ref(0)
const seatCount = ref(0)
const userCount = ref(0)
const reservationCount = ref(0)

onMounted(() => {
  loadStats()
})

async function loadStats() {
  try {
    const roomsRes = await listStudyRoom({ pageNum: 1, pageSize: 1000 })
    roomCount.value = (roomsRes.data || roomsRes || []).length || 0
    
    const seatsRes = await listSeat({ pageNum: 1, pageSize: 1000 })
    seatCount.value = (seatsRes.data || seatsRes || []).length || 0
    
    const usersRes = await listUser({ pageNum: 1, pageSize: 1000 })
    userCount.value = (usersRes.data || usersRes || []).length || 0
    
    const reservationsRes = await listReservation({ pageNum: 1, pageSize: 1000 })
    reservationCount.value = (reservationsRes.data || reservationsRes || []).length || 0
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}
</script>

<style scoped>
.dashboard {
  padding: 0;
}
.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}
.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
.stat-content {
  text-align: center;
  padding: 20px 0;
}
.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 10px;
}
.stat-label {
  font-size: 16px;
  color: #666;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>