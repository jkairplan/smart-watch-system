<template>
  <div style="height:100vh; display:flex; align-items:center; justify-content:center">
    <el-card style="width:420px; background:rgba(255,255,255,0.05); border:1px solid rgba(255,255,255,0.1); backdrop-filter:blur(32px)">
      <div style="text-align:center; margin-bottom:28px">
        <div style="font-size:44px; margin-bottom:8px">✦</div>
        <h1 style="font-size:28px; font-weight:700; background:linear-gradient(135deg,#00d4ff,#a78bfa,#ff6b9d); -webkit-background-clip:text; -webkit-text-fill-color:transparent; letter-spacing:4px">数智瞭望</h1>
        <p style="color:#f0f4ff; font-size:13px; margin-top:8px">内江师范 · 智能数据服务系统</p>
      </div>
      <el-form @submit.prevent="login">
        <el-form-item><el-input v-model="username" placeholder="管理员账号" prefix-icon="User" size="large" /></el-form-item>
        <el-form-item><el-input v-model="password" type="password" placeholder="密码" prefix-icon="Lock" size="large" show-password /></el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="login">
            {{ loading ? '验证中...' : '进入系统' }}
          </el-button>
        </el-form-item>
        <div v-if="error" style="color:#ef4444; font-size:13px; text-align:center">{{ error }}</div>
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
const loading = ref(false)
const error = ref('')

async function login() {
  error.value = ''
  if (!username.value || !password.value) { error.value = '请输入账号和密码'; return }
  loading.value = true
  try {
    const resp = await fetch(`/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value, password: password.value })
    })
    const data = await resp.json()
    if (resp.ok) {
      sessionStorage.setItem('token', data.data.accessToken)
      sessionStorage.setItem('chat_user_name', data.data.username)
      ElMessage.success('登录成功')
      router.push('/admin')
    } else {
      error.value = data.message || '账号或密码错误'
    }
  } catch {
    error.value = '网络连接失败'
  }
  loading.value = false
}
</script>
