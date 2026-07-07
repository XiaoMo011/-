import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/user/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/user/Home.vue'),
    meta: { title: '智能推荐' }
  },
  {
    path: '/item/:id',
    name: 'ItemDetail',
    component: () => import('@/views/user/ItemDetail.vue'),
    meta: { title: '物品详情' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/user/Profile.vue'),
    meta: { title: '个人中心' }
  },
  {
    path: '/history',
    name: 'History',
    component: () => import('@/views/user/History.vue'),
    meta: { title: '浏览历史' }
  },
  { path: '/', redirect: '/login' },
  { path: '*', redirect: '/login' }
]

const router = new VueRouter({ mode: 'hash', routes })
export default router
