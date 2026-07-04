<template>
  <div style="height:100%; display:flex; flex-direction:column; padding:20px; background:rgba(15,23,42,0.4)">
    <h2 style="color:#e2e8f0; font-size:20px; margin-bottom:16px">智能问数</h2>
    <el-card shadow="never" style="flex:1; display:flex; flex-direction:column; background:rgba(255,255,255,0.06); border:1px solid rgba(255,255,255,0.1); border-radius:12px">
      <div ref="msgArea" style="flex:1; overflow-y:auto; padding:16px; display:flex; flex-direction:column; gap:12px">
        <div v-for="(m,i) in messages" :key="i" :style="{alignSelf:m.role==='user'?'flex-end':'flex-start', maxWidth:'80%'}">
          <div :style="{background:m.role==='user'?'rgba(0,212,255,0.15)':'rgba(168,85,247,0.15)', padding:'10px 16px', borderRadius:'12px', color:'#e2e8f0', fontSize:'14px', lineHeight:1.6}"><div v-html="markdownToHtml(m.content)"></div></div>
        </div>
      </div>
      <div style="display:flex; gap:8px; padding:16px 0 0; border-top:1px solid rgba(255,255,255,0.06)">
        <el-input v-model="question" placeholder="输入你的问题..." @keyup.enter="ask" size="large" />
        <el-button type="primary" @click="ask" :loading="loading">发送</el-button>
      </div>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { ref, nextTick } from 'vue'

function markdownToHtml(text: string) { if (!text) return ''; return text.replace(/```(\w*)\n([\s\S]*?)```/g, '<pre style="background:rgba(0,0,0,0.3);padding:12px;border-radius:8px;overflow-x:auto;font-size:13px;line-height:1.5;margin:8px 0"><code>$2</code></pre>').replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>').replace(/\*(.+?)\*/g, '<em>$1</em>').replace(/^# (.+)$/gm, '<h3 style="color:#e2e8f0;margin:8px 0 4px">$1</h3>').replace(/^- (.+)$/gm, '<li style="color:#94a3b8;margin:2px 0">$1</li>') }

const h = () => ({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')), 'Content-Type': 'application/json' })
const messages = ref<{role:string;content:string}[]>([])
const question = ref('')
const loading = ref(false)
const msgArea = ref<HTMLElement|null>(null)

async function ask() {
  if (!question.value.trim()) return
  messages.value.push({role:'user',content:question.value})
  const q = question.value; question.value = ''
  loading.value = true
  try {
    const r = await fetch('/api/smart-qa/ask', {
      method: 'POST', headers: h(),
      body: JSON.stringify({question:q, history:messages.value.slice(0,-1).map(m=>({role:m.role,content:m.content}))})
    })
    if (r.ok) { const d = await r.json(); messages.value.push({role:'assistant',content:d.answer||'暂无回复'}) }
  } catch { messages.value.push({role:'assistant',content:'连接失败'}) }
  loading.value = false
  nextTick(() => msgArea.value?.scrollTo({top:msgArea.value.scrollHeight,behavior:'smooth'}))
}
</script>
