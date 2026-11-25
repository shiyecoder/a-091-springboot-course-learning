<template>
  <div class="register-container">
    <!-- 左侧品牌区域 -->
    <div class="brand-panel">
      <div class="brand-content">
        <div class="brand-logo">
          <div class="logo-icon">
            <svg viewBox="0 0 48 48" fill="none"><path d="M24 4L4 16l20 12 20-12L24 4z" fill="rgba(255,255,255,0.9)"/><path d="M4 16v16l20 12V32L4 16z" fill="rgba(255,255,255,0.6)"/><path d="M44 16v16L24 44V32l20-16z" fill="rgba(255,255,255,0.4)"/></svg>
          </div>
          <h1 class="brand-name">在线课程学习平台</h1>
        </div>
        <p class="brand-desc">加入我们，开启智慧学习之旅</p>
        <div class="stats-row">
          <div class="stat-item">
            <div class="stat-num">200+</div>
            <div class="stat-label">精品课程</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-num">50+</div>
            <div class="stat-label">优秀教师</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-num">10K+</div>
            <div class="stat-label">学习人次</div>
          </div>
        </div>
      </div>
      <div class="deco-circle deco-1"></div>
      <div class="deco-circle deco-2"></div>
    </div>
    <!-- 右侧表单区域 -->
    <div class="form-panel">
      <div class="form-wrapper">
        <div class="form-header">
          <h2>创建账号</h2>
          <p>填写以下信息完成注册</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" class="register-form" size="large">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名（3-20位）">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="nickname">
            <el-input v-model="form.nickname" placeholder="昵称">
              <template #prefix><el-icon><Postcard /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="邮箱地址">
              <template #prefix><el-icon><Message /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="roleId">
            <div class="role-select">
              <div class="role-card" :class="{ active: form.roleId === 3 }" @click="form.roleId = 3">
                <el-icon :size="24"><Reading /></el-icon>
                <span>学生</span>
                <small>浏览课程、观看视频、参与考试</small>
              </div>
              <div class="role-card" :class="{ active: form.roleId === 2 }" @click="form.roleId = 2">
                <el-icon :size="24"><Notebook /></el-icon>
                <span>教师</span>
                <small>管理课程、上传资源、查看数据</small>
              </div>
            </div>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码（6-20位）" show-password>
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" show-password>
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="register-btn" :loading="loading" @click="handleRegister">
              立即注册
            </el-button>
          </el-form-item>
        </el-form>
        <div class="form-footer">
          <span>已有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/login')">返回登录</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  roleId: 3,
  password: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

async function handleRegister() {
  try {
    await formRef.value.validate()
  } catch { return }

  loading.value = true
  try {
    await register({
      username: form.username,
      nickname: form.nickname,
      email: form.email,
      roleId: form.roleId,
      password: form.password
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  height: 100vh;
  width: 100vw;
  display: flex;
}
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
.logo-icon svg { width: 100%; height: 100%; }
.brand-name {
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 1px;
  margin: 0;
}
.brand-desc {
  font-size: 15px;
  color: rgba(255,255,255,0.7);
  margin-bottom: 56px;
  padding-left: 68px;
}
.stats-row {
  display: flex;
  align-items: center;
  gap: 32px;
  padding-left: 68px;
}
.stat-item {
  text-align: center;
}
.stat-num {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
}
.stat-label {
  font-size: 13px;
  color: rgba(255,255,255,0.6);
  margin-top: 4px;
}
.stat-divider {
  width: 1px;
  height: 40px;
  background: rgba(255,255,255,0.15);
}
.deco-circle {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.08);
}
.deco-1 { width: 500px; height: 500px; bottom: -200px; right: -120px; }
.deco-2 { width: 300px; height: 300px; top: -80px; left: -60px; background: rgba(255,255,255,0.03); }
.form-panel {
  width: 520px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 40px 60px;
  overflow-y: auto;
}
.form-wrapper {
  width: 100%;
  max-width: 400px;
}
.form-header {
  margin-bottom: 32px;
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
.register-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  padding: 4px 12px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  transition: all 0.25s;
}
.register-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #b4bccc inset;
}
.register-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #2D8CF0 inset;
}
.role-select {
  display: flex;
  gap: 12px;
  width: 100%;
}
.role-card {
  flex: 1;
  border: 2px solid #e4e7ed;
  border-radius: 10px;
  padding: 16px 12px;
  text-align: center;
  cursor: pointer;
  transition: all 0.25s;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}
.role-card span {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
.role-card small {
  font-size: 11px;
  color: #909399;
  line-height: 1.4;
}
.role-card:hover {
  border-color: #a0cfff;
  background: #f0f7ff;
}
.role-card.active {
  border-color: #2D8CF0;
  background: #ecf5ff;
  color: #2D8CF0;
}
.role-card.active .el-icon { color: #2D8CF0; }
.role-card.active span { color: #2D8CF0; }
.register-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
  background: linear-gradient(135deg, #2D8CF0 0%, #409EFF 100%);
  border: none;
  letter-spacing: 2px;
  transition: all 0.3s;
}
.register-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(45,140,240,0.35);
}
.form-footer {
  text-align: center;
  font-size: 14px;
  color: #8c94a4;
  margin-top: 20px;
}
.form-footer .el-link {
  font-size: 14px;
  font-weight: 600;
}
@media (max-width: 900px) {
  .brand-panel { display: none; }
  .form-panel { width: 100%; }
}
</style>
