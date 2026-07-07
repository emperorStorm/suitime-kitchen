<template>
  <a-config-provider :theme="themeConfig">
    <router-view />
  </a-config-provider>
</template>

<script setup>
const themeConfig = {
  token: {
    colorPrimary: '#1e40af',
    colorSuccess: '#2f8b57',
    colorWarning: '#d97706',
    colorError: '#dc2626',
    borderRadius: 6,
    fontSize: 14,
    controlHeight: 34,
    colorText: '#172033',
    colorTextSecondary: '#4b5a6d',
    colorBorder: '#e4eaf2'
  },
  components: {
    Layout: {
      headerBg: '#ffffff',
      siderBg: '#0f172a'
    },
    Table: {
      headerBg: '#f4f7fb',
      headerColor: '#31415a',
      rowHoverBg: '#f8fbff'
    },
    Menu: {
      darkItemBg: 'transparent',
      darkSubMenuItemBg: 'rgba(15, 23, 42, 0.28)',
      darkItemSelectedBg: '#1e40af'
    }
  }
}
</script>
