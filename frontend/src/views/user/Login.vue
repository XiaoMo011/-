<template>
  <div class="login-page">
    <div class="login-wrapper">
      <div class="login-card">
        <div class="card-header">
          <div class="logo-bubble">
            <span class="logo-text">📚</span>
          </div>
          <h2>SmartRec</h2>
          <p>发现你的下一本好书</p>
        </div>

        <el-form :model="form" :rules="rules" ref="loginForm" class="login-form">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名"
              prefix-icon="el-icon-user" size="large" class="glass-input">
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password"
              placeholder="密码" prefix-icon="el-icon-lock" size="large"
              @keyup.enter.native="handleLogin" class="glass-input">
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" style="width:100%;height:48px;font-size:15px;"
              @click="handleLogin" :loading="loading" class="login-btn">
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="card-footer">
          <router-link to="/register" class="link">还没有账号？去注册</router-link>
          <el-divider direction="vertical"></el-divider>
          <router-link to="/admin/login" class="link admin-link">
            <i class="el-icon-setting"></i> 管理员入口
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/user'
export default {
  name: 'Login',
  data() {
    return {
      form: { username: '', password: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loading: false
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
          this.$message.success('登录成功！')
          if (res.data.username === 'admin') {
            this.$router.push('/admin/dashboard')
          } else {
            this.$router.push('/home')
          }
        } catch (e) { /* handled */ }
        finally { this.loading = false }
      })
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: #1a1a2e url('~@/assets/bg.jpg') center/cover no-repeat;
  background-attachment: fixed;
  position: relative;
}

.login-wrapper { position: relative; z-index: 1; }

.login-card {
  width: 420px;
  padding: 0;
  border-radius: 20px;
  background: rgba(0,0,0,0.55);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1.5px solid rgba(255,255,255,0.18);
  box-shadow: 0 8px 40px rgba(0,0,0,0.5);
  overflow: hidden;
}

.card-header { text-align: center; padding: 40px 40px 8px; }
.logo-bubble {
  width: 72px; height: 72px; margin: 0 auto 12px; border-radius: 50%;
  background: linear-gradient(135deg, rgba(102,126,234,0.2), rgba(118,75,162,0.15));
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4px 16px rgba(102,126,234,0.2), inset 0 1px 0 rgba(255,255,255,0.1);
}
.logo-text { font-size: 34px; }
.card-header h2 {
  font-size: 26px; font-weight: 800;
  background: linear-gradient(135deg, #8892f0, #b088f0);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
  background-clip: text;
}
.card-header p { font-size: 13px; color: #8892b0; margin-top: 4px; }

.login-form { padding: 28px 40px 8px; }

:deep(.glass-input .el-input__inner) {
  background: rgba(255,255,255,0.08) !important;
  border: 1.5px solid rgba(255,255,255,0.15) !important;
  border-radius: 14px !important;
  height: 48px !important;
  font-size: 15px !important;
  color: #f0f0f5 !important;
}
:deep(.glass-input .el-input__inner:focus) {
  background: rgba(255,255,255,0.12) !important;
  border-color: rgba(102,126,234,0.5) !important;
  box-shadow: 0 0 0 4px rgba(102,126,234,0.1) !important;
}
:deep(.glass-input .el-input__prefix) { color: #6a7490; }

.login-btn {
  border-radius: 14px !important;
  background: linear-gradient(135deg, #667eea, #764ba2) !important;
  border: none !important;
  box-shadow: 0 4px 16px rgba(102,126,234,0.3) !important;
  font-weight: 600 !important;
  letter-spacing: 2px !important;
}

.card-footer {
  text-align: center; padding: 12px 40px 28px;
  display: flex; align-items: center; justify-content: center; gap: 10px;
}
.link { font-size: 13px; color: #8892b0; text-decoration: none; transition: color .2s; }
.link:hover { color: #a0a8f0; }
.admin-link { color: #5a6478; font-size: 12px; }
.admin-link:hover { color: #8892f0; }
</style>
