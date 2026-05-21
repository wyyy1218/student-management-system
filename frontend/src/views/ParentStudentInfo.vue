<template>
  <div class="parent-student-info">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>学生信息</span>
        </div>
      </template>

      <div v-loading="loading" v-if="studentInfo" class="student-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ studentInfo.name }}</el-descriptions-item>
          <el-descriptions-item label="学号">{{ studentInfo.studentNumber }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ studentInfo.gender }}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{ studentInfo.age }}</el-descriptions-item>
          <el-descriptions-item label="班级">{{ studentInfo.className || '-' }}</el-descriptions-item>
          <el-descriptions-item label="班主任">{{ studentInfo.headTeacherName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ studentInfo.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ studentInfo.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="地址" :span="2">{{ studentInfo.address || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-else class="empty-state">
        <el-empty description="暂无学生信息" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyStudent } from '@/api/parent'

const loading = ref(false)
const studentInfo = ref(null)

const loadStudentInfo = async () => {
  loading.value = true
  try {
    const res = await getMyStudent()
    studentInfo.value = res.data
  } catch (error) {
    ElMessage.error('加载学生信息失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStudentInfo()
})
</script>

<style scoped>
.parent-student-info {
  padding: 0;
}

.parent-student-info :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.parent-student-info :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.card-header {
  color: #f1f5f9;
  font-size: 18px;
  font-weight: 600;
}

.student-detail {
  padding: 20px;
}

.parent-student-info :deep(.el-descriptions) {
  background: transparent;
}

/* 表格整体样式 */
.parent-student-info :deep(.el-descriptions__table) {
  background: transparent !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  width: 100%;
}

/* 表头单元格样式 */
.parent-student-info :deep(.el-descriptions__table th) {
  background: #1e293b !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #94a3b8 !important;
  font-weight: 500;
  padding: 12px 16px;
}

/* 数据单元格样式 */
.parent-student-info :deep(.el-descriptions__table td) {
  background: #1e293b !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #f1f5f9 !important;
  padding: 12px 16px;
}

/* 标签列样式 */
.parent-student-info :deep(.el-descriptions__label) {
  color: #94a3b8 !important;
  font-weight: 500;
  background: #1e293b !important;
}

/* 内容列样式 */
.parent-student-info :deep(.el-descriptions__content) {
  color: #f1f5f9 !important;
  background: #1e293b !important;
  font-weight: 400;
}

/* 确保所有边框都是深色 */
.parent-student-info :deep(.el-descriptions__table th.el-descriptions__cell),
.parent-student-info :deep(.el-descriptions__table td.el-descriptions__cell) {
  border-color: rgba(255, 255, 255, 0.1) !important;
  background: #1e293b !important;
}

/* 移除所有白色背景和半透明效果 */
.parent-student-info :deep(.el-descriptions__table) {
  background-color: transparent !important;
}

.parent-student-info :deep(.el-descriptions__table tr) {
  background-color: transparent !important;
}

/* 确保表格容器也是深色 */
.parent-student-info :deep(.el-descriptions__body) {
  background: transparent !important;
}

/* 移除可能的白色背景层 */
.parent-student-info :deep(.el-descriptions__table tbody),
.parent-student-info :deep(.el-descriptions__table thead) {
  background: transparent !important;
}

/* 确保所有行都是透明背景 */
.parent-student-info :deep(.el-descriptions__table tbody tr),
.parent-student-info :deep(.el-descriptions__table thead tr) {
  background: transparent !important;
}

/* 覆盖 Element Plus 默认的白色背景 */
.parent-student-info :deep(.el-descriptions__table tbody tr td),
.parent-student-info :deep(.el-descriptions__table thead tr th) {
  background: #1e293b !important;
}

/* 增强文字对比度 */
.parent-student-info :deep(.el-descriptions__label) {
  color: #cbd5e1 !important;
}

.parent-student-info :deep(.el-descriptions__content) {
  color: #f1f5f9 !important;
  font-weight: 500;
}

.empty-state {
  padding: 40px;
}
</style>

