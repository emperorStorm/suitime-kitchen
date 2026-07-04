<template>
  <div>
    <div class="page-title">
      <h1>数据总览</h1>
      <a-button @click="loadData">刷新</a-button>
    </div>
    <div class="stat-grid">
      <div v-for="item in stats" :key="item.key" class="stat-card">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { adminSummary } from '../api/kitchen'

const loading = ref(false)
const summary = ref({})
const stats = computed(() => [
  { key: 'kitchen', label: '厨房数量', value: summary.value.kitchenCount || 0 },
  { key: 'category', label: '分类数量', value: summary.value.categoryCount || 0 },
  { key: 'recipe', label: '菜谱数量', value: summary.value.recipeCount || 0 },
  { key: 'today', label: '今日菜单', value: summary.value.todayPlanCount || 0 },
  { key: 'feedback', label: '待处理反馈', value: summary.value.pendingFeedbackCount || 0 }
])

async function loadData() {
  loading.value = true
  try {
    summary.value = await adminSummary()
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
