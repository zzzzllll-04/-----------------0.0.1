import { createRouter, createWebHistory } from 'vue-router'

/**
 * 商丘市智能农田管理系统 — 路由配置
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requireAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    meta: { requireAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '数据大屏', icon: 'Odometer' }
      },
      {
        path: 'farmland',
        name: 'FarmlandList',
        component: () => import('@/views/farmland/index.vue'),
        meta: { title: '农田管理', icon: 'Grid' }
      },
      {
        path: 'farmland/:id',
        name: 'FarmlandDetail',
        component: () => import('@/views/farmland/detail.vue'),
        meta: { title: '地块详情', icon: 'Grid', hidden: true }
      },
      {
        path: 'farming',
        name: 'FarmingTask',
        component: () => import('@/views/farming/index.vue'),
        meta: { title: '农事管理', icon: 'Calendar' }
      },
      {
        path: 'pest',
        name: 'PestMonitor',
        component: () => import('@/views/pest/index.vue'),
        meta: { title: '病虫害监测', icon: 'Warning' }
      },
      {
        path: 'ai/assistant',
        name: 'AiAssistant',
        component: () => import('@/views/ai/index.vue'),
        meta: { title: 'AI农技助手', icon: 'ChatDotRound' }
      },
      {
        path: 'iot/device',
        name: 'DeviceList',
        component: () => import('@/views/iot/index.vue'),
        meta: { title: '设备管理', icon: 'Cpu' }
      },
      {
        path: 'system/user',
        name: 'UserList',
        component: () => import('@/views/system/user.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'system/role',
        name: 'RoleList',
        component: () => import('@/views/system/role.vue'),
        meta: { title: '角色管理', icon: 'Avatar' }
      },
      {
        path: 'system/menu',
        name: 'MenuList',
        component: () => import('@/views/system/menu.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      },
      {
        path: 'system/district',
        name: 'DistrictList',
        component: () => import('@/views/system/district.vue'),
        meta: { title: '行政区划', icon: 'Location' }
      },
      {
        path: 'system/dept',
        name: 'DeptList',
        component: () => import('@/views/system/dept.vue'),
        meta: { title: '部门管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'system/audit',
        name: 'AuditLog',
        component: () => import('@/views/system/audit.vue'),
        meta: { title: '审计日志', icon: 'DocumentChecked' }
      },
      {
        path: 'reference/agri-stats',
        name: 'AgriStats',
        component: () => import('@/views/reference/AgriStatsView.vue'),
        meta: { title: '农业统计', icon: 'DataAnalysis' }
      },
      {
        path: 'reference/crop-varieties',
        name: 'CropVarieties',
        component: () => import('@/views/reference/CropVarietiesView.vue'),
        meta: { title: '作物品种', icon: 'Grape' }
      },
      {
        path: 'reference/geo-products',
        name: 'GeoProducts',
        component: () => import('@/views/reference/GeoProductsView.vue'),
        meta: { title: '地理标志产品', icon: 'Medal' }
      },
      {
        path: 'reference/pest-knowledge',
        name: 'PestKnowledgeRef',
        component: () => import('@/views/reference/PestKnowledgeView.vue'),
        meta: { title: '病虫害知识库', icon: 'Warning' }
      },
      {
        path: 'reference/climate',
        name: 'ClimateRef',
        component: () => import('@/views/reference/ClimateView.vue'),
        meta: { title: '气候数据', icon: 'Cloudy' }
      },
      {
        path: 'reference/crop-prices',
        name: 'CropPrices',
        component: () => import('@/views/reference/PriceView.vue'),
        meta: { title: '农产品价格', icon: 'Money' }
      },
      {
        path: 'reference/facility-agri',
        name: 'FacilityAgri',
        component: () => import('@/views/reference/FacilityAgriView.vue'),
        meta: { title: '设施农业', icon: 'House' }
      },
      {
        path: 'map',
        name: 'FarmlandMap',
        component: () => import('@/views/map/MapView.vue'),
        meta: { title: '农田GIS地图', icon: 'MapLocation' }
      }
    ]
  },
  // 404
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录跳转登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requireAuth !== false && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.name === 'Login' && token) {
    next({ path: '/dashboard' })
  } else {
    next()
  }
})

export default router
