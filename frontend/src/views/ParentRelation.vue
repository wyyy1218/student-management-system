<template>
  <div class="parent-relation-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <div class="title">学生-家长关联管理</div>
            <div class="subtitle">管理学生与家长的关联关系，支持添加、修改和删除关联</div>
          </div>
          <div>
            <el-button type="primary" @click="router.push('/parents')" style="margin-right: 10px">
              返回家长管理
            </el-button>
            <el-button type="primary" @click="handleAddRelation" v-if="userStore.role === 'admin'">
              <el-icon><Plus /></el-icon>
              添加关联
            </el-button>
          </div>
        </div>
      </template>

      <div class="search-bar">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索学号或学生姓名"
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
        class="relation-table"
        style="width: 100%; margin-top: 20px"
        :expand-row-keys="expandedRows"
        row-key="studentId"
        :default-expand-all="false"
      >
        <el-table-column type="expand">
          <template #default="scope">
            <div class="parent-relation-content">
              <div v-if="scope.row.parents && scope.row.parents.length > 0" class="parents-list">
                <div 
                  v-for="parent in scope.row.parents" 
                  :key="parent.parentId"
                  class="parent-item"
                >
                  <div class="parent-info">
                    <div class="info-row">
                      <span class="label">家长姓名：</span>
                      <span class="value">{{ parent.username }}</span>
                    </div>
                    <div class="info-row">
                      <span class="label">关系：</span>
                      <el-tag type="info" size="small">{{ parent.relationship }}</el-tag>
                    </div>
                    <div class="info-row">
                      <span class="label">邮箱：</span>
                      <span class="value">{{ parent.email || '-' }}</span>
                    </div>
                    <div class="info-row">
                      <span class="label">电话：</span>
                      <span class="value">{{ parent.phone || '-' }}</span>
                    </div>
                    <div class="info-row" v-if="parent.workplace">
                      <span class="label">工作单位：</span>
                      <span class="value">{{ parent.workplace }}</span>
                    </div>
                  </div>
                  <div class="parent-actions" v-if="userStore.role === 'admin'">
                    <el-button type="primary" size="small" @click="handleEditRelation(scope.row, parent)">
                      修改关联
                    </el-button>
                    <el-button type="danger" size="small" @click="handleDeleteRelation(scope.row, parent)">
                      删除关联
                    </el-button>
                  </div>
                </div>
              </div>
              <el-empty
                v-else
                description="该学生暂无关联家长"
                :image-size="80"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="studentNumber" label="学号" width="120" />
        <el-table-column prop="name" label="学生姓名" width="120" />
        <el-table-column prop="gender" label="性别" width="80" align="center" />
        <el-table-column prop="className" label="班级" width="150" />
        <el-table-column label="关联家长数量" width="120" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.parents && scope.row.parents.length > 0 ? 'success' : 'info'">
              {{ scope.row.parents ? scope.row.parents.length : 0 }} 位
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right" align="center" v-if="userStore.role === 'admin'">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleAddRelationForStudent(scope.row)">
              添加家长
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

    <!-- 关联管理添加/编辑对话框 -->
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
            :disabled="!!form.parentId || !!currentStudentForRelation"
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
          <el-input v-model="form.username" :disabled="!!form.parentId" />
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
import { Plus, Search } from '@element-plus/icons-vue'
import { addParent, updateParent, deleteParent, getParentsByStudentId } from '@/api/parent'
import { getStudentPage } from '@/api/student'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const studentList = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const expandedRows = ref([])
const currentStudentForRelation = ref(null)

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

const dialogTitle = computed(() => {
  if (currentStudentForRelation.value) {
    return `为 ${currentStudentForRelation.value.name} 添加家长`
  }
  return form.parentId ? '修改关联' : '添加家长关联'
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getStudentPage({
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword || undefined
    })
    
    // 为每个学生加载关联的家长信息
    const students = res.data.records || []
    const studentsWithParents = await Promise.all(
      students.map(async (student) => {
        try {
          const parentsRes = await getParentsByStudentId(student.studentId)
          return {
            ...student,
            parents: parentsRes.data || []
          }
        } catch (error) {
          return {
            ...student,
            parents: []
          }
        }
      })
    )
    
    tableData.value = studentsWithParents
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载关联数据失败')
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

const handleAddRelation = () => {
  currentStudentForRelation.value = null
  dialogVisible.value = true
  resetForm()
}

const handleAddRelationForStudent = (student) => {
  currentStudentForRelation.value = student
  resetForm()
  form.studentId = student.studentId
  dialogVisible.value = true
}

const handleEditRelation = (student, parent) => {
  currentStudentForRelation.value = student
  Object.assign(form, {
    parentId: parent.parentId,
    studentId: student.studentId,
    username: parent.username,
    relationship: parent.relationship,
    email: parent.email,
    phone: parent.phone,
    workplace: parent.workplace
  })
  dialogVisible.value = true
}

const handleDeleteRelation = async (student, parent) => {
  try {
    await ElMessageBox.confirm(`确定要删除 ${student.name} 与 ${parent.username} 的关联关系吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteParent(parent.parentId)
    ElMessage.success('删除关联成功')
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
        if (form.parentId) {
          // 编辑模式
          await updateParent(form)
          ElMessage.success('更新成功')
        } else {
          // 添加模式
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
  currentStudentForRelation.value = null
}

const resetForm = () => {
  Object.assign(form, {
    parentId: null,
    studentId: currentStudentForRelation.value?.studentId || null,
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
.parent-relation-page {
  padding: 0;
}

.parent-relation-page :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.parent-relation-page :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.parent-relation-page :deep(.el-card__body) {
  background: #1e293b !important;
  padding: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #f1f5f9;
}

.title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 4px;
}

.subtitle {
  font-size: 14px;
  color: #94a3b8;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 关联管理表格样式 - 修复表格错位问题 */
.relation-table {
  width: 100% !important;
}

/* 确保表头和表体的列宽度完全一致 - 使用固定布局 */
.relation-table :deep(.el-table__header),
.relation-table :deep(.el-table__body) {
  table-layout: fixed !important;
  width: 100% !important;
}

/* 确保表头和表体的每一列宽度完全一致 */
.relation-table :deep(.el-table__header th),
.relation-table :deep(.el-table__body td) {
  box-sizing: border-box !important;
  vertical-align: middle;
}

/* 强制所有设置了align="center"的列表头和内容居中对齐 */
.relation-table :deep(.el-table__header th.is-center),
.relation-table :deep(.el-table__body td.is-center),
.relation-table :deep(.el-table__header .el-table__cell.is-center),
.relation-table :deep(.el-table__body .el-table__cell.is-center) {
  text-align: center !important;
}

/* 确保表头和表体的单元格内容垂直居中 */
.relation-table :deep(.el-table__header th),
.relation-table :deep(.el-table__body td) {
  vertical-align: middle;
}

/* 确保表头和表体的列对齐 - 同步滚动 */
.relation-table :deep(.el-table__header-wrapper) {
  overflow: hidden;
}

.relation-table :deep(.el-table__body-wrapper) {
  overflow-x: auto;
}

/* 展开列样式 */
.relation-table :deep(.el-table__expand-column) {
  width: 50px !important;
}

.relation-table :deep(.el-table__expand-icon) {
  width: 50px;
  text-align: center;
}

/* 确保展开行的内容不影响列对齐 */
.relation-table :deep(.el-table__expanded-cell) {
  padding: 0 !important;
}

/* 关联管理展开内容样式 */
.parent-relation-content {
  padding: 20px;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 8px;
}

.parents-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.parent-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
  background: rgba(30, 41, 59, 0.6);
  border-radius: 8px;
  border: 1px solid rgba(148, 163, 184, 0.2);
  transition: all 0.3s ease;
}

.parent-item:hover {
  border-color: rgba(59, 130, 246, 0.4);
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.1);
}

.parent-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-row .label {
  color: #94a3b8;
  font-size: 14px;
  font-weight: 500;
  min-width: 80px;
}

.info-row .value {
  color: #e2e8f0;
  font-size: 14px;
}

.parent-actions {
  display: flex;
  gap: 8px;
  margin-left: 16px;
}

/* 空状态样式 */
.parent-relation-content :deep(.el-empty) {
  padding: 40px 20px;
}

.parent-relation-content :deep(.el-empty__description) {
  color: #94a3b8;
}

/* 强制操作列表头居中 */
:deep(.el-table__fixed-right th),
:deep(.el-table__fixed-right td) {
  text-align: center !important;
}
</style>
















