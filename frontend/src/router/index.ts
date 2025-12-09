import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/review/:token',
      name: 'AnonymousReview',
      component: () => import('../views/AnonymousReview.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/admin',
      component: () => import('../layouts/AdminLayout.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
      children: [
        {
          path: '',
          redirect: '/admin/cycles'
        },
        {
          path: 'cycles',
          name: 'AdminCycles',
          component: () => import('../views/admin/Cycles.vue')
        },
        {
          path: 'questionnaires',
          name: 'AdminQuestionnaires',
          component: () => import('../views/admin/Questionnaires.vue')
        },
        {
          path: 'reviewers',
          name: 'AdminReviewers',
          component: () => import('../views/admin/Reviewers.vue')
        },
        {
          path: 'dashboard/:cycleId',
          name: 'AdminDashboard',
          component: () => import('../views/admin/Dashboard.vue')
        }
      ]
    },
    {
      path: '/reviewee',
      component: () => import('../layouts/RevieweeLayout.vue'),
      meta: { requiresAuth: true, requiresReviewee: true },
      children: [
        {
          path: '',
          redirect: '/reviewee/reports'
        },
        {
          path: 'reports',
          name: 'RevieweeReports',
          component: () => import('../views/reviewee/Reports.vue')
        }
      ]
    },
    {
      path: '/',
      redirect: '/login'
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else if (to.meta.requiresAdmin && !authStore.isAdmin) {
    next('/login')
  } else if (to.meta.requiresReviewee && !authStore.isReviewee) {
    next('/login')
  } else if (to.path === '/login' && authStore.isAuthenticated) {
    if (authStore.isAdmin) {
      next('/admin')
    } else {
      next('/reviewee')
    }
  } else {
    next()
  }
})

export default router
