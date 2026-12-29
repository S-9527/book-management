<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { bookApi, categoryApi } from '@/api'
import type { Book, BookPayload, Category } from '@/api/types'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const loading = ref(false)
const books = ref<Book[]>([])
const categories = ref<Category[]>([])
const total = ref(0)

const query = reactive({
  keyword: '',
  categoryId: undefined as number | undefined,
  onlyAvailable: false,
  page: 1,
  size: 10,
})

const dialogVisible = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const editingId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const emptyForm = (): BookPayload => ({
  isbn: '',
  title: '',
  author: '',
  publisher: '',
  publishDate: '',
  categoryId: 0,
  price: 0,
  totalCopies: 1,
  description: '',
  coverColor: '#2563eb',
})

const form = reactive<BookPayload>(emptyForm())

const rules: FormRules<BookPayload> = {
  isbn: [{ required: true, message: '请输入 ISBN', trigger: 'blur' }],
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  totalCopies: [{ required: true, message: '请输入馆藏数量', trigger: 'blur' }],
}

const coverColors = ['#2563eb', '#b91c1c', '#0f766e', '#b45309', '#6d28d9', '#be185d', '#374151', '#047857']

async function load() {
  loading.value = true
  try {
    const result = await bookApi.page({
      keyword: query.keyword || undefined,
      categoryId: query.categoryId,
      onlyAvailable: query.onlyAvailable,
      page: query.page,
      size: query.size,
    })
    books.value = result.content
    total.value = result.totalElements
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  categories.value = await categoryApi.list()
}

function search() {
  query.page = 1
  void load()
}

function resetQuery() {
  query.keyword = ''
  query.categoryId = undefined
  query.onlyAvailable = false
  query.page = 1
  void load()
}

function openCreate() {
  dialogMode.value = 'create'
  editingId.value = null
  Object.assign(form, emptyForm())
  if (categories.value.length) form.categoryId = categories.value[0].id
  dialogVisible.value = true
}

function openEdit(book: Book) {
  dialogMode.value = 'edit'
  editingId.value = book.id
  Object.assign(form, {
    isbn: book.isbn,
    title: book.title,
    author: book.author,
    publisher: book.publisher ?? '',
    publishDate: book.publishDate ?? '',
    categoryId: book.categoryId,
    price: book.price,
    totalCopies: book.totalCopies,
    description: book.description ?? '',
    coverColor: book.coverColor ?? '#2563eb',
  })
  dialogVisible.value = true
}

async function submit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload: BookPayload = {
      ...form,
      publishDate: form.publishDate || undefined,
      publisher: form.publisher || undefined,
      description: form.description || undefined,
    }
    if (dialogMode.value === 'create') {
      await bookApi.create(payload)
      ElMessage.success('图书添加成功')
    } else if (editingId.value != null) {
      await bookApi.update(editingId.value, payload)
      ElMessage.success('图书信息已更新')
    }
    dialogVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function remove(book: Book) {
  await ElMessageBox.confirm(`确定删除《${book.title}》吗？此操作不可恢复。`, '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await bookApi.remove(book.id)
  ElMessage.success('删除成功')
  if (books.value.length === 1 && query.page > 1) query.page -= 1
  await load()
}

onMounted(async () => {
  await Promise.all([load(), loadCategories()])
})
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h1>图书管理</h1>
        <p>共 {{ total }} 种馆藏图书</p>
      </div>
      <el-button v-if="auth.canManage" type="primary" :icon="Plus" @click="openCreate">新增图书</el-button>
    </div>

    <div class="panel">
      <div class="toolbar">
        <el-input
          v-model="query.keyword"
          placeholder="搜索书名 / 作者 / ISBN"
          clearable
          style="width: 240px"
          :prefix-icon="Search"
          @keyup.enter="search"
          @clear="search"
        />
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 150px" @change="search">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-checkbox v-model="query.onlyAvailable" @change="search">仅看可借</el-checkbox>
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <div class="spacer" />
      </div>

      <div class="table-wrap">
        <el-table v-loading="loading" :data="books" style="width: 100%" stripe>
          <el-table-column label="图书" min-width="240">
            <template #default="{ row }">
              <div class="book-cell">
                <span class="cover-chip" :style="{ background: row.coverColor || '#2563eb' }">
                  {{ row.title?.slice(0, 1) }}
                </span>
                <div>
                  <div class="book-title">{{ row.title }}</div>
                  <div class="book-sub">{{ row.author }} · {{ row.publisher || '未知出版社' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="isbn" label="ISBN" width="150" />
          <el-table-column prop="categoryName" label="分类" width="100">
            <template #default="{ row }">
              <el-tag effect="plain" round>{{ row.categoryName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="价格" width="100">
            <template #default="{ row }">¥{{ Number(row.price).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="馆藏 / 可借" width="130">
            <template #default="{ row }">
              <span :class="['stock', { low: row.availableCopies === 0 }]">
                {{ row.availableCopies }} / {{ row.totalCopies }}
              </span>
            </template>
          </el-table-column>
          <el-table-column v-if="auth.canManage" label="操作" width="160" fixed="right">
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

    <el-dialog v-model="dialogVisible" :title="dialogMode === 'create' ? '新增图书' : '编辑图书'" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <div class="form-grid">
          <el-form-item label="ISBN" prop="isbn">
            <el-input v-model="form.isbn" placeholder="如 9787115428028" />
          </el-form-item>
          <el-form-item label="书名" prop="title">
            <el-input v-model="form.title" placeholder="请输入书名" />
          </el-form-item>
          <el-form-item label="作者" prop="author">
            <el-input v-model="form.author" placeholder="请输入作者" />
          </el-form-item>
          <el-form-item label="出版社" prop="publisher">
            <el-input v-model="form.publisher" placeholder="请输入出版社" />
          </el-form-item>
          <el-form-item label="分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="出版日期" prop="publishDate">
            <el-date-picker
              v-model="form.publishDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="价格" prop="price">
            <el-input-number v-model="form.price" :min="0" :precision="2" :step="1" style="width: 100%" />
          </el-form-item>
          <el-form-item label="馆藏数量" prop="totalCopies">
            <el-input-number v-model="form.totalCopies" :min="0" :step="1" style="width: 100%" />
          </el-form-item>
        </div>
        <el-form-item label="封面颜色">
          <div class="color-row">
            <button
              v-for="color in coverColors"
              :key="color"
              type="button"
              class="color-dot"
              :class="{ active: form.coverColor === color }"
              :style="{ background: color }"
              @click="form.coverColor = color"
            />
          </div>
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="图书简介（可选）" />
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
.book-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.book-title {
  font-weight: 600;
  line-height: 1.3;
}

.book-sub {
  font-size: 12px;
  color: var(--muted);
  margin-top: 2px;
}

.stock {
  font-weight: 600;
  color: #0f766e;
}

.stock.low {
  color: #dc2626;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 12px;
}

.color-row {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.color-dot {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  border: 2px solid transparent;
  cursor: pointer;
  transition: transform 0.15s ease;
}

.color-dot.active {
  border-color: #0f172a;
  transform: scale(1.12);
}

@media (max-width: 680px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
