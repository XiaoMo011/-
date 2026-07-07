import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    // 当前登录用户
    currentUser: JSON.parse(localStorage.getItem('currentUser') || 'null'),
    // 是否管理员
    isAdmin: localStorage.getItem('isAdmin') === 'true'
  },
  mutations: {
    SET_USER(state, user) {
      state.currentUser = user
      if (user) {
        localStorage.setItem('currentUser', JSON.stringify(user))
      } else {
        localStorage.removeItem('currentUser')
      }
    },
    SET_ADMIN(state, isAdmin) {
      state.isAdmin = isAdmin
      localStorage.setItem('isAdmin', isAdmin)
    }
  },
  actions: {
    login({ commit }, user) {
      commit('SET_USER', user)
      commit('SET_ADMIN', user.username === 'admin')
    },
    logout({ commit }) {
      commit('SET_USER', null)
      commit('SET_ADMIN', false)
    }
  }
})
