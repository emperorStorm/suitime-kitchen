<template>
  <div>
    <div class="page-title">
      <h1>菜谱管理</h1>
      <a-button type="primary" :disabled="!selectedKitchenId" @click="openCreate">添加菜谱</a-button>
    </div>
    <div class="panel">
      <div class="filter-bar recipe-filter">
        <a-select v-model:value="selectedKitchenId" placeholder="厨房" @change="onKitchenChange">
          <a-select-option v-for="item in kitchens" :key="item.id" :value="item.id">{{ item.name }}（{{ item.id }}）</a-select-option>
        </a-select>
        <a-select v-model:value="filters.categoryId" placeholder="分类" allow-clear @change="loadRecipes">
          <a-select-option v-for="item in categories" :key="item.id" :value="item.id">{{ item.name }}</a-select-option>
        </a-select>
        <a-select v-model:value="filters.status" placeholder="状态" allow-clear @change="loadRecipes">
          <a-select-option :value="1">启用</a-select-option>
          <a-select-option :value="0">禁用</a-select-option>
        </a-select>
        <a-input-search v-model:value="filters.keyword" placeholder="菜名 / 简介" allow-clear @search="loadRecipes" />
      </div>
      <a-table :columns="columns" :data-source="recipes" row-key="id" :loading="loading" :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'cover'"><img class="table-cover" :src="previewImage(record)" alt="" /></template>
          <template v-if="column.key === 'stars'"><a-rate :value="record.stars || 0" disabled /></template>
          <template v-if="column.key === 'tags'">
            <a-tag v-for="tag in record.tags || []" :key="tag">{{ tag }}</a-tag>
          </template>
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'red'">{{ record.status === 1 ? '启用' : '禁用' }}</a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="openEdit(record)">编辑</a-button>
              <a-button type="link" size="small" @click="openView(record)">查看</a-button>
              <a-popconfirm title="确定删除该菜谱吗？会同步清理每日菜单引用。" @confirm="removeRecipe(record.id)">
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <a-drawer v-model:open="drawerVisible" :title="form.id ? '编辑菜谱' : '添加菜谱'" width="940" :destroy-on-close="false">
      <a-form :model="form" layout="vertical">
        <div class="form-grid">
          <a-form-item label="菜谱名称" required><a-input v-model:value="form.name" maxlength="60" /></a-form-item>
          <a-form-item label="分类">
            <a-select v-model:value="form.categoryId" allow-clear>
              <a-select-option v-for="item in categories" :key="item.id" :value="item.id">{{ item.name }}</a-select-option>
            </a-select>
          </a-form-item>
        </div>
        <a-form-item label="简介"><a-textarea v-model:value="form.summary" :rows="3" maxlength="500" /></a-form-item>
        <div class="form-grid three">
          <a-form-item label="星级"><a-rate v-model:value="form.stars" /></a-form-item>
          <a-form-item label="烹饪耗时"><a-input v-model:value="form.cookTime" placeholder="45分钟" /></a-form-item>
          <a-form-item label="难度"><a-input v-model:value="form.difficulty" placeholder="简单 / 中等" /></a-form-item>
          <a-form-item label="份量"><a-input v-model:value="form.servings" placeholder="2-3人" /></a-form-item>
          <a-form-item label="状态">
            <a-radio-group v-model:value="form.status">
              <a-radio :value="1">启用</a-radio>
              <a-radio :value="0">禁用</a-radio>
            </a-radio-group>
          </a-form-item>
          <a-form-item label="标签"><a-select v-model:value="form.tags" mode="tags" /></a-form-item>
        </div>
        <a-divider orientation="left">图片字段</a-divider>
        <div class="form-grid three">
          <a-form-item label="卡通图 image"><a-input v-model:value="form.image" /></a-form-item>
          <a-form-item label="卡通图 CloudPath"><a-input v-model:value="form.imageCloudPath" /></a-form-item>
          <a-form-item label="真实图 realImage"><a-input v-model:value="form.realImage" /></a-form-item>
          <a-form-item label="真实图 CloudPath"><a-input v-model:value="form.realImageCloudPath" /></a-form-item>
          <a-form-item label="真实图缩略图"><a-input v-model:value="form.realImageThumb" /></a-form-item>
          <a-form-item label="缩略图 CloudPath"><a-input v-model:value="form.realImageThumbCloudPath" /></a-form-item>
        </div>
        <a-divider orientation="left">海报信息</a-divider>
        <div class="form-grid three">
          <a-form-item label="海报标题"><a-input v-model:value="form.posterTitle" /></a-form-item>
          <a-form-item label="海报作者"><a-input v-model:value="form.posterAuthor" /></a-form-item>
          <a-form-item label="海报备注"><a-input v-model:value="form.posterNote" /></a-form-item>
        </div>
        <a-divider orientation="left">用料</a-divider>
        <a-button size="small" @click="addIngredient">添加用料</a-button>
        <div v-for="(item, index) in form.ingredients" :key="index" class="dynamic-row ingredient-row">
          <a-input v-model:value="item.name" placeholder="食材" />
          <a-input v-model:value="item.amount" placeholder="用量" />
          <a-input v-model:value="item.note" placeholder="备注" />
          <a-input v-model:value="item.posterLabel" placeholder="海报标签" />
          <a-button danger @click="removeIngredient(index)">删除</a-button>
        </div>
        <a-divider orientation="left">步骤</a-divider>
        <a-button size="small" @click="addStep">添加步骤</a-button>
        <div v-for="(item, index) in form.steps" :key="index" class="dynamic-row step-row">
          <a-input v-model:value="item.title" placeholder="标题" />
          <a-textarea v-model:value="item.description" :rows="2" placeholder="步骤描述" />
          <a-input v-model:value="item.tips" placeholder="提示" />
          <a-input v-model:value="item.posterText" placeholder="海报文案" />
          <a-button danger @click="removeStep(index)">删除</a-button>
        </div>
      </a-form>
      <template #footer>
        <a-space>
          <a-button @click="drawerVisible = false">取消</a-button>
          <a-button type="primary" :loading="saving" @click="saveRecipe">保存</a-button>
        </a-space>
      </template>
    </a-drawer>

    <a-modal v-model:open="viewVisible" title="菜谱详情" :footer="null" width="760">
      <a-descriptions v-if="currentRecipe" bordered :column="2" size="small">
        <a-descriptions-item label="菜名">{{ currentRecipe.name }}</a-descriptions-item>
        <a-descriptions-item label="分类">{{ currentRecipe.categoryName || '-' }}</a-descriptions-item>
        <a-descriptions-item label="简介" :span="2">{{ currentRecipe.summary || '-' }}</a-descriptions-item>
        <a-descriptions-item label="真实图" :span="2"><span class="mono">{{ currentRecipe.realImage || '-' }}</span></a-descriptions-item>
        <a-descriptions-item label="缩略图" :span="2"><span class="mono">{{ currentRecipe.realImageThumb || '-' }}</span></a-descriptions-item>
      </a-descriptions>
    </a-modal>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import { createRecipe, deleteRecipe, getRecipe, listCategories, listKitchens, listRecipes, updateRecipe } from '../api/kitchen'

const kitchens = ref([])
const categories = ref([])
const recipes = ref([])
const selectedKitchenId = ref(null)
const loading = ref(false)
const saving = ref(false)
const drawerVisible = ref(false)
const viewVisible = ref(false)
const currentRecipe = ref(null)
const filters = reactive({ categoryId: undefined, keyword: '', status: 1 })
const form = reactive(buildEmptyForm())

const columns = [
  { title: '封面', key: 'cover', width: 90 },
  { title: '菜名', dataIndex: 'name' },
  { title: '分类', dataIndex: 'categoryName', width: 120 },
  { title: '星级', key: 'stars', width: 150 },
  { title: '标签', key: 'tags' },
  { title: '状态', key: 'status', width: 100 },
  { title: '操作', key: 'action', width: 200 }
]

function buildEmptyForm() {
  return {
    id: null,
    kitchenId: null,
    categoryId: null,
    name: '',
    summary: '',
    image: '',
    imageCloudPath: '',
    realImage: '',
    realImageCloudPath: '',
    realImageThumb: '',
    realImageThumbCloudPath: '',
    stars: 5,
    cookTime: '',
    difficulty: '',
    servings: '',
    posterTitle: '',
    posterAuthor: '',
    posterNote: '',
    tags: [],
    ingredients: [],
    steps: [],
    status: 1
  }
}

async function loadAll() {
  kitchens.value = await listKitchens({ status: 1 })
  if (!selectedKitchenId.value && kitchens.value.length) {
    selectedKitchenId.value = kitchens.value[0].id
  }
  await onKitchenChange()
}

async function onKitchenChange() {
  filters.categoryId = undefined
  categories.value = selectedKitchenId.value ? await listCategories({ kitchenId: selectedKitchenId.value }) : []
  await loadRecipes()
}

async function loadRecipes() {
  if (!selectedKitchenId.value) {
    recipes.value = []
    return
  }
  loading.value = true
  try {
    recipes.value = await listRecipes({ kitchenId: selectedKitchenId.value, ...filters })
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, buildEmptyForm(), { kitchenId: selectedKitchenId.value })
  drawerVisible.value = true
}

async function openEdit(record) {
  const detail = await getRecipe(record.id)
  Object.assign(form, buildEmptyForm(), detail, {
    tags: detail.tags || [],
    ingredients: detail.ingredients || [],
    steps: detail.steps || []
  })
  drawerVisible.value = true
}

async function openView(record) {
  currentRecipe.value = await getRecipe(record.id)
  viewVisible.value = true
}

async function saveRecipe() {
  saving.value = true
  try {
    const payload = { ...form, kitchenId: selectedKitchenId.value }
    if (payload.id) {
      await updateRecipe(payload.id, payload)
    } else {
      await createRecipe(payload)
    }
    message.success('保存成功')
    drawerVisible.value = false
    await loadRecipes()
  } finally {
    saving.value = false
  }
}

async function removeRecipe(id) {
  await deleteRecipe(id)
  message.success('已删除')
  await loadRecipes()
}

function addIngredient() {
  form.ingredients.push({ name: '', amount: '', note: '', posterLabel: '' })
}

function removeIngredient(index) {
  form.ingredients.splice(index, 1)
}

function addStep() {
  form.steps.push({ title: '', description: '', tips: '', posterText: '' })
}

function removeStep(index) {
  form.steps.splice(index, 1)
}

function previewImage(record) {
  return record.thumbImage || record.realImageThumb || record.realImage || record.image || PLACEHOLDER_IMAGE
}

const PLACEHOLDER_IMAGE = 'data:image/svg+xml,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 width=%2264%22 height=%2248%22%3E%3Crect width=%2264%22 height=%2248%22 fill=%22%23f5f6f2%22/%3E%3Cpath d=%22M12 34l12-14 10 10 6-7 12 11z%22 fill=%22%23c8d3c2%22/%3E%3C/svg%3E'

onMounted(loadAll)
</script>

<style scoped>
.recipe-filter {
  grid-template-columns: minmax(220px, 1fr) 180px 120px minmax(220px, 1fr);
}

.dynamic-row:first-of-type {
  margin-top: 10px;
}
</style>
