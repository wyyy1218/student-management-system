<template>
  <div class="attendance-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ currentView === 'attendance' ? '考勤管理' : '请假管理' }}</span>
          <div>
            <el-button 
              v-if="currentView === 'attendance'"
              type="info" 
              @click="switchView('leave')"
            >
              <el-icon><DocumentChecked /></el-icon>
              请假管理
            </el-button>
            <el-button 
              v-if="currentView === 'leave'"
              type="info" 
              @click="switchView('attendance')"
            >
              <el-icon><Calendar /></el-icon>
              考勤管理
            </el-button>
            <el-button 
              type="success" 
              @click="router.push('/attendance-statistics')" 
              v-if="userStore.role !== 'student' && currentView === 'attendance'"
              style="margin-left: 10px"
            >
              <el-icon><DataAnalysis /></el-icon>
              考勤统计
            </el-button>
            <el-button 
              type="primary" 
              @click="handleRecord" 
              v-if="userStore.role !== 'student' && currentView === 'attendance'" 
              style="margin-left: 10px"
            >
              <el-icon><Plus /></el-icon>
              记录考勤
            </el-button>
            <el-button 
              type="primary" 
              @click="handleSubmit" 
              v-if="userStore.role === 'student' && currentView === 'leave'"
              style="margin-left: 10px"
            >
              <el-icon><Plus /></el-icon>
              提交请假申请
            </el-button>
          </div>
        </div>
      </template>

      <!-- 考勤管理视图 -->
      <template v-if="currentView === 'attendance'">

      <div class="search-bar">
        <el-select
          v-model="searchForm.courseId"
          placeholder="选择课程"
          style="width: 200px"
          clearable
          @change="handleSearch"
        >
          <el-option
            v-for="item in courseList"
            :key="item.courseId"
            :label="item.courseName"
            :value="item.courseId"
          />
        </el-select>
        <el-date-picker
          v-model="searchForm.date"
          type="date"
          placeholder="选择日期"
          style="width: 200px; margin-left: 10px"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          @change="handleSearch"
        />
        <el-button type="primary" @click="handleSearch" style="margin-left: 10px">
          搜索
        </el-button>
      </div>

      <el-table
        :data="tableData"
        v-loading="loading"
        class="attendance-table"
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="studentNumber" label="学号" width="120" align="center" />
        <el-table-column prop="studentName" label="姓名" width="100" align="center" />
        <el-table-column prop="courseName" label="课程" width="150" />
        <el-table-column prop="attendanceDate" label="日期" width="120" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
        <!-- 注意：Attendance表格没有操作列 -->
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
      </template>

      <!-- 请假管理视图 -->
      <template v-if="currentView === 'leave'">
        <div class="search-bar">
          <el-select
            v-model="leaveSearchForm.status"
            placeholder="选择状态"
            style="width: 150px"
            clearable
            @change="handleLeaveSearch"
          >
            <el-option label="待审批" value="待审批" />
            <el-option label="已批准" value="已批准" />
            <el-option label="已拒绝" value="已拒绝" />
          </el-select>
          <el-button type="primary" @click="handleLeaveSearch" style="margin-left: 10px">
            搜索
          </el-button>
        </div>

        <el-table
          :data="leaveTableData"
          v-loading="leaveLoading"
          stripe
          style="width: 100%; margin-top: 20px"
        >
          <el-table-column prop="studentNumber" label="学号" width="120" />
          <el-table-column prop="studentName" label="姓名" width="100" />
          <el-table-column prop="startDate" label="开始日期" width="120" />
          <el-table-column prop="endDate" label="结束日期" width="120" />
          <el-table-column prop="reason" label="请假原因" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="scope">
              <el-tag :type="getLeaveStatusType(scope.row.status)">
                {{ scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="approvedByName" label="审批人" width="120" />
          <el-table-column label="操作" width="150" fixed="right" align="center" v-if="userStore.role !== 'student'">
            <template #default="scope">
              <el-button
                v-if="scope.row.status === '待审批'"
                type="success"
                size="small"
                @click="handleApprove(scope.row, '已批准')"
              >
                批准
              </el-button>
              <el-button
                v-if="scope.row.status === '待审批'"
                type="danger"
                size="small"
                @click="handleApprove(scope.row, '已拒绝')"
              >
                拒绝
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="leavePagination.current"
          v-model:page-size="leavePagination.size"
          :total="leavePagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          style="margin-top: 20px; justify-content: flex-end"
          @size-change="handleLeaveSizeChange"
          @current-change="handleLeaveCurrentChange"
        />
      </template>
    </el-card>

    <!-- 记录考勤对话框 -->
    <el-dialog
      v-model="recordDialogVisible"
      title="记录考勤"
      width="900px"
      @close="handleRecordDialogClose"
    >
      <el-form :model="recordForm" label-width="120px">
        <el-form-item label="选择课程">
          <el-select v-model="recordForm.courseId" placeholder="请选择课程" style="width: 100%" @change="loadAttendanceSheet">
            <el-option
              v-for="item in courseList"
              :key="item.courseId"
              :label="item.courseName"
              :value="item.courseId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="选择日期">
          <el-date-picker
            v-model="recordForm.date"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="loadAttendanceSheet"
          />
        </el-form-item>
      </el-form>
      
      <el-table :data="attendanceSheet" style="margin-top: 20px" max-height="400" class="attendance-record-table">
        <el-table-column prop="studentNumber" label="学号" width="120" align="center" />
        <el-table-column prop="studentName" label="姓名" width="100" align="center" />
        <el-table-column label="考勤状态" width="200" align="center">
          <template #default="scope">
            <el-select v-model="scope.row.status" style="width: 100%">
              <el-option label="出勤" value="出勤" />
              <el-option label="迟到" value="迟到" />
              <el-option label="早退" value="早退" />
              <el-option label="请假" value="请假" />
              <el-option label="缺席" value="缺席" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="备注" width="200">
          <template #default="scope">
            <el-input v-model="scope.row.notes" placeholder="备注" />
          </template>
        </el-table-column>
      </el-table>
      
      <template #footer>
        <el-button @click="recordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRecordSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 提交请假对话框 -->
    <el-dialog
      v-model="submitDialogVisible"
      title="提交请假申请"
      width="600px"
      @close="handleSubmitDialogClose"
    >
      <el-form
        ref="leaveFormRef"
        :model="leaveForm"
        :rules="leaveRules"
        label-width="120px"
      >
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="leaveForm.startDate"
            type="date"
            placeholder="选择开始日期"
            style="width: 100%"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="leaveForm.endDate"
            type="date"
            placeholder="选择结束日期"
            style="width: 100%"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="请假原因" prop="reason">
          <el-input v-model="leaveForm.reason" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitConfirm" :loading="submitLoading">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, DataAnalysis, DocumentChecked, Calendar } from '@element-plus/icons-vue'
import { getAttendancePage, getAttendanceSheet, batchRecordAttendance } from '@/api/attendance'
import { getAllCourses } from '@/api/course'
import { getEnrollmentsByCourseId } from '@/api/enrollment'
import { getStudentById } from '@/api/student'
import { getLeaveApplicationPage, submitLeaveApplication, approveLeaveApplication } from '@/api/leave'
import { useUserStore } from '@/store/user'

const router = useRouter()

const userStore = useUserStore()

// 视图切换
const currentView = ref('attendance')

// 考勤管理相关
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const courseList = ref([])
const recordDialogVisible = ref(false)
const attendanceSheet = ref([])

// 请假管理相关
const leaveLoading = ref(false)
const leaveTableData = ref([])
const submitDialogVisible = ref(false)
const leaveFormRef = ref(null)

const searchForm = reactive({
  courseId: null,
  date: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const recordForm = reactive({
  courseId: null,
  date: new Date().toISOString().split('T')[0]
})

// 请假管理表单
const leaveSearchForm = reactive({
  status: null
})

const leavePagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const leaveForm = reactive({
  studentId: null,
  startDate: '',
  endDate: '',
  reason: ''
})

const leaveRules = {
  startDate: [
    { required: true, message: '请选择开始日期', trigger: 'change' }
  ],
  endDate: [
    { required: true, message: '请选择结束日期', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请输入请假原因', trigger: 'blur' }
  ]
}

const getStatusType = (status) => {
  const typeMap = {
    '出勤': 'success',
    '迟到': 'warning',
    '早退': 'warning',
    '请假': 'info',
    '缺席': 'danger'
  }
  return typeMap[status] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAttendancePage({
      current: pagination.current,
      size: pagination.size,
      courseId: searchForm.courseId || undefined,
      date: searchForm.date || undefined
    })
    
    // 后端已经进行了去重处理，直接使用返回的数据
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const loadCourses = async () => {
  try {
    const res = await getAllCourses()
    courseList.value = res.data
  } catch (error) {
    ElMessage.error('加载课程列表失败')
  }
}

const loadAttendanceSheet = async () => {
  if (!recordForm.courseId || !recordForm.date) return
  
  try {
    // 先尝试获取已有考勤记录
    const res = await getAttendanceSheet(recordForm.courseId, recordForm.date)
    const existingRecords = res.data
    
    // 获取选课学生列表
    const enrollRes = await getEnrollmentsByCourseId(recordForm.courseId)
    const enrollments = enrollRes.data
    
    // 构建考勤表
    attendanceSheet.value = await Promise.all(enrollments.map(async (enrollment) => {
      const studentRes = await getStudentById(enrollment.studentId)
      const existing = existingRecords.find(r => r.studentId === enrollment.studentId)
      
      return {
        studentId: enrollment.studentId,
        courseId: recordForm.courseId,
        studentNumber: studentRes.data.studentNumber,
        studentName: studentRes.data.name,
        attendanceDate: recordForm.date,
        status: existing?.status || '出勤',
        notes: existing?.notes || ''
      }
    }))
  } catch (error) {
    ElMessage.error('加载考勤表失败')
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleSizeChange = () => {
  loadData()
}

const handleCurrentChange = () => {
  loadData()
}

const handleRecord = () => {
  recordDialogVisible.value = true
  recordForm.courseId = null
  recordForm.date = new Date().toISOString().split('T')[0]
  attendanceSheet.value = []
}

const handleRecordSubmit = async () => {
  if (!recordForm.courseId || !recordForm.date) {
    ElMessage.warning('请选择课程和日期')
    return
  }
  
  const attendanceList = attendanceSheet.value.map(item => ({
    studentId: item.studentId,
    courseId: item.courseId,
    attendanceDate: item.attendanceDate,
    status: item.status,
    notes: item.notes
  }))
  
  submitLoading.value = true
  try {
    await batchRecordAttendance(attendanceList)
    ElMessage.success('考勤记录成功')
    recordDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('考勤记录失败')
  } finally {
    submitLoading.value = false
  }
}

const handleRecordDialogClose = () => {
  recordForm.courseId = null
  recordForm.date = new Date().toISOString().split('T')[0]
  attendanceSheet.value = []
}

// 视图切换
const switchView = (view) => {
  currentView.value = view
  if (view === 'leave') {
    loadLeaveData()
  }
}

// 请假管理相关方法
const getLeaveStatusType = (status) => {
  const typeMap = {
    '待审批': 'warning',
    '已批准': 'success',
    '已拒绝': 'danger'
  }
  return typeMap[status] || ''
}

const loadLeaveData = async () => {
  leaveLoading.value = true
  try {
    const res = await getLeaveApplicationPage({
      current: leavePagination.current,
      size: leavePagination.size,
      status: leaveSearchForm.status || undefined,
      studentId: userStore.role === 'student' ? parseInt(userStore.userId) : undefined
    })
    leaveTableData.value = res.data.records
    leavePagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    leaveLoading.value = false
  }
}

const handleLeaveSearch = () => {
  leavePagination.current = 1
  loadLeaveData()
}

const handleLeaveSizeChange = () => {
  loadLeaveData()
}

const handleLeaveCurrentChange = () => {
  loadLeaveData()
}

const handleSubmit = () => {
  leaveForm.studentId = parseInt(userStore.userId)
  submitDialogVisible.value = true
}

const handleSubmitConfirm = async () => {
  if (!leaveFormRef.value) return
  
  await leaveFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await submitLeaveApplication(leaveForm)
        ElMessage.success('请假申请提交成功')
        submitDialogVisible.value = false
        loadLeaveData()
      } catch (error) {
        ElMessage.error('提交失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleApprove = async (row, status) => {
  try {
    await ElMessageBox.confirm(`确定要${status === '已批准' ? '批准' : '拒绝'}该请假申请吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await approveLeaveApplication(row.leaveId, status)
    ElMessage.success('审批成功')
    loadLeaveData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('审批失败')
    }
  }
}

const handleSubmitDialogClose = () => {
  Object.assign(leaveForm, {
    studentId: null,
    startDate: '',
    endDate: '',
    reason: ''
  })
  leaveFormRef.value?.resetFields()
}

onMounted(() => {
  loadData()
  loadCourses()
})
</script>

<style scoped>
.attendance-page {
  padding: 0;
}

.attendance-page :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.attendance-page :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.attendance-page :deep(.el-card__body) {
  background: #1e293b !important;
  padding: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #f1f5f9;
  font-size: 18px;
  font-weight: 600;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
}

.attendance-table {
  width: 100% !important;
}

/* 确保表头和表体的列宽度完全一致 - 使用固定布局 */
.attendance-table :deep(.el-table__header),
.attendance-table :deep(.el-table__body) {
  table-layout: fixed !important;
  width: 100% !important;
}

/* 确保表头和表体的每一列宽度完全一致 */
.attendance-table :deep(.el-table__header th),
.attendance-table :deep(.el-table__body td) {
  box-sizing: border-box !important;
}

/* 强制所有设置了align="center"的列表头和内容居中对齐 */
.attendance-table :deep(.el-table__header th.is-center),
.attendance-table :deep(.el-table__body td.is-center),
.attendance-table :deep(.el-table__header .el-table__cell.is-center),
.attendance-table :deep(.el-table__body .el-table__cell.is-center) {
  text-align: center !important;
}

/* 通过属性选择器确保对齐 - 不依赖列索引 */
.attendance-table :deep(.el-table__header th[class*="is-center"]),
.attendance-table :deep(.el-table__body td[class*="is-center"]) {
  text-align: center !important;
}

/* 确保表头和表体的单元格内容垂直居中 */
.attendance-table :deep(.el-table__header th),
.attendance-table :deep(.el-table__body td) {
  vertical-align: middle;
}

/* 确保表头和表体的列对齐 - 同步滚动 */
.attendance-table :deep(.el-table__header-wrapper) {
  overflow: hidden;
}

.attendance-table :deep(.el-table__body-wrapper) {
  overflow-x: auto;
}

/* 考勤记录对话框中的表格样式 - 确保表头对齐 */
.attendance-record-table :deep(.el-table__header),
.attendance-record-table :deep(.el-table__body) {
  table-layout: fixed !important;
  width: 100% !important;
}

.attendance-record-table :deep(.el-table__header th),
.attendance-record-table :deep(.el-table__body td) {
  box-sizing: border-box !important;
  vertical-align: middle;
}

.attendance-record-table :deep(.el-table__header th.is-center),
.attendance-record-table :deep(.el-table__body td.is-center),
.attendance-record-table :deep(.el-table__header .el-table__cell.is-center),
.attendance-record-table :deep(.el-table__body .el-table__cell.is-center) {
  text-align: center !important;
}

.attendance-record-table :deep(.el-table__header-wrapper) {
  overflow: hidden;
}
</style>
