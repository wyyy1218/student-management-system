<template>
  <div class="parent-grades">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>学生成绩</span>
        </div>
      </template>

      <el-table
        :data="gradeList"
        v-loading="loading"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="credits" label="学分" width="80" align="center" />
        <el-table-column prop="examScore" label="考试成绩" width="100" align="center" />
        <el-table-column prop="usualScore" label="平时成绩" width="100" align="center" />
        <el-table-column prop="totalScore" label="总评成绩" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getScoreType(scope.row.totalScore)" size="small">
              {{ scope.row.totalScore }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="gradeLevel" label="等级" width="80" align="center">
          <template #default="scope">
            {{ scope.row.gradeLevel || '-' }}
          </template>
        </el-table-column>
      </el-table>

      <div class="summary" v-if="gradeList.length > 0">
        <el-card class="summary-card">
          <div class="summary-content">
            <div class="summary-item">
              <span class="summary-label">平均成绩：</span>
              <span class="summary-value">{{ averageScore }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">总学分：</span>
              <span class="summary-value">{{ totalCredits }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">已修学分：</span>
              <span class="summary-value">{{ completedCredits }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">GPA：</span>
              <span class="summary-value">{{ gpa }}</span>
            </div>
          </div>
        </el-card>
      </div>

      <div v-if="!loading && gradeList.length === 0" class="empty-state">
        <el-empty description="暂无成绩记录" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyStudent } from '@/api/parent'
import { getGradesByStudentId } from '@/api/grade'

const loading = ref(false)
const studentId = ref(null)
const gradeList = ref([])

const averageScore = computed(() => {
  if (gradeList.value.length === 0) return '0.0'
  const total = gradeList.value.reduce((sum, g) => sum + (parseFloat(g.totalScore) || 0), 0)
  return (total / gradeList.value.length).toFixed(1)
})

const totalCredits = computed(() => {
  return gradeList.value.reduce((sum, g) => sum + (g.credits || 0), 0)
})

const completedCredits = computed(() => {
  return gradeList.value
    .filter(g => (parseFloat(g.totalScore) || 0) >= 60)
    .reduce((sum, g) => sum + (g.credits || 0), 0)
})

const gpa = computed(() => {
  if (gradeList.value.length === 0) return '0.0'
  let totalPoints = 0
  let totalCreditHours = 0
  gradeList.value.forEach(g => {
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
  return totalCreditHours > 0 ? (totalPoints / totalCreditHours).toFixed(2) : '0.0'
})

const getScoreType = (score) => {
  const num = parseFloat(score) || 0
  if (num >= 90) return 'success'
  if (num >= 80) return ''
  if (num >= 70) return 'warning'
  if (num >= 60) return 'info'
  return 'danger'
}

const loadStudentId = async () => {
  try {
    const res = await getMyStudent()
    if (res.data && res.data.studentId) {
      studentId.value = res.data.studentId
      await loadGrades()
    }
  } catch (error) {
    ElMessage.error('加载学生信息失败')
  }
}

const loadGrades = async () => {
  if (!studentId.value) return
  loading.value = true
  try {
    const res = await getGradesByStudentId(studentId.value)
    gradeList.value = res.data || []
  } catch (error) {
    ElMessage.error('加载成绩失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStudentId()
})
</script>

<style scoped>
.parent-grades {
  padding: 0;
}

.parent-grades :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.parent-grades :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.card-header {
  color: #f1f5f9;
  font-size: 18px;
  font-weight: 600;
}

.summary {
  margin-top: 20px;
}

.summary-card {
  background: rgba(15, 23, 42, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.summary-content {
  display: flex;
  gap: 32px;
  flex-wrap: wrap;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.summary-label {
  color: #94a3b8;
  font-size: 14px;
}

.summary-value {
  color: #e2e8f0;
  font-size: 16px;
  font-weight: 600;
}

.empty-state {
  padding: 40px;
}
</style>

