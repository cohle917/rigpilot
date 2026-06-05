import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'builder',
    component: () => import('../pages/BuilderPage.vue')
  },
  {
    path: '/compare',
    name: 'compare',
    component: () => import('../pages/ComparePage.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
