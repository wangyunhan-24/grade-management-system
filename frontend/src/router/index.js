import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '首页' } },
      { path: 'basic', name: 'basic', component: () => import('@/views/basic/BasicData.vue'), meta: { title: '基础数据', roles: ['ADMIN'] } },
      { path: 'students', name: 'students', component: () => import('@/views/student/StudentList.vue'), meta: { title: '学生管理', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'teachers', name: 'teachers', component: () => import('@/views/teacher/TeacherList.vue'), meta: { title: '教师管理', roles: ['ADMIN'] } },
      { path: 'courses', name: 'courses', component: () => import('@/views/course/CourseList.vue'), meta: { title: '课程管理', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'offerings', name: 'offerings', component: () => import('@/views/offering/OfferingList.vue'), meta: { title: '开课管理', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'score-entry', name: 'scoreEntry', component: () => import('@/views/score/ScoreEntry.vue'), meta: { title: '成绩录入', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'my-score', name: 'myScore', component: () => import('@/views/score/MyScore.vue'), meta: { title: '我的成绩', roles: ['STUDENT'] } },
      { path: 'stat', name: 'stat', component: () => import('@/views/stat/StatAnalysis.vue'), meta: { title: '统计分析', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'profile', name: 'profile', component: () => import('@/views/Profile.vue'), meta: { title: '个人中心' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：没登录就回登录页，角色不对就回首页
// 真正的登录校验在后端拦截器里，这里只是让页面跳转更顺
router.beforeEach((to) => {
  const logged = !!localStorage.getItem('gm_user')
  if (to.meta.public) {
    return logged ? '/dashboard' : true
  }
  if (!logged) {
    return '/login'
  }
  const user = JSON.parse(localStorage.getItem('gm_user') || '{}')
  if (to.meta.roles && !to.meta.roles.includes(user.role)) {
    return '/dashboard'
  }
  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 大学成绩管理系统` : '大学成绩管理系统'
})

export default router
