<template>
  <div class="students-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">学生管理</h1>
        <p class="page-subtitle">管理学生信息和档案</p>
      </div>
      <el-button 
        type="primary" 
        size="large"
        @click="handleAdd" 
        v-if="userStore.role === 'admin'"
        class="add-button"
      >
        <el-icon><Plus /></el-icon>
        添加学生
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
          placeholder="搜索学号或姓名"
          class="search-input"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select
          v-model="searchForm.classId"
          placeholder="选择班级"
          class="class-select"
          clearable
          @change="handleSearch"
        >
          <el-option
            v-for="item in classList"
            :key="item.classId"
            :label="item.className"
            :value="item.classId"
          />
        </el-select>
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
        <el-table-column prop="studentNumber" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100">
          <template #default="scope">
            <span class="name-cell">{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" width="80" align="center">
          <template #default="scope">
            <el-tag 
              :type="scope.row.gender === '男' ? 'warning' : 'danger'" 
              size="small"
              :style="scope.row.gender === '男' ? 'background: rgba(245, 158, 11, 0.2); border-color: rgba(245, 158, 11, 0.3); color: #fbbf24;' : ''"
            >
              {{ scope.row.gender }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" width="80" align="center" />
        <el-table-column prop="className" label="班级" width="150">
          <template #default="scope">
            <el-tag 
              type="info" 
              size="small"
              style="background: rgba(148, 163, 184, 0.2); border-color: rgba(148, 163, 184, 0.3); color: #94a3b8;"
            >
              {{ scope.row.className }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="headTeacherName" label="班主任" width="120" />
        <el-table-column prop="guardianContact" label="监护人联系方式" width="150" />
        <el-table-column prop="homeAddress" label="家庭住址" show-overflow-tooltip />
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template #default="scope">
            <el-button type="info" size="small" @click="handleView(scope.row)" :icon="View">
              查看
            </el-button>
            <el-button
              v-if="userStore.role === 'admin'"
              type="primary"
              size="small"
              @click="handleEdit(scope.row)"
              :icon="Edit"
            >
              编辑
            </el-button>
            <el-button
              v-if="userStore.role === 'admin'"
              type="danger"
              size="small"
              @click="handleDelete(scope.row)"
              :icon="Delete"
            >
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
        <el-form-item label="学号" prop="studentNumber">
          <el-input v-model="form.studentNumber" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="form.age" :min="1" :max="100" />
        </el-form-item>
        <el-form-item label="班级" prop="classId">
          <el-select v-model="form.classId" placeholder="请选择班级" style="width: 100%">
            <el-option
              v-for="item in classList"
              :key="item.classId"
              :label="item.className"
              :value="item.classId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="监护人联系方式">
          <el-input v-model="form.guardianContact" />
        </el-form-item>
        <el-form-item label="家庭住址">
          <el-input v-model="form.homeAddress" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-card
      v-if="userStore.role === 'admin'"
      class="stats-card"
      shadow="hover"
      v-loading="statsLoading"
    >
      <template #header>
        <div class="stats-header">
          <div class="stats-title">
            <el-icon class="header-icon"><DataLine /></el-icon>
            <span>学生信息统计分析</span>
          </div>
          <el-button type="success" @click="handleExport" :loading="exportLoading">
            <el-icon><Download /></el-icon>
            导出Excel
          </el-button>
        </div>
      </template>
      <el-row :gutter="24">
        <el-col :xs="24" :md="12">
          <div class="chart-panel">
            <div class="chart-title">按班级统计</div>
            <div ref="classChartRef" class="chart-block"></div>
          </div>
        </el-col>
        <el-col :xs="24" :md="12">
          <div class="chart-panel">
            <div class="chart-title">按性别统计</div>
            <div ref="genderChartRef" class="chart-block"></div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-drawer
      v-model="detailVisible"
      :with-header="false"
      size="55%"
      custom-class="detail-drawer"
      @closed="resetDetail"
    >
      <div class="detail-container" v-loading="detailLoading">
        <!-- 头部信息 -->
        <div class="detail-header">
          <div class="header-info">
            <h2 class="student-name">{{ detailData.basicInfo?.name || '学生详情' }}</h2>
            <div class="student-meta">
              <span class="meta-item">
                <el-icon><User /></el-icon>
                学号：{{ detailData.basicInfo?.studentNumber || '-' }}
              </span>
              <span class="meta-item" v-if="detailData.basicInfo?.gender">
                <el-icon><Male v-if="detailData.basicInfo?.gender === '男'" /><Female v-else /></el-icon>
                {{ detailData.basicInfo?.gender }}
              </span>
              <span class="meta-item" v-if="detailData.basicInfo?.age">
                <el-icon><Calendar /></el-icon>
                {{ detailData.basicInfo?.age }}岁
              </span>
            </div>
          </div>
          <el-button circle @click="detailVisible = false" class="close-btn">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>

        <!-- 基本信息卡片 -->
        <section class="info-card">
          <div class="card-title">
            <el-icon class="title-icon"><User /></el-icon>
            <span>基本信息</span>
          </div>
          <div class="info-grid">
            <div class="info-item">
              <label>姓名</label>
              <span>{{ detailData.basicInfo?.name || '-' }}</span>
            </div>
            <div class="info-item">
              <label>性别</label>
              <span>
                <el-tag :type="detailData.basicInfo?.gender === '男' ? 'warning' : 'danger'" size="small">
                  {{ detailData.basicInfo?.gender || '-' }}
                </el-tag>
              </span>
            </div>
            <div class="info-item">
              <label>年龄</label>
              <span>{{ detailData.basicInfo?.age ?? '-' }}</span>
            </div>
            <div class="info-item">
              <label>监护人联系方式</label>
              <span>{{ detailData.basicInfo?.guardianContact || '-' }}</span>
            </div>
            <div class="info-item full-width">
              <label>家庭住址</label>
              <span>{{ detailData.basicInfo?.homeAddress || '-' }}</span>
            </div>
          </div>
        </section>

        <!-- 班级信息卡片 -->
        <section class="info-card" v-if="detailData.classInfo">
          <div class="card-title">
            <el-icon class="title-icon"><School /></el-icon>
            <span>班级信息</span>
          </div>
          <div class="info-grid">
            <div class="info-item">
              <label>班级名称</label>
              <span>
                <el-tag type="info" size="small">
                  {{ detailData.classInfo?.className || '-' }}
                </el-tag>
              </span>
            </div>
            <div class="info-item">
              <label>年级</label>
              <span>{{ detailData.classInfo?.grade || '-' }}</span>
            </div>
            <div class="info-item">
              <label>班主任</label>
              <span>{{ detailData.classInfo?.headTeacherName || '-' }}</span>
            </div>
            <div class="info-item">
              <label>班主任电话</label>
              <span>{{ detailData.classInfo?.headTeacherContact || '-' }}</span>
            </div>
          </div>
        </section>

        <!-- 选课情况卡片 -->
        <section class="info-card courses-card">
          <div class="card-title">
            <el-icon class="title-icon"><Reading /></el-icon>
            <span>选课情况</span>
            <el-tag v-if="detailData.courseEnrollments?.length" type="info" size="small" class="course-count">
              共 {{ detailData.courseEnrollments.length }} 门课程
            </el-tag>
          </div>
          
          <div v-if="detailData.courseEnrollments && detailData.courseEnrollments.length" class="courses-list">
            <div 
              v-for="(course, index) in detailData.courseEnrollments" 
              :key="index"
              class="course-item"
            >
              <div class="course-header">
                <div class="course-name-wrapper">
                  <span class="course-name">{{ course.courseName }}</span>
                  <el-tag size="small" type="info" class="course-code">{{ course.courseCode }}</el-tag>
                </div>
                <el-tag 
                  :type="course.status === '在读' ? 'success' : 'info'" 
                  size="small"
                >
                  {{ course.status }}
                </el-tag>
              </div>
              <div class="course-details">
                <div class="detail-row">
                  <span class="detail-label">授课教师：</span>
                  <span class="detail-value">{{ course.teacherName }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">学分：</span>
                  <span class="detail-value">{{ course.credit }}</span>
                </div>
                <div class="detail-row" v-if="course.totalScore">
                  <span class="detail-label">总评成绩：</span>
                  <span class="detail-value score">{{ course.totalScore }}</span>
                </div>
                <div class="detail-row" v-if="course.gradeDate">
                  <span class="detail-label">评分日期：</span>
                  <span class="detail-value">{{ course.gradeDate }}</span>
                </div>
              </div>
            </div>
          </div>
          
          <el-empty
            v-else
            description="暂无选课记录"
            :image-size="100"
          />
        </section>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete, View, Download, DataLine, Close, User, Male, Female, Calendar, School, Reading } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getStudentPage, addStudent, updateStudent, deleteStudent, getStudentDetail, exportStudents } from '@/api/student'
import { getAllClasses } from '@/api/class'
import { getOverallStatistics } from '@/api/statistics'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const classList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref({
  basicInfo: null,
  classInfo: null,
  courseEnrollments: []
})
const statsLoading = ref(false)
const exportLoading = ref(false)
const statistics = ref({
  classStatistics: [],
  genderStatistics: []
})
const classChartRef = ref(null)
const genderChartRef = ref(null)
let classChartInstance = null
let genderChartInstance = null

const searchForm = reactive({
  keyword: '',
  classId: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  studentId: null,
  studentNumber: '',
  name: '',
  gender: '男',
  age: null,
  classId: null,
  guardianContact: '',
  homeAddress: ''
})

const rules = {
  studentNumber: [
    { required: true, message: '请输入学号', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑学生' : '添加学生')

const tableRowClassName = ({ rowIndex }) => {
  if (rowIndex % 2 === 1) {
    return 'table-row-even'
  }
  return ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getStudentPage({
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword || undefined,
      classId: searchForm.classId || undefined
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const loadClasses = async () => {
  try {
    const res = await getAllClasses()
    classList.value = res.data
  } catch (error) {
    ElMessage.error('加载班级列表失败')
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

const handleView = async (row) => {
  detailVisible.value = true
  detailLoading.value = true
  try {
    const res = await getStudentDetail(row.studentId)
    detailData.value = res.data || {
      basicInfo: null,
      classInfo: null,
      courseEnrollments: []
    }
  } catch (error) {
    ElMessage.error(error.message || '加载学生详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogVisible.value = true
  Object.assign(form, row)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该学生吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteStudent(row.studentId)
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
          await updateStudent(form)
          ElMessage.success('更新成功')
        } else {
          await addStudent(form)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadData()
        loadStudentStatistics()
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
    studentId: null,
    studentNumber: '',
    name: '',
    gender: '男',
    age: null,
    classId: null,
    guardianContact: '',
    homeAddress: ''
  })
}

const resetDetail = () => {
  detailData.value = {
    basicInfo: null,
    classInfo: null,
    courseEnrollments: []
  }
}

const loadStudentStatistics = async () => {
  if (userStore.role !== 'admin') {
    return
  }
  statsLoading.value = true
  try {
    const res = await getOverallStatistics()
    statistics.value = res.data || { classStatistics: [], genderStatistics: [] }
    await nextTick()
    renderCharts()
  } catch (error) {
    statistics.value = { classStatistics: [], genderStatistics: [] }
    ElMessage.error(error.message || '加载统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

const renderCharts = () => {
  const classData = statistics.value.classStatistics || []
  const genderData = statistics.value.genderStatistics || []

  if (classChartRef.value) {
    if (!classChartInstance) {
      classChartInstance = echarts.init(classChartRef.value)
    }
    classChartInstance.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, bottom: 40, top: 30 },
      xAxis: {
        type: 'category',
        data: classData.map(item => item.className),
        axisLabel: { color: '#94a3b8' }
      },
      yAxis: {
        type: 'value',
        axisLabel: { color: '#94a3b8' }
      },
      series: [
        {
          data: classData.map(item => item.studentCount ?? 0),
          type: 'bar',
          itemStyle: {
            color: '#3b82f6',
            borderRadius: [6, 6, 0, 0]
          }
        }
      ]
    })
  }

  if (genderChartRef.value) {
    if (!genderChartInstance) {
      genderChartInstance = echarts.init(genderChartRef.value)
    }
    genderChartInstance.setOption({
      tooltip: { trigger: 'item' },
      legend: {
        bottom: 0,
        textStyle: { color: '#94a3b8' }
      },
      series: [
        {
          name: '性别分布',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 8,
            borderColor: '#0f172a',
            borderWidth: 2
          },
          label: {
            show: true,
            formatter: '{b}: {c}人 ({d}%)',
            color: '#e2e8f0'
          },
          data: genderData.map(item => ({
            value: item.count ?? 0,
            name: item.label || '未知'
          }))
        }
      ]
    })
  }
}

const handleResize = () => {
  classChartInstance?.resize()
  genderChartInstance?.resize()
}

const handleExport = async () => {
  exportLoading.value = true
  try {
    const res = await exportStudents({
      keyword: searchForm.keyword || undefined,
      classId: searchForm.classId || undefined
    })
    const blob = new Blob([res.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '学生信息.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (error) {
    ElMessage.error(error.message || '导出失败')
  } finally {
    exportLoading.value = false
  }
}

onMounted(() => {
  loadData()
  loadClasses()
  loadStudentStatistics()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  classChartInstance?.dispose()
  genderChartInstance?.dispose()
})
</script>

<style scoped>
.students-page {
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

.class-select {
  width: 200px;
}

.class-select :deep(.el-input__wrapper) {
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

/* 强制学生管理表格中设置了align="center"的列表头和内容居中 */
.data-table :deep(.el-table__header th.is-center),
.data-table :deep(.el-table__body td.is-center),
.data-table :deep(.el-table__header-wrapper th.is-center),
.data-table :deep(.el-table__body-wrapper td.is-center),
.data-table :deep(.el-table__header .el-table__cell.is-center),
.data-table :deep(.el-table__body .el-table__cell.is-center) {
  text-align: center !important;
}

/* 强制性别列（第3列）、年龄列（第5列）和操作列表头和内容居中 - 使用列索引直接设置 */
.data-table :deep(.el-table__header tr th:nth-child(3)),
.data-table :deep(.el-table__header tr th:nth-child(5)),
.data-table :deep(.el-table__body tr td:nth-child(3)),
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

.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

.stats-card {
  margin-top: 24px;
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
}

.stats-card :deep(.el-card__header) {
  background: #1b253b;
  color: #f8fafc;
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
}

.chart-panel {
  background: #0f172a;
  border-radius: 16px;
  padding: 16px;
  border: 1px solid rgba(148, 163, 184, 0.2);
  min-height: 320px;
}

.chart-title {
  color: #f8fafc;
  font-weight: 600;
  margin-bottom: 12px;
}

.chart-block {
  width: 100%;
  height: 260px;
}

/* 详情抽屉样式 */
:deep(.detail-drawer) {
  background-color: #0f172a;
}

.detail-drawer :deep(.el-drawer__body) {
  padding: 0;
}

.detail-container {
  padding: 32px;
  color: #e2e8f0;
  min-height: 100%;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
}

/* 头部样式 */
.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 2px solid rgba(59, 130, 246, 0.3);
}

.header-info {
  flex: 1;
}

.student-name {
  margin: 0 0 12px 0;
  font-size: 32px;
  font-weight: 700;
  color: #f8fafc;
  letter-spacing: -0.5px;
}

.student-meta {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  color: #94a3b8;
  font-weight: 500;
}

.meta-item .el-icon {
  color: #3b82f6;
  font-size: 16px;
}

.close-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #cbd5e1;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: rgba(239, 68, 68, 0.2);
  border-color: rgba(239, 68, 68, 0.4);
  color: #ef4444;
  transform: rotate(90deg);
}

/* 信息卡片样式 */
.info-card {
  margin-bottom: 24px;
  background: rgba(30, 41, 59, 0.6);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(148, 163, 184, 0.2);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.info-card:hover {
  border-color: rgba(59, 130, 246, 0.4);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.15);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  font-size: 18px;
  font-weight: 600;
  color: #f1f5f9;
}

.title-icon {
  color: #3b82f6;
  font-size: 20px;
}

.course-count {
  margin-left: auto;
  background: rgba(59, 130, 246, 0.2);
  border-color: rgba(59, 130, 246, 0.3);
  color: #60a5fa;
}

/* 信息网格布局 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-item label {
  font-size: 13px;
  color: #94a3b8;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-item span {
  font-size: 15px;
  color: #f1f5f9;
  font-weight: 500;
  padding: 10px 14px;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 8px;
  border: 1px solid rgba(148, 163, 184, 0.15);
  transition: all 0.2s ease;
}

.info-item span:hover {
  background: rgba(15, 23, 42, 0.7);
  border-color: rgba(148, 163, 184, 0.25);
}

/* 课程列表样式 */
.courses-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.course-item {
  background: rgba(15, 23, 42, 0.5);
  border-radius: 12px;
  padding: 16px;
  border: 1px solid rgba(148, 163, 184, 0.15);
  transition: all 0.3s ease;
}

.course-item:hover {
  background: rgba(15, 23, 42, 0.7);
  border-color: rgba(59, 130, 246, 0.4);
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.1);
}

.course-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.1);
}

.course-name-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
}

.course-name {
  font-size: 16px;
  font-weight: 600;
  color: #f8fafc;
}

.course-code {
  background: rgba(59, 130, 246, 0.2);
  border-color: rgba(59, 130, 246, 0.3);
  color: #60a5fa;
  font-family: 'Courier New', monospace;
}

.course-details {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.detail-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.detail-label {
  color: #94a3b8;
  font-weight: 500;
  min-width: 80px;
}

.detail-value {
  color: #e2e8f0;
  font-weight: 500;
}

.detail-value.score {
  color: #10b981;
  font-weight: 700;
  font-size: 15px;
}

/* Empty状态样式 */
.info-card :deep(.el-empty) {
  padding: 40px 20px;
}

.info-card :deep(.el-empty__description) {
  color: #94a3b8;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .detail-container {
    padding: 20px;
  }

  .student-name {
    font-size: 24px;
  }

  .student-meta {
    gap: 12px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .course-details {
    grid-template-columns: 1fr;
  }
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

