<template>
  <view class="page">
    <view v-if="recipe" class="poster">
      <image :src="recipe.displayImage" mode="aspectFill" />
      <view class="poster-body">
        <text class="title">{{ recipe.posterTitle || recipe.name }}</text>
        <text class="meta">{{ recipe.cookTime }} · {{ recipe.difficulty }} · {{ recipe.servings }}</text>
        <view class="ingredients">
          <text v-for="item in recipe.ingredients" :key="item.name">{{ item.name }}</text>
        </view>
        <text class="note">{{ recipe.posterNote || recipe.summary }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getRecipe } from '../../api/kitchen'

const recipe = ref(null)

onLoad(async (query) => {
  recipe.value = await getRecipe(query.id)
})
</script>

<style scoped>
.poster {
  max-width: 760rpx;
  margin: 0 auto;
  overflow: hidden;
  border-radius: 8px;
  background: #fffaf1;
  border: 1px solid #eadfc9;
  box-shadow: 0 16px 48px rgba(42, 51, 38, 0.14);
}
.poster image {
  width: 100%;
  height: 520rpx;
}
.poster-body {
  padding: 38rpx;
}
.title {
  display: block;
  font-size: 52rpx;
  font-weight: 800;
  line-height: 1.1;
  color: #2f4d34;
}
.meta {
  display: block;
  margin: 16rpx 0 24rpx;
  color: #b45309;
}
.ingredients {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-bottom: 24rpx;
}
.ingredients text {
  padding: 10rpx 16rpx;
  border-radius: 8px;
  background: #edf7ef;
  color: #2f8b57;
}
.note {
  line-height: 1.7;
}
</style>
