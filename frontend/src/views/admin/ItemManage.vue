<template>
  <div class="admin-container">
    <el-container>
      <AdminSidebar active="items" />
      <el-container>
        <el-header class="admin-header">
          📦 物品管理
          <el-input v-model="searchKeyword" placeholder="搜索书名、作者..." size="small"
            style="width:200px;margin-left:20px" clearable @input="filterItems"></el-input>
          <el-button type="primary" size="small" style="float:right;margin-top:14px" @click="showAddDialog">添加物品</el-button>
        </el-header>
        <el-main>
          <el-table :data="filteredItems" stripe v-loading="loading">
            <el-table-column prop="id" label="ID" width="60"></el-table-column>
            <el-table-column prop="title" label="名称"></el-table-column>
            <el-table-column prop="category" label="类别" width="100"></el-table-column>
            <el-table-column prop="author" label="作者" width="120"></el-table-column>
            <el-table-column prop="avgScore" label="平均评分" width="80"></el-table-column>
            <el-table-column label="操作" width="150">
              <template slot-scope="scope">
                <el-button size="mini" @click="showEditDialog(scope.row)">编辑</el-button>
                <el-button size="mini" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 添加/编辑对话框 -->
          <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
            <el-form :model="form" label-width="80px">
              <el-form-item label="名称"><el-input v-model="form.title"></el-input></el-form-item>
              <el-form-item label="类别">
                <el-select v-model="form.category" style="width:100%">
                  <el-option v-for="c in categories" :key="c" :label="c" :value="c"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="标签"><el-input v-model="form.tags" placeholder="逗号分隔"></el-input></el-form-item>
              <el-form-item label="作者"><el-input v-model="form.author"></el-input></el-form-item>
              <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2"></el-input-number></el-form-item>
              <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3"></el-input></el-form-item>
            </el-form>
            <span slot="footer">
              <el-button @click="dialogVisible = false">取消</el-button>
              <el-button type="primary" @click="handleSave">保存</el-button>
            </span>
          </el-dialog>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import AdminSidebar from './Sidebar.vue'
import { addItem, updateItem, deleteItem } from '@/api/admin'
import { getHotItems } from '@/api/item'
export default {
  name: 'AdminItems',
  components: { AdminSidebar },
  data() {
    return {
      items: [], loading: false, searchKeyword: '',
      dialogVisible: false, isEdit: false, editId: null,
      form: { title: '', category: '奇幻', tags: '', author: '', price: 0, description: '' },
      categories: ['奇幻','小说','经典','悬疑','爱情','科幻','历史小说','非虚构','青春文学','惊悚']
    }
  },
  computed: {
    dialogTitle() { return this.isEdit ? '编辑物品' : '添加物品' },
    filteredItems() {
      if (!this.searchKeyword) return this.items
      const kw = this.searchKeyword.toLowerCase()
      return this.items.filter(i =>
        (i.title||'').toLowerCase().includes(kw) ||
        (i.author||'').toLowerCase().includes(kw) ||
        (i.category||'').toLowerCase().includes(kw)
      )
    }
  },
  created() { this.loadItems() },
  methods: {
    async loadItems() {
      this.loading = true
      try {
        const res = await getHotItems(500)
        let list = res.data || []
        list.sort((a, b) => a.id - b.id)
        this.items = list
      } catch(e) { console.error(e) } finally { this.loading = false }
    },
    filterItems() { /* computed handles filtering */ },
    showAddDialog() {
      this.isEdit = false; this.editId = null
      this.form = { title: '', category: '计算机', tags: '', author: '', price: 0, description: '' }
      this.dialogVisible = true
    },
    showEditDialog(row) {
      this.isEdit = true; this.editId = row.id
      this.form = { ...row }
      this.dialogVisible = true
    },
    async handleSave() {
      try {
        if (this.isEdit) {
          await updateItem(this.editId, this.form)
          this.$message.success('更新成功')
        } else {
          await addItem(this.form)
          this.$message.success('添加成功')
        }
        this.dialogVisible = false
        this.loadItems()
      } catch(e) { this.$message.error('操作失败') }
    },
    async handleDelete(id) {
      try {
        await this.$confirm('确定删除吗？', '提示', { type: 'warning' })
        await deleteItem(id)
        this.$message.success('删除成功')
        this.loadItems()
      } catch(e) { /* 取消 */ }
    }
  }
}
</script>

<style scoped>
.admin-container { min-height:100vh; }
.admin-header { background:#fff; line-height:60px; font-size:18px; font-weight:bold; box-shadow:0 1px 4px rgba(0,0,0,0.06); }
.el-main { padding:20px; }
</style>
