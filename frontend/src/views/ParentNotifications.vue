<template>
  <div class="parent-notifications">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的通知</span>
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
        :data="notificationList"
        v-loading="loading"
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column prop="senderName" label="发送人" width="120" />
        <el-table-column prop="sendTime" label="发送时间" width="180" />
        <el-table-column label="操作" width="100" align="center">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">
              查看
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

      <div v-if="!loading && notificationList.length === 0" class="empty-state">
        <el-empty description="暂无通知" />
      </div>
    </el-card>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="通知详情"
      width="600px"
    >
      <div v-if="currentNotification" class="notification-detail">
        <div class="detail-item">
          <span class="detail-label">标题：</span>
          <span class="detail-value">{{ currentNotification.title }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">内容：</span>
          <div class="detail-content">{{ currentNotification.content }}</div>
        </div>
        <div class="detail-item">
          <span class="detail-label">发送人：</span>
          <span class="detail-value">{{ currentNotification.senderName }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">发送时间：</span>
          <span class="detail-value">{{ currentNotification.sendTime }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getMyNotifications } from '@/api/notification'

const loading = ref(false)
const detailVisible = ref(false)
const currentNotification = ref(null)
const notificationList = ref([])
const searchForm = reactive({
  keyword: ''
})
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loadNotifications = async () => {
  loading.value = true
  try {
    const res = await getMyNotifications({
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword || undefined
    })
    notificationList.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载通知失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadNotifications()
}

const handleSizeChange = () => {
  loadNotifications()
}

const handleCurrentChange = () => {
  loadNotifications()
}

const handleView = (row) => {
  currentNotification.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadNotifications()
})
</script>

<style scoped>
.parent-notifications {
  padding: 0;
}

.parent-notifications :deep(.el-card) {
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.parent-notifications :deep(.el-card__header) {
  background: #1e293b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
}

.card-header {
  color: #f1f5f9;
  font-size: 18px;
  font-weight: 600;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
}

.empty-state {
  padding: 40px;
}

.notification-detail {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.detail-label {
  color: #94a3b8;
  font-size: 14px;
  min-width: 80px;
  font-weight: 500;
}

.detail-value {
  color: #e2e8f0;
  font-size: 14px;
}

.detail-content {
  color: #e2e8f0;
  font-size: 14px;
  line-height: 1.6;
  white-space: pre-wrap;
}
</style>





