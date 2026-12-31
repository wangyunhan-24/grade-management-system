import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi } from '@/api'

export const useUserStore = defineStore('user', () => {
  // 登录状态由后端 session 记住，这里只缓存用户信息用于页面显示
  const user = ref(JSON.parse(localStorage.getItem('gm_user') || 'null'))

  const role = computed(() => user.value?.role || '')
  const roleName = computed(() => {
    const map = { ADMIN: '教务管理员', TEACHER: '教师', STUDENT: '学生' }
    return map[role.value] || '访客'
  })

  async function login(form) {
    const data = await loginApi(form)
    user.value = {
      userId: data.userId,
      username: data.username,
      realName: data.realName,
      role: data.role,
      refId: data.refId
    }
    localStorage.setItem('gm_user', JSON.stringify(user.value))
    return data
  }

  async function logout() {
    try {
      await logoutApi()
    } catch (e) {
      // 就算请求失败也要清掉本地缓存
    }
    user.value = null
    localStorage.removeItem('gm_user')
  }

  return { user, role, roleName, login, logout }
})
