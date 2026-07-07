<template>
  <div class="detail-page">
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
        <span class="back-btn" @click="$router.push('/home')"><i class="el-icon-arrow-left"></i> 返回首页</span>
        <span class="nav-title">图书详情</span>
        <el-dropdown @command="handleCmd" trigger="click" v-if="currentUser">
          <span class="user-chip">
            <el-avatar :size="30" icon="el-icon-user-solid"></el-avatar>
            <span class="user-name">{{ currentUser.username }}</span>
            <i class="el-icon-arrow-down" style="font-size:12px;color:#909399"></i>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="home"><i class="el-icon-s-home"></i> 返回首页</el-dropdown-item>
            <el-dropdown-item command="profile"><i class="el-icon-user"></i> 个人中心</el-dropdown-item>
            <el-dropdown-item command="wantRead"><i class="el-icon-collection"></i> 想读书单</el-dropdown-item>
            <el-dropdown-item command="reading"><i class="el-icon-reading"></i> 在读书单</el-dropdown-item>
            <el-dropdown-item v-if="isAdmin" command="admin" divided><i class="el-icon-setting"></i> 返回管理端</el-dropdown-item>
            <el-dropdown-item command="logout" :divided="!isAdmin"><i class="el-icon-switch-button"></i> 退出</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </header>

    <!-- 加载骨架 -->
    <main class="main-area" v-if="loading">
      <el-row :gutter="24">
        <el-col :span="8">
          <div class="sk-box glass-frame"><div class="sk-cov"></div><div class="sk-line w80"></div><div class="sk-line w50"></div></div>
        </el-col>
        <el-col :span="16">
          <div class="sk-box glass-frame" style="padding:28px">
            <div class="sk-line w60 sk-h2"></div>
            <div class="sk-line w40"></div>
            <div class="sk-line w90"></div>
            <div class="sk-line w70"></div>
            <div class="sk-line w30"></div>
          </div>
        </el-col>
      </el-row>
    </main>

    <main class="main-area" v-else-if="item">
      <el-row :gutter="24">
        <!-- 左侧封面 -->
        <el-col :span="8">
          <div class="cover-card glass-card">
            <img v-if="item.coverUrl" :src="item.coverUrl" class="book-cover-img"
                 @error="imgError = true" v-show="!imgError"
                 :alt="item.title">
            <div v-if="!item.coverUrl || imgError" class="big-cover" :style="{background: coverGrad}">
              <span class="bc-char">{{ item.title.charAt(0) }}</span>
              <span class="bc-cat">{{ item.category }}</span>
            </div>
            <div class="rate-section">
              <p class="rate-label">我的评价</p>
              <el-rate v-model="myScore" @change="handleRate" show-text
                       :texts="['很差','较差','一般','好','非常好']"
                       :colors="['#f56c6c','#f56c6c','#e6a23c','#67c23a','#67c23a']">
              </el-rate>
            </div>
            <!-- 评分分布图 -->
            <div class="dist-section" v-if="item.ratingDistribution">
              <p class="dist-label">评分分布</p>
              <div class="dist-bars">
                <div v-for="(cnt, idx) in item.ratingDistribution" :key="idx" class="dist-row">
                  <span class="dist-star">{{ 5 - idx }}★</span>
                  <div class="dist-bar-bg">
                    <div class="dist-bar-fill" :style="{width: distPercent(idx)}"></div>
                  </div>
                  <span class="dist-count">{{ cnt | formatNum }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-col>

        <!-- 右侧详情 -->
        <el-col :span="16">
          <div class="info-card glass-card">
            <h2>{{ item.title }}</h2>
            <div class="meta-row">
              <el-tag size="medium" effect="plain">{{ item.category || '未分类' }}</el-tag>
              <span class="meta-item" v-if="item.author">作者：{{ item.author }}</span>
              <span v-if="item.languageCode" class="meta-item">
                <span class="lang-badge">{{ item.languageCode | langName }}</span>
              </span>
              <span class="meta-item">
                <i class="el-icon-star-on" style="color:#ff9900"></i>
                {{ (item.avgScore||0).toFixed(1) }} ({{ item.ratingCount | formatNum }}人评分)
              </span>
            </div>

            <!-- 评分与评论统计 -->
            <div class="stats-row" v-if="item.workRatingsCount || item.workTextReviewsCount">
              <span v-if="item.workRatingsCount" class="stat-item">
                <i class="el-icon-data-line"></i> {{ item.workRatingsCount | formatNum }} 总评分
              </span>
              <span v-if="item.workTextReviewsCount" class="stat-item">
                <i class="el-icon-edit-outline"></i> {{ item.workTextReviewsCount | formatNum }} 文字评论
              </span>
              <span v-if="item.booksCount" class="stat-item">
                <i class="el-icon-collection"></i> {{ item.booksCount }} 个版本
              </span>
            </div>

            <!-- 标签 -->
            <div class="tag-row" v-if="item.tags">
              <el-tag v-for="t in tagList" :key="t" size="small" type="info" effect="plain"
                      class="t-tag">{{ t }}</el-tag>
            </div>

            <!-- 描述 -->
            <p class="desc">{{ item.description || '暂无描述信息' }}</p>

            <!-- ISBN -->
            <div class="isbn-row" v-if="item.isbn || item.isbn13">
              <span v-if="item.isbn" class="isbn-item">ISBN: {{ item.isbn }}</span>
              <span v-if="item.isbn13" class="isbn-item">ISBN-13: {{ item.isbn13 }}</span>
            </div>

            <!-- 出版日期 -->
            <div class="publish-info" v-if="item.publishDate">
              <i class="el-icon-date"></i> 首次出版：{{ item.publishDate }}
            </div>

            <!-- 书架操作 -->
            <div class="shelf-actions">
              <el-button :type="shelfStatus==='want_read'?'success':'default'"
                size="small" icon="el-icon-collection"
                @click="toggleShelf('want_read')" :loading="shelfLoading">
                {{ shelfStatus==='want_read' ? '✓ 已想读' : '📖 想读' }}
              </el-button>
              <el-button :type="shelfStatus==='reading'?'warning':'default'"
                size="small" icon="el-icon-reading"
                @click="toggleShelf('reading')" :loading="shelfLoading">
                {{ shelfStatus==='reading' ? '✓ 在读中' : '📘 在读' }}
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 评论 -->
      <div class="review-section">
        <h3>💬 读者评论 ({{ reviewCount }})</h3>
        <!-- 发表评论 -->
        <div class="review-form glass-card">
          <el-input v-model="reviewContent" type="textarea" :rows="3"
            placeholder="写下你的读后感..." class="review-input"></el-input>
          <div class="review-actions">
            <el-rate v-model="reviewRating" :max="5" show-text
              :texts="['很差','较差','一般','好','非常好']"></el-rate>
            <el-checkbox v-model="reviewAnonymous">匿名评论</el-checkbox>
            <el-button type="primary" size="small" @click="submitReview"
              :loading="reviewSubmitting" :disabled="!reviewContent.trim()">
              发表评论
            </el-button>
          </div>
        </div>
        <!-- 评论列表 -->
        <div v-if="reviews.length" class="review-list">
          <div v-for="r in reviews" :key="r.id" class="review-item glass-card">
            <div class="review-hd">
              <span class="review-user">{{ r.isAnonymous ? '匿名用户' : ('用户#' + r.userId) }}</span>
              <span v-if="r.rating" class="review-stars">
                <i v-for="n in 5" :key="n" class="el-icon-star-on"
                  :style="{color: n <= r.rating ? '#ff9900' : '#e0e0e0'}"></i>
              </span>
              <span class="review-time">{{ r.createTime | dateFmt }}</span>
            </div>
            <p class="review-body">{{ r.content }}</p>
          </div>
        </div>
        <el-empty v-else description="暂无评论，来写第一条吧~" :image-size="60"></el-empty>
      </div>

      <!-- 相似推荐 -->
      <div class="similar-section">
        <h3>📎 猜你喜欢</h3>
        <div v-if="similarLoading" class="similar-loading">
          <i class="el-icon-loading" style="font-size:24px;color:#667eea"></i>
          <p>正在为你推荐相似书籍...</p>
        </div>
        <template v-else>
          <el-row :gutter="14" v-if="similarItems.length">
            <el-col :span="4" v-for="s in similarItems" :key="s.id">
              <div class="similar-card glass-card" @click="goDetail(s.id)">
                <img v-if="s.smallImageUrl" :src="s.smallImageUrl" class="s-img"
                     @error="e => e.target.style.display='none'">
                <div v-if="!s.smallImageUrl" class="s-cover" :style="{background: gradFor(s.category)}">
                  <span class="s-char">{{ s.title.charAt(0) }}</span>
                </div>
                <div class="s-body">
                  <div class="s-title" :title="s.title">{{ s.title }}</div>
                  <div class="s-meta">
                    <el-tag size="mini" effect="plain">{{ s.category }}</el-tag>
                    <span class="s-score" v-if="s.avgScore">★{{ s.avgScore.toFixed(1) }}</span>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
          <el-empty v-else description="暂无相似推荐" :image-size="40"></el-empty>
        </template>
      </div>
    </main>
  </div>
</template>

<script>
import { getItemDetail, getSimilarItems, getItemReviews, addItemReview, getShelfStatus, setShelfStatus } from '@/api/item'
import { submitRating, checkRated } from '@/api/recommend'

const GRADS = {
  '奇幻':'linear-gradient(135deg,#667eea,#764ba2)',
  '小说':'linear-gradient(135deg,#f093fb,#f5576c)',
  '经典':'linear-gradient(135deg,#4facfe,#00f2fe)',
  '悬疑':'linear-gradient(135deg,#43e97b,#38f9d7)',
  '爱情':'linear-gradient(135deg,#fa709a,#fee140)',
  '科幻':'linear-gradient(135deg,#a18cd1,#fbc2eb)',
  '历史小说':'linear-gradient(135deg,#f5a623,#f76b1c)',
  '非虚构':'linear-gradient(135deg,#5f27cd,#01a3a4)',
  '青春文学':'linear-gradient(135deg,#667eea,#f093fb)',
  '惊悚':'linear-gradient(135deg,#e74c3c,#c0392b)',
  'default':'linear-gradient(135deg,#667eea,#764ba2)'
}

const LANG_NAMES = {
  'eng': 'English', 'en-US': 'English', 'en-GB': 'English',
  'fre': 'Français', 'spa': 'Español', 'deu': 'Deutsch',
  'ita': 'Italiano', 'jpn': '日本語', 'chi': '中文',
  'rus': 'Русский', 'por': 'Português', 'ara': 'العربية',
  'zho': '中文', 'nl': 'Nederlands', 'mul': 'Multilingual'
}

export default {
  name: 'ItemDetail',
  data() {
    return {
      item: null,
      similarItems: [],
      myScore: 0,
      loading: false,
      imgError: false,
      // 评论
      reviews: [],
      reviewCount: 0,
      reviewContent: '',
      reviewRating: 0,
      reviewAnonymous: false,
      reviewSubmitting: false,
      // 书架
      shelfStatus: null,
      shelfLoading: false,
      similarLoading: false
    }
  },
  computed: {
    currentUser() { return this.$store.state.currentUser },
    isAdmin() { return this.currentUser?.username === 'admin' },
    coverGrad() {
      return GRADS[this.item?.category] || GRADS.default
    },
    tagList() {
      if (!this.item?.tags) return []
      return this.item.tags.split(',').map(t => t.trim()).filter(Boolean).slice(0, 8)
    },
    maxDist() {
      if (!this.item?.ratingDistribution) return 1
      return Math.max(...this.item.ratingDistribution, 1)
    }
  },
  filters: {
    formatNum(v) {
      if (!v) return '0'
      if (v >= 1000000) return (v / 1000000).toFixed(1) + 'M'
      if (v >= 1000) return (v / 1000).toFixed(1) + 'K'
      return v.toString()
    },
    langName(code) {
      if (!code) return ''
      return LANG_NAMES[code] || code
    },
    dateFmt(d) {
      if (!d) return ''
      const dt = new Date(d)
      const pad = n => String(n).padStart(2, '0')
      return `${dt.getFullYear()}-${pad(dt.getMonth()+1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}`
    }
  },
  created() {
    const id = this.$route.params.id
    if (id === '0') {
      this.$router.replace('/home')
      return
    }
    this.loadDetail()
  },
  methods: {
    async loadDetail() {
      this.loading = true
      try {
        const id = this.$route.params.id
        // 先加载详情和评论
        const [detail, reviewsRes] = await Promise.all([
          getItemDetail(id), getItemReviews(id)
        ])
        this.item = detail.data
        if (reviewsRes.data) {
          this.reviews = reviewsRes.data.list || []
          this.reviewCount = reviewsRes.data.count || 0
        }
        const user = this.$store.state.currentUser
        if (user) {
          try {
            const r = await checkRated(user.id, Number(id))
            if (r.data && r.data.score) this.myScore = r.data.score
          } catch(e) {}
          this.loadShelfStatus()
        }
      } catch (e) { this.$message.error('加载失败') }
      finally { this.loading = false }

      // 异步加载相似推荐（不阻塞页面）
      this.loadSimilar()
    },
    async loadSimilar() {
      this.similarLoading = true
      try {
        const id = this.$route.params.id
        const res = await getSimilarItems(id, 6)
        this.similarItems = res.data || []
      } catch(e) {} finally { this.similarLoading = false }
    },
    async submitReview() {
      if (!this.reviewContent.trim()) return
      const user = this.$store.state.currentUser
      if (!user && !this.reviewAnonymous) {
        this.$message.warning('请先登录或选择匿名评论')
        return
      }
      this.reviewSubmitting = true
      try {
        const payload = {
          content: this.reviewContent.trim(),
          isAnonymous: this.reviewAnonymous
        }
        if (this.reviewRating > 0) payload.rating = this.reviewRating
        if (!this.reviewAnonymous && user) payload.userId = user.id
        await addItemReview(this.$route.params.id, payload)
        this.$message.success('评论成功')
        this.reviewContent = ''
        this.reviewRating = 0
        this.reviewAnonymous = false
        // 重新加载评论
        const res = await getItemReviews(this.$route.params.id)
        if (res.data) {
          this.reviews = res.data.list || []
          this.reviewCount = res.data.count || 0
        }
      } catch (e) { this.$message.error('评论失败') }
      finally { this.reviewSubmitting = false }
    },
    async handleRate(score) {
      const user = this.$store.state.currentUser
      if (!user) { this.$message.warning('请先登录'); return }
      try {
        await submitRating(user.id, Number(this.$route.params.id), score)
        this.$message.success(`你打了 ${score} 分`)
        this.loadDetail()
      } catch (e) { this.$message.error('评分失败') }
    },
    distPercent(idx) {
      if (!this.item?.ratingDistribution) return '0%'
      const val = this.item.ratingDistribution[idx] || 0
      return (val / this.maxDist * 100).toFixed(1) + '%'
    },
    goDetail(id) { this.$router.push(`/item/${id}`) },
    gradFor(cat) { return GRADS[cat] || GRADS.default },
    handleCmd(cmd) {
      if (cmd === 'home') this.$router.push('/home')
      else if (cmd === 'profile') this.$router.push('/profile')
      else if (cmd === 'wantRead') this.$router.push('/shelf/want-read')
      else if (cmd === 'reading') this.$router.push('/shelf/reading')
      else if (cmd === 'admin') this.$router.push('/admin/dashboard')
      else if (cmd === 'logout') { this.$store.dispatch('logout'); this.$router.push('/login') }
    },
    async loadShelfStatus() {
      const user = this.$store.state.currentUser
      if (!user) return
      try {
        const res = await getShelfStatus(this.$route.params.id, user.id)
        this.shelfStatus = res.data?.status || null
      } catch(e) {}
    },
    async toggleShelf(status) {
      const user = this.$store.state.currentUser
      if (!user) { this.$message.warning('请先登录'); return }
      this.shelfLoading = true
      try {
        await setShelfStatus(this.$route.params.id, {
          userId: user.id,
          status: status
        })
        // 刷新状态
        const res = await getShelfStatus(this.$route.params.id, user.id)
        this.shelfStatus = res.data?.status || null
      } catch(e) { this.$message.error('操作失败') }
      finally { this.shelfLoading = false }
    }
  }
}
</script>

<style scoped>
/* ===== 页面 ===== */
.detail-page {
  min-height: 100vh;
  position: relative;
  background: #1a1a2e url('~@/assets/bg.jpg') center/cover no-repeat;
  background-attachment: fixed;
}

/* ===== 背景装饰 ===== */
.theme-bg { display: none; }

.nav-glass {
  background: rgba(20,20,45,0.55);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255,255,255,0.06);
  position: sticky;
  top: 0;
  z-index: 10;
}

.nav-inner {
  max-width: 1060px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 56px;
}

.back-btn { cursor: pointer; color: #8892b0; font-size: 14px; transition: color .2s; }
.back-btn:hover { color: #a0a8c0; }
.nav-title { font-size: 17px; font-weight: 700; color: #e0e4f0; }
.user-chip { display:flex; align-items:center; cursor:pointer; gap:6px; user-select:none; }
.user-name { font-size:13px; color:#c0c8dc; max-width:80px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap; }
.main-area { max-width: 1060px; margin: 24px auto; padding: 0 20px 40px; position:relative; z-index:1; }

/* ===== 玻璃框覆盖 ===== */
:deep(.glass-card) {
  background: rgba(0,0,0,0.5) !important;
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1.5px solid rgba(255,255,255,0.15) !important;
}
:deep(.info-card h2) { color: #f0f0f5 !important; }
:deep(.meta-item) { color: #b0b8cc !important; }
:deep(.desc) { color: #c0c8dc !important; }
:deep(.t-tag) { background: rgba(255,255,255,0.1) !important; border-color: rgba(255,255,255,0.15) !important; color: #c0c8dc !important; }
:deep(.dist-label) { color: #b0b8cc !important; }
:deep(.dist-star) { color: #a0a8c0 !important; }
:deep(.dist-count) { color: #8890a8 !important; }
:deep(.rate-label) { color: #b0b8cc !important; }

/* 封面卡 */
.cover-card { padding: 0; overflow: hidden; text-align: center; background: rgba(255,255,255,0.05); backdrop-filter: blur(12px); border: 1px solid rgba(255,255,255,0.06); border-radius: 16px; }

.book-cover-img {
  width: 100%;
  height: 300px;
  object-fit: cover;
  display: block;
}

.big-cover {
  height: 260px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
}

.bc-char {
  font-size: 80px;
  color: #fff;
  font-weight: 700;
  text-shadow: 0 2px 12px rgba(0,0,0,0.15);
}

.bc-cat {
  position: absolute;
  bottom: 10px;
  right: 10px;
  background: rgba(255,255,255,0.22);
  color: #fff;
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 10px;
  backdrop-filter: blur(4px);
}

.rate-section {
  padding: 16px 16px 4px;
}

.rate-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
}

/* 评分分布 */
.dist-section {
  padding: 12px 16px 16px;
  border-top: 1px solid rgba(0,0,0,0.04);
}

.dist-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 10px;
  font-weight: 500;
}

.dist-bars {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.dist-row {
  display: flex;
  align-items: center;
  gap: 6px;
}

.dist-star {
  font-size: 11px;
  color: #909399;
  width: 24px;
  text-align: right;
  flex-shrink: 0;
}

.dist-bar-bg {
  flex: 1;
  height: 8px;
  background: rgba(0,0,0,0.05);
  border-radius: 4px;
  overflow: hidden;
}

.dist-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  border-radius: 4px;
  transition: width 0.6s ease;
  min-width: 2px;
}

.dist-count {
  font-size: 10px;
  color: #c0c4cc;
  width: 32px;
  text-align: left;
  flex-shrink: 0;
}

/* 信息卡 */
.info-card { padding: 28px; }
.info-card h2 { font-size: 24px; font-weight: 700; color: #e0e4f0; margin-bottom: 14px; line-height: 1.3; }
.meta-row { display: flex; align-items: center; gap: 14px; margin-bottom: 14px; flex-wrap: wrap; }
.meta-item { font-size: 13px; color: #8892b0; }
.lang-badge { display: inline-block; padding: 2px 8px; background: rgba(102,126,234,0.12); border-radius: 6px; color: #8892f0; font-size: 12px; font-weight: 500; }
.stats-row { display: flex; gap: 18px; margin-bottom: 14px; flex-wrap: wrap; }
.stat-item { font-size: 12px; color: #8892b0; }
.stat-item i { margin-right: 3px; color: #5a6478; }

.tag-row {
  margin-bottom: 14px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.t-tag {
  border-radius: 8px !important;
}

.desc { color: #a0a8c0; line-height: 1.8; font-size: 14px; margin-bottom: 16px; }
.shelf-actions { display:flex; gap:10px; margin-top:14px; }
.isbn-row { display: flex; gap: 20px; margin-bottom: 8px; }
.isbn-item { font-size: 12px; color: #5a6478; font-family: 'SF Mono', 'Consolas', monospace; }
.publish-info { font-size: 12px; color: #5a6478; display: flex; align-items: center; gap: 4px; }
.similar-section { margin-top: 32px; }
.similar-section h3 { font-size: 18px; font-weight: 700; margin-bottom: 14px; color: #e0e4f0; }
.similar-loading { text-align:center; padding:40px 0; color:#6a7490; }
.similar-loading p { margin-top:8px; font-size:13px; }

.similar-card {
  cursor: pointer; overflow: hidden; border-radius: 12px; transition: all .3s;
  background: rgba(255,255,255,0.05); backdrop-filter: blur(12px);
  border: 1px solid rgba(255,255,255,0.06);
}
.similar-card:hover { transform: translateY(-4px); border-color: rgba(102,126,234,0.3); }

.s-img {
  width: 100%;
  height: 100px;
  object-fit: cover;
  display: block;
}

.s-cover {
  height: 90px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.s-char {
  font-size: 36px;
  color: #fff;
  font-weight: 700;
  text-shadow: 0 1px 6px rgba(0,0,0,0.15);
}

.s-body { padding: 10px 12px; }
.s-title { font-size: 13px; font-weight: 600; color: #c0c8dc; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 6px; }

.s-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 4px;
}

.s-score {
  font-size: 11px;
  color: #ff9900;
  font-weight: 600;
}

/* 评论 */
.review-section { margin-top:32px; }
.review-section h3 { font-size:18px; font-weight:700; margin-bottom:14px; color:#e0e4f0; }
.review-form { padding:16px; margin-bottom:16px; }
.review-input { margin-bottom:12px; }
.review-actions { display:flex; align-items:center; gap:12px; flex-wrap:wrap; }
.review-list { display:flex; flex-direction:column; gap:10px; }
.review-item { padding:14px 18px; background:rgba(255,255,255,0.05); backdrop-filter:blur(12px); border:1px solid rgba(255,255,255,0.06); border-radius:12px; }
.review-hd { display:flex; align-items:center; gap:10px; margin-bottom:6px; flex-wrap:wrap; }
.review-user { font-size:13px; font-weight:600; color:#c0c8dc; }
.review-stars { font-size:12px; }
.review-time { font-size:11px; color:#5a6478; margin-left:auto; }
.review-body { font-size:14px; color:#a0a8c0; line-height:1.7; word-break:break-word; }

/* ===== 骨架屏 ===== */
.sk-box { padding: 0; overflow: hidden; }
.sk-cov { height: 280px; background: linear-gradient(90deg,rgba(255,255,255,0.03) 25%,rgba(255,255,255,0.08) 50%,rgba(255,255,255,0.03) 75%); background-size:200% 100%; animation:shimmer 1.5s infinite; }
.sk-line { height: 14px; background: rgba(255,255,255,0.04); border-radius: 7px; margin-bottom: 12px; }
.sk-h2 { height: 24px; }
.w80{width:80%} .w60{width:60%} .w50{width:50%} .w40{width:40%} .w90{width:90%} .w70{width:70%} .w30{width:30%}
@keyframes shimmer{0%{background-position:-200% 0}100%{background-position:200% 0}}
</style>
