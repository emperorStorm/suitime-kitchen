<template>
  <div>
    <div class="page-title">
      <div>
        <span class="page-eyebrow">Overview</span>
        <h1>数据总览</h1>
        <p>集中查看厨房、菜谱、每日菜单和反馈处理状态。</p>
      </div>
      <a-space>
        <a-button @click="loadData">刷新</a-button>
        <a-button type="primary" @click="router.push('/date-plan')">查看每日菜单</a-button>
      </a-space>
    </div>

    <div class="stat-grid">
      <div v-for="item in stats" :key="item.key" class="stat-card">
        <div class="stat-icon"><component :is="item.icon" /></div>
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
        <p>{{ item.text }}</p>
      </div>
    </div>

    <div class="dashboard-layout">
      <section class="panel">
        <div class="section-title">
          <div>
            <h2>后台工作台</h2>
            <p>常用维护入口</p>
          </div>
        </div>
        <div class="quick-actions">
          <button v-for="item in actions" :key="item.path" type="button" @click="router.push(item.path)">
            <component :is="item.icon" />
            <span>{{ item.title }}</span>
            <small>{{ item.desc }}</small>
          </button>
        </div>
      </section>

      <section class="panel attention-panel">
        <div class="section-title">
          <div>
            <h2>处理提醒</h2>
            <p>优先关注反馈和今日菜单</p>
          </div>
        </div>
        <div class="attention-item">
          <span class="status-dot pending">待处理反馈</span>
          <strong>{{ summary.pendingFeedbackCount || 0 }}</strong>
        </div>
        <div class="attention-item">
          <span class="status-dot today">今日菜单</span>
          <strong>{{ summary.todayPlanCount || 0 }}</strong>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { AppstoreOutlined, CalendarOutlined, HomeOutlined, MessageOutlined, ReadOutlined, TagsOutlined } from '@ant-design/icons-vue'
import { adminSummary } from '../api/kitchen'

const router = useRouter()
const loading = ref(false)
const summary = ref({})
const stats = computed(() => [
  { key: 'kitchen', label: '厨房数量', value: summary.value.kitchenCount || 0, text: '当前账号可管理厨房', icon: HomeOutlined },
  { key: 'category', label: '分类数量', value: summary.value.categoryCount || 0, text: '启用中的菜谱分类', icon: TagsOutlined },
  { key: 'recipe', label: '菜谱数量', value: summary.value.recipeCount || 0, text: '可用于菜单计划', icon: ReadOutlined },
  { key: 'today', label: '今日菜单', value: summary.value.todayPlanCount || 0, text: '今天已安排菜谱', icon: CalendarOutlined },
  { key: 'feedback', label: '待处理反馈', value: summary.value.pendingFeedbackCount || 0, text: '新提交和处理中', icon: MessageOutlined }
])
const actions = [
  { title: '厨房维护', desc: '查看成员与状态', path: '/kitchens', icon: AppstoreOutlined },
  { title: '菜谱管理', desc: '维护图片与步骤', path: '/recipes', icon: ReadOutlined },
  { title: '每日菜单', desc: '安排当天菜谱', path: '/date-plan', icon: CalendarOutlined },
  { title: '反馈处理', desc: '跟进用户意见', path: '/feedback', icon: MessageOutlined }
]

async function loadData() {
  loading.value = true
  try {
    summary.value = await adminSummary()
  } catch (error) {
    summary.value = {}
    message.warning('后端暂不可用，已显示空数据')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.dashboard-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 16px;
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

.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.quick-actions button {
  display: grid;
  gap: 6px;
  min-height: 116px;
  padding: 16px;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  background: linear-gradient(180deg, #fff 0%, #f8fbff 100%);
  color: var(--color-text-primary);
  text-align: left;
  cursor: pointer;
}

.quick-actions button:hover {
  border-color: #bfd0e6;
  box-shadow: var(--shadow-panel);
}

.quick-actions svg {
  color: var(--color-primary);
  font-size: 22px;
}

.quick-actions span {
  font-weight: 700;
}

.quick-actions small {
  color: var(--color-text-secondary);
}

.attention-panel {
  min-height: 190px;
}

.attention-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 54px;
  border-top: 1px solid var(--color-border);
}

.attention-item strong {
  color: var(--color-text-primary);
  font-size: 24px;
}

.pending {
  color: var(--color-warm);
}

.today {
  color: var(--color-accent);
}

@media (max-width: 1180px) {
  .dashboard-layout {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
