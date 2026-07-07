<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
export default { name: 'App' }
</script>

<style>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap');

* { margin: 0; padding: 0; box-sizing: border-box; }

body {
  font-family: 'Inter', 'Microsoft YaHei', 'PingFang SC', -apple-system, sans-serif;
  background: #f0f2f5;
  -webkit-font-smoothing: antialiased;
}

#app { min-height: 100vh; }

/* ===== 全局毛玻璃卡片（管理端亮色） ===== */
.glass-card {
  background: rgba(255,255,255,0.72) !important;
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255,255,255,0.5) !important;
  border-radius: 16px !important;
  box-shadow: 0 4px 24px rgba(0,0,0,0.06) !important;
}

.glass-card >>> .el-card__header {
  border-bottom: 1px solid rgba(0,0,0,0.05);
  font-weight: 600;
}

/* 全局圆角输入框 */
.el-input__inner {
  border-radius: 10px !important;
  border: 1.5px solid rgba(0,0,0,0.12) !important;
  transition: all .25s !important;
}
.el-input__inner:focus {
  border-color: #667eea !important;
  box-shadow: 0 0 0 3px rgba(102,126,234,0.12) !important;
}

/* 全局圆角按钮 */
.el-button {
  border-radius: 10px !important;
  font-weight: 500 !important;
  letter-spacing: 0.3px;
  transition: all .25s !important;
}
.el-button--primary {
  background: linear-gradient(135deg, #667eea, #764ba2) !important;
  border: none !important;
}
.el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(102,126,234,0.35) !important;
}

/* 表格 */
.el-table {
  border-radius: 12px !important;
  overflow: hidden;
}

/* 标签 */
.el-tag {
  border-radius: 8px !important;
}

/* 评分星 */
.el-rate__icon {
  margin-right: 2px !important;
}
</style>
