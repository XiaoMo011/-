<template>
  <div class="admin-container">
    <el-container>
      <AdminSidebar active="users" />
      <el-container>
        <el-header class="admin-header">
          👥 用户管理
          <el-input v-model="searchKeyword" placeholder="搜索用户名..." size="small"
            style="width:200px;margin-left:20px" clearable @input="filterUsers"></el-input>
        </el-header>
        <el-main>
          <el-table :data="filteredUsers" stripe v-loading="loading">
            <el-table-column prop="id" label="ID" width="80"></el-table-column>
            <el-table-column prop="username" label="用户名"></el-table-column>
            <el-table-column prop="email" label="邮箱"></el-table-column>
            <el-table-column prop="createTime" label="注册时间"></el-table-column>
            <el-table-column label="操作" width="150">
              <template slot-scope="scope">
                <el-button size="mini" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination style="margin-top:20px;text-align:center"
            :current-page="page" :page-size="size" :total="total"
            layout="prev, pager, next" @current-change="loadUsers">
          </el-pagination>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import AdminSidebar from './Sidebar.vue'
import { getUsers, deleteUser } from '@/api/admin'
export default {
  name: 'AdminUsers',
  components: { AdminSidebar },
  data() {
    return { users: [], page: 1, size: 10, total: 0, loading: false, searchKeyword: '' }
  },
  computed: {
    filteredUsers() {
      if (!this.searchKeyword) return this.users
      const kw = this.searchKeyword.toLowerCase()
      return this.users.filter(u => (u.username||'').toLowerCase().includes(kw))
    }
  },
  created() { this.loadUsers() },
  methods: {
    filterUsers() { /* computed handles */ },
    async loadUsers(p = 1) {
      this.page = p
      this.loading = true
      try {
        const res = await getUsers(p, this.size)
        let list = res.data.records || []
        // 当前登录管理员置顶，其余按ID升序
        const adminUser = this.$store.state.currentUser
        list.sort((a, b) => {
          if (adminUser && a.id === adminUser.id) return -1
          if (adminUser && b.id === adminUser.id) return 1
          return a.id - b.id
        })
        this.users = list
        this.total = res.data.total || 0
      } catch(e) { console.error(e) }
      finally { this.loading = false }
    },
    async handleDelete(id) {
      try {
        await this.$confirm('确定删除该用户吗？', '提示', { type: 'warning' })
        await deleteUser(id)
        this.$message.success('删除成功')
        this.loadUsers(this.page)
      } catch(e) { /* 取消删除 */ }
    }
  }
}
</script>

<style scoped>
.admin-container { min-height:100vh; }
.admin-header { background:#fff; line-height:60px; font-size:18px; font-weight:bold; box-shadow:0 1px 4px rgba(0,0,0,0.06); }
.el-main { padding:20px; }
</style>
