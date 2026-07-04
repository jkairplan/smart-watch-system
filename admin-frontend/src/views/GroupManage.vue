<template>
  <div class="page-container">
    <h2 style="color:#f1f5f9; font-size:22px; font-weight:700; margin-bottom:20px">群管理</h2>
    <el-table :data="groups" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"/>
      <el-table-column prop="name" label="群名称"/>
      <el-table-column prop="memberCount" label="成员数" width="80"/>
      <el-table-column prop="isBanned" label="状态" width="80">
        <template #default="{row}"><el-tag :type="row.isBanned?'danger':'success'" size="small">{{ row.isBanned?'已封禁':'正常' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="announcement" label="公告" min-width="200" show-overflow-tooltip/>
      <el-table-column label="操作" width="280">
        <template #default="{row}">
          <el-button size="small" :type="row.isBanned?'success':'warning'" @click="toggleBan(row)">{{ row.isBanned?'解封':'封禁' }}</el-button>
          <el-button size="small" @click="showAnn(row)">公告</el-button>
          <el-button size="small" @click="showMembers(row)">成员</el-button>
          <el-button size="small" type="danger" @click="disband(row.id)">解散</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="annDialog" title="设置公告" width="480px">
      <el-input v-model="annText" type="textarea" :rows="3"/>
      <template #footer><el-button @click="annDialog=false">取消</el-button><el-button type="primary" @click="saveAnn">发布</el-button></template>
    </el-dialog>
    <el-dialog v-model="memberDialog" title="成员列表" width="420px">
      <div v-for="m in members" :key="m.id" style="display:flex; align-items:center; gap:12px; padding:8px 0; border-bottom:1px solid rgba(255,255,255,0.06)">
        <div style="width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#2563EB,#a855f7);display:flex;align-items:center;justify-content:center;font-size:14px;color:#fff">{{ (m.name||'?')[0] }}</div>
        <div><div style="color:#f1f5f9;font-size:14px">{{ m.name }}</div><div style="color:#f0f4ff;font-size:12px">{{ {owner:'群主',admin:'管理员',member:'成员'}[m.role]||m.role }}</div></div>
      </div>
      <div style="margin-top:16px"><el-button @click="memberDialog=false">关闭</el-button></div>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
const h = ()=>({ 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')), 'Content-Type':'application/json' })
const groups = ref([]), loading = ref(false), annDialog = ref(false), memberDialog = ref(false), annText = ref('')
const annGroup = ref<any>(null), members = ref([])
async function load(){loading.value=true;try{const r=await fetch('/api/groups/admin/list',{headers:h()});if(r.ok)groups.value=await r.json()}catch{}loading.value=false}
async function toggleBan(g:any){await fetch(`/api/groups/admin/${g.id}/ban?ban=${g.isBanned?0:1}`,{method:'PUT',headers:h()});g.isBanned=g.isBanned?0:1;ElMessage.success(g.isBanned?'已封禁':'已解封')}
function showAnn(g:any){annGroup.value=g;annText.value=g.announcement||'';annDialog.value=true}
async function saveAnn(){await fetch(`/api/groups/admin/${annGroup.value.id}/announcement?announcement=${encodeURIComponent(annText.value)}`,{method:'POST',headers:h()});annDialog.value=false;ElMessage.success('已发布');load()}
async function showMembers(g:any){try{const r=await fetch(`/api/groups/${g.id}/members`);if(r.ok)members.value=await r.json()}catch{}memberDialog.value=true}
async function disband(id:number){await ElMessageBox.confirm('确认解散？');await fetch('/api/groups/admin/'+id,{method:'DELETE',headers:h()});ElMessage.success('已解散');load()}
onMounted(load)
</script>
