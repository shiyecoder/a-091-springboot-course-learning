<template>
  <div class="exam-center-page">
    <div class="page-inner">
      <div class="page-header">
        <h2>考试中心</h2>
        <div style="display:flex;align-items:center;gap:16px">
          <p class="sub-text">选择考试开始作答</p>
          <el-button type="primary" plain @click="$router.push('/s/exam-records')">我的考试记录</el-button>
        </div>
      </div>
      <div class="exam-grid" v-loading="loading">
        <div class="exam-card" v-for="exam in examList" :key="exam.id">
          <div class="exam-top">
            <el-icon :size="28" color="#00AEEC"><Timer /></el-icon>
            <el-tag :type="exam.status === 1 ? 'success' : 'info'" size="small">
              {{ exam.status === 1 ? '进行中' : '未开始' }}
            </el-tag>
          </div>
          <h4 class="exam-title">{{ exam.title }}</h4>
          <div class="exam-info">
            <span><el-icon><Clock /></el-icon> {{ exam.duration }}分钟</span>
            <span><el-icon><Document /></el-icon> {{ exam.totalScore }}分</span>
          </div>
          <p class="exam-course">所属课程: {{ exam.courseTitle || '--' }}</p>
          <el-button
            type="primary"
            class="start-btn"
            :disabled="exam.status !== 1"
            @click="$router.push(`/s/exam/${exam.id}`)"
          >
            开始考试
          </el-button>
        </div>
        <el-empty v-if="!loading && examList.length === 0" description="暂无考试" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getExamList } from '@/api'

const loading = ref(false)
const examList = ref([])

async function loadExams() {
  loading.value = true
  try {
    const res = await getExamList({ pageNum: 1, pageSize: 50 })
    if (res.data.code === 200) {
      // 过滤掉已结束的考试
      examList.value = (res.data.data.list || []).filter(e => e.status !== 2)
    }
  } finally { loading.value = false }
}

onMounted(loadExams)
</script>

<style scoped>
.exam-center-page {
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
.exam-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}
.exam-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  transition: box-shadow 0.2s, transform 0.2s;
}
.exam-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}
.exam-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.exam-title {
  font-size: 16px;
  font-weight: 600;
  color: #18191c;
  margin: 0 0 10px;
}
.exam-info {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #61666d;
  margin-bottom: 8px;
}
.exam-info span {
  display: flex;
  align-items: center;
  gap: 4px;
}
.exam-course {
  font-size: 12px;
  color: #9499a0;
  margin: 0 0 16px;
}
.start-btn {
  width: 100%;
  border-radius: 8px;
}
</style>
