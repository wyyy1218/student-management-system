<template>
  <div class="parent-rewards">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>奖励处分记录</span>
        </div>
      </template>

      <div class="filter-bar">
        <el-select
          v-model="filterType"
          placeholder="筛选类型"
          clearable
          @change="handleFilter"
          style="width: 200px"
        >
          <el-option label="奖励" value="奖励" />
          <el-option label="处分" value="处分" />
        </el-select>
      </div>

      <el-table
        :data="rewardList"
        v-loading="loading"
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === '奖励' ? 'success' : 'danger'" size="small">
              {{ scope.row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="issueDate" label="日期" width="120" />
        <el-table-column prop="issuer" label="发布人" width="120" />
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

      <div v-if="!loading && rewardList.length === 0" class="empty-state">
        <el-empty description="暂无奖励处分记录" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyStudent } from '@/api/parent'
import { getRewardPunishmentPage } from '@/api/reward'

const loading = ref(false)
const studentId = ref(null)
const filterType = ref('')
const rewardList = ref([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loadStudentId = async () => {
  try {
    const res = await getMyStudent()
    if (res.data && res.data.studentId) {
      studentId.value = res.data.studentId
      await loadRewards()
    }
  } catch (error) {
    ElMessage.error('加载学生信息失败')
  }
}

const loadRewards = async () => {
  if (!studentId.value) return
  loading.value = true
  try {
    const res = await getRewardPunishmentPage({
      current: pagination.current,
      size: pagination.size,
      studentId: studentId.value,
      type: filterType.value || undefined
    })
    rewardList.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载奖励处分记录失败')
  } finally {
    loading.value = false
  }
}

const handleFilter = () => {
  pagination.current = 1
  loadRewards()
}

const handleSizeChange = () => {
  loadRewards()
}

const handleCurrentChange = () => {
  loadRewards()
}

onMounted(() => {
  loadStudentId()
})
</script>

<style scoped>
.parent-rewards {
  padding: 0;
}

.parent-rewards :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.parent-rewards :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.card-header {
  color: #f1f5f9;
  font-size: 18px;
  font-weight: 600;
}

.filter-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.empty-state {
  padding: 40px;
}
</style>





