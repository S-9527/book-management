<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const loading = ref(false)
const form = reactive({
  username: 'admin',
  password: 'admin123',
})

const accounts = [
  { label: '管理员', username: 'admin', password: 'admin123', desc: '全部权限' },
  { label: '图书管理员', username: 'librarian', password: 'librarian123', desc: '图书与借阅管理' },
  { label: '普通读者', username: 'reader', password: 'reader123', desc: '仅浏览图书' },
]

function fillAccount(account: (typeof accounts)[number]) {
  form.username = account.username
  form.password = account.password
}

async function handleLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await auth.login(form.username, form.password)
    ElMessage.success('登录成功')
    const redirect = (route.query.redirect as string) || '/dashboard'
    await router.push(redirect)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-shell">
      <section class="hero">
        <div class="hero-badge">Library Management</div>
        <h1>墨香图书<br />管理系统</h1>
        <p>让每一本书都有迹可循。图书、读者、借还与数据洞察，一站式管理。</p>
        <ul class="feature-list">
          <li><span class="dot" />图书与分类的精细化管理</li>
          <li><span class="dot" />读者档案与借阅记录追踪</li>
          <li><span class="dot" />实时馆藏统计与可视化看板</li>
        </ul>
        <div class="hero-books" aria-hidden="true">
          <span style="--h: 92px; --c: #b91c1c" />
          <span style="--h: 118px; --c: #1d4ed8" />
          <span style="--h: 104px; --c: #0f766e" />
          <span style="--h: 126px; --c: #b45309" />
          <span style="--h: 88px; --c: #6d28d9" />
        </div>
      </section>

      <section class="form-panel">
        <div class="form-head">
          <h2>欢迎回来</h2>
          <p>请登录您的账号以继续使用系统</p>
        </div>

        <el-form label-position="top" @submit.prevent="handleLogin">
          <el-form-item label="用户名">
            <el-input v-model="form.username" size="large" placeholder="请输入用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              size="large"
              type="password"
              show-password
              placeholder="请输入密码"
              :prefix-icon="Lock"
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form>

        <div class="demo-accounts">
          <div class="demo-title">演示账号（点击快速填充）</div>
          <div class="account-list">
            <button
              v-for="account in accounts"
              :key="account.username"
              type="button"
              class="account-card"
              @click="fillAccount(account)"
            >
              <span class="account-name">{{ account.label }}</span>
              <span class="account-desc">{{ account.desc }}</span>
              <span class="account-cred">{{ account.username }} / {{ account.password }}</span>
            </button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100%;
  display: grid;
  place-items: center;
  padding: 32px;
  background:
    radial-gradient(circle at 12% 18%, rgba(59, 130, 246, 0.16), transparent 42%),
    radial-gradient(circle at 88% 82%, rgba(124, 58, 237, 0.14), transparent 42%),
    #f5f7fb;
}

.login-shell {
  width: min(1000px, 100%);
  display: grid;
  grid-template-columns: 1.05fr 1fr;
  border-radius: 24px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 24px 70px rgba(15, 23, 42, 0.14);
  border: 1px solid var(--border);
}

.hero {
  padding: 48px 44px;
  background: linear-gradient(155deg, #0f172a 0%, #1e3a8a 58%, #1d4ed8 100%);
  color: #fff;
  position: relative;
  overflow: hidden;
}

.hero-badge {
  display: inline-block;
  padding: 5px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
  font-size: 12px;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: #bfdbfe;
}

.hero h1 {
  margin: 22px 0 14px;
  font-size: 40px;
  line-height: 1.2;
  letter-spacing: -0.02em;
}

.hero p {
  color: #cbd5e1;
  font-size: 14px;
  line-height: 1.8;
  max-width: 360px;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin: 26px 0 0;
  display: grid;
  gap: 12px;
  font-size: 13px;
  color: #e2e8f0;
}

.feature-list li {
  display: flex;
  align-items: center;
  gap: 10px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #60a5fa;
  box-shadow: 0 0 0 4px rgba(96, 165, 250, 0.2);
}

.hero-books {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  margin-top: 38px;
  height: 130px;
}

.hero-books span {
  width: 24px;
  height: var(--h);
  border-radius: 5px 5px 3px 3px;
  background: var(--c);
  opacity: 0.9;
  box-shadow: inset 5px 0 0 rgba(255, 255, 255, 0.18);
  transform: rotate(-2deg);
}

.hero-books span:nth-child(even) {
  transform: rotate(2deg);
  opacity: 0.75;
}

.form-panel {
  padding: 46px 44px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.form-head h2 {
  margin: 0;
  font-size: 26px;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.form-head p {
  margin: 8px 0 26px;
  color: var(--muted);
  font-size: 13px;
}

.submit-btn {
  width: 100%;
  margin-top: 6px;
  font-weight: 600;
  letter-spacing: 0.1em;
}

.demo-accounts {
  margin-top: 28px;
  padding-top: 20px;
  border-top: 1px dashed var(--border);
}

.demo-title {
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 10px;
}

.account-list {
  display: grid;
  gap: 8px;
}

.account-card {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 2px 10px;
  text-align: left;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid var(--border);
  background: #f8fafc;
  cursor: pointer;
  transition: all 0.15s ease;
  font-family: inherit;
}

.account-card:hover {
  border-color: #93c5fd;
  background: var(--brand-soft);
  transform: translateY(-1px);
}

.account-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--ink);
}

.account-desc {
  font-size: 12px;
  color: var(--muted);
  text-align: right;
}

.account-cred {
  grid-column: 1 / -1;
  font-size: 12px;
  color: #2563eb;
  font-family: ui-monospace, monospace;
}

@media (max-width: 860px) {
  .login-shell {
    grid-template-columns: 1fr;
  }
  .hero {
    display: none;
  }
  .form-panel {
    padding: 32px 24px;
  }
}
</style>
