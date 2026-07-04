import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../api/request'
import Login from '../views/Login.vue'
import AdminLayout from '../views/AdminLayout.vue'
import Dashboard from '../views/Dashboard.vue'
import Kitchen from '../views/Kitchen.vue'
import Category from '../views/Category.vue'
import Recipe from '../views/Recipe.vue'
import DatePlan from '../views/DatePlan.vue'
import Feedback from '../views/Feedback.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: Login },
    {
      path: '/',
      component: AdminLayout,
      redirect: '/dashboard',
      children: [
        { path: 'dashboard', component: Dashboard, meta: { title: '数据总览' } },
        { path: 'kitchens', component: Kitchen, meta: { title: '厨房管理' } },
        { path: 'categories', component: Category, meta: { title: '分类管理' } },
        { path: 'recipes', component: Recipe, meta: { title: '菜谱管理' } },
        { path: 'date-plan', component: DatePlan, meta: { title: '每日菜单' } },
        { path: 'feedback', component: Feedback, meta: { title: '反馈管理' } }
      ]
    }
  ]
})

router.beforeEach((to) => {
  if (to.path !== '/login' && !getToken()) {
    return '/login'
  }
  if (to.path === '/login' && getToken()) {
    return '/dashboard'
  }
  return true
})

export default router
