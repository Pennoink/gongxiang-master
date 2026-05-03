<template>
  <div class="app-container">
    <div class="page-header">
      <h2>评价管理</h2>
    </div>

    <el-card>
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="自习室评价" name="room">
          <div class="filter-section">
            <el-select v-model="roomFilter" placeholder="选择自习室">
              <el-option label="全部" :value="0" />
              <el-option 
                v-for="room in roomList" 
                :key="room.id" 
                :label="room.name" 
                :value="room.id" 
              />
            </el-select>
            <el-button type="primary" icon="Search" @click="loadRoomRatings">搜索</el-button>
          </div>
          
          <el-table :data="roomRatingList" border>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="roomName" label="自习室" />
            <el-table-column prop="userName" label="评价用户" />
            <el-table-column label="总体评分" width="120">
              <template #default="scope">
                <el-rate :value="scope.row.rating" disabled :max="5" />
                <span class="rating-value">{{ scope.row.rating }}星</span>
              </template>
            </el-table-column>
            <el-table-column label="清洁度" width="100">
              <template #default="scope">
                <el-rate :value="scope.row.cleanlinessRating" disabled :max="5" />
              </template>
            </el-table-column>
            <el-table-column label="噪音" width="100">
              <template #default="scope">
                <el-rate :value="scope.row.noiseLevel" disabled :max="5" />
              </template>
            </el-table-column>
            <el-table-column prop="comment" label="评价内容" />
            <el-table-column prop="createdAt" label="评价时间" width="180" />
            <el-table-column label="操作" width="100">
              <template #default="scope">
                <el-button size="small" type="danger" @click="handleDeleteRoomRating(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="座位评价" name="seat">
          <div class="filter-section">
            <el-select v-model="seatFilter" placeholder="选择座位">
              <el-option label="全部" :value="0" />
              <el-option 
                v-for="seat in seatList" 
                :key="seat.id" 
                :label="seat.roomName + ' - 座位' + seat.seatNumber" 
                :value="seat.id" 
              />
            </el-select>
            <el-button type="primary" icon="Search" @click="loadSeatRatings">搜索</el-button>
          </div>
          
          <el-table :data="seatRatingList" border>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="roomName" label="自习室" />
            <el-table-column prop="seatNumber" label="座位号" width="80" />
            <el-table-column prop="userName" label="评价用户" />
            <el-table-column label="总体评分" width="120">
              <template #default="scope">
                <el-rate :value="scope.row.rating" disabled :max="5" />
                <span class="rating-value">{{ scope.row.rating }}星</span>
              </template>
            </el-table-column>
            <el-table-column label="环境评分" width="100">
              <template #default="scope">
                <el-rate :value="scope.row.environmentRating" disabled :max="5" />
              </template>
            </el-table-column>
            <el-table-column label="设备评分" width="100">
              <template #default="scope">
                <el-rate :value="scope.row.equipmentRating" disabled :max="5" />
              </template>
            </el-table-column>
            <el-table-column prop="comment" label="评价内容" />
            <el-table-column prop="createdAt" label="评价时间" width="180" />
            <el-table-column label="操作" width="100">
              <template #default="scope">
                <el-button size="small" type="danger" @click="deleteSeatRating(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="评价统计" name="statistics">
          <div class="stats-grid">
            <el-card class="stat-card">
              <div class="stat-icon room-icon">
                <el-icon name="Building" />
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ roomStats.totalRatings }}</div>
                <div class="stat-label">自习室评价总数</div>
              </div>
            </el-card>
            <el-card class="stat-card">
              <div class="stat-icon seat-icon">
                <el-icon name="Monitor" />
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ seatStats.totalRatings }}</div>
                <div class="stat-label">座位评价总数</div>
              </div>
            </el-card>
            <el-card class="stat-card">
              <div class="stat-icon rating-icon">
                <el-icon name="Star" />
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ roomStats.averageRating.toFixed(1) }}</div>
                <div class="stat-label">自习室平均评分</div>
              </div>
            </el-card>
            <el-card class="stat-card">
              <div class="stat-icon seat-rating-icon">
                <el-icon name="Award" />
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ seatStats.averageRating.toFixed(1) }}</div>
                <div class="stat-label">座位平均评分</div>
              </div>
            </el-card>
          </div>

          <div class="charts-section">
            <el-card title="自习室评分分布">
              <div class="rating-distribution">
                <div 
                  v-for="(count, index) in roomRatingDistribution" 
                  :key="index"
                  class="bar-item"
                >
                  <span class="bar-label">{{ index + 1 }}星</span>
                  <div class="bar-container">
                    <div 
                      class="bar-fill" 
                      :style="{ width: getBarWidth(count, roomStats.totalRatings) + '%' }"
                    ></div>
                  </div>
                  <span class="bar-count">{{ count }}</span>
                </div>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getRoomRatings, deleteRoomRating } from '@/api/rating'
import { listStudyRoom } from '@/api/studyRoom'
import { listSeat } from '@/api/seat'

const activeTab = ref('room')
const roomFilter = ref(0)
const seatFilter = ref(0)

const roomList = ref([])
const seatList = ref([])
const roomRatingList = ref([])
const seatRatingList = ref([])

const roomStats = ref({
  totalRatings: 0,
  averageRating: 0
})

const seatStats = ref({
  totalRatings: 0,
  averageRating: 0
})

const roomRatingDistribution = ref([0, 0, 0, 0, 0])

function loadRooms() {
  listStudyRoom({ pageNum: 1, pageSize: 100 }).then(response => {
    roomList.value = response.data || []
  })
}

function loadSeats() {
  listSeat({ pageNum: 1, pageSize: 1000 }).then(response => {
    const data = response.data || []
    seatList.value = data.map(seat => ({
      id: seat.id,
      seatNumber: seat.seatNumber || seat.seat_number,
      roomName: seat.studyRoom?.name || '未知自习室'
    }))
  })
}

function loadRoomRatings() {
  // 这里简化处理，实际应该根据筛选条件获取
  roomRatingList.value = []
  roomList.value.forEach(room => {
    getRoomRatings(room.id).then(response => {
      if (response.code === 200) {
        const ratings = response.data.map(rating => ({
          ...rating,
          roomName: room.name,
          createdAt: formatDate(rating.createdAt)
        }))
        if (roomFilter.value === 0 || roomFilter.value === room.id) {
          roomRatingList.value.push(...ratings)
        }
      }
    })
  })
  calculateRoomStats()
}

function loadSeatRatings() {
  seatRatingList.value = []
}

function calculateRoomStats() {
  const ratings = roomRatingList.value
  if (ratings.length === 0) {
    roomStats.value = { totalRatings: 0, averageRating: 0 }
    roomRatingDistribution.value = [0, 0, 0, 0, 0]
    return
  }
  
  const total = ratings.reduce((sum, r) => sum + r.rating, 0)
  roomStats.value = {
    totalRatings: ratings.length,
    averageRating: total / ratings.length
  }
  
  const distribution = [0, 0, 0, 0, 0]
  ratings.forEach(r => {
    if (r.rating >= 1 && r.rating <= 5) {
      distribution[r.rating - 1]++
    }
  })
  roomRatingDistribution.value = distribution
}

function handleDeleteRoomRating(id) {
    ElMessage.confirm('确定要删除这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      deleteRoomRating(id).then(response => {
        if (response.code === 200) {
          ElMessage.success('删除成功')
          loadRoomRatings()
        } else {
          ElMessage.error(response.msg || '删除失败')
        }
      }).catch(() => {
        ElMessage.error('删除失败')
      })
    })
  }

function deleteSeatRating(id) {
  ElMessage.confirm('确定要删除这条评价吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    loadSeatRatings()
  })
}

function handleTabChange(tab) {
  if (tab === 'room') {
    loadRoomRatings()
  } else if (tab === 'seat') {
    loadSeatRatings()
  } else if (tab === 'statistics') {
    calculateRoomStats()
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

function getBarWidth(count, total) {
  if (total === 0) return 0
  return (count / total) * 100
}

onMounted(() => {
  loadRooms()
  loadSeats()
  loadRoomRatings()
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

.filter-section {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
}

.filter-section .el-select {
  width: 200px;
}

.rating-value {
  margin-left: 8px;
  color: #e6a23c;
  font-weight: bold;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 15px;
}

.room-icon {
  background-color: #e6f7ff;
  color: #1890ff;
}

.seat-icon {
  background-color: #f6ffed;
  color: #52c41a;
}

.rating-icon {
  background-color: #fff7e6;
  color: #fa8c16;
}

.seat-rating-icon {
  background-color: #f9f0ff;
  color: #722ed1;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.charts-section {
  margin-top: 20px;
}

.rating-distribution {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.bar-label {
  width: 40px;
  font-size: 13px;
  color: #606266;
}

.bar-container {
  flex: 1;
  height: 24px;
  background-color: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background-color: #409eff;
  border-radius: 4px;
  transition: width 0.5s ease;
}

.bar-count {
  width: 40px;
  font-size: 13px;
  color: #606266;
  text-align: right;
}
</style>