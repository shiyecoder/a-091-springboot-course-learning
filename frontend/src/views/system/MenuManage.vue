<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd(null)"><el-icon><Plus /></el-icon>新增菜单</el-button>
      </div>
      <!-- 菜单树形表格 -->
      <el-table :data="menuTree" v-loading="loading" row-key="id" :tree-props="{ children: 'children' }" stripe>
        <el-table-column prop="name" label="菜单名称" />
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="icon" label="图标" width="100">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.type === 1">目录</el-tag>
            <el-tag v-else-if="row.type === 2" type="success">菜单</el-tag>
            <el-tag v-else type="info">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="可见" width="70">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'danger'" size="small">
              {{ row.visible === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleAdd(row.id)">添加子菜单</el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="520px" destroy-on-close>
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="上级菜单">
          <el-tree-select v-model="dialogForm.parentId" :data="menuTreeForSelect"
            :props="{ children: 'children', label: 'name', value: 'id' }"
            check-strictly clearable placeholder="顶级菜单" style="width: 100%" />
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="dialogForm.name" />
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="dialogForm.path" placeholder="如: user" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="dialogForm.component" placeholder="如: system/UserManage" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="dialogForm.icon" placeholder="Element Plus图标名" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="dialogForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="dialogForm.type">
            <el-radio :value="1">目录</el-radio>
            <el-radio :value="2">菜单</el-radio>
            <el-radio :value="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否可见">
          <el-radio-group v-model="dialogForm.visible">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getMenuTree, addMenu, updateMenu, deleteMenu } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const menuTree = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref()

// 选择上级菜单的树(添加一个顶级选项)
const menuTreeForSelect = computed(() => {
  return [{ id: 0, name: '顶级菜单', children: menuTree.value }]
})

const dialogForm = reactive({
  id: null, parentId: 0, name: '', path: '', component: '',
  icon: '', sortOrder: 0, type: 2, visible: 1, status: 1
})

const dialogRules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMenuTree()
    menuTree.value = res.data.data || []
  } finally { loading.value = false }
}

function handleAdd(parentId) {
  isEdit.value = false
  Object.assign(dialogForm, {
    id: null, parentId: parentId || 0, name: '', path: '', component: '',
    icon: '', sortOrder: 0, type: 2, visible: 1, status: 1
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(dialogForm, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  try { await dialogFormRef.value.validate() } catch { return }
  submitLoading.value = true
  try {
    isEdit.value ? await updateMenu(dialogForm) : await addMenu(dialogForm)
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } finally { submitLoading.value = false }
}

async function handleDelete(id) {
  await deleteMenu(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => { loadData() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.table-header { display: flex; justify-content: space-between; margin-bottom: 12px; }
</style>
