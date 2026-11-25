<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="所属章节">
          <el-select v-model="searchForm.chapterId" placeholder="全部" clearable filterable style="width: 200px">
            <el-option v-for="c in chapterOptions" :key="c.id" :label="c.title" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="视频名称">
          <el-input v-model="searchForm.title" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="searchForm.chapterId = null; searchForm.title = ''; loadData()">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card shadow="never">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增视频</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="视频名称" show-overflow-tooltip />
        <el-table-column prop="chapterTitle" label="所属章节" show-overflow-tooltip />
        <el-table-column prop="courseTitle" label="所属课程" show-overflow-tooltip />
        <el-table-column label="时长" width="80">
          <template #default="{ row }">{{ formatDur(row.duration) }}</template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑视频' : '新增视频'" width="540px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="所属章节" prop="chapterId">
          <el-select v-model="form.chapterId" placeholder="请选择" filterable style="width: 100%">
            <el-option v-for="c in chapterOptions" :key="c.id" :label="c.title" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="视频名称" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="视频文件" prop="url">
          <el-upload
            ref="uploadRef"
            :action="'/api/file/upload?type=video' + (form.url ? '&oldUrl=' + encodeURIComponent(form.url) : '')"
            :show-file-list="false"
            :headers="{ Authorization: 'Bearer ' + token }"
            :on-success="handleVideoSuccess"
            :on-error="handleVideoError"
            :on-progress="handleVideoProgress"
            :before-upload="beforeVideoUpload"
            accept="video/*"
          >
            <el-button type="primary" v-if="!form.url && !uploading">上传视频</el-button>
            <span v-else-if="uploading" class="upload-progress">
              <el-progress :percentage="uploadPercent" :width="20" style="width: 200px" />
              <span style="margin-left: 8px; font-size: 12px; color: #909399">上传中...</span>
            </span>
            <span v-else class="upload-success">
              <el-icon color="#19BE6B"><CircleCheck /></el-icon> 已上传
              <el-button type="primary" link size="small" style="margin-left: 8px">重新上传</el-button>
            </span>
          </el-upload>
        </el-form-item>
        <el-form-item label="时长(秒)">
          <el-input-number v-model="form.duration" :min="0" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { getVideoList, addVideo, updateVideo, deleteVideo, getChapterList } from '@/api'
import { formatDuration } from '@/utils/time'

const token = localStorage.getItem('token')
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const chapterOptions = ref([])

const searchForm = reactive({ chapterId: null, title: '' })
const form = reactive({ id: null, chapterId: null, title: '', url: '', duration: 0, sortOrder: 0 })
const uploading = ref(false)
const uploadPercent = ref(0)
const uploadRef = ref()
const rules = {
  chapterId: [{ required: true, message: '请选择章节', trigger: 'change' }],
  title: [{ required: true, message: '请输入视频名称', trigger: 'blur' }]
}

function formatDur(s) { return formatDuration(s) }

async function loadData() {
  loading.value = true
  try {
    const res = await getVideoList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.data.list; total.value = res.data.data.total
  } finally { loading.value = false }
}

async function loadChapters() {
  const res = await getChapterList({ pageNum: 1, pageSize: 200 })
  chapterOptions.value = res.data.data.list || []
}

function handleAdd() { isEdit.value = false; Object.assign(form, { id: null, chapterId: null, title: '', url: '', duration: 0, sortOrder: 0 }); uploading.value = false; uploadPercent.value = 0; dialogVisible.value = true }
function handleEdit(row) { isEdit.value = true; Object.assign(form, row); uploading.value = false; uploadPercent.value = 0; dialogVisible.value = true }

async function handleSubmit() {
  if (uploading.value) { ElMessage.warning('视频正在上传中，请等待上传完成'); return }
  try { await formRef.value.validate() } catch { return }
  isEdit.value ? await updateVideo(form) : await addVideo(form)
  ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
  dialogVisible.value = false; loadData()
}
async function handleDelete(id) { await deleteVideo(id); ElMessage.success('删除成功'); loadData() }

function beforeVideoUpload(file) {
  if (file.size > 1500 * 1024 * 1024) { ElMessage.error('视频文件不能超过1500MB'); return false }
  uploading.value = true
  uploadPercent.value = 0
  // 自动读取视频时长
  const url = URL.createObjectURL(file)
  const video = document.createElement('video')
  video.preload = 'metadata'
  video.src = url
  video.onloadedmetadata = () => {
    form.duration = Math.round(video.duration)
    URL.revokeObjectURL(url)
  }
  return true
}
function handleVideoProgress(event) {
  uploadPercent.value = Math.round(event.percent || 0)
}
function handleVideoSuccess(res) {
  uploading.value = false
  uploadPercent.value = 100
  if (res.code === 200) {
    form.url = res.data
    ElMessage.success('视频上传成功')
  } else {
    ElMessage.error(res.message || '视频上传失败')
  }
}
function handleVideoError() {
  uploading.value = false
  uploadPercent.value = 0
  ElMessage.error('视频上传失败，请重试')
}

onMounted(() => { loadData(); loadChapters() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding-bottom: 0; }
.table-header { display: flex; justify-content: space-between; margin-bottom: 12px; }
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
.upload-success { display: flex; align-items: center; }
</style>
