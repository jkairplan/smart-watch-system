<template>
  <el-container style="height:100vh">
    <el-header style="height:60px; display:flex; align-items:center; justify-content:space-between; background:rgba(11,17,32,0.7); backdrop-filter:blur(24px); border-bottom:1px solid rgba(255,255,255,0.06)">
      <div style="display:flex; align-items:center; gap:8px">
        <span style="font-size:22px">✦</span>
        <span style="font-size:17px; font-weight:700; letter-spacing:2px; background:linear-gradient(135deg,#00d4ff,#a78bfa); -webkit-background-clip:text; -webkit-text-fill-color:transparent">数智瞭望</span>
      </div>
      <el-menu mode="horizontal" :default-active="route.path" router background-color="transparent" text-color="#94a3b8" active-text-color="#00d4ff" style="border:none; flex:1; margin-left:32px">
        <el-menu-item index="/home/chat" style="border:none"><el-icon><ChatDotRound /></el-icon>聊天</el-menu-item>
        <el-menu-item index="/home/smart-qa" style="border:none"><el-icon><MagicStick /></el-icon>智能问数</el-menu-item>
      </el-menu>
      <el-dropdown trigger="click">
        <div style="display:flex; align-items:center; gap:8px; cursor:pointer">
          <div style="width:32px;height:32px;border-radius:50%;background:linear-gradient(135deg,#00d4ff,#a855f7);display:flex;align-items:center;justify-content:center;color:#fff;font-size:14px;font-weight:600">{{ displayName[0] }}</div>
          <span style="color:#e2e8f0;font-size:14px">{{ displayName }}</span>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item disabled>👤 {{ displayName }}</el-dropdown-item>
            <el-dropdown-item divided @click="logout">🚪 退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </el-header>
    <el-main style="padding:0; overflow:hidden">
      <router-view />
    </el-main>
  </el-container>
</template>
<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const displayName = computed(() => sessionStorage.getItem('chat_user_name') || '用户')

function logout() {
  sessionStorage.removeItem('token'); sessionStorage.removeItem('chat_user_id'); sessionStorage.removeItem('chat_user_name')
  sessionStorage.removeItem('token')
  router.push('/login')
}
</script>
<style scoped>
.el-menu--horizontal .el-menu-item { border-bottom: none !important; height: 60px; line-height: 60px; font-size: 15px; transition: all 150ms ease; }
.el-menu--horizontal .el-menu-item:hover { background: rgba(255,255,255,0.05) !important; }
.el-menu--horizontal .el-menu-item.is-active { color: #0ea5e9 !important; border-bottom: 2px solid #0ea5e9 !important; }
</style>
