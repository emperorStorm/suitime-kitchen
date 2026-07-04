<template>
  <view class="page">
    <view class="shell">
      <view class="hero panel">
        <view>
          <text class="eyebrow">{{ context.kitchen?.name || '岁时厨房' }}</text>
          <text class="title">今天吃什么，厨房已经排好了</text>
          <text class="muted">菜谱、每日菜单、采购清单和家庭厨房同步在一处。</text>
        </view>
        <view class="hero-actions">
          <view class="btn" @click="go('/pages/recipe-manage/index')">新增菜谱</view>
          <view class="btn ghost" @click="go('/pages/meal-plan/index')">查看菜单</view>
        </view>
      </view>

      <view class="stats">
        <view class="stat panel">
          <text class="num">{{ context.recipes.length }}</text>
          <text>我的菜谱</text>
        </view>
        <view class="stat panel">
          <text class="num">{{ context.categories.length }}</text>
          <text>分类</text>
        </view>
        <view class="stat panel">
          <text class="num">{{ todayRecipes.length }}</text>
          <text>今日菜单</text>
        </view>
      </view>

      <view class="section-head">
        <text>今日菜单</text>
        <text class="link" @click="go('/pages/meal-plan/index')">管理</text>
      </view>
      <view v-if="todayRecipes.length" class="recipe-grid">
        <view v-for="item in todayRecipes" :key="item.id" class="recipe-card panel" @click="go(`/pages/recipe-detail/index?id=${item.id}`)">
          <image :src="item.thumbImage || item.displayImage" mode="aspectFill" />
          <view class="recipe-body">
            <text class="recipe-name">{{ item.name }}</text>
            <text class="muted">{{ item.cookTime }} · {{ item.difficulty }}</text>
          </view>
        </view>
      </view>
      <view v-else class="empty panel">今天还没有安排菜谱</view>
    </view>
  </view>
</template>

<script setup>
import { computed, reactive } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getContext } from '../../api/kitchen'
import { login } from '../../api/auth'
import { DEFAULT_PASSWORD, DEFAULT_PHONE } from '../../config/env'
import { formatDateKey } from '../../utils/date'
import { nav, toast } from '../../utils/platform'

const context = reactive({ kitchen: null, categories: [], recipes: [], datePlan: {} })
const today = formatDateKey()
const todayRecipes = computed(() => {
  const ids = context.datePlan[today] || []
  return ids.map(id => context.recipes.find(item => String(item.id) === String(id))).filter(Boolean)
})

onShow(load)

async function load() {
  try {
    await login({ phone: DEFAULT_PHONE, password: DEFAULT_PASSWORD })
    Object.assign(context, await getContext())
  } catch (error) {
    toast(error.message || '加载失败')
  }
}

function go(url) {
  nav(url)
}
</script>

<style scoped>
.hero {
  display: flex;
  gap: 28rpx;
  justify-content: space-between;
  padding: 38rpx;
}
.eyebrow {
  display: block;
  color: #b45309;
  font-size: 24rpx;
  margin-bottom: 12rpx;
}
.title {
  display: block;
  max-width: 680rpx;
  font-size: 46rpx;
  font-weight: 700;
  line-height: 1.18;
  margin-bottom: 16rpx;
}
.hero-actions {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}
.stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18rpx;
  margin: 24rpx 0;
}
.stat {
  padding: 26rpx;
}
.num {
  display: block;
  font-size: 42rpx;
  font-weight: 700;
}
.section-head {
  display: flex;
  justify-content: space-between;
  margin: 30rpx 4rpx 16rpx;
  font-weight: 700;
}
.link {
  color: #2f8b57;
}
.recipe-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18rpx;
}
.recipe-card image {
  width: 100%;
  height: 220rpx;
  border-radius: 8px 8px 0 0;
}
.recipe-body {
  padding: 18rpx;
}
.recipe-name {
  display: block;
  font-weight: 700;
  margin-bottom: 8rpx;
}
.empty {
  padding: 40rpx;
  text-align: center;
}
@media screen and (max-width: 600px) {
  .hero {
    flex-direction: column;
  }
  .stats {
    grid-template-columns: 1fr;
  }
  .recipe-grid {
    grid-template-columns: 1fr;
  }
}
</style>
