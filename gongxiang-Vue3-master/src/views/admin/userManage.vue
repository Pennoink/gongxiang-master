<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
      <el-form-item label="用户名称" prop="username">
        <el-input
          v-model="queryParams.username"
          placeholder="请输入用户名称"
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

    <el-table v-loading="loading" :data="userList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="用户编号" align="center" prop="id" width="100" />
      <el-table-column label="用户名称" align="center" prop="username" />
      <el-table-column label="邮箱" align="center" prop="email" />
      <el-table-column label="手机号" align="center" prop="phone" />
      <el-table-column label="用户角色" align="center" prop="role" width="120">
        <template #default="scope">
          <el-tag :type="scope.row.role === 'admin' ? 'primary' : 'success'">
            {{ scope.row.role === 'admin' ? '管理员' : '学生' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="200">
        <template #default="scope">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(scope.row)"
          >修改</el-button>
          <el-button
            link
            type="warning"
            icon="Key"
            @click="handleResetPassword(scope.row)"
          >重置密码</el-button>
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
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" placeholder="请输入密码（修改时为空则不修改）" type="password" show-password />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="form.role">
            <el-radio label="student">学生</el-radio>
            <el-radio label="admin">管理员</el-radio>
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
import { listUser, addUser, updateUser, delUser, adminResetPassword } from '@/api/user'

const loading = ref(true)
const showSearch = ref(true)
const userList = ref([])
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const open = ref(false)
const ids = ref([])

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  username: ''
})

const form = ref({
  id: undefined,
  username: '',
  email: '',
  phone: '',
  password: '',
  role: 'student'
})

const rules = {
  username: [{ required: true, message: '用户名不能为空', trigger: 'blur' }],
  password: [{ required: true, message: '密码不能为空', trigger: 'blur' }],
  role: [{ required: true, message: '角色不能为空', trigger: 'change' }]
}

async function getList() {
  loading.value = true
  try {
    let res = await listUser(queryParams.value)
    let data = res.data || res || []
    if (queryParams.value.username) {
      data = data.filter(item => item.username && item.username.includes(queryParams.value.username))
    }
    userList.value = data
    total.value = data.length
  } catch (error) {
    ElMessage.error('获取用户列表失败')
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
    username: ''
  }
  handleQuery()
}

function handleAdd() {
  form.value = {
    id: undefined,
    username: '',
    email: '',
    phone: '',
    password: '',
    role: 'student'
  }
  open.value = true
  title.value = '添加用户'
}

function handleUpdate(row) {
  form.value = {
    id: row.id,
    username: row.username,
    email: row.email || '',
    phone: row.phone || '',
    password: '',
    role: row.role
  }
  open.value = true
  title.value = '修改用户'
}

function handleResetPassword(row) {
  ElMessageBox.confirm('确认要重置用户 "' + row.username + '" 的密码吗？重置后密码将变为默认密码 "123456"').then(async () => {
    try {
      await adminResetPassword(row.id)
      ElMessage.success('密码重置成功，新密码为：123456')
    } catch (error) {
      ElMessage.error('重置密码失败')
    }
  }).catch(() => {})
}

async function submitForm() {
  try {
    if (form.value.id !== undefined) {
      await updateUser(form.value)
      ElMessage.success('修改成功')
    } else {
      await addUser(form.value)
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
  const userIds = row.id ? [row.id] : ids.value
  ElMessageBox.confirm('是否确认删除用户编号为"' + userIds + '"的数据项？').then(async () => {
    try {
      for (const id of userIds) {
        await delUser(id)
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