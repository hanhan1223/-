import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/auth/Login.vue')
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/auth/Register.vue')
    },
    {
      path: '/',
      component: () => import('@/layouts/MainLayout.vue'),
      redirect: '/task',
      children: [
        { path: 'task', name: 'Task', component: () => import('@/views/task/index.vue'), meta: { title: '任务管理' } },
        { path: 'class', name: 'Class', component: () => import('@/views/class/index.vue'), meta: { title: '班级管理' } },
        { path: 'group', name: 'Group', component: () => import('@/views/group/index.vue'), meta: { title: '小组管理' } },
        { path: 'assignment', name: 'Assignment', component: () => import('@/views/assignment/index.vue'), meta: { title: '指派管理' } },
        { path: 'notification', name: 'Notification', component: () => import('@/views/notification/index.vue'), meta: { title: '通知管理' } },
        { path: 'file', name: 'File', component: () => import('@/views/file/index.vue'), meta: { title: '文件管理' } },
        { path: 'statistics', name: 'Statistics', component: () => import('@/views/statistics/index.vue'), meta: { title: '数据统计' } },
        { path: 'user', name: 'User', component: () => import('@/views/user/index.vue'), meta: { title: '用户管理' } }
      ]
    }
  ]
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  const whiteList = ['/login', '/register']
  if (!whiteList.includes(to.path) && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
