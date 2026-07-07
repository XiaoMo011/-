<template>
  <el-aside width="220px" class="admin-sidebar">
    <div class="sidebar-logo">🛠️ 管理端</div>
    <el-menu :default-active="active" background-color="transparent" text-color="rgba(255,255,255,0.7)" active-text-color="#fff" router>
      <el-menu-item index="/admin/dashboard">
        <i class="el-icon-s-data"></i><span>仪表盘</span>
      </el-menu-item>
      <el-menu-item index="/admin/users">
        <i class="el-icon-user"></i><span>用户管理</span>
      </el-menu-item>
      <el-menu-item index="/admin/items">
        <i class="el-icon-document"></i><span>物品管理</span>
      </el-menu-item>
      <el-menu-item index="/admin/algorithm">
        <i class="el-icon-cpu"></i><span>算法管理</span>
      </el-menu-item>
      <el-menu-item>
        <a href="/#/home" style="color:rgba(255,255,255,0.5);text-decoration:none">
          <i class="el-icon-s-home"></i><span>返回用户端</span>
        </a>
      </el-menu-item>
    </el-menu>
  </el-aside>
</template>

<script>
export default {
  name: 'AdminSidebar',
  props: { active: { type: String, default: 'dashboard' } }
}
</script>

<style scoped>
.admin-sidebar {
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 60%, #0f3460 100%) !important;
  min-height: 100vh;
  position: sticky;
  top: 0;
  align-self: flex-start;
}
.sidebar-logo { color:#fff; text-align:center; padding:22px 0; font-size:16px; font-weight:700;
  border-bottom:1px solid rgba(255,255,255,0.08); letter-spacing:1px; }
.el-menu { border-right:none !important; }
.el-menu-item { font-size:14px; margin:4px 12px; border-radius:10px; transition:all .2s; }
.el-menu-item:hover { background:rgba(255,255,255,0.08) !important; }
.el-menu-item.is-active { background:rgba(102,126,234,0.3) !important; }
</style>
