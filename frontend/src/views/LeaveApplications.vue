<template>
  <div class="leave-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>请假管理</span>
          <el-button type="primary" @click="handleSubmit" v-if="userStore.role === 'student'">
            <el-icon><Plus /></el-icon>
            提交请假申请
          </el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-select
          v-model="searchForm.status"
          placeholder="选择状态"
          style="width: 150px"
          clearable
          @change="handleSearch"
        >
          <el-option label="待审批" value="待审批" />
          <el-option label="已批准" value="已批准" />
          <el-option label="已拒绝" value="已拒绝" />
        </el-select>
        <el-button type="primary" @click="handleSearch" style="margin-left: 10px">
          搜索
        </el-button>
      </div>

      <el-table
        :data="tableData"
        v-loading="loading"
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
            <el-tag :type="getStatusType(scope.row.status)">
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
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <!-- 提交请假对话框 -->
    <el-dialog
      v-model="submitDialogVisible"
      title="提交请假申请"
      width="600px"
      @close="handleSubmitDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="form.startDate"
            type="date"
            placeholder="选择开始日期"
            style="width: 100%"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="form.endDate"
            type="date"
            placeholder="选择结束日期"
            style="width: 100%"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="请假原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="4" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLeaveApplicationPage, submitLeaveApplication, approveLeaveApplication } from '@/api/leave'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const submitDialogVisible = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  studentId: null,
  startDate: '',
  endDate: '',
  reason: ''
})

const rules = {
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
    '待审批': 'warning',
    '已批准': 'success',
    '已拒绝': 'danger'
  }
  return typeMap[status] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getLeaveApplicationPage({
      current: pagination.current,
      size: pagination.size,
      status: searchForm.status || undefined,
      studentId: userStore.role === 'student' ? parseInt(userStore.userId) : undefined
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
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

const handleSubmit = () => {
  form.studentId = parseInt(userStore.userId)
  submitDialogVisible.value = true
}

const handleSubmitConfirm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await submitLeaveApplication(form)
        ElMessage.success('请假申请提交成功')
        submitDialogVisible.value = false
        loadData()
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
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('审批失败')
    }
  }
}

const handleSubmitDialogClose = () => {
  Object.assign(form, {
    studentId: null,
    startDate: '',
    endDate: '',
    reason: ''
  })
  formRef.value?.resetFields()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.leave-page {
  padding: 0;
}

.leave-page :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.leave-page :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.leave-page :deep(.el-card__body) {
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

.leave-page :deep(.el-table) {
  background: #0f172a !important;
}

.leave-page :deep(.el-table th) {
  background: #1e293b !important;
  color: #cbd5e1 !important;
}

.leave-page :deep(.el-table td) {
  background: #0f172a !important;
  color: #e2e8f0 !important;
}

.leave-page :deep(.el-table__body tr:hover td) {
  background: rgba(255, 255, 255, 0.05) !important;
}

/* 强制状态列（第6列）和操作列表头和内容居中 - 使用列索引直接设置 */
.leave-page :deep(.el-table__header tr th:nth-child(6)),
.leave-page :deep(.el-table__body tr td:nth-child(6)) {
  text-align: center !important;
}

/* 强制操作列（固定列）居中 */
.leave-page :deep(.el-table__fixed-right th),
.leave-page :deep(.el-table__fixed-right td) {
  text-align: center !important;
}
</style>

