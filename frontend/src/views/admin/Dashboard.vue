<template>
  <div class="admin-dashboard">
    <el-container>
      <AdminSidebar active="dashboard"/>
      <el-container>
        <el-header class="a-header">📊 管理仪表盘</el-header>
        <el-main class="a-main">
          <!-- 核心统计 -->
          <el-row :gutter="16" v-loading="loading">
            <el-col :span="6"><div class="stat-card glass-card"><span class="sc-icon">👥</span><div><b>{{ d.userCount }}</b><p>用户总数</p></div></div></el-col>
            <el-col :span="6"><div class="stat-card glass-card"><span class="sc-icon">📚</span><div><b>{{ d.itemCount }}</b><p>图书总数</p></div></div></el-col>
            <el-col :span="6"><div class="stat-card glass-card"><span class="sc-icon">⭐</span><div><b>{{ d.ratingCount }}</b><p>评分总数</p></div></div></el-col>
            <el-col :span="6"><div class="stat-card glass-card"><span class="sc-icon">📈</span><div><b>{{ d.avgRating || '4.0' }}</b><p>平均评分</p></div></div></el-col>
          </el-row>

          <!-- 阅读状态 -->
          <el-row :gutter="16" style="margin-top:16px">
            <el-col :span="6"><div class="stat-card glass-card"><span class="sc-icon">📖</span><div><b>{{ readingStatus.想读 || 0 }}</b><p>想读书籍</p></div></div></el-col>
            <el-col :span="6"><div class="stat-card glass-card"><span class="sc-icon">📘</span><div><b>{{ readingStatus.在读 || 0 }}</b><p>在读书籍</p></div></div></el-col>
          </el-row>

          <!-- 图表行 -->
          <el-row :gutter="16" style="margin-top:16px">
            <el-col :span="12">
              <div class="glass-card chart-card">
                <div class="chart-title">📊 各类别图书数量分布</div>
                <div ref="catChart" style="height:280px"></div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="glass-card chart-card">
                <div class="chart-title">📈 用户评分分布</div>
                <div ref="scoreChart" style="height:280px"></div>
              </div>
            </el-col>
          </el-row>

          <!-- 算法概览 -->
          <el-row :gutter="16" style="margin-top:16px">
            <el-col :span="24">
              <div class="glass-card chart-card">
                <div class="chart-title">🧠 推荐算法概览</div>
                <el-row :gutter="20">
                  <el-col :span="6" v-for="a in algos" :key="a.name">
                    <div class="algo-mini">
                      <div class="am-icon">{{ a.icon }}</div>
                      <b>{{ a.name }}</b>
                      <p>{{ a.desc }}</p>
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-col>
          </el-row>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import AdminSidebar from './Sidebar.vue'
import { getDashboard } from '@/api/admin'

export default {
  name: 'AdminDashboard',
  components: { AdminSidebar },
  data() {
    return {
      d: { userCount:0, itemCount:0, ratingCount:0 }, loading: false,
      algos: [
        { icon:'👥', name:'UserCF', desc:'基于用户的协同过滤' },
        { icon:'📦', name:'ItemCF', desc:'基于物品的协同过滤' },
        { icon:'🏷️', name:'Content', desc:'基于内容的推荐' },
        { icon:'🧮', name:'LFM', desc:'隐语义模型(SVD)' }
      ]
    }
  },
  computed: {
    readingStatus() { return this.d.readingStatus || {} }
  },
  mounted() { this.loadAll() },
  methods: {
    async loadAll() {
      this.loading = true
      try {
        const res = await getDashboard()
        this.d = res.data
        this.$nextTick(() => { this.initCatChart(); this.initScoreChart() })
      } catch(e) {} finally { this.loading = false }
    },
    initCatChart() {
      if (!this.$refs.catChart) return
      const chart = echarts.init(this.$refs.catChart)
      this._catChart = chart
      const catData = this.d.categoryDistribution || []
      chart.setOption({
        tooltip: { trigger:'item', formatter:'{b}: {c} 本 ({d}%)' },
        series: [{
          type:'pie',
          radius:['35%','60%'],
          center:['50%','50%'],
          itemStyle: { borderRadius:5, borderColor:'#fff', borderWidth:2 },
          label: { show:true, formatter:'{b} {d}%', fontSize:10, overflow:'truncate', width:60 },
          labelLine: { length:16, length2:12 },
          data: catData.length > 0 ? catData : [{ name:'加载中', value:1, itemStyle:{color:'#eee'} }]
        }]
      })
      window.addEventListener('resize', () => chart.resize())
    },
    initScoreChart() {
      if (!this.$refs.scoreChart) return
      const chart = echarts.init(this.$refs.scoreChart)
      this._scoreChart = chart
      const scoreData = this.d.scoreDistribution || []
      const names = scoreData.map(d => d.name)
      const values = scoreData.map(d => d.value)
      chart.setOption({
        tooltip: { trigger:'axis', formatter:'{b}: {c} 条' },
        grid: { left:'3%', right:'8%', bottom:'3%', containLabel:true },
        xAxis: { type:'category', data: names.length > 0 ? names : ['1分','2分','3分','4分','5分'], axisLabel:{fontSize:11} },
        yAxis: { type:'value', show:false },
        series: [{
          type:'bar',
          data: values.length > 0 ? values : [0,0,0,0,0],
          itemStyle: {
            borderRadius:[6,6,0,0],
            color: new echarts.graphic.LinearGradient(0,0,0,1,[
              {offset:0, color:'#667eea'},{offset:1, color:'#764ba2'}
            ])
          },
          barWidth:'45%'
        }]
      })
      window.addEventListener('resize', () => chart.resize())
    }
  },
  beforeDestroy() {
    if (this._catChart) { this._catChart.dispose(); window.removeEventListener('resize', () => {}) }
    if (this._scoreChart) { this._scoreChart.dispose(); window.removeEventListener('resize', () => {}) }
  }
}
</script>

<style scoped>
.admin-dashboard { min-height:100vh; background:linear-gradient(180deg,#f8f9fc,#f0f2f8 60%,#f8f6fa); }
.a-header { background:rgba(255,255,255,0.68); backdrop-filter:blur(20px); -webkit-backdrop-filter:blur(20px);
  line-height:56px; font-size:17px; font-weight:700; border-bottom:1px solid rgba(0,0,0,0.04); }
.a-main { padding:20px; max-width:1200px; }

.stat-card { display:flex; align-items:center; gap:14px; padding:20px; }
.sc-icon { font-size:32px; }
.stat-card b { font-size:26px; color:#303133; display:block; }
.stat-card p { font-size:12px; color:#909399; margin-top:2px; }

.chart-card { padding:18px; }
.chart-title { font-size:14px; font-weight:600; color:#303133; margin-bottom:10px; }

.algo-mini { text-align:center; padding:12px; }
.am-icon { font-size:32px; margin-bottom:6px; }
.algo-mini b { display:block; font-size:14px; color:#303133; }
.algo-mini p { font-size:11px; color:#909399; margin-top:2px; }
</style>
