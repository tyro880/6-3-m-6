import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const Layout = () => import('@/views/Layout.vue')

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'declarations',
        name: 'DeclarationList',
        component: () => import('@/views/declaration/DeclarationListView.vue'),
        meta: { title: '报关单列表' }
      },
      {
        path: 'declarations/create',
        name: 'DeclarationCreate',
        component: () => import('@/views/declaration/DeclarationCreateView.vue'),
        meta: { title: '新建报关单' }
      },
      {
        path: 'declarations/:id',
        name: 'DeclarationDetail',
        component: () => import('@/views/declaration/DeclarationDetailView.vue'),
        meta: { title: '报关单详情' }
      },
      {
        path: 'purchase-orders',
        name: 'PurchaseOrderList',
        component: () => import('@/views/purchaseOrder/PurchaseOrderListView.vue'),
        meta: { title: '采购单列表' }
      },
      {
        path: 'warehouse',
        name: 'Warehouse',
        component: () => import('@/views/warehouse/WarehouseOutboundView.vue'),
        meta: { title: '仓储出库' }
      },
      {
        path: 'finance',
        name: 'Finance',
        component: () => import('@/views/finance/DutyAllocationView.vue'),
        meta: { title: '关税分摊' }
      },
      {
        path: 'search',
        name: 'Search',
        component: () => import('@/views/search/GlobalSearchView.vue'),
        meta: { title: '全局搜索' }
      },
      {
        path: 'audit',
        name: 'AuditLog',
        component: () => import('@/views/admin/AuditLogView.vue'),
        meta: { title: '审计日志' }
      },
      {
        path: 'hs-review',
        name: 'HsClassificationReview',
        component: () => import('@/views/declaration/HsClassificationReviewView.vue'),
        meta: { title: 'HS编码智能归类' }
      },
      {
        path: 'tax-calculator',
        name: 'TaxCalculator',
        component: () => import('@/views/finance/TaxCalculatorView.vue'),
        meta: { title: '税率智能计算' }
      },
      {
        path: 'rcep-rules',
        name: 'RcepRuleManagement',
        component: () => import('@/views/admin/RcepRuleManagementView.vue'),
        meta: { title: 'RCEP规则管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
