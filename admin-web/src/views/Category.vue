<template>
  <div>
    <div class="page-title">
      <div>
        <span class="page-eyebrow">Category</span>
        <h1>分类管理</h1>
        <p>按厨房维护菜谱分类、排序、颜色和启用状态。</p>
      </div>
      <a-button type="primary" :disabled="!selectedKitchenId" @click="openCreate">添加分类</a-button>
    </div>
    <div class="panel">
      <div class="filter-bar category-filter">
        <a-select v-model:value="selectedKitchenId" placeholder="选择厨房" @change="loadCategories">
          <a-select-option v-for="item in kitchens" :key="item.id" :value="item.id">{{ item.name }}（{{ item.id }}）</a-select-option>
        </a-select>
        <a-button @click="loadAll">刷新</a-button>
      </div>
      <a-table :columns="columns" :data-source="categories" row-key="id" :loading="loading" :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'color'"><a-tag :color="record.color">{{ record.color }}</a-tag></template>
          <template v-if="column.key === 'enabled'">
            <a-tag :color="record.enabled ? 'green' : 'red'">{{ record.enabled ? '启用' : '禁用' }}</a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
              <a-popconfirm title="确定删除该分类吗？" @confirm="removeCategory(record.id)">
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <a-modal v-model:open="modalVisible" :title="form.id ? '编辑分类' : '添加分类'" :confirm-loading="saving" @ok="saveCategory">
      <a-form :model="form" layout="vertical">
        <a-form-item label="分类名称" required><a-input v-model:value="form.name" maxlength="30" /></a-form-item>
        <a-form-item label="分类说明"><a-textarea v-model:value="form.description" :rows="3" maxlength="200" /></a-form-item>
        <div class="form-grid">
          <a-form-item label="颜色"><a-input v-model:value="form.color" /></a-form-item>
          <a-form-item label="排序"><a-input-number v-model:value="form.sort" :min="0" style="width: 100%" /></a-form-item>
        </div>
        <a-form-item label="状态">
          <a-radio-group v-model:value="form.enabled">
            <a-radio :value="true">启用</a-radio>
            <a-radio :value="false">禁用</a-radio>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import { createCategory, deleteCategory, listCategories, listKitchens, updateCategory } from '../api/kitchen'

const kitchens = ref([])
const categories = ref([])
const selectedKitchenId = ref(null)
const loading = ref(false)
const saving = ref(false)
const modalVisible = ref(false)
const form = reactive({ id: null, kitchenId: null, name: '', description: '', sort: 0, color: '#2f8b57', enabled: true })

const columns = [
  { title: 'ID', dataIndex: 'id', width: 90 },
  { title: '分类名称', dataIndex: 'name' },
  { title: '说明', dataIndex: 'description' },
  { title: '颜色', key: 'color', width: 120 },
  { title: '排序', dataIndex: 'sort', width: 90 },
  { title: '状态', key: 'enabled', width: 100 },
  { title: '操作', key: 'action', width: 150 }
]

async function loadAll() {
  kitchens.value = await listKitchens({ status: 1 })
  if (!selectedKitchenId.value && kitchens.value.length) {
    selectedKitchenId.value = kitchens.value[0].id
  }
  await loadCategories()
}

async function loadCategories() {
  if (!selectedKitchenId.value) {
    categories.value = []
    return
  }
  loading.value = true
  try {
    categories.value = await listCategories({ kitchenId: selectedKitchenId.value })
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, kitchenId: selectedKitchenId.value, name: '', description: '', sort: 0, color: '#2f8b57', enabled: true })
  modalVisible.value = true
}

function openEdit(record) {
  Object.assign(form, record)
  modalVisible.value = true
}

async function saveCategory() {
  saving.value = true
  try {
    const payload = { ...form, kitchenId: selectedKitchenId.value }
    if (payload.id) {
      await updateCategory(payload.id, payload)
    } else {
      await createCategory(payload)
    }
    message.success('保存成功')
    modalVisible.value = false
    await loadCategories()
  } finally {
    saving.value = false
  }
}

async function removeCategory(id) {
  await deleteCategory(id)
  message.success('已删除')
  await loadCategories()
}

onMounted(loadAll)
</script>

<style scoped>
.category-filter {
  grid-template-columns: minmax(280px, 420px) 88px;
}
</style>
