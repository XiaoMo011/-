<template>
  <div class="profile-page">
    <!-- 主题背景 -->
    <div class="theme-bg">
      <div class="bg-shelf shelf-1"></div>
      <div class="bg-shelf shelf-2"></div>
      <div class="bg-shelf shelf-3"></div>
      <div class="bg-circle c1"></div>
      <div class="bg-circle c2"></div>
      <div class="bg-circle c3"></div>
    </div>

    <!-- 导航 -->
    <header class="nav-glass">
      <div class="nav-inner">
        <span class="back-btn" @click="$router.push('/home')"><i class="el-icon-arrow-left"></i> 返回</span>
        <span class="nav-title">个人中心</span>
        <el-dropdown @command="handleCmd" trigger="click" v-if="currentUser">
          <span class="user-chip">
            <el-avatar :size="30" icon="el-icon-user-solid"></el-avatar>
            <span class="user-name">{{ currentUser.username }}</span>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="home"><i class="el-icon-s-home"></i> 返回首页</el-dropdown-item>
            <el-dropdown-item command="wantRead"><i class="el-icon-collection"></i> 想读书单</el-dropdown-item>
            <el-dropdown-item command="reading"><i class="el-icon-reading"></i> 在读书单</el-dropdown-item>
            <el-dropdown-item v-if="isAdmin" command="admin" divided><i class="el-icon-setting"></i> 返回管理端</el-dropdown-item>
            <el-dropdown-item command="logout" :divided="!isAdmin"><i class="el-icon-switch-button"></i> 退出</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </header>

    <main class="main-area" v-loading="loading">
      <el-row :gutter="20">
        <!-- 左侧：头像+信息 -->
        <el-col :span="7">
          <div class="info-card glass-frame">
            <div class="avatar-section" @click="triggerAvatar">
              <el-avatar :size="90" :src="avatarPreview || currentUser?.avatarUrl" icon="el-icon-user-solid"
                         class="profile-avatar"></el-avatar>
              <div class="avatar-hint">点击更换头像</div>
              <input type="file" ref="fileInput" accept="image/*" @change="handleAvatarFile" style="display:none">
            </div>
            <h3>{{ profile?.username }}</h3>
            <p class="email">{{ profile?.email || '未设置邮箱' }}</p>
            <el-divider></el-divider>
            <div class="mini-stats">
              <div class="ms"><b>{{ profile?.profileTags?.length || 0 }}</b><span>兴趣标签</span></div>
              <div class="ms"><b>{{ ratingCount }}</b><span>已评分</span></div>
            </div>
          </div>
        </el-col>

        <!-- 右侧：设置 -->
        <el-col :span="17">
          <div class="glass-frame">
            <el-tabs v-model="activeTab" class="profile-tabs">
              <el-tab-pane label="账户设置" name="info">
                <el-form :model="infoForm" label-width="80px" class="info-form">
                  <el-form-item label="用户名">
                    <el-input v-model="infoForm.username" disabled></el-input>
                  </el-form-item>
                  <el-form-item label="邮箱">
                    <el-input v-model="infoForm.email" placeholder="请输入邮箱地址"></el-input>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="handleSaveInfo" :loading="saving">保存修改</el-button>
                    <el-button @click="resetInfo">重置</el-button>
                  </el-form-item>
                </el-form>
              </el-tab-pane>

              <el-tab-pane label="兴趣画像" name="profile">
                <div v-if="profile?.profileTags?.length" class="tag-cloud">
                  <div v-for="t in profile.profileTags" :key="t.tag" class="tag-bubble"
                       :style="{fontSize: (14 + t.weight*24)+'px', opacity: 0.6 + t.weight*0.4}">
                    <span class="tag-icon">{{ tagIcon(t.tag) }}</span>
                    {{ t.tag }}<span class="tw">{{ (t.weight*100).toFixed(0) }}%</span>
                  </div>
                </div>
                <el-empty v-else description="暂无画像数据，给书籍打分后自动生成~"></el-empty>
              </el-tab-pane>

              <el-tab-pane label="修改密码" name="pwd">
                <el-form :model="pwdForm" :rules="pwdRules" ref="pwdForm" label-width="100px" class="info-form">
                  <el-form-item label="原密码" prop="oldPassword">
                    <el-input v-model="pwdForm.oldPassword" type="password" placeholder="输入原密码"></el-input>
                  </el-form-item>
                  <el-form-item label="新密码" prop="newPassword">
                    <el-input v-model="pwdForm.newPassword" type="password" placeholder="至少6位"></el-input>
                  </el-form-item>
                  <el-form-item label="确认密码" prop="confirmPwd">
                    <el-input v-model="pwdForm.confirmPwd" type="password" placeholder="再次输入"></el-input>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="handleChangePwd" :loading="changingPwd">修改密码</el-button>
                  </el-form-item>
                </el-form>
              </el-tab-pane>
            </el-tabs>
          </div>
        </el-col>
      </el-row>
    </main>
  </div>
</template>

<script>
import { getUserProfile, updateProfile, updatePassword, uploadAvatar } from '@/api/user'
import { getMyRatings } from '@/api/recommend'

const TAG_ICONS = {
  '奇幻':'🐉', '小说':'📖', '经典':'🏛️', '悬疑':'🔍', '科幻':'🚀',
  '爱情':'💕', '历史小说':'📜', '非虚构':'📰', '青春文学':'🌸', '惊悚':'😱',
  '图像小说':'🎨', '恐怖':'👻', '传记':'👤', '历史':'⏳', '科学':'🔬',
  '哲学':'💭', '诗歌':'🎵', '商业':'💼', '心理学':'🧠', '经济':'💰'
}

export default {
  name: 'Profile',
  data() {
    const v = (rule, value, callback) => {
      if (value !== this.pwdForm.newPassword) callback(new Error('两次密码不一致'))
      else callback()
    }
    return {
      profile: null, loading: false, ratingCount: 0, activeTab: 'info',
      infoForm: { username: '', email: '' }, saving: false,
      pwdForm: { oldPassword:'', newPassword:'', confirmPwd:'' }, changingPwd: false,
      avatarPreview: null,
      pwdRules: {
        oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
        newPassword: [{ required: true, min: 6, message: '至少6位', trigger: 'blur' }],
        confirmPwd: [{ required: true, validator: v, trigger: 'blur' }]
      }
    }
  },
  computed: {
    currentUser() { return this.$store.state.currentUser },
    isAdmin() { return this.currentUser?.username === 'admin' }
  },
  created() { this.loadAll() },
  methods: {
    tagIcon(tag) { return TAG_ICONS[tag] || '📚' },
    async loadAll() {
      if (!this.currentUser) { this.$router.push('/login'); return }
      this.loading = true
      try {
        const [p, r] = await Promise.all([getUserProfile(this.currentUser.id), getMyRatings(this.currentUser.id)])
        this.profile = p.data
        this.infoForm = { username: this.currentUser.username, email: p.data?.email || '' }
        this.ratingCount = (r.data || []).length
      } catch (e) { console.error(e) } finally { this.loading = false }
    },
    triggerAvatar() { this.$refs.fileInput.click() },
    handleAvatarFile(e) {
      const file = e.target.files[0]
      if (!file) return
      if (file.size > 500 * 1024) { this.$message.warning('头像图片不超过500KB'); return }
      const reader = new FileReader()
      reader.onload = async (ev) => {
        const base64 = ev.target.result
        this.avatarPreview = base64
        try {
          await uploadAvatar(this.currentUser.id, base64)
          this.$message.success('头像已更新')
        } catch (ex) { this.$message.error('上传失败') }
      }
      reader.readAsDataURL(file)
    },
    handleCmd(cmd) {
      if (cmd === 'home') this.$router.push('/home')
      else if (cmd === 'wantRead') this.$router.push('/shelf/want-read')
      else if (cmd === 'reading') this.$router.push('/shelf/reading')
      else if (cmd === 'admin') this.$router.push('/admin/dashboard')
      else if (cmd === 'logout') { this.$store.dispatch('logout'); this.$router.push('/login') }
    },
    async handleSaveInfo() {
      this.saving = true
      try {
        await updateProfile(this.currentUser.id, { email: this.infoForm.email })
        this.$message.success('信息已更新')
        this.loadAll()
      } catch (e) { this.$message.error('保存失败') } finally { this.saving = false }
    },
    resetInfo() { this.infoForm.email = this.profile?.email || '' },
    async handleChangePwd() {
      try { await this.$refs.pwdForm.validate() } catch (e) { return }
      this.changingPwd = true
      try {
        await updatePassword(this.currentUser.id, {
          oldPassword: this.pwdForm.oldPassword, newPassword: this.pwdForm.newPassword
        })
        this.$message.success('密码修改成功，请重新登录')
        this.pwdForm = { oldPassword:'', newPassword:'', confirmPwd:'' }
        setTimeout(() => { this.$store.dispatch('logout'); this.$router.push('/login') }, 1500)
      } catch (e) { this.$message.error('修改失败') } finally { this.changingPwd = false }
    }
  }
}
</script>

<style scoped>
/* ===== 页面 ===== */
.profile-page {
  min-height: 100vh;
  position: relative;
  background: #1a1a2e url('~@/assets/bg.jpg') center/cover no-repeat;
  background-attachment: fixed;
}

/* ===== 主题背景 ===== */
.theme-bg { display: none; }

/* ===== 导航 ===== */
.nav-glass {
  background: rgba(20,20,45,0.55);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255,255,255,0.06);
  position: relative;
  z-index: 10;
}
.nav-inner {
  max-width: 1000px; margin: 0 auto;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 20px; height: 56px;
}
.back-btn { cursor: pointer; color: #8892b0; font-size: 14px; transition: color .2s; }
.back-btn:hover { color: #a0a8c0; }
.nav-title { font-size: 17px; font-weight: 700; color: #e0e4f0; }
.user-chip { display: flex; align-items: center; cursor: pointer; gap: 6px; user-select: none; }
.user-name { font-size: 13px; color: #c0c8dc; max-width: 80px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* ===== 主体 ===== */
.main-area { max-width: 1000px; margin: 30px auto; padding: 0 20px 40px; position: relative; z-index: 1; }

/* ===== 玻璃框 ===== */
.glass-frame {
  background: rgba(0,0,0,0.5);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1.5px solid rgba(255,255,255,0.18);
  border-radius: 20px;
  padding: 28px 20px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.4);
}

/* ===== 左侧信息卡 ===== */
.info-card { text-align: center; }
.avatar-section { cursor: pointer; position: relative; display: inline-block; }
.profile-avatar { border: 3px solid rgba(102,126,234,0.3); transition: all .3s; }
.profile-avatar:hover { border-color: #667eea; transform: scale(1.05); }
.avatar-hint { font-size: 11px; color: #5a6478; margin-top: 6px; }
.info-card h3 { font-size: 18px; color: #e0e4f0; margin: 8px 0 2px; }
.email { font-size: 12px; color: #6a7490; }
.mini-stats { display: flex; justify-content: center; gap: 36px; }
.ms { display: flex; flex-direction: column; align-items: center; }
.ms b { font-size: 22px; color: #667eea; }
.ms span { font-size: 11px; color: #6a7490; }

/* ===== 深色 tabs ===== */
.profile-tabs { padding: 8px 10px; }
:deep(.profile-tabs .el-tabs__item) { color: #8892b0; font-size: 14px; }
:deep(.profile-tabs .el-tabs__item.is-active) { color: #667eea; }
:deep(.profile-tabs .el-tabs__active-bar) { background: #667eea; }
:deep(.profile-tabs .el-tabs__nav-wrap::after) { background: rgba(255,255,255,0.05); }
.info-form { max-width: 400px; padding-top: 8px; }
:deep(.info-form .el-form-item__label) { color: #8892b0; }
:deep(.info-form .el-input__inner) {
  background: rgba(255,255,255,0.06); border-color: rgba(255,255,255,0.08); color: #e0e4f0;
}

/* ===== 标签云 ===== */
.tag-cloud { display: flex; flex-wrap: wrap; gap: 14px; align-items: center;
  justify-content: center; padding: 24px 0; min-height: 120px; }
.tag-bubble { color: #a0a8f0; font-weight: 700; cursor: default; transition: transform .2s;
  display: flex; align-items: center; gap: 2px; }
.tag-icon { font-size: 0.9em; }
.tag-bubble:hover { transform: scale(1.15); }
.tw { font-size: 10px; color: #6a7490; margin-left: 2px; }
</style>
