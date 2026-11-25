<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="所属课程">
          <el-select v-model="searchForm.courseId" placeholder="全部" clearable filterable style="width: 180px">
            <el-option v-for="c in courseOptions" :key="c.id" :label="c.title" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题型">
          <el-select v-model="searchForm.type" placeholder="全部" clearable style="width: 120px">
            <el-option label="单选" :value="1" /><el-option label="多选" :value="2" />
            <el-option label="判断" :value="3" /><el-option label="填空" :value="4" />
            <el-option label="简答" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目">
          <el-input v-model="searchForm.question" placeholder="关键字" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="searchForm.courseId = null; searchForm.type = null; searchForm.question = ''; loadData()">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card shadow="never">
      <div class="table-header">
        <div style="display:flex;gap:8px">
          <el-button type="primary" @click="openDialog(null)"><el-icon><Plus /></el-icon>新增试题</el-button>
          <el-button type="success" @click="importDialogVisible = true"><el-icon><Upload /></el-icon>导入试题</el-button>
          <el-button @click="downloadTemplate"><el-icon><Download /></el-icon>下载模板</el-button>
        </div>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="question" label="题目" show-overflow-tooltip min-width="200" />
        <el-table-column prop="courseTitle" label="所属课程" width="130" show-overflow-tooltip />
        <el-table-column label="题型" width="70">
          <template #default="{ row }">
            <el-tag size="small" :type="typeTagMap[row.type]?.type">{{ typeTagMap[row.type]?.label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="answer" label="答案" width="80" show-overflow-tooltip />
        <el-table-column label="难度" width="70">
          <template #default="{ row }">
            <el-tag size="small" :type="['','success','warning','danger'][row.difficulty]">{{ ['','简单','中等','困难'][row.difficulty] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分值" width="60" />
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑试题' : '新增试题'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="所属课程">
          <el-select v-model="form.courseId" placeholder="请选择" filterable clearable style="width: 100%">
            <el-option v-for="c in courseOptions" :key="c.id" :label="c.title" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">单选</el-radio><el-radio :value="2">多选</el-radio>
            <el-radio :value="3">判断</el-radio><el-radio :value="4">填空</el-radio>
            <el-radio :value="5">简答</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="题目" prop="question">
          <el-input v-model="form.question" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="选项" v-if="form.type === 1 || form.type === 2">
          <el-input v-model="form.options" type="textarea" :rows="3" placeholder='JSON数组，如: ["选项A","选项B","选项C","选项D"]' />
        </el-form-item>
        <el-form-item label="选项" v-if="form.type === 3">
          <span style="color:#999">判断题选项固定为：A.正确 B.错误</span>
        </el-form-item>
        <el-form-item label="答案" prop="answer">
          <el-input v-model="form.answer" :placeholder="form.type === 5 ? '简答题参考答案' : '如: A 或 AB'" />
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="form.explanation" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="分值">
          <el-input-number v-model="form.score" :min="1" />
        </el-form-item>
        <el-form-item label="难度">
          <el-radio-group v-model="form.difficulty">
            <el-radio :value="1">简单</el-radio><el-radio :value="2">中等</el-radio><el-radio :value="3">困难</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 导入弹窗 -->
    <el-dialog v-model="importDialogVisible" title="导入试题" width="600px" destroy-on-close>
      <el-alert title="请先下载模板，按模板格式填写后粘贴JSON内容导入" type="info" :closable="false" style="margin-bottom:16px" />
      <el-form label-width="80px">
        <el-form-item label="所属课程">
          <el-select v-model="importCourseId" placeholder="选择课程(可选)" filterable clearable style="width: 100%">
            <el-option v-for="c in courseOptions" :key="c.id" :label="c.title" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="JSON数据">
          <el-input v-model="importJson" type="textarea" :rows="12" placeholder="粘贴JSON数组，格式参考下载的模板文件" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleImport">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getQuestionBankList, addQuestionBank, updateQuestionBank, deleteQuestionBank, importQuestionBank, getCourseList } from '@/api'

const typeTagMap = {
  1: { label: '单选', type: '' },
  2: { label: '多选', type: 'warning' },
  3: { label: '判断', type: 'info' },
  4: { label: '填空', type: 'success' },
  5: { label: '简答', type: 'danger' }
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const courseOptions = ref([])

const searchForm = reactive({ courseId: null, type: null, question: '' })
const form = reactive({ id: null, courseId: null, type: 1, question: '', options: '', answer: '', explanation: '', score: 5, difficulty: 1 })
const rules = {
  type: [{ required: true, message: '请选择题型', trigger: 'change' }],
  question: [{ required: true, message: '请输入题目', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入答案', trigger: 'blur' }]
}

// 导入
const importDialogVisible = ref(false)
const importCourseId = ref(null)
const importJson = ref('')

async function loadData() {
  loading.value = true
  try {
    const res = await getQuestionBankList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.data.list; total.value = res.data.data.total
  } finally { loading.value = false }
}

async function loadCourses() {
  const res = await getCourseList({ pageNum: 1, pageSize: 100 })
  courseOptions.value = res.data.data.list || []
}

function openDialog(row) {
  isEdit.value = !!row
  if (row) Object.assign(form, row)
  else Object.assign(form, { id: null, courseId: null, type: 1, question: '', options: '', answer: '', explanation: '', score: 5, difficulty: 1 })
  dialogVisible.value = true
}

async function handleSubmit() {
  try { await formRef.value.validate() } catch { return }
  const fn = isEdit.value ? updateQuestionBank : addQuestionBank
  const res = await fn(form)
  if (res.data.code === 200) {
    ElMessage.success(res.data.message)
    dialogVisible.value = false; loadData()
  } else ElMessage.error(res.data.message)
}

async function handleDelete(id) {
  await deleteQuestionBank(id); ElMessage.success('删除成功'); loadData()
}

async function handleImport() {
  let list
  try { list = JSON.parse(importJson.value) } catch { ElMessage.error('JSON格式错误'); return }
  if (!Array.isArray(list) || list.length === 0) { ElMessage.error('数据为空或格式不正确'); return }
  if (importCourseId.value) list.forEach(item => item.courseId = importCourseId.value)
  const res = await importQuestionBank(list)
  if (res.data.code === 200) {
    ElMessage.success(res.data.message)
    importDialogVisible.value = false; importJson.value = ''; loadData()
  } else ElMessage.error(res.data.message)
}

function downloadTemplate() {
  const template = [
    { type: 1, question: "Java是哪一年发布的？", options: '["1990年","1995年","2000年","2005年"]', answer: "B", explanation: "Java由Sun公司在1995年正式发布", score: 5, difficulty: 1 },
    { type: 2, question: "以下哪些是Java的基本数据类型？", options: '["int","String","boolean","double"]', answer: "ACD", explanation: "String是引用类型，不是基本数据类型", score: 5, difficulty: 2 },
    { type: 3, question: "Java是一种面向对象的编程语言", options: '["正确","错误"]', answer: "A", explanation: "Java确实是面向对象的编程语言", score: 3, difficulty: 1 },
    { type: 4, question: "Java中用于定义常量的关键字是____", options: null, answer: "final", explanation: "final关键字用于定义常量", score: 3, difficulty: 1 },
    { type: 5, question: "请简述Java中抽象类和接口的区别", options: null, answer: "抽象类可以有构造方法和成员变量，接口不能有构造方法；抽象类单继承，接口可多实现；抽象类可以有普通方法，接口方法默认为抽象方法（Java8后可有default方法）。", explanation: "", score: 10, difficulty: 3 }
  ]
  const blob = new Blob([JSON.stringify(template, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = '试题导入模板.json'; a.click()
  URL.revokeObjectURL(url)
}

onMounted(() => { loadData(); loadCourses() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding-bottom: 0; }
.table-header { display: flex; justify-content: space-between; margin-bottom: 12px; }
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
