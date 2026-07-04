<template>
  <div class="page-container">
    <h2 style="color:#f1f5f9; font-size:20px; margin-bottom:4px">舆情分析</h2>
    <p style="color:#f0f4ff; font-size:13px; margin-bottom:24px">基于 DeepSeek 的智能舆情分析引擎</p>
    <el-row :gutter="12" style="margin-bottom:24px">
      <el-col :span="4" v-for="s in overviewItems" :key="s.label">
        <el-card shadow="never" style="background:rgba(255,255,255,0.06); border:1px solid rgba(255,255,255,0.1)">
          <div :style="{fontSize:'28px',fontWeight:'700',color:'#ffffff'}">{{ s.value }}</div>
          <div style="font-size:12px;color:#f0f4ff">{{ s.label }}</div>
        </el-card>
      </el-col>
    </el-row>
    <div style="text-align:center; margin-bottom:24px">
      <el-button type="primary" size="large" @click="analyze" :loading="analyzing" round>
        {{ analyzing ? 'DeepSeek 分析中...' : '🔍 执行分析' }}
      </el-button>
    </div>
    <el-card v-if="analysis" shadow="never" style="background:rgba(255,255,255,0.06); border:1px solid rgba(255,255,255,0.1)">
      <template #header>
        <div style="display:flex; justify-content:space-between; align-items:center">
          <span style="color:#f1f5f9;font-weight:600">📋 分析报告</span>
          <el-button size="small" @click="copy">复制</el-button>
        </div>
      </template>
      <div style="font-size:14px; line-height:1.8; color:#f1f5f9; white-space:pre-wrap">{{ analysis }}</div>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
const h = ()=>({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')) })
const overview = ref<any>(null)
const analysis = ref('')
const analyzing = ref(false)

const overviewItems = ref([
  {label:'消息总数',value:'—'},{label:'正常',value:'—'},{label:'敏感',value:'—'},{label:'高风险',value:'—'},{label:'已拦截',value:'—'},{label:'近7天',value:'—'}
])

async function loadOverview(){
  try {
    const r=await fetch('/api/sentiment/overview',{headers:h()})
    if(r.ok){
      const d=await r.json()
      overview.value=d
      overviewItems.value[0].value=d.totalMessages
      overviewItems.value[1].value=d.sensitiveDistribution.normal
      overviewItems.value[2].value=d.sensitiveDistribution.low+d.sensitiveDistribution.medium
      overviewItems.value[3].value=d.sensitiveDistribution.high
      overviewItems.value[4].value=d.blockedMessages
      overviewItems.value[5].value=d.recent7days
    }
  }catch{}
}

async function analyze(){
  analyzing.value=true;analysis.value=''
  try{
    const r=await fetch('/api/sentiment/analyze',{headers:h()})
    if(r.ok){const d=await r.json();analysis.value=d.analysis}
    else analysis.value='分析请求失败'
  }catch{analysis.value='网络连接失败'}
  analyzing.value=false
}

function copy(){navigator.clipboard.writeText(analysis.value);ElMessage.success('已复制')}
onMounted(loadOverview)
</script>
