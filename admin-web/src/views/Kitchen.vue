<template>
  <div>
    <div class="page-title">
      <div>
        <span class="page-eyebrow">Kitchen</span>
        <h1>厨房管理</h1>
        <p>维护厨房基础信息、启停状态与成员关系。</p>
      </div>
      <a-button type="primary" @click="openCreate">创建厨房</a-button>
    </div>
    <div class="panel">
      <div class="filter-bar kitchen-filter">
        <a-input-search v-model:value="filters.keyword" placeholder="搜索厨房名称 / ID" allow-clear @search="loadData" />
        <a-select v-model:value="filters.status" placeholder="状态" allow-clear @change="loadData">
          <a-select-option :value="1">启用</a-select-option>
          <a-select-option :value="0">停用</a-select-option>
        </a-select>
        <a-button @click="loadData">刷新</a-button>
      </div>
      <a-table :columns="columns" :data-source="kitchens" row-key="id" :loading="loading" :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'id'"><span class="mono">{{ record.id }}</span></template>
          <template v-if="column.key === 'members'"><a-tag color="green">{{ record.members?.length || 0 }} 人</a-tag></template>
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'red'">{{ record.status === 1 ? '启用' : '停用' }}</a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
              <a-button type="link" size="small" @click="openMembers(record)">成员</a-button>
              <a-popconfirm title="确定停用该厨房吗？" @confirm="disableKitchen(record.id)">
                <a-button type="link" size="small" danger>停用</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <a-modal v-model:open="modalVisible" :title="form.id ? '编辑厨房' : '创建厨房'" :confirm-loading="saving" @ok="saveKitchen">
      <a-form :model="form" layout="vertical">
        <a-form-item label="厨房名称" required>
          <a-input v-model:value="form.name" maxlength="30" />
        </a-form-item>
        <a-form-item label="状态">
          <a-radio-group v-model:value="form.status">
            <a-radio :value="1">启用</a-radio>
            <a-radio :value="0">停用</a-radio>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>

    <a-drawer v-model:open="memberVisible" title="厨房成员" width="520">
      <a-descriptions v-if="currentKitchen" size="small" bordered :column="1">
        <a-descriptions-item label="厨房">{{ currentKitchen.name }}</a-descriptions-item>
        <a-descriptions-item label="厨房 ID">{{ currentKitchen.id }}</a-descriptions-item>
      </a-descriptions>
      <a-table class="member-table" :columns="memberColumns" :data-source="currentKitchen?.members || []" row-key="id" :pagination="false">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'role'">
            <a-tag :color="record.role === 'owner' ? 'blue' : 'default'">{{ record.role }}</a-tag>
          </template>
        </template>
      </a-table>
    </a-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import { createKitchen, deleteKitchen, listKitchens, updateKitchen } from '../api/kitchen'

const kitchens = ref([])
const loading = ref(false)
const saving = ref(false)
const modalVisible = ref(false)
const memberVisible = ref(false)
const currentKitchen = ref(null)
const filters = reactive({ keyword: '', status: undefined })
const form = reactive({ id: null, name: '', status: 1 })

const columns = [
  { title: 'ID', key: 'id', width: 90 },
  { title: '厨房名称', dataIndex: 'name' },
  { title: '创建者', dataIndex: 'ownerUserId', width: 110 },
  { title: '成员', key: 'members', width: 100 },
  { title: '状态', key: 'status', width: 100 },
  { title: '操作', key: 'action', width: 190 }
]
const memberColumns = [
  { title: '成员ID', dataIndex: 'userId' },
  { title: '角色', key: 'role' },
  { title: '状态', dataIndex: 'status' }
]

async function loadData() {
  loading.value = true
  try {
    kitchens.value = await listKitchens(filters)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, name: '', status: 1 })
  modalVisible.value = true
}

function openEdit(record) {
  Object.assign(form, { id: record.id, name: record.name, status: record.status })
  modalVisible.value = true
}

function openMembers(record) {
  currentKitchen.value = record
  memberVisible.value = true
}

async function saveKitchen() {
  saving.value = true
  try {
    if (form.id) {
      await updateKitchen(form.id, form)
    } else {
      await createKitchen(form)
    }
    message.success('保存成功')
    modalVisible.value = false
    await loadData()
  } finally {
    saving.value = false
  }
}

async function disableKitchen(id) {
  await deleteKitchen(id)
  message.success('已停用')
  await loadData()
}

onMounted(loadData)
</script>

<style scoped>
.kitchen-filter {
  grid-template-columns: minmax(260px, 1fr) 160px 88px;
}

.member-table {
  margin-top: 16px;
}
</style>
