<template>
  <a-layout class="admin-shell">
    <a-layout-sider
      v-model:collapsed="collapsed"
      :trigger="null"
      collapsible
      width="240"
      :collapsed-width="78"
      class="layout-sider"
    >
      <div class="side-brand" :class="{ collapsed }">
        <div class="brand-icon"><shop-outlined /></div>
        <transition name="fade">
          <div v-if="!collapsed" class="brand-copy">
            <strong>岁时厨房</strong>
            <span>Kitchen Console</span>
          </div>
        </transition>
      </div>

      <a-menu
        :selected-keys="[route.path]"
        :open-keys="openKeys"
        theme="dark"
        mode="inline"
        class="side-menu"
        @openChange="onOpenChange"
        @click="onMenuClick"
      >
        <a-menu-item key="/dashboard">
          <template #icon><dashboard-outlined /></template>
          数据总览
        </a-menu-item>
        <a-sub-menu key="kitchen">
          <template #icon><appstore-outlined /></template>
          <template #title>厨房管理</template>
          <a-menu-item key="/kitchens">
            <template #icon><home-outlined /></template>
            厨房列表
          </a-menu-item>
          <a-menu-item key="/categories">
            <template #icon><tags-outlined /></template>
            菜谱分类
          </a-menu-item>
          <a-menu-item key="/recipes">
            <template #icon><read-outlined /></template>
            菜谱管理
          </a-menu-item>
          <a-menu-item key="/date-plan">
            <template #icon><calendar-outlined /></template>
            每日菜单
          </a-menu-item>
          <a-menu-item key="/feedback">
            <template #icon><message-outlined /></template>
            反馈管理
          </a-menu-item>
        </a-sub-menu>
      </a-menu>
    </a-layout-sider>

    <a-layout class="layout-main">
      <a-layout-header class="layout-header">
        <div class="header-left">
          <button class="trigger" type="button" @click="toggleCollapsed">
            <menu-unfold-outlined v-if="collapsed" />
            <menu-fold-outlined v-else />
          </button>
          <a-breadcrumb class="breadcrumb">
            <a-breadcrumb-item>
              <home-outlined />
            </a-breadcrumb-item>
            <a-breadcrumb-item v-if="currentParent">{{ currentParent }}</a-breadcrumb-item>
            <a-breadcrumb-item>{{ currentTitle }}</a-breadcrumb-item>
          </a-breadcrumb>
        </div>

        <div class="header-right">
          <div class="system-status">
            <span></span>
            API {{ apiBaseText }}
          </div>
          <a-dropdown>
            <button class="user-info" type="button">
              <a-avatar class="user-avatar">{{ user.nickname?.slice(0, 1) || '岁' }}</a-avatar>
              <span>{{ user.nickname || user.phone || '管理员' }}</span>
            </button>
            <template #overlay>
              <a-menu>
                <a-menu-item key="profile"><user-outlined /> 当前账号</a-menu-item>
                <a-menu-item key="logout" @click="logout"><logout-outlined /> 退出登录</a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>

      <a-layout-content class="layout-content">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  AppstoreOutlined,
  CalendarOutlined,
  DashboardOutlined,
  HomeOutlined,
  LogoutOutlined,
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  MessageOutlined,
  ReadOutlined,
  ShopOutlined,
  TagsOutlined,
  UserOutlined
} from '@ant-design/icons-vue'
import { API_BASE_URL } from '../config/env'
import { clearSession, getCurrentUser } from '../api/request'

const route = useRoute()
const router = useRouter()
const user = getCurrentUser()
const collapsed = ref(false)
const openKeys = ref(['kitchen'])

const menuMeta = {
  '/dashboard': { title: '数据总览', parent: '' },
  '/kitchens': { title: '厨房列表', parent: '厨房管理' },
  '/categories': { title: '菜谱分类', parent: '厨房管理' },
  '/recipes': { title: '菜谱管理', parent: '厨房管理' },
  '/date-plan': { title: '每日菜单', parent: '厨房管理' },
  '/feedback': { title: '反馈管理', parent: '厨房管理' }
}

const currentTitle = computed(() => menuMeta[route.path]?.title || route.meta.title || '管理端')
const currentParent = computed(() => menuMeta[route.path]?.parent || '')
const apiBaseText = computed(() => API_BASE_URL.replace(/^https?:\/\//, ''))

watch(
  () => route.path,
  (path) => {
    if (path !== '/dashboard' && !collapsed.value) {
      openKeys.value = ['kitchen']
    }
  },
  { immediate: true }
)

function toggleCollapsed() {
  collapsed.value = !collapsed.value
}

function onOpenChange(keys) {
  openKeys.value = keys
}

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

.layout-sider {
  position: relative;
  overflow: hidden;
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  box-shadow: 2px 0 16px rgba(15, 23, 42, 0.16);
}

.layout-sider::after {
  content: "";
  position: absolute;
  right: -54px;
  bottom: -54px;
  width: 160px;
  height: 160px;
  border-radius: 999px;
  background: rgba(47, 139, 87, 0.13);
  pointer-events: none;
}

.side-brand {
  display: flex;
  gap: 12px;
  align-items: center;
  height: var(--header-height);
  padding: 0 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(255, 255, 255, 0.04);
  color: #fff;
}

.side-brand.collapsed {
  justify-content: center;
  padding: 0;
}

.brand-icon {
  display: grid;
  width: 36px;
  height: 36px;
  flex: 0 0 auto;
  place-items: center;
  border-radius: 10px;
  background: linear-gradient(135deg, #2f8b57 0%, #45b36f 100%);
  color: #fff;
  font-size: 18px;
  box-shadow: 0 8px 18px rgba(47, 139, 87, 0.28);
}

.brand-copy strong {
  display: block;
  font-size: 17px;
  line-height: 1.2;
}

.brand-copy span {
  color: rgba(255, 255, 255, 0.58);
  font-size: 11px;
}

.side-menu {
  position: relative;
  z-index: 1;
  padding: 12px 10px;
  border-inline-end: 0 !important;
  background: transparent;
}

.side-menu :deep(.ant-menu-item),
.side-menu :deep(.ant-menu-submenu-title) {
  height: 42px;
  margin: 4px 0;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.78);
}

.side-menu :deep(.ant-menu-item-selected) {
  background: linear-gradient(135deg, #1e40af 0%, #2563eb 100%) !important;
  color: #fff;
  box-shadow: 0 8px 20px rgba(30, 64, 175, 0.28);
}

.layout-main {
  min-width: 0;
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: var(--header-height);
  padding: 0 22px;
  border-bottom: 1px solid var(--color-border);
  background: rgba(255, 255, 255, 0.94);
  backdrop-filter: blur(12px);
  box-shadow: 0 1px 0 rgba(15, 23, 42, 0.02);
}

.header-left,
.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.trigger,
.user-info {
  display: inline-flex;
  align-items: center;
  border: 0;
  background: transparent;
  cursor: pointer;
}

.trigger {
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 8px;
  color: var(--color-text-secondary);
  font-size: 18px;
}

.trigger:hover {
  background: #eef4fb;
  color: var(--color-primary);
}

.breadcrumb {
  color: var(--color-text-secondary);
}

.system-status {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 30px;
  padding: 0 10px;
  border: 1px solid var(--color-border);
  border-radius: 999px;
  background: #f8fafc;
  color: var(--color-text-secondary);
  font-size: 12px;
}

.system-status span {
  width: 7px;
  height: 7px;
  border-radius: 999px;
  background: var(--color-accent);
}

.user-info {
  gap: 8px;
  height: 38px;
  padding: 0 8px 0 4px;
  border: 1px solid var(--color-border);
  border-radius: 999px;
  color: var(--color-text-primary);
}

.user-info:hover {
  border-color: #c8d5e6;
  background: #f8fafc;
}

.user-avatar {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
}

.layout-content {
  min-height: calc(100vh - var(--header-height));
  padding: 22px;
  background:
    linear-gradient(135deg, rgba(30, 64, 175, 0.06), transparent 28%),
    var(--color-bg-page);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.16s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
