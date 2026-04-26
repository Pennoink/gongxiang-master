<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="reservationList">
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
      v-show="total > 0"
      :total="total"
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { getMyReservations, cancelReservation, renewReservation } from '@/api/reservation'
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
  pageSize: 10
})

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
 * 处理取消预约
 * @param {Object} row 预约记录
 */
function handleCancel(row) {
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
 * 组件挂载时执行
 */
onMounted(() => {
  getList()
})
</script>

<style scoped>
.app-container {
  padding: 20px;
}
</style>
