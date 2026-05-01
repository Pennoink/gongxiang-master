<template>
  <div class="app-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>系统统计分析</span>
          <div class="header-actions">
            <el-button type="primary" size="small" @click="refreshData">
              <el-icon><Refresh /></el-icon> 刷新数据
            </el-button>
            <el-button type="success" size="small" @click="exportData">
              <el-icon><Download /></el-icon> 导出数据
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 筛选区域 -->
      <div class="filter-section">
        <el-row :gutter="20" align="middle">
          <el-col :span="12">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              @change="handleDateChange"
            />
          </el-col>
          <el-col :span="8">
            <el-select v-model="dateRangeOption" @change="handleRangeOptionChange" placeholder="选择时间范围">
              <el-option label="近7天" value="7" />
              <el-option label="近30天" value="30" />
              <el-option label="自定义" value="custom" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-button type="primary" @click="loadStatistics">查询</el-button>
          </el-col>
        </el-row>
      </div>
      
      <!-- 整体使用情况 -->
      <div class="statistics-section">
        <h3>整体使用情况</h3>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><Calendar /></el-icon>
                </div>
                <div class="stat-number">{{ overallStats.totalReservations || 0 }}</div>
                <div class="stat-label">总预约数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><Clock /></el-icon>
                </div>
                <div class="stat-number">{{ overallStats.activeReservations || 0 }}</div>
                <div class="stat-label">活跃预约</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><Ticket /></el-icon>
                </div>
                <div class="stat-number">{{ overallStats.availableSeats || 0 }} / {{ overallStats.totalSeats || 0 }}</div>
                <div class="stat-label">可用座位</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><PieChart /></el-icon>
                </div>
                <div class="stat-number">{{ overallStats.occupancyRate || 0 }}%</div>
                <div class="stat-label">座位占用率</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><Check /></el-icon>
                </div>
                <div class="stat-number">{{ overallStats.checkinRate || 0 }}%</div>
                <div class="stat-label">签到率</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><User /></el-icon>
                </div>
                <div class="stat-number">{{ overallStats.endedReservations || 0 }}</div>
                <div class="stat-label">已结束预约</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><Monitor /></el-icon>
                </div>
                <div class="stat-number">{{ overallStats.occupiedSeats || 0 }}</div>
                <div class="stat-label">占用座位</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><DataAnalysis /></el-icon>
                </div>
                <div class="stat-number">{{ roomCount }}</div>
                <div class="stat-label">自习室数量</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <!-- 预约趋势 -->
      <div class="statistics-section">
        <h3>预约趋势</h3>
        <el-card shadow="hover">
          <div class="chart-header">
            <span>预约数量趋势</span>
            <el-select v-model="chartType" @change="renderReservationChart" placeholder="图表类型">
              <el-option label="折线图" value="line" />
              <el-option label="柱状图" value="bar" />
            </el-select>
          </div>
          <div class="chart-container">
            <canvas id="reservationChart"></canvas>
          </div>
        </el-card>
      </div>
      
      <!-- 自习室使用情况 -->
      <div class="statistics-section">
        <h3>自习室使用情况</h3>
        <el-card shadow="hover">
          <div class="chart-header">
            <span>自习室占用率</span>
            <el-select v-model="roomChartType" @change="renderRoomUsageChart" placeholder="图表类型">
              <el-option label="柱状图" value="bar" />
              <el-option label="饼图" value="pie" />
            </el-select>
          </div>
          <div class="chart-container">
            <canvas id="roomUsageChart"></canvas>
          </div>
        </el-card>
      </div>
      
      <!-- 详细数据表格 -->
      <div class="statistics-section">
        <h3>详细数据</h3>
        <el-card shadow="hover">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="预约数据" name="reservation">
              <el-table :data="reservationData" style="width: 100%">
                <el-table-column prop="date" label="日期" width="180" />
                <el-table-column prop="count" label="预约数量" />
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="自习室数据" name="room">
              <el-table :data="roomUsageData" style="width: 100%">
                <el-table-column prop="roomId" label="自习室ID" width="120" />
                <el-table-column prop="totalSeats" label="总座位数" />
                <el-table-column prop="occupiedSeats" label="占用座位数" />
                <el-table-column prop="occupancyRate" label="占用率 (%)">
                  <template #default="scope">
                    {{ scope.row.occupancyRate }}%
                  </template>
                </el-table-column>
                <el-table-column prop="reservationCount" label="预约数" />
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOverallStatistics, getReservationStatisticsByDate, getRoomUsageStatistics } from '@/api/statistics'
import { Refresh, Download, Calendar, Clock, Ticket, PieChart, Check, User, Monitor, DataAnalysis } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const overallStats = ref({})
const reservationData = ref([])
const roomUsageData = ref([])
const dateRange = ref([])
const dateRangeOption = ref('7')
const chartType = ref('line')
const roomChartType = ref('bar')
const activeTab = ref('reservation')
let reservationChart = null
let roomUsageChart = null
let refreshInterval = null

const roomCount = computed(() => {
  return roomUsageData.value.length
})

function loadOverallStatistics() {
  getOverallStatistics().then(response => {
    if (response.code === 200 && response.data) {
      overallStats.value = response.data
    }
  }).catch(() => {
    ElMessage.error('获取统计数据失败')
  })
}

function loadReservationStatistics(days = 7) {
  getReservationStatisticsByDate(days).then(response => {
    if (response.code === 200 && response.data) {
      reservationData.value = response.data
      renderReservationChart()
    }
  }).catch(() => {
    ElMessage.error('获取预约统计数据失败')
  })
}

function loadRoomUsageStatistics() {
  getRoomUsageStatistics().then(response => {
    if (response.code === 200 && response.data) {
      roomUsageData.value = response.data
      renderRoomUsageChart()
    }
  }).catch(() => {
    ElMessage.error('获取自习室使用统计数据失败')
  })
}

function renderReservationChart() {
  if (reservationChart) {
    reservationChart.dispose()
  }
  
  const chartDom = document.getElementById('reservationChart')
  reservationChart = echarts.init(chartDom)
  
  const dates = reservationData.value.map(item => {
    const date = new Date(item.date)
    return date.getMonth() + 1 + '/' + date.getDate()
  })
  const counts = reservationData.value.map(item => item.count)
  
  const option = {
    title: {
      text: `近${dateRangeOption.value}天预约趋势`,
      left: 'center'
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['预约数量'],
      top: 30
    },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: {
      type: 'value',
      min: 0,
      axisLabel: {
        formatter: '{value}'
      }
    },
    series: [{
      name: '预约数量',
      type: chartType.value,
      data: counts,
      itemStyle: {
        color: '#409eff'
      },
      areaStyle: chartType.value === 'line' ? {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          {
            offset: 0,
            color: 'rgba(64, 158, 255, 0.5)'
          },
          {
            offset: 1,
            color: 'rgba(64, 158, 255, 0.1)'
          }
        ])
      } : undefined
    }]
  }
  
  reservationChart.setOption(option)
  
  // 响应式调整
  window.addEventListener('resize', () => {
    reservationChart.resize()
  })
}

function renderRoomUsageChart() {
  if (roomUsageChart) {
    roomUsageChart.dispose()
  }
  
  const chartDom = document.getElementById('roomUsageChart')
  roomUsageChart = echarts.init(chartDom)
  
  const roomIds = roomUsageData.value.map(item => '自习室 ' + item.roomId)
  const occupancyRates = roomUsageData.value.map(item => item.occupancyRate)
  
  let option = {}
  
  if (roomChartType.value === 'bar') {
    option = {
      title: {
        text: '各自习室占用率',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        formatter: '{b}: {c}%'
      },
      xAxis: {
        type: 'category',
        data: roomIds
      },
      yAxis: {
        type: 'value',
        min: 0,
        max: 100,
        axisLabel: {
          formatter: '{value}%'
        }
      },
      series: [{
        name: '占用率',
        type: 'bar',
        data: occupancyRates,
        itemStyle: {
          color: '#409eff'
        }
      }]
    }
  } else {
    option = {
      title: {
        text: '自习室占用率分布',
        left: 'center'
      },
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c}% ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        data: roomIds
      },
      series: [{
        name: '占用率',
        type: 'pie',
        radius: '50%',
        data: roomIds.map((roomId, index) => ({
          value: occupancyRates[index],
          name: roomId
        })),
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }]
    }
  }
  
  roomUsageChart.setOption(option)
  
  // 响应式调整
  window.addEventListener('resize', () => {
    roomUsageChart.resize()
  })
}

function handleDateChange() {
  if (dateRange.value.length === 2) {
    dateRangeOption.value = 'custom'
  }
}

function handleRangeOptionChange() {
  if (dateRangeOption.value !== 'custom') {
    dateRange.value = []
  }
}

function loadStatistics() {
  const days = dateRangeOption.value === 'custom' ? 30 : parseInt(dateRangeOption.value)
  loadOverallStatistics()
  loadReservationStatistics(days)
  loadRoomUsageStatistics()
}

function refreshData() {
  loadStatistics()
  ElMessage.success('数据已刷新')
}

function exportData() {
  ElMessageBox.confirm('确定要导出统计数据吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    // 这里可以实现数据导出逻辑
    ElMessage.success('数据导出成功')
  }).catch(() => {
    // 取消导出
  })
}

onMounted(() => {
  loadStatistics()
  
  // 每5分钟刷新一次统计数据
  refreshInterval = setInterval(() => {
    loadStatistics()
  }, 300000)
})

onUnmounted(() => {
  if (reservationChart) {
    reservationChart.dispose()
  }
  if (roomUsageChart) {
    roomUsageChart.dispose()
  }
  if (refreshInterval) {
    clearInterval(refreshInterval)
  }
})
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.filter-section {
  margin: 20px 0;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.statistics-section {
  margin-top: 30px;
}

.statistics-section h3 {
  margin-bottom: 15px;
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.stat-card {
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stat-content {
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.stat-icon {
  font-size: 28px;
  color: #409eff;
  margin-bottom: 5px;
}

.icon-lg {
  font-size: 32px;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-container {
  height: 400px;
  position: relative;
}

@media (max-width: 768px) {
  .stat-card {
    height: 120px;
  }
  
  .stat-number {
    font-size: 24px;
  }
  
  .chart-container {
    height: 300px;
  }
}
</style>