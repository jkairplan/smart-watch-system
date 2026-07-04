<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <div style="text-align:center; margin-bottom:24px">
        <div class="login-logo">✦</div>
        <h1 class="login-title">注册</h1>
      </div>
      <el-form @submit.prevent="register">
        <el-form-item><el-input v-model="username" placeholder="用户名" prefix-icon="User" size="large" /></el-form-item>
        <el-form-item><el-input v-model="password" type="password" placeholder="密码" prefix-icon="Lock" size="large" show-password /></el-form-item>
        <el-form-item><el-input v-model="confirmPwd" type="password" placeholder="确认密码" prefix-icon="Lock" size="large" show-password /></el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="register">注册</el-button>
        </el-form-item>
        <div style="text-align:center;margin-top:8px">
          <router-link to="/login" style="color:#00d4ff;font-size:13px">已有账号？登录</router-link>
        </div>
        <div v-if="error" style="color:#ef4444;font-size:13px;text-align:center;margin-top:8px">{{ error }}</div>
      </el-form>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const username = ref('')
const password = ref('')
const confirmPwd = ref('')
const loading = ref(false)
const error = ref('')

async function register() {
  if (!username.value || !password.value) { error.value = '请填写完整信息'; return }
  if (password.value !== confirmPwd.value) { error.value = '两次密码不一致'; return }
  loading.value = true; error.value = ''
  try {
    const r = await fetch('/api/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value, password: password.value })
    })
    const data = await r.json()
    if (r.ok) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      error.value = data.message || '注册失败'
    }
  } catch { error.value = '网络连接失败' }
  loading.value = false
}
</script>
<style scoped>
.login-wrap {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: loginFadeIn 0.6s ease-out;
}
@keyframes loginFadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
.login-card {
  width: 400px;
  background: rgba(255,255,255,0.05) !important;
  border: 1px solid rgba(255,255,255,0.1) !important;
  backdrop-filter: blur(32px);
  border-radius: 12px !important;
  animation: loginSlideUp 0.6s ease-out, loginFloat 4s ease-in-out 0.6s infinite;
}
@keyframes loginSlideUp {
  from { opacity: 0; transform: translateY(24px); }
  to { opacity: 1; transform: translateY(0); }
}
@keyframes loginFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}
.login-logo {
  font-size: 40px;
  animation: loginLogoPop 0.8s ease-out 0.2s both;
}
@keyframes loginLogoPop {
  from { opacity: 0; transform: scale(0.5) rotate(-15deg); }
  to { opacity: 1; transform: scale(1) rotate(0); }
}
.login-title {
  font-size: 24px;
  font-weight: 700;
  color: #e2e8f0;
  margin-top: 8px;
  animation: loginFadeUp 0.5s ease-out 0.3s both;
}
@keyframes loginFadeUp {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
.login-card .el-form-item {
  animation: loginFadeUp 0.5s ease-out var(--delay, 0.4s) both;
}
.login-card .el-form-item:nth-child(1) { --delay: 0.4s; }
.login-card .el-form-item:nth-child(2) { --delay: 0.5s; }
.login-card .el-form-item:nth-child(3) { --delay: 0.6s; }
</style>
