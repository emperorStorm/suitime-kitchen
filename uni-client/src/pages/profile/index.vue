<template>
  <view class="page">
    <view class="shell">
      <view class="profile panel">
        <text class="name">{{ context.user?.nickname || '岁时用户' }}</text>
        <text class="muted">{{ context.user?.phone || '未登录' }}</text>
        <text class="kitchen">{{ context.kitchen?.name || '暂无厨房' }}</text>
      </view>
      <view class="actions panel">
        <view class="action" @click="go('/pages/category-manage/index')">分类管理</view>
        <view class="action" @click="go('/pages/recipe-manage/index')">新增菜谱</view>
        <view class="action" @click="go('/pages/feedback/index')">意见反馈</view>
      </view>
      <view class="panel form">
        <text class="form-title">创建厨房</text>
        <input v-model="kitchenName" class="input" placeholder="厨房名称" />
        <view class="btn" @click="create">创建并切换</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { createKitchen, getContext } from '../../api/kitchen'
import { nav, toast } from '../../utils/platform'

const context = reactive({ user: null, kitchen: null })
const kitchenName = ref('')

onShow(load)

async function load() {
  Object.assign(context, await getContext())
}

async function create() {
  if (!kitchenName.value.trim()) {
    toast('请填写厨房名称')
    return
  }
  await createKitchen({ name: kitchenName.value })
  kitchenName.value = ''
  await load()
}

function go(url) {
  nav(url)
}
</script>

<style scoped>
.profile {
  padding: 36rpx;
  margin-bottom: 20rpx;
}
.name {
  display: block;
  font-size: 42rpx;
  font-weight: 700;
}
.kitchen {
  display: block;
  margin-top: 20rpx;
  color: #2f8b57;
}
.actions {
  margin-bottom: 20rpx;
}
.action {
  padding: 28rpx;
  border-bottom: 1px solid #eadfc9;
}
.action:last-child {
  border-bottom: 0;
}
.form {
  display: grid;
  gap: 18rpx;
  padding: 28rpx;
}
.form-title {
  font-weight: 700;
}
</style>
