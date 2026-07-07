<template>
  <div class="algo-page">
    <el-container>
      <AdminSidebar active="algorithm"/>
      <el-container>
        <el-header class="a-header">⚙️ 推荐算法管理</el-header>
        <el-main class="a-main">
          <!-- 训练面板 -->
          <div class="glass-card panel">
            <div class="panel-title">🎯 模型训练</div>
            <p class="panel-desc">离线训练运行全部四种算法，使用梯度下降优化LFM，最后进行混合排序和离线评估。</p>
            <el-button type="primary" icon="el-icon-cpu" @click="handleTrain" :loading="training" size="medium">
              {{ training ? '训练中...' : '开始训练所有模型' }}
            </el-button>
            <div v-if="trainResult" style="margin-top:12px">
              <el-alert :type="trainResult.success ? 'success' : 'error'"
                        :title="trainResult.success ? '训练完成！' : '训练失败'"
                        :description="trainResult.success ? `${trainResult.userCount}用户 · ${trainResult.ratingCount}评分 · 耗时${trainResult.costMs}ms` : trainResult.error"
                        show-icon :closable="false"></el-alert>
            </div>
          </div>

          <!-- 评估指标 -->
          <div class="glass-card panel" style="margin-top:16px">
            <div class="panel-title">📈 离线评估指标
              <el-button size="mini" style="float:right" @click="loadEvaluation" :loading="evalLoading">刷新</el-button>
            </div>
            <el-row :gutter="12" v-if="evaluation.modelsReady">
              <el-col :span="4" v-for="m in metrics" :key="m.key">
                <div class="met-box" :style="{borderTopColor: m.color}">
                  <div class="met-val" :style="{color: m.color}">{{ fmtMetric(evaluation[m.key]) }}</div>
                  <div class="met-label">{{ m.label }}</div>
                  <div class="met-desc">{{ m.desc }}</div>
                </div>
              </el-col>
            </el-row>

            <p v-if="evaluation.modelsReady" class="eval-note">
              💡 数值越高越好。命中率和找回率受用户评分数量影响，评分越多越准确。
            </p>
            <el-empty v-else description="尚未训练，请先点击上方按钮训练模型"></el-empty>

            <!-- 算法对比雷达图 -->
            <div v-if="evaluation.modelsReady" style="margin-top:20px">
              <div class="chart-subtitle">🔍 评估维度雷达图</div>
              <div ref="radarChart" style="height:300px"></div>
            </div>
          </div>

          <!-- 权重配置 -->
          <div class="glass-card panel" style="margin-top:16px">
            <div class="panel-title">🔧 混合排序权重
              <el-button size="mini" type="primary" style="float:right" @click="handleSaveConfig">保存</el-button>
            </div>
            <el-row :gutter="16">
              <el-col :span="6" v-for="w in weights" :key="w.key">
                <div class="weight-item">
                  <div class="wl">{{ w.label }} <span class="wl-desc">{{ w.desc }}</span></div>
                  <el-slider v-model="config.weights[w.key]" :min="0" :max="1" :step="0.05" show-input
                             :input-size="'small'"></el-slider>
                </div>
              </el-col>
            </el-row>
            <div style="text-align:center;color:#909399;font-size:13px">
              总权重: {{ totalWeight.toFixed(2) }}
              <span v-if="Math.abs(totalWeight - 1) > 0.01" style="color:#f56c6c">（建议和为1.0）</span>
            </div>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import AdminSidebar from './Sidebar.vue'
import { trainModel, getEvaluation, getAlgoConfig, updateAlgoConfig } from '@/api/admin'

export default {
  name: 'AdminAlgorithm',
  components: { AdminSidebar },
  data() {
    return {
      training: false, trainResult: null,
      evalLoading: false, evaluation: { modelsReady: false },
      config: { weights: { usercf:0.25, itemcf:0.30, content:0.20, lfm:0.25 } },
      weights: [
        { key:'usercf', label:'UserCF', desc:'和你口味相似的人也喜欢这个' },
        { key:'itemcf', label:'ItemCF', desc:'喜欢这个的人也喜欢那个' },
        { key:'content', label:'Content', desc:'根据你以前喜欢的类型推荐相似的' },
        { key:'lfm', label:'LFM', desc:'用数学方法发现你隐藏的口味偏好' },
      ],
      metrics: [
        { key:'precision@5', label:'命中率', desc:'推荐的5本里有几本被喜欢', color:'#667eea' },
        { key:'recall@5', label:'找回率', desc:'用户喜欢的书推荐出了多少', color:'#764ba2' },
        { key:'precision@10', label:'命中率', desc:'推荐的10本里有几本被喜欢', color:'#4facfe' },
        { key:'recall@10', label:'找回率', desc:'用户喜欢的书推荐出了多少', color:'#43e97b' },
        { key:'coverage', label:'覆盖面', desc:'是不是总推那几本热门的', color:'#e6a23c' },
        { key:'diversity', label:'丰富度', desc:'推荐结果是不是五花八门', color:'#f56c6c' },
      ]
    }
  },
  computed: {
    totalWeight() {
      const w = this.config.weights
      return (w.usercf||0) + (w.itemcf||0) + (w.content||0) + (w.lfm||0)
    }
  },
  created() { this.loadEvaluation(); this.loadConfig() },
  methods: {
    async handleTrain() {
      this.training = true; this.trainResult = null
      try {
        const res = await trainModel()
        this.trainResult = res.data
        if (res.data.success) { this.$message.success('训练完成！'); this.loadEvaluation() }
      } catch(e) { this.$message.error('训练失败') }
      finally { this.training = false }
    },
    async loadEvaluation() {
      this.evalLoading = true
      try {
        const res = await getEvaluation()
        this.evaluation = res.data
        this.$nextTick(() => this.initRadar())
      } catch(e) {} finally { this.evalLoading = false }
    },
    async loadConfig() {
      try { const r = await getAlgoConfig(); if (r.data?.weights) this.config = r.data }
      catch(e) {}
    },
    async handleSaveConfig() {
      try {
        await updateAlgoConfig({
          weightUserCF: this.config.weights.usercf,
          weightItemCF: this.config.weights.itemcf,
          weightContent: this.config.weights.content,
          weightLFM: this.config.weights.lfm
        })
        this.$message.success('配置已保存，重新训练后生效')
      } catch(e) { this.$message.error('保存失败') }
    },
    fmtMetric(val) {
      if (val === undefined || val === null || isNaN(val)) return '--'
      return (val * 100).toFixed(1) + '%'
    },
    initRadar() {
      if (!this.$refs.radarChart) return
      const chart = echarts.init(this.$refs.radarChart)
      const e = this.evaluation
      const vals = [
        e['precision@5']||0, e['recall@5']||0,
        e['precision@10']||0, e['recall@10']||0,
        e.coverage||0, e.diversity||0
      ]
      chart.setOption({
        tooltip: { trigger:'item' },
        legend: { bottom:0, data:['当前模型'], textStyle:{fontSize:11} },
        radar: {
          center:['50%','52%'],
          radius:'55%',
          name: { textStyle: { fontSize:10, color:'#606266' } },
          indicator: [
            { name:'推5本命中', max: Math.max(0.3, vals[0] * 1.5) },
            { name:'喜欢被找到', max: Math.max(0.5, vals[1] * 1.5) },
            { name:'推10本命中', max: Math.max(0.3, vals[2] * 1.5) },
            { name:'喜欢被找到', max: Math.max(0.5, vals[3] * 1.5) },
            { name:'覆盖面', max: Math.max(0.5, vals[4] * 1.5) },
            { name:'丰富度', max: Math.max(0.5, vals[5] * 1.5) }
          ]
        },
        series: [{
          type:'radar',
          data: [{
            value: vals,
            name:'当前模型',
            areaStyle: { color:'rgba(102,126,234,0.15)' },
            lineStyle: { color:'#667eea', width:2 },
            itemStyle: { color:'#667eea' }
          }]
        }]
      })
    }
  }
}
</script>

<style scoped>
.algo-page { min-height:100vh; background:linear-gradient(180deg,#f8f9fc,#f0f2f8 60%,#f8f6fa); }
.a-header { background:rgba(255,255,255,0.68); backdrop-filter:blur(20px); -webkit-backdrop-filter:blur(20px);
  line-height:56px; font-size:17px; font-weight:700; border-bottom:1px solid rgba(0,0,0,0.04); }
.a-main { padding:20px; max-width:1100px; }

.panel { padding:20px; }
.panel-title { font-size:15px; font-weight:600; color:#303133; margin-bottom:10px; }
.panel-desc { font-size:12px; color:#909399; margin-bottom:12px; }

.met-box { text-align:center; padding:14px 6px; border-top:3px solid; border-radius:10px; background:rgba(255,255,255,0.5); }
.met-val { font-size:22px; font-weight:700; }
.met-label { font-size:12px; color:#606266; margin-top:4px; font-weight:600; }
.met-desc { font-size:10px; color:#c0c4cc; margin-top:2px; }
.eval-note { text-align:center; color:#909399; font-size:11px; margin-top:10px; }

.chart-subtitle { font-size:13px; font-weight:600; color:#303133; margin-bottom:8px; }

.weight-item { text-align:center; padding:0 8px; }
.wl { font-size:13px; color:#303133; margin-bottom:2px; font-weight:600; }
.wl-desc { font-weight:400; font-size:11px; color:#909399; display:block; margin-top:2px; }
</style>
