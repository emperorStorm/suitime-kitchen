<template>
  <main class="login-page">
    <section class="product-panel">
      <div class="product-mark"><shop-outlined /></div>
      <div>
        <span class="login-eyebrow">Kitchen Console</span>
        <h1>岁时厨房管理端</h1>
        <p>统一维护厨房、菜谱、每日菜单与用户反馈数据。</p>
      </div>
      <div class="product-points">
        <span><database-outlined /> MySQL 数据后台</span>
        <span><calendar-outlined /> 菜单计划管理</span>
        <span><message-outlined /> 反馈处理闭环</span>
      </div>
    </section>

    <section class="login-card">
      <div class="login-header">
        <div class="login-icon"><login-outlined /></div>
        <div>
          <h2>账号登录</h2>
          <p>使用后端账号进入 PC 管理系统</p>
        </div>
      </div>
      <a-form ref="formRef" layout="vertical" :model="form" :rules="rules" @finish="submit">
        <a-form-item label="手机号" name="phone">
          <a-input v-model:value="form.phone" size="large" placeholder="请输入手机号">
            <template #prefix><user-outlined /></template>
          </a-input>
        </a-form-item>
        <a-form-item label="密码" name="password">
          <a-input-password v-model:value="form.password" size="large" placeholder="请输入密码">
            <template #prefix><lock-outlined /></template>
          </a-input-password>
        </a-form-item>
        <a-button type="primary" html-type="submit" size="large" block :loading="loading">
          {{ loading ? '登录中...' : '登录管理端' }}
        </a-button>
      </a-form>
      <div class="login-footer">
        <span>默认账号</span>
        <strong>13800000000 / suitime123</strong>
      </div>
    </section>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { CalendarOutlined, DatabaseOutlined, LockOutlined, LoginOutlined, MessageOutlined, ShopOutlined, UserOutlined } from '@ant-design/icons-vue'
import { login } from '../api/auth'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const form = reactive({ phone: '13800000000', password: 'suitime123' })
const rules = {
  phone: [{ required: true, message: '请填写手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请填写密码', trigger: 'blur' }]
}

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
  grid-template-columns: minmax(420px, 0.9fr) 460px;
  gap: 36px;
  align-items: center;
  justify-content: center;
  padding: 48px;
  background:
    linear-gradient(135deg, rgba(30, 64, 175, 0.12), transparent 34%),
    linear-gradient(315deg, rgba(47, 139, 87, 0.10), transparent 32%),
    #f3f6fb;
}

.product-panel {
  display: grid;
  gap: 24px;
  max-width: 560px;
  padding: 36px;
  border: 1px solid rgba(228, 234, 242, 0.88);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.68);
  box-shadow: var(--shadow-panel);
  backdrop-filter: blur(16px);
}

.product-mark,
.login-icon {
  display: grid;
  place-items: center;
  border-radius: 12px;
  color: #fff;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
}

.product-mark {
  width: 58px;
  height: 58px;
  font-size: 28px;
}

.login-eyebrow {
  color: var(--color-primary);
  font-size: 13px;
  font-weight: 700;
}

.product-panel h1 {
  margin: 8px 0 12px;
  color: var(--color-text-primary);
  font-size: 36px;
  line-height: 1.18;
}

.product-panel p {
  max-width: 460px;
  margin: 0;
  color: var(--color-text-secondary);
  font-size: 15px;
  line-height: 1.8;
}

.product-points {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.product-points span {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  min-height: 42px;
  padding: 0 12px;
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: #fff;
  color: var(--color-text-secondary);
  font-size: 12px;
  white-space: nowrap;
}

.login-card {
  width: 440px;
  padding: 34px;
  border: 1px solid var(--color-border);
  border-radius: 14px;
  background: #fff;
  box-shadow: var(--shadow-float);
}

.login-header {
  display: flex;
  gap: 14px;
  align-items: center;
  margin-bottom: 26px;
}

.login-icon {
  width: 46px;
  height: 46px;
  flex: 0 0 auto;
  font-size: 20px;
}

.login-header h2 {
  margin: 0 0 4px;
  color: var(--color-text-primary);
  font-size: 24px;
}

.login-header p {
  margin: 0;
  color: var(--color-text-secondary);
  font-size: 13px;
}

.login-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
  color: var(--color-text-secondary);
  font-size: 13px;
}

.login-footer strong {
  color: var(--color-text-primary);
  font-weight: 650;
}

@media (max-width: 1100px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .product-panel {
    display: none;
  }

  .login-card {
    justify-self: center;
  }
}
</style>
