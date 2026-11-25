<template>
  <div class="my-courses-page">
    <div class="page-inner">
      <div class="page-header">
        <h2>我的学习</h2>
        <p class="sub-text">已报名 {{ enrolledCourses.length }} 门课程</p>
      </div>
      <!-- 课程卡片列表 -->
      <div class="course-list" v-loading="loading">
        <div class="my-course-card" v-for="item in enrolledCourses" :key="item.id">
          <div class="course-cover" @click="$router.push(`/s/course/${item.courseId}`)">
            <el-image :src="item.cover" fit="cover" class="cover-img">
              <template #error>
                <div class="cover-placeholder"><el-icon :size="32"><VideoPlay /></el-icon></div>
              </template>
            </el-image>
          </div>
          <div class="course-body">
            <h4 class="course-title" @click="$router.push(`/s/course/${item.courseId}`)">
              {{ item.courseTitle || '课程' }}
            </h4>
            <div class="progress-row">
              <el-progress :percentage="item.progress || 0" :stroke-width="8" color="#00AEEC" />
            </div>
            <div class="course-meta">
              <span>上次学习: {{ item.updateTime ? item.updateTime.substring(0, 16) : '--' }}</span>
              <el-button type="primary" size="small" plain @click="$router.push(`/s/course/${item.courseId}`)">
                继续学习
              </el-button>
            </div>
          </div>
        </div>
        <el-empty v-if="!loading && enrolledCourses.length === 0" description="还未开始学习任何课程">
          <el-button type="primary" @click="$router.push('/s/courses')">去看看课程</el-button>
        </el-empty>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCourseSummary } from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const enrolledCourses = ref([])

async function loadMyProgress() {
  loading.value = true
  try {
    const res = await getCourseSummary({ userId: userStore.userInfo?.id })
    if (res.data.code === 200) enrolledCourses.value = res.data.data || []
  } finally { loading.value = false }
}

onMounted(loadMyProgress)
</script>

<style scoped>
.my-courses-page {
  padding: 24px 0 40px;
}
.page-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}
.page-header {
  margin-bottom: 24px;
}
.page-header h2 {
  font-size: 22px;
  color: #18191c;
  margin: 0 0 4px;
}
.sub-text {
  color: #9499a0;
  font-size: 14px;
  margin: 0;
}
.course-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.my-course-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  display: flex;
  transition: box-shadow 0.2s;
}
.my-course-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}
.course-cover {
  width: 200px;
  flex-shrink: 0;
  cursor: pointer;
}
.cover-img {
  width: 100%;
  height: 100%;
  min-height: 120px;
}
.cover-placeholder {
  width: 100%;
  height: 100%;
  min-height: 120px;
  background: linear-gradient(135deg, #e3e5e7, #c9ccd0);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9499a0;
}
.course-body {
  flex: 1;
  padding: 16px 20px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.course-title {
  font-size: 16px;
  font-weight: 600;
  color: #18191c;
  margin: 0 0 12px;
  cursor: pointer;
}
.course-title:hover {
  color: #00AEEC;
}
.progress-row {
  margin-bottom: 12px;
}
.course-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
  color: #9499a0;
}
</style>
