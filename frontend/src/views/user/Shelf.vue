<template>
  <div class="shelf-page">
    <header class="nav-glass">
      <div class="nav-inner">
        <span class="back-btn" @click="$router.push('/home')"><i class="el-icon-arrow-left"></i> 返回首页</span>
        <span class="nav-title">{{ statusLabel }}</span>
        <el-dropdown @command="handleCmd" trigger="click" v-if="currentUser">
          <span class="user-chip">
            <el-avatar :size="28" icon="el-icon-user-solid"></el-avatar>
            <span class="user-name">{{ currentUser.username }}</span>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="home"><i class="el-icon-s-home"></i> 返回首页</el-dropdown-item>
            <el-dropdown-item command="profile"><i class="el-icon-user"></i> 个人中心</el-dropdown-item>
            <el-dropdown-item v-if="isAdmin" command="admin" divided><i class="el-icon-setting"></i> 返回管理端</el-dropdown-item>
            <el-dropdown-item command="logout"><i class="el-icon-switch-button"></i> 退出</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </header>

    <main class="main-area" v-loading="loading">
      <div v-if="books.length" class="book-grid">
        <div v-for="item in books" :key="item.id" class="book-card" @click="$router.push(`/item/${item.id}`)">
          <div class="card-cover">
            <img v-if="item.coverUrl" :src="item.coverUrl"
                 @error="e => { e.target.style.display='none'; e.target.nextSibling.style.display='flex'; }"
                 :alt="item.title" loading="lazy">
            <div v-if="!item.coverUrl" class="cover-placeholder" :style="{background: gradFor(item.category)}">
              <span class="cover-char">{{ item.title.charAt(0) }}</span>
            </div>
          </div>
          <div class="card-body">
            <div class="card-title" :title="item.title">{{ item.title }}</div>
            <div class="card-author">{{ item.author || '佚名' }}</div>
            <div class="card-meta">
              <span class="card-score">★ {{ (item.avgScore||0).toFixed(1) }}</span>
              <span class="card-cat">{{ item.category }}</span>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无书籍" :image-size="60"></el-empty>
    </main>
  </div>
</template>

<script>
import { getShelfList } from '@/api/item'

const GRADS = {
  '奇幻':'linear-gradient(135deg,#667eea,#764ba2)',
  '小说':'linear-gradient(135deg,#f093fb,#f5576c)',
  '经典':'linear-gradient(135deg,#4facfe,#00f2fe)',
  '悬疑':'linear-gradient(135deg,#43e97b,#38f9d7)',
  '爱情':'linear-gradient(135deg,#fa709a,#fee140)',
  '科幻':'linear-gradient(135deg,#a18cd1,#fbc2eb)',
  'default':'linear-gradient(135deg,#667eea,#764ba2)'
}

export default {
  name: 'Shelf',
  data() {
    return {
      status: this.$route.path.includes('want-read') ? 'want_read' : 'reading',
      books: [],
      loading: false
    }
  },
  computed: {
    statusLabel() { return this.status === 'want_read' ? '📖 想读书单' : '📘 在读书单' },
    currentUser() { return this.$store.state.currentUser },
    isAdmin() { return this.currentUser?.username === 'admin' }
  },
  created() {
    if (!this.currentUser) { this.$router.push('/login'); return }
    this.loadBooks()
  },
  methods: {
    async loadBooks() {
      this.loading = true
      try {
        const res = await getShelfList(this.currentUser.id, this.status)
        this.books = res.data || []
      } catch(e) {} finally { this.loading = false }
    },
    gradFor(cat) { return GRADS[cat] || GRADS.default },
    handleCmd(cmd) {
      if (cmd === 'home') this.$router.push('/home')
      else if (cmd === 'profile') this.$router.push('/profile')
      else if (cmd === 'admin') this.$router.push('/admin/dashboard')
      else if (cmd === 'logout') { this.$store.dispatch('logout'); this.$router.push('/login') }
    }
  }
}
</script>

<style scoped>
.shelf-page { min-height:100vh; background:#1a1a2e url('~@/assets/bg.jpg') center/cover no-repeat; background-attachment:fixed; }
.nav-glass { background:rgba(0,0,0,0.55); backdrop-filter:blur(20px); -webkit-backdrop-filter:blur(20px);
  border-bottom:1.5px solid rgba(255,255,255,0.15); position:sticky; top:0; z-index:10; }
.nav-inner { max-width:1200px; margin:0 auto; display:flex; align-items:center; justify-content:space-between;
  padding:0 20px; height:56px; }
.back-btn { cursor:pointer; color:#b0b8cc; font-size:14px; }
.back-btn:hover { color:#fff; }
.nav-title { font-size:18px; font-weight:700; color:#f0f0f5; }
.user-chip { display:flex; align-items:center; cursor:pointer; gap:6px; user-select:none; }
.user-name { font-size:13px; color:#e0e4f0; }

.main-area { max-width:1200px; margin:24px auto; padding:0 20px 40px; }
.book-grid { display:grid; grid-template-columns:repeat(6, 1fr); gap:16px; }

.book-card {
  display:flex; flex-direction:column;
  background:rgba(0,0,0,0.55); backdrop-filter:blur(16px);
  border:1.5px solid rgba(255,255,255,0.18); border-radius:14px;
  overflow:hidden; cursor:pointer; transition:all .3s; height:100%;
}
.book-card:hover { transform:translateY(-6px); border-color:rgba(102,126,234,0.6); box-shadow:0 12px 40px rgba(0,0,0,0.5); }

.card-cover { position:relative; height:150px; flex-shrink:0; overflow:hidden; }
.card-cover img { width:100%; height:100%; object-fit:cover; display:block; }
.cover-placeholder { width:100%; height:100%; display:flex; align-items:center; justify-content:center; }
.cover-char { font-size:44px; color:#fff; font-weight:700; text-shadow:0 2px 8px rgba(0,0,0,0.5); }

.card-body { padding:10px; flex:1; display:flex; flex-direction:column; }
.card-title { font-size:13px; font-weight:600; color:#f0f0f5; display:-webkit-box; -webkit-line-clamp:2;
  -webkit-box-orient:vertical; overflow:hidden; word-break:break-word; min-height:34px; }
.card-author { font-size:11px; color:#b0b8cc; margin:4px 0; overflow:hidden; text-overflow:ellipsis; white-space:nowrap; }
.card-meta { display:flex; align-items:center; justify-content:space-between; margin-top:auto; padding-top:4px; }
.card-score { font-size:12px; color:#ffb347; font-weight:600; }
.card-cat { font-size:10px; color:#c0c8dc; background:rgba(255,255,255,0.12); padding:2px 7px; border-radius:6px; }

@media (max-width:1400px) { .book-grid { grid-template-columns:repeat(5, 1fr); } }
@media (max-width:1100px) { .book-grid { grid-template-columns:repeat(4, 1fr); } }
@media (max-width:768px)  { .book-grid { grid-template-columns:repeat(3, 1fr); } }
</style>
