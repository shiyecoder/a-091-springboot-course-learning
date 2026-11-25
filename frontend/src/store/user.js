import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'

/**
 * 用户状态管理
 * 存储登录用户信息、菜单列表、Token
 */
export const useUserStore = defineStore('user', () => {
  // 用户信息
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  // 动态菜单列表
  const menuList = ref([])
  // 侧边栏是否折叠
  const isCollapse = ref(false)

  /** 设置用户信息 */
  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  /** 获取用户导航菜单 */
  async function fetchMenuList() {
    try {
      const res = await request.get('/api/menu/nav')
      menuList.value = res.data.data || []
    } catch (e) {
      menuList.value = []
    }
  }

  /** 刷新用户信息（头像同步） */
  async function refreshUserInfo() {
    try {
      const res = await request.get('/api/user/info')
      setUserInfo(res.data.data)
    } catch (e) {
      // ignore
    }
  }

  /** 退出登录 */
  function logout() {
    userInfo.value = null
    menuList.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  /** 切换侧边栏折叠 */
  function toggleCollapse() {
    isCollapse.value = !isCollapse.value
  }

  return {
    userInfo, menuList, isCollapse,
    setUserInfo, fetchMenuList, refreshUserInfo, logout, toggleCollapse
  }
})
