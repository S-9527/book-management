<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { readerApi } from '@/api'
import type { Reader, ReaderPayload } from '@/api/types'
import { useAuthStore } from '@/stores/auth'
import { formatDate } from '@/utils/format'

const auth = useAuthStore()
const loading = ref(false)
const readers = ref<Reader[]>([])
const total = ref(0)

const query = reactive({
  keyword: '',
  page: 1,
  size: 10,
})

const dialogVisible = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const editingId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const emptyForm = (): ReaderPayload => ({
  cardNo: '',
  name: '',
  phone: '',
  email: '',
  status: true,
})
const form = reactive<ReaderPayload>(emptyForm())

const rules: FormRules<ReaderPayload> = {
  cardNo: [{ required: true, message: '请输入借书证号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入读者姓名', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
}

async function load() {
  loading.value = true
  try {
    const result = await readerApi.page({
      keyword: query.keyword || undefined,
      page: query.page,
      size: query.size,
    })
    readers.value = result.content
    total.value = result.totalElements
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  void load()
}

function openCreate() {
  dialogMode.value = 'create'
  editingId.value = null
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function openEdit(reader: Reader) {
  dialogMode.value = 'edit'
  editingId.value = reader.id
  Object.assign(form, {
    cardNo: reader.cardNo,
    name: reader.name,
    phone: reader.phone ?? '',
    email: reader.email ?? '',
    status: reader.status,
  })
  dialogVisible.value = true
}

async function submit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload: ReaderPayload = {
      ...form,
      phone: form.phone || undefined,
      email: form.email || undefined,
    }
    if (dialogMode.value === 'create') {
      await readerApi.create(payload)
      ElMessage.success('读者添加成功')
    } else if (editingId.value != null) {
      await readerApi.update(editingId.value, payload)
      ElMessage.success('读者信息已更新')
    }
    dialogVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function remove(reader: Reader) {
  await ElMessageBox.confirm(`确定删除读者「${reader.name}」吗？`, '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await readerApi.remove(reader.id)
  ElMessage.success('删除成功')
  if (readers.value.length === 1 && query.page > 1) query.page -= 1
  await load()
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h1>读者管理</h1>
        <p>共 {{ total }} 位注册读者</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增读者</el-button>
    </div>

    <div class="panel">
      <div class="toolbar">
        <el-input
          v-model="query.keyword"
          placeholder="搜索姓名 / 借书证号 / 手机号"
          clearable
          style="width: 260px"
          :prefix-icon="Search"
          @keyup.enter="search"
          @clear="search"
        />
        <el-button type="primary" plain @click="search">查询</el-button>
        <div class="spacer" />
      </div>

      <div class="table-wrap">
        <el-table v-loading="loading" :data="readers" style="width: 100%" stripe>
          <el-table-column label="读者" min-width="160">
            <template #default="{ row }">
              <div class="reader-cell">
                <span class="reader-avatar">{{ row.name?.slice(0, 1) }}</span>
                <div>
                  <div class="reader-name">{{ row.name }}</div>
                  <div class="reader-card">{{ row.cardNo }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="140">
            <template #default="{ row }">{{ row.phone || '-' }}</template>
          </el-table-column>
          <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip>
            <template #default="{ row }">{{ row.email || '-' }}</template>
          </el-table-column>
          <el-table-column label="在借数量" width="110" align="center">
            <template #default="{ row }">
              <el-tag :type="row.activeBorrowCount > 0 ? 'warning' : 'info'" effect="plain">
                {{ row.activeBorrowCount }} 本
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status ? 'success' : 'danger'" effect="light">
                {{ row.status ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="注册日期" width="120">
            <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button v-if="auth.isAdmin" link type="danger" @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrap">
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

    <el-dialog v-model="dialogVisible" :title="dialogMode === 'create' ? '新增读者' : '编辑读者'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <el-form-item label="借书证号" prop="cardNo">
          <el-input v-model="form.cardNo" placeholder="如 R20260007" maxlength="30" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入读者姓名" maxlength="50" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="20" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" maxlength="100" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" active-text="正常" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.reader-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.reader-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #38bdf8, #2563eb);
  color: #fff;
  font-weight: 700;
  flex-shrink: 0;
}

.reader-name {
  font-weight: 600;
  line-height: 1.3;
}

.reader-card {
  font-size: 12px;
  color: var(--muted);
}
</style>
