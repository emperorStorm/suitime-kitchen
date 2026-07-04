<template>
  <view class="page">
    <view v-if="recipe" class="shell">
      <image class="cover" :src="recipe.displayImage" mode="aspectFill" />
      <view class="panel body">
        <text class="title">{{ recipe.name }}</text>
        <text class="muted">{{ recipe.categoryName }} · {{ recipe.cookTime }} · {{ recipe.difficulty }}</text>
        <text class="summary">{{ recipe.summary }}</text>
        <view class="ops">
          <view class="btn" @click="addToday">加入今日菜单</view>
          <view class="btn ghost" @click="go(`/pages/recipe-poster/index?id=${recipe.id}`)">海报</view>
          <view class="btn ghost" @click="go(`/pages/recipe-manage/index?id=${recipe.id}`)">编辑</view>
        </view>
      </view>
      <view class="panel block">
        <text class="block-title">用料</text>
        <view v-for="item in recipe.ingredients" :key="item.name" class="line">
          <text>{{ item.name }}</text>
          <text class="muted">{{ item.amount || '适量' }}</text>
        </view>
      </view>
      <view class="panel block">
        <text class="block-title">步骤</text>
        <view v-for="(item, index) in recipe.steps" :key="index" class="step">
          <text class="step-index">{{ index + 1 }}</text>
          <view>
            <text class="step-title">{{ item.title || `步骤${index + 1}` }}</text>
            <text class="muted">{{ item.description }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { addDatePlan, getContext, getRecipe } from '../../api/kitchen'
import { formatDateKey } from '../../utils/date'
import { nav, toast } from '../../utils/platform'

const recipe = ref(null)
const context = ref(null)

onLoad(async (query) => {
  context.value = await getContext()
  recipe.value = await getRecipe(query.id)
})

async function addToday() {
  await addDatePlan({ kitchenId: recipe.value.kitchenId, date: formatDateKey(), recipeId: recipe.value.id })
  toast('已加入今日菜单')
}

function go(url) {
  nav(url)
}
</script>

<style scoped>
.cover {
  width: 100%;
  height: 420rpx;
  border-radius: 8px;
  margin-bottom: 18rpx;
}
.body,
.block {
  padding: 28rpx;
  margin-bottom: 18rpx;
}
.title {
  display: block;
  font-size: 42rpx;
  font-weight: 700;
}
.summary {
  display: block;
  margin: 24rpx 0;
  line-height: 1.7;
}
.ops {
  display: flex;
  gap: 14rpx;
  flex-wrap: wrap;
}
.block-title {
  display: block;
  font-weight: 700;
  margin-bottom: 18rpx;
}
.line {
  display: flex;
  justify-content: space-between;
  padding: 18rpx 0;
  border-bottom: 1px solid #eadfc9;
}
.step {
  display: grid;
  grid-template-columns: 52rpx 1fr;
  gap: 18rpx;
  margin-bottom: 20rpx;
}
.step-index {
  width: 52rpx;
  height: 52rpx;
  line-height: 52rpx;
  text-align: center;
  border-radius: 50%;
  background: #2f8b57;
  color: #fff;
}
.step-title {
  display: block;
  font-weight: 700;
  margin-bottom: 8rpx;
}
</style>
