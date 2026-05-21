<template>
  <div class="parents-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>家长管理</span>
          <div>
            <el-button type="success" @click="router.push('/parent-relation')" v-if="userStore.role !== 'student'">
              <el-icon><Link /></el-icon>
              学生-家长关联管理
            </el-button>
            <el-button type="primary" @click="handleAdd" v-if="userStore.role === 'admin'" style="margin-left: 10px">
              <el-icon><Plus /></el-icon>
              添加家长
            </el-button>
          </div>
        </div>
      </template>

      <div class="search-bar">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索用户名、邮箱或电话"
          style="width: 300px"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="handleSearch" style="margin-left: 10px">
          搜索
        </el-button>
      </div>

      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        class="parent-list-table"
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="relationship" label="关系" width="100" />
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="studentNumber" label="学号" width="120" />
        <el-table-column prop="email" label="邮箱" width="200" show-overflow-tooltip />
        <el-table-column prop="phone" label="电话" width="150" />
        <el-table-column prop="workplace" label="工作单位" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right" align="center" v-if="userStore.role === 'admin'">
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
          <el-select
            v-model="form.studentId"
            placeholder="请选择学生"
            style="width: 100%"
            filterable
            :disabled="isEdit"
          >
            <el-option
              v-for="item in studentList"
              :key="item.studentId"
              :label="`${item.studentNumber} - ${item.name}`"
              :value="item.studentId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="关系" prop="relationship">
          <el-select v-model="form.relationship" placeholder="请选择关系" style="width: 100%">
            <el-option label="父亲" value="父亲" />
            <el-option label="母亲" value="母亲" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="工作单位">
          <el-input v-model="form.workplace" />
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Link } from '@element-plus/icons-vue'
import { getParentPage, addParent, updateParent, deleteParent } from '@/api/parent'
import { getStudentPage } from '@/api/student'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const studentList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  parentId: null,
  studentId: null,
  username: '',
  relationship: '',
  email: '',
  phone: '',
  workplace: ''
})

const rules = {
  studentId: [
    { required: true, message: '请选择学生', trigger: 'change' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  relationship: [
    { required: true, message: '请选择关系', trigger: 'change' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑家长' : '添加家长')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getParentPage({
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword || undefined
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
    const res = await getStudentPage({
      current: 1,
      size: 1000
    })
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
  dialogVisible.value = true
  resetForm()
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogVisible.value = true
  Object.assign(form, row)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该家长吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteParent(row.parentId)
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
          await updateParent(form)
          ElMessage.success('更新成功')
        } else {
          await addParent(form)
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
    parentId: null,
    studentId: null,
    username: '',
    relationship: '',
    email: '',
    phone: '',
    workplace: ''
  })
}

onMounted(() => {
  loadData()
  loadStudents()
})
</script>

<style scoped>
.parents-page {
  padding: 0;
}

.parents-page :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.parents-page :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.parents-page :deep(.el-card__body) {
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

/* 强制家长管理表格中设置了align="center"的列表头和内容居中 */
:deep(.el-table__header th.is-center),
:deep(.el-table__body td.is-center),
:deep(.el-table__header-wrapper th.is-center),
:deep(.el-table__body-wrapper td.is-center),
:deep(.el-table__header .el-table__cell.is-center),
:deep(.el-table__body .el-table__cell.is-center) {
  text-align: center !important;
}

/* 强制操作列表头居中 */
:deep(.el-table__fixed-right th),
:deep(.el-table__fixed-right td) {
  text-align: center !important;
}


/* 家长列表表格样式 - 同样修复对齐问题 */
.parent-list-table {
  width: 100% !important;
}

.parent-list-table :deep(.el-table__header),
.parent-list-table :deep(.el-table__body) {
  table-layout: fixed !important;
  width: 100% !important;
}

.parent-list-table :deep(.el-table__header th),
.parent-list-table :deep(.el-table__body td) {
  box-sizing: border-box !important;
  vertical-align: middle;
}

.parent-list-table :deep(.el-table__header th.is-center),
.parent-list-table :deep(.el-table__body td.is-center),
.parent-list-table :deep(.el-table__header .el-table__cell.is-center),
.parent-list-table :deep(.el-table__body .el-table__cell.is-center) {
  text-align: center !important;
}

.parent-list-table :deep(.el-table__header-wrapper) {
  overflow: hidden;
}

.parent-list-table :deep(.el-table__body-wrapper) {
  overflow-x: auto;
}
</style>

