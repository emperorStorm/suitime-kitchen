<template>
  <div>
    <div class="page-title">
      <div>
        <span class="page-eyebrow">Calendar</span>
        <h1>每日菜单</h1>
        <p>按厨房和日期安排菜谱，并自动汇总购物清单。</p>
      </div>
      <a-button @click="loadPageData">刷新</a-button>
    </div>
    <div class="date-layout">
      <section class="panel">
        <div class="section-title">
          <div>
            <h2>当天菜单</h2>
            <p>{{ selectedDate }}</p>
          </div>
        </div>
        <div class="filter-bar date-filter">
          <a-select v-model:value="selectedKitchenId" placeholder="厨房" @change="onKitchenChange">
            <a-select-option v-for="item in kitchens" :key="item.id" :value="item.id">{{ item.name }}（{{ item.id }}）</a-select-option>
          </a-select>
          <a-date-picker v-model:value="selectedDate" value-format="YYYY-MM-DD" @change="loadDatePlan" />
        </div>
        <a-list bordered :data-source="datePlan" :loading="loading">
          <template #renderItem="{ item }">
            <a-list-item>
              <a-list-item-meta :title="item.recipeName" :description="`菜谱ID：${item.recipeId}`" />
              <a-button danger size="small" @click="removeFromPlan(item.recipeId)">移出</a-button>
            </a-list-item>
          </template>
          <template #locale><a-empty description="当天还没有安排菜谱" /></template>
        </a-list>
      </section>

      <section class="panel">
        <div class="section-title">
          <div>
            <h2>加入菜谱</h2>
            <p>从当前厨房菜谱中选择</p>
          </div>
        </div>
        <div class="filter-bar recipe-add-filter">
          <a-input-search v-model:value="keyword" placeholder="搜索菜谱加入当天菜单" allow-clear @search="loadRecipes" />
        </div>
        <a-table :columns="recipeColumns" :data-source="recipes" row-key="id" size="small" :pagination="{ pageSize: 6 }">
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'action'">
              <a-button type="link" size="small" @click="addToPlan(record.id)">加入</a-button>
            </template>
          </template>
        </a-table>
      </section>
    </div>

    <section class="panel shopping-panel">
      <div class="section-title compact">
        <div>
          <h2>购物清单</h2>
          <p>根据当天菜单用料汇总</p>
        </div>
      </div>
      <div class="shopping-tags">
        <a-tag v-for="item in shoppingItems" :key="item.name" color="blue">{{ item.name }} x {{ item.count }}</a-tag>
      </div>
      <a-empty v-if="!shoppingItems.length" description="暂无食材" />
    </section>
  </div>
</template>

<script setup>
import dayjs from 'dayjs'
import { computed, onMounted, ref } from 'vue'
import { message } from 'ant-design-vue'
import { addDatePlan, listDatePlan, listKitchens, listRecipes, removeDatePlan, shoppingList } from '../api/kitchen'

const kitchens = ref([])
const recipes = ref([])
const datePlan = ref([])
const selectedKitchenId = ref(null)
const selectedDate = ref(dayjs().format('YYYY-MM-DD'))
const keyword = ref('')
const loading = ref(false)
const shopping = ref([])
const shoppingItems = computed(() => shopping.value || [])

const recipeColumns = [
  { title: '菜名', dataIndex: 'name' },
  { title: '分类', dataIndex: 'categoryName', width: 120 },
  { title: '操作', key: 'action', width: 80 }
]

async function loadPageData() {
  kitchens.value = await listKitchens({ status: 1 })
  if (!selectedKitchenId.value && kitchens.value.length) {
    selectedKitchenId.value = kitchens.value[0].id
  }
  await Promise.all([loadRecipes(), loadDatePlan()])
}

async function onKitchenChange() {
  await Promise.all([loadRecipes(), loadDatePlan()])
}

async function loadRecipes() {
  if (!selectedKitchenId.value) {
    recipes.value = []
    return
  }
  recipes.value = await listRecipes({ kitchenId: selectedKitchenId.value, keyword: keyword.value, status: 1 })
}

async function loadDatePlan() {
  if (!selectedKitchenId.value || !selectedDate.value) {
    datePlan.value = []
    shopping.value = []
    return
  }
  loading.value = true
  try {
    datePlan.value = await listDatePlan({ kitchenId: selectedKitchenId.value, date: selectedDate.value })
    shopping.value = await shoppingList({ kitchenId: selectedKitchenId.value, date: selectedDate.value })
  } finally {
    loading.value = false
  }
}

async function addToPlan(recipeId) {
  await addDatePlan({ kitchenId: selectedKitchenId.value, date: selectedDate.value, recipeId })
  message.success('已加入')
  await loadDatePlan()
}

async function removeFromPlan(recipeId) {
  await removeDatePlan({ kitchenId: selectedKitchenId.value, date: selectedDate.value, recipeId })
  message.success('已移出')
  await loadDatePlan()
}

onMounted(loadPageData)
</script>

<style scoped>
.date-layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  align-items: start;
}

.date-filter {
  grid-template-columns: 1fr 160px;
}

.recipe-add-filter {
  grid-template-columns: 1fr;
}

.shopping-panel {
  margin-top: 16px;
}

.section-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.section-title h2 {
  margin: 0;
  color: var(--color-text-primary);
  font-size: 17px;
}

.section-title p {
  margin: 4px 0 0;
  color: var(--color-text-secondary);
  font-size: 12px;
}

.shopping-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.compact {
  margin-bottom: 8px;
}
</style>
