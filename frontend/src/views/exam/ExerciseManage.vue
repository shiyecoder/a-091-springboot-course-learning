<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="所属章节">
          <el-select v-model="searchForm.chapterId" placeholder="全部" clearable filterable style="width: 200px">
            <el-option v-for="c in chapterOptions" :key="c.id" :label="c.title" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容">
          <el-input v-model="searchForm.question" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="searchForm.chapterId = null; searchForm.question = ''; loadData()">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card shadow="never">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增练习题</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="question" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="chapterTitle" label="所属章节" show-overflow-tooltip />
        <el-table-column label="题目类型" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.type === 1">单选</el-tag>
            <el-tag v-else-if="row.type === 2" type="warning">多选</el-tag>
            <el-tag v-else-if="row.type === 3" type="info">判断</el-tag>
            <el-tag v-else type="success">填空</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="answer" label="正确答案" width="100" />
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑练习题' : '新增练习题'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="所属章节" prop="chapterId">
          <el-select v-model="form.chapterId" placeholder="请选择" filterable style="width: 100%">
            <el-option v-for="c in chapterOptions" :key="c.id" :label="c.title" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">单选</el-radio>
            <el-radio :value="2">多选</el-radio>
            <el-radio :value="3">判断</el-radio>
            <el-radio :value="4">填空</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="题目内容" prop="question">
          <el-input v-model="form.question" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="选项" v-if="form.type !== 4">
          <el-input v-model="form.options" type="textarea" :rows="3" placeholder='JSON格式，如: ["A.选项1","B.选项2","C.选项3","D.选项4"]' />
        </el-form-item>
        <el-form-item label="正确答案" prop="answer">
          <el-input v-model="form.answer" />
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="form.explanation" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getExerciseList, addExercise, updateExercise, deleteExercise, getChapterList } from '@/api'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const chapterOptions = ref([])

const searchForm = reactive({ chapterId: null, question: '' })
const form = reactive({ id: null, chapterId: null, type: 1, question: '', options: '', answer: '', explanation: '', sortOrder: 0 })
const rules = {
  chapterId: [{ required: true, message: '请选择章节', trigger: 'change' }],
  question: [{ required: true, message: '请输入题目', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入答案', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getExerciseList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.data.list; total.value = res.data.data.total
  } finally { loading.value = false }
}

async function loadChapters() {
  const res = await getChapterList({ pageNum: 1, pageSize: 200 })
  chapterOptions.value = res.data.data.list || []
}

function handleAdd() { isEdit.value = false; Object.assign(form, { id: null, chapterId: null, type: 1, question: '', options: '', answer: '', explanation: '', sortOrder: 0 }); dialogVisible.value = true }
function handleEdit(row) { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }

async function handleSubmit() {
  try { await formRef.value.validate() } catch { return }
  isEdit.value ? await updateExercise(form) : await addExercise(form)
  ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
  dialogVisible.value = false; loadData()
}
async function handleDelete(id) { await deleteExercise(id); ElMessage.success('删除成功'); loadData() }

onMounted(() => { loadData(); loadChapters() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding-bottom: 0; }
.table-header { display: flex; justify-content: space-between; margin-bottom: 12px; }
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
