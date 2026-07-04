<template>
  <view class="page">
    <view class="shell">
      <view class="panel form">
        <input v-model="form.name" class="input" placeholder="分类名称" />
        <input v-model="form.description" class="input" placeholder="分类说明" />
        <view class="btn" @click="save">保存分类</view>
      </view>
      <view class="list">
        <view v-for="item in categories" :key="item.id" class="row panel">
          <view>
            <text class="name">{{ item.name }}</text>
            <text class="muted">{{ item.description }}</text>
          </view>
          <view class="ops">
            <text @click="edit(item)">编辑</text>
            <text class="danger" @click="remove(item.id)">删除</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { deleteCategory, getContext, saveCategory } from '../../api/kitchen'

const context = ref({})
const categories = ref([])
const form = reactive({ id: null, kitchenId: null, name: '', description: '', sort: 0, color: '#2f8b57', enabled: true })

onShow(load)

async function load() {
  context.value = await getContext()
  categories.value = context.value.categories || []
  form.kitchenId = context.value.kitchen?.id
}

function edit(item) {
  Object.assign(form, item)
}

async function save() {
  await saveCategory({ ...form })
  Object.assign(form, { id: null, name: '', description: '', sort: 0, color: '#2f8b57', enabled: true, kitchenId: context.value.kitchen.id })
  await load()
}

async function remove(id) {
  await deleteCategory(id)
  await load()
}
</script>

<style scoped>
.form {
  display: grid;
  gap: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}
.list {
  display: grid;
  gap: 14rpx;
}
.row {
  display: flex;
  justify-content: space-between;
  padding: 24rpx;
}
.name {
  display: block;
  font-weight: 700;
}
.ops {
  display: flex;
  gap: 24rpx;
  color: #2f8b57;
}
.danger {
  color: #b91c1c;
}
</style>
