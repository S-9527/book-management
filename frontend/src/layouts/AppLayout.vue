<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  Collection,
  DataAnalysis,
  Document,
  Files,
  Bell,
  Reading,
  SwitchButton,
  User,
} from '@element-plus/icons-vue'
import { notificationApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { roleLabel } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => (route.meta.title as string) ?? '工作台')
const unreadCount = ref(0)

async function loadUnread() {
  if (!auth.canManage) return
  try {
    unreadCount.value = await notificationApi.unreadCount()
  } catch {
    unreadCount.value = 0
  }
}

onMounted(() => {
  void loadUnread()
})

const menus = computed(() => {
  const items = [
    { path: '/dashboard', title: '工作台', icon: DataAnalysis, managerOnly: true },
    { path: '/books', title: '图书管理', icon: Collection, managerOnly: false },
    { path: '/categories', title: '分类管理', icon: Files, managerOnly: true },
    { path: '/readers', title: '读者管理', icon: User, managerOnly: true },
    { path: '/borrows', title: '借阅管理', icon: Reading, managerOnly: true },
    { path: '/notifications', title: '消息通知', icon: Bell, managerOnly: true, badge: unreadCount.value },
  ]
  return items.filter((item) => !item.managerOnly || auth.canManage)
})

async function handleLogout() {
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '退出',
    cancelButtonText: '取消',
    type: 'warning',
  })
  auth.logout()
  await router.push('/login')
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="232px" class="sidebar">
      <div class="brand">
        <div class="brand-mark">
          <el-icon :size="22"><Document /></el-icon>
        </div>
        <div>
          <div class="brand-name">墨香图书</div>
          <div class="brand-sub">Library System</div>
        </div>
      </div>

      <el-menu :default-active="activeMenu" router class="side-menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
          <el-badge
            v-if="'badge' in item && (item as { badge?: number }).badge"
            :value="(item as { badge?: number }).badge"
            :max="99"
            class="menu-badge"
          />
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <div class="tip-card">
          <div class="tip-title">馆藏小贴士</div>
          <div class="tip-text">借阅期限默认 30 天，读者最多同时借阅 5 本图书。</div>
        </div>
      </div>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div class="topbar-title">{{ pageTitle }}</div>
        <div class="topbar-actions">
          <div class="user-chip">
            <div class="avatar">{{ auth.user?.nickname?.slice(0, 1) ?? 'U' }}</div>
            <div class="user-meta">
              <div class="user-name">{{ auth.user?.nickname ?? auth.user?.username }}</div>
              <div class="user-role">{{ roleLabel(auth.user?.role) }}</div>
            </div>
          </div>
          <el-button text :icon="SwitchButton" @click="handleLogout">退出</el-button>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  height: 100%;
}

.sidebar {
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #0f172a 0%, #172554 100%);
  color: #e2e8f0;
  border-right: 1px solid rgba(255, 255, 255, 0.06);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 22px 20px 18px;
}

.brand-mark {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: #fff;
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.4);
}

.brand-name {
  font-size: 17px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.02em;
}

.brand-sub {
  font-size: 11px;
  color: #94a3b8;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.side-menu {
  border-right: none;
  background: transparent;
  padding: 8px 12px;
  flex: 1;
}

.side-menu :deep(.el-menu-item) {
  color: #cbd5e1;
  border-radius: 10px;
  margin-bottom: 6px;
  height: 44px;
}

.side-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.08);
  color: #fff;
}

.menu-badge {
  margin-left: auto;
}

.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(59, 130, 246, 0.95), rgba(37, 99, 235, 0.75));
  color: #fff;
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.35);
}

.sidebar-footer {
  padding: 16px;
}

.tip-card {
  border-radius: 12px;
  padding: 14px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.tip-title {
  font-size: 12px;
  font-weight: 600;
  color: #93c5fd;
  margin-bottom: 6px;
}

.tip-text {
  font-size: 12px;
  line-height: 1.6;
  color: #94a3b8;
}

.topbar {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--border);
}

.topbar-title {
  font-size: 17px;
  font-weight: 700;
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 10px 4px 4px;
  border-radius: 999px;
  background: #f1f5f9;
}

.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #2563eb, #7c3aed);
  color: #fff;
  font-weight: 700;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.user-role {
  font-size: 11px;
  color: var(--muted);
}

.main {
  padding: 24px;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(6px);
}

@media (max-width: 900px) {
  .sidebar {
    width: 76px !important;
  }
  .brand-name,
  .brand-sub,
  .side-menu span,
  .sidebar-footer {
    display: none;
  }
  .brand {
    justify-content: center;
    padding: 18px 0;
  }
  .side-menu :deep(.el-menu-item) {
    justify-content: center;
  }
}
</style>
