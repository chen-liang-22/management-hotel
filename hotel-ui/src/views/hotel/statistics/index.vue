<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card blue">
          <div class="stat-content">
            <div class="stat-title">今日订单</div>
            <div class="stat-value">{{ stats.todayOrders }}</div>
          </div>
          <el-icon class="stat-icon"><Document /></el-icon>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card green">
          <div class="stat-content">
            <div class="stat-title">在住宾客</div>
            <div class="stat-value">{{ stats.currentGuests }}</div>
          </div>
          <el-icon class="stat-icon"><User /></el-icon>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card orange">
          <div class="stat-content">
            <div class="stat-title">今日营收</div>
            <div class="stat-value">¥{{ stats.todayRevenue }}</div>
          </div>
          <el-icon class="stat-icon"><Money /></el-icon>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card cyan">
          <div class="stat-content">
            <div class="stat-title">本月营收</div>
            <div class="stat-value">¥{{ stats.monthlyRevenue }}</div>
          </div>
          <el-icon class="stat-icon"><TrendCharts /></el-icon>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="info-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover">
          <template #header><span>今日待入住</span></template>
          <div class="info-value">{{ stats.todayCheckIn }} 单</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover">
          <template #header><span>今日待退房</span></template>
          <div class="info-value">{{ stats.todayCheckOut }} 单</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover">
          <template #header><span>待确认订单</span></template>
          <div class="info-value warning">{{ stats.pendingOrders }} 单</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover">
          <template #header><span>低库存预警</span></template>
          <div class="info-value" :class="{ danger: stats.lowStockCount > 0 }">
            {{ stats.lowStockCount }} 项
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="16">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>近7日营收趋势</span></template>
          <div ref="revenueChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>房态统计</span></template>
          <div ref="roomChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { Document, Money, TrendCharts, User } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import * as echarts from 'echarts'
import { getDashboardStats, getRevenueChart } from '@/api/statistics'

const DASHBOARD_DAYS = 7
const ROOM_STATUS_COLORS = {
  available: '#67c23a',
  occupied: '#409eff',
  reserved: '#e6a23c',
  maintenance: '#f56c6c'
}

const stats = ref({
  todayOrders: 0,
  currentGuests: 0,
  todayRevenue: 0,
  monthlyRevenue: 0,
  todayCheckIn: 0,
  todayCheckOut: 0,
  pendingOrders: 0,
  lowStockCount: 0,
  roomStats: []
})
const revenueChartRef = ref(null)
const roomChartRef = ref(null)
let revenueChart = null
let roomChart = null

onMounted(async () => {
  await loadStats()
  await loadRevenueChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  revenueChart?.dispose()
  roomChart?.dispose()
})

function handleResize() {
  revenueChart?.resize()
  roomChart?.resize()
}

async function loadStats() {
  try {
    const res = await getDashboardStats()
    stats.value = { ...stats.value, ...(res.data || {}) }
    initRoomChart(stats.value.roomStats)
  } catch (error) {
    console.error('加载经营概览失败', error)
    initRoomChart([])
  }
}

async function loadRevenueChart() {
  const endDate = dayjs().format('YYYY-MM-DD')
  const startDate = dayjs().subtract(DASHBOARD_DAYS - 1, 'day').format('YYYY-MM-DD')
  const dates = []
  const revenues = []
  const counts = []

  try {
    const res = await getRevenueChart({ startDate, endDate })
    const rows = Array.isArray(res.data) ? res.data : []
    for (let offset = DASHBOARD_DAYS - 1; offset >= 0; offset -= 1) {
      const date = dayjs().subtract(offset, 'day').format('YYYY-MM-DD')
      const row = rows.find(item => item.date === date)
      dates.push(dayjs(date).format('MM-DD'))
      revenues.push(row ? Number(row.revenue) : 0)
      counts.push(row ? Number(row.count) : 0)
    }
  } catch (error) {
    console.error('加载营收趋势失败', error)
    for (let offset = DASHBOARD_DAYS - 1; offset >= 0; offset -= 1) {
      dates.push(dayjs().subtract(offset, 'day').format('MM-DD'))
      revenues.push(0)
      counts.push(0)
    }
  }

  renderRevenueChart(dates, revenues, counts)
}

function renderRevenueChart(dates, revenues, counts) {
  if (!revenueChart && revenueChartRef.value) revenueChart = echarts.init(revenueChartRef.value)
  if (!revenueChart) return
  revenueChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: { data: ['营收金额', '订单数量'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: dates },
    yAxis: [
      { type: 'value', name: '金额(元)', position: 'left' },
      { type: 'value', name: '订单数', position: 'right' }
    ],
    series: [
      {
        name: '营收金额',
        type: 'bar',
        data: revenues,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ])
        }
      },
      { name: '订单数量', type: 'line', yAxisIndex: 1, data: counts, smooth: true, itemStyle: { color: '#67c23a' } }
    ]
  })
}

function initRoomChart(roomStats) {
  if (!roomChart && roomChartRef.value) roomChart = echarts.init(roomChartRef.value)
  if (!roomChart) return
  const data = Array.isArray(roomStats) ? roomStats : []
  roomChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'horizontal', bottom: 10 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}\n{c}间' },
      data: data.map(item => ({
        name: item.label,
        value: item.count,
        itemStyle: { color: ROOM_STATUS_COLORS[item.status] || '#909399' }
      }))
    }]
  })
}
</script>

<style lang="scss" scoped>
.dashboard {
  min-height: calc(100vh - 120px);
  padding: 20px;
  background: #f5f7fa;

  .stat-row,
  .info-row {
    margin-bottom: 20px;
  }

  .stat-card {
    position: relative;
    min-height: 116px;
    padding: 24px;
    overflow: hidden;
    color: #fff;
    border-radius: 12px;

    &.blue { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
    &.green { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); }
    &.orange { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
    &.cyan { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
  }

  .stat-content {
    position: relative;
    z-index: 1;
  }

  .stat-title {
    margin-bottom: 12px;
    font-size: 14px;
    opacity: 0.9;
  }

  .stat-value {
    font-size: 32px;
    font-weight: 700;
  }

  .stat-icon {
    position: absolute;
    top: 50%;
    right: 20px;
    color: #fff;
    font-size: 64px;
    opacity: 0.2;
    transform: translateY(-50%);
  }

  .info-value {
    color: #409eff;
    font-size: 28px;
    font-weight: 700;
    text-align: center;

    &.warning { color: #e6a23c; }
    &.danger { color: #f56c6c; }
  }

  .chart-card {
    margin-bottom: 20px;
  }

  .chart-container {
    height: 350px;
  }
}

@media (max-width: 768px) {
  .dashboard {
    padding: 12px;

    .stat-card {
      min-height: 104px;
      padding: 20px;
    }

    .chart-container {
      height: 300px;
    }
  }
}
</style>
