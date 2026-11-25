<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <!-- Logo区域 -->
      <div class="logo-area">
        <img src="@/assets/logo.svg" class="logo-icon" v-if="!isCollapse" />
        <span class="logo-text" v-if="!isCollapse">在线学习平台</span>
        <img src="@/assets/logo.svg" class="logo-icon-small" v-else />
      </div>
      <!-- 导航菜单 -->
      <el-scrollbar>
        <el-menu
          :default-active="currentRoute"
          :collapse="isCollapse"
          background-color="#001529"
          text-color="#ffffffb3"
          active-text-color="#fff"
          unique-opened
          @select="handleMenuSelect"
        >
          <!-- 固定首页菜单 -->
          <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          <template v-for="menu in filteredMenus" :key="menu.id">
            <!-- 有子菜单 -->
            <el-sub-menu :index="menu.path || String(menu.id)" v-if="menu.children && menu.children.length">
              <template #title>
                <el-icon><component :is="menu.icon || 'Menu'" /></el-icon>
                <span>{{ menu.name }}</span>
              </template>
              <el-menu-item
                v-for="child in filterChildren(menu.children)"
                :key="child.id"
                :index="child.path"
              >
                <el-icon><component :is="child.icon || 'Document'" /></el-icon>
                <span>{{ child.name }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 无子菜单 -->
            <el-menu-item :index="menu.path" v-else>
              <el-icon><component :is="menu.icon || 'Document'" /></el-icon>
              <span>{{ menu.name }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 右侧内容 -->
    <el-container class="layout-main-container">
      <!-- 顶部导航栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="userStore.toggleCollapse()">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click">
            <div class="user-info">
              <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
                {{ userInfo?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="user-name">{{ userInfo?.nickname || '用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主体内容区 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = computed(() => userStore.isCollapse)
const userInfo = computed(() => userStore.userInfo)
const currentRoute = computed(() => route.path)

// 头像URL计算
const avatarUrl = computed(() => {
  if (userInfo.value?.avatar) {
    return userInfo.value.avatar
  }
  return ''
})

/**
 * 过滤菜单 - 需求 #12: 在菜单管理和菜单分配中隐藏"菜单管理"选项
 * 这里过滤掉 visible=0 的菜单
 */
const filteredMenus = computed(() => {
  return (userStore.menuList || []).filter(m => m.visible !== 0 && m.path !== '/dashboard')
})

/** 过滤子菜单 - 隐藏 visible=0 的菜单项 */
function filterChildren(children) {
  return (children || []).filter(c => c.visible !== 0)
}

/** 菜单点击 - 手动导航 */
function handleMenuSelect(index) {
  if (index && index !== route.path) {
    router.push(index)
  }
}

/** 退出登录 */
function handleLogout() {
  userStore.logout()
  router.push('/login')
}

// 初始化 - 获取菜单
onMounted(() => {
  if (!userStore.menuList || userStore.menuList.length === 0) {
    userStore.fetchMenuList()
  }
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.layout-aside {
  background-color: #001529;
  transition: width 0.3s;
  overflow: hidden;
}
.logo-area {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}
.logo-icon {
  width: 28px;
  height: 28px;
  margin-right: 8px;
}
.logo-icon-small {
  width: 28px;
  height: 28px;
}
.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}
/* 菜单样式覆盖 */
.layout-aside :deep(.el-menu) {
  border-right: none;
}
.layout-aside :deep(.el-menu-item.is-active) {
  background-color: #2D8CF0 !important;
}
.layout-aside :deep(.el-sub-menu__title:hover),
.layout-aside :deep(.el-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.08) !important;
}
/* 头部 */
.layout-header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  padding: 0 20px;
  height: 50px;
  z-index: 10;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #333;
}
.collapse-btn:hover {
  color: #2D8CF0;
}
.header-right {
  display: flex;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
}
.user-info:hover {
  background: #f5f5f5;
}
.user-name {
  font-size: 14px;
  color: #333;
}
/* 主体 */
.layout-main-container {
  background-color: #f0f2f5;
}
.layout-main {
  padding: 16px;
  overflow-y: auto;
}
</style>
