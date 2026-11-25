<template>
  <div class="student-layout">
    <!-- 顶部导航栏 - B站风格 -->
    <header class="top-nav">
      <div class="nav-inner">
        <!-- 左侧 Logo -->
        <div class="nav-left">
          <div class="logo" @click="$router.push('/s')">
            <svg viewBox="0 0 48 48" fill="none" class="logo-svg">
              <path d="M24 4L4 16l20 12 20-12L24 4z" fill="#00AEEC"/>
              <path d="M4 16v16l20 12V32L4 16z" fill="#00AEEC" opacity="0.6"/>
              <path d="M44 16v16L24 44V32l20-16z" fill="#00AEEC" opacity="0.4"/>
            </svg>
            <span class="logo-text">在线学习</span>
          </div>
          <!-- 导航菜单 -->
          <nav class="nav-menu">
            <router-link to="/s" class="nav-item" :class="{ active: isActive('/s') }">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </router-link>
            <router-link to="/s/courses" class="nav-item" :class="{ active: isActive('/s/courses') }">
              <el-icon><VideoPlay /></el-icon>
              <span>全部课程</span>
            </router-link>
            <router-link to="/s/my-courses" class="nav-item" :class="{ active: isActive('/s/my-courses') }">
              <el-icon><Collection /></el-icon>
              <span>我的学习</span>
            </router-link>
            <router-link to="/s/exams" class="nav-item" :class="{ active: isActive('/s/exams') }">
              <el-icon><EditPen /></el-icon>
              <span>考试中心</span>
            </router-link>
          </nav>
        </div>
        <!-- 右侧搜索 + 用户 -->
        <div class="nav-right">
          <div class="search-box">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索课程..."
              clearable
              @keyup.enter="handleSearch"
            >
              <template #suffix>
                <el-icon class="search-icon" @click="handleSearch"><Search /></el-icon>
              </template>
            </el-input>
          </div>
          <el-dropdown trigger="click">
            <div class="user-area">
              <el-avatar :size="32" :src="userInfo?.avatar" class="user-avatar">
                {{ userInfo?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="user-name">{{ userInfo?.nickname || '用户' }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/s/profile')">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/s/progress')">
                  <el-icon><TrendCharts /></el-icon>学习进度
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const userInfo = computed(() => userStore.userInfo)
const searchKeyword = ref('')

function isActive(path) {
  if (path === '/s') return route.path === '/s'
  return route.path.startsWith(path)
}

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/s/courses', query: { keyword: searchKeyword.value.trim() } })
  }
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.student-layout {
  min-height: 100vh;
  background: #f4f5f7;
}

/* ===== 顶部导航 ===== */
.top-nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px;
  background: #fff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  z-index: 1000;
}
.nav-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}
.nav-left {
  display: flex;
  align-items: center;
  gap: 32px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex-shrink: 0;
}
.logo-svg {
  width: 36px;
  height: 36px;
}
.logo-text {
  font-size: 20px;
  font-weight: 700;
  color: #00AEEC;
  white-space: nowrap;
}

/* 导航菜单 */
.nav-menu {
  display: flex;
  align-items: center;
  gap: 4px;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 14px;
  color: #61666d;
  text-decoration: none;
  transition: all 0.2s;
  white-space: nowrap;
}
.nav-item:hover {
  color: #00AEEC;
  background: rgba(0, 174, 236, 0.06);
}
.nav-item.active {
  color: #00AEEC;
  background: rgba(0, 174, 236, 0.1);
  font-weight: 600;
}

/* 右侧 */
.nav-right {
  display: flex;
  align-items: center;
  gap: 20px;
}
.search-box {
  width: 240px;
}
.search-box :deep(.el-input__wrapper) {
  border-radius: 20px;
  background: #f4f5f7;
  box-shadow: none !important;
}
.search-box :deep(.el-input__wrapper:hover),
.search-box :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  box-shadow: 0 0 0 1px #00AEEC inset !important;
}
.search-icon {
  cursor: pointer;
  color: #00AEEC;
  font-size: 16px;
}
.user-area {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}
.user-area:hover {
  background: #f4f5f7;
}
.user-avatar {
  background: #00AEEC;
  color: #fff;
  font-size: 14px;
}
.user-name {
  font-size: 14px;
  color: #18191c;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ===== 主内容 ===== */
.main-content {
  margin-top: 64px;
  min-height: calc(100vh - 64px);
}
</style>
