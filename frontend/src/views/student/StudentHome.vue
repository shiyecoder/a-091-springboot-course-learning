<template>
  <div class="student-home">
    <!-- Banner轮播 -->
    <section class="banner-section">
      <div class="banner-inner">
        <el-carousel height="280px" :interval="5000" arrow="hover">
          <el-carousel-item v-for="(item, idx) in bannerList" :key="idx">
            <div class="banner-slide" :style="{ background: item.bgColor || '#00AEEC' }">
              <div v-if="item.imageUrl" class="banner-img-wrap">
                <el-image :src="item.imageUrl" fit="cover" class="banner-img" />
              </div>
              <div class="banner-text">
                <h2>{{ item.title }}</h2>
                <p>{{ item.description }}</p>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
    </section>

    <!-- 分类导航 -->
    <section class="category-section">
      <div class="section-inner">
        <div class="category-bar">
          <span
            class="cate-tag"
            :class="{ active: selectedCate === null }"
            @click="selectCategory(null)"
          >全部</span>
          <span
            class="cate-tag"
            v-for="cate in categoryList"
            :key="cate.id"
            :class="{ active: selectedCate === cate.id }"
            @click="selectCategory(cate.id)"
          >{{ cate.name }}</span>
        </div>
      </div>
    </section>

    <!-- 推荐课程 -->
    <section class="course-section">
      <div class="section-inner">
        <div class="section-header">
          <h3><el-icon><Promotion /></el-icon> 推荐课程</h3>
          <router-link to="/s/courses" class="more-link">查看更多 <el-icon><ArrowRight /></el-icon></router-link>
        </div>
        <div class="course-grid" v-loading="loading">
          <div
            class="bili-card"
            v-for="course in filteredCourses"
            :key="course.id"
            @click="$router.push(`/s/course/${course.id}`)"
          >
            <div class="card-cover">
              <el-image :src="course.cover" fit="cover" class="cover-img">
                <template #error>
                  <div class="cover-placeholder">
                    <el-icon :size="40"><VideoPlay /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="cover-mask">
                <div class="mask-info">
                  <span><el-icon><View /></el-icon> {{ course.studentCount || 0 }}人学习</span>
                </div>
              </div>
              <el-tag class="course-badge" v-if="course.status === 0" type="warning" size="small">即将上线</el-tag>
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
          <el-empty v-if="!loading && filteredCourses.length === 0" description="暂无课程" />
        </div>
      </div>
    </section>

    <!-- 学习统计卡片 -->
    <section class="stats-section" v-if="myProgress.length > 0">
      <div class="section-inner">
        <div class="section-header">
          <h3><el-icon><TrendCharts /></el-icon> 我的学习</h3>
          <router-link to="/s/my-courses" class="more-link">全部课程 <el-icon><ArrowRight /></el-icon></router-link>
        </div>
        <div class="progress-grid">
          <div
            class="progress-card"
            v-for="item in myProgress"
            :key="item.id"
            @click="$router.push(`/s/course/${item.courseId}`)"
          >
            <div class="progress-top">
              <span class="progress-title">{{ item.courseTitle || '课程' }}</span>
              <span class="progress-pct">{{ item.progress || 0 }}%</span>
            </div>
            <el-progress :percentage="item.progress || 0" :show-text="false" :stroke-width="6" color="#00AEEC" />
            <div class="progress-bottom">
              <span>上次学习: {{ formatTime(item.updateTime) }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getCourseList, getAllCategories, getCourseSummary, getBannerPublic } from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const courseList = ref([])
const categoryList = ref([])
const myProgress = ref([])
const selectedCate = ref(null)

const bannerList = ref([
  { title: '探索知识的海洋', description: '在线学习，随时随地，掌握前沿技术', bgColor: 'linear-gradient(135deg, #00AEEC 0%, #0078D7 100%)' },
  { title: '实时弹幕互动', description: '观看视频时发送弹幕，与同学一起讨论', bgColor: 'linear-gradient(135deg, #FF6699 0%, #FF3366 100%)' },
  { title: '智能测验系统', description: '视频内嵌测验，学习效果实时检测', bgColor: 'linear-gradient(135deg, #36D399 0%, #00B894 100%)' }
])

const filteredCourses = computed(() => {
  let list = courseList.value.filter(c => c.status === 1)
  if (selectedCate.value) {
    list = list.filter(c => c.categoryId === selectedCate.value)
  }
  return list
})

function selectCategory(id) {
  selectedCate.value = id
}

function formatTime(t) {
  if (!t) return '--'
  return t.substring(0, 10)
}

async function loadCourses() {
  loading.value = true
  try {
    const res = await getCourseList({ pageNum: 1, pageSize: 50, status: 1 })
    if (res.data.code === 200) courseList.value = res.data.data.list || []
  } finally { loading.value = false }
}

async function loadCategories() {
  const res = await getAllCategories()
  if (res.data.code === 200) categoryList.value = res.data.data || []
}

async function loadProgress() {
  try {
    const res = await getCourseSummary({ userId: userStore.userInfo?.id })
    if (res.data.code === 200) myProgress.value = res.data.data || []
  } catch { /* ignore */ }
}

async function loadBanners() {
  try {
    const res = await getBannerPublic()
    if (res.data.code === 200 && res.data.data.length > 0) bannerList.value = res.data.data
  } catch { /* use defaults */ }
}

onMounted(() => {
  loadBanners()
  loadCourses()
  loadCategories()
  loadProgress()
})
</script>

<style scoped>
.student-home {
  padding-bottom: 40px;
}

/* ===== Banner ===== */
.banner-section {
  background: #fff;
  padding: 20px 0 0;
}
.banner-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}
.banner-slide {
  height: 100%;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 60px;
  overflow: hidden;
}
.banner-text {
  color: #fff;
  z-index: 1;
}
.banner-text h2 {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 12px;
}
.banner-text p {
  font-size: 16px;
  opacity: 0.85;
}
.banner-icon {
  flex-shrink: 0;
}
.banner-img-wrap {
  position: absolute;
  inset: 0;
}
.banner-img {
  width: 100%;
  height: 100%;
}

/* ===== 分类导航 ===== */
.category-section {
  background: #fff;
  padding: 16px 0;
  border-bottom: 1px solid #e3e5e7;
}
.section-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}
.category-bar {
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
.cate-tag:hover {
  color: #00AEEC;
  background: rgba(0, 174, 236, 0.08);
}
.cate-tag.active {
  color: #fff;
  background: #00AEEC;
}

/* ===== 课程区域 ===== */
.course-section {
  padding: 24px 0 0;
}
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.section-header h3 {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 18px;
  color: #18191c;
  margin: 0;
}
.more-link {
  display: flex;
  align-items: center;
  gap: 2px;
  color: #00AEEC;
  font-size: 13px;
  text-decoration: none;
}
.more-link:hover {
  color: #0078D7;
}

/* B站风格课程卡片 */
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
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}
.card-cover {
  position: relative;
  aspect-ratio: 16 / 9;
  overflow: hidden;
}
.cover-img {
  width: 100%;
  height: 100%;
}
.cover-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #e3e5e7 0%, #c9ccd0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9499a0;
}
.cover-mask {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 24px 8px 6px;
  background: linear-gradient(transparent, rgba(0,0,0,0.6));
  opacity: 0;
  transition: opacity 0.3s;
}
.bili-card:hover .cover-mask {
  opacity: 1;
}
.mask-info {
  display: flex;
  gap: 12px;
  color: #fff;
  font-size: 12px;
}
.mask-info span {
  display: flex;
  align-items: center;
  gap: 3px;
}
.course-badge {
  position: absolute;
  top: 8px;
  left: 8px;
}
.card-info {
  padding: 10px 12px 12px;
}
.card-title {
  font-size: 14px;
  font-weight: 600;
  color: #18191c;
  margin: 0 0 6px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}
.card-desc {
  font-size: 12px;
  color: #9499a0;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: #9499a0;
}
.teacher-name {
  display: flex;
  align-items: center;
  gap: 3px;
}
.cate-name {
  background: #f4f5f7;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
}

/* ===== 学习进度 ===== */
.stats-section {
  padding: 32px 0 0;
}
.progress-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 12px;
}
.progress-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: box-shadow 0.2s;
}
.progress-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}
.progress-top {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}
.progress-title {
  font-size: 14px;
  font-weight: 500;
  color: #18191c;
}
.progress-pct {
  font-size: 14px;
  font-weight: 600;
  color: #00AEEC;
}
.progress-bottom {
  margin-top: 8px;
  font-size: 12px;
  color: #9499a0;
}
</style>
