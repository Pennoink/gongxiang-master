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
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="View"
          @click="showRoomStatus"
        >状态监控</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="roomList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="自习室ID" align="center" prop="id" width="100" />
      <el-table-column label="自习室名称" align="center" prop="name" />
      <el-table-column label="位置" align="center" prop="location" />
      <el-table-column label="座位数" align="center" prop="capacity" width="100" />
      <el-table-column label="开放时间" align="center" width="200">
        <template #default="scope">
          {{ scope.row.openTime || '--' }} - {{ scope.row.closeTime || '--' }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'open' ? 'success' : 'danger'">
            {{ scope.row.status === 'open' ? '开放' : '关闭' }}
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
            type="success"
            icon="Settings"
            @click="handleManageSeats(scope.row)"
          >座位管理</el-button>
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
        <el-form-item label="座位数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="100" placeholder="请输入座位数" />
        </el-form-item>
        <el-form-item label="开放时间" prop="openTime">
          <el-time-picker
            v-model="form.openTime"
            format="HH:mm"
            placeholder="选择开放时间"
            :picker-options="{ selectableRange: '00:00:00 - 23:59:59' }"
          />
        </el-form-item>
        <el-form-item label="关闭时间" prop="closeTime">
          <el-time-picker
            v-model="form.closeTime"
            format="HH:mm"
            placeholder="选择关闭时间"
            :picker-options="{ selectableRange: '00:00:00 - 23:59:59' }"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="open">开放</el-radio>
            <el-radio label="closed">关闭</el-radio>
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

    <el-dialog title="自习室状态监控" v-model="statusDialogVisible" width="800px" append-to-body>
      <div class="status-monitor">
        <div class="monitor-summary">
          <div class="summary-card">
            <span class="summary-label">自习室总数</span>
            <span class="summary-value">{{ roomList.length }}</span>
          </div>
          <div class="summary-card">
            <span class="summary-label">开放中</span>
            <span class="summary-value success">{{ roomList.filter(r => r.status === 'open').length }}</span>
          </div>
          <div class="summary-card">
            <span class="summary-label">已关闭</span>
            <span class="summary-value danger">{{ roomList.filter(r => r.status === 'closed').length }}</span>
          </div>
        </div>
        <div class="room-status-list">
          <div 
            v-for="room in roomList" 
            :key="room.id" 
            class="room-status-card"
            :class="room.status"
          >
            <div class="room-header">
              <span class="room-name">{{ room.name }}</span>
              <el-tag :type="room.status === 'open' ? 'success' : 'danger'">
                {{ room.status === 'open' ? '开放' : '关闭' }}
              </el-tag>
            </div>
            <div class="room-info">
              <p>位置：{{ room.location }}</p>
              <p>座位数：{{ room.capacity }}</p>
              <p>开放时间：{{ room.openTime || '--' }} - {{ room.closeTime || '--' }}</p>
            </div>
            <div class="room-occupancy" v-if="roomUsage[room.id]">
              <div class="occupancy-bar">
                <div 
                  class="occupancy-fill" 
                  :style="{ width: roomUsage[room.id].occupancyRate + '%' }"
                ></div>
              </div>
              <span class="occupancy-text">
                占用率：{{ roomUsage[room.id].occupiedSeats }}/{{ roomUsage[room.id].totalSeats }} 
                ({{ roomUsage[room.id].occupancyRate }}%)
              </span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog :title="roomName + ' - 座位管理'" v-model="seatManageVisible" width="700px" append-to-body>
      <div class="seat-manage">
        <div class="seat-manage-header">
          <el-button
            type="primary"
            size="small"
            icon="Plus"
            @click="openBatchAddDialog"
          >批量添加座位</el-button>
          <el-button
            type="danger"
            size="small"
            icon="Delete"
            :disabled="selectedSeats.length === 0"
            @click="handleBatchDeleteSeats"
          >批量删除</el-button>
          <el-button
            type="warning"
            size="small"
            icon="Lock"
            :disabled="selectedSeats.length === 0"
            @click="batchDisableSeats"
          >批量禁用</el-button>
          <el-button
            type="success"
            size="small"
            icon="Unlock"
            :disabled="selectedSeats.length === 0"
            @click="batchEnableSeats"
          >批量启用</el-button>
        </div>
        <el-table v-loading="seatLoading" :data="currentRoomSeats" @selection-change="handleSeatSelectionChange">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="座位ID" align="center" prop="id" width="100" />
          <el-table-column label="座位号" align="center" prop="seatNumber" width="120" />
          <el-table-column label="状态" align="center" prop="status" width="120">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" width="150">
            <template #default="scope">
              <el-button
                link
                type="primary"
                icon="Edit"
                size="small"
                @click="updateSeatStatus(scope.row)"
              >修改状态</el-button>
              <el-button
                link
                type="danger"
                icon="Delete"
                size="small"
                @click="deleteSingleSeat(scope.row)"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog title="批量添加座位" v-model="batchAddVisible" width="400px" append-to-body>
      <el-form ref="batchAddForm" :model="batchAddForm" :rules="batchAddRules" label-width="100px">
        <el-form-item label="添加数量" prop="count">
          <el-input-number v-model="batchAddForm.count" :min="1" :max="50" placeholder="请输入数量" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitBatchAdd">确 定</el-button>
          <el-button @click="cancelBatchAdd">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>import { ref, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { listStudyRoom, getStudyRoom, addStudyRoom, updateStudyRoom, deleteStudyRoom, getRoomUsage } from '@/api/studyRoom';
import { listSeat, addSeat, delSeat, batchAddSeats, batchDeleteSeats, batchUpdateStatus } from '@/api/seat';
const loading = ref(true);
const seatLoading = ref(false);
const showSearch = ref(true);
const roomList = ref([]);
const roomUsage = ref({});
const multiple = ref(true);
const total = ref(0);
const title = ref('');
const open = ref(false);
const statusDialogVisible = ref(false);
const seatManageVisible = ref(false);
const batchAddVisible = ref(false);
const ids = ref([]);
const selectedSeats = ref([]);
const currentRoomId = ref(null);
const roomName = ref('');
const currentRoomSeats = ref([]);
const queryParams = ref({
 pageNum: 1,
 pageSize: 10,
 name: ''
});
const form = ref({
 id: undefined,
 name: '',
 location: '',
 capacity: 10,
 openTime: '',
 closeTime: '',
 status: 'open'
});
const batchAddForm = ref({
 count: 1
});
const rules = {
 name: [{ required: true, message: '自习室名称不能为空', trigger: 'blur' }],
 location: [{ required: true, message: '位置不能为空', trigger: 'blur' }],
 capacity: [{ required: true, message: '座位数不能为空', trigger: 'blur' }]
};
const batchAddRules = {
 count: [{ required: true, message: '数量不能为空', trigger: 'blur' }]
};
const statusOptions = [
 { label: '可用', value: 'available' },
 { label: '已预约', value: 'occupied' },
 { label: '维护中', value: 'maintenance' },
 { label: '禁用', value: 'disabled' }
];
async function getList() {
 loading.value = true;
 try {
 const res = await listStudyRoom(queryParams.value);
 roomList.value = res.data || res || [];
 total.value = roomList.value.length;
 await loadRoomUsage();
 }
 catch (error) {
 ElMessage.error('获取自习室列表失败');
 }
 finally {
 loading.value = false;
 }
}
async function loadRoomUsage() {
 try {
 const res = await getRoomUsage();
 if (res.code === 200) {
 roomUsage.value = res.data || {};
 }
 }
 catch (error) {
 console.error('获取自习室使用情况失败', error);
 }
}
function handleQuery() {
 queryParams.value.pageNum = 1;
 getList();
}
function resetQuery() {
 queryParams.value = {
 pageNum: 1,
 pageSize: 10,
 name: ''
 };
 handleQuery();
}
function handleAdd() {
 form.value = {
 id: undefined,
 name: '',
 location: '',
 capacity: 10,
 openTime: '',
 closeTime: '',
 status: 'open'
 };
 open.value = true;
 title.value = '添加自习室';
}
function handleUpdate(row) {
 form.value = Object.assign({}, row);
 open.value = true;
 title.value = '修改自习室';
}
async function submitForm() {
 try {
 if (form.value.id !== undefined) {
 await updateStudyRoom(form.value);
 ElMessage.success('修改成功');
 }
 else {
 await addStudyRoom(form.value);
 ElMessage.success('新增成功');
 }
 open.value = false;
 getList();
 }
 catch (error) {
 ElMessage.error('操作失败');
 }
}
function cancel() {
 open.value = false;
}
function handleDelete(row) {
 const roomIds = row.id ? [row.id] : ids.value;
 ElMessageBox.confirm('是否确认删除自习室编号为"' + roomIds + '"的数据项？').then(async () => {
 try {
 for (const id of roomIds) {
 await deleteStudyRoom(id);
 }
 ElMessage.success('删除成功');
 getList();
 }
 catch (error) {
 ElMessage.error('删除失败');
 }
 }).catch(() => { });
}
function handleSelectionChange(selection) {
 ids.value = selection.map(item => item.id);
 multiple.value = !selection.length;
}
function showRoomStatus() {
 loadRoomUsage();
 statusDialogVisible.value = true;
}
async function handleManageSeats(row) {
 currentRoomId.value = row.id;
 roomName.value = row.name;
 await loadRoomSeats();
 seatManageVisible.value = true;
}
async function loadRoomSeats() {
 seatLoading.value = true;
 try {
 const res = await listSeat({ roomId: currentRoomId.value });
 currentRoomSeats.value = res.data || [];
 }
 catch (error) {
 ElMessage.error('获取座位列表失败');
 }
 finally {
 seatLoading.value = false;
 }
}
function handleSeatSelectionChange(selection) {
 selectedSeats.value = selection;
}
function getStatusType(status) {
 const types = {
 'available': 'success',
 'occupied': 'danger',
 'maintenance': 'warning',
 'disabled': 'info'
 };
 return types[status] || 'info';
}
function getStatusText(status) {
 const texts = {
 'available': '可用',
 'occupied': '已预约',
 'maintenance': '维护中',
 'disabled': '禁用'
 };
 return texts[status] || status;
}
function openBatchAddDialog() {
 batchAddForm.value = { count: 1 };
 batchAddVisible.value = true;
}
async function submitBatchAdd() {
 try {
 const res = await batchAddSeats({
 roomId: currentRoomId.value,
 count: batchAddForm.value.count
 });
 if (res.code === 200) {
 ElMessage.success(res.msg);
 batchAddVisible.value = false;
 await loadRoomSeats();
 }
 else {
 ElMessage.error(res.msg);
 }
 }
 catch (error) {
 ElMessage.error('批量添加座位失败');
 }
}
function cancelBatchAdd() {
 batchAddVisible.value = false;
}
async function handleBatchDeleteSeats() {
 const seatIds = selectedSeats.value.map(s => s.id);
 ElMessageBox.confirm('确定要删除选中的座位吗？').then(async () => {
 try {
 const res = await batchDeleteSeats({ seatIds });
 if (res.code === 200) {
 ElMessage.success(res.msg);
 await loadRoomSeats();
 }
 else {
 ElMessage.error(res.msg);
 }
 }
 catch (error) {
 ElMessage.error('批量删除座位失败');
 }
 }).catch(() => { });
}
async function batchDisableSeats() {
 const seatIds = selectedSeats.value.map(s => s.id);
 ElMessageBox.confirm('确定要禁用选中的座位吗？').then(async () => {
 try {
 const res = await batchUpdateStatus({ seatIds, status: 'disabled' });
 if (res.code === 200) {
 ElMessage.success(res.msg);
 await loadRoomSeats();
 }
 else {
 ElMessage.error(res.msg);
 }
 }
 catch (error) {
 ElMessage.error('批量禁用座位失败');
 }
 }).catch(() => { });
}
async function batchEnableSeats() {
 const seatIds = selectedSeats.value.map(s => s.id);
 ElMessageBox.confirm('确定要启用选中的座位吗？').then(async () => {
 try {
 const res = await batchUpdateStatus({ seatIds, status: 'available' });
 if (res.code === 200) {
 ElMessage.success(res.msg);
 await loadRoomSeats();
 }
 else {
 ElMessage.error(res.msg);
 }
 }
 catch (error) {
 ElMessage.error('批量启用座位失败');
 }
 }).catch(() => { });
}
async function updateSeatStatus(row) {
 const status = row.status === 'available' ? 'disabled' : 'available';
 try {
 await updateSeat({ ...row, status });
 ElMessage.success('状态更新成功');
 await loadRoomSeats();
 }
 catch (error) {
 ElMessage.error('状态更新失败');
 }
}
async function deleteSingleSeat(row) {
 ElMessageBox.confirm('确定要删除这个座位吗？').then(async () => {
 try {
 await delSeat(row.id);
 ElMessage.success('删除成功');
 await loadRoomSeats();
 }
 catch (error) {
 ElMessage.error('删除失败');
 }
 }).catch(() => { });
}
onMounted(() => {
 getList();
});
</script>

<style scoped>
.mb8 {
  margin-bottom: 8px;
}

.status-monitor {
  padding: 10px;
}

.monitor-summary {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.summary-card {
  flex: 1;
  background: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
  text-align: center;
}

.summary-label {
  display: block;
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.summary-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.summary-value.success {
  color: #67c23a;
}

.summary-value.danger {
  color: #f56c6c;
}

.room-status-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.room-status-card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 15px;
}

.room-status-card.open {
  border-left: 4px solid #67c23a;
}

.room-status-card.closed {
  border-left: 4px solid #f56c6c;
}

.room-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.room-name {
  font-weight: bold;
  font-size: 16px;
}

.room-info p {
  margin: 5px 0;
  font-size: 13px;
  color: #606266;
}

.room-occupancy {
  margin-top: 10px;
}

.occupancy-bar {
  height: 8px;
  background: #ebeef5;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 5px;
}

.occupancy-fill {
  height: 100%;
  background: linear-gradient(90deg, #67c23a, #409eff);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.occupancy-text {
  font-size: 12px;
  color: #909399;
}

.seat-manage-header {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.dialog-footer {
  text-align: right;
}
</style>