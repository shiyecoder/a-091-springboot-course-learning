<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span style="font-weight:600">章节练习</span>
          <el-button type="text" @click="$router.back()"><el-icon><ArrowLeft /></el-icon> 返回</el-button>
        </div>
      </template>
      <div v-if="!submitted">
        <div class="exercise-item" v-for="(ex, idx) in exerciseList" :key="ex.id">
          <div class="exercise-header">
            <span class="exercise-no">{{ idx + 1 }}</span>
            <el-tag size="small" :type="getTypeTag(ex.type)">{{ getTypeLabel(ex.type) }}</el-tag>
          </div>
          <p class="exercise-question">{{ ex.question }}</p>
          <!-- 单选/判断 -->
          <el-radio-group v-if="ex.type === 1 || ex.type === 3" v-model="answers[ex.id]">
            <el-radio v-for="(opt, oi) in parseOptions(ex.options)" :key="oi" :label="opt.key" class="option-radio">
              {{ opt.key }}. {{ opt.text }}
            </el-radio>
          </el-radio-group>
          <!-- 多选 -->
          <el-checkbox-group v-if="ex.type === 2" v-model="answers[ex.id]">
            <el-checkbox v-for="(opt, oi) in parseOptions(ex.options)" :key="oi" :label="opt.key" class="option-checkbox">
              {{ opt.key }}. {{ opt.text }}
            </el-checkbox>
          </el-checkbox-group>
          <!-- 填空 -->
          <el-input v-if="ex.type === 4" v-model="answers[ex.id]" placeholder="请输入答案" style="max-width:400px" />
        </div>
        <div class="submit-area">
          <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">提交练习</el-button>
        </div>
      </div>
      <!-- 结果展示 -->
      <div v-else class="result-area">
        <div class="result-summary">
          <el-result :icon="correctCount === exerciseList.length ? 'success' : 'warning'"
            :title="`答对 ${correctCount} / ${exerciseList.length} 题`"
            :sub-title="`正确率 ${(correctCount / exerciseList.length * 100).toFixed(0)}%`"
          />
        </div>
        <div class="exercise-item" v-for="(ex, idx) in exerciseList" :key="ex.id">
          <div class="exercise-header">
            <span class="exercise-no">{{ idx + 1 }}</span>
            <el-tag size="small" :type="getTypeTag(ex.type)">{{ getTypeLabel(ex.type) }}</el-tag>
            <el-tag v-if="resultMap[ex.id]" type="success" size="small">正确</el-tag>
            <el-tag v-else type="danger" size="small">错误</el-tag>
          </div>
          <p class="exercise-question">{{ ex.question }}</p>
          <div class="answer-info">
            <p>你的答案：<span :class="resultMap[ex.id] ? 'text-success' : 'text-danger'">{{ formatAnswer(answers[ex.id]) }}</span></p>
            <p>正确答案：<span class="text-success">{{ ex.answer }}</span></p>
            <p v-if="ex.explanation" class="explanation">解析：{{ ex.explanation }}</p>
          </div>
        </div>
        <div class="submit-area">
          <el-button @click="resetExercise">重新练习</el-button>
          <el-button type="primary" @click="$router.back()">返回课程</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getExercisesByChapter, submitExercise } from '@/api'

const route = useRoute()
const chapterId = ref(Number(route.params.chapterId))
const exerciseList = ref([])
const answers = reactive({})
const submitted = ref(false)
const submitting = ref(false)
const correctCount = ref(0)
const resultMap = reactive({})

const loadExercises = async () => {
  const res = await getExercisesByChapter(chapterId.value)
  if (res.data.code === 200) {
    exerciseList.value = res.data.data || []
    exerciseList.value.forEach(ex => {
      answers[ex.id] = ex.type === 2 ? [] : ''
    })
  }
}

const parseOptions = (options) => {
  try {
    const opts = typeof options === 'string' ? JSON.parse(options) : options
    if (Array.isArray(opts)) {
      return opts.map((text, i) => ({ key: String.fromCharCode(65 + i), text }))
    }
    return Object.entries(opts).map(([key, text]) => ({ key, text }))
  } catch {
    return []
  }
}

const TYPE_MAP = { 1: '单选', 2: '多选', 3: '判断', 4: '填空' }
const getTypeLabel = (type) => TYPE_MAP[type] || '未知'
const getTypeTag = (type) => {
  const map = { 1: '', 2: 'warning', 3: 'info', 4: 'success' }
  return map[type] || ''
}

const formatAnswer = (ans) => {
  if (Array.isArray(ans)) return ans.join(', ')
  return ans || '未作答'
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    let correct = 0
    for (const ex of exerciseList.value) {
      const userAnswer = formatAnswer(answers[ex.id])
      const isRight = userAnswer === ex.answer
      resultMap[ex.id] = isRight
      if (isRight) correct++

      await submitExercise({
        exerciseId: ex.id,
        selectedAnswer: userAnswer,
        isCorrect: isRight ? 1 : 0
      }).catch(() => {})
    }
    correctCount.value = correct
    submitted.value = true
  } finally {
    submitting.value = false
  }
}

const resetExercise = () => {
  submitted.value = false
  exerciseList.value.forEach(ex => {
    answers[ex.id] = ex.type === '多选' ? [] : ''
    delete resultMap[ex.id]
  })
  correctCount.value = 0
}

onMounted(() => {
  loadExercises()
})
</script>

<style scoped>
.page-container { padding: 20px; max-width: 900px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.exercise-item { padding: 16px 0; border-bottom: 1px solid #f0f0f0; }
.exercise-item:last-child { border-bottom: none; }
.exercise-header { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; }
.exercise-no {
  width: 28px; height: 28px; border-radius: 50%;
  background: #2D8CF0; color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-weight: 600; font-size: 14px;
}
.exercise-question { font-size: 15px; font-weight: 500; margin-bottom: 12px; line-height: 1.6; }
.option-radio, .option-checkbox { display: block; margin: 8px 0; }
.submit-area { padding: 24px 0; text-align: center; }
.answer-info { background: #f9f9f9; padding: 12px 16px; border-radius: 6px; font-size: 14px; }
.answer-info p { margin: 4px 0; }
.text-success { color: #67c23a; font-weight: 600; }
.text-danger { color: #f56c6c; font-weight: 600; }
.explanation { color: #909399; font-style: italic; }
.result-summary { text-align: center; margin-bottom: 20px; }
</style>
