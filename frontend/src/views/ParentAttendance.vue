<template>
  <div class="parent-attendance">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>考勤记录</span>
        </div>
      </template>

      <div class="filter-bar">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
          style="width: 300px"
        />
      </div>

      <el-table
        :data="attendanceList"
        v-loading="loading"
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="courseName" label="课程" />
        <el-table-column label="日期" width="140">
          <template #default="scope">
            {{ formatDate(scope.row.attendanceDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />

      <div v-if="!loading && attendanceList.length === 0" class="empty-state">
        <el-empty description="暂无考勤记录" />
      </div>
    </el-card>

    <el-card style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>请假记录</span>
        </div>
      </template>

      <el-table
        :data="leaveList"
        v-loading="leaveLoading"
        stripe
        style="width: 100%"
      >
        <el-table-column label="开始日期" width="120">
          <template #default="scope">
            {{ formatDate(scope.row.startDate) }}
          </template>
        </el-table-column>
        <el-table-column label="结束日期" width="120">
          <template #default="scope">
            {{ formatDate(scope.row.endDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getLeaveStatusType(scope.row.status)" size="small">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="请假原因" show-overflow-tooltip />
        <el-table-column label="审批人" width="120">
          <template #default="scope">
            {{ scope.row.approvedByName || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="审批时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.approvedTime) }}
          </template>
        </el-table-column>
      </el-table>

      <div v-if="!leaveLoading && leaveList.length === 0" class="empty-state">
        <el-empty description="暂无请假记录" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyStudent } from '@/api/parent'
import { getAttendancePage } from '@/api/attendance'
import { getLeaveApplicationPage } from '@/api/leave'

const loading = ref(false)
const leaveLoading = ref(false)
const studentId = ref(null)
const dateRange = ref(null)
const attendanceList = ref([])
const leaveList = ref([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const getStatusType = (status) => {
  const map = {
    '出勤': 'success',
    '缺席': 'danger',
    '请假': 'warning',
    '迟到': 'info'
  }
  return map[status] || ''
}

const getLeaveStatusType = (status) => {
  const map = {
    '已批准': 'success',
    '待审批': 'warning',
    '已拒绝': 'danger'
  }
  return map[status] || ''
}

const formatDate = (date) => {
  if (!date) return '-'
  if (typeof date === 'string') {
    return date.split('T')[0]
  }
  return date
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  if (typeof dateTime === 'string') {
    return dateTime.replace('T', ' ').substring(0, 19)
  }
  return dateTime
}

const loadStudentId = async () => {
  try {
    const res = await getMyStudent()
    if (res.data && res.data.studentId) {
      studentId.value = res.data.studentId
      await Promise.all([loadAttendance(), loadLeave()])
    }
  } catch (error) {
    ElMessage.error('加载学生信息失败')
  }
}

const loadAttendance = async () => {
  if (!studentId.value) return
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      studentId: studentId.value
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.dateFrom = dateRange.value[0]
      params.dateTo = dateRange.value[1]
    }
    const res = await getAttendancePage(params)
    attendanceList.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载考勤记录失败')
  } finally {
    loading.value = false
  }
}

const loadLeave = async () => {
  if (!studentId.value) return
  leaveLoading.value = true
  try {
    const res = await getLeaveApplicationPage({
      current: 1,
      size: 100,
      studentId: studentId.value
    })
    leaveList.value = res.data?.records || []
  } catch (error) {
    ElMessage.error('加载请假记录失败')
  } finally {
    leaveLoading.value = false
  }
}

const handleDateChange = () => {
  pagination.current = 1
  loadAttendance()
}

const handleSizeChange = () => {
  loadAttendance()
}

const handleCurrentChange = () => {
  loadAttendance()
}

onMounted(() => {
  loadStudentId()
})
</script>

<style scoped>
.parent-attendance {
  padding: 0;
}

.parent-attendance :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.parent-attendance :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.card-header {
  color: #f1f5f9;
  font-size: 18px;
  font-weight: 600;
}

.filter-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.empty-state {
  padding: 40px;
}
</style>

