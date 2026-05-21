<template>
  <div class="courses-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">课程管理</h1>
        <p class="page-subtitle">管理课程信息和授课安排</p>
      </div>
      <el-button 
        type="primary" 
        size="large"
        @click="handleAdd" 
        v-if="userStore.role === 'admin'"
        class="add-button"
      >
        <el-icon><Plus /></el-icon>
        添加课程
      </el-button>
    </div>

    <el-card class="main-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <el-icon class="header-icon"><Search /></el-icon>
          <span>搜索筛选</span>
        </div>
      </template>

      <div class="search-bar">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索课程代码或名称"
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
        :data="tableData"
        v-loading="loading"
        class="data-table"
        stripe
        :row-class-name="tableRowClassName"
      >
        <el-table-column prop="courseCode" label="课程代码" width="120">
          <template #default="scope">
            <el-tag type="info" size="small">{{ scope.row.courseCode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="courseName" label="课程名称" width="200">
          <template #default="scope">
            <span class="name-cell">{{ scope.row.courseName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="credit" label="学分" width="80">
          <template #default="scope">
            <el-tag type="success" size="small">{{ scope.row.credit }} 学分</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="teacherName" label="授课教师" width="120" />
        <el-table-column prop="description" label="课程描述" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right" align="center" v-if="userStore.role === 'admin'">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)" :icon="Edit">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)" :icon="Delete">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      class="form-dialog"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="课程代码" prop="courseCode">
          <el-input v-model="form.courseCode" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" />
        </el-form-item>
        <el-form-item label="学分" prop="credit">
          <el-input-number v-model="form.credit" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="授课教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="请选择教师" style="width: 100%">
            <el-option
              v-for="item in teacherList"
              :key="item.userId"
              :label="item.username"
              :value="item.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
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
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import { getCoursePage, addCourse, updateCourse, deleteCourse } from '@/api/course'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const teacherList = ref([])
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
  courseId: null,
  courseCode: '',
  courseName: '',
  credit: null,
  teacherId: null,
  description: ''
})

const rules = {
  courseCode: [
    { required: true, message: '请输入课程代码', trigger: 'blur' }
  ],
  courseName: [
    { required: true, message: '请输入课程名称', trigger: 'blur' }
  ],
  credit: [
    { required: true, message: '请输入学分', trigger: 'blur' }
  ],
  teacherId: [
    { required: true, message: '请选择授课教师', trigger: 'change' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑课程' : '添加课程')

const tableRowClassName = ({ rowIndex }) => {
  if (rowIndex % 2 === 1) {
    return 'table-row-even'
  }
  return ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getCoursePage({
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

const loadTeachers = async () => {
  // 这里应该调用获取教师列表的API，暂时使用模拟数据
  teacherList.value = [
    { userId: 2, username: 'teacher1' },
    { userId: 3, username: 'teacher2' }
  ]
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
    await ElMessageBox.confirm('确定要删除该课程吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCourse(row.courseId)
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
          await updateCourse(form)
          ElMessage.success('更新成功')
        } else {
          await addCourse(form)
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
    courseId: null,
    courseCode: '',
    courseName: '',
    credit: null,
    teacherId: null,
    description: ''
  })
}

onMounted(() => {
  loadData()
  loadTeachers()
})
</script>

<style scoped>
.courses-page {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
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

.add-button {
  border-radius: 12px;
  padding: 12px 24px;
  font-weight: 500;
  border: none;
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.3);
  transition: all 0.3s ease;
}

.add-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(245, 158, 11, 0.4);
}

.main-card {
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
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
  margin-top: 20px;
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

/* 强制课程管理表格中设置了align="center"的列表头和内容居中 */
.data-table :deep(.el-table__header th.is-center),
.data-table :deep(.el-table__body td.is-center),
.data-table :deep(.el-table__header-wrapper th.is-center),
.data-table :deep(.el-table__body-wrapper td.is-center),
.data-table :deep(.el-table__header .el-table__cell.is-center),
.data-table :deep(.el-table__body .el-table__cell.is-center) {
  text-align: center !important;
}

/* 强制操作列表头居中 */
.data-table :deep(.el-table__fixed-right th),
.data-table :deep(.el-table__fixed-right td) {
  text-align: center !important;
}

.name-cell {
  font-weight: 500;
  color: #e2e8f0;
}

.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

.pagination-wrapper :deep(.el-pagination) {
  justify-content: flex-end;
}

.form-dialog :deep(.el-dialog__header) {
  background: #1e293b;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.form-dialog :deep(.el-dialog__title) {
  font-size: 20px;
  font-weight: 600;
  color: #f1f5f9;
}

.form-dialog :deep(.el-form-item__label) {
  font-weight: 500;
  color: #cbd5e1;
}

.form-dialog :deep(.el-dialog__body) {
  background: #1e293b;
  color: #e2e8f0;
}
</style>

