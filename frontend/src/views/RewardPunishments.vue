<template>
  <div class="reward-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>奖励处分管理</span>
          <el-button type="primary" @click="handleAdd" v-if="userStore.role !== 'student'">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-select
          v-model="searchForm.type"
          placeholder="选择类型"
          style="width: 150px"
          clearable
          @change="handleSearch"
        >
          <el-option label="奖励" value="奖励" />
          <el-option label="处分" value="处分" />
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
        <el-table-column prop="type" label="类型" width="80" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === '奖励' ? 'success' : 'danger'">
              {{ scope.row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" width="200" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="issueDate" label="日期" width="120" />
        <el-table-column prop="issuedByName" label="颁发人" width="120" />
        <el-table-column label="操作" width="150" fixed="right" align="center" v-if="userStore.role === 'admin'">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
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

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="学生" prop="studentId">
          <el-select v-model="form.studentId" placeholder="请选择学生" style="width: 100%" filterable>
            <el-option
              v-for="item in studentList"
              :key="item.studentId"
              :label="`${item.studentNumber} - ${item.name}`"
              :value="item.studentId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio label="奖励">奖励</el-radio>
            <el-radio label="处分">处分</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="日期" prop="issueDate">
          <el-date-picker
            v-model="form.issueDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRewardPunishmentPage, addRewardPunishment, updateRewardPunishment, deleteRewardPunishment } from '@/api/reward'
import { getStudentPage } from '@/api/student'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const studentList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  type: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  rpId: null,
  studentId: null,
  type: '奖励',
  title: '',
  description: '',
  issueDate: new Date().toISOString().split('T')[0],
  issuedBy: null
})

const rules = {
  studentId: [
    { required: true, message: '请选择学生', trigger: 'change' }
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入描述', trigger: 'blur' }
  ],
  issueDate: [
    { required: true, message: '请选择日期', trigger: 'change' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑记录' : '添加记录')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRewardPunishmentPage({
      current: pagination.current,
      size: pagination.size,
      type: searchForm.type || undefined
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const loadStudents = async () => {
  try {
    const res = await getStudentPage({ current: 1, size: 1000 })
    studentList.value = res.data.records
  } catch (error) {
    ElMessage.error('加载学生列表失败')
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

const handleAdd = () => {
  isEdit.value = false
  form.issuedBy = parseInt(userStore.userId)
  dialogVisible.value = true
  resetForm()
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogVisible.value = true
  Object.assign(form, {
    rpId: row.rpId,
    studentId: row.studentId,
    type: row.type,
    title: row.title,
    description: row.description,
    issueDate: row.issueDate,
    issuedBy: row.issuedBy
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteRewardPunishment(row.rpId)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await updateRewardPunishment(form)
          ElMessage.success('更新成功')
        } else {
          await addRewardPunishment(form)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDialogClose = () => {
  resetForm()
  formRef.value?.resetFields()
}

const resetForm = () => {
  Object.assign(form, {
    rpId: null,
    studentId: null,
    type: '奖励',
    title: '',
    description: '',
    issueDate: new Date().toISOString().split('T')[0],
    issuedBy: parseInt(userStore.userId)
  })
}

onMounted(() => {
  loadData()
  loadStudents()
})
</script>

<style scoped>
.reward-page {
  padding: 0;
}

.reward-page :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.reward-page :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.reward-page :deep(.el-card__body) {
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

/* 强制类型列（第3列）和操作列表头和内容居中 - 使用列索引直接设置 */
:deep(.el-table__header tr th:nth-child(3)),
:deep(.el-table__body tr td:nth-child(3)) {
  text-align: center !important;
}

/* 强制操作列（固定列）居中 */
:deep(.el-table__fixed-right th),
:deep(.el-table__fixed-right td) {
  text-align: center !important;
}
</style>

