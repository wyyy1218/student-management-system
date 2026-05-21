<template>
  <div class="attendance-stats-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <div class="title">考勤统计与报表</div>
            <div class="subtitle">支持按学生、按课程、按日期多维度分析考勤情况</div>
          </div>
          <div>
            <el-button type="success" @click="handleExport" :loading="exportLoading">
              <el-icon><Download /></el-icon>
              导出Excel
            </el-button>
            <el-button type="primary" @click="router.push('/attendance')" style="margin-left: 10px">
              返回考勤管理
            </el-button>
          </div>
        </div>
      </template>

      <el-form :model="filters" label-width="100px" class="filter-form">
        <el-row :gutter="12">
          <el-col :xs="24" :md="6">
            <el-form-item label="统计维度">
              <el-select v-model="filters.statType" placeholder="选择统计维度" @change="handleStatTypeChange">
                <el-option label="按学生" value="student" />
                <el-option label="按课程" value="course" />
                <el-option label="按日期" value="date" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="6" v-if="filters.statType === 'student'">
            <el-form-item label="选择学生">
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
          <el-col :xs="24" :md="6" v-if="filters.statType === 'course'">
            <el-form-item label="选择课程">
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
          <el-col :xs="24" :md="6">
            <el-form-item label="开始日期">
              <el-date-picker
                v-model="filters.startDate"
                type="date"
                placeholder="选择开始日期"
                style="width: 100%"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="6">
            <el-form-item label="结束日期">
              <el-date-picker
                v-model="filters.endDate"
                type="date"
                placeholder="选择结束日期"
                style="width: 100%"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="6" class="filter-actions">
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-col>
        </el-row>
      </el-form>

      <el-row :gutter="16" class="stats-row">
        <el-col :xs="24" :md="6">
          <div class="stat-card">
            <div class="stat-label">总体出勤率</div>
            <div class="stat-value">{{ formatPercent(statistics.overallAttendanceRate) }}</div>
          </div>
        </el-col>
        <el-col :xs="24" :md="6">
          <div class="stat-card">
            <div class="stat-label">出勤次数</div>
            <div class="stat-value">{{ statistics.totalPresentCount || 0 }}</div>
          </div>
        </el-col>
        <el-col :xs="24" :md="6">
          <div class="stat-card">
            <div class="stat-label">缺勤次数</div>
            <div class="stat-value">{{ statistics.totalAbsentCount || 0 }}</div>
          </div>
        </el-col>
        <el-col :xs="24" :md="6">
          <div class="stat-card">
            <div class="stat-label">请假次数</div>
            <div class="stat-value">{{ statistics.totalLeaveCount || 0 }}</div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" v-if="filters.statType === 'date'">
        <el-col :xs="24">
          <el-card class="chart-card" shadow="hover">
            <template #header>
              <div class="card-header">
                考勤趋势图
              </div>
            </template>
            <div ref="chartRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="16" v-if="filters.statType !== 'date'">
        <el-col :xs="24" :md="filters.statType === 'date' ? 24 : 14">
          <el-card class="table-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <span>{{ filters.statType === 'student' ? '学生考勤统计' : '课程考勤统计' }}</span>
                <el-tag v-if="tableData.length">共 {{ tableData.length }} 条</el-tag>
              </div>
            </template>
            <el-table 
              ref="tableRef" 
              :data="tableData" 
              v-loading="loading" 
              empty-text="暂无记录" 
              class="attendance-stats-table"
              :max-height="400"
            >
              <template v-if="filters.statType === 'student'">
                <el-table-column prop="studentNumber" label="学号" width="100" align="center" fixed="left" />
                <el-table-column prop="studentName" label="姓名" width="100" align="center" />
                <el-table-column prop="attendanceRate" label="出勤率(%)" width="110" align="center">
                  <template #default="scope">
                    {{ formatPercent(scope.row.attendanceRate) }}
                  </template>
                </el-table-column>
                <el-table-column prop="presentCount" label="出勤次数" width="90" align="center" />
                <el-table-column prop="absentCount" label="缺勤次数" width="90" align="center" />
                <el-table-column prop="leaveCount" label="请假次数" width="90" align="center" />
                <el-table-column prop="lateCount" label="迟到次数" width="90" align="center" />
                <el-table-column prop="earlyLeaveCount" label="早退次数" width="90" align="center" />
                <el-table-column prop="totalCount" label="总次数" width="90" align="center" />
              </template>
              <template v-else-if="filters.statType === 'course'">
                <el-table-column prop="courseName" label="课程名称" width="150" fixed="left" />
                <el-table-column prop="attendanceRate" label="出勤率(%)" width="110" align="center">
                  <template #default="scope">
                    {{ formatPercent(scope.row.attendanceRate) }}
                  </template>
                </el-table-column>
                <el-table-column prop="totalStudents" label="选课人数" width="90" align="center" />
                <el-table-column prop="presentCount" label="出勤次数" width="90" align="center" />
                <el-table-column prop="absentCount" label="缺勤次数" width="90" align="center" />
                <el-table-column prop="leaveCount" label="请假次数" width="90" align="center" />
                <el-table-column prop="lateCount" label="迟到次数" width="90" align="center" />
                <el-table-column prop="earlyLeaveCount" label="早退次数" width="90" align="center" />
                <el-table-column prop="totalRecords" label="总记录数" width="90" align="center" />
              </template>
            </el-table>
          </el-card>
        </el-col>
        <el-col :xs="24" :md="10" v-if="filters.statType !== 'date'">
          <el-card class="chart-card" shadow="hover">
            <template #header>
              <div class="card-header">
                考勤趋势图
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
import { ref, reactive, onMounted, nextTick, onBeforeUnmount, watch } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { getAllCourses } from '@/api/course'
import { getStudentOptions } from '@/api/student'
import { getAttendanceStatisticsByStudent, getAttendanceStatisticsByCourse, getAttendanceStatisticsByDate, exportAttendanceStatistics } from '@/api/statistics'

const router = useRouter()
const loading = ref(false)
const exportLoading = ref(false)
const courseList = ref([])
const studentOptions = ref([])
const tableData = ref([])
const statistics = reactive({
  overallAttendanceRate: null,
  totalPresentCount: 0,
  totalAbsentCount: 0,
  totalLeaveCount: 0,
  totalLateCount: 0,
  totalEarlyLeaveCount: 0
})

const filters = reactive({
  statType: 'student',
  studentId: null,
  courseId: null,
  startDate: null,
  endDate: null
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
    let res
    const params = {
      startDate: filters.startDate || undefined,
      endDate: filters.endDate || undefined
    }
    
    if (filters.statType === 'student') {
      if (filters.studentId) {
        params.studentId = filters.studentId
      }
      res = await getAttendanceStatisticsByStudent(params)
      tableData.value = res.data?.studentStats || []
    } else if (filters.statType === 'course') {
      if (filters.courseId) {
        params.courseId = filters.courseId
      }
      res = await getAttendanceStatisticsByCourse(params)
      tableData.value = res.data?.courseStats || []
    } else {
      res = await getAttendanceStatisticsByDate(params)
      tableData.value = res.data?.dateStats || []
    }
    
    if (res.data) {
      statistics.overallAttendanceRate = res.data.overallAttendanceRate
      statistics.totalPresentCount = res.data.totalPresentCount || 0
      statistics.totalAbsentCount = res.data.totalAbsentCount || 0
      statistics.totalLeaveCount = res.data.totalLeaveCount || 0
      statistics.totalLateCount = res.data.totalLateCount || 0
      statistics.totalEarlyLeaveCount = res.data.totalEarlyLeaveCount || 0
    }
    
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
  
  if (filters.statType === 'date') {
    // 按日期显示折线图
    const dateStats = tableData.value || []
    const dates = dateStats.map(item => item.date)
    const attendanceRates = dateStats.map(item => item.attendanceRate ? Number(item.attendanceRate) : 0)
    const presentCounts = dateStats.map(item => item.presentCount || 0)
    const absentCounts = dateStats.map(item => item.absentCount || 0)
    
    chartInstance.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'cross' }
      },
      legend: {
        data: ['出勤率', '出勤次数', '缺勤次数'],
        textStyle: { color: '#cbd5e1' }
      },
      xAxis: {
        type: 'category',
        data: dates,
        axisLabel: { color: '#cbd5e1', rotate: 45 }
      },
      yAxis: [
        {
          type: 'value',
          name: '出勤率(%)',
          position: 'left',
          axisLabel: { color: '#cbd5e1' },
          nameTextStyle: { color: '#cbd5e1' }
        },
        {
          type: 'value',
          name: '次数',
          position: 'right',
          axisLabel: { color: '#cbd5e1' },
          nameTextStyle: { color: '#cbd5e1' }
        }
      ],
      series: [
        {
          name: '出勤率',
          type: 'line',
          yAxisIndex: 0,
          data: attendanceRates,
          itemStyle: { color: '#67c23a' },
          smooth: true
        },
        {
          name: '出勤次数',
          type: 'bar',
          yAxisIndex: 1,
          data: presentCounts,
          itemStyle: { color: '#409eff' }
        },
        {
          name: '缺勤次数',
          type: 'bar',
          yAxisIndex: 1,
          data: absentCounts,
          itemStyle: { color: '#f56c6c' }
        }
      ],
      grid: { left: 60, right: 80, bottom: 60, top: 50 }
    })
  } else {
    // 按学生或课程显示柱状图
    const data = tableData.value || []
    const labels = data.map(item => 
      filters.statType === 'student' 
        ? `${item.studentNumber || ''} ${item.studentName || ''}`.trim()
        : item.courseName || ''
    )
    const attendanceRates = data.map(item => item.attendanceRate ? Number(item.attendanceRate) : 0)
    
    chartInstance.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      xAxis: {
        type: 'category',
        data: labels,
        axisLabel: { color: '#cbd5e1', rotate: 45 }
      },
      yAxis: {
        type: 'value',
        name: '出勤率(%)',
        axisLabel: { color: '#cbd5e1' },
        nameTextStyle: { color: '#cbd5e1' }
      },
      series: [
        {
          name: '出勤率',
          type: 'bar',
          data: attendanceRates,
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#83bff6' },
              { offset: 1, color: '#188df0' }
            ])
          }
        }
      ],
      grid: { left: 60, right: 20, bottom: 60, top: 30 }
    })
  }
}

const handleSearch = () => {
  loadStatistics()
}

const handleReset = () => {
  filters.studentId = null
  filters.courseId = null
  filters.startDate = null
  filters.endDate = null
  loadStatistics()
}

const handleStatTypeChange = () => {
  filters.studentId = null
  filters.courseId = null
  tableData.value = []
  if (chartInstance) {
    chartInstance.clear()
  }
}

const handleExport = async () => {
  exportLoading.value = true
  try {
    const params = {
      studentId: filters.studentId || undefined,
      courseId: filters.courseId || undefined,
      startDate: filters.startDate || undefined,
      endDate: filters.endDate || undefined,
      type: filters.statType
    }
    
    await exportAttendanceStatistics(params)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

const formatPercent = (value) => {
  if (value === null || value === undefined) return '-'
  return `${Number(value).toFixed(2)}%`
}

// 监听窗口大小变化，调整图表大小
const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

watch(() => filters.statType, () => {
  nextTick(() => {
    loadStatistics()
  })
})

watch(() => tableData.value, () => {
  nextTick(() => {
    setupTableScrollSync()
  })
}, { deep: true })

onMounted(async () => {
  await loadFilters()
  loadStatistics()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.attendance-stats-page {
  padding: 0;
}

.attendance-stats-page :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.attendance-stats-page :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.attendance-stats-page :deep(.el-card__body) {
  background: #1e293b !important;
  padding: 24px;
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
  margin-top: 4px;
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
  font-size: 14px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #f1f5f9;
}

.chart-container {
  height: 400px;
}

.table-card :deep(.el-card__body) {
  padding: 0 0 8px 0;
  overflow: hidden;
}

.attendance-stats-table {
  width: 100% !important;
}

.attendance-stats-table :deep(.el-table__inner-wrapper) {
  width: 100% !important;
}

.attendance-stats-table :deep(.el-table__header),
.attendance-stats-table :deep(.el-table__body) {
  table-layout: fixed !important;
  width: 100% !important;
}

.attendance-stats-table :deep(.el-table__header th),
.attendance-stats-table :deep(.el-table__body td) {
  box-sizing: border-box !important;
  padding: 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.attendance-stats-table :deep(.el-table__header-wrapper) {
  overflow-x: auto !important;
  overflow-y: hidden !important;
  width: 100% !important;
}

.attendance-stats-table :deep(.el-table__body-wrapper) {
  max-height: 400px;
  overflow-x: auto;
  overflow-y: auto;
  width: 100% !important;
}

/* 隐藏表头的滚动条，但保持滚动能力 */
.attendance-stats-table :deep(.el-table__header-wrapper)::-webkit-scrollbar {
  display: none;
}

.attendance-stats-table :deep(.el-table__header-wrapper) {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

.attendance-stats-table :deep(.el-table__empty-text) {
  color: #94a3b8;
}
</style>

