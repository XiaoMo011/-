import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  // ===== 用户端 =====
  { path: '/login', name: 'Login', component: () => import('@/views/user/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('@/views/user/Register.vue') },
  { path: '/home', name: 'Home', component: () => import('@/views/user/Home.vue') },
  { path: '/item/:id', name: 'ItemDetail', component: () => import('@/views/user/ItemDetail.vue') },
  { path: '/profile', name: 'Profile', component: () => import('@/views/user/Profile.vue') },
  { path: '/history', name: 'History', component: () => import('@/views/user/History.vue') },
  { path: '/shelf/want-read', name: 'WantRead', component: () => import('@/views/user/Shelf.vue') },
  { path: '/shelf/reading', name: 'Reading', component: () => import('@/views/user/Shelf.vue') },

  // ===== 管理端 =====
  { path: '/admin/login', name: 'AdminLogin', component: () => import('@/views/admin/AdminLogin.vue') },
  { path: '/admin/dashboard', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue') },
  { path: '/admin/users', name: 'AdminUsers', component: () => import('@/views/admin/UserManage.vue') },
  { path: '/admin/items', name: 'AdminItems', component: () => import('@/views/admin/ItemManage.vue') },
  { path: '/admin/algorithm', name: 'AdminAlgorithm', component: () => import('@/views/admin/Algorithm.vue') },

  { path: '/', redirect: '/login' },
  { path: '*', redirect: '/login' }
]

const router = new VueRouter({ mode: 'hash', routes })

// 全局路由加载动画
router.beforeEach((to, from, next) => {
  if (to.path === from.path) return next()
  const bar = document.getElementById('route-loading-bar')
  const icon = document.getElementById('route-loading-icon')
  if (bar) { bar.style.width = '0%'; bar.style.opacity = '1' }
  if (icon) { icon.style.opacity = '1' }
  next()
})

router.afterEach(() => {
  const bar = document.getElementById('route-loading-bar')
  const icon = document.getElementById('route-loading-icon')
  if (bar) {
    bar.style.width = '90%'
    setTimeout(() => { bar.style.width = '100%' }, 100)
    setTimeout(() => { bar.style.opacity = '0' }, 400)
  }
  if (icon) {
    setTimeout(() => { icon.style.opacity = '0' }, 300)
  }
})

export default router
