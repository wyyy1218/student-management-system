<template>
  <div class="notifications-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>通知管理</span>
          <el-button type="primary" @click="handleSend" v-if="userStore.role === 'admin' || userStore.role === 'teacher'">
            <el-icon><Plus /></el-icon>
            发送通知
          </el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索通知标题或内容"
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
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="title" label="通知标题" width="200" />
        <el-table-column prop="content" label="通知内容" show-overflow-tooltip />
        <el-table-column prop="senderName" label="发送人" width="120" />
        <el-table-column prop="targetType" label="接收对象类型" width="120" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.targetType === '全体'" type="success">全体</el-tag>
            <el-tag v-else-if="scope.row.targetType === '班级'" type="warning">班级</el-tag>
            <el-tag v-else-if="scope.row.targetType === '学生'" type="info">学生</el-tag>
            <el-tag v-else-if="scope.row.targetType === '家长'" type="primary">家长</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetCount" label="接收人数" width="100" />
        <el-table-column prop="sendTime" label="发送时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right" align="center" v-if="userStore.role === 'admin'">
          <template #default="scope">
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

    <!-- 发送通知对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="发送通知"
      width="700px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="通知标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入通知内容" />
        </el-form-item>
        <el-form-item label="接收对象类型" prop="targetType">
          <el-select v-model="form.targetType" placeholder="请选择接收对象类型" style="width: 100%" @change="handleTargetTypeChange">
            <el-option label="全体" value="全体" />
            <el-option label="班级" value="班级" />
            <el-option label="学生" value="学生" />
            <el-option label="家长" value="家长" />
          </el-select>
        </el-form-item>
        <el-form-item label="接收对象" prop="targetIds" v-if="form.targetType && form.targetType !== '全体'">
          <el-select
            v-model="form.targetIds"
            :placeholder="getTargetPlaceholder()"
            style="width: 100%"
            multiple
            filterable
            :loading="targetLoading"
          >
            <el-option
              v-for="item in targetOptions"
              :key="item.id"
              :label="item.label"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { sendNotification, getNotificationPage, deleteNotification } from '@/api/notification'
import { getAllClasses } from '@/api/class'
import { getStudentPage } from '@/api/student'
import { getParentPage } from '@/api/parent'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const targetLoading = ref(false)
const tableData = ref([])
const targetOptions = ref([])
const dialogVisible = ref(false)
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
  title: '',
  content: '',
  targetType: '',
  targetIds: []
})

const rules = {
  title: [
    { required: true, message: '请输入通知标题', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入通知内容', trigger: 'blur' }
  ],
  targetType: [
    { required: true, message: '请选择接收对象类型', trigger: 'change' }
  ]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getNotificationPage({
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

const loadTargetOptions = async () => {
  if (!form.targetType || form.targetType === '全体') {
    targetOptions.value = []
    return
  }

  targetLoading.value = true
  try {
    if (form.targetType === '班级') {
      const res = await getAllClasses()
      targetOptions.value = res.data.map(item => ({
        id: item.classId,
        label: item.className
      }))
    } else if (form.targetType === '学生') {
      const res = await getStudentPage({
        current: 1,
        size: 1000
      })
      targetOptions.value = res.data.records.map(item => ({
        id: item.studentId,
        label: `${item.studentNumber} - ${item.name}`
      }))
    } else if (form.targetType === '家长') {
      const res = await getParentPage({
        current: 1,
        size: 1000
      })
      targetOptions.value = res.data.records.map(item => ({
        id: item.parentId,
        label: `${item.username} (${item.studentName}的${item.relationship})`
      }))
    }
  } catch (error) {
    ElMessage.error('加载接收对象列表失败')
  } finally {
    targetLoading.value = false
  }
}

const getTargetPlaceholder = () => {
  if (form.targetType === '班级') {
    return '请选择班级（可多选）'
  } else if (form.targetType === '学生') {
    return '请选择学生（可多选）'
  } else if (form.targetType === '家长') {
    return '请选择家长（可多选）'
  }
  return '请选择接收对象'
}

const handleTargetTypeChange = () => {
  form.targetIds = []
  loadTargetOptions()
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

const handleSend = () => {
  dialogVisible.value = true
  resetForm()
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteNotification(row.notificationId)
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
      // 如果选择了接收对象类型但不是"全体"，需要验证是否选择了具体对象
      if (form.targetType !== '全体' && (!form.targetIds || form.targetIds.length === 0)) {
        ElMessage.warning('请选择具体的接收对象')
        return
      }

      submitLoading.value = true
      try {
        await sendNotification({
          title: form.title,
          content: form.content,
          targetType: form.targetType,
          targetIds: form.targetType === '全体' ? [] : form.targetIds
        })
        ElMessage.success('通知发送成功')
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '发送失败')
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
    title: '',
    content: '',
    targetType: '',
    targetIds: []
  })
  targetOptions.value = []
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.notifications-page {
  padding: 0;
}

.notifications-page :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.notifications-page :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.notifications-page :deep(.el-card__body) {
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

/* 强制接收对象类型列（第4列）和操作列表头和内容居中 - 使用列索引直接设置 */
:deep(.el-table__header tr th:nth-child(4)),
:deep(.el-table__body tr td:nth-child(4)) {
  text-align: center !important;
}

/* 强制操作列（固定列）居中 */
:deep(.el-table__fixed-right th),
:deep(.el-table__fixed-right td) {
  text-align: center !important;
}
</style>

