<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :span="6" v-for="s in stats" :key="s.label">
        <el-card shadow="never" class="stat-card" style="background:rgba(255,255,255,0.04) !important; border:1px solid rgba(255,255,255,0.07) !important; border-radius:8px !important">
          <div style="display:flex; align-items:center; gap:16px">
            <div :style="{width:'48px',height:'48px',borderRadius:'14px',background:s.bg,display:'flex',alignItems:'center',justifyContent:'center',fontSize:'22px',flexShrink:0}">{{ s.icon }}</div>
            <div>
              <div style="font-size:24px; font-weight:700; color:#ffffff">{{ s.value }}</div>
              <div style="font-size:14px; color:#cbd5e1">{{ s.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16" style="margin-top:20px">
      <el-col :span="16">
        <el-card shadow="never" style="background:rgba(255,255,255,0.04) !important; border:1px solid rgba(255,255,255,0.07) !important; border-radius:8px !important">
          <template #header><span style="color:#f1f5f9; font-weight:600">数据趋势</span></template>
          <div ref="trendRef" style="height:300px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" style="background:rgba(255,255,255,0.04) !important; border:1px solid rgba(255,255,255,0.07) !important; border-radius:8px !important">
          <template #header><span style="color:#f1f5f9; font-weight:600">数据源分布</span></template>
          <div ref="pieRef" style="height:300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'

const authHeaders = () => ({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token') || '') })

const stats = ref([
  { label:'用户总数', value:'—', icon:'👥', bg:'linear-gradient(135deg,#00d4ff,#06b6d4)' },
  { label:'数据源', value:'—', icon:'📡', bg:'linear-gradient(135deg,#a855f7,#8b5cf6)' },
  { label:'数据量', value:'—', icon:'🗄️', bg:'linear-gradient(135deg,#22c55e,#16a34a)' },
  { label:'任务数', value:'—', icon:'⚡', bg:'linear-gradient(135deg,#f59e0b,#d97706)' },
])
const trendRef = ref<HTMLElement|null>(null)
const pieRef = ref<HTMLElement|null>(null)

async function load() {
  try {
    const [u,d,w,t,ds,r] = await Promise.all([
      fetch('/api/users/count',{headers:authHeaders()}), fetch('/api/datasources/count',{headers:authHeaders()}),
      fetch('/api/datawarehouse/count',{headers:authHeaders()}), fetch('/api/tasks/count',{headers:authHeaders()}),
      fetch('/api/datasources',{headers:authHeaders()}), fetch('/api/datawarehouse',{headers:authHeaders()}),
    ])
    if(u.ok) stats.value[0].value = (await u.json()).count
    if(d.ok) stats.value[1].value = (await d.json()).count
    if(w.ok) stats.value[2].value = (await w.json()).count + ' 条'
    if(t.ok) stats.value[3].value = (await t.json()).count

    // 数据源分布饼图
    if (ds.ok) {
      const srcList = await ds.json()
      const typeCnt: Record<string,number> = {}
      const typeLabel: Record<string,string> = {'web_crawler':'网页爬虫','api':'API接口','database':'数据库'}
      for (const s of srcList) {
        const label = typeLabel[s.type] || s.type
        typeCnt[label] = (typeCnt[label] || 0) + 1
      }
      const pieData = Object.entries(typeCnt).map(([name,value]) => ({
        name, value, itemStyle:{color:['#2563EB','#F97316','#22C55E'][Math.floor(Math.random()*3)]}
      }))
      if (pieData.length > 0 && pieRef.value) {
        const p = echarts.init(pieRef.value)
        p.setOption({ series: [{ data: pieData }] })
      }
    }

    // 数据趋势折线图（近7天）
    if (r.ok) {
      const records = await r.json()
      const days: string[] = []
      const vals: number[] = []
      const dayNames = ['周日','周一','周二','周三','周四','周五','周六']
      for (let i = 6; i >= 0; i--) {
        const d = new Date(); d.setDate(d.getDate() - i)
        const dateStr = d.toISOString().slice(0,10)
        days.push(dayNames[d.getDay()])
        vals.push(records.filter((rec:any) => rec.createdAt && rec.createdAt.startsWith(dateStr)).length)
      }
      if (trendRef.value) {
        const t = echarts.init(trendRef.value)
        t.setOption({ xAxis: { data: days }, series: [{ data: vals }] })
      }
    }
  } catch {}
}

function initCharts() {
  if(!trendRef.value||!pieRef.value) return
  const t = echarts.init(trendRef.value)
  t.setOption({
    grid:{left:'3%',right:'4%',bottom:'3%',top:'8%',containLabel:true},
    xAxis:{type:'category',data:['周一','周二','周三','周四','周五','周六','周日'],axisLine:{lineStyle:{color:'rgba(255,255,255,0.1)'}},axisLabel:{color:'rgba(255,255,255,0.5)'}},
    yAxis:{type:'value',splitLine:{lineStyle:{color:'rgba(255,255,255,0.05)'}},axisLabel:{color:'rgba(255,255,255,0.5)'}},
    series:[{data:[150,230,224,218,135,147,260],type:'line',smooth:true,lineStyle:{color:'#2563EB',width:2},areaStyle:{color:new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(0,212,255,0.3)'},{offset:1,color:'rgba(0,212,255,0)'}])},symbol:'circle',symbolSize:6,itemStyle:{color:'#2563EB'}}]
  })
  const p = echarts.init(pieRef.value)
  p.setOption({
    tooltip:{trigger:'item',formatter:'{b}: {c}'},
    series:[{type:'pie',radius:['35%','55%'],center:['40%','50%'],label:{show:true,color:'rgba(255,255,255,0.85)',fontSize:13,fontWeight:500,position:'outside'},labelLine:{show:true,length:10,length2:15},data:[{value:3,name:'网络爬虫',itemStyle:{color:'#2563EB'}},{value:2,name:'API接口',itemStyle:{color:'#F97316'}},{value:1,name:'数据库',itemStyle:{color:'#22C55E'}}]}]
  })
}

onMounted(async () => { initCharts(); await load() })
</script>
<style scoped>
.stat-card { background:rgba(255,255,255,0.06) !important; backdrop-filter:blur(20px); border:1px solid rgba(255,255,255,0.10) !important; border-radius:12px; }
:deep(.el-card__body) { padding:20px 24px; }
</style>
