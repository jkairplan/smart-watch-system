<template>
  <div class="page-container">
    <h2 style="color:#f1f5f9; font-size:20px; margin-bottom:16px">数据清洗</h2>
    <el-alert title="系统通过 AI 智能识别 + 预设规则自动清洗脏数据，支持人工修正" type="info" :closable="false" show-icon style="margin-bottom:20px" />
    <el-table :data="warehouse" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"/>
      <el-table-column prop="tableName" label="数据表" width="150"/>
      <el-table-column prop="data" label="数据内容" min-width="200" show-overflow-tooltip/>
      <el-table-column prop="tags" label="标签" width="180"/>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="row.status=='cleaned'?'success':row.status=='raw'?'warning':'info'">{{ {cleaned:'已清洗',raw:'未清洗',sorted:'已整理',archived:'已归档'}[row.status]||row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{row}">
          <el-button size="small" @click="editStatus(row)">调整</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialog" title="调整状态" width="360px">
      <el-select v-model="newStatus" style="width:100%">
        <el-option label="未清洗" value="raw"/><el-option label="已清洗" value="cleaned"/>
        <el-option label="已整理" value="sorted"/><el-option label="已归档" value="archived"/>
      </el-select>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
const h = ()=>({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')), 'Content-Type':'application/json' })
const warehouse = ref([]), loading = ref(false), dialog = ref(false), newStatus = ref('cleaned')
const editingId = ref<number>(0)
async function load(){loading.value=true;try{const r=await fetch('/api/datawarehouse',{headers:h()});if(r.ok)warehouse.value=await r.json()}catch{}loading.value=false}
function editStatus(row:any){editingId.value=row.id;newStatus.value=row.status;dialog.value=true}
async function save(){await fetch('/api/datawarehouse/'+editingId.value,{method:'PUT',headers:h(),body:JSON.stringify({status:newStatus.value})});dialog.value=false;ElMessage.success('已更新');load()}
onMounted(load)
</script>
