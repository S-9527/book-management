<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { dashboardApi } from '@/api'
import type { DashboardStats } from '@/api/types'
import { formatDateTime } from '@/utils/format'

const loading = ref(true)
const stats = ref<DashboardStats | null>(null)
const categoryChartRef = ref<HTMLDivElement>()
const topChartRef = ref<HTMLDivElement>()
let categoryChart: echarts.ECharts | null = null
let topChart: echarts.ECharts | null = null

const palette = ['#2563eb', '#0ea5e9', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899', '#14b8a6']

function renderCharts() {
  if (!stats.value) return
  if (categoryChartRef.value) {
    categoryChart ??= echarts.init(categoryChartRef.value)
    categoryChart.setOption({
      color: palette,
      tooltip: { trigger: 'item', formatter: '{b}: {c} 种 ({d}%)' },
      legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { color: '#64748b', fontSize: 12 } },
      series: [
        {
          name: '分类分布',
          type: 'pie',
          radius: ['48%', '72%'],
          center: ['50%', '44%'],
          avoidLabelOverlap: true,
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          label: { show: false },
          data: stats.value.categoryDistribution.map((item) => ({ name: item.name, value: item.value })),
        },
      ],
    })
  }
  if (topChartRef.value) {
    topChart ??= echarts.init(topChartRef.value)
    const books = stats.value.topBooks
    topChart.setOption({
      grid: { left: 12, right: 28, top: 10, bottom: 8, containLabel: true },
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      xAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#eef2f7' } } },
      yAxis: {
        type: 'category',
        inverse: true,
        data: books.map((b) => b.title),
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: '#475569', width: 110, overflow: 'truncate' },
      },
      series: [
        {
          type: 'bar',
          barWidth: 14,
          data: books.map((b) => b.count),
          itemStyle: {
            borderRadius: [0, 7, 7, 0],
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#93c5fd' },
              { offset: 1, color: '#2563eb' },
            ]),
          },
          label: { show: true, position: 'right', color: '#334155', fontWeight: 600 },
        },
      ],
    })
  }
}

function handleResize() {
  categoryChart?.resize()
  topChart?.resize()
}

async function load() {
  loading.value = true
  try {
    stats.value = await dashboardApi.stats()
    await nextTick()
    renderCharts()
  } finally {
    loading.value = false
  }
}

watch(stats, () => {
  nextTick(renderCharts)
})

onMounted(() => {
  void load()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  categoryChart?.dispose()
  topChart?.dispose()
})
</script>

<template>
  <div v-loading="loading">
    <div class="page-header">
      <div>
        <h1>工作台</h1>
        <p>馆藏与借阅数据总览</p>
      </div>
      <el-button type="primary" :icon="'Refresh'" @click="load">刷新数据</el-button>
    </div>

    <template v-if="stats">
      <div class="stat-grid">
        <div class="stat-card" style="--accent: #dbeafe">
          <div class="label">馆藏书目</div>
          <div class="value">{{ stats.totalTitles }}</div>
          <div class="hint">共 {{ stats.totalCopies }} 册 · 可借 {{ stats.availableCopies }} 册</div>
        </div>
        <div class="stat-card" style="--accent: #dcfce7">
          <div class="label">注册读者</div>
          <div class="value">{{ stats.totalReaders }}</div>
          <div class="hint">持证读者总数</div>
        </div>
        <div class="stat-card" style="--accent: #fef3c7">
          <div class="label">当前借出</div>
          <div class="value">{{ stats.activeBorrows }}</div>
          <div class="hint">尚未归还的借阅</div>
        </div>
        <div class="stat-card" :style="{ '--accent': stats.overdueBorrows > 0 ? '#fee2e2' : '#e0f2fe' }">
          <div class="label">逾期未还</div>
          <div class="value" :style="{ color: stats.overdueBorrows > 0 ? '#dc2626' : undefined }">
            {{ stats.overdueBorrows }}
          </div>
          <div class="hint">超过应还日期的借阅</div>
        </div>
      </div>

      <div class="chart-grid">
        <div class="panel chart-card">
          <div class="card-head">
            <h3>图书分类分布</h3>
            <span>按书目数量统计</span>
          </div>
          <div ref="categoryChartRef" class="chart" />
        </div>
        <div class="panel chart-card">
          <div class="card-head">
            <h3>热门借阅排行</h3>
            <span>累计借阅次数 Top 8</span>
          </div>
          <div v-if="stats.topBooks.length" ref="topChartRef" class="chart" />
          <el-empty v-else description="暂无借阅数据" :image-size="80" />
        </div>
      </div>

      <div class="panel recent-card">
        <div class="card-head">
          <h3>最近借阅动态</h3>
          <router-link to="/borrows" class="more-link">查看全部 →</router-link>
        </div>
        <el-table :data="stats.recentRecords" style="width: 100%">
          <el-table-column prop="bookTitle" label="图书" min-width="160" show-overflow-tooltip />
          <el-table-column prop="readerName" label="读者" width="110" />
          <el-table-column prop="readerCardNo" label="借书证号" width="130" />
          <el-table-column label="借出时间" width="160">
            <template #default="{ row }">{{ formatDateTime(row.borrowDate) }}</template>
          </el-table-column>
          <el-table-column label="应还日期" width="120">
            <template #default="{ row }">{{ formatDateTime(row.dueDate) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'RETURNED'" type="success" effect="light">已归还</el-tag>
              <el-tag v-else-if="row.overdue" type="danger" effect="light">已逾期</el-tag>
              <el-tag v-else type="warning" effect="light">借阅中</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </template>
  </div>
</template>

<style scoped>
.chart-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-top: 16px;
}

.chart-card {
  padding: 18px 18px 10px;
}

.card-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 8px;
}

.card-head h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
}

.card-head span {
  font-size: 12px;
  color: var(--muted);
}

.chart {
  height: 280px;
  width: 100%;
}

.recent-card {
  margin-top: 16px;
  padding: 18px;
}

.more-link {
  font-size: 12px;
  color: var(--brand);
  font-weight: 600;
}

@media (max-width: 1000px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
