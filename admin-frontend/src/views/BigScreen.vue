<template>
  <div class="page-container">
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:20px">
      <h2 style="font-size:24px; font-weight:700; background:linear-gradient(135deg,#00d4ff,#a78bfa); -webkit-background-clip:text; -webkit-text-fill-color:transparent">数智瞭望 · 数据大屏</h2>
      <span style="color:#f0f4ff; font-size:14px">{{ time }}</span>
    </div>
    <el-row :gutter="12" style="margin-bottom:20px">
      <el-col :span="6" v-for="s in topStats" :key="s.label">
        <el-card shadow="never" style="background:rgba(255,255,255,0.06); border:1px solid rgba(255,255,255,0.1)">
          <div style="display:flex; align-items:center; gap:12px">
            <span style="font-size:28px">{{ s.icon }}</span>
            <div><div style="font-size:28px; font-weight:700; color:#ffffff">{{ s.value }}</div><div style="font-size:14px; color:#cbd5e1">{{ s.label }}</div></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="12">
      <el-col :span="14">
        <el-card shadow="never" style="background:rgba(255,255,255,0.06); border:1px solid rgba(255,255,255,0.1)">
          <template #header><span style="color:#f1f5f9; font-weight:600">🌍 数据地域分布</span></template>
          <div ref="globeRef" style="height:450px"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never" style="background:rgba(255,255,255,0.06); border:1px solid rgba(255,255,255,0.1)">
          <template #header><span style="color:#f1f5f9; font-weight:600">☁️ 热点词云</span></template>
          <div ref="wordcloudRef" style="height:450px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import 'echarts-wordcloud'
import 'echarts-gl'

const h = ()=>({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')) })
const time = ref('')
const timer = ref(0)
const topStats = ref([{icon:'👥',label:'用户总数',value:'—'},{icon:'📡',label:'数据源',value:'—'},{icon:'🗄️',label:'数据总量',value:'—'},{icon:'⚡',label:'采集任务',value:'—'}])
const globeRef = ref<HTMLElement|null>(null)
const wordcloudRef = ref<HTMLElement|null>(null)

function updateTime(){time.value=new Date().toLocaleString('zh-CN')}

async function load(){
  try {
    const [u,d,w,t]=await Promise.all([fetch('/api/users/count',{headers:h()}),fetch('/api/datasources/count',{headers:h()}),fetch('/api/datawarehouse/count',{headers:h()}),fetch('/api/tasks/count',{headers:h()})])
    if(u.ok)topStats.value[0].value=(await u.json()).count
    if(d.ok)topStats.value[1].value=(await d.json()).count
    if(w.ok)topStats.value[2].value=(await w.json()).count
    if(t.ok)topStats.value[3].value=(await t.json()).count
  }catch{}
}

function initCharts(){
  if(!globeRef.value||!wordcloudRef.value)return
  const g=echarts.init(globeRef.value)
  g.setOption({
    backgroundColor:'transparent',
    globe:{
      baseColor:'#1a2a4a',emissionColor:'#0a1a3a',
      viewControl:{distance:250,autoRotate:true,autoRotateSpeed:0.8},
      light:{main:{intensity:1.2}},
      atmosphere:{show:true},
      layers:[{
        type:'blend',
        blendTo:'emission',
        texture:'https://threejs.org/examples/textures/planets/earth_atmos_2048.jpg'
      }]
    }
  })
  const w=echarts.init(wordcloudRef.value)
  w.setOption({
    series:[{
      type:'wordCloud',shape:'circle',left:'center',top:'center',width:'90%',height:'90%',sizeRange:[14,60],
      rotationRange:[-90,90],rotationStep:45,gridSize:8,drawOutOfBound:false,
      textStyle:{color:()=>['#00d4ff','#a78bfa','#22c55e','#f59e0b','#ef4444','#ec4899'][Math.floor(Math.random()*6)]},
      data:[
        {name:'数据',value:80},{name:'采集',value:65},{name:'分析',value:55},{name:'可视化',value:50},{name:'用户',value:45},{name:'系统',value:40},{name:'实时',value:35},{name:'AI',value:30},{name:'清洗',value:28},{name:'入库',value:25},{name:'内江师范',value:70},{name:'数字员工',value:42},{name:'大模型',value:38},{name:'WebSocket',value:22},{name:'词云',value:20},{name:'3D地球',value:32},{name:'TensorFlow',value:18},{name:'舆情',value:45},{name:'安全',value:35},{name:'智能',value:48}
      ]
    }]
  })
}

onMounted(()=>{updateTime();timer.value=window.setInterval(updateTime,1000);load();setTimeout(initCharts,500)})
onUnmounted(()=>clearInterval(timer.value))
</script>
