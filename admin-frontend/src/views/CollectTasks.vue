<template>
  <div class="page-container">
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px">
      <h2 style="color:#f1f5f9; font-size:20px">采集任务管理</h2>
      <el-button type="primary" @click="openDialog()">新增任务</el-button>
    </div>
    <el-table :data="items" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"/><el-table-column prop="name" label="任务名称"/>
      <el-table-column prop="mode" label="模式" width="100"><template #default="{row}"><el-tag>{{ row.mode=='cron'?'定时':'实时' }}</el-tag></template></el-table-column>
      <el-table-column prop="cronExpr" label="Cron" width="140"/>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="row.status=='running'?'success':row.status=='paused'?'warning':'info'">{{ {running:'运行中',paused:'已暂停',stopped:'已停止',failed:'失败'}[row.status]||row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="retryTimes" label="重试" width="60"/>
      <el-table-column label="操作" width="220">
        <template #default="{row}">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" :type="row.status=='running'?'warning':'success'" @click="toggle(row)">{{ row.status=='running'?'暂停':'启动' }}</el-button>
          <el-button size="small" type="danger" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialog" :title="editing?'编辑任务':'新增任务'" width="480px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="任务名称"><el-input v-model="form.name"/></el-form-item>
        <el-form-item label="数据源ID"><el-input-number v-model="form.dataSourceId" :min="1"/></el-form-item>
        <el-form-item label="采集模式"><el-select v-model="form.mode"><el-option label="定时" value="cron"/><el-option label="实时" value="realtime"/></el-select></el-form-item>
        <el-form-item label="Cron表达式"><el-input v-model="form.cronExpr" placeholder="0 */5 * * * ?"/></el-form-item>
        <el-form-item label="重试次数"><el-input-number v-model="form.retryTimes" :min="0" :max="10"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
const h = ()=>({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')), 'Content-Type':'application/json' })
const items = ref([]), loading = ref(false), dialog = ref(false), editing = ref(false)
const form = ref({ name:'', dataSourceId:1, mode:'cron', cronExpr:'', retryTimes:3 })
async function load(){loading.value=true;try{const r=await fetch('/api/tasks',{headers:h()});if(r.ok)items.value=await r.json()}catch{}loading.value=false}
function openDialog(row?:any){editing.value=!!row;form.value=row?{...row}:{name:'',dataSourceId:1,mode:'cron',cronExpr:'',retryTimes:3};dialog.value=true}
async function save(){
  const url = editing.value?'/api/tasks/'+form.value.id:'/api/tasks'
  await fetch(url,{method:editing.value?'PUT':'POST',headers:h(),body:JSON.stringify(form.value)})
  dialog.value=false;ElMessage.success('保存成功');load()
}
async function toggle(row:any){
  const newStatus = row.status=='running'?'paused':'running'
  await fetch('/api/tasks/'+row.id,{method:'PUT',headers:h(),body:JSON.stringify({status:newStatus})})
  ElMessage.success(newStatus=='running'?'已启动':'已暂停');load()
}
async function del(id:number){await ElMessageBox.confirm('确认删除？');await fetch('/api/tasks/'+id,{method:'DELETE',headers:h()});ElMessage.success('已删除');load()}
onMounted(load)
</script>
