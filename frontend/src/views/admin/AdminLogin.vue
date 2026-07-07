<template>
  <div class="admin-login-page">
    <div class="login-wrapper">
      <div class="login-card">
        <div class="card-hd">
          <div class="logo-bubble">
            <span class="logo-text">🛠️</span>
          </div>
          <h2>推荐系统管理端</h2>
          <p>仅限管理员账号登录</p>
        </div>
        <el-form :model="form" :rules="rules" ref="loginForm" class="login-form">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="管理员账号"
              prefix-icon="el-icon-user" size="large" class="glass-input">
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password"
              placeholder="管理员密码" prefix-icon="el-icon-lock" size="large"
              @keyup.enter.native="handleLogin" class="glass-input">
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" style="width:100%;height:48px;font-size:15px;"
              @click="handleLogin" :loading="loading" class="login-btn">
              {{ loading ? '验证中...' : '登录管理端' }}
            </el-button>
          </el-form-item>
        </el-form>
        <div class="card-ft">
          <a href="/#/login" class="link">← 返回用户端</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/user'
export default {
  name: 'AdminLogin',
  data() {
    return {
      form: { username: 'admin', password: '' },
      rules: {
        username: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loading: false
    }
  },
  created() {
    if (this.$store.state.currentUser && this.$store.state.isAdmin) {
      this.$router.push('/admin/dashboard')
    }
  },
  methods: {
    async handleLogin() {
      this.$refs.loginForm.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const res = await login(this.form.username, this.form.password)
          this.$store.dispatch('login', res.data)
          if (res.data.username !== 'admin') {
            this.$message.error('非管理员账号')
            this.$store.dispatch('logout')
            return
          }
          this.$message.success('管理员登录成功')
          this.$router.push('/admin/dashboard')
        } catch (e) {} finally { this.loading = false }
      })
    }
  }
}
</script>

<style scoped>
.admin-login-page {
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
  background: #0f0f1e url('~@/assets/bg.jpg') center/cover no-repeat;
  background-attachment: fixed;
  position: relative;
}
.login-wrapper { position: relative; z-index: 1; }
.login-card {
  width: 420px; padding: 0; border-radius: 20px;
  background: rgba(0,0,0,0.6);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1.5px solid rgba(255,255,255,0.15);
  box-shadow: 0 8px 40px rgba(0,0,0,0.5);
  overflow: hidden;
}
.card-hd { text-align: center; padding: 40px 40px 8px; }
.logo-bubble {
  width: 68px; height: 68px; margin: 0 auto 12px; border-radius: 50%;
  background: linear-gradient(135deg, rgba(102,126,234,0.2), rgba(118,75,162,0.15));
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4px 16px rgba(102,126,234,0.2), inset 0 1px 0 rgba(255,255,255,0.1);
}
.logo-text { font-size: 30px; }
.card-hd h2 { font-size: 22px; font-weight: 700; color: #e0e4f0; }
.card-hd p { font-size: 13px; color: #6a7490; margin-top: 4px; }

.login-form { padding: 28px 40px 8px; }
:deep(.glass-input .el-input__inner) {
  background: rgba(255,255,255,0.06) !important;
  border: 1.5px solid rgba(255,255,255,0.12) !important;
  border-radius: 14px !important;
  height: 48px !important;
  font-size: 15px !important;
  color: #e0e4f0 !important;
}
:deep(.glass-input .el-input__inner:focus) {
  background: rgba(255,255,255,0.1) !important;
  border-color: rgba(102,126,234,0.5) !important;
  box-shadow: 0 0 0 4px rgba(102,126,234,0.1) !important;
}
:deep(.glass-input .el-input__prefix) { color: #5a6478; }
.login-btn {
  border-radius: 14px !important;
  background: linear-gradient(135deg, #667eea, #764ba2) !important;
  border: none !important;
  box-shadow: 0 4px 16px rgba(102,126,234,0.3) !important;
  font-weight: 600 !important;
  letter-spacing: 2px !important;
}
.card-ft { text-align: center; padding: 12px 40px 28px; }
.link { font-size: 13px; color: #5a6478; text-decoration: none; transition: color .2s; }
.link:hover { color: #8892f0; }
</style>
