<template>
  <div class="classes-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">班级管理</h1>
        <p class="page-subtitle">管理班级信息和班主任分配</p>
      </div>
      <el-button 
        type="primary" 
        size="large"
        @click="handleAdd" 
        v-if="userStore.role === 'admin'"
        class="add-button"
      >
        <el-icon><Plus /></el-icon>
        添加班级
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
          placeholder="搜索班级名称"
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
        :data="filteredTableData"
        v-loading="loading"
        class="data-table"
        stripe
        :row-class-name="tableRowClassName"
      >
        <el-table-column prop="className" label="班级名称" width="150">
          <template #default="scope">
            <span class="name-cell">{{ scope.row.className }}</span>
          </template>
        </el-table-column>
        <el-table-column label="班级代码" min-width="180">
          <template #default="scope">
            <el-tag type="info" size="small" style="background: rgba(148, 163, 184, 0.2); border-color: rgba(148, 163, 184, 0.3); color: #94a3b8;">
              {{ getClassCode(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="grade" label="年级" width="120" />
        <el-table-column label="班主任" min-width="150">
          <template #default="scope">
            <span v-if="scope.row.headTeacherName">{{ scope.row.headTeacherName }}</span>
            <span v-else style="color: #94a3b8;">未分配</span>
          </template>
        </el-table-column>
        <el-table-column label="学生人数" width="120" align="center">
          <template #default="scope">
            <el-tag type="success" size="small" style="background: rgba(16, 185, 129, 0.2); border-color: rgba(16, 185, 129, 0.3); color: #10b981;">
              {{ scope.row.studentCount || 0 }} 人
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right" align="center" v-if="userStore.role === 'admin'">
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
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" />
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-input v-model="form.grade" placeholder="例如：2024级" />
        </el-form-item>
        <el-form-item label="班主任" prop="headTeacherId">
          <el-select v-model="form.headTeacherId" placeholder="请选择班主任" style="width: 100%" clearable>
            <el-option
              v-for="item in teacherList"
              :key="item.userId"
              :label="item.username"
              :value="item.userId"
            />
          </el-select>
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
import { getAllClasses, addClass, updateClass, deleteClass } from '@/api/class'
import { getUserPage } from '@/api/user'
import { getStudentsByClassId } from '@/api/student'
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

const form = reactive({
  classId: null,
  className: '',
  grade: '',
  headTeacherId: null
})

const rules = {
  className: [
    { required: true, message: '请输入班级名称', trigger: 'blur' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑班级' : '添加班级')

const tableRowClassName = ({ rowIndex }) => {
  if (rowIndex % 2 === 1) {
    return 'table-row-even'
  }
  return ''
}

// 生成班级代码：年级+班级名称的组合，如果没有年级则使用班级名称
const getClassCode = (row) => {
  if (row.grade && row.className) {
    return `${row.grade}-${row.className}`
  }
  return row.className || '-'
}

// 过滤表格数据
const filteredTableData = computed(() => {
  if (!searchForm.keyword) {
    return tableData.value
  }
  const keyword = searchForm.keyword.toLowerCase()
  return tableData.value.filter(item => 
    item.className?.toLowerCase().includes(keyword)
  )
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAllClasses()
    const classes = res.data || []
    
    // 获取所有教师信息，建立ID到用户名的映射
    const teacherMap = new Map()
    try {
      const teacherRes = await getUserPage({ 
        current: 1, 
        size: 1000,
        role: 'teacher'
      })
      const teachers = teacherRes.data?.records || []
      teachers.forEach(teacher => {
        teacherMap.set(teacher.userId, teacher.username)
      })
    } catch (error) {
      console.error('获取教师列表失败:', error)
    }
    
    // 为每个班级加载学生数量和班主任信息
    const classesWithDetails = await Promise.all(
      classes.map(async (cls) => {
        try {
          // 获取学生数量
          let studentCount = 0
          try {
            const studentsRes = await getStudentsByClassId(cls.classId)
            studentCount = studentsRes.data?.length || 0
          } catch (error) {
            console.error(`获取班级 ${cls.classId} 学生数量失败:`, error)
          }
          
          // 从教师映射中获取班主任姓名
          const headTeacherName = cls.headTeacherId ? teacherMap.get(cls.headTeacherId) || null : null
          
          return {
            ...cls,
            studentCount,
            headTeacherName
          }
        } catch (error) {
          console.error(`加载班级 ${cls.classId} 详情失败:`, error)
          return {
            ...cls,
            studentCount: 0,
            headTeacherName: null
          }
        }
      })
    )
    
    tableData.value = classesWithDetails
  } catch (error) {
    ElMessage.error('加载数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadTeachers = async () => {
  try {
    // 获取所有教师
    const res = await getUserPage({
      current: 1,
      size: 1000, // 获取足够多的教师
      role: 'teacher'
    })
    teacherList.value = res.data?.records || []
  } catch (error) {
    console.error('加载教师列表失败:', error)
    ElMessage.error('加载教师列表失败')
  }
}

const handleSearch = () => {
  // 搜索功能通过computed属性filteredTableData实现
}

const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
  resetForm()
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogVisible.value = true
  Object.assign(form, {
    classId: row.classId,
    className: row.className,
    grade: row.grade || '',
    headTeacherId: row.headTeacherId || null
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该班级吗？删除后该班级的学生将失去班级关联。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteClass(row.classId)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const classData = {
          classId: form.classId,
          className: form.className,
          grade: form.grade || null,
          headTeacherId: form.headTeacherId || null
        }
        
        if (isEdit.value) {
          await updateClass(classData)
          ElMessage.success('更新成功')
        } else {
          await addClass(classData)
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
    classId: null,
    className: '',
    grade: '',
    headTeacherId: null
  })
}

onMounted(() => {
  loadData()
  loadTeachers()
})
</script>

<style scoped>
.classes-page {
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
  width: 100%;
}

.data-table :deep(.el-table) {
  width: 100%;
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

.data-table :deep(.el-table__header th.is-center),
.data-table :deep(.el-table__body td.is-center),
.data-table :deep(.el-table__header-wrapper th.is-center),
.data-table :deep(.el-table__body-wrapper td.is-center),
.data-table :deep(.el-table__header .el-table__cell.is-center),
.data-table :deep(.el-table__body .el-table__cell.is-center) {
  text-align: center !important;
}

/* 强制学生人数列（第5列）和操作列（第6列）居中对齐 */
.data-table :deep(.el-table__header tr th:nth-child(5)),
.data-table :deep(.el-table__body tr td:nth-child(5)) {
  text-align: center !important;
}

/* 强制操作列（固定列）居中 */
.data-table :deep(.el-table__fixed-right th),
.data-table :deep(.el-table__fixed-right td) {
  text-align: center !important;
}

.name-cell {
  font-weight: 500;
  color: #e2e8f0;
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

.form-dialog :deep(.el-select__wrapper) {
  background: #0f172a !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.form-dialog :deep(.el-input__wrapper) {
  background: #0f172a !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}
</style>

