<template>
  <div>
    <div class="page-title">
      <div>
        <span class="page-eyebrow">Feedback</span>
        <h1>反馈管理</h1>
        <p>跟进用户提交的问题、建议和处理备注。</p>
      </div>
      <a-button @click="loadFeedback">刷新</a-button>
    </div>
    <div class="panel">
      <div class="filter-bar feedback-filter">
        <a-select v-model:value="filters.status" placeholder="状态" allow-clear @change="loadFeedback">
          <a-select-option value="new">新提交</a-select-option>
          <a-select-option value="processing">处理中</a-select-option>
          <a-select-option value="done">已处理</a-select-option>
        </a-select>
        <a-input-search v-model:value="filters.keyword" placeholder="搜索内容 / 联系方式 / 厨房" allow-clear @search="loadFeedback" />
      </div>
      <a-table :columns="columns" :data-source="feedbacks" row-key="id" :loading="loading" :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'content'"><span>{{ record.content }}</span></template>
          <template v-if="column.key === 'status'"><a-tag :color="statusColor(record.status)">{{ statusText(record.status) }}</a-tag></template>
          <template v-if="column.key === 'action'">
            <a-button type="link" size="small" @click="openHandle(record)">处理</a-button>
          </template>
        </template>
      </a-table>
    </div>

    <a-modal v-model:open="modalVisible" title="处理意见" :confirm-loading="saving" @ok="saveFeedback">
      <a-descriptions v-if="current" size="small" bordered :column="1">
        <a-descriptions-item label="厨房">{{ current.kitchenName || '-' }}</a-descriptions-item>
        <a-descriptions-item label="联系方式">{{ current.contact || '-' }}</a-descriptions-item>
        <a-descriptions-item label="内容">{{ current.content }}</a-descriptions-item>
      </a-descriptions>
      <a-form class="handle-form" :model="form" layout="vertical">
        <a-form-item label="处理状态">
          <a-radio-group v-model:value="form.status">
            <a-radio value="new">新提交</a-radio>
            <a-radio value="processing">处理中</a-radio>
            <a-radio value="done">已处理</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item label="处理备注">
          <a-textarea v-model:value="form.reply" :rows="4" maxlength="500" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import { listFeedback, updateFeedback } from '../api/kitchen'

const feedbacks = ref([])
const loading = ref(false)
const saving = ref(false)
const modalVisible = ref(false)
const current = ref(null)
const filters = reactive({ status: undefined, keyword: '' })
const form = reactive({ status: 'new', reply: '' })

const columns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '厨房', dataIndex: 'kitchenName', width: 150 },
  { title: '内容', key: 'content' },
  { title: '联系方式', dataIndex: 'contact', width: 160 },
  { title: '状态', key: 'status', width: 110 },
  { title: '操作', key: 'action', width: 90 }
]

async function loadFeedback() {
  loading.value = true
  try {
    feedbacks.value = await listFeedback(filters)
  } finally {
    loading.value = false
  }
}

function openHandle(record) {
  current.value = record
  Object.assign(form, { status: record.status || 'new', reply: record.reply || '' })
  modalVisible.value = true
}

async function saveFeedback() {
  saving.value = true
  try {
    await updateFeedback(current.value.id, form)
    message.success('保存成功')
    modalVisible.value = false
    await loadFeedback()
  } finally {
    saving.value = false
  }
}

function statusText(status) {
  return { new: '新提交', processing: '处理中', done: '已处理' }[status] || status
}

function statusColor(status) {
  return { new: 'orange', processing: 'blue', done: 'green' }[status] || 'default'
}

onMounted(loadFeedback)
</script>

<style scoped>
.feedback-filter {
  grid-template-columns: 160px minmax(260px, 1fr);
}

.handle-form {
  margin-top: 16px;
}
</style>
