<template>
  <div class="page-container">
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px">
      <h2 style="color:#f1f5f9; font-size:20px">用户管理</h2>
      <el-button type="primary" @click="showDialog=true">新增用户</el-button>
    </div>
    <el-table :data="users" stripe style="width:100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="isActive" label="状态" width="80">
        <template #default="{row}"><el-tag :type="row.isActive?'success':'danger'" size="small">{{ row.isActive?'正常':'禁用' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="isAdmin" label="角色" width="80">
        <template #default="{row}"><el-tag :type="row.isAdmin?'warning':''" size="small">{{ row.isAdmin?'管理员':'用户' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="200">
        <template #default="{row}">
          <el-button size="small" @click="editUser(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="delUser(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" :title="editing?'编辑用户':'新增用户'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.passwordHash" type="password" show-password /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.isActive" /></el-form-item>
        <el-form-item label="管理员"><el-switch v-model="form.isAdmin" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button type="primary" @click="saveUser">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const h = () => ({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')) })
const users = ref<any[]>([])
const loading = ref(false)
const showDialog = ref(false)
const editing = ref(false)
const form = ref({ username:'', passwordHash:'', isActive:true, isAdmin:false })

async function load() { loading.value=true; try{const r=await fetch('/api/users',{headers:h()});if(r.ok)users.value=await r.json()}catch{}loading.value=false }
async function saveUser() {
  if(editing.value){
    await fetch(`/api/users/${(form.value as any).id}`,{method:'PUT',headers:{...h(),'Content-Type':'application/json'},body:JSON.stringify(form.value)})
  } else {
    await fetch('/api/users',{method:'POST',headers:{...h(),'Content-Type':'application/json'},body:JSON.stringify(form.value)})
  }
  showDialog.value=false; ElMessage.success('保存成功'); load()
}
function editUser(row:any) { editing.value=true; form.value={...row,passwordHash:''}; showDialog.value=true }
async function delUser(id:number) {
  await ElMessageBox.confirm('确认删除？'); await fetch('/api/users/'+id,{method:'DELETE',headers:h()}); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
