<template>
  <view class="page">
    <view class="shell">
      <view class="panel form">
        <textarea v-model="content" class="textarea" placeholder="写下你的建议或问题" />
        <input v-model="contact" class="input" placeholder="联系方式，可选" />
        <view class="btn" @click="submit">提交反馈</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { getContext, submitFeedback } from '../../api/kitchen'
import { toast } from '../../utils/platform'

const content = ref('')
const contact = ref('')

async function submit() {
  if (!content.value.trim()) {
    toast('请填写反馈内容')
    return
  }
  const context = await getContext()
  await submitFeedback({ kitchenId: context.kitchen?.id, content: content.value, contact: contact.value })
  content.value = ''
  contact.value = ''
  toast('已提交')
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
  min-height: 240rpx;
  padding: 18rpx 22rpx;
  border: 1px solid #ddcfb7;
  border-radius: 8px;
  background: #fff;
}
</style>
