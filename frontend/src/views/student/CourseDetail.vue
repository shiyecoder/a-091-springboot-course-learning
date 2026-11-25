<template>
  <div class="page-container">
    <div v-loading="loading">
      <!-- 课程基本信息 -->
      <el-card class="course-header" v-if="course">
        <div class="header-content">
          <el-image :src="course.cover" fit="cover" class="course-cover">
            <template #error><div class="cover-error"><el-icon :size="48"><Picture /></el-icon></div></template>
          </el-image>
          <div class="course-info">
            <h2>{{ course.title }}</h2>
            <p class="desc">{{ course.description }}</p>
            <div class="meta-row">
              <el-tag>{{ course.categoryName }}</el-tag>
              <span><el-icon><User /></el-icon> {{ course.teacherName }}</span>
              <span><el-icon><UserFilled /></el-icon> {{ course.studentCount || 0 }}人学习</span>
            </div>
            <div class="action-row">
              <el-button v-if="!enrolled" type="primary" size="large" @click="handleEnroll">
                <el-icon><Plus /></el-icon> 加入课程
              </el-button>
              <el-button v-else type="success" size="large" disabled>
                <el-icon><Check /></el-icon> 已加入
              </el-button>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 章节列表 -->
      <el-card class="chapter-card" style="margin-top: 16px">
        <template #header><span style="font-weight:600">课程章节</span></template>
        <el-collapse v-model="activeChapter">
          <el-collapse-item v-for="chapter in chapterList" :key="chapter.id" :name="chapter.id">
            <template #title>
              <div class="chapter-title">
                <el-icon><Folder /></el-icon>
                <span>{{ chapter.title }}</span>
              </div>
            </template>
            <!-- 视频列表 -->
            <div class="resource-list">
              <div class="resource-section" v-if="getChapterVideos(chapter.id).length">
                <h5><el-icon><VideoCamera /></el-icon> 视频</h5>
                <div class="resource-item" v-for="v in getChapterVideos(chapter.id)" :key="v.id" @click="goVideo(v.id)">
                  <el-icon><VideoPlay /></el-icon>
                  <span>{{ v.title }}</span>
                  <span class="duration">{{ $formatDuration(v.duration) }}</span>
                </div>
              </div>
              <div class="resource-section" v-if="getChapterNotes(chapter.id).length">
                <h5><el-icon><Document /></el-icon> 讲义</h5>
                <div class="resource-item" v-for="n in getChapterNotes(chapter.id)" :key="n.id">
                  <el-icon><Document /></el-icon>
                  <span>{{ n.title }}</span>
                  <el-link v-if="n.fileUrl" type="primary" :href="n.fileUrl" target="_blank" style="margin-left:auto">下载</el-link>
                </div>
              </div>
              <div class="resource-section" v-if="getChapterExperiments(chapter.id).length">
                <h5><el-icon><Operation /></el-icon> 实验</h5>
                <div class="resource-item" v-for="e in getChapterExperiments(chapter.id)" :key="e.id">
                  <el-icon><Operation /></el-icon>
                  <span>{{ e.title }}</span>
                  <el-link v-if="e.fileUrl" type="primary" :href="e.fileUrl" target="_blank" style="margin-left:auto">下载</el-link>
                </div>
              </div>
              <div class="resource-section" v-if="getChapterExerciseCount(chapter.id) > 0">
                <h5><el-icon><EditPen /></el-icon> 练习</h5>
                <div class="resource-item clickable" @click="goExercise(chapter.id)">
                  <el-icon><EditPen /></el-icon>
                  <span>章节练习（{{ getChapterExerciseCount(chapter.id) }}题）</span>
                  <el-icon style="margin-left:auto"><ArrowRight /></el-icon>
                </div>
              </div>
              <el-empty v-if="!getChapterVideos(chapter.id).length && !getChapterNotes(chapter.id).length && !getChapterExperiments(chapter.id).length" description="暂无资源" :image-size="60" />
            </div>
          </el-collapse-item>
        </el-collapse>
        <el-empty v-if="chapterList.length === 0" description="暂无章节" />
      </el-card>

      <!-- 课程考试 -->
      <el-card class="exam-card" style="margin-top: 16px" v-if="examList.length">
        <template #header><span style="font-weight:600">课程考试</span></template>
        <el-table :data="examList" border stripe>
          <el-table-column prop="title" label="考试名称" align="center" />
          <el-table-column prop="duration" label="考试时长(分钟)" width="130" align="center" />
          <el-table-column label="开始时间" align="center">
            <template #default="{ row }">{{ $formatTime(row.startTime) }}</template>
          </el-table-column>
          <el-table-column label="截止时间" align="center">
            <template #default="{ row }">{{ $formatTime(row.endTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center">
            <template #default="{ row }">
              <el-button type="primary" link @click="goExam(row.id)">进入考试</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCourseById, getChaptersByCourse, getVideoList, getLectureNoteList, getExperimentList, getExerciseList, getExamsByCourse, enrollCourse, checkEnrollment } from '@/api'

const route = useRoute()
const router = useRouter()
const courseId = ref(Number(route.params.id))
const course = ref(null)
const chapterList = ref([])
const videoList = ref([])
const noteList = ref([])
const experimentList = ref([])
const exerciseList = ref([])
const examList = ref([])
const enrolled = ref(false)
const loading = ref(false)
const activeChapter = ref([])

const loadCourse = async () => {
  loading.value = true
  try {
    const res = await getCourseById(courseId.value)
    if (res.data.code === 200) course.value = res.data.data
  } finally {
    loading.value = false
  }
}

const loadChapters = async () => {
  const res = await getChaptersByCourse(courseId.value)
  if (res.data.code === 200) {
    chapterList.value = res.data.data
    if (chapterList.value.length) activeChapter.value = [chapterList.value[0].id]
  }
}

const loadVideos = async () => {
  const res = await getVideoList({ courseId: courseId.value, pageNum: 1, pageSize: 999 })
  if (res.data.code === 200) videoList.value = res.data.data.list || []
}

const loadNotes = async () => {
  const res = await getLectureNoteList({ courseId: courseId.value, pageNum: 1, pageSize: 999 })
  if (res.data.code === 200) noteList.value = res.data.data.list || []
}

const loadExperiments = async () => {
  const res = await getExperimentList({ courseId: courseId.value, pageNum: 1, pageSize: 999 })
  if (res.data.code === 200) experimentList.value = res.data.data.list || []
}

const loadExercises = async () => {
  const res = await getExerciseList({ courseId: courseId.value, pageNum: 1, pageSize: 999 })
  if (res.data.code === 200) exerciseList.value = res.data.data.list || []
}

const loadExams = async () => {
  const res = await getExamsByCourse(courseId.value)
  if (res.data.code === 200) examList.value = res.data.data || []
}

const checkEnrolled = async () => {
  const res = await checkEnrollment(courseId.value)
  if (res.data.code === 200) enrolled.value = res.data.data
}

const handleEnroll = async () => {
  const res = await enrollCourse(courseId.value)
  if (res.data.code === 200) {
    ElMessage.success('加入课程成功')
    enrolled.value = true
    loadCourse()
  }
}

const getChapterVideos = (chapterId) => videoList.value.filter(v => v.chapterId === chapterId)
const getChapterNotes = (chapterId) => noteList.value.filter(n => n.chapterId === chapterId)
const getChapterExperiments = (chapterId) => experimentList.value.filter(e => e.chapterId === chapterId)
const getChapterExerciseCount = (chapterId) => exerciseList.value.filter(e => e.chapterId === chapterId).length

const goVideo = (videoId) => router.push(`/s/video/${videoId}`)
const goExercise = (chapterId) => router.push(`/s/exercise/${chapterId}`)
const goExam = (examId) => router.push(`/s/exam/${examId}`)

onMounted(() => {
  loadCourse()
  loadChapters()
  loadVideos()
  loadNotes()
  loadExperiments()
  loadExercises()
  loadExams()
  checkEnrolled()
})
</script>

<style scoped>
.page-container { padding: 20px; }
.header-content { display: flex; gap: 24px; }
.course-cover { width: 320px; height: 200px; border-radius: 8px; flex-shrink: 0; }
.cover-error { display: flex; align-items: center; justify-content: center; height: 100%; background: #f0f2f5; color: #c0c4cc; }
.course-info { flex: 1; }
.course-info h2 { margin: 0 0 12px 0; font-size: 22px; }
.desc { color: #666; font-size: 14px; line-height: 1.6; margin: 0 0 12px 0; max-height: 60px; overflow: hidden; }
.meta-row { display: flex; align-items: center; gap: 16px; margin-bottom: 16px; font-size: 14px; color: #666; }
.meta-row span { display: flex; align-items: center; gap: 4px; }
.chapter-title { display: flex; align-items: center; gap: 8px; font-weight: 500; }
.resource-list { padding-left: 8px; }
.resource-section { margin-bottom: 12px; }
.resource-section h5 { margin: 0 0 8px 0; font-size: 13px; color: #909399; display: flex; align-items: center; gap: 4px; }
.resource-item { display: flex; align-items: center; gap: 8px; padding: 8px 12px; border-radius: 4px; font-size: 14px; transition: background 0.2s; }
.resource-item:hover { background: #f5f7fa; }
.resource-item.clickable { cursor: pointer; }
.duration { margin-left: auto; color: #999; font-size: 12px; }
</style>
