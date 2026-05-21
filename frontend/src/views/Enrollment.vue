<template>
  <div class="enrollment-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">选课管理</h1>
        <p class="page-subtitle">浏览课程并管理您的已选课程</p>
      </div>
    </div>

    <div class="content-grid">
      <el-card class="main-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <div>
              <h3>课程列表</h3>
              <p>可用课程及容量信息</p>
            </div>
          </div>
        </template>

        <div class="filter-panel">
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
        >
          <el-table-column prop="courseCode" label="课程代码" width="120">
            <template #default="scope">
              <el-tag type="info" size="small">{{ scope.row.courseCode }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="courseName" label="课程名称" width="200" />
          <el-table-column prop="teacherName" label="授课教师" width="120" />
          <el-table-column prop="credit" label="学分" width="80">
            <template #default="scope">
              <el-tag type="success" size="small">{{ scope.row.credit }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="选课情况" width="150">
            <template #default="scope">
              <el-tag :type="scope.row.full ? 'danger' : 'success'" size="small">
                {{ scope.row.enrolledCount }} / {{ scope.row.capacity > 0 ? scope.row.capacity : '不限' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="课程描述" show-overflow-tooltip />
          <el-table-column label="操作" width="120" fixed="right" align="center">
            <template #default="scope">
              <el-button 
                v-if="scope.row.enrolled"
                type="info" 
                size="small"
                disabled
              >
                已选
              </el-button>
              <el-button 
                v-else-if="scope.row.full"
                type="warning" 
                size="small"
                disabled
              >
                已满
              </el-button>
              <el-button 
                v-else
                type="primary" 
                size="small" 
                @click="handleEnroll(scope.row)"
                :loading="scope.row.loading"
              >
                选课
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

      <el-card class="selected-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <div>
              <h3>已选课程</h3>
              <p>管理当前已选课程并可退课</p>
            </div>
          </div>
        </template>

        <div v-if="selectedLoading" class="loading-container">
          <el-skeleton :rows="4" animated />
        </div>
        <div v-else-if="selectedCourses.length > 0" class="selected-grid">
          <el-card
            v-for="course in selectedCourses"
            :key="course.courseId"
            class="selected-item"
            body-class="selected-body"
            shadow="never"
          >
            <div class="selected-header">
              <div>
                <p class="selected-title">{{ course.courseName }}</p>
                <span class="selected-code">{{ course.courseCode }}</span>
              </div>
              <el-tag size="small" type="info">{{ course.credit }} 学分</el-tag>
            </div>
            <ul class="selected-meta">
              <li><label>授课教师</label><span>{{ course.teacherName || '未指定' }}</span></li>
              <li><label>选课日期</label><span>{{ course.enrollmentDate }}</span></li>
            </ul>
            <div class="selected-actions">
              <el-button size="small" type="danger" @click="handleWithdraw(course)" :loading="course.loading">
                退课
              </el-button>
            </div>
          </el-card>
        </div>
        <el-empty v-else description="您还没有选择任何课程"></el-empty>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getStudentCoursePage } from '@/api/course'
import { enrollCourse, withdrawCourse } from '@/api/enrollment'
import { getStudentDetail } from '@/api/student'
import { useUserStore } from '@/store/user'

const loading = ref(false)
const tableData = ref([])
const selectedCourses = ref([])
const selectedLoading = ref(false)
const userStore = useUserStore()

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getStudentCoursePage({
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword || undefined
    })
    tableData.value = res.data.records.map(item => ({ ...item, loading: false }))
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error(error.message || '加载课程列表失败')
  } finally {
    loading.value = false
  }
}

const loadSelectedCourses = async () => {
  selectedLoading.value = true
  try {
    const studentId = userStore.userId
    if (!studentId) {
      throw new Error('未获取到学生信息')
    }
    const res = await getStudentDetail(studentId)
    selectedCourses.value = (res.data.courseEnrollments || []).map(item => ({
      ...item,
      loading: false
    }))
  } catch (error) {
    ElMessage.error(error.message || '加载已选课程失败')
  } finally {
    selectedLoading.value = false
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

const handleEnroll = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要选择《${row.courseName}》这门课程吗？`, '选课确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    row.loading = true
    await enrollCourse(row.courseId)
    ElMessage.success('选课成功')
    await Promise.all([loadData(), loadSelectedCourses()])
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '选课失败')
    }
  } finally {
    row.loading = false
  }
}

const handleWithdraw = async (course) => {
  try {
    await ElMessageBox.confirm(`确定要退选《${course.courseName}》这门课程吗？`, '退课确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    course.loading = true
    await withdrawCourse(course.courseId)
    ElMessage.success('退课成功')
    await Promise.all([loadData(), loadSelectedCourses()])
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '退课失败')
    }
  } finally {
    course.loading = false
  }
}

onMounted(() => {
  loadData()
  loadSelectedCourses()
})
</script>

<style scoped>
.enrollment-page {
  padding: 24px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 600;
  color: #f8fafc;
}

.page-subtitle {
  font-size: 14px;
  color: #cbd5f5;
}

.content-grid {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.main-card,
.selected-card {
  border-radius: 12px;
}

.card-header h3 {
  margin: 0;
  color: #f1f5f9;
  font-size: 18px;
}

.card-header p {
  margin: 4px 0 0;
  color: #94a3b8;
  font-size: 14px;
}

.filter-panel {
  background: rgba(148, 163, 184, 0.08);
  border-radius: 12px;
  padding: 16px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.search-input {
  flex: 1;
  min-width: 240px;
}

.data-table {
  margin-top: 10px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.selected-card {
  background: rgba(15, 23, 42, 0.85);
}

.selected-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.selected-item {
  border-radius: 12px;
  background: rgba(30, 41, 59, 0.8);
  border: 1px solid rgba(148, 163, 184, 0.2);
  color: #e2e8f0;
}

.selected-body {
  padding: 16px;
}

.selected-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.selected-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #f8fafc;
}

.selected-code {
  font-size: 12px;
  color: #94a3b8;
}

.selected-meta {
  list-style: none;
  padding: 0;
  margin: 0 0 12px;
}

.selected-meta li {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 13px;
  color: #cbd5f5;
}

.selected-meta label {
  color: #94a3b8;
}

.selected-actions {
  text-align: right;
}

.loading-container {
  padding: 16px;
}
</style>
