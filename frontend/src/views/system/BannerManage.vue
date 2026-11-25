<template>
  <div class="page-container">
    <div class="page-header">
      <el-button type="primary" @click="openDialog(null)">新增轮播图</el-button>
    </div>
    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="140" />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column label="背景/图片" width="200">
        <template #default="{ row }">
          <div v-if="row.imageUrl" style="height:48px;">
            <el-image :src="row.imageUrl" fit="cover" style="height:48px;border-radius:4px;" />
          </div>
          <div v-else-if="row.bgColor" class="bg-preview" :style="{ background: row.bgColor }"></div>
          <span v-else>--</span>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-button type="primary" link size="small" @click="toggleStatus(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑轮播图' : '新增轮播图'" width="560px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="轮播图标题" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="轮播图描述" />
        </el-form-item>
        <el-form-item label="轮播图片">
          <el-upload action="/api/file/upload?type=image" :show-file-list="false"
            :headers="{ Authorization: 'Bearer ' + token }" :on-success="handleImageSuccess" accept="image/*">
            <el-image v-if="form.imageUrl" :src="form.imageUrl" style="width: 320px; height: 120px; border-radius: 4px" fit="cover" />
            <div v-else class="image-upload-placeholder">
              <el-icon :size="24"><Plus /></el-icon>
              <span>上传轮播图片</span>
            </div>
          </el-upload>
          <el-button v-if="form.imageUrl" type="danger" link size="small" style="margin-top:4px" @click="form.imageUrl = ''">移除图片</el-button>
        </el-form-item>
        <el-form-item label="链接地址">
          <el-input v-model="form.linkUrl" placeholder="可选，点击跳转地址" />
        </el-form-item>
        <el-form-item label="背景色">
          <el-input v-model="form.bgColor" placeholder="CSS渐变，如 linear-gradient(135deg, #00AEEC, #0078D7)" />
          <div v-if="form.bgColor" class="bg-preview mt-8" :style="{ background: form.bgColor }"></div>
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getBannerList, addBanner, updateBanner, deleteBanner } from '@/api'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})
const token = localStorage.getItem('token')

function handleImageSuccess(res) {
  if (res.code === 200) form.value.imageUrl = res.data
}

async function loadData() {
  loading.value = true
  try {
    const res = await getBannerList()
    if (res.data.code === 200) tableData.value = res.data.data || []
  } finally { loading.value = false }
}

function openDialog(row) {
  isEdit.value = !!row
  form.value = row ? { ...row } : { title: '', description: '', imageUrl: '', linkUrl: '', bgColor: '', sortOrder: 0, status: 1 }
  dialogVisible.value = true
}

async function handleSubmit() {
  const fn = isEdit.value ? updateBanner : addBanner
  const res = await fn(form.value)
  if (res.data.code === 200) {
    ElMessage.success(res.data.message)
    dialogVisible.value = false
    loadData()
  } else {
    ElMessage.error(res.data.message)
  }
}

async function toggleStatus(row) {
  const res = await updateBanner({ id: row.id, status: row.status === 1 ? 0 : 1 })
  if (res.data.code === 200) {
    ElMessage.success('操作成功')
    loadData()
  }
}

async function handleDelete(id) {
  const res = await deleteBanner(id)
  if (res.data.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  }
}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 16px; }
.bg-preview { height: 32px; border-radius: 6px; min-width: 100px; }
.mt-8 { margin-top: 8px; }
.image-upload-placeholder {
  width: 320px; height: 120px; border: 1px dashed #d9d9d9; border-radius: 4px;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  color: #999; cursor: pointer;
}
.image-upload-placeholder:hover { border-color: #2D8CF0; color: #2D8CF0; }
</style>
