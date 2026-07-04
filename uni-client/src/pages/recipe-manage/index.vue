<template>
  <view class="page">
    <view class="shell">
      <view class="panel form">
        <input v-model="form.name" class="input" placeholder="菜谱名称" />
        <picker :range="categories" range-key="name" @change="onCategoryChange">
          <view class="input">{{ categoryName || '选择分类' }}</view>
        </picker>
        <textarea v-model="form.summary" class="textarea" placeholder="简介" />
        <view class="image-row">
          <image :src="form.realImage || form.image || '/static/recipe-placeholder.svg'" mode="aspectFill" />
          <view class="btn ghost" @click="pickImage">上传真实图</view>
        </view>
        <input v-model="form.cookTime" class="input" placeholder="烹饪耗时，如 30分钟" />
        <input v-model="form.difficulty" class="input" placeholder="难度，如 简单" />
        <input v-model="form.servings" class="input" placeholder="份量，如 2人" />
        <textarea v-model="ingredientsText" class="textarea" placeholder="用料，每行一个，如：番茄 1个" />
        <textarea v-model="stepsText" class="textarea" placeholder="步骤，每行一步" />
        <view class="btn" @click="save">保存菜谱</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getContext, getRecipe, saveRecipe } from '../../api/kitchen'
import { uploadFile } from '../../api/request'
import { chooseImage, toast } from '../../utils/platform'

const context = ref({})
const categories = ref([])
const ingredientsText = ref('')
const stepsText = ref('')
const form = reactive({
  id: null,
  kitchenId: null,
  categoryId: null,
  name: '',
  summary: '',
  image: '/static/recipe-placeholder.svg',
  realImage: '',
  realImageThumb: '',
  stars: 5,
  cookTime: '',
  difficulty: '',
  servings: '',
  tags: [],
  status: 1
})
const categoryName = computed(() => categories.value.find(item => item.id === form.categoryId)?.name || '')

onLoad(async (query) => {
  context.value = await getContext()
  categories.value = context.value.categories || []
  form.kitchenId = context.value.kitchen?.id
  if (query.id) {
    const recipe = await getRecipe(query.id)
    Object.assign(form, recipe)
    ingredientsText.value = (recipe.ingredients || []).map(item => `${item.name} ${item.amount || ''}`.trim()).join('\n')
    stepsText.value = (recipe.steps || []).map(item => item.description || item.title).join('\n')
  }
})

function onCategoryChange(event) {
  const index = Number(event.detail.value)
  form.categoryId = categories.value[index]?.id
}

async function pickImage() {
  const path = await chooseImage()
  const file = await uploadFile(path, 'recipe')
  form.realImage = file.url
  form.realImageThumb = file.url
}

async function save() {
  if (!form.name.trim()) {
    toast('请填写菜谱名称')
    return
  }
  const ingredients = ingredientsText.value.split('\n').map(line => {
    const parts = line.trim().split(/\s+/)
    return { name: parts[0] || '', amount: parts.slice(1).join(' '), note: '', posterLabel: parts[0] || '' }
  }).filter(item => item.name)
  const steps = stepsText.value.split('\n').map((line, index) => ({ title: `步骤${index + 1}`, description: line.trim(), tips: '', posterText: line.trim() })).filter(item => item.description)
  const saved = await saveRecipe({ ...form, ingredients, steps })
  toast('保存成功')
  uni.redirectTo({ url: `/pages/recipe-detail/index?id=${saved.id}` })
}
</script>

<style scoped>
.form {
  display: grid;
  gap: 18rpx;
  padding: 24rpx;
}
.textarea {
  box-sizing: border-box;
  width: 100%;
  min-height: 160rpx;
  padding: 18rpx 22rpx;
  border: 1px solid #ddcfb7;
  border-radius: 8px;
  background: #fff;
}
.image-row {
  display: grid;
  grid-template-columns: 180rpx 1fr;
  gap: 18rpx;
  align-items: center;
}
.image-row image {
  width: 180rpx;
  height: 130rpx;
  border-radius: 8px;
}
</style>
