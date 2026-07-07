<template>
  <div class="history-page">
    <header class="nav-glass">
      <div class="nav-inner">
        <span class="back-btn" @click="$router.push('/home')"><i class="el-icon-arrow-left"></i> 返回首页</span>
        <span class="nav-title">我的评分记录</span>
        <span></span>
      </div>
    </header>
    <main class="main-area" v-loading="loading">
      <div v-if="ratings.length" class="glass-card">
        <el-table :data="ratings" stripe style="width:100%" class="history-table">
          <el-table-column prop="itemId" label="物品ID" width="80"></el-table-column>
          <el-table-column label="我的评分" width="200">
            <template slot-scope="scope">
              <el-rate v-model="scope.row.score" disabled :max="5" text-color="#ff9900"></el-rate>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="评分时间"></el-table-column>
          <el-table-column label="操作" width="120">
            <template slot-scope="scope">
              <el-button type="text" size="mini" @click="goDetail(scope.row.itemId)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <el-empty v-else description="还没有评分记录~去首页给喜欢的书打分吧！">
        <el-button type="primary" @click="$router.push('/home')">去首页</el-button>
      </el-empty>
    </main>
  </div>
</template>

<script>
import { getMyRatings } from '@/api/recommend'
export default {
  name: 'History',
  data() { return { ratings:[], loading:false } },
  created() { this.load() },
  methods: {
    async load() {
      const user = this.$store.state.currentUser
      if (!user) { this.$router.push('/login'); return }
      this.loading = true
      try { const r = await getMyRatings(user.id); this.ratings = r.data || [] }
      catch(e) { console.error(e) } finally { this.loading = false }
    },
    goDetail(id) { this.$router.push(`/item/${id}`) }
  }
}
</script>

<style scoped>
.history-page { min-height:100vh; background:linear-gradient(180deg,#f8f9fc,#f0f2f8 50%,#f8f6fa); }
.nav-glass { background:rgba(255,255,255,0.68); backdrop-filter:blur(20px); -webkit-backdrop-filter:blur(20px);
  border-bottom:1px solid rgba(0,0,0,0.04); }
.nav-inner { max-width:900px; margin:0 auto; display:flex; align-items:center; justify-content:space-between;
  padding:0 20px; height:56px; }
.back-btn { cursor:pointer; color:#667eea; font-size:14px; }
.nav-title { font-size:17px; font-weight:700; color:#303133; }
.main-area { max-width:900px; margin:24px auto; padding:0 20px; }
.history-table { border-radius:12px; overflow:hidden; }
</style>
