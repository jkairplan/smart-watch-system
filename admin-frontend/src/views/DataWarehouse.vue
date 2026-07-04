<template>
  <div class="page-container">
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px">
      <h2 style="color:#f1f5f9; font-size:20px">数据仓库</h2>
      <el-button type="primary" @click="dialog=true">新增数据</el-button>
    </div>
    <el-table :data="items" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"/><el-table-column prop="tableName" label="表名" width="150"/>
      <el-table-column prop="data" label="数据" min-width="200" show-overflow-tooltip/>
      <el-table-column prop="tags" label="标签" width="180"/>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}"><el-tag :type="row.status=='cleaned'?'success':row.status=='raw'?'warning':'info'">{{ {cleaned:'已清洗',raw:'未清洗',sorted:'已整理',archived:'已归档'}[row.status]||row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{row}"><el-button size="small" @click="del(row.id)" type="danger">删除</el-button></template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialog" title="新增数据" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="表名"><el-input v-model="form.tableName"/></el-form-item>
        <el-form-item label="数据(JSON)"><el-input v-model="form.data" type="textarea" :rows="4"/></el-form-item>
        <el-form-item label="标签"><el-input v-model="form.tags"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
const h = ()=>({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')), 'Content-Type':'application/json' })
const items = ref([]), loading = ref(false), dialog = ref(false)
const form = ref({ tableName:'', data:'', tags:'' })
async function load(){loading.value=true;try{const r=await fetch('/api/datawarehouse',{headers:h()});if(r.ok)items.value=await r.json()}catch{}loading.value=false}
async function save(){await fetch('/api/datawarehouse',{method:'POST',headers:h(),body:JSON.stringify(form.value)});dialog.value=false;ElMessage.success('保存成功');load()}
async function del(id:number){await ElMessageBox.confirm('确认删除？');await fetch('/api/datawarehouse/'+id,{method:'DELETE',headers:h()});ElMessage.success('已删除');load()}
onMounted(load)
</script>
