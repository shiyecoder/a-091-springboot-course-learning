<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span style="font-weight:600">{{ examInfo.title || '在线考试' }}</span>
          <div class="timer" v-if="!submitted && started">
            <el-icon><Clock /></el-icon>
            <span :class="{ 'time-warn': remainMinutes < 5 }">剩余 {{ remainMinutes }}:{{ remainSeconds }}</span>
          </div>
        </div>
      </template>

      <!-- 考试未开始 -->
      <div v-if="!started && !submitted" class="start-area">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="考试名称">{{ examInfo.title }}</el-descriptions-item>
          <el-descriptions-item label="考试时长">{{ examInfo.duration }} 分钟</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ $formatTime(examInfo.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="截止时间">{{ $formatTime(examInfo.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="题目数量">{{ questionList.length }} 道</el-descriptions-item>
          <el-descriptions-item label="总分">{{ totalScore }} 分</el-descriptions-item>
        </el-descriptions>
        <div style="text-align:center; margin-top:24px">
          <el-button type="primary" size="large" @click="startExam">开始考试</el-button>
          <el-button size="large" @click="$router.back()">返回</el-button>
        </div>
      </div>

      <!-- 考试进行中 -->
      <div v-if="started && !submitted">
        <div class="question-item" v-for="(q, idx) in questionList" :key="q.id">
          <div class="question-header">
            <span class="q-no">{{ idx + 1 }}</span>
            <el-tag size="small">{{ {1:'单选',2:'多选',3:'判断',4:'填空',5:'简答'}[q.type] || q.type }}</el-tag>
            <span class="score-badge">{{ q.score }}分</span>
          </div>
          <p class="question-text">{{ q.question }}</p>
          <!-- 单选 -->
          <el-radio-group v-if="q.type === 1" v-model="answers[q.id]">
            <el-radio v-for="(opt, oi) in parseOptions(q.options)" :key="oi" :label="opt.key" class="option-item">
              {{ opt.key }}. {{ opt.text }}
            </el-radio>
          </el-radio-group>
          <!-- 多选 -->
          <el-checkbox-group v-if="q.type === 2" v-model="answers[q.id]">
            <el-checkbox v-for="(opt, oi) in parseOptions(q.options)" :key="oi" :label="opt.key" class="option-item">
              {{ opt.key }}. {{ opt.text }}
            </el-checkbox>
          </el-checkbox-group>
          <!-- 判断题：固定渲染「正确/错误」，不依赖 options 字段 -->
          <el-radio-group v-if="q.type === 3" v-model="answers[q.id]">
            <el-radio label="A" class="option-item">A. 正确</el-radio>
            <el-radio label="B" class="option-item">B. 错误</el-radio>
          </el-radio-group>
          <el-input v-if="q.type === 4" v-model="answers[q.id]" placeholder="请输入答案" style="max-width:400px" />
          <el-input v-if="q.type === 5" v-model="answers[q.id]" type="textarea" :rows="4" placeholder="请输入答案" style="max-width:600px" />
        </div>
        <div class="submit-area">
          <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">交卷</el-button>
        </div>
      </div>

      <!-- 考试结果 -->
      <div v-if="submitted" class="result-area">
        <el-result
          :icon="examScore >= totalScore * 0.6 ? 'success' : 'warning'"
          :title="`得分 ${examScore} 分`"
          :sub-title="hasSubjective ? '客观题已自动批改，主观题等待教师批改后显示最终成绩' : (totalScore > 0 ? `总分${totalScore}，正确率${(examScore / totalScore * 100).toFixed(0)}%` : '考试已提交')"
        />
        <el-button type="primary" @click="$router.push('/s/exam-records')" style="margin-right: 12px">查看考试记录</el-button>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed, reactive } from 'vue'
import { useRoute, useRouter, onBeforeRouteLeave } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExamById, getExamQuestionsByExam, submitExam, getExamRecordList } from '@/api'

const route = useRoute()
const router = useRouter()
const examId = ref(Number(route.params.id))
const examInfo = ref({})
const questionList = ref([])
const answers = reactive({})
const started = ref(false)
const submitted = ref(false)
const submitting = ref(false)
const examScore = ref(0)
const hasSubjective = ref(false)
let timerInterval = null
const remainTime = ref(0)

const totalScore = computed(() => questionList.value.reduce((sum, q) => sum + (q.score || 0), 0))
const remainMinutes = computed(() => String(Math.floor(remainTime.value / 60)).padStart(2, '0'))
const remainSeconds = computed(() => String(remainTime.value % 60).padStart(2, '0'))

const loadExam = async () => {
  const res = await getExamById(examId.value)
  if (res.data.code === 200) examInfo.value = res.data.data
}

const loadQuestions = async () => {
  const res = await getExamQuestionsByExam(examId.value)
  if (res.data.code === 200) {
    questionList.value = res.data.data || []
    questionList.value.forEach(q => {
      answers[q.id] = q.type === 2 ? [] : ''
    })
  }
}

const parseOptions = (options) => {
  try {
    const opts = typeof options === 'string' ? JSON.parse(options) : options
    if (Array.isArray(opts)) return opts.map((text, i) => ({ key: String.fromCharCode(65 + i), text }))
    return Object.entries(opts).map(([key, text]) => ({ key, text }))
  } catch { return [] }
}

const startExam = () => {
  started.value = true
  remainTime.value = (examInfo.value.duration || 60) * 60
  window.addEventListener('beforeunload', beforeUnloadHandler)
  timerInterval = setInterval(() => {
    remainTime.value--
    if (remainTime.value <= 0) {
      clearInterval(timerInterval)
      ElMessage.warning('考试时间到，自动交卷')
      doSubmit(true)
    }
  }, 1000)
}

async function doSubmit(force = false) {
  if (submitting.value) return
  submitting.value = true
  try {
    const answerList = questionList.value.map(q => ({
      questionId: q.id,
      selectedAnswer: Array.isArray(answers[q.id]) ? answers[q.id].join(',') : (answers[q.id] || '')
    }))
    const res = await submitExam({ examId: examId.value, answers: answerList })
    if (res.data.code === 200) {
      examScore.value = res.data.data?.score || 0
      hasSubjective.value = res.data.data?.hasSubjective || false
      submitted.value = true
      if (timerInterval) clearInterval(timerInterval)
      window.removeEventListener('beforeunload', beforeUnloadHandler)
    }
  } finally {
    submitting.value = false
  }
}

const handleSubmit = async () => {
  try {
    await ElMessageBox.confirm('确定交卷吗？提交后不可修改', '提示', { type: 'warning' })
  } catch { return }
  await doSubmit()
}

onMounted(() => {
  loadExam()
  loadQuestions()
  checkAlreadySubmitted()
})

onBeforeUnmount(() => {
  if (timerInterval) clearInterval(timerInterval)
  window.removeEventListener('beforeunload', beforeUnloadHandler)
})

// 检查是否已经提交过
async function checkAlreadySubmitted() {
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const res = await getExamRecordList({ examId: examId.value, userId: userInfo.id })
    if (res.data.code === 200 && res.data.data.list && res.data.data.list.length > 0) {
      const record = res.data.data.list[0]
      examScore.value = record.score || 0
      submitted.value = true
      ElMessage.info('您已参加过此考试')
    }
  } catch { /* ignore */ }
}

// 离开页面自动交卷
function beforeUnloadHandler(e) {
  if (started.value && !submitted.value) {
    e.preventDefault()
    e.returnValue = '考试进行中，离开将自动交卷！'
  }
}

onBeforeRouteLeave(async (to, from, next) => {
  if (started.value && !submitted.value) {
    try {
      await ElMessageBox.confirm(
        '离开考试页面将自动交卷且无法再参加本次考试，确定离开？',
        '警告', { type: 'warning', confirmButtonText: '交卷并离开', cancelButtonText: '继续考试' }
      )
      await doSubmit(true)
      next()
    } catch {
      next(false)
    }
  } else {
    next()
  }
})
</script>

<style scoped>
.page-container { padding: 20px; max-width: 900px; margin: 0 auto; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.timer { display: flex; align-items: center; gap: 6px; font-size: 16px; font-weight: 600; color: #2D8CF0; }
.time-warn { color: #f56c6c !important; }
.start-area { max-width: 500px; margin: 0 auto; }
.question-item { padding: 18px 0; border-bottom: 1px solid #f0f0f0; }
.question-item:last-child { border-bottom: none; }
.question-header { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; }
.q-no {
  width: 28px; height: 28px; border-radius: 50%;
  background: #2D8CF0; color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-weight: 600; font-size: 14px;
}
.score-badge { font-size: 12px; color: #f90; font-weight: 600; }
.question-text { font-size: 15px; font-weight: 500; margin-bottom: 12px; line-height: 1.6; }
.option-item { display: block; margin: 8px 0; }
.submit-area { padding: 24px 0; text-align: center; }
.result-area { text-align: center; }
</style>
