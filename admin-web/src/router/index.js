import { createRouter, createWebHistory } from 'vue-router'

import { getRole, isLoggedIn } from '../state/auth'
import DashboardView from '../views/DashboardView.vue'
import AiConfigView from '../views/AiConfigView.vue'
import KnowledgeView from '../views/KnowledgeView.vue'
import LoginView from '../views/LoginView.vue'
import LogsView from '../views/LogsView.vue'
import ProfileView from '../views/ProfileView.vue'
import RecordsView from '../views/RecordsView.vue'
import UsersView from '../views/UsersView.vue'


const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView, meta: { public: true } },
    { path: '/', redirect: '/dashboard' },
    { path: '/dashboard', component: DashboardView },
    { path: '/users', component: UsersView },
    { path: '/records', component: RecordsView },
    { path: '/knowledge', component: KnowledgeView },
    { path: '/ai-config', component: AiConfigView },
    { path: '/logs', component: LogsView },
    { path: '/profile', component: ProfileView },
  ],
})

router.beforeEach((to) => {
  if (to.meta.public) {
    return true
  }
  if (!isLoggedIn()) {
    return '/login'
  }
  if (getRole() !== 'admin') {
    return '/login'
  }
  return true
})

export default router
