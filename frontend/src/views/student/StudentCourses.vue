<template>
  <div class="courses-page">
    <div class="page-inner">
      <!-- 搜索栏 -->
      <div class="filter-bar">
        <div class="filter-left">
          <span
            class="cate-tag"
            :class="{ active: !selectedCate }"
            @click="selectedCate = null; loadData()"
          >全部</span>
          <span
            class="cate-tag"
            v-for="cate in categoryList"
            :key="cate.id"
            :class="{ active: selectedCate === cate.id }"
            @click="selectedCate = cate.id; loadData()"
          >{{ cate.name }}</span>
        </div>
        <div class="filter-right">
          <el-input v-model="keyword" placeholder="搜索课程" clearable style="width:220px"
            @keyup.enter="loadData" @clear="loadData">
            <template #suffix>
              <el-icon class="search-icon" @click="loadData"><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </div>
      <!-- 课程网格 -->
      <div class="course-grid" v-loading="loading">
        <div
          class="bili-card"
          v-for="course in courseList"
          :key="course.id"
          @click="$router.push(`/s/course/${course.id}`)"
        >
          <div class="card-cover">
            <el-image :src="course.cover" fit="cover" class="cover-img">
              <template #error>
                <div class="cover-placeholder"><el-icon :size="40"><VideoPlay /></el-icon></div>
              </template>
            </el-image>
            <div class="cover-mask">
              <span><el-icon><View /></el-icon> {{ course.studentCount || 0 }}人学习</span>
            </div>
          </div>
          <div class="card-info">
            <h4 class="card-title" :title="course.title">{{ course.title }}</h4>
            <p class="card-desc">{{ course.description }}</p>
            <div class="card-meta">
              <span class="teacher-name"><el-icon><User /></el-icon> {{ course.teacherName }}</span>
              <span class="cate-name">{{ course.categoryName }}</span>
            </div>
          </div>
        </div>
        <el-empty v-if="!loading && courseList.length === 0" description="暂无课程" />
      </div>
      <!-- 分页 -->
      <div class="pagination-box" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[12, 24, 48]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getCourseList, getAllCategories } from '@/api'

const route = useRoute()
const courseList = ref([])
const categoryList = ref([])
const loading = ref(false)
const selectedCate = ref(null)
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

// 从搜索框传入的关键词
watch(() => route.query.keyword, (v) => {
  if (v) { keyword.value = v; loadData() }
}, { immediate: true })

async function loadData() {
  loading.value = true
  pageNum.value = 1
  try {
    const res = await getCourseList({
      pageNum: pageNum.value, pageSize: pageSize.value,
      title: keyword.value || undefined,
      categoryId: selectedCate.value || undefined,
      status: 1
    })
    if (res.data.code === 200) {
      courseList.value = res.data.data.list || []
      total.value = res.data.data.total || 0
    }
  } finally { loading.value = false }
}

async function loadCategories() {
  const res = await getAllCategories()
  if (res.data.code === 200) categoryList.value = res.data.data || []
}

onMounted(() => { loadCategories(); loadData() })
</script>

<style scoped>
.courses-page {
  padding: 20px 0 40px;
}
.page-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}
.filter-bar {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}
.filter-left {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.cate-tag {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  color: #61666d;
  cursor: pointer;
  transition: all 0.2s;
  background: #f4f5f7;
}
.cate-tag:hover { color: #00AEEC; background: rgba(0,174,236,0.08); }
.cate-tag.active { color: #fff; background: #00AEEC; }
.search-icon { cursor: pointer; color: #00AEEC; }

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(264px, 1fr));
  gap: 16px;
}
.bili-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}
.bili-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
}
.card-cover {
  position: relative;
  aspect-ratio: 16/9;
  overflow: hidden;
}
.cover-img { width: 100%; height: 100%; }
.cover-placeholder {
  width: 100%; height: 100%;
  background: linear-gradient(135deg, #e3e5e7, #c9ccd0);
  display: flex; align-items: center; justify-content: center;
  color: #9499a0;
}
.cover-mask {
  position: absolute; bottom: 0; left: 0; right: 0;
  padding: 24px 8px 6px;
  background: linear-gradient(transparent, rgba(0,0,0,0.6));
  opacity: 0; transition: opacity 0.3s;
  color: #fff; font-size: 12px;
  display: flex; align-items: center; gap: 3px;
}
.bili-card:hover .cover-mask { opacity: 1; }
.card-info { padding: 10px 12px 12px; }
.card-title {
  font-size: 14px; font-weight: 600; color: #18191c;
  margin: 0 0 6px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical;
  overflow: hidden; line-height: 1.5;
}
.card-desc {
  font-size: 12px; color: #9499a0; margin: 0 0 8px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.card-meta {
  display: flex; align-items: center; justify-content: space-between;
  font-size: 12px; color: #9499a0;
}
.teacher-name { display: flex; align-items: center; gap: 3px; }
.cate-name { background: #f4f5f7; padding: 2px 8px; border-radius: 4px; font-size: 11px; }
.pagination-box { margin-top: 24px; display: flex; justify-content: center; }
</style>
