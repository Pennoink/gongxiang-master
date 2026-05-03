<template>
  <div class="app-container">
    <div class="stats-section">
      <el-card class="stats-card">
        <div class="stats-grid">
          <div class="stat-item">
            <div class="stat-icon total">📊</div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalReservations }}</div>
              <div class="stat-label">总预约次数</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon active">✅</div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.activeReservations }}</div>
              <div class="stat-label">进行中</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon completed">✅</div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.completedReservations }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon duration">⏱️</div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalDurationHours }}</div>
              <div class="stat-label">累计时长(小时)</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon monthly">📅</div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.monthlyCount }}</div>
              <div class="stat-label">本月预约</div>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
      <el-form-item label="状态筛选">
        <el-select v-model="queryParams.status" placeholder="全部状态">
          <el-option label="全部" value="" />
          <el-option label="进行中" value="active" />
          <el-option label="已结束" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
      </el-form-item>
      <el-form-item label="预约日期">
        <el-date-picker
          v-model="queryParams.date"
          type="date"
          placeholder="选择日期"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="filteredReservationList">
      <el-table-column label="自习室" align="center">
        <template #default="scope">
          {{ scope.row.seat.studyRoom.name }}
        </template>
      </el-table-column>
      <el-table-column label="座位号" align="center">
        <template #default="scope">
          {{ scope.row.seat.seat_number }}
        </template>
      </el-table-column>
      <el-table-column label="预约日期" align="center" width="120">
        <template #default="scope">
          {{ formatDate(scope.row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column label="开始时间" align="center" width="100">
        <template #default="scope">
          {{ formatTime(scope.row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column label="结束时间" align="center" width="100">
        <template #default="scope">
          {{ formatTime(scope.row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column label="预约状态" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'active' ? 'primary' : 'info'">
            {{ scope.row.status === 'active' ? '正在进行' : '已结束' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button
            link
            type="primary"
            icon="View"
            @click="handleDetail(scope.row)"
          >详情</el-button>
          <el-button
            v-if="scope.row.status === 'active' && canModifyReservation(scope.row)"
            link
            type="warning"
            icon="Edit"
            @click="handleModify(scope.row)"
          >修改</el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            @click="handleCancel(scope.row)"
          >取消预约</el-button>
          <el-button
            v-if="scope.row.status === 'active'"
            link
            type="success"
            icon="Refresh"
            @click="handleRenew(scope.row)"
          >续约</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="filteredReservationList.length > 0"
      :total="filteredReservationList.length"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog v-model="detailDialogVisible" title="预约详情" width="500px">
      <div class="reservation-detail" v-if="currentReservation">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="自习室">{{ currentReservation.seat.studyRoom.name }}</el-descriptions-item>
          <el-descriptions-item label="座位号">{{ currentReservation.seat.seat_number }}</el-descriptions-item>
          <el-descriptions-item label="预约日期">{{ formatDate(currentReservation.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="时间段">{{ formatTime(currentReservation.startTime) }} - {{ formatTime(currentReservation.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="预约状态">
            <el-tag :type="currentReservation.status === 'active' ? 'primary' : 'info'">
              {{ currentReservation.status === 'active' ? '正在进行' : '已结束' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="renewDialogVisible" title="预约续约" width="500px">
      <el-form :model="renewForm" label-width="80px">
        <el-form-item label="当前结束时间">
          <el-date-picker
            v-model="renewForm.currentEndTime"
            type="datetime"
            disabled
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
          />
        </el-form-item>
        <el-form-item label="新结束时间" required>
          <el-date-picker
            v-model="renewForm.newEndTime"
            type="datetime"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
            :min="new Date().toISOString().slice(0, 16)"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="renewDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmRenew">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="modifyDialogVisible" title="修改预约" width="600px">
      <el-form :model="modifyForm" label-width="80px">
        <el-form-item label="预约日期" required>
          <el-date-picker
            v-model="modifyForm.reservationDate"
            type="date"
            placeholder="选择日期"
            :disabled-date="disabledModifyDate"
          />
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-time-select
            v-model="modifyForm.startTime"
            start="08:00"
            step="00:30"
            end="22:00"
            placeholder="开始时间"
          />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-time-select
            v-model="modifyForm.endTime"
            start="08:30"
            step="00:30"
            end="22:30"
            :min-time="modifyForm.startTime"
            placeholder="结束时间"
          />
        </el-form-item>
        <el-form-item label="更换座位">
          <el-select v-model="modifyForm.seatId" placeholder="不更换座位">
            <el-option 
              v-for="seat in availableSeats" 
              :key="seat.id" 
              :label="seat.seat_number" 
              :value="seat.id" 
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="modifyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmModify">确定修改</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { getMyReservations, cancelReservation, renewReservation, modifyReservation, getUserStatistics } from '@/api/reservation'
import { getSeatsByRoom } from '@/api/seat'
import useUserStore from '@/store/modules/user'

/**
 * 加载状态
 */
const loading = ref(false)

/**
 * 是否显示搜索
 */
const showSearch = ref(true)

/**
 * 预约列表
 */
const reservationList = ref([])

/**
 * 详情对话框可见性
 */
const detailDialogVisible = ref(false)

/**
 * 当前预约详情
 */
const currentReservation = ref(null)

/**
 * 续约对话框可见性
 */
const renewDialogVisible = ref(false)

/**
 * 续约表单
 */
const renewForm = ref({})

/**
 * 续约预约ID
 */
const renewReservationId = ref(null)

/**
 * 用户存储
 */
const userStore = useUserStore()

/**
 * 查询参数
 */
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  status: '',
  date: ''
})

/**
 * 统计数据
 */
const statistics = ref({
  totalReservations: 0,
  completedReservations: 0,
  activeReservations: 0,
  totalDurationMinutes: 0,
  totalDurationHours: 0,
  monthlyCount: 0
})

/**
 * 修改对话框可见性
 */
const modifyDialogVisible = ref(false)

/**
 * 修改表单
 */
const modifyForm = ref({
  reservationDate: '',
  startTime: '',
  endTime: '',
  seatId: null
})

/**
 * 修改预约ID
 */
const modifyReservationId = ref(null)

/**
 * 当前修改的预约信息
 */
const currentModifyReservation = ref(null)

/**
 * 可用座位列表（用于更换座位）
 */
const availableSeats = ref([])

/**
 * 总数
 */
const total = ref(0)

/**
 * 格式化日期
 * @param {Date} date 日期
 * @returns {string} 格式化后的日期
 */
function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleDateString()
}

/**
 * 格式化时间
 * @param {Date} date 日期
 * @returns {string} 格式化后的时间
 */
function formatTime(date) {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

/**
 * 获取预约列表
 */
function getList() {
  loading.value = true
  // 确保用户ID存在
  if (!userStore.id) {
    ElMessage.error('用户信息获取失败，请重新登录')
    loading.value = false
    return
  }
  getMyReservations(userStore.id).then(response => {
    const data = response.data || response
    // 处理座位和自习室数据字段兼容性
    reservationList.value = data.map(item => {
      if (item.seat) {
        // 处理座位字段
        item.seat = {
          ...item.seat,
          seat_number: item.seat.seatNumber || item.seat.seat_number
        }
        // 处理自习室字段
        if (item.seat.studyRoom) {
          item.seat.studyRoom = {
            ...item.seat.studyRoom
          }
        }
      }
      return item
    })
    total.value = reservationList.value.length
    loading.value = false
  }).catch(error => {
    ElMessage.error(error.msg || error.message || '获取预约记录失败')
    loading.value = false
  })
}

/**
 * 处理查询
 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/**
 * 重置查询
 */
function resetQuery() {
  handleQuery()
}

/**
 * 处理详情查看
 * @param {Object} row 预约记录
 */
function handleDetail(row) {
  // 确保详情数据也有正确的字段
  const detailData = { ...row }
  if (detailData.seat) {
    detailData.seat = {
      ...detailData.seat,
      seat_number: detailData.seat.seatNumber || detailData.seat.seat_number
    }
    if (detailData.seat.studyRoom) {
      detailData.seat.studyRoom = {
        ...detailData.seat.studyRoom
      }
    }
  }
  currentReservation.value = detailData
  detailDialogVisible.value = true
}

/**
     * 检查是否可以取消预约
     * @param {Object} row 预约记录
     * @returns {Object} 包含是否可取消和提示信息
     */
    function canCancelReservation(row) {
      if (row.status !== 'active') {
        return { canCancel: false, message: '只能取消进行中的预约' }
      }
      
      const startTime = new Date(row.startTime)
      const now = new Date()
      const timeDiff = (startTime.getTime() - now.getTime()) / (1000 * 60)
      const cancelLimitMinutes = 30
      
      if (timeDiff <= 0) {
        return { canCancel: false, message: '预约已开始，无法取消' }
      }
      
      if (timeDiff < cancelLimitMinutes) {
        return { canCancel: false, message: `距离预约开始不足${cancelLimitMinutes}分钟，无法取消` }
      }
      
      return { canCancel: true, message: '' }
    }

    /**
     * 处理取消预约
     * @param {Object} row 预约记录
     */
    function handleCancel(row) {
      const cancelResult = canCancelReservation(row)
      
      if (!cancelResult.canCancel) {
        ElMessage.warning(cancelResult.message)
        return
      }
      
      ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        cancelReservation(row.id).then(response => {
          if (response.code === 200 || !response.code) {
            ElMessage.success('取消预约成功')
            getList()
          } else {
            ElMessage.error(response.msg || '取消预约失败')
          }
        }).catch(error => {
          ElMessage.error(error.msg || error.message || '取消预约失败')
        })
      }).catch(() => {})
    }

/**
 * 处理续约
 * @param {Object} row 预约记录
 */
function handleRenew(row) {
  renewReservationId.value = row.id
  renewForm.value = {
    currentEndTime: row.endTime,
    newEndTime: null
  }
  renewDialogVisible.value = true
}

/**
 * 确认续约
 */
function confirmRenew() {
  if (!renewForm.value.newEndTime) {
    ElMessage.warning('请选择新的结束时间')
    return
  }
  
  const newEndTime = new Date(renewForm.value.newEndTime)
  const currentEndTime = new Date(renewForm.value.currentEndTime)
  
  if (newEndTime <= currentEndTime) {
    ElMessage.warning('新的结束时间必须晚于当前结束时间')
    return
  }
  
  renewReservation(renewReservationId.value, newEndTime).then(response => {
    if (response.code === 200 || !response.code) {
      ElMessage.success('续约成功')
      renewDialogVisible.value = false
      getList()
    } else {
      ElMessage.error(response.msg || '续约失败')
    }
  }).catch(error => {
    ElMessage.error(error.msg || error.message || '续约失败')
  })
}

/**
 * 检查是否可以修改预约
 * @param {Object} row 预约记录
 * @returns {boolean} 是否可以修改
 */
function canModifyReservation(row) {
  if (row.status !== 'active') {
    return false
  }
  
  const startTime = new Date(row.startTime)
  const now = new Date()
  const timeDiff = (startTime.getTime() - now.getTime()) / (1000 * 60)
  const modifyLimitMinutes = 30
  
  return timeDiff >= modifyLimitMinutes
}

/**
 * 处理修改预约
 * @param {Object} row 预约记录
 */
function handleModify(row) {
  modifyReservationId.value = row.id
  currentModifyReservation.value = row
  
  // 初始化表单数据
  modifyForm.value = {
    reservationDate: formatDate(row.startTime),
    startTime: formatTime(row.startTime),
    endTime: formatTime(row.endTime),
    seatId: null
  }
  
  // 加载该自习室的可用座位
  if (row.seat && row.seat.studyRoom) {
    loadAvailableSeats(row.seat.studyRoom.id)
  } else if (row.seat && row.seat.room_id) {
    loadAvailableSeats(row.seat.room_id)
  }
  
  modifyDialogVisible.value = true
}

/**
 * 加载可用座位列表
 * @param {number} roomId 自习室ID
 */
function loadAvailableSeats(roomId) {
  getSeatsByRoom(roomId).then(response => {
    const data = response.data || response
    availableSeats.value = data.map(seat => ({
      ...seat,
      seat_number: seat.seatNumber || seat.seat_number
    }))
  }).catch(() => {
    availableSeats.value = []
  })
}

/**
 * 禁用日期（只能选择今天或之后的日期）
 * @param {Date} date 日期
 * @returns {boolean} 是否禁用
 */
function disabledModifyDate(date) {
  return date && date < new Date(new Date().toDateString())
}

/**
 * 确认修改预约
 */
function confirmModify() {
  if (!modifyForm.value.reservationDate) {
    ElMessage.warning('请选择预约日期')
    return
  }
  if (!modifyForm.value.startTime) {
    ElMessage.warning('请选择开始时间')
    return
  }
  if (!modifyForm.value.endTime) {
    ElMessage.warning('请选择结束时间')
    return
  }
  
  const startTime = new Date(`${modifyForm.value.reservationDate} ${modifyForm.value.startTime}`)
  const endTime = new Date(`${modifyForm.value.reservationDate} ${modifyForm.value.endTime}`)
  
  if (endTime <= startTime) {
    ElMessage.warning('结束时间必须晚于开始时间')
    return
  }
  
  const updateData = {
    reservationDate: modifyForm.value.reservationDate,
    startTime: modifyForm.value.startTime,
    endTime: modifyForm.value.endTime
  }
  
  if (modifyForm.value.seatId) {
    updateData.seatId = modifyForm.value.seatId
  }
  
  modifyReservation(modifyReservationId.value, updateData).then(response => {
    if (response.code === 200 || !response.code) {
      ElMessage.success('修改成功')
      modifyDialogVisible.value = false
      getList()
      getStatistics()
    } else {
      ElMessage.error(response.msg || '修改失败')
    }
  }).catch(error => {
    ElMessage.error(error.msg || error.message || '修改失败')
  })
}

/**
 * 获取统计数据
 */
function getStatistics() {
  if (!userStore.id) {
    return
  }
  getUserStatistics(userStore.id).then(response => {
    if (response.code === 200) {
      statistics.value = response.data || {}
    }
  }).catch(() => {
    // 忽略统计数据获取失败
  })
}

/**
 * 筛选后的预约列表
 */
const filteredReservationList = computed(() => {
  let list = [...reservationList.value]
  
  if (queryParams.value.status) {
    list = list.filter(item => item.status === queryParams.value.status)
  }
  
  if (queryParams.value.date) {
    const filterDate = new Date(queryParams.value.date).toDateString()
    list = list.filter(item => {
      if (!item.startTime) return false
      return new Date(item.startTime).toDateString() === filterDate
    })
  }
  
  return list
})

/**
 * 组件挂载时执行
 */
onMounted(() => {
  getList()
  getStatistics()
})
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.stats-section {
  margin-bottom: 20px;
}

.stats-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.stats-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
  border-radius: 8px;
  min-width: 150px;
}

.stat-icon {
  font-size: 28px;
  margin-right: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  border-radius: 50%;
}

.stat-icon.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-icon.active {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: white;
}

.stat-icon.completed {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.stat-icon.duration {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
  color: white;
}

.stat-icon.monthly {
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  color: white;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}
</style>
