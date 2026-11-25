<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户">
          <el-select v-model="searchForm.userId" placeholder="请选择用户" clearable style="width: 180px">
            <el-option v-for="item in userList" :key="item.id" :label="item.nickname || item.username" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程">
          <el-select v-model="searchForm.courseId" placeholder="请选择课程" clearable style="width: 200px">
            <el-option v-for="item in courseList" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否完成">
          <el-select v-model="searchForm.isCompleted" placeholder="全部" clearable style="width: 130px">
            <el-option label="已完成" :value="1" />
            <el-option label="未完成" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="userName" label="用户" align="center" />
      <el-table-column prop="courseTitle" label="课程" align="center" />
      <el-table-column prop="videoTitle" label="视频" align="center" />
      <el-table-column prop="lastPosition" label="上次观看位置" align="center">
        <template #default="{ row }">
          {{ $formatDuration(row.lastPosition) }}
        </template>
      </el-table-column>
      <el-table-column prop="totalDuration" label="累计学习时长" align="center">
        <template #default="{ row }">
          {{ $formatDuration(row.totalDuration) }}
        </template>
      </el-table-column>
      <el-table-column prop="isCompleted" label="完成状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.isCompleted === 1 ? 'success' : 'warning'">
            {{ row.isCompleted === 1 ? '已完成' : '学习中' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="更新时间" align="center">
        <template #default="{ row }">
          {{ $formatTime(row.updateTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100" align="center">
        <template #default="{ row }">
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProgressList, deleteProgress, getUserList, getCourseList } from '@/api'

const searchForm = ref({ userId: '', courseId: '', isCompleted: '' })
const tableData = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const userList = ref([])
const courseList = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm.value
    }
    const res = await getProgressList(params)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const loadUsers = async () => {
  const res = await getUserList({ pageNum: 1, pageSize: 999 })
  if (res.data.code === 200) {
    userList.value = res.data.data.list
  }
}

const loadCourses = async () => {
  const res = await getCourseList({ pageNum: 1, pageSize: 999 })
  if (res.data.code === 200) {
    courseList.value = res.data.data.list
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const resetSearch = () => {
  searchForm.value = { userId: '', courseId: '', isCompleted: '' }
  pageNum.value = 1
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该学习记录吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteProgress(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
  loadUsers()
  loadCourses()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}
.search-bar {
  margin-bottom: 16px;
}
.pagination-box {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
