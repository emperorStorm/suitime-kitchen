<template>
  <view class="page">
    <view class="shell">
      <view class="toolbar">
        <input v-model="keyword" class="input" placeholder="搜索菜名 / 简介" @confirm="filterRecipes" />
        <view class="btn" @click="go('/pages/recipe-manage/index')">新增</view>
      </view>
      <scroll-view scroll-x class="chips">
        <text :class="['chip', !categoryId ? 'active' : '']" @click="selectCategory(null)">全部</text>
        <text v-for="item in categories" :key="item.id" :class="['chip', categoryId === item.id ? 'active' : '']" @click="selectCategory(item.id)">{{ item.name }}</text>
      </scroll-view>
      <view class="recipe-grid">
        <view v-for="item in recipes" :key="item.id" class="recipe-card panel" @click="go(`/pages/recipe-detail/index?id=${item.id}`)">
          <image :src="item.thumbImage || item.displayImage" mode="aspectFill" />
          <view class="recipe-body">
            <text class="recipe-name">{{ item.name }}</text>
            <text class="muted">{{ item.categoryName || '未分类' }} · {{ item.cookTime || '未填写耗时' }}</text>
          </view>
          <view class="cart" @click.stop="addToday(item.id)">购</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { addDatePlan, getContext, listRecipes } from '../../api/kitchen'
import { formatDateKey } from '../../utils/date'
import { nav, toast } from '../../utils/platform'

const context = ref({})
const categories = ref([])
const recipes = ref([])
const keyword = ref('')
const categoryId = ref(null)

onShow(load)

async function load() {
  context.value = await getContext()
  categories.value = context.value.categories || []
  await filterRecipes()
}

async function filterRecipes() {
  if (!context.value.kitchen) return
  recipes.value = await listRecipes({ kitchenId: context.value.kitchen.id, categoryId: categoryId.value, keyword: keyword.value })
}

function selectCategory(id) {
  categoryId.value = id
  filterRecipes()
}

async function addToday(recipeId) {
  await addDatePlan({ kitchenId: context.value.kitchen.id, date: formatDateKey(), recipeId })
  toast('已加入今日菜单')
}

function go(url) {
  nav(url)
}
</script>

<style scoped>
.toolbar {
  display: grid;
  grid-template-columns: 1fr 160rpx;
  gap: 16rpx;
  margin-bottom: 20rpx;
}
.chips {
  white-space: nowrap;
  margin-bottom: 20rpx;
}
.chip {
  display: inline-flex;
  padding: 14rpx 24rpx;
  margin-right: 12rpx;
  border-radius: 8px;
  background: #fffaf1;
  border: 1px solid #eadfc9;
}
.chip.active {
  background: #2f8b57;
  border-color: #2f8b57;
  color: #fff;
}
.recipe-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18rpx;
}
.recipe-card {
  position: relative;
  overflow: hidden;
}
.recipe-card image {
  width: 100%;
  height: 240rpx;
}
.recipe-body {
  padding: 18rpx;
}
.recipe-name {
  display: block;
  font-weight: 700;
  margin-bottom: 8rpx;
}
.cart {
  position: absolute;
  right: 16rpx;
  bottom: 16rpx;
  width: 58rpx;
  height: 58rpx;
  line-height: 58rpx;
  text-align: center;
  border-radius: 50%;
  background: #d97706;
  color: #fff;
  font-size: 24rpx;
}
@media screen and (max-width: 600px) {
  .recipe-grid {
    grid-template-columns: 1fr;
  }
}
</style>
