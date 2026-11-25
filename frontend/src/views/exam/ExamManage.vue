<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="所属课程">
          <el-select v-model="searchForm.courseId" placeholder="全部" clearable filterable style="width: 200px">
            <el-option v-for="c in courseOptions" :key="c.id" :label="c.title" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="考试名称">
          <el-input v-model="searchForm.title" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="searchForm.courseId = null; searchForm.title = ''; loadData()">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card shadow="never">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增考试</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="考试名称" show-overflow-tooltip />
        <el-table-column prop="courseTitle" label="所属课程" show-overflow-tooltip />
        <el-table-column prop="duration" label="时长(分钟)" width="100" />
        <el-table-column prop="totalScore" label="总分" width="70" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="info">未开始</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">进行中</el-tag>
            <el-tag v-else type="danger">已结束</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="开始时间">
          <template #default="{ row }">{{ $formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="结束时间">
          <template #default="{ row }">{{ $formatTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link size="small" @click="handleManageQuestion(row)">题目</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference><el-button type="danger" link size="small">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-box">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
          :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData" @current-change="loadData" />
      </div>
    </el-card>

    <!-- 新增/编辑考试弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑考试' : '新增考试'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="考试名称" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="所属课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择" filterable style="width: 100%">
            <el-option v-for="c in courseOptions" :key="c.id" :label="c.title" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="考试时长" prop="duration">
          <el-input-number v-model="form.duration" :min="1" /> <span style="margin-left: 8px">分钟</span>
        </el-form-item>
        <el-form-item label="总分">
          <el-input-number v-model="form.totalScore" :min="1" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 150px">
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 考试题目管理弹窗 -->
    <el-dialog v-model="questionDialogVisible" :title="'考试题目 - ' + currentExam.title" width="900px" destroy-on-close>
      <div class="table-header">
        <div style="display:flex;gap:8px">
          <el-button type="primary" size="small" @click="handleAddQuestion"><el-icon><Plus /></el-icon>手动新增</el-button>
          <el-button type="success" size="small" @click="openBankPicker"><el-icon><FolderOpened /></el-icon>从题库选题</el-button>
          <el-button type="warning" size="small" @click="openRandomDialog"><el-icon><MagicStick /></el-icon>随机组卷</el-button>
        </div>
      </div>
      <el-table :data="questionList" stripe size="small">
        <el-table-column prop="sortOrder" label="序号" width="60" />
        <el-table-column prop="question" label="题目" show-overflow-tooltip />
        <el-table-column label="类型" width="70">
          <template #default="{ row }">
            <el-tag size="small" v-if="row.type === 1">单选</el-tag>
            <el-tag size="small" v-else-if="row.type === 2" type="warning">多选</el-tag>
            <el-tag size="small" v-else-if="row.type === 3" type="info">判断</el-tag>
            <el-tag size="small" v-else-if="row.type === 4" type="success">填空</el-tag>
            <el-tag size="small" v-else-if="row.type === 5" type="danger">简答</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="answer" label="答案" width="120" show-overflow-tooltip />
        <el-table-column prop="score" label="分值" width="60" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEditQuestion(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDeleteQuestion(row.id)">
              <template #reference><el-button type="danger" link size="small">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 新增/编辑题目弹窗 -->
    <el-dialog v-model="qFormVisible" :title="isEditQ ? '编辑题目' : '新增题目'" width="560px" append-to-body destroy-on-close>
      <el-form ref="qFormRef" :model="qForm" :rules="qRules" label-width="80px">
        <el-form-item label="题目类型">
          <el-radio-group v-model="qForm.type" @change="handleQTypeChange">
            <el-radio :value="1">单选</el-radio>
            <el-radio :value="2">多选</el-radio>
            <el-radio :value="3">判断</el-radio>
            <el-radio :value="4">填空</el-radio>
            <el-radio :value="5">简答</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="题目" prop="question">
          <el-input v-model="qForm.question" type="textarea" :rows="2" />
        </el-form-item>
        <!-- 单选/多选才需要输入选项 -->
        <el-form-item label="选项" v-if="qForm.type === 1 || qForm.type === 2">
          <el-input v-model="qForm.options" type="textarea" :rows="3" placeholder='JSON格式，例：["选项1","选项2","选项3","选项4"]' />
        </el-form-item>
        <!-- 判断题：选项固定 -->
        <el-form-item label="选项" v-if="qForm.type === 3">
          <el-text type="info">判断题选项固定：A. 正确  /  B. 错误</el-text>
        </el-form-item>
        <el-form-item label="正确答案" prop="answer">
          <el-radio-group v-if="qForm.type === 3" v-model="qForm.answer">
            <el-radio label="A">A. 正确</el-radio>
            <el-radio label="B">B. 错误</el-radio>
          </el-radio-group>
          <el-input v-else-if="qForm.type === 5" v-model="qForm.answer" type="textarea" :rows="3" placeholder="请输入参考答案（简答题需教师人工批改）" />
          <el-input v-else v-model="qForm.answer" :placeholder="qForm.type === 2 ? '多个答案用逗号分隔，如：A,C' : '请输入答案'" />
        </el-form-item>
        <el-form-item label="分值">
          <el-input-number v-model="qForm.score" :min="1" />
        </el-form-item>
        <el-form-item label="序号">
          <el-input-number v-model="qForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="qFormVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitQuestion">确定</el-button>
      </template>
    </el-dialog>

    <!-- 从题库选题弹窗 -->
    <el-dialog v-model="bankPickerVisible" title="从题库选题" width="850px" append-to-body destroy-on-close>
      <el-form :inline="true" style="margin-bottom:12px">
        <el-form-item label="题型">
          <el-select v-model="bankFilter.type" placeholder="全部" clearable style="width:100px">
            <el-option label="单选" :value="1" /><el-option label="多选" :value="2" />
            <el-option label="判断" :value="3" /><el-option label="填空" :value="4" />
            <el-option label="简答" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="loadBankList">查询</el-button></el-form-item>
      </el-form>
      <el-table :data="bankList" stripe size="small" max-height="400" @selection-change="bankSelChange">
        <el-table-column type="selection" width="40" />
        <el-table-column prop="question" label="题目" show-overflow-tooltip />
        <el-table-column label="题型" width="60">
          <template #default="{ row }">{{ {1:'单选',2:'多选',3:'判断',4:'填空',5:'简答'}[row.type] }}</template>
        </el-table-column>
        <el-table-column prop="answer" label="答案" width="70" show-overflow-tooltip />
        <el-table-column prop="score" label="分值" width="50" />
      </el-table>
      <template #footer>
        <span style="margin-right:auto;color:#999">已选 {{ bankSelected.length }} 题</span>
        <el-button @click="bankPickerVisible = false">取消</el-button>
        <el-button type="primary" @click="addFromBank" :disabled="bankSelected.length === 0">添加到试卷</el-button>
      </template>
    </el-dialog>

    <!-- 随机组卷弹窗 -->
    <el-dialog v-model="randomDialogVisible" title="随机组卷" width="450px" append-to-body destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="题型">
          <el-select v-model="randomParams.type" placeholder="全部(不限)" clearable>
            <el-option label="单选" :value="1" /><el-option label="多选" :value="2" />
            <el-option label="判断" :value="3" /><el-option label="填空" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="randomParams.difficulty" placeholder="全部(不限)" clearable>
            <el-option label="简单" :value="1" /><el-option label="中等" :value="2" /><el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="抽取数量">
          <el-input-number v-model="randomParams.count" :min="1" :max="50" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="randomDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doRandomPick">随机抽题并添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getExamList, addExam, updateExam, deleteExam, getCourseList,
  getExamQuestionsByExam, addExamQuestion, updateExamQuestion, deleteExamQuestion,
  getQuestionBankList, randomPickQuestions
} from '@/api'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const courseOptions = ref([])

// 考试题目
const questionDialogVisible = ref(false)
const currentExam = reactive({ id: null, title: '', courseId: null })
const questionList = ref([])
const qFormVisible = ref(false)
const isEditQ = ref(false)
const qFormRef = ref()

const searchForm = reactive({ courseId: null, title: '' })
const form = reactive({ id: null, title: '', courseId: null, duration: 60, totalScore: 100, startTime: null, endTime: null, status: 0 })
const rules = {
  title: [{ required: true, message: '请输入考试名称', trigger: 'blur' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  duration: [{ required: true, message: '请输入时长', trigger: 'blur' }]
}

const qForm = reactive({ id: null, examId: null, type: 1, question: '', options: '', answer: '', score: 5, sortOrder: 0 })
const qRules = {
  question: [{ required: true, message: '请输入题目', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入答案', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getExamList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.data.list; total.value = res.data.data.total
  } finally { loading.value = false }
}
async function loadCourses() {
  const res = await getCourseList({ pageNum: 1, pageSize: 100 })
  courseOptions.value = res.data.data.list || []
}

function handleAdd() { isEdit.value = false; Object.assign(form, { id: null, title: '', courseId: null, duration: 60, totalScore: 100, startTime: null, endTime: null, status: 0 }); dialogVisible.value = true }
function handleEdit(row) { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }
async function handleSubmit() {
  try { await formRef.value.validate() } catch { return }
  isEdit.value ? await updateExam(form) : await addExam(form)
  ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
  dialogVisible.value = false; loadData()
}
async function handleDelete(id) { await deleteExam(id); ElMessage.success('删除成功'); loadData() }

// 题目管理
async function handleManageQuestion(row) {
  currentExam.id = row.id; currentExam.title = row.title; currentExam.courseId = row.courseId
  const res = await getExamQuestionsByExam(row.id)
  questionList.value = res.data.data || []
  questionDialogVisible.value = true
}
function handleAddQuestion() {
  isEditQ.value = false
  Object.assign(qForm, { id: null, examId: currentExam.id, type: 1, question: '', options: '', answer: '', score: 5, sortOrder: 0 })
  qFormVisible.value = true
}
function handleEditQuestion(row) { isEditQ.value = true; Object.assign(qForm, row); qFormVisible.value = true }
// 题型切换时自动设置默认选项（判断题固定，填空/简答清空）
function handleQTypeChange(val) {
  if (val === 3) {
    qForm.options = '["正确","错误"]'
  } else if (val === 4 || val === 5) {
    qForm.options = ''
  }
}
async function handleSubmitQuestion() {
  try { await qFormRef.value.validate() } catch { return }
  isEditQ.value ? await updateExamQuestion(qForm) : await addExamQuestion(qForm)
  ElMessage.success(isEditQ.value ? '更新成功' : '新增成功')
  qFormVisible.value = false
  // 刷新题目列表
  const res = await getExamQuestionsByExam(currentExam.id)
  questionList.value = res.data.data || []
}
async function handleDeleteQuestion(id) {
  await deleteExamQuestion(id); ElMessage.success('删除成功')
  const res = await getExamQuestionsByExam(currentExam.id)
  questionList.value = res.data.data || []
}

// ===== 题库选题 =====
const bankPickerVisible = ref(false)
const bankList = ref([])
const bankSelected = ref([])
const bankFilter = reactive({ type: null })

function openBankPicker() { bankFilter.type = null; loadBankList(); bankPickerVisible.value = true }
async function loadBankList() {
  const res = await getQuestionBankList({ pageNum: 1, pageSize: 200, type: bankFilter.type })
  bankList.value = res.data.data.list || []
}
function bankSelChange(val) { bankSelected.value = val }
async function addFromBank() {
  let sortBase = questionList.value.length
  for (const q of bankSelected.value) {
    await addExamQuestion({ examId: currentExam.id, type: q.type, question: q.question, options: q.options, answer: q.answer, score: q.score, sortOrder: ++sortBase })
  }
  ElMessage.success(`成功添加 ${bankSelected.value.length} 道题`)
  bankPickerVisible.value = false
  const res = await getExamQuestionsByExam(currentExam.id)
  questionList.value = res.data.data || []
}

// ===== 随机组卷 =====
const randomDialogVisible = ref(false)
const randomParams = reactive({ type: null, difficulty: null, count: 10 })

function openRandomDialog() { Object.assign(randomParams, { type: null, difficulty: null, count: 10 }); randomDialogVisible.value = true }
async function doRandomPick() {
  const res = await randomPickQuestions({ ...randomParams, courseId: currentExam.courseId || null })
  if (res.data.code === 200) {
    const picked = res.data.data || []
    if (picked.length === 0) { ElMessage.warning('题库中没有符合条件的试题'); return }
    let sortBase = questionList.value.length
    for (const q of picked) {
      await addExamQuestion({ examId: currentExam.id, type: q.type, question: q.question, options: q.options, answer: q.answer, score: q.score, sortOrder: ++sortBase })
    }
    ElMessage.success(`随机抽取并添加了 ${picked.length} 道题`)
    randomDialogVisible.value = false
    const r2 = await getExamQuestionsByExam(currentExam.id)
    questionList.value = r2.data.data || []
  }
}

onMounted(() => { loadData(); loadCourses() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding-bottom: 0; }
.table-header { display: flex; justify-content: space-between; margin-bottom: 12px; }
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
