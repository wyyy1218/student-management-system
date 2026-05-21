<template>
  <div class="student-grades-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">我的成绩</h1>
        <p class="page-subtitle">查看您的课程成绩和学分统计</p>
      </div>
    </div>

    <el-card class="main-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <el-icon class="header-icon"><Trophy /></el-icon>
          <span>成绩列表</span>
        </div>
      </template>

      <div class="search-bar">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索课程名称"
          class="search-input"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="handleSearch" class="search-button">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>

      <el-table
        :data="filteredTableData"
        v-loading="loading"
        class="data-table"
        stripe
        :row-class-name="tableRowClassName"
      >
        <el-table-column prop="courseName" label="课程名称" min-width="200">
          <template #default="scope">
            <span class="name-cell">{{ scope.row.courseName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="examScore" label="考试成绩" width="120" align="center">
          <template #default="scope">
            <span v-if="scope.row.examScore !== null && scope.row.examScore !== undefined">
              {{ scope.row.examScore }}
            </span>
            <span v-else style="color: #94a3b8;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="usualScore" label="平时成绩" width="120" align="center">
          <template #default="scope">
            <span v-if="scope.row.usualScore !== null && scope.row.usualScore !== undefined">
              {{ scope.row.usualScore }}
            </span>
            <span v-else style="color: #94a3b8;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="总评成绩" width="120" align="center">
          <template #default="scope">
            <el-tag 
              v-if="scope.row.totalScore !== null && scope.row.totalScore !== undefined"
              :type="getScoreType(scope.row.totalScore)"
              size="small"
              :style="getScoreStyle(scope.row.totalScore)"
            >
              {{ scope.row.totalScore }}
            </el-tag>
            <span v-else style="color: #94a3b8;">未评分</span>
          </template>
        </el-table-column>
        <el-table-column prop="gradeDate" label="成绩日期" width="150" align="center">
          <template #default="scope">
            <span v-if="scope.row.gradeDate">{{ scope.row.gradeDate }}</span>
            <span v-else style="color: #94a3b8;">-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 成绩统计卡片 -->
    <el-card class="stats-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <el-icon class="header-icon"><DataAnalysis /></el-icon>
          <span>成绩统计</span>
        </div>
      </template>
      <el-row :gutter="24">
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-item">
            <div class="stat-label">已修课程</div>
            <div class="stat-value">{{ statistics.totalCourses }}</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-item">
            <div class="stat-label">平均成绩</div>
            <div class="stat-value">{{ statistics.averageScore || '-' }}</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-item">
            <div class="stat-label">及格课程</div>
            <div class="stat-value">{{ statistics.passedCourses }}</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-item">
            <div class="stat-label">不及格课程</div>
            <div class="stat-value">{{ statistics.failedCourses }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Trophy, Search, DataAnalysis } from '@element-plus/icons-vue'
import { getGradesByStudentId } from '@/api/grade'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])

const searchForm = reactive({
  keyword: ''
})

const statistics = reactive({
  totalCourses: 0,
  averageScore: null,
  passedCourses: 0,
  failedCourses: 0
})

const tableRowClassName = ({ rowIndex }) => {
  if (rowIndex % 2 === 1) {
    return 'table-row-even'
  }
  return ''
}

// 根据分数获取标签类型
const getScoreType = (score) => {
  if (score === null || score === undefined) return 'info'
  const num = parseFloat(score)
  if (num >= 90) return 'success'
  if (num >= 80) return ''
  if (num >= 70) return 'warning'
  if (num >= 60) return 'info'
  return 'danger'
}

// 根据分数获取样式
const getScoreStyle = (score) => {
  if (score === null || score === undefined) return {}
  const num = parseFloat(score)
  if (num >= 90) {
    return {
      background: 'rgba(16, 185, 129, 0.2)',
      borderColor: 'rgba(16, 185, 129, 0.3)',
      color: '#10b981'
    }
  }
  if (num >= 80) {
    return {
      background: 'rgba(59, 130, 246, 0.2)',
      borderColor: 'rgba(59, 130, 246, 0.3)',
      color: '#3b82f6'
    }
  }
  if (num >= 70) {
    return {
      background: 'rgba(245, 158, 11, 0.2)',
      borderColor: 'rgba(245, 158, 11, 0.3)',
      color: '#f59e0b'
    }
  }
  if (num >= 60) {
    return {
      background: 'rgba(148, 163, 184, 0.2)',
      borderColor: 'rgba(148, 163, 184, 0.3)',
      color: '#94a3b8'
    }
  }
  return {
    background: 'rgba(239, 68, 68, 0.2)',
    borderColor: 'rgba(239, 68, 68, 0.3)',
    color: '#ef4444'
  }
}

// 过滤表格数据
const filteredTableData = computed(() => {
  if (!searchForm.keyword) {
    return tableData.value
  }
  const keyword = searchForm.keyword.toLowerCase()
  return tableData.value.filter(item => 
    item.courseName?.toLowerCase().includes(keyword)
  )
})

// 计算统计数据
const calculateStatistics = () => {
  const grades = tableData.value
  
  statistics.totalCourses = grades.length
  
  // 计算平均成绩（只计算有总评成绩的）
  const validGrades = grades.filter(g => 
    g.totalScore !== null && g.totalScore !== undefined
  )
  
  if (validGrades.length > 0) {
    const sum = validGrades.reduce((acc, g) => {
      return acc + parseFloat(g.totalScore)
    }, 0)
    statistics.averageScore = (sum / validGrades.length).toFixed(1)
  } else {
    statistics.averageScore = null
  }
  
  // 统计及格和不及格课程
  statistics.passedCourses = validGrades.filter(g => 
    parseFloat(g.totalScore) >= 60
  ).length
  
  statistics.failedCourses = validGrades.filter(g => 
    parseFloat(g.totalScore) < 60
  ).length
}

const loadData = async () => {
  loading.value = true
  try {
    const studentId = parseInt(userStore.userId)
    if (!studentId) {
      ElMessage.error('无法获取学生ID')
      return
    }
    
    const res = await getGradesByStudentId(studentId)
    tableData.value = res.data || []
    calculateStatistics()
  } catch (error) {
    ElMessage.error('加载成绩数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  // 搜索功能通过computed属性filteredTableData实现
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.student-grades-page {
  padding: 0;
}

.page-header {
  margin-bottom: 24px;
}

.header-content {
  flex: 1;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: #f1f5f9;
  margin: 0 0 8px 0;
  letter-spacing: -0.5px;
}

.page-subtitle {
  font-size: 16px;
  color: #94a3b8;
  margin: 0;
}

.main-card {
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
  margin-bottom: 24px;
}

.main-card :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.main-card :deep(.el-card__body) {
  background: #1e293b !important;
  padding: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 18px;
  font-weight: 600;
  color: #f1f5f9;
}

.header-icon {
  color: #f59e0b;
  font-size: 20px;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.search-input {
  flex: 1;
  min-width: 250px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.search-button {
  border-radius: 10px;
  padding: 10px 20px;
}

.data-table {
  border-radius: 8px;
  overflow: hidden;
}

.data-table :deep(.el-table__header) {
  background: #1e293b;
}

.data-table :deep(.el-table__header th) {
  background: #1e293b;
  color: #cbd5e1;
  font-weight: 600;
  border-bottom: 2px solid rgba(255, 255, 255, 0.1);
}

.data-table :deep(.table-row-even) {
  background: #1e293b;
}

.data-table :deep(.el-table__row:hover) {
  background: rgba(255, 255, 255, 0.05);
}

.data-table :deep(.el-table__header th.is-center),
.data-table :deep(.el-table__body td.is-center),
.data-table :deep(.el-table__header-wrapper th.is-center),
.data-table :deep(.el-table__body-wrapper td.is-center),
.data-table :deep(.el-table__header .el-table__cell.is-center),
.data-table :deep(.el-table__body .el-table__cell.is-center) {
  text-align: center !important;
}

.name-cell {
  font-weight: 500;
  color: #e2e8f0;
}

.stats-card {
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
}

.stats-card :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.stats-card :deep(.el-card__body) {
  background: #1e293b !important;
  padding: 24px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.2);
  transition: all 0.3s ease;
}

.stat-item:hover {
  background: rgba(15, 23, 42, 0.7);
  border-color: rgba(148, 163, 184, 0.3);
  transform: translateY(-2px);
}

.stat-label {
  font-size: 14px;
  color: #94a3b8;
  margin-bottom: 12px;
  font-weight: 500;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #f1f5f9;
}
</style>
















