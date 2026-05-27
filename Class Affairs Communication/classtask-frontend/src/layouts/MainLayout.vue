<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  OrderedListOutlined,
  TeamOutlined,
  ClusterOutlined,
  SendOutlined,
  BellOutlined,
  FileOutlined,
  BarChartOutlined,
  UserOutlined,
  LogoutOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '@/stores/user'
import { logout as apiLogout } from '@/api/auth'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const collapsed = ref(false)

const menuItems = [
  { key: '/task', icon: OrderedListOutlined, label: '任务管理' },
  { key: '/class', icon: TeamOutlined, label: '班级管理' },
  { key: '/group', icon: ClusterOutlined, label: '小组管理' },
  { key: '/assignment', icon: SendOutlined, label: '指派管理' },
  { key: '/notification', icon: BellOutlined, label: '通知管理' },
  { key: '/file', icon: FileOutlined, label: '文件管理' },
  { key: '/statistics', icon: BarChartOutlined, label: '数据统计' },
  { key: '/user', icon: UserOutlined, label: '用户管理' }
]

const handleMenuClick = ({ key }: { key: string }) => {
  router.push(key)
}

const handleLogout = async () => {
  try { await apiLogout() } catch { /* ignore */ }
  userStore.logout()
  router.push('/login')
}
</script>

<template>
  <a-layout style="min-height: 100vh">
    <a-layout-sider v-model:collapsed="collapsed" :trigger="null" collapsible>
      <div class="logo" />
      <a-menu
        theme="dark"
        mode="inline"
        :selected-keys="[route.path]"
        @click="handleMenuClick"
      >
        <a-menu-item v-for="item in menuItems" :key="item.key">
          <component :is="item.icon" />
          <span>{{ item.label }}</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header style="background: #fff; padding: 0 16px; display: flex; justify-content: space-between; align-items: center">
        <a-button type="text" @click="collapsed = !collapsed">
          <MenuUnfoldOutlined v-if="collapsed" />
          <MenuFoldOutlined v-else />
        </a-button>
        <a-dropdown>
          <a-space style="cursor: pointer">
            <UserOutlined />
            <span>{{ userStore.userInfo?.realName || userStore.userInfo?.username || '管理员' }}</span>
          </a-space>
          <template #overlay>
            <a-menu @click="({ key }: { key: string }) => key === 'logout' && handleLogout()">
              <a-menu-item key="logout">
                <LogoutOutlined /> 退出登录
              </a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
      </a-layout-header>
      <a-layout-content style="margin: 16px">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<style scoped>
.logo {
  height: 32px;
  margin: 16px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 4px;
}
</style>
