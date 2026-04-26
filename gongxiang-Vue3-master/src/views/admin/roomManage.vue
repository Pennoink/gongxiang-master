<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
      <el-form-item label="自习室名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入自习室名称"
          clearable
          @keyup.enter="handleQuery"
        />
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

    <el-table v-loading="loading" :data="roomList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="自习室ID" align="center" prop="id" width="100" />
      <el-table-column label="自习室名称" align="center" prop="name" />
      <el-table-column label="位置" align="center" prop="location" />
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
        <el-form-item label="自习室名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入自习室名称" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入位置" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { listStudyRoom, getStudyRoom, addStudyRoom, updateStudyRoom, deleteStudyRoom } from '@/api/studyRoom'

const loading = ref(true)
const showSearch = ref(true)
const roomList = ref([])
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const open = ref(false)
const ids = ref([])

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  name: ''
})

const form = ref({
  id: undefined,
  name: '',
  location: ''
})

const rules = {
  name: [{ required: true, message: '自习室名称不能为空', trigger: 'blur' }],
  location: [{ required: true, message: '位置不能为空', trigger: 'blur' }]
}

async function getList() {
  loading.value = true
  try {
    const res = await listStudyRoom(queryParams.value)
    roomList.value = res.data || res || []
    total.value = roomList.value.length
  } catch (error) {
    ElMessage.error('获取自习室列表失败')
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.value = {
    pageNum: 1,
    pageSize: 10,
    name: ''
  }
  handleQuery()
}

function handleAdd() {
  form.value = {
    id: undefined,
    name: '',
    location: ''
  }
  open.value = true
  title.value = '添加自习室'
}

function handleUpdate(row) {
  form.value = Object.assign({}, row)
  open.value = true
  title.value = '修改自习室'
}

async function submitForm() {
  try {
    if (form.value.id !== undefined) {
      await updateStudyRoom(form.value)
      ElMessage.success('修改成功')
    } else {
      await addStudyRoom(form.value)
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
  const roomIds = row.id ? [row.id] : ids.value
  ElMessageBox.confirm('是否确认删除自习室编号为"' + roomIds + '"的数据项？').then(async () => {
    try {
      for (const id of roomIds) {
        await deleteStudyRoom(id)
      }
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
  multiple.value = !selection.length
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.mb8 {
  margin-bottom: 8px;
}
</style>