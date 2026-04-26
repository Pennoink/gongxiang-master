<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
      <el-form-item label="所属自习室" prop="roomId">
        <el-select v-model="queryParams.roomId" placeholder="请选择自习室" clearable>
          <el-option
            v-for="room in roomOptions"
            :key="room.id"
            :label="room.name"
            :value="room.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="座位状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option label="空闲" value="available" />
          <el-option label="已预约" value="occupied" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
        >删除</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="seatList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="座位ID" align="center" prop="id" width="100" />
      <el-table-column label="座位号" align="center" prop="seatNumber" width="120" />
      <el-table-column label="所属自习室" align="center" width="150">
        <template #default="scope">
          {{ getRoomName(scope.row) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'available' ? 'success' : 'danger'">
            {{ scope.row.status === 'available' ? '空闲' : '已预约' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150">
        <template #default="scope">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(scope.row)"
          >修改</el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            @click="handleDelete(scope.row)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属自习室" prop="roomId">
          <el-select v-model="form.roomId" placeholder="请选择自习室">
            <el-option
              v-for="room in roomOptions"
              :key="room.id"
              :label="room.name"
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="座位号" prop="seatNumber">
          <el-input v-model="form.seatNumber" placeholder="请输入座位号" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="available">空闲</el-radio>
            <el-radio label="occupied">已预约</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { listSeat, addSeat, updateSeat, delSeat } from '@/api/seat'
import { listStudyRoom } from '@/api/studyRoom'

const loading = ref(true)
const showSearch = ref(true)
const seatList = ref([])
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const open = ref(false)
const roomOptions = ref([])
const ids = ref([])

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  roomId: undefined,
  status: ''
})

const form = ref({
  id: undefined,
  roomId: undefined,
  seatNumber: '',
  status: 'available'
})

const rules = {
  roomId: [{ required: true, message: '所属自习室不能为空', trigger: 'change' }],
  seatNumber: [{ required: true, message: '座位号不能为空', trigger: 'blur' }]
}

async function getList() {
  loading.value = true
  try {
    let res = await listSeat(queryParams.value)
    seatList.value = res.data || res || []
    total.value = seatList.value.length
  } catch (error) {
    ElMessage.error('获取座位列表失败')
  } finally {
    loading.value = false
  }
}

async function getRoomOptions() {
  try {
    const res = await listStudyRoom()
    roomOptions.value = res.data || res || []
  } catch (error) {
    ElMessage.error('获取自习室列表失败')
  }
}

function getRoomName(row) {
  // 优先检查是否有studyRoom对象
  if (row.studyRoom && row.studyRoom.name) {
    return row.studyRoom.name
  }
  // 其次检查是否有room_id字段
  let roomId = row.roomId || row.room_id
  if (roomId) {
    const room = roomOptions.value.find(r => r.id === roomId)
    return room ? room.name : ''
  }
  return ''
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.value = {
    pageNum: 1,
    pageSize: 10,
    roomId: undefined,
    status: ''
  }
  handleQuery()
}

function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
  multiple.value = !selection.length
}

function handleAdd() {
  form.value = {
    id: undefined,
    roomId: undefined,
    seatNumber: '',
    status: 'available'
  }
  open.value = true
  title.value = '添加座位'
}

function handleUpdate(row) {
  // 处理不同的数据结构
  let roomId = row.roomId || row.room_id
  if (!roomId && row.studyRoom) {
    roomId = row.studyRoom.id
  }
  form.value = {
    id: row.id,
    roomId: roomId,
    seatNumber: row.seatNumber || row.seat_number,
    status: row.status
  }
  open.value = true
  title.value = '修改座位'
}

async function submitForm() {
  try {
    if (form.value.id !== undefined) {
      await updateSeat(form.value)
      ElMessage.success('修改成功')
    } else {
      await addSeat(form.value)
      ElMessage.success('新增成功')
    }
    open.value = false
    getList()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

function cancel() {
  open.value = false
}

function handleDelete(row) {
  const seatIds = row.id ? [row.id] : ids.value
  ElMessageBox.confirm('是否确认删除座位编号为"' + seatIds + '"的数据项？').then(async () => {
    try {
      for (const id of seatIds) {
        await delSeat(id)
      }
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  getList()
  getRoomOptions()
})
</script>

<style scoped>
.mb8 {
  margin-bottom: 8px;
}
</style>