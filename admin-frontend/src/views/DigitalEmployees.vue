<template>
  <div class="page-container">
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px">
      <h2 style="color:#f1f5f9; font-size:20px">数字员工管理</h2>
      <el-button type="primary" @click="openDialog()">新增员工</el-button>
    </div>
    <el-table :data="items" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"/>
      <el-table-column prop="name" label="名称"/>
      <el-table-column prop="description" label="描述" show-overflow-tooltip/>
      <el-table-column prop="isActive" label="状态" width="80">
        <template #default="{row}"><el-tag :type="row.isActive?'success':'danger'" size="small">{{ row.isActive?'启用':'停用' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{row}">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" @click="bindTools(row)">绑定工具</el-button>
          <el-button size="small" type="danger" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialog" :title="editing?'编辑员工':'新增员工'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name"/></el-form-item>
        <el-form-item label="头像"><el-input v-model="form.avatar" placeholder="emoji"/></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description"/></el-form-item>
        <el-form-item label="技能"><el-input v-model="form.skills" type="textarea" :rows="3"/></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.isActive"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
    <el-dialog v-model="toolDialog" title="绑定工具" width="480px">
      <el-checkbox-group v-model="selectedTools">
        <el-checkbox v-for="t in tools" :key="t.id" :label="t.id" style="color:#f1f5f9">{{ t.icon }} {{ t.name }}</el-checkbox>
      </el-checkbox-group>
      <template #footer><el-button @click="toolDialog=false">关闭</el-button><el-button type="primary" @click="saveTools">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
const h = ()=>({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')), 'Content-Type':'application/json' })
const items = ref([]), tools = ref([]), loading = ref(false), dialog = ref(false), toolDialog = ref(false), editing = ref(false)
const form = ref({ name:'', avatar:'🤖', description:'', skills:'', isActive:true })
const selectedTools = ref<number[]>([])
const empId = ref(0)

async function load(){loading.value=true;try{const r=await fetch('/api/digital_employees',{headers:h()});if(r.ok)items.value=await r.json();const t=await fetch('/api/tools',{headers:h()});if(t.ok)tools.value=await t.json()}catch{}loading.value=false}
function openDialog(row?:any){editing.value=!!row;form.value=row?{...row}:{name:'',avatar:'🤖',description:'',skills:'',isActive:true};dialog.value=true}
async function save(){await fetch(editing.value?'/api/digital_employees/'+form.value.id:'/api/digital_employees',{method:editing.value?'PUT':'POST',headers:h(),body:JSON.stringify(form.value)});dialog.value=false;ElMessage.success('保存成功');load()}
async function bindTools(row:any){empId.value=row.id;selectedTools.value=[];try{const r=await fetch('/api/digital_employees/'+row.id+'/tools',{headers:h()});if(r.ok){const t=await r.json();selectedTools.value=t.map((x:any)=>x.id)}}catch{}toolDialog.value=true}
async function saveTools(){await fetch('/api/digital_employees/'+empId.value+'/tools',{method:'POST',headers:h(),body:JSON.stringify({toolIds:selectedTools.value})});toolDialog.value=false;ElMessage.success('已绑定')}
async function del(id:number){await ElMessageBox.confirm('确认删除？');await fetch('/api/digital_employees/'+id,{method:'DELETE',headers:h()});ElMessage.success('已删除');load()}
onMounted(load)
</script>
