<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="视频">
          <el-select v-model="searchForm.videoId" placeholder="全部视频" clearable filterable style="width: 200px">
            <el-option v-for="v in videoOptions" :key="v.id" :label="v.title" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容">
          <el-input v-model="searchForm.question" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="searchForm.videoId = null; searchForm.question = ''; loadData()">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card shadow="never">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增视频测试题</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="question" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="videoTitle" label="所属视频" show-overflow-tooltip />
        <el-table-column label="触发时间" width="90">
          <template #default="{ row }">{{ formatDur(row.triggerTime) }}</template>
        </el-table-column>
        <el-table-column label="题目类型" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.type === 1">单选</el-tag>
            <el-tag v-else-if="row.type === 2" type="warning">多选</el-tag>
            <el-tag v-else type="info">判断</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="answer" label="正确答案" width="90" />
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑视频测试题' : '新增视频测试题'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="所属视频" prop="videoId">
          <el-select v-model="form.videoId" placeholder="请选择" filterable style="width: 100%">
            <el-option v-for="v in videoOptions" :key="v.id" :label="v.title" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="触发时间" prop="triggerTime">
          <el-input-number v-model="form.triggerTime" :min="0" :max="selectedVideoDuration" placeholder="秒" />
          <span style="margin-left: 8px; color: #999">秒<template v-if="selectedVideoDuration > 0">（视频时长 {{ selectedVideoDuration }} 秒）</template></span>
        </el-form-item>
        <el-form-item label="题目类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">单选</el-radio>
            <el-radio :value="2">多选</el-radio>
            <el-radio :value="3">判断</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="题目内容" prop="question">
          <el-input v-model="form.question" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="选项">
          <el-input v-model="form.options" type="textarea" :rows="3" placeholder='JSON格式，如: ["A.选项1","B.选项2","C.选项3","D.选项4"]' />
        </el-form-item>
        <el-form-item label="正确答案" prop="answer">
          <el-input v-model="form.answer" placeholder="如: A 或 AB" />
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="form.explanation" type="textarea" :rows="2" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getVideoQuizList, addVideoQuiz, updateVideoQuiz, deleteVideoQuiz, getAllVideos } from '@/api'
import { formatDuration } from '@/utils/time'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const videoOptions = ref([])

const searchForm = reactive({ videoId: null, question: '' })
const form = reactive({ id: null, videoId: null, triggerTime: 0, type: 1, question: '', options: '', answer: '', explanation: '' })
const selectedVideoDuration = computed(() => {
  const v = videoOptions.value.find(v => v.id === form.videoId)
  return v?.duration || 0
})

const rules = {
  videoId: [{ required: true, message: '请选择视频', trigger: 'change' }],
  triggerTime: [
    { required: true, message: '请输入触发时间', trigger: 'blur' },
    { validator: (rule, value, callback) => {
        if (selectedVideoDuration.value > 0 && value > selectedVideoDuration.value) {
          callback(new Error(`触发时间不能超过视频时长 ${selectedVideoDuration.value} 秒`))
        } else { callback() }
      }, trigger: 'blur' }
  ],
  question: [{ required: true, message: '请输入题目', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入答案', trigger: 'blur' }]
}

function formatDur(s) { return formatDuration(s) }

async function loadData() {
  loading.value = true
  try {
    const res = await getVideoQuizList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.data.list; total.value = res.data.data.total
  } finally { loading.value = false }
}

async function loadVideos() {
  const res = await getAllVideos()
  videoOptions.value = res.data.data || []
}

function handleAdd() { isEdit.value = false; Object.assign(form, { id: null, videoId: null, triggerTime: 0, type: 1, question: '', options: '', answer: '', explanation: '' }); dialogVisible.value = true }
function handleEdit(row) { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }

async function handleSubmit() {
  try { await formRef.value.validate() } catch { return }
  isEdit.value ? await updateVideoQuiz(form) : await addVideoQuiz(form)
  ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
  dialogVisible.value = false; loadData()
}
async function handleDelete(id) { await deleteVideoQuiz(id); ElMessage.success('删除成功'); loadData() }

onMounted(() => { loadData(); loadVideos() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding-bottom: 0; }
.table-header { display: flex; justify-content: space-between; margin-bottom: 12px; }
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
