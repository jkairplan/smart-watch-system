<template>
  <div class="page-container">
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px">
      <h2 style="color:#f1f5f9; font-size:20px">数据源管理</h2>
      <el-button type="primary" @click="openDialog()">新增数据源</el-button>
    </div>
    <el-table :data="items" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"/>
      <el-table-column prop="name" label="名称"/>
      <el-table-column prop="type" label="类型" width="120">
        <template #default="{row}"><el-tag>{{ row.type=='web_crawler'?'网页爬虫':'API接口' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="isActive" label="状态" width="80">
        <template #default="{row}"><el-tag :type="row.isActive?'success':'danger'" size="small">{{ row.isActive?'启用':'停用' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180"/>
      <el-table-column label="操作" width="200">
        <template #default="{row}">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialog" :title="editing?'编辑数据源':'新增数据源'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name"/></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type"><el-option label="网页爬虫" value="web_crawler"/><el-option label="API接口" value="api"/></el-select>
        </el-form-item>
        <el-form-item label="配置"><el-input v-model="form.config" type="textarea" :rows="3"/></el-form-item>
        <el-form-item label="鉴权"><el-input v-model="form.authInfo" type="textarea" :rows="2"/></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.isActive"/></el-form-item>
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
const form = ref({ name:'', type:'web_crawler', config:'', authInfo:'', isActive:1 })
async function load(){loading.value=true;try{const r=await fetch('/api/datasources',{headers:h()});if(r.ok)items.value=await r.json()}catch{}loading.value=false}
function openDialog(row?:any){editing.value=!!row;form.value=row?{...row}:{name:'',type:'web_crawler',config:'',authInfo:'',isActive:1};dialog.value=true}
async function save(){const body={...form.value,isActive:form.value.isActive?1:0};await fetch(editing.value?'/api/datasources/'+form.value.id:'/api/datasources',{method:editing.value?'PUT':'POST',headers:h(),body:JSON.stringify(body)});dialog.value=false;ElMessage.success('保存成功');load()}
async function del(id:number){await ElMessageBox.confirm('确认删除？');await fetch('/api/datasources/'+id,{method:'DELETE',headers:h()});ElMessage.success('已删除');load()}
onMounted(load)
</script>
