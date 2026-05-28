<template>
  <div class="login-container">
    <!-- 背景动画 -->
    <div class="login-bg">
      <div class="hex-grid"></div>
      <div class="glow-orb orb-1"></div>
      <div class="glow-orb orb-2"></div>
    </div>

    <!-- 登录表单 -->
    <div class="login-box">
      <!-- Logo区域 -->
      <div class="logo-section">
        <div class="logo-icon">
          <svg viewBox="0 0 100 100" class="logo-svg">
            <defs>
              <linearGradient id="logoGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" style="stop-color:#00f0ff;stop-opacity:1" />
                <stop offset="100%" style="stop-color:#ff00ff;stop-opacity:1" />
              </linearGradient>
            </defs>
            <circle cx="50" cy="50" r="45" fill="none" stroke="url(#logoGrad)" stroke-width="2" class="logo-ring ring-1"/>
            <circle cx="50" cy="50" r="35" fill="none" stroke="url(#logoGrad)" stroke-width="1.5" class="logo-ring ring-2"/>
            <circle cx="50" cy="50" r="25" fill="none" stroke="url(#logoGrad)" stroke-width="1" class="logo-ring ring-3"/>
            <circle cx="50" cy="50" r="8" fill="url(#logoGrad)" class="logo-core"/>
            <circle cx="50" cy="20" r="4" fill="#00f0ff" class="logo-dot"/>
            <circle cx="76" cy="65" r="3" fill="#ff00ff" class="logo-dot"/>
            <circle cx="24" cy="65" r="3" fill="#00f0ff" class="logo-dot"/>
          </svg>
        </div>
        <h1 class="logo-title cyber-title">COSMOS WORKS</h1>
        <p class="logo-subtitle">AI Agent 团队协作平台</p>
      </div>

      <!-- 表单 -->
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        class="login-form"
        @submit.prevent="handleLogin"
      >
        <div class="form-item-wrapper">
          <div class="input-glow-bar"></div>
          <el-form-item prop="username">
            <div class="input-container">
              <span class="input-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
              </span>
              <el-input
                v-model="form.username"
                placeholder="用户名"
                class="cyber-input"
                size="large"
              />
            </div>
          </el-form-item>
        </div>

        <div class="form-item-wrapper">
          <div class="input-glow-bar"></div>
          <el-form-item prop="password">
            <div class="input-container">
              <span class="input-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                </svg>
              </span>
              <el-input
                v-model="form.password"
                type="password"
                placeholder="密码"
                class="cyber-input"
                size="large"
                show-password
              />
            </div>
          </el-form-item>
        </div>

        <div class="form-options">
          <el-checkbox v-model="form.remember" class="cyber-checkbox">
            <span class="checkbox-label">记住密码</span>
          </el-checkbox>
          <span class="forgot-link">忘记密码？</span>
        </div>

        <el-button
          type="primary"
          size="large"
          class="login-btn"
          :loading="loading"
          @click="handleLogin"
        >
          <span class="btn-text">{{ loading ? '连接中...' : '进入平台' }}</span>
          <span class="btn-glow"></span>
        </el-button>
      </el-form>

      <!-- 底部信息 -->
      <div class="login-footer">
        <div class="version-info">
          <span class="version-label">SYSTEM VERSION</span>
          <span class="version-number">v2.0.0</span>
        </div>
        <div class="status-indicator">
          <span class="status-dot"></span>
          <span class="status-text">系统在线</span>
        </div>
      </div>
    </div>

    <!-- 装饰元素 -->
    <div class="corner-decor top-left"></div>
    <div class="corner-decor top-right"></div>
    <div class="corner-decor bottom-left"></div>
    <div class="corner-decor bottom-right"></div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: 'admin',
  remember: true
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      const result = await userStore.login(form.username, form.password)
      loading.value = false

      if (result.success) {
        ElMessage({
          message: '登录成功，欢迎回来！',
          type: 'success',
          duration: 2000
        })
        router.push('/dashboard')
      } else {
        ElMessage({
          message: result.message,
          type: 'error',
          duration: 2000
        })
      }
    }
  })
}
</script>

<style scoped lang="scss">
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.hex-grid {
  position: absolute;
  inset: 0;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='28' height='49' viewBox='0 0 28 49'%3E%3Cg fill-rule='evenodd'%3E%3Cg fill='%2300f0ff' fill-opacity='0.05'%3E%3Cpath d='M13.99 9.25l13 7.5v15l-13 7.5L1 31.75v-15l12.99-7.5zM3 17.9v12.7l10.99 6.34 11-6.35V17.9l-11-6.34L3 17.9zM0 15l12.98-7.5V0h-2v6.35L0 12.69v2.3zm0 18.5L12.98 41v8h-2v-6.85L0 35.81v-2.3zM15 0v7.5L27.99 15H28v-2.31h-.01L17 6.35V0h-2zm0 49v-8l12.99-7.5H28v2.31h-.01L17 42.15V49h-2z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
  animation: hexFloat 30s linear infinite;
}

@keyframes hexFloat {
  0% { transform: translateY(0); }
  100% { transform: translateY(-49px); }
}

.glow-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.4;
  animation: orbFloat 8s ease-in-out infinite;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(0, 240, 255, 0.3), transparent 70%);
  top: -100px;
  left: -100px;
}

.orb-2 {
  width: 350px;
  height: 350px;
  background: radial-gradient(circle, rgba(255, 0, 255, 0.2), transparent 70%);
  bottom: -100px;
  right: -100px;
  animation-delay: -4s;
}

@keyframes orbFloat {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(30px, -30px); }
}

.login-box {
  position: relative;
  z-index: 1;
  width: 420px;
  padding: 48px;
  background: rgba(10, 14, 23, 0.9);
  border: 1px solid rgba(0, 240, 255, 0.3);
  border-radius: 12px;
  backdrop-filter: blur(20px);
  box-shadow:
    0 0 40px rgba(0, 240, 255, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.05);

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 2px;
    background: linear-gradient(90deg, transparent, var(--cyber-primary), var(--cyber-secondary), transparent);
  }
}

.logo-section {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  width: 100px;
  height: 100px;
  margin: 0 auto 20px;
}

.logo-svg {
  width: 100%;
  height: 100%;
}

.logo-ring {
  transform-origin: center;
  stroke-dasharray: 200;
  stroke-dashoffset: 0;
  animation: ringRotate 10s linear infinite;
}

.ring-1 { animation-duration: 20s; }
.ring-2 { animation-duration: 15s; animation-direction: reverse; }
.ring-3 { animation-duration: 25s; }

@keyframes ringRotate {
  from { stroke-dashoffset: 0; }
  to { stroke-dashoffset: -400; }
}

.logo-core {
  animation: corePulse 2s ease-in-out infinite;
}

@keyframes corePulse {
  0%, 100% { opacity: 0.8; }
  50% { opacity: 1; }
}

.logo-dot {
  animation: dotPulse 3s ease-in-out infinite;
}

@keyframes dotPulse {
  0%, 100% { opacity: 0.5; r: 3; }
  50% { opacity: 1; r: 4; }
}

.logo-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  font-weight: 900;
  letter-spacing: 4px;
  margin-bottom: 8px;
}

.logo-subtitle {
  font-size: 14px;
  color: var(--cyber-text-secondary);
  letter-spacing: 2px;
}

.login-form {
  margin-top: 20px;
}

.form-item-wrapper {
  position: relative;
  margin-bottom: 24px;
}

.input-glow-bar {
  position: absolute;
  bottom: 0;
  left: 50%;
  width: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, var(--cyber-primary), transparent);
  transition: all 0.3s ease;
  transform: translateX(-50%);
}

.form-item-wrapper:focus-within .input-glow-bar {
  width: 100%;
}

.input-container {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 16px;
  color: var(--cyber-text-muted);
  z-index: 1;

  svg {
    width: 20px;
    height: 20px;
  }
}

.input-container :deep(.el-input__wrapper) {
  padding-left: 48px !important;
  background: rgba(17, 24, 39, 0.8);
  border: 1px solid rgba(0, 240, 255, 0.2);
  border-radius: 8px;
  box-shadow: none !important;

  &:hover, &.is-focus {
    border-color: var(--cyber-primary);
    box-shadow: 0 0 20px rgba(0, 240, 255, 0.2) !important;
  }
}

.input-container :deep(.el-input__inner) {
  color: var(--cyber-text-primary);
  font-size: 16px;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.cyber-checkbox {
  --el-checkbox-bg-color: transparent;
  --el-checkbox-border-color: rgba(0, 240, 255, 0.3);
  --el-checkbox-checked-bg-color: var(--cyber-primary);
  --el-checkbox-checked-border-color: var(--cyber-primary);
}

.checkbox-label {
  color: var(--cyber-text-secondary);
}

.forgot-link {
  color: var(--cyber-primary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    text-shadow: 0 0 10px var(--cyber-primary);
  }
}

.login-btn {
  width: 100%;
  height: 52px;
  position: relative;
  background: linear-gradient(135deg, rgba(0, 240, 255, 0.1), rgba(255, 0, 255, 0.1)) !important;
  border: 2px solid var(--cyber-primary) !important;
  border-radius: 8px;
  font-family: 'Orbitron', sans-serif;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 3px;
  color: var(--cyber-primary) !important;
  overflow: hidden;
  transition: all 0.3s;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: -100%;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(0, 240, 255, 0.4), transparent);
    transition: left 0.5s;
  }

  &:hover {
    background: var(--cyber-primary) !important;
    color: var(--cyber-bg-dark) !important;
    box-shadow: 0 0 30px rgba(0, 240, 255, 0.5);

    &::before {
      left: 100%;
    }
  }
}

.login-footer {
  margin-top: 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid rgba(0, 240, 255, 0.1);
}

.version-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.version-label {
  font-size: 10px;
  color: var(--cyber-text-muted);
  letter-spacing: 1px;
}

.version-number {
  font-family: 'Orbitron', sans-serif;
  font-size: 12px;
  color: var(--cyber-text-secondary);
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 8px;
  height: 8px;
  background: var(--cyber-success);
  border-radius: 50%;
  animation: statusPulse 2s ease-in-out infinite;
}

@keyframes statusPulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(0, 255, 136, 0.4); }
  50% { box-shadow: 0 0 0 8px rgba(0, 255, 136, 0); }
}

.status-text {
  font-size: 12px;
  color: var(--cyber-success);
  letter-spacing: 1px;
}

.corner-decor {
  position: absolute;
  width: 60px;
  height: 60px;
  border: 2px solid rgba(0, 240, 255, 0.2);
  z-index: 2;
}

.top-left {
  top: 30px;
  left: 30px;
  border-right: none;
  border-bottom: none;
}

.top-right {
  top: 30px;
  right: 30px;
  border-left: none;
  border-bottom: none;
}

.bottom-left {
  bottom: 30px;
  left: 30px;
  border-right: none;
  border-top: none;
}

.bottom-right {
  bottom: 30px;
  right: 30px;
  border-left: none;
  border-top: none;
}
</style>
