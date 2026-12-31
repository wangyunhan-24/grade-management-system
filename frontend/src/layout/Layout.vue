<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '220px'" class="aside">
      <div class="logo">
        <span class="logo-mark">成</span>
        <span v-show="!collapsed" class="logo-text">成绩管理系统</span>
      </div>
      <el-menu
        :default-active="route.path"
        router
        :collapse="collapsed"
        :collapse-transition="false"
        background-color="#1f2a44"
        text-color="#c3cbdc"
        active-text-color="#ffffff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/basic">
          <el-icon><OfficeBuilding /></el-icon>
          <template #title>基础数据</template>
        </el-menu-item>
        <el-menu-item v-if="isAdmin || isTeacher" index="/students">
          <el-icon><User /></el-icon>
          <template #title>学生管理</template>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/teachers">
          <el-icon><Avatar /></el-icon>
          <template #title>教师管理</template>
        </el-menu-item>
        <el-menu-item v-if="isAdmin || isTeacher" index="/courses">
          <el-icon><Notebook /></el-icon>
          <template #title>课程管理</template>
        </el-menu-item>
        <el-menu-item v-if="isAdmin || isTeacher" index="/offerings">
          <el-icon><Calendar /></el-icon>
          <template #title>开课管理</template>
        </el-menu-item>
        <el-menu-item v-if="isAdmin || isTeacher" index="/score-entry">
          <el-icon><EditPen /></el-icon>
          <template #title>成绩录入</template>
        </el-menu-item>
        <el-menu-item v-if="isStudent" index="/my-score">
          <el-icon><Document /></el-icon>
          <template #title>我的成绩</template>
        </el-menu-item>
        <el-menu-item v-if="isAdmin || isTeacher" index="/stat">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>统计分析</template>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><Setting /></el-icon>
          <template #title>个人中心</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="collapsed = !collapsed">
            <component :is="collapsed ? 'Expand' : 'Fold'" />
          </el-icon>
          <span class="page-name">{{ route.meta.title }}</span>
        </div>
        <div class="header-right">
          <el-tag type="info" effect="plain">{{ roleName }}</el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              {{ userStore.user?.realName || userStore.user?.username }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <component :is="Component" />
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)

const isAdmin = computed(() => userStore.role === 'ADMIN')
const isTeacher = computed(() => userStore.role === 'TEACHER')
const isStudent = computed(() => userStore.role === 'STUDENT')
const roleName = computed(() => userStore.roleName)

async function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  await ElMessageBox.confirm('确定要退出登录吗', '提示', { type: 'warning' })
  await userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

.aside {
  background-color: #1f2a44;
  transition: width 0.2s;
  overflow-x: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  color: #fff;
  font-weight: 600;
  white-space: nowrap;
}

.logo-mark {
  display: inline-flex;
  width: 30px;
  height: 30px;
  border-radius: 8px;
  background: #3a7bd5;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.aside :deep(.el-menu) {
  border-right: none;
}

.header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.collapse-btn {
  font-size: 18px;
  cursor: pointer;
  color: #606266;
}

.page-name {
  font-size: 16px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: #303133;
  outline: none;
}

.main {
  padding: 18px;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .aside {
    width: 64px !important;
  }
  .main {
    padding: 10px;
  }
  .page-name {
    font-size: 15px;
  }
}
</style>
