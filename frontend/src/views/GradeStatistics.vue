<template>
  <div class="grade-stats-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <div class="title">成绩查询与统计</div>
            <div class="subtitle">支持按学生或课程多维度分析成绩表现</div>
          </div>
          <el-button type="primary" @click="router.push('/grades')">
            返回成绩管理
          </el-button>
        </div>
      </template>

      <el-form :model="filters" label-width="90px" class="filter-form">
        <el-row :gutter="12">
          <el-col :xs="24" :md="8">
            <el-form-item label="按学生">
              <el-select
                v-model="filters.studentId"
                placeholder="选择学生"
                clearable
                filterable
              >
                <el-option
                  v-for="item in studentOptions"
                  :key="item.studentId"
                  :label="`${item.studentNumber} - ${item.name}`"
                  :value="item.studentId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="按课程">
              <el-select
                v-model="filters.courseId"
                placeholder="选择课程"
                clearable
              >
                <el-option
                  v-for="item in courseList"
                  :key="item.courseId"
                  :label="item.courseName"
                  :value="item.courseId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8" class="filter-actions">
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-col>
        </el-row>
      </el-form>

      <el-row :gutter="16" class="stats-row">
        <el-col :xs="24" :md="6">
          <div class="stat-card">
            <div class="stat-label">平均分</div>
            <div class="stat-value">{{ formatScore(statistics.averageScore) }}</div>
          </div>
        </el-col>
        <el-col :xs="24" :md="6">
          <div class="stat-card">
            <div class="stat-label">最高分</div>
            <div class="stat-value">{{ formatScore(statistics.highestScore) }}</div>
          </div>
        </el-col>
        <el-col :xs="24" :md="6">
          <div class="stat-card">
            <div class="stat-label">及格率</div>
            <div class="stat-value">{{ formatPercent(statistics.passRate) }}</div>
          </div>
        </el-col>
        <el-col :xs="24" :md="6">
          <div class="stat-card">
            <div class="stat-label">优秀率</div>
            <div class="stat-value">{{ formatPercent(statistics.excellentRate) }}</div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :xs="24" :md="14">
          <el-card class="table-card" shadow="hover">
            <template #header>
              <div class="card-header">
                成绩明细
                <el-tag v-if="statistics.totalCount">共 {{ statistics.totalCount }} 条</el-tag>
              </div>
            </template>
            <el-table ref="tableRef" :data="tableData" v-loading="loading" empty-text="暂无记录" class="grade-detail-table">
              <el-table-column prop="studentNumber" label="学号" width="120" />
              <el-table-column prop="studentName" label="姓名" width="120" />
              <el-table-column prop="courseName" label="课程" width="180">
                <template #default="scope">
                  {{ scope.row.courseName || '未设置课程' }}
                </template>
              </el-table-column>
              <el-table-column prop="examScore" label="考试成绩" width="120" align="center" />
              <el-table-column prop="usualScore" label="平时成绩" width="120" align="center" />
              <el-table-column prop="totalScore" label="总评成绩" width="120" align="center">
                <template #default="scope">
                  <span :class="scope.row.totalScore >= 60 ? 'text-pass' : 'text-fail'">
                    {{ scope.row.totalScore ?? '-' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="gradeDate" label="成绩日期" width="140" align="center" />
            </el-table>
          </el-card>
        </el-col>
        <el-col :xs="24" :md="10">
          <el-card class="chart-card" shadow="hover">
            <template #header>
              <div class="card-header">
                成绩分布
              </div>
            </template>
            <div ref="chartRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getAllCourses } from '@/api/course'
import { getStudentOptions } from '@/api/student'
import { getGradeStatistics } from '@/api/grade'

const router = useRouter()
const loading = ref(false)
const courseList = ref([])
const studentOptions = ref([])
const tableData = ref([])
const statistics = reactive({
  totalCount: 0,
  averageScore: null,
  highestScore: null,
  passRate: null,
  excellentRate: null,
  scoreDistribution: []
})

const filters = reactive({
  courseId: null,
  studentId: null
})

const chartRef = ref(null)
const tableRef = ref(null)
let chartInstance = null

const loadFilters = async () => {
  try {
    const [courseRes, studentRes] = await Promise.all([getAllCourses(), getStudentOptions()])
    courseList.value = courseRes.data || []
    studentOptions.value = studentRes.data || []
  } catch (error) {
    ElMessage.error('加载筛选条件失败')
  }
}

const loadStatistics = async () => {
  loading.value = true
  try {
    const res = await getGradeStatistics({
      courseId: filters.courseId || undefined,
      studentId: filters.studentId || undefined
    })
    Object.assign(statistics, res.data || {})
    tableData.value = res.data?.records || []
    await nextTick()
    renderChart()
    setupTableScrollSync()
  } catch (error) {
    ElMessage.error('加载统计数据失败')
  } finally {
    loading.value = false
  }
}

// 设置表格表头和表体同步滚动
const setupTableScrollSync = async () => {
  await nextTick()
  if (!tableRef.value) return
  const tableEl = tableRef.value.$el
  if (!tableEl) return
  
  const headerWrapper = tableEl.querySelector('.el-table__header-wrapper')
  const bodyWrapper = tableEl.querySelector('.el-table__body-wrapper')
  
  if (!headerWrapper || !bodyWrapper) return
  
  // 表体滚动时，同步表头
  bodyWrapper.addEventListener('scroll', () => {
    headerWrapper.scrollLeft = bodyWrapper.scrollLeft
  }, { passive: true })
}

const renderChart = () => {
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }
  const distribution = statistics.scoreDistribution || []
  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: distribution.map(item => item.range),
      axisLabel: { color: '#cbd5e1' }
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#cbd5e1' }
    },
    series: [
      {
        data: distribution.map(item => item.count),
        type: 'bar',
        itemStyle: {
          color: '#3b82f6',
          borderRadius: [8, 8, 0, 0]
        }
      }
    ],
    grid: { left: 40, right: 20, bottom: 30, top: 30 }
  })
}

const handleSearch = () => {
  loadStatistics()
}

const handleReset = () => {
  filters.courseId = null
  filters.studentId = null
  loadStatistics()
}

const formatScore = (value) => {
  if (value === null || value === undefined) return '-'
  return Number(value).toFixed(2)
}

const formatPercent = (value) => {
  if (value === null || value === undefined) return '-'
  return `${Number(value).toFixed(2)}%`
}

onMounted(async () => {
  await loadFilters()
  loadStatistics()
})

onBeforeUnmount(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
})
</script>

<style scoped>
.grade-stats-page {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #f1f5f9;
}

.title {
  font-size: 22px;
  font-weight: 600;
}

.subtitle {
  font-size: 14px;
  color: #94a3b8;
}

.filter-form :deep(.el-form-item__label) {
  color: #cbd5e1;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 4px;
}

.stats-row {
  margin: 12px 0 24px;
}

.stat-card {
  background: rgba(148, 163, 184, 0.1);
  border-radius: 12px;
  padding: 16px;
  text-align: center;
}

.stat-label {
  color: #94a3b8;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #f1f5f9;
}

.chart-container {
  height: 320px;
}

.table-card :deep(.el-card__body) {
  padding: 0 0 8px 0;
  overflow: hidden;
}

/* 成绩明细表格样式 - 确保表头和表体同步滚动 */
.grade-detail-table {
  width: 100%;
}

.grade-detail-table :deep(.el-table__inner-wrapper) {
  width: 100% !important;
}

.grade-detail-table :deep(.el-table__header),
.grade-detail-table :deep(.el-table__body) {
  table-layout: fixed !important;
  width: 100% !important;
}

.grade-detail-table :deep(.el-table__header th),
.grade-detail-table :deep(.el-table__body td) {
  box-sizing: border-box !important;
  padding: 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.grade-detail-table :deep(.el-table__header-wrapper) {
  overflow-x: auto !important;
  overflow-y: hidden !important;
  width: 100% !important;
}

.grade-detail-table :deep(.el-table__body-wrapper) {
  max-height: 360px;
  overflow-x: auto;
  overflow-y: auto;
  width: 100% !important;
}

/* 隐藏表头的滚动条，但保持滚动能力 */
.grade-detail-table :deep(.el-table__header-wrapper)::-webkit-scrollbar {
  display: none;
}

.grade-detail-table :deep(.el-table__header-wrapper) {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

.table-card :deep(.el-table__empty-text) {
  color: #94a3b8;
}

.text-pass {
  color: #67c23a;
}

.text-fail {
  color: #f56c6c;
}
</style>

