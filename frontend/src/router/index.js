import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import SubmitRepair from '../views/SubmitRepair.vue'
import WorkerPanel from '../views/WorkerPanel.vue'
import OrderList from '../views/OrderList.vue'
import Statistics from '../views/Statistics.vue'

const routes = [
  { path: '/', name: 'Home', component: Home },
  { path: '/submit', name: 'SubmitRepair', component: SubmitRepair },
  { path: '/worker', name: 'WorkerPanel', component: WorkerPanel },
  { path: '/orders', name: 'OrderList', component: OrderList },
  { path: '/statistics', name: 'Statistics', component: Statistics }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
