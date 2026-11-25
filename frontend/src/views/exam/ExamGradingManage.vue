<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="考试名称">
          <el-input v-model="searchForm.title" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 140px">
            <el-option label="待批改" :value="2" />
            <el-option label="已完成" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="searchForm.title = ''; searchForm.status = null; loadData()">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card shadow="never">
      <el-table :data="filteredData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="examTitle" label="考试名称" show-overflow-tooltip />
        <el-table-column prop="userName" label="学生" width="120" />
        <el-table-column prop="objectiveScore" label="客观题得分" width="110" />
        <el-table-column prop="subjectiveScore" label="主观题得分" width="110">
          <template #default="{ row }">
            {{ row.status === 2 ? '待批改' : (row.subjectiveScore ?? '-') }}
          </template>
        </el-table-column>
        <el-table-column prop="score" label="总分" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 2" type="warning">待批改</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已完成</el-tag>
            <el-tag v-else>进行中</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 2" type="primary" link @click="handleGrade(row)">批改</el-button>
            <el-button type="info" link @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-if="total > 0"
        :current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="(v) => { pageNum = v; loadData() }"
        style="margin-top: 16px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 批改/查看对话框 -->
    <el-dialog v-model="dialogVisible" :title="isGrading ? '批改主观题' : '查看答卷'" width="800px" destroy-on-close>
      <div v-if="currentRecord">
        <div v-for="(q, idx) in examQuestions" :key="q.id" class="question-block">
          <div class="question-header">
            <span class="q-num">{{ idx + 1 }}.</span>
            <el-tag size="small" :type="typeTagColor(q.type)">{{ typeLabel(q.type) }}</el-tag>
            <span class="q-score">({{ q.score }}分)</span>
          </div>
          <div class="q-content">{{ q.question }}</div>
          <!-- 选项 -->
          <div v-if="[1,2,3].includes(q.type) && q.options" class="q-options">
            <div v-for="(opt, oi) in parseOptions(q.options)" :key="oi">
              {{ String.fromCharCode(65 + oi) }}. {{ opt }}
            </div>
          </div>
          <!-- 正确答案 -->
          <div class="q-answer">
            <span class="label">正确答案：</span>{{ q.answer }}
          </div>
          <!-- 学生答案 -->
          <div class="q-student-answer" :class="{ wrong: !isCorrect(q), correct: isCorrect(q) && q.type !== 5 }">
            <span class="label">学生答案：</span>{{ getStudentAnswer(q.id) || '未作答' }}
          </div>
          <!-- 主观题评分（仅批改模式） -->
          <div v-if="q.type === 5 && isGrading" class="q-grade-input">
            <el-input-number v-model="subjectiveScores[q.id]" :min="0" :max="q.score" :step="1" />
            <span class="max-score">/ {{ q.score }}分</span>
          </div>
          <!-- 已批改的主观题得分 -->
          <div v-if="q.type === 5 && !isGrading && currentRecord.status === 1" class="q-graded">
            得分：{{ subjectiveScores[q.id] ?? '-' }}
          </div>
        </div>

        <div v-if="isGrading" style="margin-top: 20px;">
          <el-form-item label="教师评语">
            <el-input v-model="commentText" type="textarea" :rows="3" placeholder="可选填写评语" />
          </el-form-item>
          <div style="text-align: right; margin-top: 12px;">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" @click="submitGrade">提交批改</el-button>
          </div>
        </div>

        <div v-if="!isGrading && currentRecord.comment" style="margin-top: 16px;">
          <el-divider />
          <div><strong>教师评语：</strong>{{ currentRecord.comment }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getExamRecordList, getExamRecordById, getExamQuestionsByExam, reviewExamRecord } from '@/api'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchForm = reactive({ title: '', status: null })

const dialogVisible = ref(false)
const isGrading = ref(false)
const currentRecord = ref(null)
const examQuestions = ref([])
const answerMap = ref({})
const subjectiveScores = reactive({})
const commentText = ref('')

const filteredData = computed(() => {
  let data = tableData.value
  if (searchForm.title) {
    data = data.filter(r => r.examTitle && r.examTitle.includes(searchForm.title))
  }
  if (searchForm.status != null) {
    data = data.filter(r => r.status === searchForm.status)
  }
  return data
})

function loadData() {
  loading.value = true
  getExamRecordList({ pageNum: pageNum.value, pageSize: pageSize.value })
    .then(res => {
      const d = res.data.data
      tableData.value = d.list || []
      total.value = d.total || 0
    })
    .finally(() => { loading.value = false })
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

async function openRecordDetail(row, grading) {
  isGrading.value = grading
  currentRecord.value = row
  commentText.value = row.comment || ''
  // Load questions
  const qRes = await getExamQuestionsByExam(row.examId)
  examQuestions.value = qRes.data.data || []
  // Parse answers
  answerMap.value = {}
  Object.keys(subjectiveScores).forEach(k => delete subjectiveScores[k])
  try {
    const answers = JSON.parse(row.answers || '[]')
    answers.forEach(a => { answerMap.value[a.questionId] = a.selectedAnswer })
  } catch {}
  // Init subjective scores
  examQuestions.value.filter(q => q.type === 5).forEach(q => {
    subjectiveScores[q.id] = 0
  })
  dialogVisible.value = true
}

function handleGrade(row) { openRecordDetail(row, true) }
function handleView(row) { openRecordDetail(row, false) }

function submitGrade() {
  const totalSubjective = Object.values(subjectiveScores).reduce((s, v) => s + (v || 0), 0)
  reviewExamRecord({
    recordId: currentRecord.value.id,
    subjectiveScore: totalSubjective,
    comment: commentText.value
  }).then(() => {
    ElMessage.success('批改成功')
    dialogVisible.value = false
    loadData()
  })
}

onMounted(() => { loadData() })
</script>

<style scoped>
.page-container { padding: 20px; }
.search-card { margin-bottom: 16px; }
.question-block {
  padding: 16px;
  margin-bottom: 12px;
  background: #fafafa;
  border-radius: 8px;
  border: 1px solid #eee;
}
.question-header { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.q-num { font-weight: bold; font-size: 16px; }
.q-score { color: #999; font-size: 13px; }
.q-content { font-size: 15px; margin-bottom: 8px; }
.q-options { margin-left: 16px; color: #555; line-height: 1.8; }
.q-answer { margin-top: 8px; color: #67c23a; }
.q-answer .label, .q-student-answer .label { font-weight: bold; }
.q-student-answer { margin-top: 4px; }
.q-student-answer.correct { color: #67c23a; }
.q-student-answer.wrong { color: #f56c6c; }
.q-grade-input { margin-top: 8px; display: flex; align-items: center; gap: 8px; }
.max-score { color: #999; }
.q-graded { margin-top: 8px; color: #409eff; font-weight: bold; }
</style>
