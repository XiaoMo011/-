<template>
  <div class="reg-page">
    <div class="bg-shapes">
      <div class="shape shape-1"></div><div class="shape shape-2"></div>
      <div class="shape shape-3"></div><div class="shape shape-4"></div>
    </div>
    <div class="reg-wrapper">
      <div class="reg-card glass-card">
        <div class="card-hd">
          <div class="logo-icon">📝</div>
          <h2>创建账号</h2>
          <p>加入 SmartRec，开始个性化阅读之旅</p>
        </div>
        <el-form :model="form" :rules="rules" ref="regForm" class="reg-form">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" prefix-icon="el-icon-user" size="large"></el-input>
          </el-form-item>
          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="邮箱" prefix-icon="el-icon-message" size="large"></el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码（至少6位）" prefix-icon="el-icon-lock" size="large"></el-input>
          </el-form-item>
          <el-form-item prop="confirmPwd">
            <el-input v-model="form.confirmPwd" type="password" placeholder="确认密码" prefix-icon="el-icon-lock" size="large"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" style="width:100%;height:46px" @click="handleRegister" :loading="loading">
              {{ loading ? '注册中...' : '注 册' }}
            </el-button>
          </el-form-item>
        </el-form>
        <div class="card-ft">
          <router-link to="/login" class="link">已有账号？去登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { register } from '@/api/user'
export default {
  name: 'Register',
  data() {
    const v = (rule, value, callback) => {
      if (value !== this.form.password) callback(new Error('两次密码不一致'))
      else callback()
    }
    return {
      form: { username:'', email:'', password:'', confirmPwd:'' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        email: [{ type:'email', message: '邮箱格式不正确', trigger: 'blur' }],
        password: [{ required: true, min:6, message: '至少6位', trigger: 'blur' }],
        confirmPwd: [{ required: true, validator: v, trigger: 'blur' }]
      },
      loading: false
    }
  },
  methods: {
    async handleRegister() {
      this.$refs.regForm.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          await register(this.form.username, this.form.password, this.form.email)
          this.$message.success('注册成功，请登录')
          this.$router.push('/login')
        } catch (e) {} finally { this.loading = false }
      })
    }
  }
}
</script>

<style scoped>
.reg-page { min-height:100vh; display:flex; align-items:center; justify-content:center;
  background:#1a1a2e url('~@/assets/bg.jpg') center/cover no-repeat; background-attachment:fixed; position:relative; }
.bg-shapes { display:none; }
.reg-wrapper { position:relative; z-index:1; }
.reg-card { width:420px; padding:0; overflow:hidden; border-radius:20px;
  background:rgba(0,0,0,0.55); backdrop-filter:blur(20px); -webkit-backdrop-filter:blur(20px);
  border:1.5px solid rgba(255,255,255,0.18); box-shadow:0 8px 40px rgba(0,0,0,0.5); }
.card-hd { text-align:center; padding:36px 36px 8px; }
.logo-icon { font-size:40px; margin-bottom:6px; }
.card-hd h2 { font-size:22px; font-weight:700; color:#e0e4f0; }
.card-hd p { font-size:12px; color:#8892b0; margin-top:4px; }
.reg-form { padding:24px 36px 8px; }
.card-ft { text-align:center; padding:12px 36px 24px; }
.link { font-size:13px; color:#8892b0; text-decoration:none; }
.link:hover { color:#a0a8f0; }
</style>
