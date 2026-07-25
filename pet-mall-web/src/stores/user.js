import { defineStore } from 'pinia'
import { apiLogin, apiRegister, apiProfile } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('pet_token') || '',
    user: JSON.parse(localStorage.getItem('pet_user') || 'null'),
    cartCount: 0
  }),
  getters: {
    isLogin: (s) => !!s.token
  },
  actions: {
    async login(data) {
      const res = await apiLogin(data)
      this.token = res.data.token
      this.user = res.data.user
      localStorage.setItem('pet_token', this.token)
      localStorage.setItem('pet_user', JSON.stringify(this.user))
    },
    async register(data) {
      await apiRegister(data)
    },
    async refreshProfile() {
      const res = await apiProfile()
      this.user = res.data
      localStorage.setItem('pet_user', JSON.stringify(this.user))
    },
    logout() {
      this.token = ''
      this.user = null
      this.cartCount = 0
      localStorage.removeItem('pet_token')
      localStorage.removeItem('pet_user')
    }
  }
})
