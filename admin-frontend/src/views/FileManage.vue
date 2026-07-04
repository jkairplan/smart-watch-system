<template>
  <div class="page-container">
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px">
      <h2 style="color:#f1f5f9; font-size:20px">文件管理</h2>
      <el-upload :http-request="uploadFile" :show-file-list="false"><el-button type="primary">上传文件</el-button></el-upload>
    </div>
    <el-table :data="files" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"/>
      <el-table-column prop="name" label="文件名" min-width="200" show-overflow-tooltip/>
      <el-table-column prop="size" label="大小" width="100">
        <template #default="{row}">{{ (row.size/1024).toFixed(1) }} KB</template>
      </el-table-column>
      <el-table-column prop="type" label="类型" width="120" show-overflow-tooltip/>
      <el-table-column prop="source" label="来源" width="80">
        <template #default="{row}"><el-tag :type="row.source=='admin'?'':'success'" size="small">{{ row.source=='admin'?'管理端':'聊天' }}</el-tag></template>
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
import type { UploadRequestOptions } from 'element-plus'
const h = ()=>({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')) })
const files = ref([]), loading = ref(false)
async function load(){loading.value=true;try{const r=await fetch('/api/files/list?limit=200',{headers:h()});if(r.ok)files.value=await r.json()}catch{}loading.value=false}
async function uploadFile(options:UploadRequestOptions){
  const fd = new FormData(); fd.append('file', options.file)
  const r = await fetch('/api/files/upload',{method:'POST',headers:{'Authorization':'Bearer '+sessionStorage.getItem('token') || localStorage.getItem('token')},body:fd})
  if(r.ok){ElMessage.success('上传成功');load()}
}
async function del(id:number){await fetch('/api/files/'+id,{method:'DELETE',headers:h()});ElMessage.success('已删除');load()}
onMounted(load)
</script>
