<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="课程分类">
          <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable style="width: 160px">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input v-model="searchForm.title" placeholder="输入课程名称搜索" clearable style="width: 220px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> 搜索</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="course-grid" v-loading="loading">
      <div class="course-card" v-for="course in courseList" :key="course.id" @click="goDetail(course.id)">
        <div class="cover-box">
          <el-image :src="course.coverUrl" fit="cover" class="cover-img">
            <template #error>
              <div class="cover-placeholder"><el-icon :size="40"><Picture /></el-icon></div>
            </template>
          </el-image>
          <el-tag class="status-tag" v-if="course.status === 1" type="success" size="small">已发布</el-tag>
        </div>
        <div class="card-body">
          <h4 class="title" :title="course.title">{{ course.title }}</h4>
          <p class="meta"><el-icon><User /></el-icon> {{ course.teacherName || '未知教师' }}</p>
          <div class="footer">
            <span class="category">{{ course.categoryName }}</span>
            <span class="student-count"><el-icon><UserFilled /></el-icon> {{ course.studentCount || 0 }}人学习</span>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && courseList.length === 0" description="暂无课程" />
    </div>
    <div class="pagination-box">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[12, 24, 48]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCourseList, getAllCategories } from '@/api'

const router = useRouter()
const searchForm = ref({ categoryId: '', title: '' })
const courseList = ref([])
const categoryList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getCourseList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      title: searchForm.value.title,
      categoryId: searchForm.value.categoryId,
      status: 1
    })
    if (res.data.code === 200) {
      courseList.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  const res = await getAllCategories()
  if (res.data.code === 200) categoryList.value = res.data.data
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const goDetail = (id) => {
  router.push(`/s/course/${id}`)
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}
.search-bar {
  margin-bottom: 20px;
}
.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  min-height: 200px;
}
.course-card {
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: box-shadow 0.3s, transform 0.2s;
  background: #fff;
}
.course-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}
.cover-box {
  position: relative;
  height: 160px;
  background: #f5f5f5;
}
.cover-img {
  width: 100%;
  height: 100%;
}
.cover-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #c0c4cc;
  background: #f0f2f5;
}
.status-tag {
  position: absolute;
  top: 8px;
  right: 8px;
}
.card-body {
  padding: 12px 16px;
}
.title {
  margin: 0 0 8px 0;
  font-size: 15px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.meta {
  margin: 0 0 8px 0;
  font-size: 13px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 4px;
}
.footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}
.category {
  background: #f0f2f5;
  padding: 2px 8px;
  border-radius: 4px;
}
.student-count {
  display: flex;
  align-items: center;
  gap: 2px;
}
.pagination-box {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
