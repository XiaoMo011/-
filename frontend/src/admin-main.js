import Vue from 'vue'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import AdminApp from './AdminApp.vue'
import adminRouter from './router/admin-router'
import store from './store'

Vue.use(ElementUI)
Vue.config.productionTip = false

new Vue({
  router: adminRouter,
  store,
  render: h => h(AdminApp)
}).$mount('#admin-app')
