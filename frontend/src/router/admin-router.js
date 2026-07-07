import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  {
    path: '/dashboard',
    name: 'AdminDashboard',
    component: () => import('@/views/admin/Dashboard.vue'),
    meta: { title: '管理仪表盘' }
  },
  {
    path: '/users',
    name: 'AdminUsers',
    component: () => import('@/views/admin/UserManage.vue'),
    meta: { title: '用户管理' }
  },
  {
    path: '/items',
    name: 'AdminItems',
    component: () => import('@/views/admin/ItemManage.vue'),
    meta: { title: '物品管理' }
  },
  {
    path: '/algorithm',
    name: 'AdminAlgorithm',
    component: () => import('@/views/admin/Algorithm.vue'),
    meta: { title: '算法管理' }
  },
  // admin login
  {
    path: '/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/AdminLogin.vue'),
    meta: { title: '管理端登录' }
  },
  { path: '/', redirect: '/dashboard' },
  { path: '*', redirect: '/dashboard' }
]

const router = new VueRouter({ mode: 'hash', routes })
export default router
