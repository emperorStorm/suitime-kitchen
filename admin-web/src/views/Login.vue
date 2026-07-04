<template>
  <main class="login-page">
    <section class="login-panel">
      <div class="brand">
        <div class="brand-mark">食</div>
        <div>
          <h1>岁时厨房管理端</h1>
          <p>后台数据维护</p>
        </div>
      </div>
      <a-form layout="vertical" :model="form" @finish="submit">
        <a-form-item label="手机号" name="phone" :rules="[{ required: true, message: '请填写手机号' }]">
          <a-input v-model:value="form.phone" size="large" />
        </a-form-item>
        <a-form-item label="密码" name="password" :rules="[{ required: true, message: '请填写密码' }]">
          <a-input-password v-model:value="form.password" size="large" />
        </a-form-item>
        <a-button type="primary" html-type="submit" size="large" block :loading="loading">登录</a-button>
      </a-form>
      <p class="hint">默认账号：13800000000 / suitime123</p>
    </section>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { login } from '../api/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({ phone: '13800000000', password: 'suitime123' })

async function submit() {
  loading.value = true
  try {
    await login(form)
    message.success('登录成功')
    router.replace('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  place-items: center;
  background:
    linear-gradient(135deg, rgba(47, 139, 87, 0.08), transparent 32%),
    #f5f6f2;
}

.login-panel {
  width: 420px;
  padding: 30px;
  border: 1px solid #dfe4d7;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 18px 50px rgba(37, 49, 43, 0.08);
}

.brand {
  display: flex;
  gap: 14px;
  align-items: center;
  margin-bottom: 24px;
}

.brand-mark {
  display: grid;
  width: 48px;
  height: 48px;
  place-items: center;
  border-radius: 8px;
  background: #2f8b57;
  color: #fff;
  font-size: 22px;
  font-weight: 700;
}

h1 {
  margin: 0 0 4px;
  color: #1f2b25;
  font-size: 22px;
}

p {
  margin: 0;
  color: #6b756f;
}

.hint {
  margin-top: 14px;
  font-size: 13px;
}
</style>
