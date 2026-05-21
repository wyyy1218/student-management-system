<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h1 class="page-title">仪表盘</h1>
      <p class="page-subtitle">{{ userStore.role === 'student' ? '个人学习数据概览' : userStore.role === 'parent' ? '查看关联学生的学习情况' : '系统概览与数据统计' }}</p>
    </div>

    <!-- 家长仪表盘：直接展示家长专用仪表盘布局 -->
    <template v-if="userStore.role === 'parent'">
      <ParentDashboard :show-title="false" />
    </template>

    <!-- 学生仪表盘 -->
    <template v-else-if="userStore.role === 'student'">
      <el-row :gutter="24" v-loading="loading" class="stats-row">
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card stat-card-1">
            <div class="stat-icon-wrapper">
              <el-icon class="stat-icon"><Trophy /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ studentStats.averageScore || '0.0' }}</div>
              <div class="stat-label">平均成绩</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card stat-card-2">
            <div class="stat-icon-wrapper">
              <el-icon class="stat-icon"><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ studentStats.enrolledCourses || 0 }}</div>
              <div class="stat-label">已选课程</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card stat-card-3">
            <div class="stat-icon-wrapper">
              <el-icon class="stat-icon"><Calendar /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ studentStats.attendanceRate || 0 }}%</div>
              <div class="stat-label">出勤率</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card stat-card-4">
            <div class="stat-icon-wrapper">
              <el-icon class="stat-icon"><DocumentChecked /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ studentStats.pendingLeaves || 0 }}</div>
              <div class="stat-label">待审批请假</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="24" class="charts-row">
        <el-col :xs="24" :md="12">
          <el-card class="chart-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon class="header-icon"><Trophy /></el-icon>
                <span>成绩统计</span>
              </div>
            </template>
            <div class="grade-info">
              <div class="grade-item">
                <span class="grade-label">总学分：</span>
                <span class="grade-value">{{ studentStats.totalCredits || 0 }}</span>
              </div>
              <div class="grade-item">
                <span class="grade-label">已修学分：</span>
                <span class="grade-value">{{ studentStats.completedCredits || 0 }}</span>
              </div>
              <div class="grade-item">
                <span class="grade-label">GPA：</span>
                <span class="grade-value">{{ studentStats.gpa || '0.0' }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :md="12">
          <el-card class="chart-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon class="header-icon"><Medal /></el-icon>
                <span>最近奖励/处分</span>
              </div>
            </template>
            <div class="reward-list">
              <div v-if="studentStats.recentRewards && studentStats.recentRewards.length > 0" class="reward-items">
                <div 
                  v-for="(item, index) in studentStats.recentRewards.slice(0, 5)" 
                  :key="index"
                  class="reward-item"
                >
                  <el-tag :type="item.type === '奖励' ? 'success' : 'danger'" size="small">
                    {{ item.type }}
                  </el-tag>
                  <span class="reward-title">{{ item.title }}</span>
                  <span class="reward-date">{{ item.issueDate }}</span>
                </div>
              </div>
              <div v-else class="empty-state">
                <el-icon><InfoFilled /></el-icon>
                <span>暂无记录</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <!-- 管理员/教师仪表盘 -->
    <template v-else>
    <el-row :gutter="24" v-loading="loading" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-1">
          <div class="stat-icon-wrapper">
            <el-icon class="stat-icon"><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalStudents || 0 }}</div>
            <div class="stat-label">学生总数</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-2">
          <div class="stat-icon-wrapper">
            <el-icon class="stat-icon"><Document /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalCourses || 0 }}</div>
            <div class="stat-label">课程总数</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-3">
          <div class="stat-icon-wrapper">
            <el-icon class="stat-icon"><Calendar /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.attendanceRate || 0 }}%</div>
            <div class="stat-label">出勤率</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-4">
          <div class="stat-icon-wrapper">
            <el-icon class="stat-icon"><Trophy /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.averageScore || 0 }}</div>
            <div class="stat-label">平均成绩</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="24" class="charts-row">
      <el-col :xs="24" :md="12">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon class="header-icon"><DataAnalysis /></el-icon>
              <span>成绩分布</span>
            </div>
          </template>
            <div ref="scoreChartRef" class="chart-container"></div>
            <div v-if="!statistics.scoreDistribution || statistics.scoreDistribution.length === 0" class="empty-chart">
              <el-icon><InfoFilled /></el-icon>
              <span>暂无成绩数据</span>
            </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon class="header-icon"><PieChart /></el-icon>
              <span>班级统计</span>
            </div>
          </template>
          <el-table 
            :data="statistics.classStatistics" 
            style="width: 100%"
            stripe
            :row-class-name="tableRowClassName"
              v-if="statistics.classStatistics && statistics.classStatistics.length > 0"
          >
            <el-table-column prop="className" label="班级" />
            <el-table-column prop="studentCount" label="学生人数" />
          </el-table>
            <div v-else class="empty-state">
              <el-icon><InfoFilled /></el-icon>
              <span>暂无班级数据</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, onBeforeUnmount, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { User, Document, Calendar, Trophy, DataAnalysis, PieChart, DocumentChecked, Medal, InfoFilled } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import ParentDashboard from '@/views/ParentDashboard.vue'

const router = useRouter()
import { getOverallStatistics, getAttendanceStatisticsByStudent } from '@/api/statistics'
import { getGradesByStudentId, getGradeStatistics } from '@/api/grade'
import { getEnrollmentsByStudentId } from '@/api/enrollment'
import { getLeaveApplicationPage } from '@/api/leave'
import { getRewardPunishmentPage } from '@/api/reward'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const statistics = ref({})
const scoreChartRef = ref(null)
let scoreChartInstance = null
const studentStats = ref({
  averageScore: '0.0',
  enrolledCourses: 0,
  attendanceRate: 0,
  pendingLeaves: 0,
  totalCredits: 0,
  completedCredits: 0,
  gpa: '0.0',
  recentRewards: []
})

const tableRowClassName = ({ rowIndex }) => {
  if (rowIndex % 2 === 1) {
    return 'table-row-even'
  }
  return ''
}

// 计算GPA（4.0制）
const calculateGPA = (grades, enrollments) => {
  if (!grades || grades.length === 0 || !enrollments || enrollments.length === 0) return '0.0'
  
  let totalPoints = 0
  let totalCredits = 0
  
  grades.forEach(grade => {
    const score = grade.totalScore || grade.examScore || grade.usualScore
    if (score !== null && score !== undefined) {
      // 从选课信息中查找对应课程的学分
      const enrollment = enrollments.find(e => 
        e.courseId === grade.courseId || 
        e.course?.courseId === grade.courseId ||
        e.courseName === grade.courseName
      )
      
      if (enrollment) {
        const credit = parseFloat(enrollment.course?.credit || enrollment.credit || 0)
        if (credit > 0) {
          const scoreNum = parseFloat(score)
          
          // 将百分制转换为4.0制GPA
          let gpaPoints = 0
          if (scoreNum >= 90) gpaPoints = 4.0
          else if (scoreNum >= 80) gpaPoints = 3.0
          else if (scoreNum >= 70) gpaPoints = 2.0
          else if (scoreNum >= 60) gpaPoints = 1.0
          else gpaPoints = 0.0
          
          totalPoints += gpaPoints * credit
          totalCredits += credit
        }
      }
    }
  })
  
  if (totalCredits === 0) return '0.0'
  return (totalPoints / totalCredits).toFixed(2)
}

// 加载学生个人数据
const loadStudentStatistics = async () => {
  const studentId = parseInt(userStore.userId)
  if (!studentId) {
    ElMessage.error('无法获取学生ID')
    return
  }
  
  loading.value = true
  try {
    // 并行获取所有数据
    const [gradesRes, enrollmentsRes, attendanceRes, leavesRes, rewardsRes] = await Promise.allSettled([
      getGradesByStudentId(studentId),
      getEnrollmentsByStudentId(studentId),
      getAttendanceStatisticsByStudent({ studentId }),
      getLeaveApplicationPage({ studentId, status: '待审批', current: 1, size: 100 }),
      getRewardPunishmentPage({ studentId, current: 1, size: 5 })
    ])
    
    // 处理成绩数据
    let grades = []
    if (gradesRes.status === 'fulfilled' && gradesRes.value?.data) {
      grades = Array.isArray(gradesRes.value.data) ? gradesRes.value.data : []
    }
    
    // 处理选课数据
    let enrollments = []
    if (enrollmentsRes.status === 'fulfilled' && enrollmentsRes.value?.data) {
      enrollments = Array.isArray(enrollmentsRes.value.data) ? enrollmentsRes.value.data : []
    }
    studentStats.value.enrolledCourses = enrollments.length
    
    // 计算学分
    let totalCredits = 0
    let completedCredits = 0
    enrollments.forEach(enrollment => {
      const credit = parseFloat(enrollment.course?.credit || enrollment.credit || 0)
      if (credit > 0) {
        totalCredits += credit
        
        // 如果有成绩且成绩>=60，计入已修学分
        const courseId = enrollment.courseId || enrollment.course?.courseId
        const courseName = enrollment.courseName || enrollment.course?.courseName
        const grade = grades.find(g => 
          g.courseId === courseId || 
          g.courseName === courseName
        )
        if (grade) {
          const score = grade.totalScore || grade.examScore || grade.usualScore
          if (score !== null && score !== undefined && parseFloat(score) >= 60) {
            completedCredits += credit
          }
        }
      }
    })
    studentStats.value.totalCredits = totalCredits
    studentStats.value.completedCredits = completedCredits
    
    // 计算平均成绩
    if (grades.length > 0) {
      const validGrades = grades.filter(g => {
        const score = g.totalScore || g.examScore || g.usualScore
        return score !== null && score !== undefined
      })
      if (validGrades.length > 0) {
        const sum = validGrades.reduce((acc, g) => {
          const score = g.totalScore || g.examScore || g.usualScore
          return acc + parseFloat(score)
        }, 0)
        studentStats.value.averageScore = (sum / validGrades.length).toFixed(1)
      }
    }
    
    // 计算GPA
    studentStats.value.gpa = calculateGPA(grades, enrollments)
    
    // 处理考勤数据
    if (attendanceRes.status === 'fulfilled' && attendanceRes.value?.data) {
      const attendanceData = attendanceRes.value.data
      if (attendanceData.attendanceRate !== undefined) {
        studentStats.value.attendanceRate = Math.round(attendanceData.attendanceRate)
      }
    }
    
    // 处理请假数据
    if (leavesRes.status === 'fulfilled' && leavesRes.value?.data) {
      const leavesData = leavesRes.value.data
      if (leavesData.records) {
        studentStats.value.pendingLeaves = leavesData.records.length
      } else if (Array.isArray(leavesData)) {
        studentStats.value.pendingLeaves = leavesData.length
      }
    }
    
    // 处理奖励处分数据
    if (rewardsRes.status === 'fulfilled' && rewardsRes.value?.data) {
      const rewardsData = rewardsRes.value.data
      let rewardsList = []
      if (rewardsData.records) {
        rewardsList = rewardsData.records
      } else if (Array.isArray(rewardsData)) {
        rewardsList = rewardsData
      }
      
      // 筛选当前学生的记录
      const studentRewards = rewardsList.filter(item => 
        item.studentId === studentId || 
        parseInt(item.studentId) === studentId
      )
      
      studentStats.value.recentRewards = studentRewards.slice(0, 5).map(item => ({
        type: item.type,
        title: item.title,
        issueDate: item.issueDate
      }))
    }
  } catch (error) {
    console.error('加载学生统计数据失败:', error)
    ElMessage.error('加载个人数据失败')
  } finally {
    loading.value = false
  }
}

// 渲染成绩分布图表
const renderScoreChart = () => {
  if (!scoreChartRef.value) return
  
  if (!scoreChartInstance) {
    scoreChartInstance = echarts.init(scoreChartRef.value)
  }
  
  const distribution = statistics.value.scoreDistribution || []
  
  if (distribution.length === 0) {
    scoreChartInstance.clear()
    return
  }
  
  const ranges = distribution.map(item => item.range || item.label)
  const counts = distribution.map(item => item.count || item.value)
  
  scoreChartInstance.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      backgroundColor: 'rgba(30, 41, 59, 0.9)',
      borderColor: 'rgba(255, 255, 255, 0.1)',
      textStyle: {
        color: '#f1f5f9'
      }
    },
    grid: {
      left: '10%',
      right: '10%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ranges,
      axisLabel: {
        color: '#cbd5e1',
        rotate: 0
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.1)'
        }
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        color: '#cbd5e1'
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.1)'
        }
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.05)'
        }
      }
    },
    series: [
      {
        name: '人数',
        type: 'bar',
        data: counts,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#3b82f6' },
            { offset: 1, color: '#1d4ed8' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        label: {
          show: true,
          position: 'top',
          color: '#cbd5e1',
          fontSize: 12
        }
      }
    ]
  })
}

// 窗口大小变化时调整图表
const handleResize = () => {
  if (scoreChartInstance) {
    scoreChartInstance.resize()
  }
}

// 格式化分数
const formatScore = (score) => {
  if (score === null || score === undefined) return '-'
  return Number(score).toFixed(1)
}

// 格式化百分比
const formatPercent = (value) => {
  if (value === null || value === undefined) return '-'
  return `${Number(value).toFixed(1)}%`
}

// 加载管理员/教师统计数据
const loadAdminStatistics = async () => {
  loading.value = true
  try {
    // 并行获取整体统计和成绩统计
    const [overallRes, gradeRes] = await Promise.allSettled([
      getOverallStatistics(),
      getGradeStatistics()
    ])
    
    // 处理整体统计数据
    if (overallRes.status === 'fulfilled' && overallRes.value?.data) {
      statistics.value = { ...overallRes.value.data }
    } else {
      statistics.value = {
        totalStudents: 0,
        totalCourses: 0,
        attendanceRate: 0,
        averageScore: 0,
        classStatistics: []
      }
    }
    
    // 处理成绩统计数据
    if (gradeRes.status === 'fulfilled' && gradeRes.value?.data) {
      const gradeData = gradeRes.value.data
      statistics.value = {
        ...statistics.value,
        scoreDistribution: gradeData.scoreDistribution || [],
        gradeAverage: gradeData.averageScore,
        passRate: gradeData.passRate,
        excellentRate: gradeData.excellentRate,
        highestScore: gradeData.highestScore,
        topCourses: gradeData.topCourses || []
      }
    }
    
    // 如果没有成绩分布数据，尝试从整体统计中获取
    if (!statistics.value.scoreDistribution || statistics.value.scoreDistribution.length === 0) {
      // 可以设置默认的空分布
      statistics.value.scoreDistribution = []
    }
    
    await nextTick()
    renderScoreChart()
  } catch (error) {
    console.error('加载统计数据失败:', error)
    statistics.value = {
      totalStudents: 0,
      totalCourses: 0,
      attendanceRate: 0,
      averageScore: 0,
      classStatistics: [],
      scoreDistribution: [],
      gradeAverage: null,
      passRate: null,
      excellentRate: null,
      highestScore: null,
      topCourses: []
    }
    if (error.message && !error.message.includes('请求失败')) {
      ElMessage.error('加载统计数据失败，请检查后端服务是否启动')
    }
  } finally {
    loading.value = false
  }
}

// 监听统计数据变化，更新图表
watch(() => statistics.value.scoreDistribution, () => {
  nextTick(() => {
    renderScoreChart()
  })
}, { deep: true })

onMounted(() => {
  if (userStore.role === 'student') {
    loadStudentStatistics()
  } else {
    loadAdminStatistics()
  }
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  if (scoreChartInstance) {
    scoreChartInstance.dispose()
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.dashboard-header {
  margin-bottom: 32px;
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

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  background: #1e293b;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid rgba(255, 255, 255, 0.1);
  margin-bottom: 24px;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-card-1 .stat-icon-wrapper {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card-2 .stat-icon-wrapper {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-card-3 .stat-icon-wrapper {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-card-4 .stat-icon-wrapper {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-icon-wrapper {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-icon {
  color: white;
  font-size: 28px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: #f1f5f9;
  margin-bottom: 8px;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #94a3b8;
  font-weight: 500;
}

.charts-row {
  margin-top: 24px;
}

.chart-card {
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
  margin-bottom: 24px;
}

.chart-card :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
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

.chart-container {
  height: 300px;
  padding: 20px;
  background: #0f172a !important;
  border-radius: 8px;
}

.chart-card :deep(.el-card__body) {
  background: #0f172a !important;
  padding: 20px;
}

.chart-card :deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
}

.chart-card :deep(.el-table__header) {
  background: #1e293b;
}

.chart-card :deep(.table-row-even) {
  background: #1e293b;
}

.chart-card :deep(.el-table__row:hover) {
  background: rgba(255, 255, 255, 0.05);
}

/* 学生仪表盘样式 */
.grade-info {
  padding: 10px 0;
}

.grade-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.grade-item:last-child {
  border-bottom: none;
}

.grade-label {
  font-size: 16px;
  color: #94a3b8;
  font-weight: 500;
}

.grade-value {
  font-size: 20px;
  color: #f1f5f9;
  font-weight: 700;
}

.reward-list {
  min-height: 200px;
}

.reward-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.reward-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  transition: all 0.3s ease;
}

.reward-item:hover {
  background: rgba(255, 255, 255, 0.1);
  transform: translateX(4px);
}

.reward-title {
  flex: 1;
  color: #f1f5f9;
  font-size: 14px;
  font-weight: 500;
}

.reward-date {
  color: #94a3b8;
  font-size: 12px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #94a3b8;
  gap: 12px;
}

.empty-state .el-icon {
  font-size: 48px;
  color: #64748b;
}

/* 管理员仪表盘新增样式 */
.empty-chart {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #94a3b8;
  gap: 12px;
  min-height: 300px;
}

.empty-chart .el-icon {
  font-size: 48px;
  color: #64748b;
}
</style>

