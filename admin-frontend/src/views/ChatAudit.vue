<template>
  <div class="page-container">
    <h2 style="color:#f1f5f9; font-size:20px; margin-bottom:16px">聊天审计</h2>
    <el-table :data="messages" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"/>
      <el-table-column prop="senderId" label="发送者" width="80"/>
      <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip/>
      <el-table-column prop="sensitiveLevel" label="敏感等级" width="100">
        <template #default="{row}">
          <el-tag :type="row.sensitiveLevel=='high'?'danger':row.sensitiveLevel=='medium'?'warning':row.sensitiveLevel=='low'?'warning':'success'" size="small">{{ {normal:'正常',low:'低敏感',medium:'中敏感',high:'高敏感'}[row.sensitiveLevel]||row.sensitiveLevel }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isBlocked" label="拦截" width="60">
        <template #default="{row}"><el-tag :type="row.isBlocked?'danger':'success'" size="small">{{ row.isBlocked?'是':'否' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createdAt" label="时间" width="180"/>
      <el-table-column label="操作" width="100">
        <template #default="{row}"><el-button size="small" type="danger" @click="del(row.id)">删除</el-button></template>
      </el-table-column>
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
const h = ()=>({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')) })
const messages = ref([]), loading = ref(false)
async function load(){loading.value=true;try{const r=await fetch('/api/chat/messages?limit=200',{headers:h()});if(r.ok)messages.value=await r.json()}catch{}loading.value=false}
async function del(id:number){await fetch('/api/chat/messages/'+id,{method:'DELETE',headers:h()});ElMessage.success('已删除');load()}
onMounted(load)
</script>
