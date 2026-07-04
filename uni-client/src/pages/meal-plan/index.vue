<template>
  <view class="page">
    <view class="shell">
      <view class="month panel">
        <view class="month-title">
          <text>{{ currentMonthLabel }}</text>
          <view>
            <text class="link" @click="changeMonth(-1)">上月</text>
            <text class="link" @click="changeMonth(1)">下月</text>
          </view>
        </view>
        <view class="calendar">
          <text v-for="(item, index) in days" :key="item ? item.date : `blank-${index}`" :class="['day', item && selectedDate === item.date ? 'active' : '', item && datePlan[item.date] ? 'marked' : '']" @click="item && selectDate(item.date)">
            {{ item ? item.day : '' }}
          </text>
        </view>
      </view>

      <view class="section-head">
        <text>{{ selectedDate }} 菜谱</text>
      </view>
      <view v-if="selectedRecipes.length" class="list">
        <view v-for="item in selectedRecipes" :key="item.id" class="row panel">
          <image :src="item.thumbImage || item.displayImage" mode="aspectFill" />
          <view class="row-main">
            <text class="recipe-name">{{ item.name }}</text>
            <text class="muted">{{ item.cookTime }} · {{ item.difficulty }}</text>
          </view>
          <text class="remove" @click="remove(item.id)">移出</text>
        </view>
      </view>
      <view v-else class="empty panel">这一天还没有安排菜谱</view>

      <view class="section-head">
        <text>购物清单</text>
      </view>
      <view class="panel shopping">
        <text v-for="item in shopping" :key="item.name" class="shopping-item">{{ item.name }} × {{ item.count }}</text>
        <text v-if="!shopping.length" class="muted">暂无食材</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getContext, removeDatePlan, shoppingList } from '../../api/kitchen'
import { formatDateKey, monthDays } from '../../utils/date'

const currentMonth = ref(new Date())
const selectedDate = ref(formatDateKey())
const context = ref({ recipes: [], datePlan: {} })
const shopping = ref([])
const days = computed(() => monthDays(currentMonth.value))
const datePlan = computed(() => context.value.datePlan || {})
const currentMonthLabel = computed(() => `${currentMonth.value.getFullYear()}年${currentMonth.value.getMonth() + 1}月`)
const selectedRecipes = computed(() => {
  const ids = datePlan.value[selectedDate.value] || []
  return ids.map(id => context.value.recipes.find(item => String(item.id) === String(id))).filter(Boolean)
})

onShow(load)

async function load() {
  context.value = await getContext()
  await loadShopping()
}

function changeMonth(offset) {
  currentMonth.value = new Date(currentMonth.value.getFullYear(), currentMonth.value.getMonth() + offset, 1)
}

async function selectDate(date) {
  selectedDate.value = date
  await loadShopping()
}

async function remove(recipeId) {
  await removeDatePlan({ kitchenId: context.value.kitchen.id, date: selectedDate.value, recipeId })
  await load()
}

async function loadShopping() {
  if (context.value.kitchen) {
    shopping.value = await shoppingList(context.value.kitchen.id, selectedDate.value)
  }
}
</script>

<style scoped>
.month {
  padding: 24rpx;
}
.month-title {
  display: flex;
  justify-content: space-between;
  font-weight: 700;
  margin-bottom: 20rpx;
}
.link {
  margin-left: 22rpx;
  color: #2f8b57;
}
.calendar {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 10rpx;
}
.day {
  height: 72rpx;
  line-height: 72rpx;
  text-align: center;
  border-radius: 8px;
  background: #fff;
}
.day.marked {
  color: #d97706;
  font-weight: 700;
}
.day.active {
  background: #2f8b57;
  color: #fff;
}
.section-head {
  margin: 30rpx 4rpx 16rpx;
  font-weight: 700;
}
.list {
  display: grid;
  gap: 14rpx;
}
.row {
  display: grid;
  grid-template-columns: 128rpx 1fr 90rpx;
  gap: 18rpx;
  align-items: center;
  padding: 14rpx;
}
.row image {
  width: 128rpx;
  height: 96rpx;
  border-radius: 8px;
}
.recipe-name {
  display: block;
  font-weight: 700;
}
.remove {
  color: #b91c1c;
}
.empty,
.shopping {
  padding: 28rpx;
}
.shopping-item {
  display: inline-flex;
  margin: 0 12rpx 12rpx 0;
  padding: 12rpx 18rpx;
  border-radius: 8px;
  background: #edf7ef;
  color: #2f8b57;
}
</style>
