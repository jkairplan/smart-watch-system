import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
    { path: '/register', name: 'Register', component: () => import('../views/Register.vue') },
    {
      path: '/home',
      component: () => import('../views/Layout.vue'),
      redirect: '/home/chat',
      children: [
        { path: 'chat', name: 'Chat', component: () => import('../views/Chat.vue') },
        { path: 'smart-qa', name: 'SmartQA', component: () => import('../views/SmartQA.vue') },
      ],
    },
  ],
})

router.beforeEach((to, _from, next) => {
  const token = sessionStorage.getItem('token') || localStorage.getItem('token')
  const publicPages = ['/login', '/register', '/']
  if (!publicPages.includes(to.path) && !token) next('/login')
  else next()
})

export default router
