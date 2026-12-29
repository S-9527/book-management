<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Bell, Check } from '@element-plus/icons-vue'
import { notificationApi } from '@/api'
import type { NotificationItem } from '@/api/types'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const notifications = ref<NotificationItem[]>([])
const total = ref(0)
const unread = ref(0)

const query = reactive({
  onlyUnread: false,
  page: 1,
  size: 10,
})

const typeMeta: Record<NotificationItem['type'], { label: string; tag: 'primary' | 'success' | 'danger' | 'info' }> = {
  BORROW: { label: '借阅', tag: 'primary' },
  RETURN: { label: '归还', tag: 'success' },
  OVERDUE: { label: '逾期', tag: 'danger' },
  SYSTEM: { label: '系统', tag: 'info' },
}

async function load() {
  loading.value = true
  try {
    const [pageData, count] = await Promise.all([
      notificationApi.page({ onlyUnread: query.onlyUnread, page: query.page, size: query.size }),
      notificationApi.unreadCount(),
    ])
    notifications.value = pageData.content
    total.value = pageData.totalElements
    unread.value = count
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  void load()
}

async function markRead(item: NotificationItem) {
  if (item.read) return
  await notificationApi.markRead(item.id)
  item.read = true
  unread.value = Math.max(unread.value - 1, 0)
}

async function markAllRead() {
  if (unread.value === 0) {
    ElMessage.info('没有未读通知')
    return
  }
  await notificationApi.markAllRead()
  ElMessage.success('已全部标记为已读')
  await load()
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h1>消息通知</h1>
        <p>借阅、归还与逾期事件经 RabbitMQ 异步处理后的通知记录，当前未读 {{ unread }} 条</p>
      </div>
      <el-button type="primary" :icon="Check" :disabled="unread === 0" @click="markAllRead">
        全部标为已读
      </el-button>
    </div>

    <div class="panel">
      <div class="toolbar">
        <el-checkbox v-model="query.onlyUnread" @change="search">仅看未读</el-checkbox>
        <el-button type="primary" plain :icon="Bell" @click="load">刷新</el-button>
        <div class="spacer" />
      </div>

      <div v-loading="loading" class="notice-list">
        <el-empty v-if="!notifications.length && !loading" description="暂无通知" />
        <div
          v-for="item in notifications"
          :key="item.id"
          class="notice-item"
          :class="{ unread: !item.read }"
          @click="markRead(item)"
        >
          <div class="notice-dot" />
          <div class="notice-body">
            <div class="notice-head">
              <el-tag :type="typeMeta[item.type].tag" effect="light" size="small">
                {{ typeMeta[item.type].label }}
              </el-tag>
              <span class="notice-title">{{ item.title }}</span>
              <span class="notice-time">{{ formatDateTime(item.createdAt) }}</span>
            </div>
            <div class="notice-content">{{ item.content }}</div>
          </div>
          <el-tag v-if="!item.read" type="warning" effect="plain" size="small" class="unread-tag">未读</el-tag>
        </div>
      </div>

      <div class="pagination-wrap" style="padding: 0 18px 16px">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @current-change="load"
          @size-change="search"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.notice-list {
  padding: 8px 18px;
  min-height: 160px;
}

.notice-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 12px;
  border-bottom: 1px solid var(--border);
  cursor: pointer;
  transition: background 0.15s ease;
  border-radius: 8px;
}

.notice-item:hover {
  background: #f8fafc;
}

.notice-item.unread {
  background: #f0f9ff;
}

.notice-item.unread:hover {
  background: #e0f2fe;
}

.notice-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-top: 7px;
  background: #cbd5e1;
  flex-shrink: 0;
}

.notice-item.unread .notice-dot {
  background: #2563eb;
  box-shadow: 0 0 0 4px rgba(37, 99, 235, 0.15);
}

.notice-body {
  flex: 1;
  min-width: 0;
}

.notice-head {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.notice-title {
  font-weight: 600;
  font-size: 14px;
}

.notice-time {
  margin-left: auto;
  font-size: 12px;
  color: var(--muted);
}

.notice-content {
  margin-top: 6px;
  font-size: 13px;
  color: #475569;
  line-height: 1.6;
}

.unread-tag {
  flex-shrink: 0;
}
</style>
