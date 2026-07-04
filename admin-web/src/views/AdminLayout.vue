<template>
  <a-layout class="admin-shell">
    <a-layout-sider width="220" class="side">
      <div class="side-brand">
        <span>食</span>
        <strong>岁时厨房</strong>
      </div>
      <a-menu v-model:selectedKeys="selectedKeys" theme="dark" mode="inline" @click="onMenuClick">
        <a-menu-item key="/dashboard"><dashboard-outlined />数据总览</a-menu-item>
        <a-menu-item key="/kitchens"><home-outlined />厨房管理</a-menu-item>
        <a-menu-item key="/categories"><tags-outlined />分类管理</a-menu-item>
        <a-menu-item key="/recipes"><read-outlined />菜谱管理</a-menu-item>
        <a-menu-item key="/date-plan"><calendar-outlined />每日菜单</a-menu-item>
        <a-menu-item key="/feedback"><message-outlined />反馈管理</a-menu-item>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header class="topbar">
        <div>
          <strong>{{ route.meta.title || '管理端' }}</strong>
          <span>PC 后台管理系统</span>
        </div>
        <a-space>
          <a-avatar>{{ user.nickname?.slice(0, 1) || '岁' }}</a-avatar>
          <span>{{ user.nickname || user.phone || '管理员' }}</span>
          <a-button @click="logout">退出</a-button>
        </a-space>
      </a-layout-header>
      <a-layout-content class="content">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { CalendarOutlined, DashboardOutlined, HomeOutlined, MessageOutlined, ReadOutlined, TagsOutlined } from '@ant-design/icons-vue'
import { clearSession, getCurrentUser } from '../api/request'

const route = useRoute()
const router = useRouter()
const user = getCurrentUser()
const selectedKeys = computed(() => [route.path])

function onMenuClick({ key }) {
  router.push(key)
}

function logout() {
  clearSession()
  router.replace('/login')
}
</script>

<style scoped>
.admin-shell {
  min-height: 100vh;
}

.side {
  background: #24352b;
}

.side :deep(.ant-menu-dark) {
  background: #24352b;
}

.side-brand {
  display: flex;
  gap: 10px;
  align-items: center;
  height: 64px;
  padding: 0 18px;
  color: #fff;
}

.side-brand span {
  display: grid;
  width: 32px;
  height: 32px;
  place-items: center;
  border-radius: 6px;
  background: #2f8b57;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 24px;
  border-bottom: 1px solid #dfe4d7;
  background: #fff;
}

.topbar strong {
  display: block;
  color: #1f2b25;
  line-height: 1.2;
}

.topbar span {
  color: #6b756f;
  font-size: 12px;
}

.content {
  min-height: calc(100vh - 64px);
  padding: 22px;
  background: #f5f6f2;
}
</style>
