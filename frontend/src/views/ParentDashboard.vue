<template>
  <div class="parent-dashboard">
    <div class="dashboard-header" v-if="showTitle">
      <h1 class="page-title">家长仪表盘</h1>
      <p class="page-subtitle">查看关联学生的学习情况</p>
    </div>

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
            <el-icon class="stat-icon"><Bell /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ studentStats.unreadNotifications || 0 }}</div>
            <div class="stat-label">未读通知</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="24" class="info-row">
      <el-col :xs="24" :md="12">
        <el-card class="info-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon class="header-icon"><User /></el-icon>
              <span>学生信息</span>
            </div>
          </template>
          <div v-if="studentInfo" class="student-info">
            <div class="info-item">
              <span class="info-label">姓名：</span>
              <span class="info-value">{{ studentInfo.name }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">学号：</span>
              <span class="info-value">{{ studentInfo.studentNumber }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">班级：</span>
              <span class="info-value">{{ studentInfo.className || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">性别：</span>
              <span class="info-value">{{ studentInfo.gender || '-' }}</span>
            </div>
          </div>
          <div v-else class="empty-state">
            <el-icon><InfoFilled /></el-icon>
            <span>暂无学生信息</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card class="info-card" shadow="hover">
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
    </el-row>

    <el-row :gutter="24" class="charts-row">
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
      <el-col :xs="24" :md="12">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon class="header-icon"><Bell /></el-icon>
              <span>最近通知</span>
            </div>
          </template>
          <div class="notification-list">
            <div v-if="recentNotifications && recentNotifications.length > 0" class="notification-items">
              <div 
                v-for="(item, index) in recentNotifications.slice(0, 5)" 
                :key="index"
                class="notification-item"
              >
                <div class="notification-title">{{ item.title }}</div>
                <div class="notification-time">{{ item.sendTime }}</div>
              </div>
            </div>
            <div v-else class="empty-state">
              <el-icon><InfoFilled /></el-icon>
              <span>暂无通知</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Trophy, Document, Calendar, Bell, User, Medal, InfoFilled } from '@element-plus/icons-vue'
import { getMyStudent } from '@/api/parent'
import { getGradesByStudentId } from '@/api/grade'
import { getAttendancePage } from '@/api/attendance'
import { getMyNotifications } from '@/api/notification'
import { getRewardPunishmentPage } from '@/api/reward'

const { showTitle } = defineProps({
  showTitle: {
    type: Boolean,
    default: true
  }
})

const loading = ref(false)
const studentInfo = ref(null)
const studentStats = reactive({
  averageScore: '0.0',
  enrolledCourses: 0,
  attendanceRate: 0,
  unreadNotifications: 0,
  totalCredits: 0,
  completedCredits: 0,
  gpa: '0.0',
  recentRewards: []
})
const recentNotifications = ref([])

const loadStudentInfo = async () => {
  try {
    const res = await getMyStudent()
    studentInfo.value = res.data
    if (studentInfo.value && studentInfo.value.studentId) {
      await loadStudentStats(studentInfo.value.studentId)
    }
  } catch (error) {
    ElMessage.error('加载学生信息失败')
  }
}

const loadStudentStats = async (studentId) => {
  loading.value = true
  try {
    // 加载成绩
    const gradesRes = await getGradesByStudentId(studentId)
    const grades = gradesRes.data || []
    if (grades.length > 0) {
      const totalScore = grades.reduce((sum, g) => sum + (parseFloat(g.totalScore) || 0), 0)
      studentStats.averageScore = (totalScore / grades.length).toFixed(1)
      studentStats.enrolledCourses = grades.length
      
      // 计算学分
      const totalCredits = grades.reduce((sum, g) => sum + (g.credits || 0), 0)
      const completedCredits = grades.filter(g => (parseFloat(g.totalScore) || 0) >= 60)
        .reduce((sum, g) => sum + (g.credits || 0), 0)
      studentStats.totalCredits = totalCredits
      studentStats.completedCredits = completedCredits
      
      // 计算GPA（简化版）
      let totalPoints = 0
      let totalCreditHours = 0
      grades.forEach(g => {
        const score = parseFloat(g.totalScore) || 0
        const credits = g.credits || 0
        let points = 0
        if (score >= 90) points = 4.0
        else if (score >= 80) points = 3.0
        else if (score >= 70) points = 2.0
        else if (score >= 60) points = 1.0
        totalPoints += points * credits
        totalCreditHours += credits
      })
      studentStats.gpa = totalCreditHours > 0 ? (totalPoints / totalCreditHours).toFixed(2) : '0.0'
    }
    
    // 加载考勤
    const attendanceRes = await getAttendancePage({
      current: 1,
      size: 1000,
      studentId: studentId
    })
    const attendances = attendanceRes.data?.records || []
    if (attendances.length > 0) {
      const presentCount = attendances.filter(a => a.status === '出勤').length
      studentStats.attendanceRate = Math.round((presentCount / attendances.length) * 100)
    }
    
    // 加载奖励处分
    const rewardRes = await getRewardPunishmentPage({
      current: 1,
      size: 10,
      studentId: studentId
    })
    studentStats.recentRewards = rewardRes.data?.records || []
    
    // 加载通知
    const notificationRes = await getMyNotifications({
      current: 1,
      size: 10
    })
    recentNotifications.value = notificationRes.data?.records || []
    studentStats.unreadNotifications = recentNotifications.value.length
  } catch (error) {
    ElMessage.error('加载统计数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStudentInfo()
})
</script>

<style scoped>
.parent-dashboard {
  padding: 0;
}

.dashboard-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 600;
  color: #f1f5f9;
  margin: 0 0 8px 0;
}

.page-subtitle {
  font-size: 14px;
  color: #94a3b8;
  margin: 0;
}

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all 0.3s ease;
  height: 100%;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
  border-color: rgba(59, 130, 246, 0.4);
}

.stat-icon-wrapper {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(59, 130, 246, 0.1);
}

.stat-card-1 .stat-icon-wrapper {
  background: rgba(245, 158, 11, 0.1);
}

.stat-card-2 .stat-icon-wrapper {
  background: rgba(59, 130, 246, 0.1);
}

.stat-card-3 .stat-icon-wrapper {
  background: rgba(34, 197, 94, 0.1);
}

.stat-card-4 .stat-icon-wrapper {
  background: rgba(168, 85, 247, 0.1);
}

.stat-icon {
  font-size: 32px;
  color: #3b82f6;
}

.stat-card-1 .stat-icon {
  color: #f59e0b;
}

.stat-card-2 .stat-icon {
  color: #3b82f6;
}

.stat-card-3 .stat-icon {
  color: #22c55e;
}

.stat-card-4 .stat-icon {
  color: #a855f7;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #f1f5f9;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #94a3b8;
}

.info-row {
  margin-bottom: 24px;
}

.info-card,
.chart-card {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
  height: 100%;
}

.info-card :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #f1f5f9;
  font-size: 16px;
  font-weight: 600;
}

.header-icon {
  font-size: 20px;
  color: #3b82f6;
}

.student-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-label {
  color: #94a3b8;
  font-size: 14px;
  min-width: 60px;
}

.info-value {
  color: #e2e8f0;
  font-size: 14px;
}

.grade-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.grade-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.grade-label {
  color: #94a3b8;
  font-size: 14px;
}

.grade-value {
  color: #e2e8f0;
  font-size: 16px;
  font-weight: 600;
}

.reward-list,
.notification-list {
  min-height: 200px;
}

.reward-items,
.notification-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.reward-item,
.notification-item {
  padding: 12px;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.05);
  display: flex;
  align-items: center;
  gap: 12px;
}

.reward-item {
  justify-content: space-between;
}

.reward-title {
  flex: 1;
  color: #e2e8f0;
  font-size: 14px;
}

.reward-date {
  color: #94a3b8;
  font-size: 12px;
}

.notification-item {
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
}

.notification-title {
  color: #e2e8f0;
  font-size: 14px;
  font-weight: 500;
}

.notification-time {
  color: #94a3b8;
  font-size: 12px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #94a3b8;
  gap: 8px;
}

.empty-state .el-icon {
  font-size: 32px;
}
</style>

