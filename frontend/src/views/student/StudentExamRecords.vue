<template>
  <div class="exam-records-page">
    <div class="page-header">
      <h2>我的考试记录</h2>
    </div>

    <el-empty v-if="!loading && records.length === 0" description="暂无考试记录" />

    <div v-else class="record-list">
      <el-card v-for="r in records" :key="r.id" shadow="hover" class="record-card">
        <div class="record-main">
          <div class="record-info">
            <h3>{{ r.examTitle }}</h3>
            <div class="meta">
              <span>提交时间：{{ r.createTime }}</span>
            </div>
          </div>
          <div class="record-score">
            <div class="score-num" :class="scoreClass(r)">{{ r.score }}</div>
            <div class="score-label">
              <el-tag v-if="r.status === 2" type="warning" size="small">待批改</el-tag>
              <el-tag v-else-if="r.status === 1" type="success" size="small">已完成</el-tag>
              <el-tag v-else size="small">进行中</el-tag>
            </div>
          </div>
          <el-button type="primary" link @click="handleView(r)">
            查看详情 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div v-if="r.status === 2" class="review-hint">
          客观题得分 {{ r.objectiveScore ?? 0 }} 分，主观题等待教师批改
        </div>
        <div v-if="r.comment" class="teacher-comment">
          <el-icon><ChatDotSquare /></el-icon> 教师评语：{{ r.comment }}
        </div>
      </el-card>
    </div>

    <!-- 查看答卷详情 -->
    <el-dialog v-model="dialogVisible" title="答卷详情" width="780px" destroy-on-close>
      <div v-if="currentRecord">
        <div class="detail-summary">
          <span>总分：<strong>{{ currentRecord.score }}</strong></span>
          <span v-if="currentRecord.objectiveScore != null">客观题：{{ currentRecord.objectiveScore }}</span>
          <span v-if="currentRecord.subjectiveScore != null">主观题：{{ currentRecord.subjectiveScore }}</span>
          <el-tag v-if="currentRecord.status === 2" type="warning" size="small">待批改</el-tag>
          <el-tag v-else type="success" size="small">已完成</el-tag>
        </div>
        <div v-for="(q, idx) in examQuestions" :key="q.id" class="question-block">
          <div class="question-header">
            <span class="q-num">{{ idx + 1 }}.</span>
            <el-tag size="small" :type="typeTagColor(q.type)">{{ typeLabel(q.type) }}</el-tag>
            <span class="q-score">({{ q.score }}分)</span>
          </div>
          <div class="q-content">{{ q.question }}</div>
          <div v-if="[1,2,3].includes(q.type) && q.options" class="q-options">
            <div v-for="(opt, oi) in parseOptions(q.options)" :key="oi">
              {{ String.fromCharCode(65 + oi) }}. {{ opt }}
            </div>
          </div>
          <div class="q-answer"><span class="label">正确答案：</span>{{ q.answer }}</div>
          <div class="q-student-answer" :class="getAnswerClass(q)">
            <span class="label">我的答案：</span>{{ getStudentAnswer(q.id) || '未作答' }}
          </div>
          <div v-if="q.type !== 5" class="q-result">
            <el-tag :type="isCorrect(q) ? 'success' : 'danger'" size="small">
              {{ isCorrect(q) ? '正确' : '错误' }}
            </el-tag>
          </div>
          <div v-if="q.type === 5 && currentRecord.status === 1" class="q-result">
            教师评分：{{ getSubjectiveQuestionScore(q) }}
          </div>
        </div>
        <div v-if="currentRecord.comment" style="margin-top: 16px;">
          <el-divider />
          <div><strong>教师评语：</strong>{{ currentRecord.comment }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ArrowRight, ChatDotSquare } from '@element-plus/icons-vue'
import { getExamRecordList, getExamQuestionsByExam } from '@/api'

const loading = ref(false)
const records = ref([])
const dialogVisible = ref(false)
const currentRecord = ref(null)
const examQuestions = ref([])
const answerMap = ref({})

function loadRecords() {
  loading.value = true
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  getExamRecordList({ userId: userInfo.id, pageNum: 1, pageSize: 100 })
    .then(res => {
      const d = res.data.data
      records.value = (d.list || []).filter(r => r.status !== 0)
    })
    .finally(() => { loading.value = false })
}

function scoreClass(r) {
  if (r.status === 2) return 'pending'
  if (r.score >= 90) return 'excellent'
  if (r.score >= 60) return 'pass'
  return 'fail'
}

function typeLabel(t) {
  return { 1: '单选', 2: '多选', 3: '判断', 4: '填空', 5: '简答' }[t] || '未知'
}
function typeTagColor(t) {
  return { 1: '', 2: 'success', 3: 'warning', 4: 'info', 5: 'danger' }[t] || ''
}
function parseOptions(optStr) {
  try { return JSON.parse(optStr) } catch { return [] }
}
function getStudentAnswer(qId) {
  return answerMap.value[qId] || ''
}
function isCorrect(q) {
  if (q.type === 5) return false
  return q.answer === getStudentAnswer(q.id)
}
function getAnswerClass(q) {
  if (q.type === 5) return ''
  return isCorrect(q) ? 'correct' : 'wrong'
}
function getSubjectiveQuestionScore(q) {
  // 简答题的单题评分暂不可获取（总分批改），显示总主观分
  return currentRecord.value.subjectiveScore != null ? currentRecord.value.subjectiveScore + '(总)' : '待批改'
}

async function handleView(row) {
  currentRecord.value = row
  answerMap.value = {}
  try {
    const answers = JSON.parse(row.answers || '[]')
    answers.forEach(a => { answerMap.value[a.questionId] = a.selectedAnswer })
  } catch {}
  const qRes = await getExamQuestionsByExam(row.examId)
  examQuestions.value = qRes.data.data || []
  dialogVisible.value = true
}

onMounted(() => { loadRecords() })
</script>

<style scoped>
.exam-records-page { max-width: 900px; margin: 0 auto; padding: 24px 16px; }
.page-header h2 { margin-bottom: 20px; }
.record-card { margin-bottom: 16px; }
.record-main { display: flex; align-items: center; gap: 20px; }
.record-info { flex: 1; }
.record-info h3 { margin: 0 0 4px; font-size: 16px; }
.record-info .meta { color: #999; font-size: 13px; }
.record-score { text-align: center; min-width: 80px; }
.score-num { font-size: 28px; font-weight: bold; }
.score-num.excellent { color: #67c23a; }
.score-num.pass { color: #409eff; }
.score-num.fail { color: #f56c6c; }
.score-num.pending { color: #e6a23c; }
.score-label { margin-top: 4px; }
.review-hint { margin-top: 8px; color: #e6a23c; font-size: 13px; }
.teacher-comment { margin-top: 8px; color: #409eff; font-size: 13px; }
.detail-summary { display: flex; gap: 20px; align-items: center; margin-bottom: 16px; padding: 12px; background: #f5f7fa; border-radius: 6px; }
.detail-summary strong { font-size: 18px; color: #409eff; }
.question-block { padding: 14px; margin-bottom: 10px; background: #fafafa; border-radius: 8px; border: 1px solid #eee; }
.question-header { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.q-num { font-weight: bold; font-size: 15px; }
.q-score { color: #999; font-size: 13px; }
.q-content { font-size: 15px; margin-bottom: 6px; }
.q-options { margin-left: 16px; color: #555; line-height: 1.8; }
.q-answer { margin-top: 6px; color: #67c23a; }
.q-answer .label, .q-student-answer .label { font-weight: bold; }
.q-student-answer { margin-top: 4px; }
.q-student-answer.correct { color: #67c23a; }
.q-student-answer.wrong { color: #f56c6c; }
.q-result { margin-top: 6px; }
</style>
