<template>
  <div class="video-player-page">
    <div class="player-main">
      <!-- 视频播放器区域 -->
      <div class="player-wrapper" ref="playerWrapper">
        <video ref="videoEl" class="video-js vjs-default-skin vjs-big-play-centered" />
        <!-- 缓冲加载蒙层 -->
        <div class="buffering-overlay" v-if="isBuffering">
          <div class="buffering-content">
            <div class="buffering-spinner"></div>
            <p>视频加载中，请稍候...</p>
            <p class="buffering-tip" v-if="bufferPercent > 0">{{ bufferPercent }}%</p>
          </div>
        </div>
        <!-- 弹幕层 -->
        <div class="danmaku-layer" v-show="danmakuEnabled" ref="danmakuLayer"></div>
        <!-- 测试题弹出层 -->
        <div class="quiz-overlay" v-if="currentQuiz">
          <div class="quiz-panel">
            <h3><el-icon><QuestionFilled /></el-icon> 视频测试题</h3>
            <p class="quiz-question">{{ currentQuiz.question }}</p>
            <div class="quiz-options">
              <div
                v-for="(opt, idx) in parsedOptions"
                :key="idx"
                :class="['quiz-option', { selected: selectedAnswer === opt.key, correct: showResult && opt.key === currentQuiz.answer, wrong: showResult && selectedAnswer === opt.key && opt.key !== currentQuiz.answer }]"
                @click="selectAnswer(opt.key)"
              >
                <span class="opt-key">{{ opt.key }}</span>
                <span class="opt-text">{{ opt.text }}</span>
              </div>
            </div>
            <div class="quiz-actions">
              <el-button type="primary" @click="submitQuizAnswer" :disabled="!selectedAnswer || showResult">提交答案</el-button>
              <p v-if="showResult && isCorrect" class="result-correct">
                <el-icon><CircleCheck /></el-icon> 回答正确！
                <span v-if="currentQuiz.explanation" class="explanation">解析：{{ currentQuiz.explanation }}</span>
              </p>
              <p v-if="showResult && !isCorrect" class="result-wrong">
                <el-icon><CircleClose /></el-icon> 回答错误，请重新作答
              </p>
            </div>
          </div>
        </div>
      </div>
      <!-- 控制栏 -->
      <div class="control-bar">
        <div class="danmaku-input-area">
          <el-switch v-model="danmakuEnabled" active-text="弹幕" inactive-text="" size="small" />
          <el-input
            v-model="danmakuText"
            placeholder="发送弹幕..."
            size="small"
            style="width: 300px"
            maxlength="100"
            @keyup.enter="sendDanmaku"
          />
          <el-color-picker v-model="danmakuColor" size="small" />
          <el-button type="primary" size="small" @click="sendDanmaku">发送</el-button>
        </div>
      </div>
    </div>
    <!-- 右侧信息 -->
    <div class="player-sidebar">
      <el-card class="video-info-card">
        <h3>{{ videoInfo.title }}</h3>
        <p class="video-meta">
          <span><el-icon><Clock /></el-icon> {{ $formatDuration(videoInfo.duration) }}</span>
        </p>
      </el-card>
      <el-card class="quiz-list-card" style="margin-top:12px" v-if="quizList.length">
        <template #header><span style="font-weight:600">测试题时间点</span></template>
        <div class="quiz-timeline">
          <div v-for="q in quizList" :key="q.id" class="quiz-timeline-item" @click="seekTo(q.triggerTime)">
            <el-icon><Flag /></el-icon>
            <span>{{ $formatDuration(q.triggerTime) }}</span>
            <span class="quiz-brief">{{ q.question.substring(0, 20) }}...</span>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed, nextTick, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import videojs from 'video.js'
import 'video.js/dist/video-js.css'
import { getVideoById, getDanmakuByVideo, getVideoQuizByVideo, submitQuizAnswer as apiSubmitQuizAnswer, updateProgress } from '@/api'

const route = useRoute()
const videoId = ref(Number(route.params.id))

const videoEl = ref(null)
const danmakuLayer = ref(null)
const playerWrapper = ref(null)

let player = null
let ws = null
let danmakuTimer = null

const videoInfo = ref({})
const danmakuList = ref([])
const quizList = ref([])
const danmakuEnabled = ref(true)
const danmakuText = ref('')
const danmakuColor = ref('#FFFFFF')

// 缓冲状态
const isBuffering = ref(true)
const bufferPercent = ref(0)

// 测试题相关
const currentQuiz = ref(null)
const selectedAnswer = ref('')
const showResult = ref(false)
const isCorrect = ref(false)
const completedQuizIds = ref(new Set())

const parsedOptions = computed(() => {
  if (!currentQuiz.value) return []
  try {
    const opts = typeof currentQuiz.value.options === 'string'
      ? JSON.parse(currentQuiz.value.options)
      : currentQuiz.value.options
    if (Array.isArray(opts)) {
      return opts.map((text, i) => ({ key: String.fromCharCode(65 + i), text }))
    }
    return Object.entries(opts).map(([key, text]) => ({ key, text }))
  } catch {
    return []
  }
})

const loadVideo = async () => {
  const res = await getVideoById(videoId.value)
  if (res.data.code === 200) {
    videoInfo.value = res.data.data
    initPlayer()
  }
}

const loadDanmaku = async () => {
  const res = await getDanmakuByVideo(videoId.value)
  if (res.data.code === 200) danmakuList.value = res.data.data || []
}

const loadQuiz = async () => {
  const res = await getVideoQuizByVideo(videoId.value)
  if (res.data.code === 200) {
    quizList.value = (res.data.data || []).sort((a, b) => a.triggerTime - b.triggerTime)
  }
}

const initPlayer = () => {
  nextTick(() => {
    // 视频URL转换为静态资源路径，走Spring Boot原生静态资源服务（完美支持Range请求和大文件）
    let videoSrc = videoInfo.value.url || ''
    // 将 /api/file/preview/xxx 转为 /files/xxx，走静态资源映射
    if (videoSrc.startsWith('/api/file/preview/')) {
      videoSrc = '/files/' + videoSrc.substring('/api/file/preview/'.length)
    }
    // 直连后端，绕过Vite代理
    if (videoSrc && !videoSrc.startsWith('http')) {
      videoSrc = 'http://localhost:8081' + videoSrc
    }
    isBuffering.value = true
    bufferPercent.value = 0

    player = videojs(videoEl.value, {
      controls: true,
      autoplay: false,
      preload: 'auto',
      fluid: true,
      playbackRates: [0.5, 1, 1.5, 2],
      sources: videoSrc ? [{ src: videoSrc, type: 'video/mp4' }] : []
    })

    // 视频元数据加载完成，隐藏缓冲加载层
    player.on('loadedmetadata', () => {
      isBuffering.value = false
    })
    // 可以播放时也隐藏
    player.on('canplay', () => {
      isBuffering.value = false
    })
    // 播放中缓冲（网络慢）
    player.on('waiting', () => {
      isBuffering.value = true
    })
    player.on('playing', () => {
      isBuffering.value = false
    })
    // 加载进度
    player.on('progress', () => {
      if (!player || !player.buffered() || player.buffered().length === 0) return
      const duration = player.duration()
      if (duration > 0) {
        const buffered = player.buffered().end(player.buffered().length - 1)
        bufferPercent.value = Math.round((buffered / duration) * 100)
      }
    })
    // 加载失败时提示
    player.on('error', () => {
      isBuffering.value = false
      ElMessage.error('视频加载失败，请刷新重试')
    })

    player.on('timeupdate', handleTimeUpdate)
    player.on('pause', () => saveProgress())
    player.on('ended', () => saveProgress())

    // 弹幕定时器
    danmakuTimer = setInterval(renderDanmaku, 500)
  })
}

let lastCheckedTime = -1
const handleTimeUpdate = () => {
  if (!player) return
  const currentTime = Math.floor(player.currentTime())
  if (currentTime === lastCheckedTime) return
  lastCheckedTime = currentTime

  // 检查是否到达测试题时间点
  for (const quiz of quizList.value) {
    if (Math.abs(quiz.triggerTime - currentTime) < 1 && !completedQuizIds.value.has(quiz.id)) {
      player.pause()
      currentQuiz.value = quiz
      selectedAnswer.value = ''
      showResult.value = false
      isCorrect.value = false
      break
    }
  }
}

const selectAnswer = (key) => {
  if (showResult.value && isCorrect.value) return
  selectedAnswer.value = key
  if (showResult.value) showResult.value = false
}

const submitQuizAnswer = async () => {
  if (!selectedAnswer.value) return
  showResult.value = true
  isCorrect.value = selectedAnswer.value === currentQuiz.value.answer

  // 提交答题记录
  await apiSubmitQuizAnswer({
    quizId: currentQuiz.value.id,
    selectedAnswer: selectedAnswer.value,
    isCorrect: isCorrect.value ? 1 : 0
  })

  if (isCorrect.value) {
    completedQuizIds.value.add(currentQuiz.value.id)
    setTimeout(() => {
      currentQuiz.value = null
      player.play()
    }, 2000)
  } else {
    // 错误时允许重答
    setTimeout(() => {
      showResult.value = false
      selectedAnswer.value = ''
    }, 1500)
  }
}

const seekTo = (time) => {
  if (player) player.currentTime(time)
}

// ========= 弹幕系统 =========
const initWebSocket = () => {
  const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
  const wsUrl = `${protocol}://localhost:8081/ws/danmaku/${videoId.value}`
  ws = new WebSocket(wsUrl)
  ws.onmessage = (event) => {
    try {
      const data = JSON.parse(event.data)
      danmakuList.value.push(data)
      if (danmakuEnabled.value) spawnDanmakuEl(data.content, data.color || '#fff')
    } catch {}
  }
  ws.onerror = () => {}
  ws.onclose = () => {}
}

const sendDanmaku = () => {
  if (!danmakuText.value.trim()) return
  if (!player) return
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  const data = {
    videoId: videoId.value,
    userId: userInfo.id,
    content: danmakuText.value.trim(),
    videoTime: Math.floor(player.currentTime()),
    color: danmakuColor.value || '#FFFFFF'
  }
  if (ws && ws.readyState === WebSocket.OPEN) {
    ws.send(JSON.stringify(data))
  }
  danmakuText.value = ''
}

let lastRenderTime = -1
const renderDanmaku = () => {
  if (!player || !danmakuEnabled.value) return
  const currentTime = Math.floor(player.currentTime())
  if (currentTime === lastRenderTime) return
  lastRenderTime = currentTime

  const matching = danmakuList.value.filter(d => Math.abs(d.videoTime - currentTime) < 1)
  matching.forEach(d => {
    spawnDanmakuEl(d.content, d.color || '#fff')
  })
}

const spawnDanmakuEl = (text, color) => {
  if (!danmakuLayer.value) return
  const el = document.createElement('div')
  el.className = 'danmaku-item'
  el.textContent = text
  el.style.color = color
  el.style.top = Math.random() * 80 + '%'
  danmakuLayer.value.appendChild(el)
  setTimeout(() => el.remove(), 8000)
}

const saveProgress = async () => {
  if (!player) return
  await updateProgress({
    videoId: videoId.value,
    courseId: videoInfo.value.courseId,
    lastPosition: Math.floor(player.currentTime()),
    totalDuration: Math.floor(player.duration() || 0)
  }).catch(() => {})
}

onMounted(() => {
  loadVideo()
  loadDanmaku()
  loadQuiz()
  initWebSocket()
})

onBeforeUnmount(() => {
  saveProgress()
  if (player) { player.dispose(); player = null }
  if (ws) { ws.close(); ws = null }
  if (danmakuTimer) { clearInterval(danmakuTimer); danmakuTimer = null }
})
</script>

<style scoped>
.video-player-page {
  display: flex;
  gap: 16px;
  padding: 20px;
  min-height: calc(100vh - 120px);
}
.player-main { flex: 1; }
.player-sidebar { width: 300px; flex-shrink: 0; }
.player-wrapper { position: relative; background: #000; border-radius: 8px; overflow: hidden; }
.buffering-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.75);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 15;
}
.buffering-content {
  text-align: center;
  color: #fff;
}
.buffering-content p {
  margin: 12px 0 0 0;
  font-size: 14px;
}
.buffering-tip {
  color: #409EFF;
  font-size: 13px !important;
}
.buffering-spinner {
  width: 48px; height: 48px;
  margin: 0 auto;
  border: 4px solid rgba(255,255,255,0.3);
  border-top: 4px solid #409EFF;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to { transform: rotate(360deg); }
}
.danmaku-layer {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 40px;
  pointer-events: none;
  overflow: hidden;
  z-index: 10;
}
:deep(.danmaku-item) {
  position: absolute;
  right: -100%;
  white-space: nowrap;
  font-size: 16px;
  font-weight: bold;
  text-shadow: 1px 1px 2px rgba(0,0,0,0.8);
  animation: danmaku-scroll 8s linear forwards;
}
@keyframes danmaku-scroll {
  from { right: -100%; }
  to { right: 120%; }
}
.quiz-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 20;
}
.quiz-panel {
  background: #fff;
  border-radius: 12px;
  padding: 28px 32px;
  max-width: 520px;
  width: 90%;
}
.quiz-panel h3 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 16px 0;
  color: #2D8CF0;
}
.quiz-question {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 16px;
  line-height: 1.5;
}
.quiz-options { display: flex; flex-direction: column; gap: 10px; }
.quiz-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 16px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.quiz-option:hover { border-color: #2D8CF0; background: #f0f7ff; }
.quiz-option.selected { border-color: #2D8CF0; background: #e6f0ff; }
.quiz-option.correct { border-color: #67c23a; background: #f0f9eb; }
.quiz-option.wrong { border-color: #f56c6c; background: #fef0f0; }
.opt-key {
  width: 28px; height: 28px;
  border-radius: 50%;
  background: #f0f2f5;
  display: flex; align-items: center; justify-content: center;
  font-weight: 600; font-size: 14px; flex-shrink: 0;
}
.quiz-actions { margin-top: 20px; }
.result-correct { color: #67c23a; display: flex; align-items: center; gap: 6px; margin-top: 12px; }
.result-wrong { color: #f56c6c; display: flex; align-items: center; gap: 6px; margin-top: 12px; }
.explanation { color: #909399; font-size: 13px; margin-left: 8px; }
.control-bar {
  padding: 12px 0;
}
.danmaku-input-area {
  display: flex;
  align-items: center;
  gap: 10px;
}
.video-info-card h3 { margin: 0 0 8px 0; font-size: 16px; }
.video-meta { color: #999; font-size: 13px; display: flex; align-items: center; gap: 4px; }
.quiz-timeline-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  transition: background 0.2s;
}
.quiz-timeline-item:hover { background: #f5f7fa; }
.quiz-brief { color: #999; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; flex: 1; }
</style>
