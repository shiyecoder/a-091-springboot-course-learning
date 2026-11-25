<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="课程">
          <el-select v-model="searchForm.courseId" placeholder="请选择课程" clearable style="width: 200px" @change="loadChapters">
            <el-option v-for="item in courseList" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="章节">
          <el-select v-model="searchForm.chapterId" placeholder="请选择章节" clearable style="width: 200px">
            <el-option v-for="item in chapterList" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="请输入标题" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增讲义</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="title" label="标题" align="center" />
      <el-table-column prop="chapterTitle" label="所属章节" align="center" />
      <el-table-column prop="fileUrl" label="文件" align="center">
        <template #default="{ row }">
          <el-link v-if="row.fileUrl" type="primary" :href="row.fileUrl" target="_blank">下载</el-link>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="downloadCount" label="下载次数" width="100" align="center" />
      <el-table-column prop="createTime" label="创建时间" align="center">
        <template #default="{ row }">
          {{ $formatTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">
            <el-icon><Edit /></el-icon> 编辑
          </el-button>
          <el-button type="danger" link @click="handleDelete(row)">
            <el-icon><Delete /></el-icon> 删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-box">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="所属章节" prop="chapterId">
          <el-select v-model="form.chapterId" placeholder="请选择章节" style="width: 100%">
            <el-option-group v-for="course in courseChapterTree" :key="course.id" :label="course.title">
              <el-option v-for="ch in course.children" :key="ch.id" :label="ch.title" :value="ch.id" />
            </el-option-group>
          </el-select>
        </el-form-item>
        <el-form-item label="讲义文件" prop="fileUrl">
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :limit="1"
            :file-list="fileList"
          >
            <el-button type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">支持PDF、Word、PPT等文件</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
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
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLectureNoteList, addLectureNote, updateLectureNote, deleteLectureNote, getCourseList, getChapterList } from '@/api'

const searchForm = ref({ courseId: '', chapterId: '', title: '' })
const tableData = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const courseList = ref([])
const chapterList = ref([])
const allChapters = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增讲义')
const formRef = ref(null)
const fileList = ref([])
const form = ref({ title: '', chapterId: '', fileUrl: '', description: '' })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  chapterId: [{ required: true, message: '请选择章节', trigger: 'change' }]
}

const uploadUrl = '/api/file/upload'
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + localStorage.getItem('token')
}))

const courseChapterTree = computed(() => {
  return courseList.value.map(c => ({
    ...c,
    children: allChapters.value.filter(ch => ch.courseId === c.id)
  }))
})

const loadData = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value }
    const res = await getLectureNoteList(params)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const loadCourses = async () => {
  const res = await getCourseList({ pageNum: 1, pageSize: 999 })
  if (res.data.code === 200) courseList.value = res.data.data.list
}

const loadAllChapters = async () => {
  const res = await getChapterList({ pageNum: 1, pageSize: 999 })
  if (res.data.code === 200) allChapters.value = res.data.data.list
}

const loadChapters = async () => {
  if (searchForm.value.courseId) {
    const res = await getChapterList({ courseId: searchForm.value.courseId, pageNum: 1, pageSize: 999 })
    if (res.data.code === 200) chapterList.value = res.data.data.list
  } else {
    chapterList.value = []
  }
  searchForm.value.chapterId = ''
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const resetSearch = () => {
  searchForm.value = { courseId: '', chapterId: '', title: '' }
  chapterList.value = []
  pageNum.value = 1
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增讲义'
  form.value = { title: '', chapterId: '', fileUrl: '', description: '' }
  fileList.value = []
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑讲义'
  form.value = { ...row }
  fileList.value = row.fileUrl ? [{ name: '已上传文件', url: row.fileUrl }] : []
  dialogVisible.value = true
}

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.value.fileUrl = res.data
    ElMessage.success('上传成功')
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  const api = form.value.id ? updateLectureNote : addLectureNote
  const res = await api(form.value)
  if (res.data.code === 200) {
    ElMessage.success(form.value.id ? '修改成功' : '添加成功')
    dialogVisible.value = false
    loadData()
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该讲义吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteLectureNote(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
  loadCourses()
  loadAllChapters()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}
.search-bar {
  margin-bottom: 16px;
}
.toolbar {
  margin-bottom: 16px;
}
.pagination-box {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
