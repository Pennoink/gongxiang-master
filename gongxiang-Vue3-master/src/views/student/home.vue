<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="room in studyRoomList" :key="room.id">
        <el-card class="room-card" shadow="hover" @click="selectRoom(room)">
          <template #header>
            <div class="card-header">
              <span>{{ room.name }}</span>
              <el-tag type="success">
                开放
              </el-tag>
            </div>
          </template>
          <div class="room-info">
            <p><strong>位置：</strong>{{ room.location }}</p>
          </div>
          <div class="room-status">
            <span class="available">可预约：{{ getAvailableCount(room.id) }}</span>
            <div class="usage-info">
              <div class="progress-bar">
                <div 
                  class="progress-fill" 
                  :style="{ width: getOccupancyRate(room.id) + '%' }"
                  :class="getOccupancyClass(room.id)"
                ></div>
              </div>
              <span class="occupancy-rate">占用率：{{ getOccupancyRate(room.id) }}%</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="seatDialogVisible" title="选择座位" width="900px" @close="handleSeatDialogClose">
      <div class="seat-layout">
        <div class="seat-grid">
          <div
            v-for="seat in currentRoomSeatList"
            :key="seat.id"
            class="seat-item"
            :class="{
              'seat-available': seat.status === 'available',
              'seat-occupied': seat.status === 'occupied',
              'seat-selected': selectedSeat && selectedSeat.id === seat.id
            }"
            @click="handleSeatClick(seat)"
          >
            <span class="seat-number">{{ seat.seat_number }}</span>
            <span class="seat-status">{{ seat.status === 'available' ? '空闲' : '已预约' }}</span>
          </div>
        </div>
      </div>
      <div class="seat-legend">
        <span class="legend-item"><span class="legend-color available"></span> 可预约</span>
        <span class="legend-item"><span class="legend-color occupied"></span> 已预约</span>
        <span class="legend-item"><span class="legend-color selected"></span> 已选择</span>
      </div>
      <div class="time-selector" v-if="selectedSeat">
        <h4>选择预约时间段</h4>
        <el-date-picker
          v-model="reservationDate"
          type="date"
          placeholder="选择日期"
          :disabled-date="disabledDate"
          style="margin-bottom: 10px;"
        />
        <div class="time-slots">
          <el-time-select
            v-model="startTime"
            start="08:00"
            step="00:30"
            end="22:00"
            placeholder="开始时间"
            style="margin-right: 10px;"
          />
          <el-time-select
            v-model="endTime"
            start="08:30"
            step="00:30"
            end="22:30"
            placeholder="结束时间"
            :min-time="startTime"
          />
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="seatDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleReserve" :disabled="!canReserve">确认预约</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listStudyRoom, getStudyRoom, getRoomUsage } from '@/api/studyRoom'
import { listSeat, getSeatsByRoom } from '@/api/seat'
import { addReservation } from '@/api/reservation'
import useUserStore from '@/store/modules/user'

/**
 * 路由实例
 */
const router = useRouter()

/**
 * 自习室列表
 */
const roomList = ref([])

/**
 * 座位选择对话框可见性
 */
const seatDialogVisible = ref(false)

/**
 * 所有座位，用于统计可预约数量
 */
const allSeatList = ref([])

/**
 * 当前自习室座位，用于选择
 */
const currentRoomSeatList = ref([])

/**
 * 选中的座位
 */
const selectedSeat = ref(null)

/**
 * 选中的自习室
 */
const selectedRoom = ref(null)

/**
 * 预约日期
 */
const reservationDate = ref('')

/**
 * 开始时间
 */
const startTime = ref('')

/**
 * 结束时间
 */
const endTime = ref('')

/**
 * 用户存储
 */
const userStore = useUserStore()

/**
 * 自习室使用情况
 */
const roomUsage = ref({})

/**
 * 使用情况刷新定时器
 */
let usageRefreshInterval = null

/**
 * 自习室列表计算属性
 */
const studyRoomList = computed(() => roomList.value)

/**
 * 是否可以预约
 */
const canReserve = computed(() => {
  return selectedSeat.value && reservationDate.value && startTime.value && endTime.value
})

/**
 * 禁用日期函数
 * @param {Date} date 日期
 * @returns {boolean} 是否禁用
 */
function disabledDate(date) {
  return date < new Date(new Date().setHours(0, 0, 0, 0))
}

/**
 * 获取可预约座位数量
 * @param {number} roomId 自习室ID
 * @returns {number} 可预约座位数量
 */
function getAvailableCount(roomId) {
  const seats = allSeatList.value.filter(s => {
    const seatRoomId = s.studyRoom?.id || s.room_id
    return seatRoomId === roomId && s.status === 'available'
  })
  return seats.length
}

/**
 * 获取自习室占用率
 * @param {number} roomId 自习室ID
 * @returns {number} 占用率
 */
function getOccupancyRate(roomId) {
  const roomData = roomUsage.value[roomId]
  return roomData ? roomData.occupancyRate : 0
}

/**
 * 获取占用率对应的样式类
 * @param {number} roomId 自习室ID
 * @returns {string} 样式类名
 */
function getOccupancyClass(roomId) {
  const rate = getOccupancyRate(roomId)
  if (rate < 50) return 'low'
  if (rate < 80) return 'medium'
  return 'high'
}

/**
 * 选择自习室
 * @param {Object} room 自习室对象
 */
function selectRoom(room) {
  selectedRoom.value = room
  loadSeats(room.id)
  seatDialogVisible.value = true
}

/**
 * 加载座位数据
 * @param {number} roomId 自习室ID
 */
function loadSeats(roomId) {
  getSeatsByRoom(roomId).then(response => {
    const data = response.data || response
    // 转换座位数据结构，确保与前端兼容
    currentRoomSeatList.value = data.map(seat => ({
      ...seat,
      seat_number: seat.seatNumber || seat.seat_number,
      room_id: seat.studyRoom?.id || seat.room_id
    }))
  })
}

/**
 * 格式化日期为字符串
 * @param {Date} date 日期
 * @returns {string} 格式化后的日期字符串
 */
function formatDateToString(date) {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/**
 * 处理座位点击
 * @param {Object} seat 座位对象
 */
function handleSeatClick(seat) {
  if (seat.status === 'occupied') {
    ElMessage.warning('该座位已被预约')
    return
  }
  if (selectedSeat.value && selectedSeat.value.id === seat.id) {
    selectedSeat.value = null
  } else {
    selectedSeat.value = seat
  }
}

/**
 * 处理座位对话框关闭
 */
function handleSeatDialogClose() {
  selectedSeat.value = null
  reservationDate.value = ''
  startTime.value = ''
  endTime.value = ''
}

/**
 * 处理预约
 */
function handleReserve() {
  if (!canReserve.value) {
    ElMessage.warning('请选择座位和时间段')
    return
  }

  if (!userStore.id) {
    ElMessage.error('用户信息获取失败，请重新登录')
    return
  }

  const formattedDate = formatDateToString(reservationDate.value)

  const reservationData = {
    seatId: selectedSeat.value.id,
    userId: userStore.id,
    reservationDate: formattedDate,
    startTime: startTime.value,
    endTime: endTime.value,
    roomId: selectedRoom.value.id,
    roomName: selectedRoom.value.name,
    seatNumber: selectedSeat.value.seat_number
  }

  addReservation(reservationData).then(response => {
    if (response.code !== 200) {
      ElMessage.error(response.msg || '预约失败')
      return
    }
    const reservationResult = response.data || response
    ElMessage.success('预约成功')
    seatDialogVisible.value = false
    // 刷新座位数据
    loadAllSeats()
    router.push({
      path: '/student/reservation/success',
      query: {
        reservationId: reservationResult.id,
        roomName: selectedRoom.value.name,
        seatNumber: selectedSeat.value.seat_number,
        date: formattedDate,
        startTime: startTime.value,
        endTime: endTime.value
      }
    })
  }).catch(error => {
    ElMessage.error(error.msg || error.message || '预约失败，请稍后再试')
  })
}

/**
 * 获取自习室列表
 */
function getStudyRooms() {
  listStudyRoom({ pageNum: 1, pageSize: 100 }).then(response => {
    roomList.value = response.data || response
    if (roomList.value.length > 0) {
      loadAllSeats()
    }
  })
}

/**
 * 加载所有座位
 */
function loadAllSeats() {
  listSeat({ pageNum: 1, pageSize: 1000 }).then(response => {
    const data = response.data || response
    // 转换座位数据结构，确保与前端兼容
    allSeatList.value = data.map(seat => ({
      ...seat,
      seat_number: seat.seatNumber || seat.seat_number,
      room_id: seat.studyRoom?.id || seat.room_id
    }))
  })
}

/**
 * 加载自习室使用情况
 */
function loadRoomUsage() {
  getRoomUsage().then(response => {
    if (response.code === 200) {
      roomUsage.value = response.data || response
    }
  }).catch(() => {
    ElMessage.error('获取自习室使用情况失败')
  })
}

/**
 * 组件挂载时执行
 */
onMounted(() => {
  getStudyRooms()
  loadRoomUsage()
  // 每30秒刷新一次使用情况
  usageRefreshInterval = setInterval(loadRoomUsage, 30000)
})

/**
 * 组件卸载时执行
 */
onUnmounted(() => {
  // 清除定时刷新
  if (usageRefreshInterval) {
    clearInterval(usageRefreshInterval)
  }
})
</script>

<style scoped>
/* 自习室卡片样式 */
.room-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.3s;
}
.room-card:hover {
  transform: translateY(-5px);
}

/* 卡片头部样式 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 自习室信息样式 */
.room-info p {
  margin: 8px 0;
  font-size: 14px;
}

/* 自习室状态样式 */
.room-status {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #eee;
}

/* 可预约数量样式 */
.available {
  color: #67c23a;
  font-weight: bold;
  display: block;
  margin-bottom: 10px;
}

/* 使用情况样式 */
.usage-info {
  margin-top: 10px;
}

/* 进度条样式 */
.progress-bar {
  width: 100%;
  height: 8px;
  background-color: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 5px;
}

/* 进度填充样式 */
.progress-fill {
  height: 100%;
  transition: width 0.5s ease;
  border-radius: 4px;
}

/* 低占用率样式 */
.progress-fill.low {
  background-color: #67c23a;
}

/* 中占用率样式 */
.progress-fill.medium {
  background-color: #e6a23c;
}

/* 高占用率样式 */
.progress-fill.high {
  background-color: #f56c6c;
}

/* 占用率文本样式 */
.occupancy-rate {
  font-size: 12px;
  color: #606266;
  float: right;
}

/* 座位布局样式 */
.seat-layout {
  padding: 20px;
}

/* 座位网格样式 */
.seat-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 15px;
}

/* 座位项样式 */
.seat-item {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
}

/* 可预约座位样式 */
.seat-available {
  background-color: #f0f9eb;
  border: 2px solid #67c23a;
  color: #67c23a;
}

/* 已预约座位样式 */
.seat-occupied {
  background-color: #fef0f0;
  border: 2px solid #f56c6c;
  color: #f56c6c;
  cursor: not-allowed;
}

/* 已选择座位样式 */
.seat-selected {
  background-color: #409eff !important;
  border-color: #409eff !important;
  color: white !important;
}

/* 座位号样式 */
.seat-number {
  font-size: 18px;
  font-weight: bold;
}

/* 座位状态样式 */
.seat-status {
  font-size: 12px;
  margin-top: 5px;
}

/* 座位图例样式 */
.seat-legend {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

/* 图例项样式 */
.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 图例颜色样式 */
.legend-color {
  width: 20px;
  height: 20px;
  border-radius: 4px;
}

/* 可预约图例颜色 */
.legend-color.available {
  background-color: #f0f9eb;
  border: 2px solid #67c23a;
}

/* 已预约图例颜色 */
.legend-color.occupied {
  background-color: #fef0f0;
  border: 2px solid #f56c6c;
}

/* 已选择图例颜色 */
.legend-color.selected {
  background-color: #409eff;
  border: 2px solid #409eff;
}

/* 时间选择器样式 */
.time-selector {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

/* 时间选择器标题样式 */
.time-selector h4 {
  margin-bottom: 15px;
}

/* 时间槽样式 */
.time-slots {
  display: flex;
  justify-content: flex-start;
}
</style>
