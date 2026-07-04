<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" class="aside">
      <div class="brand">
        <span class="logo">✦</span>
        <span class="title">数智瞭望</span>
      </div>
      <el-menu
        :default-active="route.path"
        router
        background-color="transparent"
        text-color="#f0f4ff"
        active-text-color="#00d4ff"
      >
        <el-menu-item index="/admin/dashboard"><el-icon><DataBoard /></el-icon><span>数据概览</span></el-menu-item>
        <el-menu-item index="/admin/user-manage"><el-icon><UserFilled /></el-icon><span>用户管理</span></el-menu-item>
        <el-menu-item index="/admin/datasource"><el-icon><Connection /></el-icon><span>数据源</span></el-menu-item>
        <el-menu-item index="/admin/tasks"><el-icon><List /></el-icon><span>采集任务</span></el-menu-item>
        <el-menu-item index="/admin/data-cleaning"><el-icon><Brush /></el-icon><span>数据清洗</span></el-menu-item>
        <el-menu-item index="/admin/data-warehouse"><el-icon><FolderOpened /></el-icon><span>数据仓库</span></el-menu-item>
        <el-menu-item index="/admin/smart-qa"><el-icon><ChatDotSquare /></el-icon><span>智能问数</span></el-menu-item>
        <el-menu-item index="/admin/digital-employees"><el-icon><Iphone /></el-icon><span>数字员工</span></el-menu-item>
        <el-menu-item index="/admin/big-screen"><el-icon><Monitor /></el-icon><span>数据大屏</span></el-menu-item>
        <el-menu-item index="/admin/chat-audit"><el-icon><View /></el-icon><span>聊天审计</span></el-menu-item>
        <el-menu-item index="/admin/group-manage"><el-icon><Users /></el-icon><span>群管理</span></el-menu-item>
        <el-menu-item index="/admin/file-manage"><el-icon><Files /></el-icon><span>文件管理</span></el-menu-item>
        <el-menu-item index="/admin/sentiment"><el-icon><DataAnalysis /></el-icon><span>舆情分析</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="topbar">
        <span style="color:#f0f4ff; font-size:14px">欢迎回来</span>
        <div style="display:flex; align-items:center; gap:12px">
          <span style="color:#f1f5f9; font-size:14px">{{ adminName }}</span>
          <el-button size="small" @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main style="padding:0; overflow-y:auto">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
const route = useRoute()
const router = useRouter()
const adminName = ref(sessionStorage.getItem('chat_user_name') || '管理员')

function logout() {
  sessionStorage.removeItem('token')
  sessionStorage.removeItem('chat_user_name')
  router.push('/login')
}
</script>

<style scoped>
.aside {
  background: rgba(11,17,32,0.85);
  backdrop-filter: blur(24px);
  border-right: 1px solid rgba(255,255,255,0.06);
  display: flex; flex-direction: column;
}
.brand {
  height: 60px; display: flex; align-items: center; justify-content: center;
  color: #f1f5f9; border-bottom: 1px solid rgba(255,255,255,0.06); gap: 6px;
}
.brand .logo { font-size: 22px; }
.brand .title { font-size: 17px; font-weight: 700; letter-spacing: 2px; background: linear-gradient(135deg,#00d4ff,#a78bfa); -webkit-background-clip: text; -webkit-text-fill-color: transparent; }
.topbar {
  height: 60px; display: flex; align-items: center; justify-content: space-between;
  background: rgba(11,17,32,0.5); backdrop-filter: blur(24px);
  border-bottom: 1px solid rgba(255,255,255,0.06); padding: 0 24px;
}
.el-menu { border-right: none; }
.el-menu-item { margin: 2px 8px; border-radius: 6px; height: 40px; line-height: 40px; font-size: 14px; transition: all 150ms ease; }
.el-menu-item:hover { background: rgba(255,255,255,0.05) !important; }
.el-menu-item.is-active { background: rgba(14,165,233,0.12) !important; color: #0ea5e9 !important; }
.el-menu-item .el-icon { font-size: 18px; margin-right: 6px; }
</style>
