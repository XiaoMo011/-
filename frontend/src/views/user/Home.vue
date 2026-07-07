<template>
  <div class="home-page">
    <!-- 主题背景 -->
    <div class="theme-bg">
      <div class="bg-shelf shelf-1"></div>
      <div class="bg-shelf shelf-2"></div>
      <div class="bg-circle c1"></div>
      <div class="bg-circle c2"></div>
    </div>

    <!-- 导航 -->
    <header class="nav-glass">
      <div class="nav-inner">
        <div class="nav-brand" @click="reloadHome">
          <span class="brand-icon">📚</span>
          <span class="brand-text">SmartRec</span>
        </div>
        <div class="nav-search">
          <el-input v-model="keyword" placeholder="搜索书名、作者、标签..."
                    prefix-icon="el-icon-search" size="medium"
                    @keyup.enter.native="handleSearch" clearable
                    class="search-glass">
          </el-input>
        </div>
        <div class="nav-actions">
          <el-dropdown @command="handleCommand" trigger="click">
            <span class="user-chip">
              <el-avatar :size="34" :src="currentUser?.avatarUrl" icon="el-icon-user-solid"></el-avatar>
              <span class="user-name">{{ currentUser?.username }}</span>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile"><i class="el-icon-user"></i> 个人中心</el-dropdown-item>
              <el-dropdown-item command="history"><i class="el-icon-time"></i> 评分记录</el-dropdown-item>
              <el-dropdown-item command="wantRead"><i class="el-icon-collection"></i> 想读书单</el-dropdown-item>
              <el-dropdown-item command="reading"><i class="el-icon-reading"></i> 在读书单</el-dropdown-item>
              <el-dropdown-item v-if="isAdmin" command="admin" divided><i class="el-icon-setting"></i> 返回管理端</el-dropdown-item>
              <el-dropdown-item command="logout" :divided="!isAdmin"><i class="el-icon-switch-button"></i> 退出</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </header>

    <main class="main-area" style="padding-top:24px">
      <!-- 分类筛选 -->
      <div class="filter-row">
        <span class="flabel">分类</span>
        <span v-for="cat in categories" :key="cat"
              :class="['ftag', { active: activeCategory === cat }]"
              @click="filterByCategory(cat)">{{ cat }}</span>
        <span v-if="activeCategory" class="ftag clear" @click="clearFilter">✕ 清除</span>
      </div>

      <!-- 标题行 -->
      <div class="title-row">
        <h2 v-if="activeCategory">{{ activeCategory }}</h2>
        <h2 v-else>🎯 为你推荐</h2>
      </div>

      <!-- 推荐加载中骨架 -->
      <div v-if="recLoading" class="book-grid">
        <div v-for="n in 12" :key="n" class="book-grid-item">
          <div class="sk-card"><div class="sk-cov"></div><div class="sk-l w80"></div><div class="sk-l w50"></div></div>
        </div>
      </div>

      <!-- 推荐图书 -->
      <div class="book-grid" v-if="recBooks.length">
        <div v-for="item in recBooks" :key="'r'+item.id" class="book-card" @click="goDetail(item.id)">
          <div class="card-cover">
            <img v-if="item.coverUrl" :src="item.coverUrl"
                 @error="e => { e.target.style.display='none'; e.target.nextSibling.style.display='flex'; }"
                 :alt="item.title" loading="lazy">
            <div v-if="!item.coverUrl" class="cover-placeholder" :style="{background: gradients[item.category] || gradients.default}">
              <span class="cover-char">{{ item.title.charAt(0) }}</span>
            </div>
          </div>
          <div class="card-body">
            <div class="card-title" :title="item.title">{{ item.title }}</div>
            <div class="card-author">{{ item.author || '佚名' }}</div>
            <div class="card-meta">
              <span class="card-score">★ {{ (item.avgScore||0).toFixed(1) }}</span>
              <span class="card-cat-tag" v-if="isRealCategory(item.category)">{{ item.category }}</span>
            </div>
            <div class="card-reason">{{ isRealReason(item.recommendReason) ? item.recommendReason : '&nbsp;' }}</div>
          </div>
        </div>
      </div>

      <!-- 分隔线 -->
      <div v-if="moreBooks.length" class="section-divider">
        <span>📚 更多图书</span>
      </div>

      <!-- 更多图书 -->
      <div class="book-grid" v-if="moreBooks.length">
        <div v-for="item in moreBooks" :key="'m'+item.id" class="book-card" @click="goDetail(item.id)">
          <div class="card-cover">
            <img v-if="item.coverUrl" :src="item.coverUrl"
                 @error="e => { e.target.style.display='none'; e.target.nextSibling.style.display='flex'; }"
                 :alt="item.title" loading="lazy">
            <div v-if="!item.coverUrl" class="cover-placeholder" :style="{background: gradients[item.category] || gradients.default}">
              <span class="cover-char">{{ item.title.charAt(0) }}</span>
            </div>
          </div>
          <div class="card-body">
            <div class="card-title" :title="item.title">{{ item.title }}</div>
            <div class="card-author">{{ item.author || '佚名' }}</div>
            <div class="card-meta">
              <span class="card-score">★ {{ (item.avgScore||0).toFixed(1) }}</span>
              <span class="card-cat-tag" v-if="isRealCategory(item.category)">{{ item.category }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 加载更多 -->
      <div v-if="hasMore" style="text-align:center;margin-top:24px">
        <el-button type="default" :loading="loadingMore" @click="activeCategory ? loadMoreCategory() : loadMore()" size="medium" class="load-btn">
          {{ loadingMore ? '加载中...' : (activeCategory ? '加载更多「' + activeCategory + '」' : '加载更多图书') }}
          <i v-if="!loadingMore" class="el-icon-arrow-down"></i>
        </el-button>
      </div>

      <!-- 空状态 -->
      <el-empty v-if="!recLoading && recBooks.length===0" description="暂无推荐，先去给几本书打分吧~">
        <el-button type="primary" @click="reloadRecommendations">刷新</el-button>
      </el-empty>
    </main>
  </div>
</template>

<script>
import { getRecommendFeed, getMyRatings } from '@/api/recommend'
import { getHotItems } from '@/api/item'

export default {
  name: 'Home',
  data() {
    return {
      keyword: '', recBooks: [], moreBooks: [], loading: false, loadingMore: false,
      recLoading: false, activeCategory: null, allItems: [], page: 1, hasMore: true,
      categories: ['奇幻','小说','经典','悬疑','爱情','科幻','历史小说','非虚构'],
      gradients: {
        '奇幻':'linear-gradient(135deg,#667eea,#764ba2)',
        '小说':'linear-gradient(135deg,#f093fb,#f5576c)',
        '经典':'linear-gradient(135deg,#4facfe,#00f2fe)',
        '悬疑':'linear-gradient(135deg,#43e97b,#38f9d7)',
        '爱情':'linear-gradient(135deg,#fa709a,#fee140)',
        '科幻':'linear-gradient(135deg,#a18cd1,#fbc2eb)',
        '历史小说':'linear-gradient(135deg,#f5a623,#f76b1c)',
        '非虚构':'linear-gradient(135deg,#5f27cd,#01a3a4)',
        'default':'linear-gradient(135deg,#667eea,#764ba2)'
      }
    }
  },
  computed: {
    currentUser() { return this.$store.state.currentUser },
    isAdmin() { return this.currentUser?.username === 'admin' }
  },
  created() {
    if (!this.currentUser) { this.$router.push('/login'); return }
    this.loadAll()
  },
  methods: {
    async loadAll() {
      this.recLoading = true
      try {
        const [rec, items] = await Promise.all([
          getRecommendFeed(this.currentUser.id, 18),
          getHotItems(2000)
        ])
        this.recBooks = rec.data || []
        const recIds = new Set(this.recBooks.map(b => b.id))
        this.allItems = (items.data || []).filter(i => !recIds.has(i.id))
        this.hasMore = this.allItems.length > 0; this.page = 1
        this.moreBooks = []
      } catch (e) { console.error(e) }
      finally { this.recLoading = false }
    },
    async reloadRecommendations() {
      this.recLoading = true
      try {
        const [rec, items] = await Promise.all([
          getRecommendFeed(this.currentUser.id, 18),
          getHotItems(2000)
        ])
        this.recBooks = rec.data || []
        const recIds = new Set(this.recBooks.map(b => b.id))
        this.allItems = (items.data || []).filter(i => !recIds.has(i.id))
        this.hasMore = this.allItems.length > 0; this.page = 1
        this.moreBooks = []
      } catch (e) {} finally { this.recLoading = false }
    },
    async loadMoreCategory() {
      if (this.loadingMore || !this.hasMore || !this.activeCategory) return
      this.loadingMore = true
      const start = this.recBooks.length
      const pool = this.allItems.filter(i => i.category === this.activeCategory)
      const batch = pool.slice(start, start + 18)
      if (batch.length === 0) { this.hasMore = false; this.loadingMore = false; return }
      await new Promise(r => setTimeout(r, 200))
      this.recBooks.push(...batch)
      if (start + 18 >= pool.length) this.hasMore = false
      this.loadingMore = false
    },
    async loadMore() {
      if (this.loadingMore || !this.hasMore || this.activeCategory) return
      this.loadingMore = true
      const start = (this.page - 1) * 18
      const batch = this.allItems.slice(start, start + 18)
      if (batch.length === 0) { this.hasMore = false; this.loadingMore = false; return }
      await new Promise(r => setTimeout(r, 300))
      this.moreBooks.push(...batch)
      this.page++
      if (start + 18 >= this.allItems.length) this.hasMore = false
      this.loadingMore = false
    },
    filterByCategory(cat) {
      if (this.activeCategory === cat) return
      this.activeCategory = cat
      this.hasMore = false; this.moreBooks = []
      // 从全部已加载的图书中筛选（推荐+热门池）
      const all = [...this.recBooks, ...this.moreBooks, ...this.allItems]
      const seen = new Set()
      this.recBooks = all.filter(i => {
        if (seen.has(i.id)) return false
        seen.add(i.id)
        return i.category === cat
      })
    },
    clearFilter() { this.activeCategory = null; this.reloadRecommendations() },
    goDetail(id) { this.$router.push(`/item/${id}`) },
    reloadHome() { this.activeCategory = null; this.reloadRecommendations() },
    handleSearch() {
      if (!this.keyword.trim()) return
      this.activeCategory = null; this.hasMore = false; this.moreBooks = []
      const kw = this.keyword.toLowerCase()
      this.recBooks = this.allItems.filter(i =>
        i.title.includes(kw) || (i.tags||'').includes(kw) || (i.author||'').includes(kw))
    },
    isRealCategory(cat) {
      if (!cat) return false
      return !['想读','在读','最爱'].includes(cat)
    },
    isRealReason(reason) {
      if (!reason) return false
      return !reason.includes('想读') && !reason.includes('在读') && !reason.includes('最爱')
    },
    handleCommand(cmd) {
      if (cmd === 'profile') this.$router.push('/profile')
      else if (cmd === 'history') this.$router.push('/history')
      else if (cmd === 'wantRead') this.$router.push('/shelf/want-read')
      else if (cmd === 'reading') this.$router.push('/shelf/reading')
      else if (cmd === 'admin') this.$router.push('/admin/dashboard')
      else if (cmd === 'logout') { this.$store.dispatch('logout'); this.$router.push('/login') }
    }
  }
}
</script>

<style scoped>
/* ===== 页面背景 ===== */
.home-page {
  min-height: 100vh;
  position: relative;
  background: #1a1a2e url('~@/assets/bg.jpg') center/cover no-repeat;
  background-attachment: fixed;
}

/* ===== 主题背景装饰（叠加在SVG上方） ===== */
.theme-bg { display: none; }

/* ===== 导航 ===== */
.nav-glass {
  position: sticky; top: 0; z-index: 100;
  background: rgba(0,0,0,0.55);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1.5px solid rgba(255,255,255,0.15);
}
.nav-inner { max-width:1200px; margin:0 auto; display:flex; align-items:center; padding:0 20px; height:60px; }
.nav-brand { display:flex; align-items:center; cursor:pointer; margin-right:24px; user-select:none; }
.brand-icon { font-size:26px; margin-right:6px; }
.brand-text { font-size:20px; font-weight:700; color:#fff; letter-spacing:-0.5px; }
.nav-search { flex:1; max-width:380px; }
.nav-actions { display:flex; align-items:center; margin-left:auto; }
.user-chip { display:flex; align-items:center; cursor:pointer; gap:8px; user-select:none; }
.user-name { font-size:14px; color:#e0e4f0; }
:deep(.search-glass .el-input__inner) {
  background: rgba(0,0,0,0.4); border: 1.5px solid rgba(255,255,255,0.15); color: #f0f0f5;
}

/* ===== 主体 ===== */
.main-area { max-width:1200px; margin:0 auto; padding:0 20px 40px; position:relative; z-index:1; }

/* ===== 分类筛选 ===== */
.filter-row { display:flex; align-items:center; gap:10px; margin-bottom:20px; flex-wrap:wrap; }
.flabel { font-size:13px; color:#b0b8cc; font-weight:500; }
.ftag {
  padding: 6px 15px; border-radius:20px; font-size:13px; cursor:pointer;
  background: rgba(0,0,0,0.3); color:#c0c8dc;
  border:1.5px solid rgba(255,255,255,0.15); transition:all .2s; user-select:none;
}
.ftag:hover { border-color:#667eea; color:#fff; }
.ftag.active { background:#667eea; color:#fff; border-color:#667eea; }
.ftag.clear { color:#e6a23c; border-color:rgba(230,162,60,0.4); }

/* ===== 标题 ===== */
.title-row { display:flex; align-items:center; justify-content:space-between; margin-bottom:18px; }
.title-row h2 { font-size:20px; font-weight:700; color:#f0f0f5; }

/* ===== 图书网格 - CSS Grid ===== */
.book-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}

/* ===== 卡片 ===== */
.book-card {
  display: flex;
  flex-direction: column;
  background: rgba(0,0,0,0.55);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1.5px solid rgba(255,255,255,0.18);
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  transition: all .3s cubic-bezier(.4,0,.2,1);
  height: 100%;
}
.book-card:hover {
  transform: translateY(-6px);
  border-color: rgba(102,126,234,0.6);
  box-shadow: 0 12px 40px rgba(0,0,0,0.5);
}

/* 封面区 */
.card-cover { position: relative; height: 150px; flex-shrink: 0; overflow: hidden; }
.card-cover img { width: 100%; height: 100%; object-fit: cover; display: block; }
.cover-placeholder { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; }
.cover-char { font-size: 44px; color: #fff; font-weight: 700; text-shadow: 0 2px 8px rgba(0,0,0,0.5); }

/* 信息区 */
.card-body { padding: 10px 10px 8px; flex: 1; display: flex; flex-direction: column; }
.card-title { font-size: 13px; font-weight: 600; color: #f0f0f5; line-height: 1.3; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; word-break: break-word; min-height: 34px; }
.card-author { font-size: 11px; color: #b0b8cc; margin: 4px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.card-meta { display: flex; align-items: center; justify-content: space-between; gap: 4px; margin-top: auto; padding-top: 4px; }
.card-score { font-size: 12px; color: #ffb347; font-weight: 600; }
.card-cat-tag { font-size: 10px; color: #c0c8dc; background: rgba(255,255,255,0.12); padding: 2px 7px; border-radius: 6px; max-width: 80px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.card-reason { font-size: 10px; color: #a0b8f0; padding-top: 4px; min-height: 18px; line-height: 1.3; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* ===== 分隔线 ===== */
.section-divider {
  text-align: center; margin: 28px 0 20px; position: relative;
}
.section-divider::before {
  content: ''; position: absolute; left: 0; right: 0; top: 50%;
  border-top: 1.5px solid rgba(255,255,255,0.12);
}
.section-divider span {
  position: relative; background: #1a1a2e; padding: 0 20px;
  font-size: 14px; color: #8892b0; font-weight: 500;
}

/* ===== 加载更多按钮 ===== */
.load-btn {
  background: rgba(0,0,0,0.5); border: 1.5px solid rgba(255,255,255,0.18);
  color: #c0c8dc; padding: 10px 40px; border-radius: 24px;
  transition: all .3s;
}
.load-btn:hover { border-color: #667eea; color: #fff; background: rgba(102,126,234,0.15); }

/* ===== 响应式 ===== */
@media (max-width: 1400px) { .book-grid { grid-template-columns: repeat(5, 1fr); } .card-cover { height: 140px; } }
@media (max-width: 1100px) { .book-grid { grid-template-columns: repeat(4, 1fr); } .card-cover { height: 130px; } }
@media (max-width: 768px)  { .book-grid { grid-template-columns: repeat(3, 1fr); } .card-cover { height: 120px; } }

/* ===== 骨架屏 ===== */
.sk-card { padding:0 6px; }
.sk-cov { height:130px; background:linear-gradient(90deg,rgba(255,255,255,0.05) 25%,rgba(255,255,255,0.1) 50%,rgba(255,255,255,0.05) 75%);
  background-size:200% 100%; animation:shimmer 1.5s infinite; border-radius:10px; }
.sk-l { height:12px; background:rgba(255,255,255,0.05); border-radius:6px; margin-top:8px; }
.w80{width:80%} .w50{width:50%}
@keyframes shimmer{0%{background-position:-200% 0}100%{background-position:200% 0}}
</style>
