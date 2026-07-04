import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
    {
      path: '/admin',
      component: () => import('../views/Layout.vue'),
      redirect: '/admin/dashboard',
      children: [
        { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
        { path: 'user-manage', name: 'UserManage', component: () => import('../views/UserManage.vue') },
        { path: 'datasource', name: 'DataSource', component: () => import('../views/DataSource.vue') },
        { path: 'tasks', name: 'CollectTasks', component: () => import('../views/CollectTasks.vue') },
        { path: 'data-cleaning', name: 'DataCleaning', component: () => import('../views/DataCleaning.vue') },
        { path: 'data-warehouse', name: 'DataWarehouse', component: () => import('../views/DataWarehouse.vue') },
        { path: 'smart-qa', name: 'SmartQA', component: () => import('../views/SmartQA.vue') },
        { path: 'digital-employees', name: 'DigitalEmployees', component: () => import('../views/DigitalEmployees.vue') },
        { path: 'big-screen', name: 'BigScreen', component: () => import('../views/BigScreen.vue') },
        { path: 'chat-audit', name: 'ChatAudit', component: () => import('../views/ChatAudit.vue') },
        { path: 'group-manage', name: 'GroupManage', component: () => import('../views/GroupManage.vue') },
        { path: 'file-manage', name: 'FileManage', component: () => import('../views/FileManage.vue') },
        { path: 'sentiment', name: 'Sentiment', component: () => import('../views/Sentiment.vue') },
      ],
    },
  ],
})

router.beforeEach((to, _from, next) => {
  const token = sessionStorage.getItem('token')
  if (to.path !== '/login' && !token) next('/login')
  else next()
})

export default router
