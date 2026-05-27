<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  getClassStatistics,
  getMyStatistics,
  type ClassStatistics,
  type UserStatistics
} from '@/api/statistics'
import { getClassList, type ClassItem } from '@/api/class'

// 班级选择
const selectedClassId = ref<number | undefined>(undefined)
const classOptions = ref<{ label: string; value: number }[]>([])

const loadClassOptions = async () => {
  try {
    const res = await getClassList()
    const list: ClassItem[] = Array.isArray(res) ? res : []
    classOptions.value = list.map(c => ({ label: c.name, value: c.id }))
    if (classOptions.value.length > 0 && !selectedClassId.value) {
      selectedClassId.value = classOptions.value[0].value
    }
  } catch {
    // handled by interceptor
  }
}

// 统计数据
const classStats = ref<ClassStatistics | null>(null)
const userStats = ref<UserStatistics | null>(null)
const loading = ref(false)

// 加载班级统计
const loadClassStatistics = async () => {
  if (!selectedClassId.value) return
  loading.value = true
  try {
    classStats.value = await getClassStatistics(selectedClassId.value)
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

// 加载个人统计
const loadUserStatistics = async () => {
  try {
    userStats.value = await getMyStatistics()
  } catch {
    // error handled by interceptor
  }
}

// 班级选择变化
const handleClassChange = (value: number) => {
  selectedClassId.value = value
  loadClassStatistics()
}

onMounted(() => {
  loadClassOptions()
  loadUserStatistics()
})
</script>

<template>
  <div class="statistics-page">
    <!-- 班级选择 -->
    <a-card :bordered="false" class="select-card">
      <a-form layout="inline">
        <a-form-item label="选择班级">
          <a-select
            v-model:value="selectedClassId"
            :options="classOptions"
            placeholder="请选择班级"
            style="width: 200px"
            @change="handleClassChange"
          />
        </a-form-item>
      </a-form>
    </a-card>

    <!-- 班级概览 -->
    <a-card :bordered="false" title="班级概览" class="stats-card" :loading="loading">
      <a-row :gutter="16">
        <a-col :span="4">
          <a-statistic title="任务总数" :value="classStats?.overview?.total ?? 0" />
        </a-col>
        <a-col :span="4">
          <a-statistic title="待处理" :value="classStats?.overview?.pending ?? 0" />
        </a-col>
        <a-col :span="4">
          <a-statistic title="进行中" :value="classStats?.overview?.inProgress ?? 0" />
        </a-col>
        <a-col :span="4">
          <a-statistic title="已完成" :value="classStats?.overview?.completed ?? 0" />
        </a-col>
        <a-col :span="4">
          <a-statistic title="已逾期" :value="classStats?.overview?.overdue ?? 0" :value-style="{ color: '#cf1322' }" />
        </a-col>
        <a-col :span="4">
          <a-statistic title="完成率" :value="classStats?.overview?.completionRate ?? 0" :precision="1" suffix="%" />
        </a-col>
      </a-row>
    </a-card>

    <!-- 类别分布 -->
    <a-card :bordered="false" title="类别分布" class="stats-card" :loading="loading">
      <a-table
        :data-source="classStats?.byCategory ?? []"
        :pagination="false"
        row-key="category"
      >
        <a-table-column title="类别" data-index="category" />
        <a-table-column title="任务数" data-index="total" />
        <a-table-column title="已完成" data-index="completed" />
        <a-table-column title="已逾期" data-index="overdue" />
      </a-table>
    </a-card>

    <!-- 逾期统计 -->
    <a-card :bordered="false" title="逾期统计" class="stats-card" :loading="loading">
      <a-row :gutter="16">
        <a-col v-for="item in classStats?.overdue ?? []" :key="item.category" :span="6">
          <a-card size="small">
            <a-statistic :title="item.category" :value="item.overdueCount" :value-style="{ color: '#cf1322' }" />
          </a-card>
        </a-col>
        <a-col v-if="!classStats?.overdue?.length" :span="24">
          <a-empty description="暂无逾期数据" />
        </a-col>
      </a-row>
    </a-card>

    <!-- 用户统计 -->
    <a-card :bordered="false" title="我的统计" class="stats-card">
      <a-row :gutter="16">
        <a-col :span="4">
          <a-statistic title="我的任务" :value="userStats?.overview?.total ?? 0" />
        </a-col>
        <a-col :span="4">
          <a-statistic title="待处理" :value="userStats?.overview?.pending ?? 0" />
        </a-col>
        <a-col :span="4">
          <a-statistic title="进行中" :value="userStats?.overview?.inProgress ?? 0" />
        </a-col>
        <a-col :span="4">
          <a-statistic title="已完成" :value="userStats?.overview?.completed ?? 0" />
        </a-col>
        <a-col :span="4">
          <a-statistic title="已逾期" :value="userStats?.overview?.overdue ?? 0" :value-style="{ color: '#cf1322' }" />
        </a-col>
      </a-row>
      <a-divider />
      <a-table
        :data-source="userStats?.byCategory ?? []"
        :pagination="false"
        row-key="category"
      >
        <a-table-column title="类别" data-index="category" />
        <a-table-column title="任务数" data-index="total" />
        <a-table-column title="已完成" data-index="completed" />
        <a-table-column title="已逾期" data-index="overdue" />
      </a-table>
    </a-card>
  </div>
</template>

<style scoped>
.statistics-page { padding: 16px; }
.select-card { margin-bottom: 16px; }
.stats-card { margin-bottom: 16px; }
</style>
