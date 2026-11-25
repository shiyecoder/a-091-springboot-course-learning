<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="课程名称">
          <el-input v-model="searchForm.title" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增课程</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="封面" width="100">
          <template #default="{ row }">
            <el-image v-if="row.cover" :src="row.cover" style="width: 60px; height: 40px; border-radius: 4px" fit="cover" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="课程名称" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column prop="teacherName" label="教师" />
        <el-table-column prop="studentCount" label="选课人数" width="90" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="info">草稿</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已发布</el-tag>
            <el-tag v-else type="danger">已下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference><el-button type="danger" link size="small">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-box">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
          :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData" @current-change="loadData" />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑课程' : '新增课程'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="课程名称" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择" style="width: 100%">
            <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="封面">
          <!-- 需求 #1: 图片使用上传组件 -->
          <el-upload action="/api/file/upload?type=image" :show-file-list="false"
            :headers="{ Authorization: 'Bearer ' + token }" :on-success="handleCoverSuccess">
            <el-image v-if="form.cover" :src="form.cover" style="width: 200px; height: 120px; border-radius: 4px" fit="cover" />
            <div v-else class="cover-upload-placeholder">
              <el-icon :size="24"><Plus /></el-icon>
              <span>上传封面</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCourseList, addCourse, updateCourse, deleteCourse, getAllCategories } from '@/api'
import { useUserStore } from '@/store/user'

const token = localStorage.getItem('token')
const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const categoryOptions = ref([])

const searchForm = reactive({ title: '', categoryId: null, status: null })
const form = reactive({ id: null, title: '', categoryId: null, cover: '', description: '', status: 0 })
const rules = {
  title: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getCourseList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.data.list; total.value = res.data.data.total
  } finally { loading.value = false }
}

async function loadCategories() {
  const res = await getAllCategories()
  categoryOptions.value = res.data.data || []
}

function resetSearch() {
  searchForm.title = ''; searchForm.categoryId = null; searchForm.status = null
  pageNum.value = 1; loadData()
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, title: '', categoryId: null, cover: '', description: '', status: 0,
    teacherId: userStore.userInfo?.id })
  dialogVisible.value = true
}
function handleEdit(row) { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }

async function handleSubmit() {
  try { await formRef.value.validate() } catch { return }
  // 如果是新增，设置教师ID
  if (!isEdit.value && !form.teacherId) {
    form.teacherId = userStore.userInfo?.id
  }
  isEdit.value ? await updateCourse(form) : await addCourse(form)
  ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
  dialogVisible.value = false; loadData()
}

async function handleDelete(id) { await deleteCourse(id); ElMessage.success('删除成功'); loadData() }

function handleCoverSuccess(res) {
  if (res.code === 200) form.cover = res.data
}

onMounted(() => { loadData(); loadCategories() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding-bottom: 0; }
.table-header { display: flex; justify-content: space-between; margin-bottom: 12px; }
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
.cover-upload-placeholder {
  width: 200px; height: 120px; border: 1px dashed #d9d9d9; border-radius: 4px;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  color: #999; cursor: pointer;
}
.cover-upload-placeholder:hover { border-color: #2D8CF0; color: #2D8CF0; }
</style>
