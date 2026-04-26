<template>
  <div class="reservation-manage">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span>预约管理</span>
            <div class="batch-operations" v-if="selectedRows.length > 0">
              <el-button type="danger" size="small" @click="handleBatchCancel">
                批量取消
              </el-button>
              <el-button type="info" size="small" @click="handleBatchDelete">
                批量删除
              </el-button>
              <span class="selected-count">已选择 {{ selectedRows.length }} 项</span>
            </div>
          </div>
          <div class="search-box">
            <el-input
              v-model="searchUserId"
              placeholder="请输入学生ID"
              style="width: 150px; margin-right: 10px;"
              clearable
              @clear="getList"
              @keyup.enter="getList"
            />
            <el-input
              v-model="searchUserName"
              placeholder="请输入学生姓名"
              style="width: 150px; margin-right: 10px;"
              clearable
              @clear="getList"
              @keyup.enter="getList"
            />
            <el-input
              v-model="searchRoomId"
              placeholder="请输入自习室ID"
              style="width: 150px; margin-right: 10px;"
              clearable
              @clear="getList"
              @keyup.enter="getList"
            />
            <el-input
              v-model="searchSeatId"
              placeholder="请输入座位ID"
              style="width: 150px; margin-right: 10px;"
              clearable
              @clear="getList"
              @keyup.enter="getList"
            />
            <el-select
              v-model="searchStatus"
              placeholder="请选择状态"
              style="width: 150px; margin-right: 10px;"
              clearable
              @clear="getList"
              @change="getList"
            >
              <el-option label="正在进行" value="active"></el-option>
              <el-option label="已结束" value="ended"></el-option>
            </el-select>
            <el-date-picker
              v-model="searchStartDate"
              type="date"
              placeholder="开始日期"
              style="width: 150px; margin-right: 10px;"
              @change="getList"
            />
            <el-date-picker
              v-model="searchEndDate"
              type="date"
              placeholder="结束日期"
              style="width: 150px; margin-right: 10px;"
              @change="getList"
            />
            <el-button type="primary" @click="getList">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </div>
        </div>
      </template>

      <el-table :data="reservationList" style="width: 100%" v-loading="loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="预约ID" width="100"></el-table-column>
        <el-table-column prop="userId" label="学生ID" width="100"></el-table-column>
        <el-table-column prop="userName" label="学生姓名" width="120"></el-table-column>
        <el-table-column label="座位号" width="120">
          <template #default="scope">
            {{ scope.row.seat?.seatNumber || scope.row.seat?.seat_number || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="自习室" width="180">
          <template #default="scope">
            {{ scope.row.seat?.studyRoom?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180"></el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180"></el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="scope">
            <el-button type="danger" size="small" @click="handleCancel(scope.row)">取消</el-button>
            <el-button type="info" size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listReservations, cancelReservation, deleteReservation, searchReservations } from '@/api/reservation'

const reservationList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchUserId = ref('')
const searchUserName = ref('')
const searchRoomId = ref('')
const searchSeatId = ref('')
const searchStatus = ref('')
const searchStartDate = ref('')
const searchEndDate = ref('')
const selectedRows = ref([])

const getList = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchUserId.value) {
      params.userId = searchUserId.value
    }
    if (searchUserName.value) {
      params.userName = searchUserName.value
    }
    if (searchRoomId.value) {
      params.roomId = searchRoomId.value
    }
    if (searchSeatId.value) {
      params.seatId = searchSeatId.value
    }
    if (searchStatus.value) {
      params.status = searchStatus.value
    }
    if (searchStartDate.value) {
      params.startDate = searchStartDate.value
    }
    if (searchEndDate.value) {
      params.endDate = searchEndDate.value
    }
    const response = await listReservations(params)
    const data = response.data || response
    reservationList.value = data
    total.value = data.length
  } catch (error) {
    ElMessage.error('获取预约列表失败')
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchUserId.value = ''
  searchUserName.value = ''
  searchRoomId.value = ''
  searchSeatId.value = ''
  searchStatus.value = ''
  searchStartDate.value = ''
  searchEndDate.value = ''
  getList()
}

const handleCancel = async (row) => {
  ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
      try {
        await cancelReservation(row.id)
        ElMessage.success('取消成功')
        getList()
      } catch (error) {
        ElMessage.error('取消失败')
      }
    }).catch(() => {})
}

const handleDelete = async (row) => {
  ElMessageBox.confirm('确定要删除该预约记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
      try {
        await deleteReservation(row.id)
        ElMessage.success('删除成功')
        getList()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    }).catch(() => {})
}

const handleSizeChange = () => {
  getList()
}

const handleCurrentChange = () => {
  getList()
}

const handleSelectionChange = (val) => {
  selectedRows.value = val
}

const handleBatchCancel = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要取消的预约')
    return
  }
  
  ElMessageBox.confirm(`确定要取消选中的${selectedRows.value.length}个预约吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      for (const row of selectedRows.value) {
        await cancelReservation(row.id)
      }
      ElMessage.success('批量取消成功')
      getList()
    } catch (error) {
      ElMessage.error('批量取消失败')
    }
  }).catch(() => {})
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的预约')
    return
  }
  
  ElMessageBox.confirm(`确定要删除选中的${selectedRows.value.length}个预约记录吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      for (const row of selectedRows.value) {
        await deleteReservation(row.id)
      }
      ElMessage.success('批量删除成功')
      getList()
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.reservation-manage {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
  flex-wrap: wrap;
}

.batch-operations {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 5px 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.selected-count {
  font-size: 14px;
  color: #606266;
}

.search-box {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
</style>
