<template>
  <div class="dashboard-container">
    <!-- 数据概览卡片 -->
    <el-row :gutter="16" class="overview-row">
      <el-col :span="6" v-for="(item, index) in overviewCards" :key="index">
        <el-card class="overview-card" shadow="hover">
          <div class="card-content">
            <div class="card-info">
              <div class="card-label">{{ item.label }}</div>
              <div class="card-value">{{ item.value }}</div>
            </div>
            <div class="card-icon" :style="{ background: item.color }">
              <el-icon :size="28"><component :is="item.icon" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第一行 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="chart-title">各分类课程数量</span></template>
          <div ref="chart1Ref" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="chart-title">用户角色分布</span></template>
          <div ref="chart2Ref" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第二行 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="chart-title">近7天学习人数趋势</span></template>
          <div ref="chart3Ref" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="chart-title">课程选课人数TOP5</span></template>
          <div ref="chart4Ref" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第三行 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header><span class="chart-title">考试成绩分布</span></template>
          <div ref="chart5Ref" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header><span class="chart-title">弹幕活跃时段</span></template>
          <div ref="chart6Ref" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header><span class="chart-title">各课程视频数量</span></template>
          <div ref="chart7Ref" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import {
  getDashboardOverview, getCourseByCategory, getUserByRole,
  getLearningTrend, getCourseEnrollmentTop, getExamScoreDistribution,
  getDanmakuHourly, getVideoCountByCourse
} from '@/api'

// 概览数据
const overviewCards = reactive([
  { label: '用户总数', value: 0, icon: 'User', color: '#2D8CF0' },
  { label: '课程总数', value: 0, icon: 'Reading', color: '#19BE6B' },
  { label: '视频总数', value: 0, icon: 'VideoCamera', color: '#FF9900' },
  { label: '弹幕总数', value: 0, icon: 'ChatLineSquare', color: '#ED4014' }
])

// 图表ref
const chart1Ref = ref()
const chart2Ref = ref()
const chart3Ref = ref()
const chart4Ref = ref()
const chart5Ref = ref()
const chart6Ref = ref()
const chart7Ref = ref()

let chartInstances = []

/** 初始化所有图表 */
async function initCharts() {
  // 加载概览数据
  try {
    const res = await getDashboardOverview()
    const d = res.data.data
    overviewCards[0].value = d.userCount || 0
    overviewCards[1].value = d.courseCount || 0
    overviewCards[2].value = d.videoCount || 0
    overviewCards[3].value = d.danmakuCount || 0
  } catch (e) { /* 忽略 */ }

  await nextTick()

  // 图表1: 各分类课程数量 - 柱状图
  initBarChart(chart1Ref.value, getCourseByCategory, '#2D8CF0')
  // 图表2: 用户角色分布 - 饼图
  initPieChart(chart2Ref.value, getUserByRole)
  // 图表3: 学习人数趋势 - 折线图
  initLineChart(chart3Ref.value, getLearningTrend)
  // 图表4: 选课人数TOP5 - 水平柱状图
  initHorizontalBarChart(chart4Ref.value, getCourseEnrollmentTop)
  // 图表5: 考试成绩分布 - 柱状图
  initBarChart(chart5Ref.value, getExamScoreDistribution, '#19BE6B')
  // 图表6: 弹幕活跃时段 - 折线图
  initLineChart(chart6Ref.value, getDanmakuHourly, '弹幕数量')
  // 图表7: 各课程视频数量 - 柱状图
  initBarChart(chart7Ref.value, getVideoCountByCourse, '#5B8FF9')
}

/** 通用柱状图 */
async function initBarChart(el, apiFn, color = '#2D8CF0') {
  if (!el) return
  const chart = echarts.init(el)
  chartInstances.push(chart)
  try {
    const res = await apiFn()
    const data = res.data.data || []
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 20, bottom: 40 },
      xAxis: { type: 'category', data: data.map(d => d.name), axisLabel: { rotate: data.length > 5 ? 30 : 0 } },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{ type: 'bar', data: data.map(d => d.value), itemStyle: { color, borderRadius: [4, 4, 0, 0] }, barMaxWidth: 40 }]
    })
  } catch (e) { /* 忽略 */ }
}

/** 通用饼图 */
async function initPieChart(el, apiFn) {
  if (!el) return
  const chart = echarts.init(el)
  chartInstances.push(chart)
  try {
    const res = await apiFn()
    const data = res.data.data || []
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 10 },
      color: ['#2D8CF0', '#19BE6B', '#FF9900', '#ED4014', '#5B8FF9'],
      series: [{
        type: 'pie', radius: ['40%', '65%'], center: ['50%', '45%'],
        data: data, label: { formatter: '{b}\n{d}%' },
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.2)' } }
      }]
    })
  } catch (e) { /* 忽略 */ }
}

/** 通用折线图 */
async function initLineChart(el, apiFn, seriesName = '人数') {
  if (!el) return
  const chart = echarts.init(el)
  chartInstances.push(chart)
  try {
    const res = await apiFn()
    const data = res.data.data || []
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 20, bottom: 40 },
      xAxis: { type: 'category', data: data.map(d => d.name), boundaryGap: false },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{
        name: seriesName, type: 'line', data: data.map(d => d.value),
        smooth: true, itemStyle: { color: '#2D8CF0' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(45,140,240,0.3)' },
          { offset: 1, color: 'rgba(45,140,240,0.02)' }
        ])}
      }]
    })
  } catch (e) { /* 忽略 */ }
}

/** 水平柱状图 */
async function initHorizontalBarChart(el, apiFn) {
  if (!el) return
  const chart = echarts.init(el)
  chartInstances.push(chart)
  try {
    const res = await apiFn()
    const data = (res.data.data || []).reverse() // 翻转让最高在上面
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 100, right: 30, top: 10, bottom: 20 },
      xAxis: { type: 'value', minInterval: 1 },
      yAxis: { type: 'category', data: data.map(d => d.name) },
      series: [{
        type: 'bar', data: data.map(d => d.value),
        itemStyle: { color: '#2D8CF0', borderRadius: [0, 4, 4, 0] }, barMaxWidth: 24
      }]
    })
  } catch (e) { /* 忽略 */ }
}

// 窗口大小变化时重绘图表
function handleResize() {
  chartInstances.forEach(c => c && c.resize())
}

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(c => c && c.dispose())
  chartInstances = []
})
</script>

<style scoped>
.dashboard-container {
  padding: 4px;
}
.overview-row {
  margin-bottom: 16px;
}
.overview-card {
  border-radius: 8px;
}
.overview-card :deep(.el-card__body) {
  padding: 20px;
}
.card-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-label {
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
}
.card-value {
  font-size: 28px;
  font-weight: 700;
  color: #333;
}
.card-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.chart-row {
  margin-bottom: 16px;
}
.chart-title {
  font-weight: 600;
  font-size: 14px;
}
.chart-box {
  height: 280px;
}
</style>
