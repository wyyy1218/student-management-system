<template>
  <div class="grades-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>成绩管理</span>
          <div>
            <el-button type="success" @click="router.push('/grade-statistics')" v-if="userStore.role !== 'student'">
              <el-icon><DataAnalysis /></el-icon>
              成绩统计
            </el-button>
            <el-button type="primary" @click="handleBatchRecord" v-if="userStore.role !== 'student'" style="margin-left: 10px">
              <el-icon><Plus /></el-icon>
              批量录入成绩
            </el-button>
          </div>
        </div>
      </template>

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
        <el-button type="primary" @click="handleSearch" style="margin-left: 10px">
          搜索
        </el-button>
      </div>

      <el-table
        :data="tableData"
        v-loading="loading"
        class="grades-table"
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="studentNumber" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="courseName" label="课程" width="150">
          <template #default="scope">
            {{ scope.row.courseName || '未选择课程' }}
          </template>
        </el-table-column>
        <el-table-column prop="examScore" label="考试成绩" width="100" align="center">
          <template #default="scope">
            {{ scope.row.examScore || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="usualScore" label="平时成绩" width="100" align="center">
          <template #default="scope">
            {{ scope.row.usualScore || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="总评成绩" width="100" align="center">
          <template #default="scope">
            <span :style="{ color: scope.row.totalScore >= 60 ? '#67C23A' : '#F56C6C' }">
              {{ scope.row.totalScore || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="gradeDate" label="成绩日期" width="120" align="center" />
        <el-table-column label="操作" width="150" fixed="right" align="center" v-if="userStore.role !== 'student'">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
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

    <!-- 批量录入对话框 -->
    <el-dialog
      v-model="batchDialogVisible"
      title="批量录入成绩"
      width="900px"
      @close="handleBatchDialogClose"
    >
      <el-form :model="batchForm" label-width="120px">
        <el-form-item label="选择课程">
          <el-select
            v-model="batchForm.courseId"
            placeholder="请选择课程"
            style="width: 100%"
            @change="handleBatchCourseChange"
          >
            <el-option
              v-for="item in courseList"
              :key="item.courseId"
              :label="item.courseName"
              :value="item.courseId"
            />
          </el-select>
        </el-form-item>
      </el-form>
      
      <el-tabs v-model="batchMode" class="batch-tabs">
        <el-tab-pane label="在线录入" name="manual">
          <el-alert
            type="info"
            show-icon
            :closable="false"
            title="支持直接在表格中编辑成绩，系统自动计算总评成绩。"
            class="mb-16"
          />
          <el-table :data="batchGradeList" max-height="360" v-loading="manualLoading">
            <el-table-column prop="studentNumber" label="学号" width="120" />
            <el-table-column prop="studentName" label="姓名" width="120" />
            <el-table-column label="考试成绩" width="150">
              <template #default="scope">
                <el-input-number
                  v-model="scope.row.examScore"
                  :min="0"
                  :max="100"
                  :precision="2"
                  style="width: 100%"
                />
              </template>
            </el-table-column>
            <el-table-column label="平时成绩" width="150">
              <template #default="scope">
                <el-input-number
                  v-model="scope.row.usualScore"
                  :min="0"
                  :max="100"
                  :precision="2"
                  style="width: 100%"
                />
              </template>
            </el-table-column>
            <el-table-column label="总评成绩" width="140">
              <template #default="scope">
                {{ calculateTotal(scope.row.examScore, scope.row.usualScore) }}
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="Excel 导入" name="excel">
          <div class="excel-tools">
            <el-button type="success" @click="handleDownloadTemplate">
              下载模板
            </el-button>
            <el-button :disabled="!batchForm.courseId" @click="triggerExcelSelect">
              选择 Excel 文件
            </el-button>
            <span class="selected-file" v-if="selectedExcelFile">
              已选择：{{ selectedExcelFile.name }}
            </span>
            <input
              type="file"
              ref="excelInputRef"
              accept=".xlsx,.xls"
              class="hidden-input"
              @change="handleExcelFileChange"
            />
          </div>
          <el-alert
            type="warning"
            show-icon
            :closable="false"
            title="请先选择课程，再根据模板准备数据后上传。预览仅供核对，如需修改请调整 Excel 后重新上传。"
            class="mb-16"
          />

          <div v-if="excelPreviewList.length">
            <div class="preview-header">
              <span>预览 {{ excelPreviewList.length }} 条记录</span>
              <el-tag type="info" v-if="batchForm.courseId">
                目标课程：{{ getCourseName(batchForm.courseId) }}
              </el-tag>
            </div>
            <el-table
              :data="excelPreviewList"
              max-height="280"
              stripe
              v-loading="excelPreviewLoading"
            >
              <el-table-column prop="studentNumber" label="学号" width="150" />
              <el-table-column prop="examScore" label="考试成绩" width="120" />
              <el-table-column prop="usualScore" label="平时成绩" width="120" />
              <el-table-column prop="gradeDate" label="成绩日期" width="160" />
            </el-table>
          </div>
          <el-empty v-else description="请上传 Excel 文件以预览数据" />

          <div v-if="excelImportResult" class="import-result">
            <div class="import-summary">
              <el-tag type="success">成功：{{ excelImportResult.successCount }}</el-tag>
              <el-tag type="danger">失败：{{ excelImportResult.failCount }}</el-tag>
              <el-tag type="info">总记录：{{ excelImportResult.totalRows }}</el-tag>
            </div>
            <el-table
              v-if="excelImportResult.errors?.length"
              :data="excelImportResult.errors"
              size="small"
              class="error-table"
              max-height="200"
            >
              <el-table-column prop="rowNumber" label="行号" width="80" />
              <el-table-column prop="studentNumber" label="学号" width="140" />
              <el-table-column prop="message" label="错误原因" />
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
      
      <template #footer>
        <template v-if="batchMode === 'manual'">
        <el-button @click="batchDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleBatchSubmit" :loading="submitLoading">
            保存成绩
          </el-button>
        </template>
        <template v-else>
          <el-button @click="batchDialogVisible = false">关闭</el-button>
          <el-button
            type="primary"
            :disabled="!selectedExcelFile || !batchForm.courseId"
            :loading="importLoading"
            @click="handleExcelImportSubmit"
          >
            上传并保存
          </el-button>
        </template>
      </template>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑成绩"
      width="500px"
      @close="handleEditDialogClose"
    >
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="学号">
          <el-input v-model="editForm.studentNumber" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="editForm.studentName" disabled />
        </el-form-item>
        <el-form-item label="课程">
          <el-input v-model="editForm.courseName" disabled />
        </el-form-item>
        <el-form-item label="考试成绩">
          <el-input-number
            v-model="editForm.examScore"
            :min="0"
            :max="100"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="平时成绩">
          <el-input-number
            v-model="editForm.usualScore"
            :min="0"
            :max="100"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="总评成绩">
          <el-input :value="calculateTotal(editForm.examScore, editForm.usualScore)" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import * as XLSX from 'xlsx'
import { ElMessage } from 'element-plus'
import { Plus, DataAnalysis } from '@element-plus/icons-vue'
import { getGradePage, batchRecordGrades, recordGrade, downloadGradeTemplate, importGradesFromExcel } from '@/api/grade'
import { getAllCourses } from '@/api/course'
import { getEnrollmentsByCourseId } from '@/api/enrollment'
import { getStudentById } from '@/api/student'
import { useUserStore } from '@/store/user'

const router = useRouter()

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const courseList = ref([])
const batchDialogVisible = ref(false)
const editDialogVisible = ref(false)
const batchMode = ref('manual')

const searchForm = reactive({
  courseId: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const batchForm = reactive({
  courseId: null
})

const batchGradeList = ref([])
const manualLoading = ref(false)
const batchModeDefault = 'manual'
const excelPreviewList = ref([])
const excelPreviewLoading = ref(false)
const selectedExcelFile = ref(null)
const excelImportResult = ref(null)
const importLoading = ref(false)
const excelInputRef = ref(null)

const editForm = reactive({
  gradeId: null,
  enrollmentId: null,
  studentNumber: '',
  studentName: '',
  courseName: '',
  examScore: null,
  usualScore: null
})

const calculateTotal = (exam, usual) => {
  if (exam == null && usual == null) return '-'
  const examScore = exam || 0
  const usualScore = usual || 0
  const total = examScore * 0.7 + usualScore * 0.3
  return total.toFixed(2)
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getGradePage({
      current: pagination.current,
      size: pagination.size,
      courseId: searchForm.courseId || undefined
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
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

const loadEnrolledStudents = async () => {
  if (!batchForm.courseId) return
  manualLoading.value = true
  try {
    const res = await getEnrollmentsByCourseId(batchForm.courseId)
    const enrollments = res.data
    
    batchGradeList.value = await Promise.all(enrollments.map(async (enrollment) => {
      const studentRes = await getStudentById(enrollment.studentId)
      return {
        enrollmentId: enrollment.enrollmentId,
        studentId: enrollment.studentId,
        studentNumber: studentRes.data.studentNumber,
        studentName: studentRes.data.name,
        examScore: null,
        usualScore: null
      }
    }))
  } catch (error) {
    ElMessage.error('加载学生列表失败')
  } finally {
    manualLoading.value = false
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

const handleBatchRecord = () => {
  batchDialogVisible.value = true
  batchForm.courseId = null
  batchGradeList.value = []
  batchMode.value = batchModeDefault
  resetExcelState()
}

const handleBatchSubmit = async () => {
  if (!batchForm.courseId) {
    ElMessage.warning('请选择课程')
    return
  }
  
  const gradeList = batchGradeList.value
    .filter(item => item.examScore != null || item.usualScore != null)
    .map(item => ({
      enrollmentId: item.enrollmentId,
      examScore: item.examScore,
      usualScore: item.usualScore,
      gradeDate: new Date().toISOString().split('T')[0]
    }))
  
  if (gradeList.length === 0) {
    ElMessage.warning('请至少录入一条成绩')
    return
  }
  
  submitLoading.value = true
  try {
    await batchRecordGrades(gradeList)
    ElMessage.success('批量录入成功')
    batchDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('批量录入失败')
  } finally {
    submitLoading.value = false
  }
}

const handleEdit = (row) => {
  Object.assign(editForm, {
    gradeId: row.gradeId,
    enrollmentId: row.enrollmentId,
    studentNumber: row.studentNumber,
    studentName: row.studentName,
    courseName: row.courseName,
    examScore: row.examScore,
    usualScore: row.usualScore
  })
  editDialogVisible.value = true
}

const handleEditSubmit = async () => {
  submitLoading.value = true
  try {
    const gradeData = {
      gradeId: editForm.gradeId,
      enrollmentId: editForm.enrollmentId,
      examScore: editForm.examScore,
      usualScore: editForm.usualScore,
      gradeDate: new Date().toISOString().split('T')[0]
    }
    await recordGrade(gradeData)
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('更新失败')
  } finally {
    submitLoading.value = false
  }
}

const handleBatchDialogClose = () => {
  batchForm.courseId = null
  batchGradeList.value = []
  batchMode.value = batchModeDefault
  resetExcelState()
}

const handleEditDialogClose = () => {
  Object.assign(editForm, {
    gradeId: null,
    enrollmentId: null,
    studentNumber: '',
    studentName: '',
    courseName: '',
    examScore: null,
    usualScore: null
  })
}

onMounted(() => {
  loadData()
  loadCourses()
})

const handleBatchCourseChange = () => {
  resetExcelState()
  batchGradeList.value = []
  if (batchMode.value === 'manual') {
    loadEnrolledStudents()
  }
}

const triggerExcelSelect = () => {
  if (!batchForm.courseId) {
    ElMessage.warning('请先选择课程')
    return
  }
  excelInputRef.value?.click()
}

const handleExcelFileChange = (event) => {
  const file = event.target.files?.[0]
  if (!file) return
  selectedExcelFile.value = file
  parseExcelFile(file)
  event.target.value = ''
}

const parseExcelFile = (file) => {
  excelPreviewLoading.value = true
  const reader = new FileReader()
  reader.onload = (e) => {
    try {
      const data = new Uint8Array(e.target.result)
      const workbook = XLSX.read(data, { type: 'array' })
      const sheetName = workbook.SheetNames[0]
      const sheet = workbook.Sheets[sheetName]
      if (!sheet) {
        excelPreviewList.value = []
        ElMessage.warning('Excel 文件为空')
        return
      }
      const rows = XLSX.utils.sheet_to_json(sheet, {
        header: ['studentNumber', 'examScore', 'usualScore', 'gradeDate'],
        range: 1,
        defval: ''
      })
      excelPreviewList.value = rows
        .filter(row => row.studentNumber !== undefined && row.studentNumber !== '')
        .map(row => ({
          studentNumber: String(row.studentNumber).trim(),
          examScore: row.examScore === '' ? null : Number(row.examScore),
          usualScore: row.usualScore === '' ? null : Number(row.usualScore),
          gradeDate: row.gradeDate ? String(row.gradeDate).trim() : ''
        }))
      excelImportResult.value = null
    } catch (error) {
      console.error('解析 Excel 失败', error)
      excelPreviewList.value = []
      ElMessage.error('解析 Excel 失败，请检查模板格式')
    } finally {
      excelPreviewLoading.value = false
    }
  }
  reader.readAsArrayBuffer(file)
}

const handleDownloadTemplate = async () => {
  try {
    const res = await downloadGradeTemplate()
    const blob = new Blob([res.data], {
      type: res.headers['content-type'] || 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'grade_template.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
  } catch (error) {
    ElMessage.error('模板下载失败')
  }
}

const handleExcelImportSubmit = async () => {
  if (!batchForm.courseId) {
    ElMessage.warning('请选择课程')
    return
  }
  if (!selectedExcelFile.value) {
    ElMessage.warning('请先选择 Excel 文件')
    return
  }
  importLoading.value = true
  try {
    const res = await importGradesFromExcel(batchForm.courseId, selectedExcelFile.value)
    excelImportResult.value = res.data
    ElMessage.success('Excel 导入完成')
    loadData()
  } catch (error) {
    ElMessage.error(error.message || 'Excel 导入失败')
  } finally {
    importLoading.value = false
  }
}

const resetExcelState = () => {
  selectedExcelFile.value = null
  excelPreviewList.value = []
  excelImportResult.value = null
  excelPreviewLoading.value = false
  if (excelInputRef.value) {
    excelInputRef.value.value = ''
  }
}

const getCourseName = (courseId) => {
  const course = courseList.value.find(item => item.courseId === courseId)
  return course ? course.courseName : ''
}

watch(batchMode, (mode) => {
  if (mode === 'manual' && batchForm.courseId && batchGradeList.value.length === 0) {
    loadEnrolledStudents()
  }
})
</script>

<style scoped>
.grades-page {
  padding: 0;
}

.grades-page :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.grades-page :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.grades-page :deep(.el-card__body) {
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

.grades-table {
  width: 100% !important;
}

.grades-table :deep(.el-table__body-wrapper) {
  width: 100% !important;
  overflow-x: auto;
}

.grades-table :deep(.el-table__header-wrapper) {
  width: 100% !important;
}

.grades-table :deep(.el-table__inner-wrapper) {
  width: 100% !important;
}

.grades-table :deep(.el-table__inner-wrapper::before) {
  display: none;
}

/* 确保表头和表体的列宽度完全一致 - 使用固定布局 */
.grades-table :deep(.el-table__header),
.grades-table :deep(.el-table__body) {
  table-layout: fixed !important;
  width: 100% !important;
}

/* 确保表头和表体的每一列宽度完全一致 */
.grades-table :deep(.el-table__header th),
.grades-table :deep(.el-table__body td) {
  box-sizing: border-box !important;
}

/* 强制所有设置了align="center"的列表头和内容居中对齐 */
.grades-table :deep(.el-table__header th.is-center),
.grades-table :deep(.el-table__body td.is-center),
.grades-table :deep(.el-table__header .el-table__cell.is-center),
.grades-table :deep(.el-table__body .el-table__cell.is-center) {
  text-align: center !important;
}

/* 通过属性选择器确保对齐 - 不依赖列索引 */
.grades-table :deep(.el-table__header th[class*="is-center"]),
.grades-table :deep(.el-table__body td[class*="is-center"]) {
  text-align: center !important;
}

/* 确保表头和表体的单元格内容垂直居中 */
.grades-table :deep(.el-table__header th),
.grades-table :deep(.el-table__body td) {
  vertical-align: middle;
}

/* 确保表头和表体的列对齐 - 同步滚动 */
.grades-table :deep(.el-table__header-wrapper) {
  overflow: hidden;
}

.grades-table :deep(.el-table__body-wrapper) {
  overflow-x: auto;
}

/* 强制固定列对齐 */
.grades-table :deep(.el-table__fixed-right th),
.grades-table :deep(.el-table__fixed-right td) {
  text-align: center !important;
}

.batch-tabs {
  margin-top: 12px;
}

/* 批量录入对话框中的表格样式 */
.batch-tabs :deep(.el-table) {
  width: 100%;
}

.batch-tabs :deep(.el-table__header),
.batch-tabs :deep(.el-table__body) {
  table-layout: fixed !important;
  width: 100% !important;
}

.batch-tabs :deep(.el-table__header th),
.batch-tabs :deep(.el-table__body td) {
  box-sizing: border-box !important;
  padding: 12px 0;
}

.batch-tabs :deep(.el-table__header-wrapper) {
  overflow: hidden;
}

.batch-tabs :deep(.el-table__body-wrapper) {
  overflow-x: auto;
}

.excel-tools {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.selected-file {
  color: #cbd5e1;
}

.hidden-input {
  display: none;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  color: #cbd5e1;
}

.mb-16 {
  margin-bottom: 16px;
}

.import-result {
  margin-top: 16px;
  background: rgba(148, 163, 184, 0.12);
  padding: 12px;
  border-radius: 8px;
}

.import-summary {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.error-table :deep(.el-table__header-wrapper),
.error-table :deep(.el-table__body-wrapper) {
  background: transparent;
}
</style>
