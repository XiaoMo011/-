import Vue from 'vue'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import UserApp from './UserApp.vue'
import userRouter from './router/user-router'
import store from './store'

Vue.use(ElementUI)
Vue.config.productionTip = false

new Vue({
  router: userRouter,
  store,
  render: h => h(UserApp)
}).$mount('#app')
