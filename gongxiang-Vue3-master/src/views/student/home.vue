<template>
  <div class="app-container">
    <div class="filter-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索自习室名称或位置"
        prefix-icon="Search"
        clearable
        @keyup.enter="handleSearch"
      />
      <el-select v-model="sortBy" placeholder="排序方式" @change="handleSort">
        <el-option label="按名称排序" value="name" />
        <el-option label="按位置排序" value="location" />
        <el-option label="按座位数排序" value="capacity" />
        <el-option label="按占用率排序" value="occupancy" />
      </el-select>
      <el-select v-model="sortOrder" placeholder="排序顺序" @change="handleSort">
        <el-option label="升序" value="asc" />
        <el-option label="降序" value="desc" />
      </el-select>
      <el-button type="primary" icon="Refresh" @click="refreshData">刷新数据</el-button>
    </div>

    <div class="stats-bar">
      <el-statistic title="自习室总数" :value="roomList.length" suffix="个" />
      <el-statistic title="总座位数" :value="totalSeats" suffix="个" />
      <el-statistic title="可预约座位" :value="availableSeats" suffix="个" />
      <el-statistic title="总体占用率" :value="overallOccupancyRate" suffix="%" />
    </div>

    <el-row :gutter="20">
      <el-col :span="6" v-for="room in sortedRoomList" :key="room.id">
        <el-card class="room-card" shadow="hover" @click="selectRoom(room)">
          <template #header>
            <div class="card-header">
              <span>{{ room.name }}</span>
              <el-tag :type="room.status === 'open' ? 'success' : 'warning'">
                {{ room.status === 'open' ? '开放' : '关闭' }}
              </el-tag>
            </div>
          </template>
          <div class="room-info">
            <p><strong>位置：</strong>{{ room.location }}</p>
            <p><strong>总座位：</strong>{{ room.capacity }}个</p>
            <p class="room-rating">
              <strong>评分：</strong>
              <el-rate :value="getRoomRating(room.id)" disabled :max="5" />
              <span class="rating-score">{{ getRoomRating(room.id).toFixed(1) }}</span>
              <span class="rating-count">({{ getRoomRatingCount(room.id) }}条评价)</span>
            </p>
          </div>
          <div class="room-status">
            <div class="status-row">
              <span class="available">可预约：{{ getAvailableCount(room.id) }}</span>
              <span class="total">总座位：{{ getTotalCount(room.id) }}</span>
            </div>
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
          <div class="card-actions">
            <el-button size="small" type="primary" @click.stop="openRatingDialog(room)">评价自习室</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="seatDialogVisible" title="选择座位" width="900px" @close="handleSeatDialogClose">
      <div class="time-selector-header">
        <h4>请先选择预约日期和时间段</h4>
        <el-date-picker
          v-model="reservationDate"
          type="date"
          placeholder="选择日期"
          :disabled-date="disabledDate"
          @change="handleDateTimeChange"
          style="margin-right: 15px;"
        />
        <div class="time-slots-header">
          <el-time-select
            v-model="startTime"
            start="08:00"
            step="00:30"
            end="22:00"
            placeholder="开始时间"
            @change="handleDateTimeChange"
            style="margin-right: 10px;"
          />
          <span class="time-separator">至</span>
          <el-time-select
            v-model="endTime"
            start="08:30"
            step="00:30"
            end="22:30"
            placeholder="结束时间"
            :min-time="startTime"
            @change="handleDateTimeChange"
          />
        </div>
      </div>
      
      <div class="seat-layout">
        <div class="seat-grid">
          <div
            v-for="seat in currentRoomSeatList"
            :key="seat.id"
            class="seat-item"
            :class="{
              'seat-available': seat.status === 'available',
              'seat-occupied': seat.status === 'occupied',
              'seat-selected': selectedSeat && selectedSeat.id === seat.id,
              'seat-disabled': !canCheckAvailability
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
      
      <div class="selected-info" v-if="selectedSeat">
        <el-card class="selected-seat-card">
          <div class="selected-info-title">已选择座位</div>
          <div class="selected-info-content">
            <p><strong>自习室：</strong>{{ selectedRoom?.name }}</p>
            <p><strong>座位号：</strong>{{ selectedSeat.seat_number }}</p>
            <p><strong>预约日期：</strong>{{ reservationDate }}</p>
            <p><strong>时间段：</strong>{{ startTime }} - {{ endTime }}</p>
          </div>
        </el-card>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="seatDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="showConfirmDialog" :disabled="!canReserve">确认预约</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="confirmDialogVisible" title="预约确认" width="500px">
      <div class="confirm-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="自习室">{{ selectedRoom?.name }}</el-descriptions-item>
          <el-descriptions-item label="位置">{{ selectedRoom?.location }}</el-descriptions-item>
          <el-descriptions-item label="座位号">{{ selectedSeat?.seat_number }}</el-descriptions-item>
          <el-descriptions-item label="预约日期">{{ reservationDate }}</el-descriptions-item>
          <el-descriptions-item label="时间段">{{ startTime }} - {{ endTime }}</el-descriptions-item>
        </el-descriptions>
        <div class="confirm-tips">
          <el-alert
            title="温馨提示"
            type="info"
            :closable="false"
            show-icon
          >
            <ul>
              <li>请确认预约信息是否正确</li>
              <li>预约成功后可在"我的预约"中查看详情</li>
              <li>如需取消预约，请在预约开始前操作</li>
            </ul>
          </el-alert>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="confirmDialogVisible = false">返回修改</el-button>
          <el-button type="primary" @click="handleConfirmReserve">确认预约</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="ratingDialogVisible" title="评价自习室" width="500px">
      <div class="rating-content">
        <div class="rating-section">
          <label>总体评分</label>
          <el-rate v-model="ratingForm.rating" :max="5" show-text />
        </div>
        <div class="rating-section">
          <label>清洁度评分</label>
          <el-rate v-model="ratingForm.cleanlinessRating" :max="5" show-text />
        </div>
        <div class="rating-section">
          <label>噪音水平评分</label>
          <el-rate v-model="ratingForm.noiseLevel" :max="5" show-text />
          <span class="noise-hint">（1=安静，5=吵闹）</span>
        </div>
        <div class="rating-section">
          <label>评价内容</label>
          <el-input 
            v-model="ratingForm.comment" 
            type="textarea"
            :rows="4"
            placeholder="请输入您对自习室的评价..."
            maxlength="500"
            show-word-limit
          />
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="ratingDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitRating">提交评价</el-button>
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
import { listSeat, getSeatsByRoom, getSeatsAvailability } from '@/api/seat'
import { addReservation } from '@/api/reservation'
import { getRoomRatingSummary, createRoomRating } from '@/api/rating'
import useUserStore from '@/store/modules/user'
import request from '@/utils/request'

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
 * 预约确认对话框可见性
 */
const confirmDialogVisible = ref(false)

/**
 * 评分对话框可见性
 */
const ratingDialogVisible = ref(false)

/**
 * 评分表单
 */
const ratingForm = ref({
  rating: 5,
  cleanlinessRating: 5,
  noiseLevel: 1,
  comment: ''
})

/**
 * 自习室评分缓存
 */
const roomRatingCache = ref({})

/**
 * 当前评分的自习室ID
 */
const ratingRoomId = ref(null)

/**
 * 是否可以检查座位可用性（日期和时间都已选择）
 */
const canCheckAvailability = computed(() => {
  return reservationDate.value && startTime.value && endTime.value
})

/**
 * 搜索关键词
 */
const searchKeyword = ref('')

/**
 * 排序字段
 */
const sortBy = ref('name')

/**
 * 排序顺序
 */
const sortOrder = ref('asc')

/**
 * 总座位数
 */
const totalSeats = computed(() => {
  return allSeatList.value.length
})

/**
 * 可预约座位数
 */
const availableSeats = computed(() => {
  return allSeatList.value.filter(s => s.status === 'available').length
})

/**
 * 总体占用率
 */
const overallOccupancyRate = computed(() => {
  if (totalSeats.value === 0) return 0
  const occupied = totalSeats.value - availableSeats.value
  return Math.round((occupied / totalSeats.value) * 100)
})

/**
 * 搜索和排序后的自习室列表
 */
const sortedRoomList = computed(() => {
  let result = [...roomList.value]
  
  // 搜索过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(room => 
      room.name.toLowerCase().includes(keyword) || 
      room.location.toLowerCase().includes(keyword)
    )
  }
  
  // 排序
  result.sort((a, b) => {
    let comparison = 0
    switch (sortBy.value) {
      case 'name':
        comparison = a.name.localeCompare(b.name)
        break
      case 'location':
        comparison = a.location.localeCompare(b.location)
        break
      case 'capacity':
        comparison = a.capacity - b.capacity
        break
      case 'occupancy':
        const rateA = roomUsage.value[a.id]?.occupancyRate || 0
        const rateB = roomUsage.value[b.id]?.occupancyRate || 0
        comparison = rateA - rateB
        break
      default:
        comparison = a.id - b.id
    }
    return sortOrder.value === 'asc' ? comparison : -comparison
  })
  
  return result
})

/**
 * 自习室列表计算属性（兼容旧代码）
 */
const studyRoomList = computed(() => sortedRoomList.value)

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
 * 获取自习室总座位数
 * @param {number} roomId 自习室ID
 * @returns {number} 总座位数
 */
function getTotalCount(roomId) {
  const room = roomList.value.find(r => r.id === roomId)
  return room ? room.capacity : 0
}

/**
 * 获取自习室评分
 * @param {number} roomId 自习室ID
 * @returns {number} 评分
 */
function getRoomRating(roomId) {
  const ratingData = roomRatingCache.value[roomId]
  return ratingData ? ratingData.averageRating : 0
}

/**
 * 获取自习室评价数量
 * @param {number} roomId 自习室ID
 * @returns {number} 评价数量
 */
function getRoomRatingCount(roomId) {
  const ratingData = roomRatingCache.value[roomId]
  return ratingData ? ratingData.totalRatings : 0
}

/**
 * 加载自习室评分数据
 */
function loadRoomRatings() {
  roomList.value.forEach(room => {
    getRoomRatingSummary(room.id).then(response => {
      if (response.code === 200) {
        roomRatingCache.value[room.id] = response.data
      }
    })
  })
}

/**
 * 处理搜索
 */
function handleSearch() {
  // 搜索通过计算属性自动实现
}

/**
 * 处理排序
 */
function handleSort() {
  // 排序通过计算属性自动实现
}

/**
 * 刷新数据
 */
function refreshData() {
  loadRooms()
  loadAllSeats()
  ElMessage.success('数据已刷新')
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
      if (!canCheckAvailability.value) {
        ElMessage.warning('请先选择预约日期和时间段')
        return
      }
      if (seat.status === 'occupied') {
        ElMessage.warning('该座位在所选时间段已被预约')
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
  confirmDialogVisible.value = false
}

/**
     * 处理日期时间变化，刷新座位占用状态
     */
    function handleDateTimeChange() {
      if (!selectedRoom.value) {
        return
      }
      if (canCheckAvailability.value) {
        loadSeatsWithTimeRange(selectedRoom.value.id)
      } else {
        // 如果日期或时间不完整，加载默认座位列表
        loadSeats(selectedRoom.value.id)
      }
    }

/**
     * 根据时间段加载座位状态
     * @param {number} roomId 自习室ID
     */
    function loadSeatsWithTimeRange(roomId) {
      if (!reservationDate.value || !startTime.value || !endTime.value) {
        return
      }
      
      const dateRegex = /^\d{4}-\d{2}-\d{2}$/
      const timeRegex = /^\d{2}:\d{2}$/
      
      if (!dateRegex.test(reservationDate.value)) {
        console.warn('Invalid date format:', reservationDate.value)
        return
      }
      if (!timeRegex.test(startTime.value)) {
        console.warn('Invalid start time format:', startTime.value)
        return
      }
      if (!timeRegex.test(endTime.value)) {
        console.warn('Invalid end time format:', endTime.value)
        return
      }
      
      getSeatsAvailability(roomId, reservationDate.value, startTime.value, endTime.value)
        .then(response => {
          if (response.code === 200) {
            const data = response.data || response
            currentRoomSeatList.value = data.map(seat => ({
              ...seat,
              seat_number: seat.seatNumber || seat.seat_number,
              room_id: seat.studyRoom?.id || seat.room_id
            }))
          }
        }).catch((error) => {
          console.warn('Failed to load seats availability:', error)
          loadSeats(roomId)
        })
    }

/**
 * 显示预约确认对话框
 */
function showConfirmDialog() {
  if (!canReserve.value) {
    ElMessage.warning('请选择座位和时间段')
    return
  }
  confirmDialogVisible.value = true
}

/**
 * 处理确认预约
 */
function handleConfirmReserve() {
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
 * 打开评分对话框
 * @param {object} room 自习室对象
 */
function openRatingDialog(room) {
  ratingRoomId.value = room.id
  ratingForm.value = {
    rating: 5,
    cleanlinessRating: 5,
    noiseLevel: 1,
    comment: ''
  }
  ratingDialogVisible.value = true
}

/**
 * 处理提交评分
 */
function handleSubmitRating() {
  if (!ratingRoomId.value) {
    ElMessage.warning('请选择自习室')
    return
  }
  if (!userStore.id) {
    ElMessage.error('用户信息获取失败，请重新登录')
    return
  }

  const ratingData = {
    roomId: ratingRoomId.value,
    userId: userStore.id,
    userName: userStore.name,
    rating: ratingForm.value.rating,
    comment: ratingForm.value.comment,
    cleanlinessRating: ratingForm.value.cleanlinessRating,
    noiseLevel: ratingForm.value.noiseLevel
  }

  createRoomRating(ratingData).then(response => {
    if (response.code === 200) {
      ElMessage.success('评价成功')
      ratingDialogVisible.value = false
      // 更新评分缓存
      if (roomRatingCache.value[ratingRoomId.value]) {
        roomRatingCache.value[ratingRoomId.value].totalRatings++
        const currentAvg = roomRatingCache.value[ratingRoomId.value].averageRating
        const newAvg = ((currentAvg * (roomRatingCache.value[ratingRoomId.value].totalRatings - 1) + ratingForm.value.rating) / roomRatingCache.value[ratingRoomId.value].totalRatings)
        roomRatingCache.value[ratingRoomId.value].averageRating = newAvg
      } else {
        roomRatingCache.value[ratingRoomId.value] = {
          averageRating: ratingForm.value.rating,
          totalRatings: 1
        }
      }
    } else {
      ElMessage.error(response.msg || '评价失败')
    }
  }).catch(error => {
    ElMessage.error(error.msg || '评价失败')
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

/* 时间选择器头部样式 */
.time-selector-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.time-selector-header h4 {
  margin-bottom: 15px;
  font-size: 14px;
  color: #606266;
}

/* 时间槽头部样式 */
.time-slots-header {
  display: flex;
  align-items: center;
}

/* 时间分隔符样式 */
.time-separator {
  margin: 0 10px;
  color: #909399;
}

/* 禁用座位样式 */
.seat-disabled {
  opacity: 0.5;
  cursor: not-allowed !important;
}

/* 已选信息样式 */
.selected-info {
  margin-top: 20px;
}

.selected-seat-card {
  border: 1px solid #e4e7ed;
}

.selected-info-title {
  font-size: 14px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
}

.selected-info-content p {
  margin: 8px 0;
  font-size: 14px;
  color: #606266;
}

/* 确认对话框内容样式 */
.confirm-content {
  padding: 10px;
}

.confirm-tips {
  margin-top: 20px;
}

.confirm-tips ul {
  margin: 0;
  padding-left: 20px;
  font-size: 13px;
  color: #606266;
}

/* 过滤栏样式 */
.filter-bar {
  display: flex;
  gap: 15px;
  align-items: center;
  padding: 15px 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.filter-bar .el-input {
  width: 250px;
}

.filter-bar .el-select {
  width: 150px;
}

/* 统计栏样式 */
.stats-bar {
  display: flex;
  gap: 20px;
  padding: 20px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

/* 状态行样式 */
.status-row {
  display: flex;
  justify-content: space-between;
}

/* 总座位数样式 */
.total {
  color: #606266;
  font-weight: bold;
}

/* 评分样式 */
.room-rating {
  display: flex;
  align-items: center;
  gap: 5px;
  margin: 8px 0 !important;
}

.rating-score {
  font-weight: bold;
  color: #e6a23c;
  font-size: 14px;
}

.rating-count {
  color: #909399;
  font-size: 12px;
}

/* 卡片操作按钮 */
.card-actions {
  margin-top: 15px;
  text-align: right;
}

/* 评分对话框样式 */
.rating-content {
  padding: 10px;
}

.rating-section {
  margin-bottom: 20px;
}

.rating-section label {
  display: block;
  margin-bottom: 10px;
  font-weight: bold;
  color: #303133;
}

.noise-hint {
  font-size: 12px;
  color: #909399;
  margin-left: 10px;
}
</style>
