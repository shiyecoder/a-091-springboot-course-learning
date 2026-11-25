<template>
  <div class="login-container">
    <!-- 左侧品牌区域 -->
    <div class="brand-panel">
      <div class="brand-content">
        <div class="brand-logo">
          <div class="logo-icon">
            <svg viewBox="0 0 48 48" fill="none"><path d="M24 4L4 16l20 12 20-12L24 4z" fill="rgba(255,255,255,0.9)"/><path d="M4 16v16l20 12V32L4 16z" fill="rgba(255,255,255,0.6)"/><path d="M44 16v16L24 44V32l20-16z" fill="rgba(255,255,255,0.4)"/></svg>
          </div>
          <h1 class="brand-name">在线课程学习平台</h1>
        </div>
        <p class="brand-desc">基于多模态交互的在线学习系统</p>
        <div class="feature-list">
          <div class="feature-item">
            <div class="feature-dot"></div>
            <span>实时弹幕互动学习</span>
          </div>
          <div class="feature-item">
            <div class="feature-dot"></div>
            <span>视频内嵌智能测验</span>
          </div>
          <div class="feature-item">
            <div class="feature-dot"></div>
            <span>个性化学习进度跟踪</span>
          </div>
          <div class="feature-item">
            <div class="feature-dot"></div>
            <span>多维度数据分析看板</span>
          </div>
        </div>
      </div>
      <!-- 装饰元素 -->
      <div class="deco-circle deco-1"></div>
      <div class="deco-circle deco-2"></div>
      <div class="deco-circle deco-3"></div>
    </div>
    <!-- 右侧表单区域 -->
    <div class="form-panel">
      <div class="form-wrapper">
        <div class="form-header">
          <h2>欢迎回来</h2>
          <p>请登录您的账号继续学习</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" class="login-form" size="large">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码"
              show-password @keyup.enter="handleLogin">
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="form-divider">
          <span>OR</span>
        </div>
        <div class="form-footer">
          <span>还没有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/register')">立即注册</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  try {
    await formRef.value.validate()
  } catch { return }

  loading.value = true
  try {
    const res = await login(form)
    localStorage.setItem('token', res.data.data.token)
    userStore.setUserInfo(res.data.data.user)
    ElMessage.success('登录成功')
    // 根据角色跳转不同首页
    const roleId = res.data.data.user?.roleId
    router.push(roleId === 3 ? '/s' : '/dashboard')
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  width: 100vw;
  display: flex;
}
/* 左侧品牌面板 */
.brand-panel {
  flex: 1;
  background: linear-gradient(160deg, #0d2137 0%, #1a4a8a 40%, #2D8CF0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  padding: 60px;
}
.brand-content {
  position: relative;
  z-index: 2;
  color: #fff;
  max-width: 440px;
}
.brand-logo {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}
.logo-icon {
  width: 52px;
  height: 52px;
  flex-shrink: 0;
}
.logo-icon svg {
  width: 100%;
  height: 100%;
}
.brand-name {
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 1px;
  margin: 0;
}
.brand-desc {
  font-size: 15px;
  color: rgba(255,255,255,0.7);
  margin-bottom: 48px;
  padding-left: 68px;
}
.feature-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding-left: 68px;
}
.feature-item {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 15px;
  color: rgba(255,255,255,0.85);
}
.feature-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #5ab8ff;
  flex-shrink: 0;
  box-shadow: 0 0 12px rgba(90,184,255,0.6);
}
/* 装饰圆圈 */
.deco-circle {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.08);
}
.deco-1 { width: 500px; height: 500px; top: -180px; right: -120px; }
.deco-2 { width: 300px; height: 300px; bottom: -80px; left: -60px; background: rgba(255,255,255,0.03); }
.deco-3 { width: 160px; height: 160px; top: 60%; right: 10%; border-color: rgba(255,255,255,0.12); }
/* 右侧表单面板 */
.form-panel {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 60px;
}
.form-wrapper {
  width: 100%;
  max-width: 360px;
}
.form-header {
  margin-bottom: 40px;
}
.form-header h2 {
  font-size: 26px;
  font-weight: 700;
  color: #1a2233;
  margin: 0 0 8px 0;
}
.form-header p {
  font-size: 14px;
  color: #8c94a4;
  margin: 0;
}
.login-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  padding: 4px 12px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  transition: all 0.25s;
}
.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #b4bccc inset;
}
.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #2D8CF0 inset;
}
.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
  background: linear-gradient(135deg, #2D8CF0 0%, #409EFF 100%);
  border: none;
  letter-spacing: 4px;
  transition: all 0.3s;
}
.login-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(45,140,240,0.35);
}
.form-divider {
  display: flex;
  align-items: center;
  margin: 28px 0;
  color: #c0c4cc;
  font-size: 12px;
}
.form-divider::before,
.form-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #ebeef5;
}
.form-divider span {
  padding: 0 16px;
}
.form-footer {
  text-align: center;
  font-size: 14px;
  color: #8c94a4;
}
.form-footer .el-link {
  font-size: 14px;
  font-weight: 600;
}
/* 响应式 */
@media (max-width: 900px) {
  .brand-panel { display: none; }
  .form-panel { width: 100%; }
}
</style>
