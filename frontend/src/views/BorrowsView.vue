<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { bookApi, borrowApi, readerApi } from '@/api'
import type { Book, BorrowRecord, Reader } from '@/api/types'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const records = ref<BorrowRecord[]>([])
const total = ref(0)
const availableBooks = ref<Book[]>([])
const readers = ref<Reader[]>([])

const query = reactive({
  keyword: '',
  status: '' as '' | 'BORROWED' | 'RETURNED',
  page: 1,
  size: 10,
})

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({
  bookId: undefined as number | undefined,
  readerId: undefined as number | undefined,
  borrowDays: 30,
  remark: '',
})

const rules: FormRules<typeof form> = {
  bookId: [{ required: true, message: '请选择图书', trigger: 'change' }],
  readerId: [{ required: true, message: '请选择读者', trigger: 'change' }],
  borrowDays: [{ required: true, message: '请输入借阅天数', trigger: 'blur' }],
}

const activeCount = computed(() => records.value.filter((r) => r.status === 'BORROWED').length)

async function load() {
  loading.value = true
  try {
    const result = await borrowApi.page({
      keyword: query.keyword || undefined,
      status: query.status || undefined,
      page: query.page,
      size: query.size,
    })
    records.value = result.content
    total.value = result.totalElements
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  void load()
}

function resetQuery() {
  query.keyword = ''
  query.status = ''
  query.page = 1
  void load()
}

async function openBorrow() {
  const [books, readerList] = await Promise.all([bookApi.available(200), readerApi.all()])
  availableBooks.value = books
  readers.value = readerList.filter((r) => r.status)
  form.bookId = undefined
  form.readerId = undefined
  form.borrowDays = 30
  form.remark = ''
  dialogVisible.value = true
}

async function submitBorrow() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitting.value = true
  try {
    await borrowApi.borrow({
      bookId: form.bookId!,
      readerId: form.readerId!,
      borrowDays: form.borrowDays,
      remark: form.remark || undefined,
    })
    ElMessage.success('借阅登记成功')
    dialogVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function handleReturn(record: BorrowRecord) {
  await ElMessageBox.confirm(`确认读者「${record.readerName}」归还《${record.bookTitle}》吗？`, '归还确认', {
    confirmButtonText: '确认归还',
    cancelButtonText: '取消',
    type: 'info',
  })
  await borrowApi.returnBook(record.id)
  ElMessage.success('归还成功')
  await load()
}

function statusTag(record: BorrowRecord): { label: string; type: 'success' | 'danger' | 'warning' } {
  if (record.status === 'RETURNED') return { label: '已归还', type: 'success' }
  if (record.overdue) return { label: '已逾期', type: 'danger' }
  return { label: '借阅中', type: 'warning' }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h1>借阅管理</h1>
        <p>共 {{ total }} 条借阅记录，当前页借出 {{ activeCount }} 本</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openBorrow">办理借阅</el-button>
    </div>

    <div class="panel">
      <div class="toolbar">
        <el-input
          v-model="query.keyword"
          placeholder="搜索书名 / 读者 / 借书证号"
          clearable
          style="width: 240px"
          :prefix-icon="Search"
          @keyup.enter="search"
          @clear="search"
        />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px" @change="search">
          <el-option label="借阅中" value="BORROWED" />
          <el-option label="已归还" value="RETURNED" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <div class="spacer" />
      </div>

      <div class="table-wrap">
        <el-table v-loading="loading" :data="records" style="width: 100%" stripe>
          <el-table-column label="图书" min-width="200">
            <template #default="{ row }">
              <div class="title-cell">{{ row.bookTitle }}</div>
              <div class="sub-cell">{{ row.bookIsbn }}</div>
            </template>
          </el-table-column>
          <el-table-column label="读者" width="150">
            <template #default="{ row }">
              <div class="title-cell">{{ row.readerName }}</div>
              <div class="sub-cell">{{ row.readerCardNo }}</div>
            </template>
          </el-table-column>
          <el-table-column label="借出时间" width="150">
            <template #default="{ row }">{{ formatDateTime(row.borrowDate) }}</template>
          </el-table-column>
          <el-table-column label="应还日期" width="150">
            <template #default="{ row }">
              <span :class="{ overdue: row.overdue }">{{ formatDateTime(row.dueDate) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="归还时间" width="150">
            <template #default="{ row }">{{ formatDateTime(row.returnDate) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="statusTag(row).type" effect="light">{{ statusTag(row).label }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="operatorName" label="经办人" width="110">
            <template #default="{ row }">{{ row.operatorName || '-' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status === 'BORROWED'" link type="primary" @click="handleReturn(row)">
                归还
              </el-button>
              <span v-else class="done-text">已完成</span>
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

    <el-dialog v-model="dialogVisible" title="办理借阅" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <el-form-item label="选择图书" prop="bookId">
          <el-select v-model="form.bookId" filterable placeholder="搜索并选择可借图书" style="width: 100%">
            <el-option
              v-for="book in availableBooks"
              :key="book.id"
              :label="`${book.title}（可借 ${book.availableCopies} 册）`"
              :value="book.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="选择读者" prop="readerId">
          <el-select v-model="form.readerId" filterable placeholder="搜索并选择读者" style="width: 100%">
            <el-option
              v-for="reader in readers"
              :key="reader.id"
              :label="`${reader.name}（${reader.cardNo}，在借 ${reader.activeBorrowCount} 本）`"
              :value="reader.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="借阅天数" prop="borrowDays">
          <el-input-number v-model="form.borrowDays" :min="1" :max="180" :step="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="255" placeholder="备注（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitBorrow">确认借出</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.title-cell {
  font-weight: 600;
  line-height: 1.3;
}

.sub-cell {
  font-size: 12px;
  color: var(--muted);
  margin-top: 2px;
}

.overdue {
  color: #dc2626;
  font-weight: 600;
}

.done-text {
  color: var(--muted);
  font-size: 12px;
}
</style>
