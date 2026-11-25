<template>
  <div class="progress-page">
    <div class="page-inner">
      <div class="page-header">
        <h2>学习进度</h2>
        <p class="sub-text">查看您所有课程的学习进展</p>
      </div>
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-num">{{ enrolledCourses.length }}</div>
          <div class="stat-label">已报名课程</div>
        </div>
        <div class="stat-card">
          <div class="stat-num">{{ completedCount }}</div>
          <div class="stat-label">已完成</div>
        </div>
        <div class="stat-card">
          <div class="stat-num">{{ avgProgress }}%</div>
          <div class="stat-label">平均进度</div>
        </div>
      </div>
      <div class="course-list" v-loading="loading">
        <div class="progress-item" v-for="item in enrolledCourses" :key="item.id">
          <div class="item-info">
            <h4>{{ item.courseTitle || '课程' }}</h4>
            <span class="time">最后学习: {{ item.updateTime ? item.updateTime.substring(0, 16) : '--' }}</span>
          </div>
          <div class="item-progress">
            <el-progress
              :percentage="item.progress || 0"
              :stroke-width="10"
              :color="progressColor(item.progress || 0)"
            />
          </div>
          <el-button type="primary" size="small" plain @click="$router.push(`/s/course/${item.courseId}`)">
            {{ (item.progress || 0) >= 100 ? '复习' : '继续学习' }}
          </el-button>
        </div>
        <el-empty v-if="!loading && enrolledCourses.length === 0" description="暂无学习记录" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getCourseSummary } from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const enrolledCourses = ref([])

const completedCount = computed(() => enrolledCourses.value.filter(c => (c.progress || 0) >= 100).length)
const avgProgress = computed(() => {
  if (enrolledCourses.value.length === 0) return 0
  const sum = enrolledCourses.value.reduce((a, b) => a + (b.progress || 0), 0)
  return Math.round(sum / enrolledCourses.value.length)
})

function progressColor(pct) {
  if (pct >= 100) return '#36D399'
  if (pct >= 60) return '#00AEEC'
  return '#FF9500'
}

async function loadProgress() {
  loading.value = true
  try {
    const res = await getCourseSummary({ userId: userStore.userInfo?.id })
    if (res.data.code === 200) enrolledCourses.value = res.data.data || []
  } finally { loading.value = false }
}

onMounted(loadProgress)
</script>

<style scoped>
.progress-page { padding: 24px 0 40px; }
.page-inner { max-width: 1400px; margin: 0 auto; padding: 0 24px; }
.page-header { margin-bottom: 20px; }
.page-header h2 { font-size: 22px; color: #18191c; margin: 0 0 4px; }
.sub-text { color: #9499a0; font-size: 14px; margin: 0; }

.stats-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}
.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  text-align: center;
}
.stat-num { font-size: 32px; font-weight: 700; color: #00AEEC; }
.stat-label { font-size: 13px; color: #9499a0; margin-top: 4px; }

.course-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.progress-item {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: box-shadow 0.2s;
}
.progress-item:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.item-info { flex-shrink: 0; width: 240px; }
.item-info h4 { font-size: 14px; font-weight: 600; color: #18191c; margin: 0 0 4px; }
.item-info .time { font-size: 12px; color: #9499a0; }
.item-progress { flex: 1; }
</style>
