<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="视频">
          <el-select v-model="searchForm.videoId" placeholder="全部视频" clearable filterable style="width: 200px">
            <el-option v-for="v in videoOptions" :key="v.id" :label="v.title" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="searchForm.content" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="searchForm.videoId = null; searchForm.content = ''; loadData()">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card shadow="never">
      <div class="table-header">
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          <el-icon><Delete /></el-icon>批量删除 ({{ selectedIds.length }})
        </el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="content" label="弹幕内容" show-overflow-tooltip />
        <el-table-column prop="videoTitle" label="所属视频" show-overflow-tooltip />
        <el-table-column prop="userName" label="发送者" />
        <el-table-column label="视频时间" width="90">
          <template #default="{ row }">{{ formatDur(row.videoTime) }}</template>
        </el-table-column>
        <el-table-column label="颜色" width="80">
          <template #default="{ row }">
            <span style="display:inline-flex;align-items:center;gap:4px">
              <span :style="{ display:'inline-block', width:'16px', height:'16px', borderRadius:'3px', background: row.color, border:'1px solid #ddd' }"></span>
              {{ row.color }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="发送时间">
          <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDanmakuList, deleteDanmaku, batchDeleteDanmaku, getAllVideos } from '@/api'
import { formatDuration } from '@/utils/time'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const selectedIds = ref([])
const videoOptions = ref([])
const searchForm = reactive({ videoId: null, content: '' })

function formatDur(s) { return formatDuration(s) }

async function loadData() {
  loading.value = true
  try {
    const res = await getDanmakuList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.data.list; total.value = res.data.data.total
  } finally { loading.value = false }
}

async function loadVideos() {
  const res = await getAllVideos()
  videoOptions.value = res.data.data.list || []
}

function handleSelectionChange(rows) { selectedIds.value = rows.map(r => r.id) }

async function handleDelete(id) { await deleteDanmaku(id); ElMessage.success('删除成功'); loadData() }

async function handleBatchDelete() {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 条弹幕？`, '批量删除')
  await batchDeleteDanmaku(selectedIds.value)
  ElMessage.success('批量删除成功')
  loadData()
}

onMounted(() => { loadData(); loadVideos() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding-bottom: 0; }
.table-header { display: flex; justify-content: space-between; margin-bottom: 12px; }
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
