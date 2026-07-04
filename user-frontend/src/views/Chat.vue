<template>
  <div style="display:flex; height:100%; background:rgba(15,23,42,0.4)">
    <!-- Sidebar: Contacts -->
    <div style="width:280px; flex-shrink:0; border-right:1px solid rgba(255,255,255,0.06); display:flex; flex-direction:column; background:rgba(15,23,42,0.6)">
    <div style="padding:16px; border-bottom:1px solid rgba(255,255,255,0.06)">
      <div style="display:flex; gap:6px; align-items:center">
        <el-input v-model="searchText" placeholder="搜索用户..." size="small" clearable @keyup.enter="searchUser" @change="searchUser" style="flex:1" />
        <el-badge :value="invitations.length" :hidden="invitations.length===0" :max="99">
          <el-button size="small" @click="showInvitationDialog=true" circle style="font-size:16px">
            <el-icon><Bell /></el-icon>
          </el-button>
        </el-badge>
      </div>
    </div>
      <el-tabs v-model="tab" style="padding:0 12px">
        <el-tab-pane label="消息" name="chat">
          <div style="overflow-y:auto; flex:1; max-height:calc(100vh - 200px)">
            <div v-for="c in contacts" :key="c.id" class="contact-item" :class="{active:activeContact?.id===c.id}" @click="selectContact(c)">
              <div style="width:40px;height:40px;border-radius:50%;background:linear-gradient(135deg,#00d4ff,#a855f7);display:flex;align-items:center;justify-content:center;color:#fff;font-size:14px;flex-shrink:0">{{ (c.name||'?')[0] }}</div>
              <div style="flex:1;min-width:0">
                <div style="display:flex;justify-content:space-between">
                  <span style="color:#e2e8f0;font-size:14px;font-weight:500">{{ c.name }}</span>
                  <span v-if="unreadCounts[chatKey(c)]" style="margin-left:auto;background:#ef4444;color:#fff;border-radius:10px;min-width:20px;height:20px;line-height:20px;text-align:center;font-size:12px;padding:0 6px;flex-shrink:0">{{ unreadCounts[chatKey(c)] > 10 ? '10+' : unreadCounts[chatKey(c)] }}</span>
              <span style="color:#64748b;font-size:11px;flex-shrink:0">{{ c.type=='group'?'群':'好友' }}</span>
                </div>
                <div style="color:#64748b;font-size:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">{{ c.lastMsg||'' }}</div>
              </div>
            </div>
            <div v-if="contacts.length===0" style="text-align:center;color:#64748b;padding:40px;font-size:13px">暂无聊天</div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="通讯录" name="contacts">
          <div style="padding:8px 0;color:#94a3b8;font-size:12px;font-weight:600">好友</div>
          <div v-for="f in friends" :key="f.id" class="contact-item" @click="selectContact({id:f.id,name:f.name,type:'friend',avatarColor:f.avatarColor})">
            <div style="width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#22c55e,#16a34a);display:flex;align-items:center;justify-content:center;color:#fff;font-size:13px">{{ (f.name||'?')[0] }}</div>
            <span style="color:#e2e8f0;font-size:14px;margin-left:10px">{{ f.name }}</span>
          </div>
          <div style="padding:8px 0;color:#94a3b8;font-size:12px;font-weight:600;margin-top:12px">数字员工</div>
          <div v-for="a in assistants" :key="a.id" class="contact-item" @click="selectContact({id:a.id,name:a.name,type:'assistant',assistantId:a.id,avatar:a.avatar})">
            <div style="width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#f59e0b,#d97706);display:flex;align-items:center;justify-content:center;font-size:18px">{{ a.avatar }}</div>
            <span style="color:#e2e8f0;font-size:14px;margin-left:10px">{{ a.name }}</span>
          </div>
          <div style="padding:8px 0;color:#94a3b8;font-size:12px;font-weight:600;margin-top:12px">我的群聊</div>
          <el-button size="small" style="width:calc(100% - 4px); margin:0 2px 8px" @click="openCreateGroup">
            <el-icon><Plus /></el-icon> 创建群聊
          </el-button>
          <div v-for="g in myGroups" :key="g.id" class="contact-item" @click="selectGroup(g)">
            <div style="width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#2563EB,#06b6d4);display:flex;align-items:center;justify-content:center;color:#fff;font-size:13px">{{ (g.name||'群')[0] }}</div>
            <span style="color:#e2e8f0;font-size:14px;margin-left:10px;flex:1">{{ g.name }}</span>
            <span style="color:#64748b;font-size:11px">{{ g.memberCount }}人</span>
          </div>
          <div v-if="myGroups.length===0" style="text-align:center;color:#64748b;padding:12px;font-size:12px">暂无群聊，点击上方按钮创建</div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- Chat Area -->
    <div style="flex:1; display:flex; flex-direction:column">
      <div v-if="activeContact" style="height:100%;display:flex;flex-direction:column">
        <div style="padding:12px 20px; border-bottom:1px solid rgba(255,255,255,0.06); display:flex; align-items:center; gap:12px">
          <div style="width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#00d4ff,#a855f7);display:flex;align-items:center;justify-content:center;color:#fff;font-size:14px">{{ (activeContact.name||'?')[0] }}</div>
          <span style="color:#e2e8f0;font-size:16px;font-weight:600">{{ activeContact.name }}</span>
          <span v-if="activeContact.isBanned" style="color:#ef4444;font-size:12px;margin-left:8px">(群已封禁)</span>
          <el-button v-if="activeContact.type==='group' && activeContact.createdBy===userId" size="small" type="danger" plain @click="dissolveGroup" style="margin-left:auto">解散群</el-button>
          <el-button v-if="activeContact.type==='friend'" size="small" type="danger" plain @click="deleteFriend" style="margin-left:8px">删除好友</el-button>
        </div>
        <div ref="msgArea" style="flex:1; overflow-y:auto; padding:16px; display:flex; flex-direction:column; gap:8px">
          <div v-for="(m,i) in chatMessages" :key="i" :style="{alignSelf:m.senderId==userId?'flex-end':'flex-start', maxWidth:'75%'}">
                <div v-if="m.senderId!=userId" style="display:flex; align-items:center; gap:6px; margin-bottom:4px">
      <div :style="{width:'24px',height:'24px',borderRadius:'50%',background:userColor(m.senderId),display:'flex',alignItems:'center',justifyContent:'center',color:'#fff',fontSize:'11px',fontWeight:600,flexShrink:0}">{{ (m.senderName||'?')[0] }}</div>
      <span style="color:#e2e8f0;font-size:13px;font-weight:600">{{ m.senderName }}</span>
    </div>
            <div v-if="m.content.startsWith('{') && m.content.includes('weather_card')" :class="'weather-card ' + weatherClass(m.content)">
              <div style="font-size:18px;font-weight:700;color:#f59e0b">{{ parseJson(m.content)?.city||'未知城市' }}</div>
              <div style="display:flex;align-items:center;gap:8px;margin-top:4px">
                <span style="font-size:24px">{{ parseJson(m.content)?.condition||'?' }}</span>
                <span style="font-size:20px;font-weight:600;color:#e2e8f0">{{ parseJson(m.content)?.temperature||'?' }}</span>
              </div>
              <div style="font-size:12px;color:#94a3b8;margin-top:4px">💨 {{ parseJson(m.content)?.wind||'?' }} 💧 {{ parseJson(m.content)?.humidity||'?' }}</div>
            </div>
            <div v-else-if="m.msgType==='file'" style="background:rgba(99,102,241,0.15); padding:8px 14px; border-radius:12px; color:#e2e8f0; font-size:14px; line-height:1.5; display:flex; align-items:center; gap:8px">
              <el-icon style="font-size:20px"><Files /></el-icon>
              <a :href="m.filePath||'#'" target="_blank" style="color:#818cf8;text-decoration:none">{{ m.content }}</a>
            </div>
            <div v-else :style="{background:m.senderId==userId?'rgba(0,212,255,0.15)':'rgba(168,85,247,0.15)', padding:'8px 14px', borderRadius:'12px', color:'#e2e8f0', fontSize:'14px', lineHeight:1.5}">{{ m.content }}</div>
            <div v-if="m.isBlocked" style="color:#ef4444;font-size:11px;margin-top:2px">⛔ 该消息因敏感内容被屏蔽</div>
          </div>
        </div>
        <div v-if="activeContact.isBanned" style="padding:12px 20px; text-align:center; color:#ef4444; font-size:13px; background:rgba(239,68,68,0.1)">
          该群已被管理员封禁
        </div>
        <div v-else style="padding:12px 20px; border-top:1px solid rgba(255,255,255,0.06)">
          <div style="display:flex; gap:8px; align-items:center">
            <el-popover trigger="click" placement="top" width="240">
              <template #reference>
                <el-button style="font-size:20px; flex-shrink:0">😊</el-button>
              </template>
              <div style="display:flex;flex-wrap:wrap;gap:6px;font-size:22px;padding:8px">
                <span v-for="e in emojis" :key="e" style="cursor:pointer" @click="addEmoji(e)">{{ e }}</span>
              </div>
            </el-popover>
            <el-input
              v-model="msgText"
              :placeholder="activeContact.type==='assistant'?'给助手发送消息...':'输入消息...'"
              @keyup.enter="sendMessage"
            />
            <el-button @click="sendFile" title="发送文件">
              <el-icon><UploadFilled /></el-icon>
            </el-button>
            <el-button type="primary" @click="sendMessage" title="发送">
              <el-icon><Promotion /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
      <div v-else style="flex:1;display:flex;align-items:center;justify-content:center;color:#64748b;font-size:15px">
        选择一个联系人开始聊天
      </div>
    </div>
  </div>

  <!-- 创建群聊弹窗 -->
  <el-dialog v-model="createGroupDialog" title="创建群聊" width="420px">
    <el-form>
      <el-form-item label="群名称">
        <el-input v-model="newGroupName" placeholder="输入群名称" />
      </el-form-item>
      <el-form-item label="选择好友">
        <div style="max-height:260px; overflow-y:auto">
          <div v-for="f in friends" :key="f.id" style="display:flex; align-items:center; gap:8px; padding:6px 0">
            <el-checkbox v-model="selectedMemberIds" :label="f.id" :key="f.id">{{ f.name }}</el-checkbox>
          </div>
          <div v-if="friends.length===0" style="color:#64748b; font-size:13px; text-align:center; padding:20px">暂无好友可邀请</div>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="createGroupDialog=false">取消</el-button>
      <el-button type="primary" @click="doCreateGroup" :loading="creatingGroup">创建</el-button>
    </template>
  </el-dialog>

  <!-- 搜索结果弹窗 -->
  <el-dialog v-model="showSearchResults" title="搜索结果" width="400px">
    <div v-if="searchResults.length===0" style="text-align:center; color:#64748b; padding:30px; font-size:14px">未找到匹配的用户</div>
    <div v-for="u in searchResults" :key="u.id" style="display:flex; align-items:center; justify-content:space-between; padding:10px 0; border-bottom:1px solid rgba(255,255,255,0.06)">
      <div style="display:flex; align-items:center; gap:10px">
        <div style="width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#22c55e,#16a34a);display:flex;align-items:center;justify-content:center;color:#fff;font-size:14px">{{ (u.username||"?")[0] }}</div>
        <span style="color:#e2e8f0;font-size:14px">{{ u.username }}</span>
      </div>
      <el-button v-if="!isFriend(u.id)" size="small" type="primary" @click="sendFriendReq(u)">添加好友</el-button>
      <el-button v-else size="small" @click="goChat(u)">发消息</el-button>
    </div>
  </el-dialog>

  <!-- 好友请求弹窗 -->
  <el-dialog v-model="showFriendReqs" title="好友请求" width="400px">
    <div v-if="friendRequests.length===0" style="text-align:center; color:#64748b; padding:30px; font-size:14px">暂无好友请求</div>
    <div v-for="req in friendRequests" :key="(req.requestId || req.id)" style="display:flex; align-items:center; justify-content:space-between; padding:12px 0; border-bottom:1px solid rgba(255,255,255,0.06)">
      <div style="display:flex; align-items:center; gap:10px">
        <div style="width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#22c55e,#16a34a);display:flex;align-items:center;justify-content:center;color:#fff;font-size:14px">{{ (req.senderName||"?")[0] }}</div>
        <div>
          <div style="color:#e2e8f0; font-size:14px; font-weight:500">{{ req.senderName }}</div>
          <div style="color:#64748b; font-size:12px">请求添加你为好友</div>
        </div>
      </div>
      <div style="display:flex; gap:6px">
        <el-button size="small" type="primary" @click="acceptFriendReq(req)">同意</el-button>
        <el-button size="small" @click="rejectFriendReq(req)">拒绝</el-button>
      </div>
    </div>
  </el-dialog>


  <input ref="fileInput" type="file" style="display:none" @change="onFileSelected" />

  <!-- 群邀请弹窗 -->
  <el-dialog v-model="showInvitationDialog" title="群邀请" width="400px">
    <div v-if="invitations.length===0" style="text-align:center; color:#64748b; padding:30px; font-size:14px">
      暂无待处理的群邀请
    </div>
    <div v-for="inv in invitations" :key="inv.id" style="display:flex; align-items:center; justify-content:space-between; padding:12px 0; border-bottom:1px solid rgba(255,255,255,0.06)">
      <div style="display:flex; align-items:center; gap:10px">
        <div style="width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#2563EB,#06b6d4);display:flex;align-items:center;justify-content:center;color:#fff;font-size:14px">{{ (inv.groupName||'群')[0] }}</div>
        <div>
          <div style="color:#e2e8f0; font-size:14px; font-weight:500">{{ inv.groupName }}</div>
          <div style="color:#64748b; font-size:12px">邀请你加入群聊</div>
        </div>
      </div>
      <div style="display:flex; gap:6px">
        <el-button size="small" type="primary" @click="acceptInvitation(inv)">同意</el-button>
        <el-button size="small" @click="rejectInvitation(inv)">拒绝</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { io, Socket } from 'socket.io-client'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UploadFilled, Promotion, Plus, Files } from '@element-plus/icons-vue'
import { Bell } from '@element-plus/icons-vue'

const userId = Number(sessionStorage.getItem('chat_user_id') || localStorage.getItem('chat_user_id') || 0)
const msgText = ref('')
const searchText = ref('')
const tab = ref('chat')
const createGroupDialog = ref(false)
const newGroupName = ref('')
const selectedMemberIds = ref<number[]>([])
const creatingGroup = ref(false)
const unreadCounts = ref<Record<string, number>>({})
const recentConversations = ref<any[]>([])
const friendRequests = ref<any[]>([])
const showFriendReqs = ref(false)
const searchResults = ref<any[]>([])
const showSearchResults = ref(false)
const invitations = ref<any[]>([])
const showInvitationDialog = ref(false)
const activeContact = ref<any>(null)
const contacts = ref<any[]>([])
const friends = ref<any[]>([])
const myGroups = ref<any[]>([])
const assistants = ref<any[]>([])
const chatMessages = ref<any[]>([])
const msgArea = ref<HTMLElement|null>(null)
const fileInput = ref<HTMLElement|null>(null)
let socket: Socket | null = null

const emojis = ['😀','😂','🤣','😍','🥰','😎','🤩','😢','😡','👍','👎','👏','🔥','💯','🎉','❤️','💔','💀','✅','❌','⭐','✨','💪','🙏']

function chatKey(c: any) { return c.type === 'group' ? 'group_' + c.id : 'friend_' + c.id }

function isFriend(id: number) { return friends.value.some((f: any) => f.id === id) }

function parseJson(str: string) { try { return JSON.parse(str) } catch { return null } }

const userColors = ['#00d4ff','#a855f7','#22c55e','#f59e0b','#ef4444','#06b6d4','#ec4899','#8b5cf6','#14b8a6','#f97316']
function userColor(id: number) { return userColors[Math.abs(id) % userColors.length] }

function weatherClass(jsonStr: string) {
  const d = parseJson(jsonStr)
  if (!d || !d.condition) return ''
  const c = d.condition
  if (c.includes('晴')) return 'weather-sunny'
  if (c.includes('雨') || c.includes('雪') || c.includes('雷')) return 'weather-rain'
  if (c.includes('云')) return 'weather-cloudy'
  if (c.includes('雾')) return 'weather-foggy'
  return ''}

function authHeaders() {
  return { 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')), 'Content-Type': 'application/json' }
}

async function loadFriends() {
  try {
    const r = await fetch(`/api/friends/list?userId=${userId}`, { headers: authHeaders() })
    if (r.ok) friends.value = await r.json()
  } catch {}
}

async function loadGroups() {
  try {
    const r = await fetch(`/api/groups?userId=${userId}`, { headers: authHeaders() })
    if (r.ok) {
      myGroups.value = await r.json()
      if (socket?.connected) {
        myGroups.value.forEach((g: any) => socket.emit('join_room', { roomId: 'group_' + g.id }))
      }
    }
  } catch {}
}

async function loadAssistants() {
  try {
    const r = await fetch('/api/assistants/list')
    if (r.ok) assistants.value = await r.json()
  } catch {}
}

async function loadFriendRequests() {
  try {
    const r = await fetch('/api/friends/requests?userId=' + userId, { headers: authHeaders() })
    if (r.ok) friendRequests.value = await r.json()
  } catch {}
}

async function acceptFriendReq(req: any) {
  try {
    const r = await fetch('/api/friends/respond', { method: 'POST', headers: authHeaders(), body: JSON.stringify({ requestId: (req.requestId || req.id), action: 'accept' }) })
    if (r.ok) {
      ElMessage.success('已添加 ' + req.senderName + ' 为好友')
      friendRequests.value = friendRequests.value.filter((x: any) => x.id !== req.id)
      showFriendReqs.value = false
      loadFriends()
    } else { const d = await r.json(); ElMessage.error(d.error || '操作失败') }
  } catch {}
}

async function rejectFriendReq(req: any) {
  try {
    const r = await fetch('/api/friends/respond', { method: 'POST', headers: authHeaders(), body: JSON.stringify({ requestId: (req.requestId || req.id), action: 'reject' }) })
    if (r.ok) {
      ElMessage.info('已拒绝 ' + req.senderName)
      friendRequests.value = friendRequests.value.filter((x: any) => x.id !== req.id)
      showFriendReqs.value = false
    } else { const d = await r.json(); ElMessage.error(d.error || '操作失败') }
  } catch {}
}

async function loadRecentConversations() {
  try {
    const r = await fetch('/api/chat/recent-conversations?userId=' + userId, { headers: authHeaders() })
    if (r.ok) recentConversations.value = await r.json()
  } catch {}
}

async function loadUnreadCounts() {
  try {
    const r = await fetch('/api/chat/unread-counts?userId=' + userId, { headers: authHeaders() })
    if (r.ok) unreadCounts.value = await r.json()
  } catch {}
}

async function loadContacts() {
  const recentMap: Record<string, any> = {}
  for (const r of recentConversations.value) {
    recentMap[r.type + '_' + r.id] = r
  }
  const all: any[] = []
  for (const f of friends.value) {
    const key = 'friend_' + f.id
    const r = recentMap[key]
    all.push({ id: f.id, name: f.name, type: 'friend', lastMsg: r ? r.content : '', lastTime: r ? r.time : '' })
  }
  for (const a of assistants.value) {
    all.push({ id: a.id, name: a.name, type: 'assistant', assistantId: a.id, avatar: a.avatar, lastMsg: '', lastTime: '' })
  }
  for (const g of myGroups.value) {
    const key = 'group_' + g.id
    const r = recentMap[key]
    all.push({ id: g.id, name: g.name, type: 'group', isBanned: g.isBanned, memberCount: g.memberCount, createdBy: g.createdBy, lastMsg: r ? r.content : (g.announcement || ''), lastTime: r ? r.time : '' })
  }
  all.sort((a: any, b: any) => {
    if (a.lastTime && b.lastTime) return b.lastTime.localeCompare(a.lastTime)
    if (a.lastTime) return -1
    if (b.lastTime) return 1
    return (a.name || '').localeCompare(b.name || '')
  })
  contacts.value = all
}

async function searchUser() {
  if (!searchText.value) return
  const name = searchText.value
  searchText.value = ''
  try {
    const r = await fetch('/api/auth/search-user?username=' + encodeURIComponent(name) + '&excludeUserId=' + userId, { headers: authHeaders() })
    if (r.ok) {
      const data = await r.json()
      const users = data.data || []
      if (users.length > 0) {
        searchResults.value = users
        showSearchResults.value = true
      } else {
        ElMessage.warning('未找到匹配的用户')
      }
    }
  } catch {}
}

function sendFriendReq(u: any) {
  showSearchResults.value = false
  ElMessageBox.confirm('是否添加 ' + u.username + ' 为好友？', '添加好友', {
    confirmButtonText: '发送请求', cancelButtonText: '取消'
  }).then(async () => {
    const r = await fetch('/api/friends/request', {
      method: 'POST', headers: authHeaders(),
      body: JSON.stringify({ senderId: userId, receiverId: u.id })
    })
    if (r.ok) ElMessage.success('好友请求已发送')
    else { const e = await r.json(); ElMessage.error(e.error || '请求失败') }
  }).catch(() => {})
}

function goChat(u: any) {
  showSearchResults.value = false
  selectContact({ id: u.id, name: u.username, type: 'friend', avatarColor: u.avatarColor })
}

async function markAsRead(c: any) {
  if (c.type === 'assistant') return
  const key = chatKey(c)
  if (unreadCounts.value[key]) unreadCounts.value[key] = 0
  try {
    await fetch('/api/chat/mark-read', {
      method: 'POST', headers: authHeaders(),
      body: JSON.stringify({ userId, chatType: c.type, chatId: c.id })
    })
  } catch {}
}

function openCreateGroup() {
  createGroupDialog.value = true
  newGroupName.value = ''
  selectedMemberIds.value = []
}

function selectContact(c: any) {
  activeContact.value = c
  markAsRead(c)
  loadMessages()
}

function selectGroup(g: any) {
  activeContact.value = { id: g.id, name: g.name, type: 'group', isBanned: g.isBanned, memberCount: g.memberCount, createdBy: g.createdBy }
  socket?.emit('join_room', { roomId: 'group_' + g.id })
  markAsRead(activeContact.value)
  loadMessages()
}

async function loadMessages() {
  if (!activeContact.value) return
  chatMessages.value = []
  try {
    let url = ''
    if (activeContact.value.type === 'group') {
      url = `/api/chat/messages?groupId=${activeContact.value.id}`
    } else if (activeContact.value.type === 'friend') {
      url = `/api/chat/messages?userId1=${userId}&userId2=${activeContact.value.id}`
    } else {
      return
    }
    const r = await fetch(url, { headers: authHeaders() })
    if (r.ok) chatMessages.value = await r.json()
  } catch {}
  nextTick(() => scrollToBottom())
}

function scrollToBottom() {
  nextTick(() => {
    if (msgArea.value) msgArea.value.scrollTop = msgArea.value.scrollHeight
  })
}

function addEmoji(e: string) { msgText.value += e }

function sendMessage() {
  if (!msgText.value.trim() || !activeContact.value || !socket) return
  if (activeContact.value.isBanned) { ElMessage.warning('该群已被封禁'); return }

  if (activeContact.value.type === 'assistant') {
    const assistantId = activeContact.value.assistantId || activeContact.value.id
    const msg = msgText.value
    chatMessages.value.push({ senderId: userId, content: msg, senderName: '我' })
    msgText.value = ''

    let endpoint = ''
    if (assistantId === 'xishi') endpoint = '/api/assistants/xishi/chat'
    else if (assistantId === 'weather') endpoint = '/api/assistants/weather/chat'
    else if (assistantId === 'poison') endpoint = '/api/assistants/poison/chat'
    else { chatMessages.value.push({ senderId: 0, content: '助手不可用', senderName: '系统' }); return }

    fetch(endpoint, {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message: msg, history: [] })
    }).then(r => r.json()).then(data => {
      chatMessages.value.push({ senderId: 0, content: data.reply, senderName: activeContact.value.name })
      scrollToBottom()
    }).catch(() => {
      chatMessages.value.push({ senderId: 0, content: '暂时无法回复', senderName: '系统' })
    })
    return
  }

  // @数字员工 群聊回复
  if (activeContact.value.type === 'group') {
    const atMatch = msgText.value.match(/^@(.+?)\s+(.*)/)
    if (atMatch) {
      const atName = atMatch[1]
      const atMsg = atMatch[2]
      const asst = assistants.value.find((a: any) => a.name === atName)
      if (asst) {
        const payload: any = { senderId: userId, content: msgText.value, msgType: 'text', groupId: activeContact.value.id }
        socket.emit('chat_message', payload)
        msgText.value = ''
        let ep = ''
        if (asst.id === 'xishi') ep = '/api/assistants/xishi/chat'
        else if (asst.id === 'weather') ep = '/api/assistants/weather/chat'
        else if (asst.id === 'poison') ep = '/api/assistants/poison/chat'
        if (ep) {
          fetch(ep, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ message: atMsg, history: [] }) })
            .then(r => r.json()).then(data => {
              socket.emit('chat_message', { senderId: 0, content: data.reply, msgType: 'text', groupId: activeContact.value.id, senderName: asst.name })
            }).catch(() => {})
        }
        return
      }
    }
  }

  const payload: any = {
    senderId: userId,
    content: msgText.value,
    msgType: 'text'
  }
  if (activeContact.value.type === 'group') payload.groupId = activeContact.value.id
  else if (activeContact.value.type === 'friend') payload.receiverId = activeContact.value.id

  socket.emit('chat_message', payload)
  msgText.value = ''
}

function sendFile() { fileInput.value?.click() }

async function onFileSelected(e: Event) {
  const input = e.target as HTMLInputElement
  if (!input.files?.length) return
  const fd = new FormData()
  fd.append('file', input.files[0])
  try {
    const r = await fetch('/api/files/upload', {
      method: 'POST',
      headers: { 'Authorization': 'Bearer ' + (sessionStorage.getItem('token') || localStorage.getItem('token')) },
      body: fd
    })
    if (r.ok) {
      const data = await r.json()
      if (socket && activeContact.value) {
        socket.emit('chat_message', {
          senderId: userId,
          content: `[文件] ${data.filename}`,
          msgType: 'file',
          filePath: data.path,
          ...(activeContact.value.type === 'group' ? { groupId: activeContact.value.id } : { receiverId: activeContact.value.id })
        })
      }
    }
  } catch {}
  input.value = '' as any
}

async function doCreateGroup() {
  if (!newGroupName.value.trim()) { ElMessage.warning('请输入群名称'); return }
  creatingGroup.value = true
  try {
    const r = await fetch('/api/groups', {
      method: 'POST', headers: authHeaders(),
      body: JSON.stringify({
        name: newGroupName.value,
        createdBy: userId,
        memberIds: [userId, ...selectedMemberIds.value]
      })
    })
    if (r.ok) {
      ElMessage.success('群聊已创建')
      createGroupDialog.value = false
      newGroupName.value = ''
      selectedMemberIds.value = []
      loadGroups()
    } else {
      const d = await r.json()
      ElMessage.error(d.error || '创建失败')
    }
  } catch { ElMessage.error('创建失败') }
  creatingGroup.value = false
}

async function loadInvitations() {
  try {
    const r = await fetch(`/api/groups/invitations?userId=${userId}`, { headers: authHeaders() })
    if (r.ok) invitations.value = await r.json()
  } catch {}
}

async function acceptInvitation(inv: any) {
  try {
    const r = await fetch(`/api/groups/${inv.groupId}/accept?userId=${userId}`, { method: 'POST', headers: authHeaders() })
    if (r.ok) {
      ElMessage.success(`已加入「${inv.groupName}」`)
      invitations.value = invitations.value.filter((i: any) => i.id !== inv.id)
      loadGroups()
    } else {
      const d = await r.json()
      ElMessage.error(d.error || '操作失败')
    }
  } catch { ElMessage.error('操作失败') }
}

async function rejectInvitation(inv: any) {
  try {
    const r = await fetch(`/api/groups/${inv.groupId}/reject?userId=${userId}`, { method: 'POST', headers: authHeaders() })
    if (r.ok) {
      ElMessage.info(`已拒绝「${inv.groupName}」`)
      invitations.value = invitations.value.filter((i: any) => i.id !== inv.id)
    } else {
      const d = await r.json()
      ElMessage.error(d.error || '操作失败')
    }
  } catch { ElMessage.error('操作失败') }
}

async function dissolveGroup() {
  try {
    await ElMessageBox.confirm(
      "确定要解散「" + activeContact.value.name + "」吗？群聊数据和成员将被全部清除。",
      "解散群聊",
      { confirmButtonText: "确认解散", cancelButtonText: "取消", type: "warning" }
    )
    const r = await fetch("/api/groups/" + activeContact.value.id + "/dissolve?userId=" + userId, {
      method: "POST", headers: authHeaders()
    })
    if (r.ok) {
      ElMessage.success("群已解散")
      activeContact.value = null
      loadGroups()
    } else {
      const d = await r.json()
      ElMessage.error(d.error || "解散失败")
    }
  } catch {}
}


async function deleteFriend() {
  try {
    await ElMessageBox.confirm('确定删除好友「' + activeContact.value.name + '」吗？', '删除好友', { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' })
    const r = await fetch('/api/friends?userId=' + userId + '&friendId=' + activeContact.value.id, { method: 'DELETE', headers: authHeaders() })
    if (r.ok) {
      ElMessage.success('已删除好友')
      friends.value = friends.value.filter((f: any) => f.id !== activeContact.value.id)
      activeContact.value = null
    } else {
      const d = await r.json()
      ElMessage.error(d.error || '删除失败')
    }
  } catch {}
}

function initSocket() {
  socket = io('http://localhost:9090', {
    query: { userId },
    transports: ['websocket', 'polling']
  })

  socket.on('connect', () => {
    socket?.emit('join_room', { roomId: `user_${userId}` })
    myGroups.value.forEach((g: any) => {
      socket?.emit('join_room', { roomId: 'group_' + g.id })
    })
  })

  socket.on('new_message', (msg: any) => {
    // 把对应对话提到消息列表最前面
    const cKey = msg.groupId ? 'group_' + msg.groupId : 'friend_' + (msg.senderId === userId ? msg.receiverId : msg.senderId)
    const ci = contacts.value.findIndex((c: any) => chatKey(c) === cKey)
    if (ci >= 0) {
      const c = contacts.value[ci]
      c.lastMsg = msg.content
      c.lastTime = msg.timestamp || new Date().toISOString()
      contacts.value.splice(ci, 1)
      contacts.value.unshift(c)
    }

    if (!activeContact.value) {
      // 没有打开任何对话：只累加未读数
      if (msg.senderId !== userId) {
        const key = msg.groupId ? 'group_' + msg.groupId : 'friend_' + msg.senderId
        if (key) unreadCounts.value[key] = (unreadCounts.value[key] || 0) + 1
      }
      return
    }
    const isGroupMsg = msg.groupId && activeContact.value.type === 'group' && msg.groupId === activeContact.value.id
    const isDirectMsg = !msg.groupId && activeContact.value.type === 'friend' &&
      ((msg.senderId === activeContact.value.id) || (msg.senderId === userId && msg.receiverId === activeContact.value.id))

    if (isGroupMsg || isDirectMsg) {
      const exists = chatMessages.value.find(m => m.timestamp === msg.timestamp && m.senderId === msg.senderId && m.content === msg.content)
      if (!exists) {
        chatMessages.value.push(msg)
        scrollToBottom()
        markAsRead(activeContact.value)
      }
    } else if (msg.senderId !== userId) {
      // 不在当前对话：累加未读数
      const key = msg.groupId ? 'group_' + msg.groupId : 'friend_' + (msg.senderId === userId ? msg.receiverId : msg.senderId)
      if (key) unreadCounts.value[key] = (unreadCounts.value[key] || 0) + 1
    }
  })

  socket.on('group_dissolved', (data: any) => {
    myGroups.value = myGroups.value.filter((g: any) => g.id !== data.groupId)
    contacts.value = contacts.value.filter((c: any) => !(c.type === 'group' && c.id === data.groupId))
    if (activeContact.value?.type === 'group' && activeContact.value?.id === data.groupId) {
      activeContact.value = null
    }
    ElMessage.info(`群「${data.groupName}」已被群主解散`)
  })

  socket.on('friend_deleted', (data: any) => {
    friends.value = friends.value.filter((f: any) => f.id !== data.removedBy)
    contacts.value = contacts.value.filter((c: any) => !(c.type === 'friend' && c.id === data.removedBy))
    if (activeContact.value?.type === 'friend' && activeContact.value?.id === data.removedBy) {
      activeContact.value = null
    }
    ElMessage.info(`你已被 ${data.removerName} 删除好友`)
  })

  socket.on('friend_request', (data: any) => {
    friendRequests.value.push(data); showFriendReqs.value = true
    ElMessage.info(data.senderName + ' 请求添加你为好友')
  })

  socket.on('group_invitation', (data: any) => {
    invitations.value.push({ id: Date.now(), groupId: data.groupId, groupName: data.groupName, senderName: data.inviterName })
    ElMessage.info(data.inviterName + ' 邀请你加入群聊「' + data.groupName + '」')
  })

  socket.on('disconnect', () => {})
}

onMounted(() => {
  initSocket()
  loadFriends()
  loadGroups()
  loadInvitations()
  loadUnreadCounts()
  loadRecentConversations()
  loadContacts()
  loadAssistants()
})

watch([friends, assistants, myGroups], () => {
  loadContacts()
})

onUnmounted(() => {
  socket?.disconnect()
})
</script>
<style scoped>
.contact-item {
  display: flex; align-items: center; gap: 10px; padding: 10px 12px; cursor: pointer; border-radius: 8px; margin: 2px 0;
}
.contact-item:hover { background: rgba(255,255,255,0.06); }
.contact-item.active { background: rgba(0,212,255,0.1); }
.weather-card { padding: 12px 16px; border-radius: 12px; border: 1px solid rgba(255,255,255,0.15); min-width: 180px; transition: all 0.5s; }
.weather-sunny { background: linear-gradient(135deg, rgba(251,191,36,0.25), rgba(245,158,11,0.15)) !important; border-color: rgba(251,191,36,0.3) !important; }
.weather-rain { background: linear-gradient(135deg, rgba(59,130,246,0.25), rgba(29,78,216,0.15)) !important; border-color: rgba(59,130,246,0.3) !important; }
.weather-cloudy { background: linear-gradient(135deg, rgba(148,163,184,0.25), rgba(100,116,139,0.15)) !important; border-color: rgba(148,163,184,0.3) !important; }
.weather-foggy { background: linear-gradient(135deg, rgba(203,213,225,0.25), rgba(148,163,184,0.15)) !important; border-color: rgba(148,163,184,0.3) !important; }
:deep(.el-tabs__header) { margin-bottom: 0; }
:deep(.el-tabs__nav-wrap) { padding: 0; }
:deep(.el-tabs__item) { color: #94a3b8; font-size: 13px; padding: 0 12px; }
:deep(.el-tabs__item.is-active) { color: #00d4ff; }
:deep(.el-tabs__active-bar) { background: #00d4ff; }
</style>
